package eu.euskera.prototype

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em

/**
 * Sections of the app. The five main ones show their Basque name first (pending linguistic review, see
 * documentacion_tecnica/UI_ETIQUETAS_EUSKERA.md); the rest are subsections of Progreso or Más.
 * [selector] is the accessible name the Windows checks press: keep it stable.
 */
enum class StudyDestination(val title: String, val selector: String, val basque: String? = null, val parent: StudyDestination? = null) {
    TODAY("Hoy", "Ir a inicio", "Gaur"),
    LEARN("Unidades", "Ir a estudiar", "Ikasi"),
    REVIEW("Repaso", "Ir a repaso", "Errepasoa"),
    PROGRESS("Progreso", "Abrir progreso", "Aurrerapena"),
    MORE("Audio, materiales y ajustes", "Ir a más", "Gehiago"),
    PLAN("Mi plan", "Ir al plan", parent = PROGRESS),
    AUDIO("Escuchar y grabar", "Ir a audio", parent = MORE),
    MATERIALS("Materiales", "Ir a materiales", parent = MORE),
    SETTINGS("Ajustes y datos", "Ir a ajustes", parent = MORE);

    /** The main section this one belongs to. */
    val group: StudyDestination get() = parent ?: this
    /** Where pressing a main section lands: Más has no page of its own and opens its first subsection. */
    val landing: StudyDestination get() = if (this == MORE) AUDIO else this
    companion object {
        val main = entries.filter { it.parent == null }
        fun children(group: StudyDestination) = entries.filter { it.parent == group }
    }
}

/** Display face for headings and covers: Bahnschrift ships with Windows 10/11; elsewhere the default face is used. */
@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
val StudyDisplay: FontFamily = runCatching {
    FontFamily(
        androidx.compose.ui.text.platform.SystemFont("Bahnschrift", FontWeight.Normal),
        androidx.compose.ui.text.platform.SystemFont("Bahnschrift SemiBold", FontWeight.SemiBold),
        androidx.compose.ui.text.platform.SystemFont("Bahnschrift", FontWeight.Bold)
    )
}.getOrDefault(FontFamily.Default)

