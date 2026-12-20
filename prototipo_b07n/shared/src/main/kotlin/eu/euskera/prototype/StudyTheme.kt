package eu.euskera.prototype

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.animation.core.animateFloatAsState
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
    AUDIO("Escuchar y repetir", "Ir a audio", parent = MORE),
    MATERIALS("Materiales", "Ir a materiales", parent = MORE),
    SETTINGS("Ajustes y datos", "Ir a ajustes", parent = MORE),
    REPORTS("Fallos señalados", "Ir a fallos señalados", parent = MORE);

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

/**
 * Poster face for unit numbers and cover phrases: the condensed cuts of Bahnschrift, also shipped with Windows 10/11,
 * so big numbers and words fit narrow covers. Elsewhere it falls back to the display face.
 */
@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
val StudyPoster: FontFamily = runCatching {
    FontFamily(
        androidx.compose.ui.text.platform.SystemFont("Bahnschrift Condensed", FontWeight.Normal),
        androidx.compose.ui.text.platform.SystemFont("Bahnschrift SemiBold Condensed", FontWeight.SemiBold),
        androidx.compose.ui.text.platform.SystemFont("Bahnschrift Condensed", FontWeight.Bold)
    )
}.getOrDefault(StudyDisplay)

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
        // Controls keep a small radius; content blocks (covers, Hoy, cards) are square like printed matter.
        small = RoundedCornerShape(4.dp), medium = RoundedCornerShape(4.dp), large = RoundedCornerShape(0.dp)
    ), content = content)
}

