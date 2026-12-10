package eu.euskera.prototype

import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.Locale

enum class TutorPhase { IDLE, LOADING_MODEL, GENERATING, DONE, CANCELLED, ERROR }
enum class TutorMode { EXPLAIN, ASK, CONVERSE, CORRECT }

data class TutorView(val phase: TutorPhase = TutorPhase.IDLE, val mode: TutorMode? = null, val text: String = "",
    val sources: List<String> = emptyList(), val message: String = "", val latency: String? = null,
    val warning: String? = null, val turn: Long = 0,
    /** ASK/EXPLAIN only: verbatim course fragments chosen for the doubt; empty = not covered. [text] stays empty. */
    val selection: List<TutorFragment>? = null)

/** UI-independent state machine for one screen. Memory only: no SQLite, no evaluation, no logs.
 * Every request gets a turn id; deltas and results of a turn that is no longer current are dropped.
 */
class TutorController(private val service: TutorService, private val scope: CoroutineScope,
    private val io: CoroutineDispatcher = Dispatchers.IO) {
    private val lock = Any()
    private val gate = TurnGate()
    private var job: Job? = null
    private val _view = MutableStateFlow(TutorView())
    private val _availability = MutableStateFlow<TutorAvailability?>(null)
    val view: StateFlow<TutorView> = _view
    val availability: StateFlow<TutorAvailability?> = _availability

    fun refresh(): Job = scope.launch {
        _availability.value = try { withContext(io) { service.availability() } }
        catch (e: Exception) { if (e is CancellationException) throw e; TutorAvailability.Unavailable("No se pudo comprobar el tutor local.") }
    }

    fun startRuntime(): Job {
        _availability.value = TutorAvailability.Loading
        synchronized(lock) { _view.value = TutorView(TutorPhase.LOADING_MODEL, message = "Cargando el modelo del tutor…") }
        return scope.launch {
            val result = try { withContext(io) { service.start() } }
            catch (e: Exception) { if (e is CancellationException) throw e
                TutorAvailability.Unavailable((e as? TutorFailure)?.userMessage ?: "No se pudo iniciar el tutor local.") }
            _availability.value = result
            synchronized(lock) { if (_view.value.phase == TutorPhase.LOADING_MODEL) _view.value = when (result) {
                TutorAvailability.Ready -> TutorView(message = "Tutor local listo.")
                is TutorAvailability.Unavailable -> TutorView(TutorPhase.ERROR, message = result.reason)
                else -> TutorView(TutorPhase.ERROR, message = "El tutor no terminó de cargar. Puedes reintentar.")
            } }
        }
    }

    /** Starts a new turn, superseding any running one. [onDone] runs only if the turn is still current. */
    /** Free generated text: only for CONVERSE and CORRECT, which the UI labels as AI output. */
    fun run(mode: TutorMode, request: TutorRequest, sources: List<String> = emptyList(),
        retryIfSpanish: ((Boolean) -> TutorRequest)? = null, onDone: (String) -> Unit = {}): Long {
        require(mode == TutorMode.CONVERSE || mode == TutorMode.CORRECT) { "ASK/EXPLAIN only show course fragments: use select()" }
        synchronized(lock) {
            job?.cancel()
            val turn = gate.next()
            _view.value = TutorView(TutorPhase.GENERATING, mode, sources = sources, message = "Generando…", turn = turn)
            job = launchTurn(turn, request, retryIfSpanish, onDone)
            return turn
        }
    }

    /** "Solo lo comprobado": the model output is parsed into fragment ids and then discarded. Neither its deltas
     * nor its final text are ever written to the view; only fragments of [context] can appear. */
    fun select(mode: TutorMode, request: TutorRequest, context: TutorContext, question: String? = null): Long {
        require(mode == TutorMode.ASK || mode == TutorMode.EXPLAIN)
        synchronized(lock) {
            job?.cancel()
            val turn = gate.next()
            _view.value = TutorView(TutorPhase.GENERATING, mode, message = "Buscando en el material del curso…", turn = turn)
            job = scope.launch {
                try {
                    val result = if (context.fragments.isEmpty()) null else withContext(io) { service.complete(request) { } }
                    val chosen = TutorSelector.choose(mode, result?.text, context, question)
                    synchronized(lock) {
                        if (gate.isCurrent(turn)) _view.value = TutorView(TutorPhase.DONE, mode, turn = turn, selection = chosen,
                            message = if (chosen.isEmpty()) TutorSelector.NOT_COVERED else "Fragmentos del curso encontrados.",
                            latency = result?.let(::latency))
                    }
                } catch (e: CancellationException) { throw e
                } catch (e: Exception) {
                    val message = (e as? TutorFailure)?.userMessage ?: "El tutor no respondió. Puedes reintentar."
                    synchronized(lock) { if (gate.isCurrent(turn)) _view.value = TutorView(TutorPhase.ERROR, mode, message = message, turn = turn) }
                }
            }
            return turn
        }
    }

    private fun launchTurn(turn: Long, request: TutorRequest, retryIfSpanish: ((Boolean) -> TutorRequest)?,
        onDone: (String) -> Unit): Job = scope.launch {
            try {
                var result = withContext(io) { service.complete(request) { delta -> append(turn, delta) } }
                var warning: String? = null
                if (retryIfSpanish != null && TutorPrompts.looksSpanish(result.text)) {
                    if (!reset(turn)) return@launch
                    result = withContext(io) { service.complete(retryIfSpanish(true)) { delta -> append(turn, delta) } }
                    if (TutorPrompts.looksSpanish(result.text)) warning = "El tutor ha respondido en español aunque se le pidió euskera."
                }
                val finished = synchronized(lock) {
                    if (!gate.isCurrent(turn)) false else {
                        _view.value = _view.value.copy(phase = TutorPhase.DONE, text = result.text, message = "Respuesta terminada.",
                            latency = latency(result), warning = warning); true
                    }
                }
                if (finished) onDone(result.text)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val message = (e as? TutorFailure)?.userMessage ?: "El tutor no respondió. Puedes reintentar."
                synchronized(lock) { if (gate.isCurrent(turn)) _view.value = _view.value.copy(phase = TutorPhase.ERROR, message = message) }
            }
    }

    fun cancel() = synchronized(lock) {
        gate.invalidate(); job?.cancel(); job = null
        if (_view.value.phase == TutorPhase.GENERATING)
            _view.value = _view.value.copy(phase = TutorPhase.CANCELLED, message = "Cancelado. La respuesta parcial no se guarda.")
    }

    fun clear() = synchronized(lock) { gate.invalidate(); job?.cancel(); job = null; _view.value = TutorView() }

    private fun append(turn: Long, delta: String) = synchronized(lock) {
        if (gate.isCurrent(turn)) _view.value = _view.value.copy(text = _view.value.text + delta)
    }
    private fun reset(turn: Long): Boolean = synchronized(lock) {
        if (gate.isCurrent(turn)) { _view.value = _view.value.copy(text = "", message = "Reintentando en euskera…"); true } else false
    }
    private fun latency(c: TutorCompletion): String {
        fun s(ms: Long) = String.format(Locale.forLanguageTag("es"), "%.1f s", ms / 1000.0)
        return listOfNotNull(c.firstTokenMillis?.let { "primer texto en ${s(it)}" }, "total ${s(c.totalMillis)}",
            c.generatedTokens?.let { "$it tokens" }).joinToString(" · ")
    }
}
