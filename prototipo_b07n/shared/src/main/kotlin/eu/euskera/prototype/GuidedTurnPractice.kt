package eu.euskera.prototype

import java.util.UUID

enum class TurnHelp(val label: String) {
    TURN("Al final del turno"), SESSION("Al final de la sesión"), NONE("Sin ayuda")
}
enum class TurnPhase { WRITING, REVIEW, COMPLETED, CANCELLED }
data class TurnKey(val sessionId: String, val index: Int)
data class TurnPrompt(val title: String, val instruction: String)
data class PracticeTurn(val prompt: TurnPrompt, val original: String)

/** Local writing scaffold, with no inference, evaluator, recorder, transport or persistence port.
 * A proposal depends only on the step and the learner's explicit choice, never on their wording.
 * Keys reject duplicate/stale UI actions across steps and sessions. All transitions are synchronous.
 */
@ConsistentCopyVisibility
data class GuidedTurnPractice private constructor(
    val sessionId: String,
    val help: TurnHelp,
    val phase: TurnPhase = TurnPhase.WRITING,
    val turns: List<PracticeTurn> = emptyList(),
    val choice: Int = 0
) {
    val key get() = TurnKey(sessionId, turns.size)
    val proposals get() = prompts.getOrNull(turns.size).orEmpty()
    val prompt get() = proposals.getOrNull(choice)
    val showHelp get() = when (help) {
        TurnHelp.TURN -> phase == TurnPhase.REVIEW || phase == TurnPhase.COMPLETED
        TurnHelp.SESSION -> phase == TurnPhase.COMPLETED
        TurnHelp.NONE -> false
    }
    fun choose(index: Int, expected: TurnKey): GuidedTurnPractice =
        if (expected == key && phase == TurnPhase.WRITING && index in proposals.indices) copy(choice = index) else this

    fun submit(original: String, expected: TurnKey): GuidedTurnPractice {
        if (expected != key || phase != TurnPhase.WRITING || original.isBlank() || original.length > MAX_RESPONSE) return this
        val next = turns + PracticeTurn(requireNotNull(prompt), original)
        return copy(turns = next, choice = 0, phase = if (next.size == prompts.size) TurnPhase.COMPLETED else TurnPhase.REVIEW)
    }
    fun advance(expected: TurnKey): GuidedTurnPractice =
        if (expected == key && phase == TurnPhase.REVIEW) copy(phase = TurnPhase.WRITING) else this

    fun cancel(): GuidedTurnPractice = copy(phase = TurnPhase.CANCELLED, turns = emptyList(), choice = 0)

    companion object {
        const val VERSION = "b23-guided-turns-1.0.0"
        const val MAX_RESPONSE = 2000
        const val TITLE = "Práctica guiada por turnos"
        const val NOTICE = "Consignas preescritas. No es conversación libre con IA. El sistema no interpreta ni corrige tus respuestas."
        const val GOAL = "Objetivo: presentarte y proponer un próximo encuentro en euskera con tus propias palabras."
        const val CONTEXT = "Situación: primer día en un taller, como en la lectura B20. Practicas con una persona que acabas de conocer y propones volver a veros al salir. Tú decides los datos y puedes cambiarlos."
        const val HELP_NOTICE = "Ayuda de consulta, sin evaluación de tu respuesta. Las fichas B22 respaldan presentaciones e identificación; no cubren cómo acordar lugares u horarios. Una duda sin respaldo queda sin resolver, no como error confirmado."
        val prompts = listOf(
            listOf(TurnPrompt("Presentarte", "Saluda y di cómo quieres presentarte a la otra persona. Usa datos reales o inventados.")),
            listOf(TurnPrompt("Conocer a la otra persona", "Pregunta por la otra persona. Puedes retomar tu presentación anterior."),
                TurnPrompt("Contar algo de ti", "Añade algo de ti que ayude a iniciar el encuentro. Decide tú qué contar.")),
            listOf(TurnPrompt("Proponer un encuentro", "Propón un lugar y un momento para volver a veros al salir del taller."),
                TurnPrompt("Pedir una propuesta", "Pregunta dónde o cuándo podríais volver a veros. Puedes dejar alternativas abiertas.")),
            listOf(TurnPrompt("Concretar y despedirte", "Relee lo que escribiste. Concreta tu propuesta y despídete; no se presupone que otra persona la haya aceptado."),
                TurnPrompt("Cambiar el plan", "Retoma tu propuesta anterior, cambia un dato del encuentro y despídete."))
        )
        fun start(help: TurnHelp = TurnHelp.SESSION) = GuidedTurnPractice(UUID.randomUUID().toString(), help)
    }
}
