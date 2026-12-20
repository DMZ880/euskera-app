package eu.euskera.prototype

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * «Señalar un fallo»: a quiet link that opens [ReportFaultDialog]. [onResult] gets the line to announce after saving.
 * [kind] preselects a type (the pending comparison opens it on «Mi respuesta también vale»).
 */
@Composable fun ReportFaultLink(store: Store, place: ReportPlace, onResult: (String) -> Unit, modifier: Modifier = Modifier,
    kind: ReportKind? = null, label: String = "Señalar un fallo", outlined: Boolean = false, enabled: Boolean = true) {
    var open by remember { mutableStateOf(false) }
    val opener = remember { FocusRequester() }
    var returnFocus by remember { mutableStateOf(false) }
    LaunchedEffect(returnFocus) { if (returnFocus) { runCatching { opener.requestFocus() }; returnFocus = false } }
    val description = if (kind == ReportKind.MY_ANSWER_VALID) "Mi respuesta también vale" else "Señalar un fallo"
    val inner: @Composable RowScope.() -> Unit = {
        FlagIcon(LocalContentColor.current, Modifier.clearAndSetSemantics { })
        Spacer(Modifier.width(8.dp)); Text(label)
    }
    val m = modifier.focusRequester(opener).heightIn(min = 44.dp).semantics { contentDescription = description }
    if (outlined) FocusOutlinedButton({ open = true }, m, enabled, inner)
    else TextButton({ open = true }, m.focusOutline(), enabled,
        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurfaceVariant), content = inner)
    if (open) ReportFaultDialog(store, place, kind) { result -> open = false; returnFocus = true; result?.let(onResult) }
}

