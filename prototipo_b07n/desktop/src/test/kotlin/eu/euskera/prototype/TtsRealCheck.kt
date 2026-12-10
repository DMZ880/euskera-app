package eu.euskera.prototype

import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.*
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.time.Instant
import kotlin.system.exitProcess

/** :desktop:ttsRealCheck — the 10/12 trial phrases (plus two with dates/times) through the app's normalization and
 * the REAL piper with the Antton voice, in one live process. Fails if piper or the voice is missing, if a WAV is
 * empty or silent, or if its duration is implausible for the text. Writes the WAVs the learner would hear (16 kHz
 * local profile) to the report folder and, with -Ptts.evidence, to the evidence folder. Not part of CI.
 */
object TtsRealCheck {
    private val phrases = listOf(
        "autobusa_830ean" to "Autobusa 8:30ean ateratzen da.",
        "kaixo_ane_bilbon" to "Kaixo, Ane naiz eta Bilbon bizi naiz.",
        "gaur_data_ordua" to "Gaur 2026ko abenduaren 10a da, eta 9:00etan ateratzen naiz.",
        "nire_autobusa" to "Nire autobusa zortzi eta erdietan ateratzen da.",
        "ordutegia" to "Zerbitzua | 08:10 | 08:50")
    private val forLearner = setOf("autobusa_830ean", "kaixo_ane_bilbon", "gaur_data_ordua")

    @JvmStatic fun main(args: Array<String>) {
        val failure = try { run(); null } catch (e: CheckFailed) { e.message }
        if (failure != null) { System.err.println("TTS_REAL_CHECK_FAILED: $failure"); exitProcess(1) }
        exitProcess(0)
    }

    private fun run() {
        val out = File(System.getProperty("tts.real.output") ?: "build/reports/tts-real").apply { mkdirs() }
        val evidence = System.getProperty("tts.evidence")?.let(::File)?.apply { mkdirs() }
        val config = PiperConfig.resolve()
        val work = PiperSpeech.temporaryDirectory()
        val tts = PiperSpeech(config, work)
        try {
            (tts.availability() as? SpeechAvailability.Unavailable)?.let { fail(it.reason) }
            val results = phrases.mapIndexed { index, (id, text) ->
                val normalized = BasqueSpeechText.normalize(text)
                val started = System.nanoTime()
                val wav = runBlocking { tts.synthesize(normalized) }
                val ms = (System.nanoTime() - started) / 1_000_000
                if (index == 0 && !tts.running) fail("piper no quedó en marcha tras la primera frase")
                val duration = LocalWav.validate(wav)
                val pcm = ShortArray((wav.size - 44) / 2).also { ByteBuffer.wrap(wav, 44, wav.size - 44).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().get(it) }
                val peak = PcmSignal.peak(pcm)
                val perChar = duration.toDouble() / normalized.length
                if (peak < 1000) fail("$id: audio casi en silencio (pico $peak)")
                if (peak >= 32767) fail("$id: audio saturado (pico $peak)")
                if (perChar !in 35.0..200.0) fail("$id: duración poco plausible ($duration ms para ${normalized.length} caracteres)")
                File(out, "$id.wav").writeBytes(wav)
                if (evidence != null && id in forLearner) File(evidence, "$id.wav").writeBytes(wav)
                println("[$id] $ms ms · audio $duration ms · pico $peak · «$normalized»")
                Result(id, text, normalized, ms, duration, peak, index == 0)
            }
            val leftovers = work.listFiles()!!.filter { it.name.endsWith(".wav") }
            if (leftovers.isNotEmpty()) fail("quedaron WAV temporales: ${leftovers.map { it.name }}")
            val json = buildJsonObject {
                put("checked_at", Instant.now().toString()); put("piper", config.executable.path); put("voice", config.voice.name)
                put("results", JsonArray(results.map { r -> buildJsonObject {
                    put("id", r.id); put("text", r.text); put("normalized", r.normalized); put("synthesis_ms", r.ms)
                    put("includes_process_start", r.cold); put("audio_ms", r.audioMs); put("peak", r.peak) } }))
            }
            val report = buildString {
                append("# ttsRealCheck · ${Instant.now()}\n\nVoz: `${config.voice.name}` con `${config.executable.path}` (un solo proceso, frases por stdin).\n")
                append("WAV en el perfil local de la app: PCM16 mono 16 kHz (piper da 22 050 Hz; se remuestrea).\n\n")
                append("| Archivo | Texto | Texto enviado a la voz | Síntesis | Audio |\n|---|---|---|---|---|\n")
                results.forEach { r -> append("| `${r.id}.wav` | ${r.text.replace("|", "\\|")} | ${r.normalized} | ${r.ms} ms${if (r.cold) " (con arranque)" else ""} | ${r.audioMs} ms |\n") }
                append("\n## Tabla de normalización (casos de `SpeechTests`)\n\n| Entrada | Texto para la voz | Nota |\n|---|---|---|\n")
                SpeechNormalizationCases.cases.forEach { c -> append("| ${c.input.replace("|", "\\|")} | ${BasqueSpeechText.normalize(c.input)} | ${c.note} |\n") }
                append("\nCasos no seguros (leídos dígito a dígito): ${BasqueSpeechText.UNCERTAIN}\n")
            }
            for (dir in listOfNotNull(out, evidence)) {
                File(dir, "resultados.json").writeText(json.toString(), Charsets.UTF_8)
                File(dir, "resultados.md").writeText(report, Charsets.UTF_8)
            }
            println("TTS_REAL_CHECK_OK ${results.size} frases · ${out.absolutePath}")
        } finally {
            tts.close()
            check(work.parentFile == File(System.getProperty("java.io.tmpdir")).canonicalFile && work.name.startsWith("euskera-voz-"))
            work.deleteRecursively()
        }
    }
    private class CheckFailed(message: String) : Exception(message)
    private class Result(val id: String, val text: String, val normalized: String, val ms: Long, val audioMs: Int, val peak: Int, val cold: Boolean)
    private fun fail(message: String): Nothing = throw CheckFailed(message)
}
