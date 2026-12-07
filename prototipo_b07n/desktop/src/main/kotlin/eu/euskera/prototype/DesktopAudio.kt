package eu.euskera.prototype

import java.io.File
import java.io.ByteArrayOutputStream
import javax.sound.sampled.*
import java.util.concurrent.atomic.AtomicLong
import java.util.Timer
import java.util.TimerTask

class DesktopAudio internal constructor(
    private val inputFactory: (AudioFormat) -> TargetDataLine = { AudioSystem.getTargetDataLine(it) },
    private val clipFactory: () -> Clip = { AudioSystem.getClip() }
) : AudioPort {
    override val speeds: Set<Float> get() = PitchPreservingTempo.speeds
    private val generation = AtomicLong()
    @Volatile private var clip: Clip? = null
    @Volatile private var line: TargetDataLine? = null
    private var capture: File? = null
    private var completion: ((String) -> Unit)? = null
    private var snapshot = PlaybackSnapshot()
    private var closed = false
    @Synchronized override fun playback(): PlaybackSnapshot {
        val c = clip
        return if (c == null) snapshot else snapshot.copy(positionMs = (c.microsecondPosition / 1000).toInt())
    }
    @Synchronized override fun pause() {
        check(snapshot.state == PlaybackState.PLAYING)
        snapshot = snapshot.copy(state = PlaybackState.PAUSED)
        clip?.stop()
    }
    @Synchronized override fun resume() {
        check(!closed && snapshot.state == PlaybackState.PAUSED)
        snapshot = snapshot.copy(state = PlaybackState.PLAYING)
        clip?.start()
    }
    @Synchronized override fun stop() {
        generation.incrementAndGet()
        val c = clip; clip = null; snapshot = PlaybackSnapshot()
        c?.let { runCatching { it.stop() }; runCatching { it.close() } }
        line?.let { runCatching { it.stop() }; runCatching { it.close() } }; line = null
        capture?.delete(); capture = null
        val cancelled = completion; completion = null
        cancelled?.invoke("Grabación cancelada; audio temporal borrado.")
    }
    @Synchronized override fun close() { stop(); closed = true }
    @Synchronized override fun play(file: File, speed: Float) {
        check(!closed && completion == null) { "Espera a que termine la grabación." }
        require(speed in speeds) { "Velocidad no admitida; usa 0,75×, 1× o 1,25×." }
        val bytes = PitchPreservingTempo.process(LocalWav.read(file), speed)
        stop(); val c = clipFactory()
        try {
            AudioSystem.getAudioInputStream(bytes.inputStream()).use { c.open(it) }
            clip = c
            snapshot = PlaybackSnapshot(PlaybackState.PLAYING, durationMs = Wav.durationMs(bytes), speed = speed)
            c.addLineListener { event ->
                // STOP is also sent by pause/close. Only natural end completes playback.
                if (event.type == LineEvent.Type.STOP) synchronized(this) {
                    if (clip === c && snapshot.state == PlaybackState.PLAYING && c.framePosition >= c.frameLength) {
                        clip = null; snapshot = snapshot.copy(state = PlaybackState.COMPLETED, positionMs = snapshot.durationMs); c.close()
                    }
                }
            }
            c.start()
        } catch (e: Exception) { clip = null; c.close(); snapshot = PlaybackSnapshot(PlaybackState.ERROR, error = "No se pudo abrir la salida de audio."); throw e }
    }
    @Synchronized override fun record(file: File, finished: (String) -> Unit, progress: (CaptureProgress) -> Unit) {
        check(!closed)
        stop(); val token = generation.get(); file.delete(); capture = file; completion = finished
        Thread({
            var local: TargetDataLine? = null
            val timer = Timer("microphone-timeout", true)
            val lastData = AtomicLong(System.nanoTime())
            try {
                val format = AudioFormat(16000f, 16, 1, true, false)
                local = inputFactory(format)
                synchronized(this) {
                    if (generation.get() != token) return@Thread
                    local.open(format); line = local; local.start()
                }
                val input = local
                timer.schedule(object : TimerTask() {
                    override fun run() {
                        synchronized(this@DesktopAudio) {
                            if (generation.get() == token && line === input && System.nanoTime() - lastData.get() > 2_000_000_000L) {
                                runCatching { input.stop() }; runCatching { input.close() }
                            }
                        }
                    }
                }, 2000, 250)
                val bytes = ByteArrayOutputStream(); val buf = ByteArray(3200); var peak = 0
                val started = System.nanoTime()
                while (bytes.size() < 320000 && generation.get() == token) {
                    val n = local.read(buf, 0, minOf(buf.size, 320000 - bytes.size()))
                    check(n > 0 && n % 2 == 0 && System.nanoTime() - started < 13_000_000_000L) { "El micrófono no entrega audio a tiempo." }
                    lastData.set(System.nanoTime()); bytes.write(buf, 0, n)
                    val samples = java.nio.ByteBuffer.wrap(buf, 0, n).order(java.nio.ByteOrder.LITTLE_ENDIAN).asShortBuffer()
                    val block = ShortArray(n / 2); samples.get(block)
                    val blockPeak = PcmSignal.peak(block); peak = maxOf(peak, blockPeak)
                    synchronized(this) { if (generation.get() == token) progress(CaptureProgress(10 - bytes.size() / 32000, (blockPeak / 8192f).coerceIn(0f, 1f), "micrófono de Windows")) }
                }
                // Release the native input BEFORE making the completed recording available.
                timer.cancel(); local.stop(); local.close()
                synchronized(this) {
                    if (line === local) line = null
                    if (generation.get() == token && bytes.size() == 320000) {
                        check(peak >= PcmSignal.MIN_PEAK) { "No se ha detectado señal suficiente: silencio o nivel casi nulo." }
                        file.writeBytes(Wav.wrap(bytes.toByteArray())); capture = null; completion = null
                        finished("Grabación temporal de 10 s lista. Señal detectada; voz y pronunciación no evaluadas.")
                    }
                }
            } catch (e: Exception) {
                runCatching { local?.stop() }; runCatching { local?.close() }
                synchronized(this) {
                if (generation.get() == token) {
                    capture?.delete(); capture = null; completion = null
                    finished("Micrófono no disponible, denegado o sin señal: operación no disponible")
                }
            } } finally {
                timer.cancel(); runCatching { local?.stop() }; runCatching { local?.close() }
                synchronized(this) { if (line === local) line = null }
            }
        }, "microphone-explicit-consent").apply { isDaemon = true; start() }
    }
}
