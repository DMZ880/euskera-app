package eu.euskera.prototype

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import eu.euskera.prototype.content.*
import kotlinx.coroutines.*
import java.time.Instant
import java.util.UUID

private data class ErrorPanelSnapshot(val observations: List<ErrorObservation>, val candidates: List<String>,
    val supports: Map<String, ErrorSupport>, val active: List<ErrorObservation>)

@Composable fun ErrorObservationPanel(store: Store, content: ContentRepository, revision: Int, onChanged: () -> Unit) {
    val progress = remember(store) { SqliteProgressRepository(store) }
    val service = remember(store, content) { ErrorObservationService(content, progress) }
    var observations by remember { mutableStateOf(service.observations()) }
    var candidates by remember { mutableStateOf(emptyList<String>()) }
    var active by remember { mutableStateOf(emptyList<ErrorObservation>()) }
    var supports by remember { mutableStateOf(emptyMap<String, ErrorSupport>()) }
    var busy by remember { mutableStateOf(false) }
    var revealed by remember { mutableStateOf<String?>(null) }
    var reviewing by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf("Solo tú decides guardar una propuesta respaldada. No equivale a revisión profesional.") }
    var retry by remember { mutableStateOf<Pair<String, EventStamp>?>(null) }
    val tracker = LocalStudyActivity.current
    val scope = rememberCoroutineScope()
    val device = remember(store) { UUID.nameUUIDFromBytes(("b24:" + store.directory.absolutePath).toByteArray()).toString() }
    suspend fun refresh() {
        val snapshot = withContext(Dispatchers.IO) {
            val observations = service.observations()
            val candidates = service.candidates(Instant.now())
            val supports = (candidates + observations.map { it.attemptEventId }).distinct()
                .mapNotNull { id -> service.support(id)?.let { id to it } }.toMap()
            ErrorPanelSnapshot(observations, candidates, supports,
                service.observations(Instant.now()).filter { it.status == ErrorStatus.CONFIRMED && it.attemptEventId in candidates })
        }
        // Publish only after IO completes. Cancelled refreshes cannot publish a stale partial state.
        observations = snapshot.observations; candidates = snapshot.candidates
        supports = snapshot.supports; active = snapshot.active
    }
    fun action(key: String, work: (EventStamp) -> Unit) {
        if (busy) return
        busy = true
        tracker?.signal()
        scope.launch {
            try {
                withContext(Dispatchers.IO) {
                    val stamp = retry?.takeIf { it.first == key }?.second ?: Instant.now().toString().let { now ->
                        EventStamp(uuid(), uuid(), device, (progress.events().maxOfOrNull { it.logicalTime } ?: -1) + 1, now, now)
                    }.also { retry = key to it }
                    work(stamp)
                }
                refresh(); retry = null; onChanged()
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) { message = "No se pudo confirmar el resultado. Puedes reintentar; el historial anterior se conserva." }
            finally { busy = false }
        }
    }
    LaunchedEffect(revision) {
        try { refresh() }
        catch (e: CancellationException) { throw e }
        catch (_: Exception) {
            candidates = emptyList(); active = emptyList(); supports = emptyMap()
            message = "No se pudo cargar el registro. Historial conservado; vuelve a abrir la lección para reintentar."
        }
    }
    Text("Errores confirmados", style = MaterialTheme.typography.titleLarge)
    Text(message, Modifier.semantics { contentDescription = "Estado de errores: $message" })
    Text("Confirmados activos: ${active.size}. Propuestas sin confirmar: ${observations.count { it.status == ErrorStatus.UNCONFIRMED }}.",
        Modifier.semantics { contentDescription = "Recuento de errores: activos=${active.size}; propuestas=${observations.count { it.status == ErrorStatus.UNCONFIRMED }}" })
    candidates.filter { candidate -> observations.none { it.attemptEventId == candidate } }.forEach { candidate ->
        FocusOutlinedButton(onClick = { action("propose:$candidate") { service.propose(candidate, it); message = "Propuesta sin confirmar. Lee el fragmento, motivo y fuentes antes de decidir." } },
            enabled = !busy, modifier = Modifier.semantics { contentDescription = "Examinar propuesta: $candidate" }) { Text("Examinar corrección respaldada de Ni Oier ___") }
    }
    observations.forEach { observation ->
        key(observation.id) {
            val support = supports[observation.attemptEventId]
            Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                val label = when (observation.status) {
                    ErrorStatus.UNCONFIRMED -> "Propuesta sin confirmar"
                    ErrorStatus.CONFIRMED -> if (observation in active) "Confirmado para mi repaso por usuario local; sin revisión profesional" else "Confirmación histórica; fuera del repaso por retirada o respaldo no disponible"
                    ErrorStatus.RETRACTED -> if (observation.confirmedBy == null) "Propuesta rechazada; sin error confirmado" else "Corrección retractada; fuera del repaso y de recuentos activos"
                }
                Text(label, Modifier.semantics { contentDescription = "Observación: ${observation.id}: $label" })
                if (support != null && (reviewing != observation.id || revealed == observation.id)) {
                    Text("Fragmento necesario: ${support.fragment}", Modifier.semantics { contentDescription = "Fragmento B24: ${support.fragment}" })
                    Text("Corrección: ${support.correction}")
                    Text(support.reason, Modifier.semantics { contentDescription = "Motivo B24: ${support.reason}" })
                    support.sources.forEachIndexed { index, source ->
                        androidx.compose.foundation.text.selection.SelectionContainer {
                            Text(source, Modifier.semantics { contentDescription = "Fuente B24 ${index + 1}: $source" })
                        }
                    }
                } else if (support == null) Text("Respaldo no disponible: se conserva la referencia histórica; no se puede confirmar ni repasar.")
                Text("Taxonomía: persona de izan en identificación singular. Historial de recuerdo: ${observation.reviews} valoraciones.",
                    Modifier.semantics { contentDescription = "Historial B24: ${observation.reviews}" })
                if (observation.status == ErrorStatus.UNCONFIRMED) {
                    FocusButton(onClick = { action("confirm:${observation.id}") { service.change(observation.id, ErrorStatus.CONFIRMED, it); message = "Confirmación personal guardada para repasar; no es revisión profesional." } },
                        enabled = !busy && observation.attemptEventId in candidates,
                        modifier = Modifier.semantics { contentDescription = "Confirmar error: ${observation.id}" }) { Text("Confirmar y guardar para repasar") }
                }
                if (observation.status != ErrorStatus.RETRACTED) {
                    FocusTextButton(onClick = { action("retract:${observation.id}") {
                        service.change(observation.id, ErrorStatus.RETRACTED, it); revealed = null; reviewing = null
                        message = "Retirada guardada. Historial conservado; tarjetas independientes intactas."
                    } }, enabled = !busy, modifier = Modifier.semantics { contentDescription = "Retirar error: ${observation.id}" }) {
                        Text(if (observation.status == ErrorStatus.UNCONFIRMED) "Rechazar propuesta" else "Retractar esta corrección")
                    }
                }
                if (observation in active && support != null) {
                    val due = observation.memory?.due
                    Text("Próximo repaso: ${due ?: "pendiente de primer repaso"} · ${ReviewConfiguration.zone}",
                        Modifier.semantics { contentDescription = "Fecha B24: ${due ?: "primer repaso"}" })
                    if (due == null || due <= Instant.now()) {
                        if (reviewing != observation.id) FocusButton(onClick = { reviewing = observation.id; revealed = null; tracker?.signal() }, enabled = !busy,
                            modifier = Modifier.semantics { contentDescription = "Repasar error B24" }) { Text("Repasar este error") }
                        if (reviewing == observation.id) {
                        Text("Recuerda el verbo para: ${support.reviewPrompt}. Intenta responder antes de revelar.")
                        FocusButton(onClick = { revealed = observation.id; tracker?.signal() },
                            enabled = !busy, modifier = Modifier.semantics { contentDescription = "Revelar repaso B24" }) { Text("Revelar respuesta del repaso de error") }
                        if (revealed == observation.id) {
                            Text("${support.correction} Valora tu recuerdo; no es una nota lingüística.")
                            listOf("Otra vez", "Difícil", "Bien", "Fácil").forEachIndexed { index, label ->
                                FocusTextButton(onClick = { action("rate:${observation.id}:$index") {
                                    service.rate(observation.id, index + 1, it); revealed = null; reviewing = null; message = "Repaso de error guardado con FSRS B15, sin cambiar sus parámetros."
                                } }, enabled = !busy, modifier = Modifier.semantics { contentDescription = "Valorar error B24: ${index + 1}" }) { Text(label) }
                            }
                        }
                        }
                    }
                }
            } }
        }
    }
}