/** Headings in the display face; body text keeps the system face for reading. */
private val StudyType = Typography().let { t ->
    fun TextStyle.tight(spacing: Double) = copy(fontFamily = StudyDisplay, fontWeight = FontWeight.Bold, letterSpacing = spacing.em)
    t.copy(
        displayLarge = t.displayLarge.tight(-0.03), displayMedium = t.displayMedium.tight(-0.03),
        displaySmall = t.displaySmall.tight(-0.02), headlineLarge = t.headlineLarge.tight(-0.02),
        headlineMedium = t.headlineMedium.tight(-0.015), headlineSmall = t.headlineSmall.tight(-0.01),
        titleLarge = t.titleLarge.copy(fontFamily = StudyDisplay, fontWeight = FontWeight.SemiBold),
        labelLarge = t.labelLarge.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.em),
        labelMedium = t.labelMedium.copy(fontWeight = FontWeight.SemiBold)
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

/** The five main sections, Basque name first and Spanish below. No numbering. */
@Composable fun StudyNavigation(current: StudyDestination, vertical: Boolean, enabled: Boolean, badges: Map<StudyDestination, Int> = emptyMap(),
    onChoose: (StudyDestination) -> Unit) {
    @Composable fun item(destination: StudyDestination) {
        val active = current.group == destination
        val count = badges[destination] ?: 0
        val shape = MaterialTheme.shapes.medium
        val colors = MaterialTheme.colorScheme
        Surface(onClick = { onChoose(destination.landing) }, enabled = enabled, shape = shape,
            color = if (active) colors.onBackground else androidx.compose.ui.graphics.Color.Transparent,
            contentColor = if (active) colors.background else colors.onBackground,
            modifier = (if (vertical) Modifier.fillMaxWidth() else Modifier).focusOutline().padding(3.dp).heightIn(min = 48.dp)
                .semantics { contentDescription = destination.selector; selected = active; role = Role.Tab
                    stateDescription = if (active) "Sección actual" else "" }) {
            Row(Modifier.padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(if (vertical) Modifier.weight(1f) else Modifier) {
                    Text(destination.basque ?: destination.title, fontFamily = StudyDisplay, fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge)
                    Text(destination.title, style = MaterialTheme.typography.bodySmall,
                        color = if (active) colors.background.copy(alpha = 0.8f) else colors.onSurfaceVariant)
                }
                if (count > 0) Surface(color = StudyPalette.Yellow, contentColor = StudyPalette.Ink, shape = RoundedCornerShape(50)) {
                    Text(count.toString(), Modifier.padding(horizontal = 9.dp, vertical = 2.dp), fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
    /** Subsections stay one click away in the side menu, so Mi plan never goes through the Progreso panel (which pauses measurement). */
    @Composable fun subItem(destination: StudyDestination) {
        val active = current == destination
        FocusTextButton({ onChoose(destination) }, Modifier.fillMaxWidth().heightIn(min = 40.dp).semantics {
            contentDescription = destination.selector; selected = active; stateDescription = if (active) "Sección actual" else "" }, enabled) {
            Text(destination.title, Modifier.fillMaxWidth().padding(start = 8.dp), style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                textDecoration = if (active) androidx.compose.ui.text.style.TextDecoration.Underline else null,
                color = MaterialTheme.colorScheme.onBackground)
        }
    }
    if (vertical) Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        StudyDestination.main.forEach { main ->
            item(main)
            val children = StudyDestination.children(main)
            if (children.isNotEmpty()) Column(Modifier.padding(start = 12.dp)) { children.forEach { subItem(it) } }
        }
    }
    else FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        StudyDestination.main.forEach { item(it) }
    }
}

/** Subsections of Progreso (Mi plan) and Más (audio, materiales, ajustes), shown above their content. */
@Composable fun StudySubNavigation(current: StudyDestination, enabled: Boolean, onChoose: (StudyDestination) -> Unit) {
    val group = current.group
    val items = when (group) {
        StudyDestination.PROGRESS -> listOf(StudyDestination.PROGRESS to "Ver resumen de progreso") + StudyDestination.children(group).map { it to it.selector }
        StudyDestination.MORE -> StudyDestination.children(group).map { it to it.selector }
        else -> return
    }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        items.forEach { (destination, selector) ->
            val active = current == destination
            val label = if (destination == StudyDestination.PROGRESS) "Resumen" else destination.title
            val modifier = Modifier.heightIn(min = 44.dp).semantics { contentDescription = selector; selected = active
                stateDescription = if (active) "Subsección actual" else "" }
            if (active) FocusButton({ onChoose(destination) }, modifier, enabled) { Text(label) }
            else FocusOutlinedButton({ onChoose(destination) }, modifier, enabled) { Text(label) }
        }
    }
}

/** Section title: the content's own name, plus at most one plain line of help. */
@Composable fun StudyHeading(title: String, description: String? = null) {
    Text(title, style = MaterialTheme.typography.headlineLarge, modifier = Modifier.semantics { heading() })
    description?.let { Text(it, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant) }
    Spacer(Modifier.height(4.dp))
}

@Composable fun StudyCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
}

/** Black header: brand with the lauburu, then reading size and dark mode, always at hand. Colours are fixed in both modes. */
@Composable fun StudyHeader(fontMultiplier: Float, onFont: (Float) -> Unit, dark: Boolean, onDark: (Boolean) -> Unit,
    week: StudyWeek? = null) {
    Surface(Modifier.fillMaxWidth(), color = StudyPalette.HeaderBlack, contentColor = StudyPalette.Ivory) {
        FlowRow(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.heightIn(min = 48.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Lauburu(StudyPalette.Yellow, Modifier.clearAndSetSemantics { })
                Text("euskera", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { heading() })
            }
            week?.let { WeekStrip(it) }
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

/** Days of the current week (Monday first) with study activity; [today] is 0..6. */
data class StudyWeek(val studied: Set<Int>, val today: Int)

/** Monday-to-Sunday dots in the header: filled where something was studied, ringed for today. */
@Composable private fun WeekStrip(week: StudyWeek) {
    val names = listOf("lunes", "martes", "miércoles", "jueves", "viernes", "sábado", "domingo")
    val summary = "Esta semana: ${week.studied.size} ${if (week.studied.size == 1) "día" else "días"} con estudio" +
        (week.studied.sorted().takeIf { it.isNotEmpty() }?.joinToString(", ", " (", ")") { names[it] } ?: "")
    Row(Modifier.heightIn(min = 48.dp).clearAndSetSemantics { contentDescription = summary },
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("Esta semana", style = MaterialTheme.typography.bodySmall, color = StudyPalette.HeaderMuted)
        listOf("L", "M", "X", "J", "V", "S", "D").forEachIndexed { i, letter ->
            val done = i in week.studied
            val today = i == week.today
            Box(Modifier.size(26.dp).then(
                if (done) Modifier.background(StudyPalette.Yellow, RoundedCornerShape(50))
                else Modifier.border(if (today) 2.dp else 1.dp, if (today) StudyPalette.Ivory else StudyPalette.HeaderMuted, RoundedCornerShape(50))
            ), contentAlignment = androidx.compose.ui.Alignment.Center) {
                Text(letter, style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Default), fontWeight = FontWeight.Bold,
                    color = if (done) StudyPalette.Ink else if (today) StudyPalette.Ivory else StudyPalette.HeaderMuted)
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
