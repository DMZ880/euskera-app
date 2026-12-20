package eu.euskera.prototype

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.foundation.background
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.Locale

/** Port for the optional Basque synthetic voice (Bloque 3). Shared code has no process APIs; Android keeps
 * [UnavailableSpeech]. Nothing synthesized is persisted: clips live in a temporary folder of the session. */
sealed interface SpeechAvailability {
    data object Ready : SpeechAvailability
    data class Unavailable(val reason: String) : SpeechAvailability
}

class SpeechFailure(val userMessage: String, cause: Throwable? = null) : Exception(userMessage, cause)

interface SpeechSynthesizer : AutoCloseable {
    fun availability(): SpeechAvailability
    /** Already normalized Basque text → WAV in the local profile (PCM16 mono 16 kHz, ≤ 30 s). Cancellable. */
    suspend fun synthesize(text: String): ByteArray
    override fun close() {}
}

object UnavailableSpeech : SpeechSynthesizer {
    const val REASON = "La voz de lectura solo está disponible en la aplicación de Windows."
    override fun availability() = SpeechAvailability.Unavailable(REASON)
    override suspend fun synthesize(text: String): ByteArray = throw SpeechFailure(REASON)
}

enum class SpeechPhase { IDLE, PREPARING, PLAYING, ERROR }
data class SpeechView(val phase: SpeechPhase = SpeechPhase.IDLE, val key: String? = null, val message: String = "",
    val notice: Boolean = false, val firstClipMillis: Long? = null)

/** One player for the whole window: a new phrase replaces the previous one; [stop] cancels synthesis and audio.
 * Playback reuses [AudioSession] (B13) on its own temporary directory, so cancellation and clean-up are the same. */
