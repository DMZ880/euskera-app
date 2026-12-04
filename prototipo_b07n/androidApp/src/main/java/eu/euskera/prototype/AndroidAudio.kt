package eu.euskera.prototype

import android.Manifest
import android.content.pm.PackageManager
import android.media.*
import android.os.Build
import android.os.SystemClock
import androidx.activity.ComponentActivity
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.concurrent.Executors

/** Injectable input keeps regression tests independent of private microphone audio. */
internal interface RecordingInput {
    fun start()
    fun read(samples: ShortArray, count: Int): Int
    fun stop()
    fun release()
    val silenced: Boolean
    val description: String
}

private class MicrophoneInput(activity: ComponentActivity) : RecordingInput {
    private val manager = activity.getSystemService(AudioManager::class.java)
    private val record: AudioRecord
    init {
        if (activity.checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED)
            throw SecurityException("El permiso del micrófono no está concedido o ha sido revocado.")
        val minimum = AudioRecord.getMinBufferSize(Wav.RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
        check(minimum > 0) { "El dispositivo no admite captura mono a 16 kHz ($minimum)." }
        record = AudioRecord(MediaRecorder.AudioSource.MIC, Wav.RATE,
            AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, maxOf(6400, minimum * 2))
        if (record.state != AudioRecord.STATE_INITIALIZED) {
            record.release()
            error("Android no pudo inicializar el micrófono.")
        }
        // Use the system's current route; report the actual input during capture.
    }
    override fun start() {
        check(!manager.isMicrophoneMute) { "El micrófono está silenciado en Android. Revisa el acceso al micrófono en los ajustes rápidos." }
        record.startRecording()
        check(record.recordingState == AudioRecord.RECORDSTATE_RECORDING) { "Android no inició la captura." }
    }
    // PCM16 uses short[], avoiding the deprecated byte[] PCM16 read path.
    override fun read(samples: ShortArray, count: Int) = record.read(samples, 0, count, AudioRecord.READ_NON_BLOCKING)
    override fun stop() { if (record.recordingState == AudioRecord.RECORDSTATE_RECORDING) record.stop() }
    override fun release() = record.release()
    override val silenced: Boolean get() = manager.isMicrophoneMute ||
        (Build.VERSION.SDK_INT >= 29 && record.activeRecordingConfiguration?.isClientSilenced == true)
    override val description: String get() = when (record.routedDevice?.type) {
        AudioDeviceInfo.TYPE_BUILTIN_MIC -> "micrófono del teléfono"
        AudioDeviceInfo.TYPE_WIRED_HEADSET -> "micrófono de auriculares"
        AudioDeviceInfo.TYPE_BLUETOOTH_SCO -> "micrófono Bluetooth"
        AudioDeviceInfo.TYPE_USB_DEVICE, AudioDeviceInfo.TYPE_USB_HEADSET -> "micrófono USB"
        else -> "entrada de Android"
    }
}

class AndroidAudio internal constructor(
    private val activity: ComponentActivity,
    private val requestPermission: () -> Unit,
    private val inputFactory: () -> RecordingInput = { MicrophoneInput(activity) },
    private val hasPermission: () -> Boolean = { activity.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED }
) : AudioPort {
    private data class Capture(val file: File, val finished: (String) -> Unit, val progress: (CaptureProgress) -> Unit)
    private var current: Capture? = null
    private var pending: Capture? = null
    private var recorder: RecordingInput? = null
    private var player: MediaPlayer? = null
    private val worker = Executors.newSingleThreadExecutor { task ->
        Thread(task, "microphone-explicit-consent").apply { isDaemon = true }
    }

    private var closed = false
    private var snapshot = PlaybackSnapshot()
    override val speeds = setOf(.75f, 1f, 1.25f)
    @Synchronized override fun playback(): PlaybackSnapshot {
        return try { snapshot.copy(positionMs = player?.currentPosition ?: snapshot.positionMs) }
        catch (e: Exception) { snapshot = PlaybackSnapshot(PlaybackState.ERROR, error = "Reproductor no disponible."); snapshot }
    }
    @Synchronized override fun pause() {
        check(snapshot.state == PlaybackState.PLAYING); player!!.pause(); snapshot = snapshot.copy(state = PlaybackState.PAUSED)
    }
    @Synchronized override fun resume() {
        check(!closed && snapshot.state == PlaybackState.PAUSED); player!!.start(); snapshot = snapshot.copy(state = PlaybackState.PLAYING)
    }
    @Synchronized override fun close() { stop(); closed = true; worker.shutdownNow() }

    @Synchronized override fun stop() {
        val cancelled = current ?: pending
        current = null
        pending = null
        player?.let { runCatching { it.stop() }; runCatching { it.release() } }
        player = null
        snapshot = PlaybackSnapshot()
        recorder?.let { runCatching { it.stop() } }
        recorder = null // The worker owns release(), including cancellation/error paths.
        cancelled?.file?.delete()
        cancelled?.finished?.invoke("Grabación cancelada; audio temporal borrado.")
    }

    @Synchronized override fun play(file: File, speed: Float) {
        check(!closed && current == null && pending == null) { "Espera a que termine la grabación." }
        require(speed in speeds) { "Velocidad no admitida." }
        val duration = LocalWav.validate(LocalWav.read(file))
        stop()
        val p = MediaPlayer()
        try {
            p.setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build())
            p.setDataSource(file.absolutePath)
            p.setOnCompletionListener { synchronized(this) { if (player === it) {
                player = null; snapshot = snapshot.copy(state = PlaybackState.COMPLETED, positionMs = snapshot.durationMs); it.release()
            } } }
            p.setOnErrorListener { failed, _, _ -> synchronized(this) {
                if (player === failed) { player = null; failed.release(); snapshot = snapshot.copy(state = PlaybackState.ERROR, error = "Error de reproducción Android.") }
            }; true }
            p.prepare()
            player = p
            p.playbackParams = PlaybackParams().setAudioFallbackMode(PlaybackParams.AUDIO_FALLBACK_MODE_FAIL).setSpeed(speed).setPitch(1f)
            check(kotlin.math.abs(p.playbackParams.speed - speed) < .001f && kotlin.math.abs(p.playbackParams.pitch - 1f) < .001f) { "El dispositivo no admite esta velocidad con altura fija." }
            snapshot = PlaybackSnapshot(PlaybackState.PLAYING, durationMs = duration, speed = speed)
            p.start()
        } catch (t: Exception) { if (player === p) player = null; p.release(); snapshot = PlaybackSnapshot(PlaybackState.ERROR, error = "Velocidad o salida de audio no disponible."); throw t }
    }

