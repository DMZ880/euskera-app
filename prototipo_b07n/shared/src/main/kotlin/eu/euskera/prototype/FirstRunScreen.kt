package eu.euskera.prototype

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** The four things to know before the first unit, as plain statements. */
val FIRST_RUN_POINTS = listOf(
    "Todo se queda aquí" to "No hay cuenta ni conexión. Tus respuestas, tarjetas y grabaciones se guardan en este equipo y no salen de él.",
    "El euskera" to "Está contrastado con fuentes públicas, que se citan en cada corrección. Ningún profesional lo ha revisado: puede haber errores.",
    "Si algo no cuadra" to "Usa «Señalar un fallo», al pie de cada paso. Se guarda una nota en el equipo y te queda el texto listo para pegarlo donde quieras.",
    "Respuestas imprevistas" to "Si escribes algo que las fuentes no recogen, queda pendiente de revisión. No cuenta como error.",
)

/** Shown once, before the menus, on a new or erased profile. [onStart] writes the mark and opens Inicio. */
@Composable fun FirstRunScreen(onStart: () -> Unit) {
    var why by remember { mutableStateOf(false) }
    val start = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { start.requestFocus() } }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 48.dp, vertical = 40.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Text("Antes de la primera unidad", style = MaterialTheme.typography.displaySmall, fontFamily = StudyPoster, fontWeight = FontWeight.Bold,
            modifier = Modifier.semantics { heading(); contentDescription = "Antes de la primera unidad" })
        Column(Modifier.widthIn(max = 760.dp)) {
            HorizontalDivider(thickness = 3.dp, color = MaterialTheme.colorScheme.onBackground)
            FIRST_RUN_POINTS.forEach { (title, body) ->
                FlowRow(Modifier.fillMaxWidth().padding(vertical = 16.dp), horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(title, Modifier.width(220.dp).semantics { heading() }, style = MaterialTheme.typography.titleLarge,
                        fontFamily = StudyDisplay, fontWeight = FontWeight.Bold)
                    Text(body, Modifier.widthIn(max = 500.dp).reading(), style = MaterialTheme.typography.bodyLarge)
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            FocusButton(onClick = onStart, Modifier.focusRequester(start).heightIn(min = 52.dp).widthIn(min = 180.dp)
                .semantics { contentDescription = "Empezar a estudiar" }) { Text("Empezar", fontWeight = FontWeight.Bold) }
            FocusTextButton(onClick = { why = !why }, Modifier.heightIn(min = 52.dp)
                .semantics { contentDescription = if (why) "Ocultar por qué existe esta app" else "Por qué existe esta app" }) {
                Text(if (why) "Ocultar" else "Por qué existe esta app")
            }
        }
        if (why) Column(Modifier.widthIn(max = 760.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) { WhyThisApp() }
        Text("Solo se muestra la primera vez. Vuelve a salir si borras tus datos.", style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