class SpeechController(private val service: SpeechSynthesizer, private val session: AudioSession,
    private val scope: CoroutineScope, private val io: CoroutineDispatcher = Dispatchers.IO, private val pollMillis: Long = 40) {
    companion object {
        const val NOTICE = "Voz sintética (Antton, generada por ordenador): puede pronunciar algo mal. No es la grabación de una persona."
    }
    private val lock = Any()
    private var job: Job? = null
    private var noticeShown = false
    private val _view = MutableStateFlow(SpeechView())
    val view: StateFlow<SpeechView> = _view

    /** Starts reading [text], or stops it if that same text is already being read. */
    fun toggle(text: String) { synchronized(lock) {
        if (_view.value.key == text && _view.value.phase in setOf(SpeechPhase.PREPARING, SpeechPhase.PLAYING)) stop() else speak(text)
    } }

    fun speak(text: String): Job = synchronized(lock) {
        job?.cancel()
        val notice = !noticeShown; noticeShown = true
        _view.value = SpeechView(SpeechPhase.PREPARING, text, "Preparando la voz…", notice)
        scope.launch {
            val started = System.nanoTime()
            try {
                val availability = withContext(io) { service.availability() }
                if (availability is SpeechAvailability.Unavailable) throw SpeechFailure(availability.reason)
                val pieces = BasqueSpeechText.chunks(BasqueSpeechText.normalize(text))
                if (pieces.isEmpty()) throw SpeechFailure("No hay texto que leer.")
                var next: Deferred<ByteArray> = async(io) { service.synthesize(pieces[0]) }
                for (i in pieces.indices) {
                    val wav = next.await()
                    if (i + 1 < pieces.size) { val piece = pieces[i + 1]; next = async(io) { service.synthesize(piece) } }
                    ensureActive()
                    withContext(io) { session.playReference { wav } }
                    val first = if (i == 0) (System.nanoTime() - started) / 1_000_000 else null
                    update { if (first != null) it.copy(phase = SpeechPhase.PLAYING, message = "Reproduciendo · voz sintética", firstClipMillis = first)
                        else it.copy(phase = SpeechPhase.PLAYING) }
                    awaitEnd()
                }
                update { it.copy(phase = SpeechPhase.IDLE, message = "Lectura terminada" +
                    (it.firstClipMillis?.let { ms -> String.format(Locale.forLanguageTag("es"), " · empezó en %.1f s", ms / 1000.0) } ?: "")) }
            } catch (e: CancellationException) { throw e
            } catch (e: Exception) {
                withContext(NonCancellable + io) { session.stopPlayback() }
                update { it.copy(phase = SpeechPhase.ERROR, message = (e as? SpeechFailure)?.userMessage ?: "No se pudo leer en voz alta. El estudio sigue igual.") }
            } finally {
                // A clip that started after cancellation must not keep playing, unless a newer phrase is already playing.
                val me = coroutineContext[Job]
                if (!isActive) withContext(NonCancellable + io) { synchronized(lock) {
                    if (job == null || job === me || _view.value.phase != SpeechPhase.PLAYING) session.stopPlayback()
                } }
            }
        }.also { job = it }
    }

    private suspend fun awaitEnd() {
        while (true) {
            val playback = withContext(io) { session.state().playback }
            when (playback.state) {
                PlaybackState.PLAYING, PlaybackState.PAUSED -> delay(pollMillis)
                PlaybackState.COMPLETED -> return
                PlaybackState.STOPPED -> throw SpeechFailure("No se pudo reproducir la voz (salida de audio no disponible o detenida).")
                PlaybackState.ERROR -> throw SpeechFailure(playback.error ?: "No se pudo abrir la salida de audio.")
            }
        }
    }

    /** Only the job that is still current may change the view. */
    private fun CoroutineScope.update(change: (SpeechView) -> SpeechView) = synchronized(lock) {
        if (job === coroutineContext[Job]) _view.value = change(_view.value)
    }

    /** Playback speed for the next phrase (0.75, 1 or 1.25, as the audio port allows); stops what is playing. */
    val speeds: Set<Float> get() = session.speeds
    fun selectSpeed(speed: Float) = synchronized(lock) { stop(); session.selectSpeed(speed) }

    fun stop() = synchronized(lock) {
        job?.cancel(); job = null
        session.stopPlayback()
        if (_view.value.phase != SpeechPhase.ERROR) _view.value = _view.value.copy(phase = SpeechPhase.IDLE, message = "Lectura detenida.")
    }

    fun close() = synchronized(lock) { job?.cancel(); job = null; session.close(); service.close() }
}

/** Supplied by the Windows host; elsewhere no speaker buttons are shown. */
val LocalSpeech = staticCompositionLocalOf<SpeechController?> { null }

/** Speaker button for one Basque text. Never blocks studying: a missing voice only shows what is missing. */
@Composable fun SpeakButton(speech: SpeechController?, text: String, what: String) {
    if (speech == null || text.isBlank()) return
    val view by speech.view.collectAsState()
    val mine = view.key == text
    val busy = mine && view.phase in setOf(SpeechPhase.PREPARING, SpeechPhase.PLAYING)
    val color = MaterialTheme.colorScheme.primary
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        // The same small round loudspeaker beside every Basque phrase; a square while it plays, to stop it.
        androidx.compose.material3.OutlinedIconButton(onClick = { speech.toggle(text) },
            modifier = Modifier.focusOutline().size(44.dp).semantics { contentDescription = if (busy) "Parar la lectura de $what" else "Escuchar $what con voz sintética" },
            border = androidx.compose.foundation.BorderStroke(1.5.dp, color),
            colors = IconButtonDefaults.outlinedIconButtonColors(contentColor = color)) {
            if (busy) Box(Modifier.size(12.dp).background(color)) else SpeakerIcon(color, Modifier.clearAndSetSemantics { })
        }
        if (mine && view.message.isNotEmpty()) Text(view.message, Modifier.announced().semantics { contentDescription = "Voz: ${view.message}" },
            style = MaterialTheme.typography.bodySmall, color = if (view.phase == SpeechPhase.ERROR) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant)
        if (mine && view.notice) Text(SpeechController.NOTICE, style = MaterialTheme.typography.bodySmall)
    }
}