/** Numbered colour tile for a unit of the catalogue (index from 0). */
@Composable fun UnitBadge(index: Int, size: androidx.compose.ui.unit.Dp = 44.dp) {
    val tone = StudyPalette.toneFor(index)
    Surface(Modifier.size(size).clearAndSetSemantics { }, color = tone.background, shape = MaterialTheme.shapes.small) {
        Box(contentAlignment = androidx.compose.ui.Alignment.Center) {
            Text((index + 1).toString().padStart(2, '0'), color = tone.accent, fontFamily = StudyPoster,
                fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
        }
    }
}

/** The five main sections, Basque name first and Spanish below. No numbering. */
@Composable fun StudyNavigation(current: StudyDestination, vertical: Boolean, enabled: Boolean, badges: Map<StudyDestination, Int> = emptyMap(),
    onChoose: (StudyDestination) -> Unit) {
    @Composable fun item(destination: StudyDestination, modifier: Modifier = Modifier) {
        val active = current.group == destination
        val count = badges[destination] ?: 0
        val shape = MaterialTheme.shapes.medium
        val colors = MaterialTheme.colorScheme
        Surface(onClick = { onChoose(destination.landing) }, enabled = enabled, shape = shape,
            color = if (active) colors.onBackground else androidx.compose.ui.graphics.Color.Transparent,
            contentColor = if (active) colors.background else colors.onBackground,
            modifier = modifier.focusOutline().padding(3.dp).heightIn(min = 48.dp)
                .semantics { contentDescription = destination.selector; selected = active; role = Role.Tab
                    stateDescription = if (active) "Sección actual" else "" }) {
            Row(Modifier.padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(if (vertical) Modifier.weight(1f) else Modifier) {
                    Text(destination.basque ?: destination.title, fontFamily = StudyDisplay, fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge,
                        // Yellow on the black block (light mode); ink on the ivory block (dark mode), where yellow would not show.
                        modifier = if (active) Modifier.handUnderline(if (colors.onBackground.luminance() < 0.5f) StudyPalette.Yellow else colors.background,
                            seed = destination.ordinal + 7) else Modifier)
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
    /** Subsections open straight from the side menu, so Mi plan never goes through the Progreso panel (which pauses measurement). */
    @Composable fun subItem(destination: StudyDestination) {
        val active = current == destination
        FocusTextButton({ onChoose(destination) }, Modifier.fillMaxWidth().heightIn(min = 44.dp).semantics {
            contentDescription = destination.selector; selected = active; stateDescription = if (active) "Sección actual" else "" }, enabled) {
            Text(destination.title, Modifier.fillMaxWidth().padding(start = 8.dp), style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                textDecoration = if (active) androidx.compose.ui.text.style.TextDecoration.Underline else null,
                color = MaterialTheme.colorScheme.onBackground)
        }
    }
    // Groups the user unfolded; the group of the subsection on screen unfolds by itself and can still be folded.
    val unfolded = remember { mutableStateMapOf<StudyDestination, Boolean>() }
    LaunchedEffect(current) { current.parent?.let { unfolded[it] = true } }
    /** Arrow beside a main section: it only folds or unfolds its subsections, it never navigates. */
    @Composable fun foldToggle(group: StudyDestination) {
        val open = unfolded[group] == true
        val turn by animateFloatAsState(if (open) 1f else 0f)
        val name = if (group == StudyDestination.MORE) "Más" else group.title
        Surface(onClick = { unfolded[group] = !open }, enabled = enabled, shape = MaterialTheme.shapes.medium, color = Color.Transparent,
            modifier = Modifier.focusOutline().padding(vertical = 3.dp).size(width = 40.dp, height = 48.dp).semantics {
                contentDescription = "Subsecciones de $name"; role = Role.Button
                stateDescription = if (open) "Desplegadas" else "Plegadas"
            }) {
            Box(contentAlignment = Alignment.Center) { Chevron(turn, MaterialTheme.colorScheme.onBackground, Modifier.clearAndSetSemantics { }) }
        }
    }
    if (vertical) Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        StudyDestination.main.forEach { main ->
            val children = StudyDestination.children(main)
            Row(verticalAlignment = Alignment.CenterVertically) {
                item(main, Modifier.weight(1f))
                if (children.isNotEmpty()) foldToggle(main) else Spacer(Modifier.width(40.dp))
            }
            if (children.isNotEmpty() && unfolded[main] == true) Row(Modifier.height(IntrinsicSize.Min).padding(start = 18.dp, end = 40.dp)) {
                Box(Modifier.width(2.dp).fillMaxHeight().background(MaterialTheme.colorScheme.outlineVariant))
                Column(Modifier.padding(start = 4.dp)) { children.forEach { subItem(it) } }
            }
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

/**
 * A block of content: no box, just a thick ink rule above it, like a section in a printed workbook. The rule is what
 * separates blocks, so they do not all look like the same card.
 */
@Composable fun StudyCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxWidth().padding(top = 8.dp)) {
        Box(Modifier.fillMaxWidth().height(3.dp).background(MaterialTheme.colorScheme.onBackground))
        Column(Modifier.padding(top = 18.dp, bottom = 10.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
}

/**
 * Black header: brand with the lauburu, the week, and a gear that unfolds the display settings (text size, light or
 * dark mode and, when [onErase] is given, erasing study data through the same confirmed flow as Ajustes y datos).
 * The gear is a disclosure button: focus stays on it, the panel follows it in Tab order and Escape folds it back.
 * Colours are fixed in both modes.
 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable fun StudyHeader(fontMultiplier: Float, onFont: (Float) -> Unit, dark: Boolean, onDark: (Boolean) -> Unit,
    week: StudyWeek? = null, gearFocus: FocusRequester = remember { FocusRequester() }, eraseEnabled: Boolean = true,
    sounds: Boolean = true, onSounds: (Boolean) -> Unit = {}, onErase: (() -> Unit)? = null,
    focus: FocusBar? = null, onExitFocus: () -> Unit = {}) {
    var open by remember { mutableStateOf(false) }
    fun fold() { open = false; gearFocus.requestFocus() }
    val escape = Modifier.onPreviewKeyEvent { event ->
        if (open && event.type == KeyEventType.KeyDown && event.key == Key.Escape) { fold(); true } else false
    }
    Column(Modifier.fillMaxWidth().then(escape)) {
        Surface(Modifier.fillMaxWidth(), color = StudyPalette.HeaderBlack, contentColor = StudyPalette.Ivory) {
            FlowRow(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween, verticalArrangement = Arrangement.spacedBy(6.dp),
                itemVerticalAlignment = Alignment.CenterVertically) {
                if (focus == null) Row(Modifier.heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Lauburu(StudyPalette.Yellow, Modifier.clearAndSetSemantics { })
                    Text("euskera", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { heading() })
                } else FocusTitle(focus, onExitFocus)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    if (focus == null) week?.let { WeekStrip(it) } else FocusProgress(focus)
                    androidx.compose.foundation.TooltipArea(tooltip = {
                        Surface(color = StudyPalette.Ivory, contentColor = StudyPalette.Ink, shape = MaterialTheme.shapes.small) {
                            Text("Ajustes de pantalla", Modifier.padding(horizontal = 10.dp, vertical = 6.dp), style = MaterialTheme.typography.labelMedium)
                        }
                    }) { Box {
                        Surface(onClick = { open = !open }, shape = MaterialTheme.shapes.small,
                            color = if (open) StudyPalette.Yellow else Color.Transparent,
                            contentColor = if (open) StudyPalette.Ink else StudyPalette.Ivory,
                            modifier = Modifier.focusRequester(gearFocus).headerFocus().size(48.dp).semantics {
                                contentDescription = "Ajustes de pantalla"; role = Role.Button
                                stateDescription = if (open) "Desplegado" else "Plegado"
                            }) {
                            Box(contentAlignment = Alignment.Center) {
                                GearIcon(if (open) StudyPalette.Ink else StudyPalette.Ivory, Modifier.clearAndSetSemantics { }, 26.dp)
                            }
                        }
                        // Opens downwards under the gear, against the right edge of the window.
                        DropdownMenu(open, onDismissRequest = { fold() }, offset = androidx.compose.ui.unit.DpOffset(0.dp, 8.dp),
                            shape = RoundedCornerShape(12.dp), containerColor = StudyPalette.HeaderPanel, shadowElevation = 12.dp,
                            border = androidx.compose.foundation.BorderStroke(1.dp, StudyPalette.HeaderMuted.copy(alpha = 0.35f)),
                            modifier = Modifier.then(escape)) {
                            DisplaySettingsPanel(fontMultiplier, onFont, dark, onDark, sounds, onSounds, eraseEnabled,
                                onErase?.let { erase -> { open = false; erase() } })
                        }
                    } }
                }
            }
        }
    }
}

/** Concentration mode: «Salir», the lauburu and the unit or «Repaso» take the place of the brand. */
@Composable private fun FocusTitle(focus: FocusBar, onExit: () -> Unit) {
    Row(Modifier.heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Surface(onClick = onExit, shape = MaterialTheme.shapes.small, color = Color.Transparent, contentColor = StudyPalette.Ivory,
            border = androidx.compose.foundation.BorderStroke(1.dp, StudyPalette.HeaderMuted),
            modifier = Modifier.headerFocus().heightIn(min = 44.dp).semantics {
                contentDescription = if (focus.total > 0) "Salir de la lección" else "Salir del repaso"; role = Role.Button }) {
            Row(Modifier.padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Chevron(2f, StudyPalette.Ivory, Modifier.clearAndSetSemantics { }, 16.dp)
                Text("Salir", fontWeight = FontWeight.SemiBold)
            }
        }
        Lauburu(StudyPalette.Yellow, Modifier.clearAndSetSemantics { }, 26.dp)
        Text(focus.title, style = MaterialTheme.typography.titleLarge, fontFamily = StudyDisplay, maxLines = 1,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            modifier = Modifier.widthIn(max = 520.dp).semantics { heading(); contentDescription = "En foco: ${focus.title}" })
    }
}

/** Step position and one short segment per step, done ones in the unit's colour. */
@Composable private fun FocusProgress(focus: FocusBar) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.semantics(mergeDescendants = true) {
            contentDescription = if (focus.total > 0) "Paso ${focus.position} de ${focus.total}, ${focus.done} recorridos" else focus.label }) {
        Text(focus.label, style = MaterialTheme.typography.labelLarge, color = StudyPalette.HeaderMuted)
        if (focus.total > 0) Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            repeat(focus.total) { i ->
                val color = when { i < focus.done -> focus.accent; i == focus.position - 1 -> StudyPalette.Ivory
                    else -> StudyPalette.HeaderMuted.copy(alpha = 0.35f) }
                Box(Modifier.size(width = if (focus.total > 20) 8.dp else 14.dp, height = 6.dp).background(color))
            }
        }
    }
}

/** What the gear unfolds: the groups one under another in the dropdown, each with a small caption above its controls. */
@Composable private fun DisplaySettingsPanel(fontMultiplier: Float, onFont: (Float) -> Unit, dark: Boolean, onDark: (Boolean) -> Unit,
    sounds: Boolean, onSounds: (Boolean) -> Unit, eraseEnabled: Boolean, onErase: (() -> Unit)?) {
    @Composable fun caption(text: String) = Text(text, style = MaterialTheme.typography.labelMedium, color = StudyPalette.HeaderMuted)
    CompositionLocalProvider(LocalContentColor provides StudyPalette.Ivory) {
        Column(Modifier.widthIn(min = 280.dp).padding(horizontal = 20.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                caption("Tamaño del texto")
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(1f, 1.5f, 2f).forEach { scale ->
                        val active = fontMultiplier == scale
                        Surface(onClick = { onFont(scale) }, shape = MaterialTheme.shapes.small,
                            color = if (active) StudyPalette.Yellow else Color.Transparent,
                            contentColor = if (active) StudyPalette.Ink else StudyPalette.Ivory,
                            border = if (active) null else androidx.compose.foundation.BorderStroke(1.dp, StudyPalette.HeaderMuted),
                            modifier = Modifier.headerFocus().heightIn(min = 44.dp).semantics {
                                contentDescription = "Tamaño de texto ${(scale * 100).toInt()}"; selected = active; role = Role.RadioButton
                                stateDescription = if (active) "Seleccionado" else "Sin seleccionar"
                            }) {
                            Box(Modifier.padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                                Text("${(scale * 100).toInt()} %", fontWeight = if (active) FontWeight.Bold else FontWeight.Normal)
                            }
                        }
                    }
                }
            }
            @Composable fun switchRow(checked: Boolean, onChange: (Boolean) -> Unit, name: String, off: String, on: String) =
                Row(Modifier.headerFocus().heightIn(min = 44.dp)
                    .toggleable(checked, role = Role.Switch, onValueChange = onChange)
                    .semantics { contentDescription = name; stateDescription = if (checked) "Activado" else "Desactivado" }
                    .padding(horizontal = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(off, fontWeight = if (checked) FontWeight.Normal else FontWeight.Bold)
                    Switch(checked, null, colors = SwitchDefaults.colors(
                        checkedThumbColor = StudyPalette.Ink, checkedTrackColor = StudyPalette.Yellow, checkedBorderColor = StudyPalette.Yellow,
                        uncheckedThumbColor = StudyPalette.Ivory, uncheckedTrackColor = StudyPalette.HeaderBlack, uncheckedBorderColor = StudyPalette.HeaderMuted))
                    Text(on, fontWeight = if (checked) FontWeight.Bold else FontWeight.Normal)
                }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                caption("Modo")
                switchRow(dark, onDark, "Modo oscuro", "Claro", "Oscuro")
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                caption("Sonidos al corregir")
                switchRow(sounds, onSounds, "Sonidos", "No", "Sí")
            }
            if (onErase != null) Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                caption("Datos de estudio")
                OutlinedButton(onClick = onErase, enabled = eraseEnabled, shape = MaterialTheme.shapes.small,
                    border = androidx.compose.foundation.BorderStroke(1.dp, StudyPalette.HeaderMuted),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = StudyPalette.Ivory, disabledContentColor = StudyPalette.HeaderMuted),
                    modifier = Modifier.headerFocus().heightIn(min = 44.dp).semantics { contentDescription = "Borrar datos de estudio" }) {
                    Text("Borrar respuestas, progreso y tarjetas…")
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
