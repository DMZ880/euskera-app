package eu.euskera.prototype

import kotlinx.coroutines.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.io.File
import java.io.Writer
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.file.Files
import java.time.Duration
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit
import kotlin.math.*

/** Piper runtime and voice. Same root as the tutor: -Deuskera.ia, then EUSKERA_IA_HOME, then the default folder. */
data class PiperConfig(val home: File, val voiceName: String = DEFAULT_VOICE, val timeout: Duration = Duration.ofSeconds(30)) {
    val executable get() = File(home, "piper/piper/piper.exe")
    val voice get() = File(home, "voces/$voiceName")
    val voiceConfig get() = File(home, "voces/$voiceName.json")
    companion object {
        const val DEFAULT_VOICE = "eu-antton-medium.onnx"
        fun resolve() = PiperConfig(LlamaConfig.resolve().home, System.getProperty("euskera.voz") ?: DEFAULT_VOICE)
    }
}

/** Keeps one piper process alive with the voice loaded and sends it one JSON line per phrase (--json-input):
 * piper writes the WAV to the requested file and prints its path. Clips go to [workDir] (a private temporary
 * folder, never the learner profile), are read back, resampled to the local 16 kHz WAV profile and deleted.
 */
class PiperSpeech(private val config: PiperConfig, private val workDir: File,
    private val launcher: (List<String>, File) -> Process = { cmd, dir ->
        ProcessBuilder(cmd).directory(dir).redirectError(ProcessBuilder.Redirect.DISCARD).start() }
) : SpeechSynthesizer {
    private val mutex = Mutex()
    private var process: Process? = null
    private var stdin: Writer? = null
    private var lines = LinkedBlockingQueue<String>()
    private var counter = 0L
    @Volatile private var closed = false

    init { require(workDir.mkdirs() || workDir.isDirectory) { "TTS_TEMP_DIRECTORY" } }

    fun missing(): String? = when {
        !config.home.isDirectory -> "No encuentro la carpeta de la IA local (${config.home.path}); la voz no está disponible. El estudio funciona igual."
        !config.executable.isFile -> "Falta piper.exe en ${config.executable.parentFile.path}; la voz no está disponible. El estudio funciona igual."
        !config.voice.isFile || !config.voiceConfig.isFile -> "Falta la voz Antton (${config.voiceName} y su .json) en ${config.voice.parentFile.path}. El estudio funciona igual."
        else -> null
    }

    override fun availability(): SpeechAvailability = missing()?.let { SpeechAvailability.Unavailable(it) } ?: SpeechAvailability.Ready

    val running get() = process?.isAlive == true

    private fun ensureProcess(): Process {
        process?.takeIf { it.isAlive }?.let { return it }
        stopProcess()
        val p = launcher(listOf(config.executable.absolutePath, "-m", config.voice.absolutePath, "-c", config.voiceConfig.absolutePath,
            "--json-input", "-q", "--output_dir", workDir.absolutePath), config.executable.parentFile)
        val queue = LinkedBlockingQueue<String>()
        Thread({
            try { p.inputStream.bufferedReader(Charsets.UTF_8).forEachLine { queue.put(it) } } catch (_: Exception) {}
            queue.put(EOF)
        }, "piper-stdout").apply { isDaemon = true; start() }
        process = p; lines = queue; stdin = p.outputStream.bufferedWriter(Charsets.UTF_8)
        return p
    }

    override suspend fun synthesize(text: String): ByteArray = mutex.withLock {
        withContext(Dispatchers.IO) {
            check(!closed) { "TTS_CLOSED" }
            missing()?.let { throw SpeechFailure(it) }
            val p = try { ensureProcess() } catch (e: Exception) { throw SpeechFailure("No se pudo iniciar la voz (piper).", e) }
            val out = File(workDir, "frase-${++counter}.wav").canonicalFile
            val line = buildJsonObject { put("text", text.replace(Regex("[\\r\\n]+"), " ")); put("output_file", out.path) }.toString()
            try { stdin!!.apply { write(line); write("\n"); flush() } }
            catch (e: Exception) { stopProcess(); throw SpeechFailure("La voz (piper) se cerró inesperadamente.", e) }
            val deadline = System.nanoTime() + config.timeout.toNanos()
            while (true) {
                val reply = runInterruptible { lines.poll(200, TimeUnit.MILLISECONDS) }
                if (reply == null) {
                    if (!p.isAlive && lines.isEmpty()) { stopProcess(); throw SpeechFailure("La voz (piper) se cerró inesperadamente.") }
                    if (System.nanoTime() > deadline) { stopProcess(); throw SpeechFailure("La voz tardó demasiado en responder.") }
                    continue
                }
                if (reply == EOF) { stopProcess(); throw SpeechFailure("La voz (piper) se cerró inesperadamente.") }
                val produced = runCatching { File(reply.trim()).canonicalFile }.getOrNull() ?: continue
                if (produced == out) break
                // A clip whose request was cancelled: delete it if it is ours.
                if (produced.parentFile == workDir.canonicalFile && produced.name.startsWith("frase-")) produced.delete()
            }
            try {
                if (!out.isFile || out.length() <= 44) throw SpeechFailure("La voz no generó audio para esta frase.")
                toLocalWav(out.readBytes())
            } finally { out.delete() }
        }
    }

    private fun stopProcess() {
        val p = process ?: return
        process = null
        runCatching { stdin?.close() }; stdin = null
        p.destroy()
        if (!p.waitFor(3, TimeUnit.SECONDS)) { p.destroyForcibly(); p.waitFor(3, TimeUnit.SECONDS) }
    }

    override fun close() {
        closed = true
        synchronized(this) { stopProcess() }
        workDir.listFiles()?.filter { it.isFile && it.name.startsWith("frase-") && it.name.endsWith(".wav") }?.forEach { it.delete() }
    }

    companion object {
        private const val EOF = "\u0000EOF"
        /** Longest clip accepted by the local WAV profile, minus a margin. */
        const val MAX_MS = 29_500

        /** Parses a PCM16 mono WAV (piper writes 22 050 Hz) and returns it in the strict 16 kHz local profile. */
        fun toLocalWav(bytes: ByteArray): ByteArray {
            val b = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
            if (bytes.size < 44 || String(bytes, 0, 4) != "RIFF" || String(bytes, 8, 4) != "WAVE") throw SpeechFailure("La voz devolvió un audio ilegible.")
            var pos = 12; var rate = 0; var channels = 0; var bits = 0; var data: ShortArray? = null
            while (pos + 8 <= bytes.size) {
                val id = String(bytes, pos, 4); val size = b.getInt(pos + 4)
                if (size < 0 || pos + 8 + size > bytes.size) break
                when (id) {
                    "fmt " -> { channels = b.getShort(pos + 10).toInt(); rate = b.getInt(pos + 12); bits = b.getShort(pos + 22).toInt() }
                    "data" -> { val s = ShortArray(size / 2); ByteBuffer.wrap(bytes, pos + 8, size - size % 2).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().get(s); data = s }
                }
                pos += 8 + size + (size and 1)
            }
            val pcm = data
            if (pcm == null || channels != 1 || bits != 16 || rate !in 8000..48000) throw SpeechFailure("La voz devolvió un formato de audio no admitido.")
            if (pcm.isEmpty()) throw SpeechFailure("La voz no generó audio para esta frase.")
            val out = resample(pcm, rate, Wav.RATE)
            if (out.size.toLong() * 1000 / Wav.RATE > MAX_MS) throw SpeechFailure("La frase es demasiado larga para leerla de una vez.")
            return Wav.wrap(PcmSignal.littleEndian(out)).also { LocalWav.validate(it) }
        }

        /** Windowed-sinc resampler with the cut-off below the lower Nyquist frequency (no aliasing when going down).
         * piper normalizes to full scale, so filter overshoot is scaled down instead of clipped. */
        fun resample(input: ShortArray, from: Int, to: Int): ShortArray {
            if (from == to) return input.copyOf()
            val ratio = to.toDouble() / from
            val cutoff = 0.95 * min(1.0, ratio)
            val half = 24
            val count = floor(input.size * ratio).toInt()
            val out = DoubleArray(count) { i ->
                val center = i / ratio
                val first = ceil(center - half / cutoff).toInt(); val last = floor(center + half / cutoff).toInt()
                var sum = 0.0
                for (j in max(first, 0)..min(last, input.size - 1)) {
                    val x = (j - center) * cutoff
                    val sinc = if (abs(x) < 1e-9) 1.0 else sin(PI * x) / (PI * x)
                    val window = 0.5 + 0.5 * cos(PI * x / half)
                    sum += input[j] * cutoff * sinc * window
                }
                sum
            }
            val peak = out.maxOfOrNull { abs(it) } ?: 0.0
            val gain = if (peak > LIMIT) LIMIT / peak else 1.0
            return ShortArray(count) { (out[it] * gain).roundToInt().coerceIn(-32768, 32767).toShort() }
        }
        private const val LIMIT = 32000.0

        /** Private temporary folder for this run, outside the learner profile and backups; stale ones are removed. */
        fun temporaryDirectory(): File {
            val tmp = File(System.getProperty("java.io.tmpdir")).canonicalFile
            tmp.listFiles { f -> f.isDirectory && f.name.startsWith("euskera-voz-") && System.currentTimeMillis() - f.lastModified() > 6 * 3_600_000L }
                ?.forEach { dir -> if (dir.listFiles()?.all { it.isFile && it.name.endsWith(".wav") } != false) dir.deleteRecursively() }
            return Files.createTempDirectory(tmp.toPath(), "euskera-voz-").toFile().canonicalFile
        }
    }
}
