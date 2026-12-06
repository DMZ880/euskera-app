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
import eu.euskera.prototype.content.ContentRepository
import eu.euskera.prototype.content.Lesson
import kotlinx.coroutines.*
import java.time.Instant
import java.util.Locale

val LocalStudyActivity = staticCompositionLocalOf<StudyActivityTracker?> { null }

@Composable fun ProgressPanel(store: Store, content: ContentRepository, assessment: AssessmentService?, revision: Int,
    onChanged: () -> Unit, onPractice: (Lesson) -> Unit) {
    val service = remember(store, content, assessment) { ProgressDashboardService(SqliteProgressRepository(store),
        AdaptivePlanService(content, SqliteProgressRepository(store), assessment), assessment) }
    var open by remember { mutableStateOf(false) }
    var report by remember { mutableStateOf<Pair<ProgressDashboard, AvailablePlan>?>(null) }
    var status by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val tracker = LocalStudyActivity.current
    var measuring by remember { mutableStateOf(false) }
    var withdrawal by remember { mutableStateOf<String?>(null) }
    fun load() {
        busy = true
        scope.launch {
            try { report = withContext(Dispatchers.IO) { service.calculate(Instant.now()) }; status = "" }
            catch (_: Exception) { status = "No se pudo leer el progreso. Puedes continuar estudiando."; report = null }
            finally { busy = false }
        }
    }
    LaunchedEffect(open, revision) { if (open) load() }
    FocusTextButton(onClick = { tracker?.pause(); measuring = false; open = !open },
        Modifier.semantics { contentDescription = "Abrir progreso" }) { Text(if (open) "Cerrar progreso" else "Progreso") }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FocusOutlinedButton(onClick = { if (measuring) tracker?.pause() else tracker?.start(); measuring = !measuring },
            Modifier.semantics { contentDescription = "Medición de estudio" }) { Text(if (measuring) "Pausar medición" else "Iniciar medición de estudio") }
    }
    Text("Medición local opcional: solo interacción en lecciones, tarjetas o evaluaciones, en primer plano; se corta tras 60 s sin actividad. Pausa al dejar de estudiar. No mide comprensión ni lectura pasiva prolongada.")
    if (open) {
        Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Progreso", style = MaterialTheme.typography.titleLarge)
            FocusTextButton(onClick = { load() }, enabled = !busy) { Text("Actualizar progreso") }
            if (status.isNotEmpty()) Text(status)
            report?.let { (d, available) ->
                fun label(name: String) = Modifier.semantics { contentDescription = name }
                fun rate(r: ObservedRate) = if (r.fraction == null) "Datos insuficientes (${r.successes}/${r.samples} muestras; mínimo 5)"
                    else "${String.format(Locale.ROOT, "%.0f", r.fraction!! * 100)} % (${r.successes}/${r.samples})"
                Text("Periodo: ${d.from} a ${d.at} (30 días). Fechas de estudio: ${d.zone}. Sin nota global, nivel asignado ni certificado.")
                val duration = if (d.measuredIntervals == 0) "Sin medición de tiempo activo" else
                    "Tiempo activo medido: ${d.activeByDate.values.sum() / 1000} s"
                Text(duration, label("Tiempo activo de progreso"))
                if (d.measuredIntervals > 0) {
                    val seconds = d.activeByDate.values.sum() / 1000
                    Text("Equivale a ${seconds / 3600} h ${(seconds / 60) % 60} min ${seconds % 60} s en este periodo.")
                }
                Text("Los historiales anteriores sin señal verificable no permiten conocer minutos de estudio. Se unen los intervalos solapados.")
                d.activeByDate.forEach { (date, ms) -> Text("$date: ${ms / 1000} s") }
                tracker?.failure?.let { Text(it) }
                Text("Recuerdo diferido observado: ${rate(d.observedRecall)}", label("Retención observada"))
                Text("Base: autorreportes B15 tras ≥24 h desde el repaso anterior de la misma tarjeta; las muestras pueden repetir tarjeta. Otra vez = no recordado; Difícil/Bien/Fácil = recordado. El primer repaso y los intradía se excluyen. No es corrección lingüística.")
                Text("Predicción FSRS actual: " + (d.meanPrediction?.takeIf { d.predictionSamples >= 5 }?.let { String.format(Locale.ROOT, "%.0f %%", it * 100) } ?: "Datos insuficientes para un resumen; mínimo 5 tarjetas") +
                    " (${d.predictionSamples} tarjetas). Modelo de memoria, separado de observación y dominio B17. La retención objetivo 90 % es configuración, no un resultado.")
                Text("Cobertura de tareas del catálogo de práctica disponible; no representa todo A1. Intentos de práctica sin vínculo actual verificable: ${d.unmappedAttempts}.")
                d.skills.forEach { s ->
                    Text("${ASSESSMENT_SKILL_LABELS.getValue(s.skill)}: ${s.attempts} intentos en el periodo; ${s.recentIndependent} independientes confirmados; " +
                        "${s.assistedOrUnknown} con ayudas/desconocidas; ${s.pending} pendientes; ${s.rejected} rechazos confirmados; ${s.retracted} correcciones retiradas. " +
                        "Tareas practicadas en el historial vinculado: ${s.practicedTasks}; disponibles: ${s.availableTasks}. Última evidencia de práctica: ${s.lastAt ?: "sin muestras"}.", label("Progreso ${s.skill}"))
                    Text("Tareas nuevas de transferencia: ${rate(s.transfer)}. Repeticiones de tareas conocidas: ${s.repeated}. " +
                        "Primer contacto registrado, independiente y confirmado; no prueba desconocimiento fuera de la app.")
                }
                d.assessment?.skills?.forEach { s ->
                    Text("${ASSESSMENT_SKILL_LABELS.getValue(s.skill)} reservada: ${s.freshIndependent} muestras nuevas admisibles; ${s.samples} enviadas históricas; ${s.pending} pendientes. Última: ${s.lastAt ?: "sin muestras"}.",
                        label("Progreso reservado ${s.skill}"))
                }
                Text("Sigue faltando un banco A1 real autorizado y revisado. La ausencia de banco o evidencia no impide estudiar. El panel solo usa resúmenes personales por destreza.")
                available.plan.choices.firstOrNull()?.let { choice ->
                    Text("Conviene practicar: ${choice.title}. ${choice.reason}", label("Refuerzo de progreso"))
                    FocusTextButton(onClick = { available.lessons[choice.activityId]?.let { open = false; onPractice(it) } },
                        Modifier.semantics { contentDescription = "Practicar desde progreso" }) { Text("Practicar esta recomendación") }
                } ?: Text("Sin práctica admitida disponible. Puedes volver a consultar el panel sin banco.")
                available.observations.filter { it.confirmed && !it.retracted && it.outcome == "rejected" && it.at <= d.at }.forEach { e ->
                    FocusTextButton(onClick = { withdrawal = e.eventId }, label("Impugnar corrección ${e.eventId}")) { Text("Impugnar corrección de práctica del ${e.at}") }
                }
            }
        } }
    }
    withdrawal?.let { id -> AlertDialog(onDismissRequest = { withdrawal = null }, title = { Text("Retirar esta corrección de la evidencia") },
        text = { Text("El intento original se conserva. La corrección quedará pendiente y no contará como error ni recomendará refuerzo. Esto no confirma otra respuesta.") },
        confirmButton = { FocusTextButton(onClick = { withdrawal = null; scope.launch {
            try { withContext(Dispatchers.IO) { service.retract(id, Instant.now()) }; onChanged(); load() }
            catch (_: Exception) { status = "No se pudo retirar la corrección." }
        } }) { Text("Retirar corrección") } }, dismissButton = { FocusTextButton(onClick = { withdrawal = null }) { Text("Cancelar") } }) }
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
