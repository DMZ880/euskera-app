package eu.euskera.prototype

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.pointer.*
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import eu.euskera.prototype.content.ContentRepository
import eu.euskera.prototype.content.Lesson
import kotlinx.coroutines.*
import java.time.Instant
import java.util.Locale

val LocalStudyActivity = staticCompositionLocalOf<StudyActivityTracker?> { null }

@Composable fun ProgressPanel(store: Store, content: ContentRepository, assessment: AssessmentService?, revision: Int,
    onChanged: () -> Unit, showDashboard: Boolean = false, onPractice: (Lesson) -> Unit) {
    val service = remember(store, content, assessment) { ProgressDashboardService(SqliteProgressRepository(store),
        AdaptivePlanService(content, SqliteProgressRepository(store), assessment), assessment) }
    val open = showDashboard
    var report by remember { mutableStateOf<Pair<ProgressDashboard, AvailablePlan>?>(null) }
    var status by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val tracker = LocalStudyActivity.current
    var withdrawal by remember { mutableStateOf<String?>(null) }
    var details by remember { mutableStateOf(false) }
    fun load() {
        scope.launch {
            try { report = withContext(Dispatchers.IO) { service.calculate(Instant.now()) }; status = "" }
            catch (_: Exception) { status = "No se pudo leer el progreso. Puedes seguir estudiando."; report = null }
        }
    }
    LaunchedEffect(open, revision) { if (open) load() }
    LaunchedEffect(showDashboard) { if(showDashboard) tracker?.pause() }
    if (open) {
        StudyHeading("Progreso", "Últimos 30 días.")
        if (status.isNotEmpty()) Text(status)
        tracker?.failure?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        report?.let { (d, available) ->
            fun label(name: String) = Modifier.semantics { contentDescription = name }
            val seconds = d.activeByDate.values.sum() / 1000
            val recall = d.observedRecall
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val side = maxWidth >= 640.dp
                @Composable fun time(m: Modifier) = ProgressTile(StudyPalette.toneFor(0), "Tiempo de estudio", m) {
                    Text(if (d.measuredIntervals == 0) "Sin medir" else studyTime(seconds), label("Tiempo activo de progreso"),
                        style = MaterialTheme.typography.displaySmall.copy(fontFamily = StudyPoster))
                    Text(if (d.measuredIntervals == 0) "Actívalo con «Medir el tiempo» en una unidad."
                        else "${d.activeByDate.size} ${if (d.activeByDate.size == 1) "día" else "días"} con estudio medido")
                }
                @Composable fun memory(m: Modifier) = ProgressTile(StudyPalette.toneFor(2), "Palabras que recuerdas", m) {
                    Text(recall.fraction?.let { String.format(Locale.ROOT, "%.0f %%", it * 100) } ?: "—",
                        style = MaterialTheme.typography.displaySmall.copy(fontFamily = StudyPoster))
                    Text(if (recall.fraction == null) "Faltan repasos: ${recall.samples} de 5" else "${recall.successes} de ${recall.samples} repasos recordados",
                        label("Retención observada"))
                }
                if (side) Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) { time(Modifier.weight(1f)); memory(Modifier.weight(1f)) }
                else Column(verticalArrangement = Arrangement.spacedBy(12.dp)) { time(Modifier.fillMaxWidth()); memory(Modifier.fillMaxWidth()) }
            }
            available.plan.choices.firstOrNull()?.let { choice ->
                StudyCard {
                    Text("Conviene practicar", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(choice.title, label("Refuerzo de progreso"), style = MaterialTheme.typography.headlineSmall)
                    Text(choice.reason, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FocusButton(onClick = { available.lessons[choice.activityId]?.let { onPractice(it) } },
                        Modifier.heightIn(min = 48.dp).semantics { contentDescription = "Practicar desde progreso" }) { Text("Practicar") }
                }
            }
            StudyCard {
                Text("Por destreza", style = MaterialTheme.typography.titleLarge)
                d.skills.forEachIndexed { index, s ->
                    val name = ASSESSMENT_SKILL_LABELS.getValue(s.skill)
                    val share = if (s.availableTasks == 0) 0f else s.practicedTasks.toFloat() / s.availableTasks
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(name, fontWeight = FontWeight.SemiBold)
                            // An empty bar and «0 de 0 tareas» say nothing: shown only when the units map tasks to this skill.
                            if (s.availableTasks > 0)
                                Text("${s.practicedTasks} de ${s.availableTasks} tareas", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (s.availableTasks > 0) LinearProgressIndicator(progress = { share }, modifier = Modifier.fillMaxWidth().height(10.dp),
                            color = StudyPalette.toneFor(index + 3).background, trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            strokeCap = androidx.compose.ui.graphics.StrokeCap.Round, gapSize = 0.dp, drawStopIndicator = {})
                        // The skill name is already the row title just above.
                        val line = "${count(s.attempts, "intento", "intentos")} · ${s.recentIndependent} sin ayudas · ${count(s.rejected, "fallo", "fallos")}" +
                            (if (s.pending > 0) " · ${s.pending} pendientes" else "")
                        Text(line, label("Progreso ${s.skill}"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            val disputable = available.observations.filter { it.confirmed && !it.retracted && it.outcome == "rejected" && it.at <= d.at }
            FocusTextButton(onClick = { details = !details }, Modifier.semantics { contentDescription = "Detalle del progreso" }) {
                Text(if (details) "Ocultar detalle" else "Ver detalle", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (details) Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                @Composable fun small(text: String) = Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                small("Del ${d.from.atZone(java.time.ZoneId.of(d.zone)).toLocalDate()} al ${d.at.atZone(java.time.ZoneId.of(d.zone)).toLocalDate()} (${d.zone}). Sin nota ni nivel.")
                d.activeByDate.forEach { (date, ms) -> small("$date: ${studyTime(ms / 1000)}") }
                // Reserved assessment bank: technical counts, kept in the detail so the main view stays short.
                d.assessment?.skills?.forEach { s ->
                    Text("${ASSESSMENT_SKILL_LABELS.getValue(s.skill)} reservada: ${s.freshIndependent} muestras nuevas admisibles; ${s.samples} enviadas históricas; ${s.pending} pendientes.",
                        label("Progreso reservado ${s.skill}"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                small("Memoria estimada (FSRS): " + (d.meanPrediction?.takeIf { d.predictionSamples >= 5 }?.let { String.format(Locale.ROOT, "%.0f %%", it * 100) }
                    ?: "faltan tarjetas (mínimo 5)") + ", ${d.predictionSamples} tarjetas.")
                d.skills.forEach { s ->
                    val transfer = s.transfer.fraction?.let { String.format(Locale.ROOT, "%.0f %%", it * 100) } ?: "faltan datos"
                    small("${ASSESSMENT_SKILL_LABELS.getValue(s.skill)}: tareas nuevas acertadas $transfer (${s.transfer.successes}/${s.transfer.samples}); " +
                        "${s.repeated} repeticiones; ${s.assistedOrUnknown} con ayudas; ${s.retracted} correcciones retiradas.")
                }
                if (d.unmappedAttempts > 0) small("Intentos sin tarea actual: ${d.unmappedAttempts}.")
                if (disputable.isNotEmpty()) {
                    small("Si crees que una corrección está mal, puedes retirarla: deja de contar como fallo.")
                    disputable.forEach { e ->
                        FocusTextButton(onClick = { withdrawal = e.eventId }, label("Impugnar corrección ${e.eventId}")) {
                            Text("Retirar la corrección del ${e.at.atZone(java.time.ZoneId.of(d.zone)).toLocalDate()}") }
                    }
                }
            }
        }
    }
    withdrawal?.let { id -> AlertDialog(onDismissRequest = { withdrawal = null }, title = { Text("Retirar esta corrección") },
        text = { Text("El intento se conserva, pero queda pendiente: no cuenta como fallo ni pide refuerzo.") },
        confirmButton = { FocusTextButton(onClick = { withdrawal = null; scope.launch {
            try { withContext(Dispatchers.IO) { service.retract(id, Instant.now()) }; onChanged(); load() }
            catch (_: Exception) { status = "No se pudo retirar la corrección." }
        } }) { Text("Retirar corrección") } }, dismissButton = { FocusTextButton(onClick = { withdrawal = null }) { Text("Cancelar") } }) }
}

private fun count(n: Int, one: String, many: String) = "$n ${if (n == 1) one else many}"

/** Study time for people: «1 h 5 min», «12 min 30 s» or «40 s». */
fun studyTime(seconds: Long): String = when {
    seconds >= 3600 -> "${seconds / 3600} h ${(seconds / 60) % 60} min"
    seconds >= 60 -> "${seconds / 60} min ${seconds % 60} s"
    else -> "$seconds s"
}

/** One figure on a unit colour, with a caption above and a line below. */
@Composable private fun ProgressTile(tone: StudyPalette.UnitTone, caption: String, modifier: Modifier, body: @Composable ColumnScope.() -> Unit) {
    Surface(color = tone.background, contentColor = tone.ink, shape = MaterialTheme.shapes.large, modifier = modifier) {
        Column(Modifier.padding(horizontal = 24.dp, vertical = 20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(caption, color = tone.accent, fontWeight = FontWeight.Bold)
            body()
        }
    }
}

/** Observe interaction presence only. No event payload is persisted or retained. */
fun Modifier.studyActivity(tracker: StudyActivityTracker?) = onPreviewKeyEvent { tracker?.signal(); false }
    .pointerInput(tracker) {
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                if (event.type == PointerEventType.Press || event.type == PointerEventType.Scroll) tracker?.signal()
            }
        }
    }
