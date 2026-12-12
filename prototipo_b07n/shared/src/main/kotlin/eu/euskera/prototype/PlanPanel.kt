package eu.euskera.prototype

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import eu.euskera.prototype.content.*
import kotlinx.coroutines.*
import java.time.Instant

private const val PLAN_ATTEMPTS = 3
private const val PLAN_RETRY_PAUSE_MS = 400L

/** View only. The session focus is deliberately transient and never resets learning history. */
@Composable fun PlanPanel(store: Store, content: ContentRepository, revision: Int, busy: Boolean, assessment: AssessmentService? = null, onChoose: (Lesson) -> Unit) {
    val progress = remember(store) { SqliteProgressRepository(store) }
    val service = remember(content, progress, assessment) { AdaptivePlanService(content, progress, assessment) }
    var details by remember { mutableStateOf(false) }
    var available by remember { mutableStateOf<AvailablePlan?>(null) }
    var message by remember { mutableStateOf("Calculando el plan local…") }
    var focus by remember { mutableStateOf<String?>(null) }
    var refresh by remember { mutableStateOf(0) }
    LaunchedEffect(service, revision, refresh, focus) {
        // A transient failure (for example the store being busy right after an answer is saved) must not leave the
        // panel without a plan: retry a few times with a short pause and only then show the error. The last
        // exception class is printed to stderr (never its message or any learner data) so a failure is traceable.
        var failure: Exception? = null
        for (attempt in 1..PLAN_ATTEMPTS) {
            try {
                val result = withContext(Dispatchers.IO) {
                    val at = Instant.now()
                    val due = CardReviewService(SqliteVocabularyRepository(store), progress).session(at, 1) { card ->
                        runCatching {
                            val l = content.open(PackageRef(card.packageId, card.packageVersion), eu.euskera.prototype.evaluation.ContentRef(card.unitId, card.unitVersion))
                            l.manifestSha256 == card.manifestSha256 && content.vocabulary(l, card.stepId).any { e -> e.id == card.entryId && e.senses.any { it.id == card.senseId } }
                        }.getOrDefault(false)
                    }.pending
                    service.calculate(at, due, focus)
                }
                available = result
                message = if (result.plan.choices.isEmpty()) "Evidencia insuficiente: no hay actividades admitidas. El piloto A1 sigue en cuarentena." else "Plan calculado con tu historial local."
                failure = null
                break
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                failure = e
                if (attempt < PLAN_ATTEMPTS) delay(PLAN_RETRY_PAUSE_MS * attempt)
            }
        }
        failure?.let {
            System.err.println("PLAN_UNAVAILABLE: ${it::class.qualifiedName} after $PLAN_ATTEMPTS attempts")
            available = null
            message = "No se pudo calcular el plan. Puedes usar las lecciones admitidas; tu progreso se conserva."
        }
    }
    Text("Qué practicar ahora", style = MaterialTheme.typography.titleMedium)
    Text(message)
    available?.let { result ->
        val plan = result.plan
        plan.choices.firstOrNull()?.let { choice ->
            Text(choice.title, Modifier.semantics { contentDescription = "Actividad del plan: ${choice.title}" })
            Text(choice.reason, Modifier.semantics { contentDescription = "Motivo del plan: ${choice.reason}" })
            FocusButton(onClick = { onChoose(result.lessons.getValue(choice.activityId)) }, enabled = !busy,
            modifier = Modifier.semantics { contentDescription = "Practicar recomendación" }) { Text("Practicar recomendación") }
        }
        Text("También puedes elegir otra lectura o priorizar una destreza. Tu progreso se conserva.")
        plan.choices.drop(1).forEach { choice ->
            FocusTextButton(onClick = { onChoose(result.lessons.getValue(choice.activityId)) }, enabled = !busy) { Text("Otra actividad: ${choice.title}") }
        }
        FocusTextButton(onClick = { focus = null }, enabled = !busy) { Text("Plan equilibrado") }
        val labels = mapOf("reading" to "lectura", "listening" to "escucha", "writing" to "escritura", "speaking" to "expresión oral", "interaction" to "interacción")
        result.lessons.values.flatMap { it.skillsByStep.values.flatten() }.distinct().sorted().forEach { skill ->
            FocusTextButton(onClick = { focus = skill }, enabled = !busy) { Text("Priorizar ${labels[skill] ?: skill}${if (focus == skill) " ✓" else ""}") }
        }
        FocusTextButton(onClick={ details=!details }) { Text(if(details) "Ocultar fundamento del plan" else "Ver en qué se basa el plan") }
        if(details) {
            Text("Ajuste solo para esta sesión. Referencia: ${plan.at}")
            plan.choices.forEach { choice ->
                Text(choice.title, style = MaterialTheme.typography.labelLarge)
                plan.evidence[choice.activityId].orEmpty().forEach { s ->
                    Text("${labels[s.skill] ?: s.skill}: ${s.accepted} aceptados, ${s.rejected} rechazados, ${s.pending} pendientes; ${s.assistedOrUnknown} con ayudas o ayudas desconocidas. Ocasiones ≥80 %: ${s.occasions}. ${if (s.ready) "Umbral provisional alcanzado" else "Evidencia insuficiente para avance recomendado"}.")
                }
            }
            plan.diagnostics.forEach { Text(it) }
        }
        Text(plan.levelMessage)
        Text("Complemento opcional: ${plan.dueCards} tarjetas pendientes al calcular; su fuente debe estar disponible para repasarlas. Abre Repaso y combina con práctica; FSRS no mide dominio lingüístico.")
    }
    FocusTextButton(onClick = { refresh++ }, enabled = !busy, modifier = Modifier.semantics { contentDescription = "Actualizar plan" }) { Text("Actualizar plan") }
}
