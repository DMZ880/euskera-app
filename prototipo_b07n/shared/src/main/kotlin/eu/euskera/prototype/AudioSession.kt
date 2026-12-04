package eu.euskera.prototype

import eu.euskera.prototype.content.ContentFiles
import java.io.File

enum class CaptureState { IDLE, AWAITING_PERMISSION, RECORDING, READY, ERROR, CANCELLED, SUSPENDED, CLOSED }
data class AudioSessionState(val capture: CaptureState = CaptureState.IDLE,
    val message: String = "Micrófono cerrado. Grabación temporal de hasta 10 s.",
    val progress: CaptureProgress? = null, val playback: PlaybackSnapshot = PlaybackSnapshot(), val speed: Float = 1f)

/** One screen owns one private temporary directory. No persistence port, network or library API.
 * Generation checks suppress late callbacks, including permission results after suspension.
 */
class AudioSession(private val audio: AudioPort, private val directory: File) : AutoCloseable {
    private var epoch = 0L
    private val callbacks = java.util.concurrent.ConcurrentLinkedQueue<() -> Unit>()
    private var closed = false
    private var referenceLoader: (() -> ByteArray)? = null
    private var value = AudioSessionState()
    private val recording = File(directory, "recording.wav")
    private val reference = File(directory, "reference.wav")
    val speeds get() = audio.speeds
    init {
        require(directory.absoluteFile == directory.canonicalFile) { "TEMP_PATH" }
        require(directory.mkdirs() || directory.isDirectory) { "TEMP_DIRECTORY" }
        ContentFiles.verify(directory)
        clean() // Recover leftovers after an abrupt process death; never resume a capture.
    }
    private fun clean() = removeAudioTemporaries(directory)
    @Synchronized fun state(): AudioSessionState {
        while (true) { val next = callbacks.poll() ?: break; next() }
        if (!closed) value = value.copy(playback = audio.playback())
        return value
    }
    @Synchronized fun selectSpeed(speed: Float) {
        check(!closed); require(speed in setOf(.75f, 1f, 1.25f) && speed in speeds) { "Velocidad no disponible en esta plataforma." }
        check(value.capture !in setOf(CaptureState.RECORDING, CaptureState.AWAITING_PERMISSION))
        // Selection applies to the next start. Do not silently restart a paused clip.
        audio.stop(); value = value.copy(speed = speed, playback = audio.playback())
    }
    @Synchronized fun record() {
        check(!closed)
        epoch++; val token = epoch
        audio.stop(); referenceLoader = null
        try { clean() } catch (e: Exception) {
            value = value.copy(capture = CaptureState.ERROR, message = "No se pudo limpiar el audio temporal; vuelve a intentar borrar."); return
        }
        value = value.copy(capture = CaptureState.AWAITING_PERMISSION, progress = null, message = "Esperando permiso de micrófono. Puedes cancelar.")
        try {
            audio.record(recording, { message -> callbacks.add {
                if (!closed && epoch == token) {
                    val invalidFile = recording.exists()
                    val ready = runCatching { LocalWav.captureSignal(LocalWav.read(recording)) }.getOrDefault(false)
                    if (!ready) {
                        try { clean() } catch (e: Exception) {
                            value = value.copy(capture = CaptureState.ERROR, progress = null, message = "No se pudo borrar el audio temporal."); return@add
                        }
                    }
                    value = value.copy(capture = if (ready) CaptureState.READY else CaptureState.ERROR, progress = null,
                        message = if (ready) "Grabación temporal lista. Se detectó señal; no se ha comprobado voz ni pronunciación." else if (invalidFile) "Captura inválida o sin señal suficiente; se ha eliminado." else message)
                }
            } }, { p -> callbacks.add {
                if (!closed && epoch == token) value = value.copy(capture = CaptureState.RECORDING, progress = p,
                    message = "Grabando · ${10 - p.secondsRemaining}/10 s · ${p.input}")
            } })
        } catch (e: Exception) { runCatching { clean() }; value = value.copy(capture = CaptureState.ERROR, message = "No se pudo iniciar el micrófono: ${e.javaClass.simpleName}") }
    }
    /** A loader revalidates the content authority and returns snapshot bytes on EVERY start. */
    @Synchronized fun playReference(loader: () -> ByteArray) = play {
        val bytes = loader(); LocalWav.validate(bytes); reference.writeBytes(bytes); referenceLoader = loader; reference
    }
    @Synchronized fun playRecording() = play {
        check(value.capture == CaptureState.READY) { "No hay grabación temporal lista." }
        LocalWav.read(recording); referenceLoader = null; recording
    }
    private fun play(source: () -> File) {
        check(!closed)
        check(value.capture !in setOf(CaptureState.RECORDING, CaptureState.AWAITING_PERMISSION)) { "Espera a que termine la captura o cancélala." }
        try { audio.stop(); audio.play(source(), value.speed); value = value.copy(message = "Reproducción local · ${value.speed}×") }
        catch (e: Exception) { audio.stop(); value = value.copy(message = "No se pudo reproducir: ${e.message?.take(160)}") }
    }
    @Synchronized fun pauseOrResume() {
        check(!closed)
        try {
            when (audio.playback().state) { PlaybackState.PLAYING -> audio.pause(); PlaybackState.PAUSED -> {
                referenceLoader?.let { loader -> check(loader().contentEquals(LocalWav.read(reference))) { "La referencia ya no está disponible o ha cambiado." } }
                audio.resume()
            }; else -> return }
        } catch (e: Exception) { audio.stop(); value = value.copy(message = "Reproducción interrumpida: ${e.javaClass.simpleName}") }
    }
    @Synchronized fun stopPlayback() { if (!closed && value.capture !in setOf(CaptureState.RECORDING, CaptureState.AWAITING_PERMISSION)) audio.stop() }
    @Synchronized fun cancel(suspended: Boolean = false) {
        if (closed) return
        epoch++; audio.stop(); callbacks.clear(); referenceLoader = null
        try { clean(); value = value.copy(capture = if (suspended) CaptureState.SUSPENDED else CaptureState.CANCELLED,
            progress = null, playback = audio.playback(), message = "Audio detenido; grabación temporal eliminada. Para grabar de nuevo, confirma otra vez.") }
        catch (e: Exception) { value = value.copy(capture = CaptureState.ERROR, message = "No se pudo eliminar el temporal; vuelve a intentar borrar.") }
    }
    @Synchronized override fun close() {
        if (closed) return
        cancel(); audio.close(); closed = true; value = value.copy(capture = CaptureState.CLOSED)
    }
}

/** Deletes only known session files, including legacy B12 leftovers after an abrupt exit. */
internal fun removeAudioTemporaries(directory: File) {
    if (!directory.exists()) return
    ContentFiles.verify(directory)
    check(directory.isDirectory)
    for (name in listOf("recording.wav", "reference.wav")) {
        val file = File(directory, name)
        if (file.exists()) { ContentFiles.verify(file); check(file.isFile && file.delete()) { "TEMP_DELETE_FAILED" } }
    }
}