    @Synchronized override fun record(file: File, finished: (String) -> Unit, progress: (CaptureProgress) -> Unit) {
        check(!closed)
        stop()
        file.delete()
        pending = Capture(file, finished, progress)
        if (hasPermission()) permissionResult(true)
        else requestPermission()
    }

    @Synchronized fun permissionResult(allowed: Boolean) {
        val job = pending ?: return
        pending = null
        if (!allowed) { job.finished("Permiso denegado. Puedes conceder el micrófono en Ajustes > Aplicaciones > Euskera > Permisos."); return }
        current = job
        worker.execute { capture(job) }
    }

    private fun capture(job: Capture) {
        var input: RecordingInput? = null
        var wav: ByteArray? = null
        var message = "No se pudo completar la grabación."
        try {
            synchronized(this) { if (current !== job) return }
            input = inputFactory()
            synchronized(this) {
                if (current !== job) return
                recorder = input
                input.start()
            }
            val out = ByteArrayOutputStream()
            val samples = ShortArray(1600)
            var peak = 0
            var total = 0
            val started = SystemClock.elapsedRealtime()
            var lastData = started
            while (total < Wav.RATE * 10) {
                synchronized(this) { if (current !== job) return }
                check(hasPermission()) { "Permiso de micrófono revocado." }
                check(!input.silenced) { "Android está silenciando la captura. Revisa el acceso al micrófono y cierra llamadas u otras aplicaciones que lo estén usando." }
                val count = input.read(samples, minOf(samples.size, Wav.RATE * 10 - total))
                check(count >= 0) { "Error de lectura del micrófono ($count). Vuelve a preparar la grabación." }
                val now = SystemClock.elapsedRealtime()
                check(now - started < 13000 && now - lastData < 2000) { "El micrófono no entrega audio a tiempo. Prueba otra vez." }
                if (count == 0) { Thread.sleep(10); continue }
                lastData = now
                val blockPeak = PcmSignal.peak(samples, count)
                peak = maxOf(peak, blockPeak)
                total += count
                out.write(PcmSignal.littleEndian(samples, count))
                synchronized(this) {
                    if (current !== job) return
                    job.progress(CaptureProgress((10 - total / Wav.RATE).coerceAtLeast(0),
                        (blockPeak / 8192f).coerceIn(0f, 1f), input.description))
                }
            }
            check(peak >= PcmSignal.MIN_PEAK) { "No se ha detectado señal suficiente: la captura contiene silencio o un nivel casi nulo. Revisa el acceso al micrófono de Android, cierra otras apps de audio y habla cerca del teléfono." }
            wav = Wav.wrap(out.toByteArray())
            message = "Grabación de 10 s lista. Entrada: ${input.description}. Pulsa Escuchar grabación."
        } catch (t: Exception) { message = t.message ?: "No se pudo abrir el micrófono (${t.javaClass.simpleName})." }
        finally {
            runCatching { input?.stop() }
            runCatching { input?.release() }
            synchronized(this) { if (recorder === input) recorder = null }
        }
        synchronized(this) {
            if (current !== job) return
            try {
                val bytes = wav
                if (bytes != null) job.file.writeBytes(bytes) else job.file.delete()
            } catch (t: Exception) { job.file.delete(); message = "No se pudo guardar el audio temporal: ${t.message}" }
            current = null
            job.finished(message)
        }
    }
}