/** Type, optional comment, optional own answer (unticked at first) and the exact text that will be copied. */
@Composable fun ReportFaultDialog(store: Store, place: ReportPlace, initialKind: ReportKind?, onClose: (String?) -> Unit) {
    val files = LocalFiles.current
    var kind by remember { mutableStateOf(initialKind) }
    var comment by remember { mutableStateOf("") }
    var includeAnswer by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var failure by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val cancel = remember { FocusRequester() }
    LaunchedEffect(Unit) { cancel.requestFocus() }
    val answer = place.answer?.takeIf { it.isNotBlank() }
    val preview = kind?.let { ContentReport("", it, place.copy(answer = null), ContentReports.oneLine(comment).take(ContentReports.MAX_COMMENT),
        if (includeAnswer) answer?.let { a -> ContentReports.oneLine(a).take(ContentReports.MAX_ANSWER) } else null).text() }
    AlertDialog(onDismissRequest = { if (!busy) onClose(null) }, title = { Text("Señalar un fallo") }, text = {
        Column(Modifier.heightIn(max = 520.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(place.summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("¿Qué ocurre?", fontWeight = FontWeight.SemiBold, modifier = Modifier.semantics { heading() })
            Column(Modifier.selectableGroup()) {
                ReportKind.entries.forEach { option ->
                    Row(Modifier.fillMaxWidth().heightIn(min = 40.dp).selectable(kind == option, role = Role.RadioButton) { kind = option }
                        .focusOutline().semantics { contentDescription = "Tipo de fallo: ${option.label}" },
                        verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(kind == option, null)
                        Text(option.label, Modifier.padding(start = 8.dp), fontWeight = if (kind == option) FontWeight.SemiBold else FontWeight.Normal)
                    }
                }
            }
            OutlinedTextField(comment, { if (it.length <= ContentReports.MAX_COMMENT) comment = it },
                Modifier.fillMaxWidth().semantics { contentDescription = "Comentario del fallo" }, label = { Text("Comentario (opcional)") }, minLines = 2)
            if (answer != null) Row(Modifier.fillMaxWidth().toggleable(includeAnswer, role = Role.Checkbox) { includeAnswer = it }.focusOutline()
                .semantics { contentDescription = "Incluir mi respuesta en el fallo" }, verticalAlignment = Alignment.Top) {
                Checkbox(includeAnswer, null)
                Column(Modifier.padding(start = 8.dp, top = 12.dp)) {
                    Text("Incluir mi respuesta: $answer")
                    Text("Empieza desmarcada; solo se incluye si la marcas.", style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (preview != null) {
                Text("Esto es lo que se copia, tal cual:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = MaterialTheme.shapes.small) {
                    SelectionContainer {
                        Text(preview, Modifier.fillMaxWidth().padding(12.dp).semantics { contentDescription = "Texto del fallo: $preview" },
                            fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall)
                    }
                }
            } else Text("Elige qué ocurre para ver el texto.", style = MaterialTheme.typography.bodySmall)
            Text("Sin nombre, rutas ni fecha. Se guarda en este equipo, en Más › Fallos señalados; no se envía nada.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            failure?.let { Text(it, Modifier.announced(), color = MaterialTheme.colorScheme.error) }
        }
    }, confirmButton = {
        FocusButton(onClick = {
            val chosen = kind ?: return@FocusButton
            busy = true
            scope.launch {
                try {
                    val saved = withContext(Dispatchers.IO) { ContentReports.add(store, chosen, place, comment, includeAnswer) }
                    val copied = files?.copyText(saved.text()) == true
                    onClose(if (copied) "Fallo guardado y copiado. Lo tienes en Más › Fallos señalados."
                        else "Fallo guardado en Más › Fallos señalados. No se pudo copiar: cópialo desde allí.")
                } catch (e: Exception) {
                    failure = if (e.message == "REPORTS_FULL") "Ya hay ${ContentReports.MAX_REPORTS} fallos guardados. Copia y borra algunos en Más › Fallos señalados."
                        else "No se pudo guardar el fallo. Inténtalo de nuevo."
                } finally { busy = false }
            }
        }, Modifier.semantics { contentDescription = "Guardar y copiar el fallo" }, enabled = kind != null && !busy) { Text("Guardar y copiar") }
    }, dismissButton = {
        FocusTextButton(onClick = { onClose(null) }, Modifier.focusRequester(cancel).semantics { contentDescription = "Cancelar el fallo" },
            enabled = !busy) { Text("Cancelar") }
    })
}

/** Más › Fallos señalados: what the learner noted, ready to paste in the Reddit thread or an issue. */
@Composable fun ReportsPanel(store: Store, revision: Int = 0) {
    val files = LocalFiles.current
    var reports by remember { mutableStateOf<List<ContentReport>?>(null) }
    var status by remember { mutableStateOf("") }
    var refresh by remember { mutableIntStateOf(0) }
    var deleting by remember { mutableStateOf<ContentReport?>(null) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(revision, refresh) {
        reports = try { withContext(Dispatchers.IO) { ContentReports.list(store) } } catch (_: Exception) {
            status = "No se pudo leer la lista de fallos."; emptyList()
        }
    }
    StudyHeading("Fallos señalados")
    val list = reports ?: return
    val count = when (list.size) { 0 -> "Todavía no has señalado ningún fallo."; 1 -> "Tienes 1 guardado en este equipo."
        else -> "Tienes ${list.size} guardados en este equipo." }
    Text("$count Cópialos y pégalos en el hilo de Reddit o en un issue del repositorio.",
        Modifier.semantics { contentDescription = "Recuento de fallos: ${list.size}" }, color = MaterialTheme.colorScheme.onSurfaceVariant)
    if (list.isEmpty()) Text("Cuando algo del euskera, una explicación o el audio no cuadre, usa «Señalar un fallo» al pie del paso.")
    if (list.isNotEmpty()) FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FocusButton(onClick = {
            status = if (files?.copyText(ContentReports.allText(list)) == true) "Copiados ${list.size} fallos. Pégalos donde quieras."
                else "No se pudo copiar al portapapeles."
        }, Modifier.semantics { contentDescription = "Copiar todos los fallos" }) { Text("Copiar todos") }
        FocusOutlinedButton(onClick = {
            val f = files
            if (f == null) status = "Guardar como archivo no está disponible aquí."
            else f.saveText("fallos-euskera.txt", ContentReports.allText(list)) { message -> scope.launch { status = message } }
        }, Modifier.semantics { contentDescription = "Guardar fallos como texto" }) { Text("Guardar como .txt…") }
    }
    if (status.isNotEmpty()) Text(status, Modifier.announced().semantics { contentDescription = "Estado de los fallos: $status" })
    if (list.isNotEmpty()) Column {
        HorizontalDivider(thickness = 3.dp, color = MaterialTheme.colorScheme.onBackground)
        list.forEachIndexed { index, report ->
            val n = index + 1
            Column(Modifier.fillMaxWidth().padding(vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(report.kind.label, fontWeight = FontWeight.Bold,
                    modifier = Modifier.semantics { contentDescription = "Fallo señalado $n: ${report.kind.label} · ${report.place.summary}" })
                Text(report.place.summary + (report.place.taskId?.let { " · tarea ${it.substringAfterLast('.')}" } ?: ""),
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                (report.answer ?: report.place.phrase)?.let { Text(it, style = MaterialTheme.typography.titleMedium, fontFamily = StudyDisplay) }
                Text(report.comment.ifBlank { "Sin comentario" }, style = MaterialTheme.typography.bodyMedium,
                    color = if (report.comment.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    FocusTextButton(onClick = {
                        status = if (files?.copyText(report.text()) == true) "Fallo $n copiado." else "No se pudo copiar al portapapeles."
                    }, Modifier.semantics { contentDescription = "Copiar fallo $n" }) { Text("Copiar") }
                    TextButton(onClick = { deleting = report }, Modifier.focusOutline().semantics { contentDescription = "Borrar fallo $n" },
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) { Text("Borrar") }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
    Text("No entran en la copia de seguridad. «Borrar datos del perfil» también los borra.",
        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    deleting?.let { report ->
        val keep = remember { FocusRequester() }
        LaunchedEffect(report.id) { keep.requestFocus() }
        AlertDialog(onDismissRequest = { deleting = null }, title = { Text("Borrar este fallo") },
            text = { Text("Se quita de la lista de este equipo. Si ya lo pegaste en algún sitio, allí sigue.") },
            confirmButton = { FocusTextButton(onClick = {
                deleting = null
                scope.launch {
                    status = try { withContext(Dispatchers.IO) { ContentReports.remove(store, report.id) }; "Fallo borrado." }
                        catch (_: Exception) { "No se pudo borrar el fallo." }
                    refresh++
                }
            }, Modifier.semantics { contentDescription = "Confirmar borrado del fallo" }) { Text("Borrar") } },
            dismissButton = { FocusTextButton(onClick = { deleting = null }, Modifier.focusRequester(keep)) { Text("Cancelar") } })
    }
}
