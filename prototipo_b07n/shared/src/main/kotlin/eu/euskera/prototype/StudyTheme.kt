package eu.euskera.prototype

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp

enum class StudyDestination(val title: String, val mark: String, val selector: String) {
    LEARN("Estudiar", "01", "Ir a estudiar"),
    REVIEW("Repaso", "02", "Ir a repaso"),
    PROGRESS("Progreso", "03", "Abrir progreso"),
    PLAN("Mi plan", "04", "Ir al plan"),
    MATERIALS("Materiales", "05", "Ir a materiales"),
    AUDIO("Escuchar y grabar", "06", "Ir a audio"),
    SETTINGS("Ajustes y datos", "07", "Ir a ajustes")
}

private val StudyColors = lightColorScheme(
    primary = Color(0xFF176B52), onPrimary = Color.White,
    primaryContainer = Color(0xFFDCEEE5), onPrimaryContainer = Color(0xFF123F32),
    secondary = Color(0xFF566B5D), secondaryContainer = Color(0xFFE7EDE5),
    background = Color(0xFFF5F6F1), onBackground = Color(0xFF202D27),
    surface = Color(0xFFFFFFFF), onSurface = Color(0xFF202D27),
    surfaceVariant = Color(0xFFEDF1E9), onSurfaceVariant = Color(0xFF4F6055),
    outline = Color(0xFF738276), outlineVariant = Color(0xFFD5DED3)
)

@Composable fun StudyTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = StudyColors, shapes = Shapes(
        small = RoundedCornerShape(10.dp), medium = RoundedCornerShape(18.dp), large = RoundedCornerShape(24.dp)
    ), content = content)
}

@Composable fun StudyNavigation(current: StudyDestination, vertical: Boolean, enabled: Boolean, onChoose: (StudyDestination) -> Unit) {
    @Composable fun item(destination: StudyDestination) {
        val active = current == destination
        val modifier = (if (vertical) Modifier.fillMaxWidth() else Modifier).heightIn(min = 48.dp)
            .semantics { contentDescription = destination.selector; selected = active; stateDescription = if (active) "Sección actual" else "" }
        if (active) FocusButton({ onChoose(destination) }, modifier, enabled) { Text("${destination.mark}   ${destination.title}") }
        else FocusTextButton({ onChoose(destination) }, modifier, enabled) { Text("${destination.mark}   ${destination.title}") }
    }
    if (vertical) Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { StudyDestination.entries.forEach { item(it) } }
    else FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        StudyDestination.entries.forEach { item(it) }
    }
}

@Composable fun StudyHeading(eyebrow: String, title: String, description: String) {
    Text(eyebrow.uppercase(), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
    Text(title, style = MaterialTheme.typography.headlineLarge, modifier = Modifier.semantics { heading() })
    Text(description, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Spacer(Modifier.height(8.dp))
}

@Composable fun StudyCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
}

/** Display authored pipe-separated tables without altering any answer or language rule. */
@Composable fun ReadingText(text: String) {
    val blocks = androidx.compose.runtime.remember(text) {
        buildList<Pair<Boolean, String>> {
            val pending = mutableListOf<String>()
            var table = false
            fun flush() { if(pending.isNotEmpty()) { add(table to pending.joinToString("\n")); pending.clear() } }
            text.lines().forEach { line ->
                val next = " | " in line
                if(next!=table) { flush(); table=next }
                pending+=line
            }
            flush()
        }
    }
    Column(verticalArrangement=Arrangement.spacedBy(12.dp)) {
        blocks.forEach { (table, block) ->
            val rows=block.lines().map { it.split(" | ") }
            if(table && rows.size>1 && rows.all { it.size==rows.first().size }) {
                Surface(color=MaterialTheme.colorScheme.surfaceVariant,shape=MaterialTheme.shapes.small) {
                    Column(Modifier.fillMaxWidth().padding(12.dp)) {
                        rows.forEachIndexed { index, cells ->
                            Row(Modifier.fillMaxWidth().padding(vertical=8.dp),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                                cells.forEach { cell -> Text(cell,Modifier.weight(1f),
                                    style=if(index==0) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyLarge) }
                            }
                            if(index<rows.lastIndex) HorizontalDivider(color=MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                }
            } else if(block.isNotBlank()) Text(block.trim('\n'),style=MaterialTheme.typography.bodyLarge)
        }
    }
}
