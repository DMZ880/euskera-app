package eu.euskera.prototype

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import eu.euskera.prototype.content.AssessmentOffer
import eu.euskera.prototype.evaluation.ResponseShape
import kotlinx.coroutines.*
import kotlinx.serialization.json.*
import java.time.Instant

@Composable fun AssessmentPanel(service: AssessmentService, changed: () -> Unit) {
    var opened by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var offers by remember { mutableStateOf<List<AssessmentOffer>>(emptyList()) }
    var question by remember { mutableStateOf<AssessmentQuestion?>(null) }
    var parts by remember { mutableStateOf(listOf("")) }
    var order by remember { mutableStateOf<List<String>>(emptyList()) }
    var independent by remember { mutableStateOf(false) }
    var report by remember { mutableStateOf<AssessmentReport?>(null) }
    var message by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val tracker = LocalStudyActivity.current
    fun setQuestion(q: AssessmentQuestion?) {
        question = q
        parts = List((q?.shape as? ResponseShape.Gap)?.slotIds?.size ?: 1) { "" }
        order = emptyList()
    }
    fun work(action: () -> Unit) {
        tracker?.signal()
        busy = true
        scope.launch {
            try { withContext(Dispatchers.IO) { action() } }
            catch (_: Exception) {
                question?.let { service.abandon(it.sessionId) }; setQuestion(null)
                message = "Evaluación no disponible o guardado no confirmado. La exposición previa se conserva; vuelve a abrir la evaluación."
            } finally { busy = false; changed() }
        }
    }
    FocusTextButton(onClick = { opened = !opened; if (opened) work {
        offers = service.available(); report = service.report(Instant.now())
        message = if (offers.isEmpty()) "No hay evaluaciones disponibles" else "Evaluaciones verificadas para uso local."
    } }, enabled = !busy, modifier = Modifier.semantics { contentDescription = "Abrir evaluaciones" }) { Text("Evaluaciones") }
    if (!opened) return
    Text("Evaluación interna A1", style = MaterialTheme.typography.titleMedium)
    Text("No es un certificado A1 ni una nota global. Las tareas vistas dejan de ser nuevas, aunque abandones. No se muestran claves ni correcciones por ítem.")
    Text(message, Modifier.semantics { contentDescription = "Estado de evaluación: $message" })
    Text("Escucha, expresión e interacción oral: sin formato de evaluación admitido ni revisión oral disponible.")
    if (question == null) {
        Row {
            Checkbox(independent, { independent = it }, enabled = !busy,
                modifier = Modifier.semantics { contentDescription = "Evaluación sin ayudas" })
            Text("Declaro realizarla sin ayudas (declaración personal)")
        }
        offers.forEachIndexed { index, offer ->
            FocusButton(onClick = { work {
                setQuestion(service.start(offer.id, independent, Instant.now())); message = "Evaluación en curso."
            } }, enabled = !busy, modifier = Modifier.semantics { contentDescription = "Iniciar evaluación ${index + 1}" }) {
                Text("Evaluación ${index + 1}: ${offer.items} tareas; ${offer.skills.sorted().joinToString { ASSESSMENT_SKILL_LABELS.getValue(it) }}")
            }
        }
    }
    question?.let { q ->
        Text("Tarea ${q.position} de ${q.total}")
        Text(q.prompt, Modifier.semantics { contentDescription = "Tarea de evaluación: ${q.prompt}" })
        if (q.shape is ResponseShape.Ordering) {
            q.tokens.forEach { (id, text) ->
                FocusTextButton(onClick = { order = if (id in order) order - id else order + id }, enabled = !busy) { Text(text) }
            }
            Text(order.joinToString(" ") { q.tokens.getValue(it) })
        } else parts.forEachIndexed { i, part ->
            OutlinedTextField(part, { value -> if (value.length <= 4096) parts = parts.toMutableList().also { it[i] = value } },
                enabled = !busy, label = { Text("Tu respuesta ${i + 1}") },
                modifier = Modifier.semantics { contentDescription = "Respuesta de evaluación ${i + 1}" })
        }
        FocusButton(onClick = { work {
            val response = when(q.shape) {
                is ResponseShape.Ordering -> JsonArray(order.map(::JsonPrimitive)).toString()
                is ResponseShape.Gap -> JsonArray(parts.map(::JsonPrimitive)).toString()
                else -> parts.single()
            }
            setQuestion(service.submit(q.sessionId, response, Instant.now()))
            if (question == null) { message = "Evaluación terminada. Evidencia por destreza."; report = service.report(Instant.now()) }
        } }, enabled = !busy, modifier = Modifier.semantics { contentDescription = "Enviar tarea de evaluación" }) { Text("Enviar y continuar") }
        FocusTextButton(onClick = { work {
            service.abandon(q.sessionId); setQuestion(null); report = service.report(Instant.now()); message = "Evaluación abandonada; las tareas vistas se conservan como conocidas."
        } }, enabled = !busy) { Text("Abandonar evaluación") }
    }
    if (question == null) report?.let { r ->
        Text("Evidencia por destreza · referencia UTC ${r.at}")
        r.skills.forEach { s ->
            val value = if (s.samples == 0 && s.pending == 0) "Sin evidencia" else "${s.samples} muestras; ${s.accepted} aceptadas, ${s.rejected} rechazadas, ${s.pending} pendientes; ${s.freshIndependent} nuevas admisibles. Fecha UTC: ${s.lastAt ?: "sin resultado"}"
            Text("${ASSESSMENT_SKILL_LABELS.getValue(s.skill)}: $value", Modifier.semantics { contentDescription = "Evidencia de evaluación ${s.skill}: $value" })
        }
        Text("Pendiente no significa incorrecto. Repeticiones, ayudas, evidencia antigua o sin autoridad vigente no acreditan muestras nuevas. Sin banco instalado, el historial restaurado conserva sus resultados pero no acredita admisión.")
    }
}
