package eu.euskera.prototype

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.foundation.border
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em

enum class StudyDestination(val title: String, val mark: String, val selector: String) {
    LEARN("Estudiar", "01", "Ir a estudiar"),
    REVIEW("Repaso", "02", "Ir a repaso"),
    PROGRESS("Progreso", "03", "Abrir progreso"),
    PLAN("Mi plan", "04", "Ir al plan"),
    MATERIALS("Materiales", "05", "Ir a materiales"),
    AUDIO("Escuchar y grabar", "06", "Ir a audio"),
    SETTINGS("Ajustes y datos", "07", "Ir a ajustes")
}

/** Large, compact headings (negative tracking) as in an editorial catalogue; body text keeps the defaults. */
private val StudyType = Typography().let { t ->
    fun TextStyle.tight(spacing: Double) = copy(fontWeight = FontWeight.Black, letterSpacing = spacing.em)
    t.copy(
        displaySmall = t.displaySmall.tight(-0.04), headlineLarge = t.headlineLarge.tight(-0.035),
        headlineMedium = t.headlineMedium.tight(-0.03), headlineSmall = t.headlineSmall.tight(-0.025),
        titleLarge = t.titleLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = (-0.015).em),
        labelLarge = t.labelLarge.copy(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold),
        labelMedium = t.labelMedium.copy(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
    )
}

@Composable fun StudyTheme(dark: Boolean = false, content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (dark) StudyPalette.dark else StudyPalette.light, typography = StudyType, shapes = Shapes(
        small = RoundedCornerShape(4.dp), medium = RoundedCornerShape(6.dp), large = RoundedCornerShape(8.dp)
    ), content = content)
}

/** Numbered colour tile for a unit of the catalogue (index from 0). */
@Composable fun UnitBadge(index: Int, size: androidx.compose.ui.unit.Dp = 44.dp) {
    val tone = StudyPalette.toneFor(index)
    Surface(Modifier.size(size).clearAndSetSemantics { }, color = tone.background, shape = MaterialTheme.shapes.small) {
        Box(contentAlignment = androidx.compose.ui.Alignment.Center) {
            Text((index + 1).toString().padStart(2, '0'), color = tone.accent, fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        }
    }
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
    Card(modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
}

/** Black header: brand with the lauburu, then reading size and dark mode, always at hand. Colours are fixed in both modes. */
@Composable fun StudyHeader(fontMultiplier: Float, onFont: (Float) -> Unit, dark: Boolean, onDark: (Boolean) -> Unit) {
    Surface(Modifier.fillMaxWidth(), color = StudyPalette.HeaderBlack, contentColor = StudyPalette.Ivory) {
        FlowRow(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.heightIn(min = 48.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Lauburu(StudyPalette.Yellow, Modifier.clearAndSetSemantics { })
                Text("euskera", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { heading() })
            }
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Texto", style = MaterialTheme.typography.labelMedium)
                listOf(1f, 1.5f, 2f).forEach { scale ->
                    val active = fontMultiplier == scale
                    TextButton(onClick = { onFont(scale) }, modifier = Modifier.headerFocus().heightIn(min = 48.dp).semantics {
                        contentDescription = "Tamaño de texto ${(scale * 100).toInt()}"; selected = active
                        stateDescription = if (active) "Seleccionado" else "Sin seleccionar"
                    }, colors = ButtonDefaults.textButtonColors(contentColor = if (active) StudyPalette.Yellow else StudyPalette.Ivory)) {
                        Text("${(scale * 100).toInt()} %", fontWeight = if (active) FontWeight.Black else FontWeight.Normal,
                            textDecoration = if (active) androidx.compose.ui.text.style.TextDecoration.Underline else null)
                    }
                }
                Spacer(Modifier.width(12.dp))
                TextButton(onClick = { onDark(!dark) }, modifier = Modifier.headerFocus().heightIn(min = 48.dp).semantics {
                    contentDescription = "Modo oscuro"; stateDescription = if (dark) "Activado" else "Desactivado"
                }, colors = ButtonDefaults.textButtonColors(contentColor = StudyPalette.Ivory)) {
                    Text(if (dark) "Modo claro" else "Modo oscuro")
                }
            }
        }
    }
}

/** Focus ring for the black header, where the theme's onSurface ring would not show. */
private fun Modifier.headerFocus(): Modifier = composed {
    var focused by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    onFocusChanged { focused = it.hasFocus }.then(if (focused) Modifier.border(3.dp, StudyPalette.Yellow, MaterialTheme.shapes.small) else Modifier)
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
