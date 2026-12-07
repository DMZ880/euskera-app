package eu.euskera.prototype

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

@Composable fun GuidedConsultationPanel(onConsulted: () -> Unit = {}) {
    var expanded by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var matches by remember { mutableStateOf(GuidedConsultation.cards) }
    var reply by remember { mutableStateOf<GuidedReply?>(null) }
    var searched by remember { mutableStateOf(false) }
    var opening by remember { mutableStateOf("") }
    val uriHandler = LocalUriHandler.current
    val tracker = LocalStudyActivity.current
    FocusTextButton(onClick = { expanded = !expanded; tracker?.signal(); if (expanded) onConsulted()
        if (!expanded) { query = ""; reply = null; matches = GuidedConsultation.cards; searched = false; opening = "" }
    }, modifier = Modifier.semantics { contentDescription = "Consultar una duda" }) { Text(if (expanded) "Cerrar consulta guiada" else "Consultar una duda") }
    if (expanded) Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(GuidedConsultation.NOTICE, Modifier.semantics { contentDescription = "Modo de consulta" })
        Text("Busca una ficha en español o euskera y elige su título. La búsqueda no interpreta ni corrige tu frase. Consulta y selección solo en memoria; funcionan con el gateway apagado.")
        OutlinedTextField(query, { if (it.length <= 256) { query = it; reply = null; opening = ""; searched = false; matches = emptyList() } },
            Modifier.fillMaxWidth().semantics { contentDescription = "Buscar duda local" }, label = { Text("Palabras de la duda · máximo 256 caracteres") }, singleLine = true)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FocusButton(onClick = { matches = GuidedConsultation.search(query); searched = true; reply = null; opening = ""; tracker?.signal() },
                modifier = Modifier.semantics { contentDescription = "Buscar fichas" }, enabled = query.isNotBlank()) { Text("Buscar fichas") }
            FocusTextButton(onClick = { query = ""; matches = GuidedConsultation.cards; reply = null; searched = false; opening = "" }) { Text("Ver todas las fichas") }
        }
        if (matches.isNotEmpty()) Text("Fichas disponibles; elige la que corresponde a tu duda:")
        matches.forEach { card -> FocusTextButton(onClick = { reply = GuidedConsultation.select(card.id); opening = ""; tracker?.signal() },
            modifier = Modifier.semantics { contentDescription = "Consultar ficha: ${card.id}" }) { Text("${card.titleEs}\n${card.titleEu}") } }
        val result = reply ?: if (searched && matches.isEmpty()) GuidedReply(SupportStatus.ABSTAIN) else null
        result?.let { answer ->
            Text("${answer.status.wire} · " + when (answer.status) {
                SupportStatus.SUPPORTED -> "Ficha respaldada en el alcance indicado"
                SupportStatus.UNCERTAIN -> "Respaldo parcial; queda una parte sin resolver"
                SupportStatus.ABSTAIN -> "Sin evidencia suficiente"
            }, Modifier.semantics { contentDescription = "Respaldo de la consulta" }, style = MaterialTheme.typography.titleMedium)
            if (answer.card == null) Text(GuidedConsultation.ABSTENTION, Modifier.semantics { contentDescription = "Explicación guiada" })
            answer.card?.let { card ->
                Text("Ficha elegida: ${card.titleEs} · v${card.version}")
                SelectionContainer { Column {
                    card.claims.forEach { claim ->
                        Text(claim.textEs, Modifier.semantics { contentDescription = "Explicación guiada" })
                        Text(claim.examplesEu, Modifier.semantics { contentDescription = "Ejemplos guiados" })
                        Text("Respaldo de esta afirmación: ${claim.sourceIds.joinToString()}", style = MaterialTheme.typography.labelSmall)
                    }
                    Text(card.limitationEs, Modifier.semantics { contentDescription = "Límite de la consulta" })
                } }
            }
            if (answer.sources.isNotEmpty()) Text("Abrir una fuente necesita conexión y usa tu navegador. Solo se abre la URL fija; no se añade tu consulta ni tu respuesta.")
            answer.sources.forEach { source ->
                Text("${source.id} · ${source.title}\n${source.locator}\n${source.version} · comprobación documental ${source.checkedOn}")
                SelectionContainer { Text(source.url, Modifier.semantics { contentDescription = "URL guiada: ${source.id}" }) }
                FocusTextButton(onClick = {
                    opening = try { uriHandler.openUri(source.url); "Fuente enviada al navegador: ${source.id}" }
                    catch (_: Exception) { "No se pudo abrir la fuente. Copia la URL visible y ábrela en tu navegador." }
                }, modifier = Modifier.semantics { contentDescription = "Abrir fuente guiada: ${source.id}" }) { Text("Abrir fuente · ${source.id}") }
            }
        }
        if (opening.isNotBlank()) Text(opening, Modifier.semantics { contentDescription = "Apertura de fuente guiada" })
    } }
}
