package eu.euskera.prototype

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import eu.euskera.prototype.content.Lesson
import eu.euskera.prototype.content.LessonPhase
import kotlinx.coroutines.delay

/** The unit whose phrases «Escuchar y repetir» offers: the one last opened in Ikasi. */
data class AudioContext(val lesson: Lesson, val phrases: List<String>) {
    val unitTitle: String get() = lesson.titleEs.substringBefore(" · ")
}

/**
 * Basque lines of a unit's reading texts, as written there: source captions («HABE · …»), timetable rows and blank lines
 * are skipped, and a speaker's name before a colon is dropped. Nothing is added or rewritten.
 */
fun lessonPhrases(lesson: Lesson): List<String> = lesson.steps.filter { it.phase == LessonPhase.INPUT || it.phase == LessonPhase.SITUATION }
    .mapNotNull { it.textEu }.flatMap { it.lines() }.map { it.trim() }
    .filter { it.isNotEmpty() && " · " !in it && "|" !in it && it.length <= 160 }
    .map { it.replace(Regex("^[\\p{Lu}][\\p{L}-]{0,20}: "), "") }
    .filter { line -> line.any { it.isLetter() } && line != line.uppercase() }
    .distinct()

/** «Escuchar y repetir»: one phrase, Antton reads it, you record yourself for up to 10 s and listen back. */
@Composable fun AudioPanel(session: AudioSession, reference: Pair<String, () -> ByteArray>?, context: AudioContext? = null,
    store: Store? = null, onNavigateToUnits: () -> Unit = {}) {
    val speech = LocalSpeech.current
    var state by remember(session) { mutableStateOf(session.state()) }
    val recordFocus = remember { FocusRequester() }
    val cancelFocus = remember { FocusRequester() }
    var returnRecord by remember { mutableStateOf(false) }
    LaunchedEffect(returnRecord) { if (returnRecord) { recordFocus.requestFocus(); returnRecord = false } }
    var consent by remember { mutableStateOf(false) }
    var current by remember(context?.lesson?.packageRef) { mutableStateOf(context?.phrases?.firstOrNull()) }
    var speed by remember { mutableStateOf(state.speed) }
    var reportNotice by remember { mutableStateOf("") }
    LaunchedEffect(session) {
        var previous = System.nanoTime()
        while (true) {
            val now = System.nanoTime()
            if (now - previous > 2_000_000_000L) session.cancel(suspended = true)
            previous = now
            state = session.state(); delay(100)
        }
    }
    DisposableEffect(session) { onDispose { session.cancel(suspended = true) } }
    val capturing = state.capture in setOf(CaptureState.RECORDING, CaptureState.AWAITING_PERMISSION)
    val colors = MaterialTheme.colorScheme

    StudyHeading("Escuchar y repetir")
    if (context == null || context.phrases.isEmpty()) {
        Text("Abre una unidad en Ikasi y vuelve aquí: verás sus frases para escucharlas y repetirlas.")
        FocusOutlinedButton(onClick = onNavigateToUnits) { Text("Ir a las unidades") }
    }
    val phrase = current
    if (context != null && phrase != null) {
        Column(Modifier.fillMaxWidth()) {
            HorizontalDivider(thickness = 3.dp, color = colors.onBackground)
            Text("De la unidad: ${context.unitTitle}", Modifier.padding(top = 16.dp), style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant)
            Text(phrase, Modifier.padding(top = 8.dp).semantics { contentDescription = "Frase para repetir: $phrase" },
                style = MaterialTheme.typography.displaySmall, fontFamily = StudyPoster, fontWeight = FontWeight.Bold)
        }
        @Composable fun bigButton(label: String, description: String, filled: Boolean, enabled: Boolean, onClick: () -> Unit,
            modifier: Modifier = Modifier, icon: @Composable (Color) -> Unit) {
            val content = if (!enabled) colors.onSurfaceVariant else if (filled) colors.onPrimary else colors.onSurface
            Surface(onClick = onClick, enabled = enabled, shape = MaterialTheme.shapes.small,
                color = if (filled && enabled) colors.primary else Color.Transparent, contentColor = content,
                border = if (filled && enabled) null else BorderStroke(1.5.dp, if (enabled) colors.onSurface else colors.outline),
                modifier = modifier.focusOutline().heightIn(min = 96.dp).semantics { contentDescription = description; role = Role.Button }) {
                Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    icon(content); Spacer(Modifier.height(8.dp)); Text(label, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        val view = speech?.view?.collectAsState()?.value
        val reading = view != null && view.key == phrase && view.phase in setOf(SpeechPhase.PREPARING, SpeechPhase.PLAYING)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            bigButton(if (reading) "Parar" else "Escuchar", if (reading) "Parar la frase" else "Escuchar la frase", true,
                speech != null && !capturing, { speech?.toggle(phrase) }, Modifier.weight(1f)) { SpeakerIcon(it, size = 30.dp, waves = 2) }
            bigButton(if (capturing) "Grabando…" else "Grabarme", "Grabarme", false, !capturing, { consent = true },
                Modifier.weight(1f).focusRequester(recordFocus)) { MicIcon(it, size = 30.dp) }
            bigButton("Escucharme", "Escucharme", false, state.capture == CaptureState.READY,
                { session.playRecording(); state = session.state() }, Modifier.weight(1f)) { SpeakerIcon(it, size = 30.dp) }
        }
        if (speech == null) Text("La voz de Antton no está disponible en este equipo; puedes grabarte igualmente.",
            style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
        view?.takeIf { it.key == phrase && it.message.isNotEmpty() && it.phase == SpeechPhase.ERROR }?.let {
            Text(it.message, Modifier.announced(), color = colors.error)
        }
        state.progress?.let { p ->
            Text("Grabando · ${10 - p.secondsRemaining} de 10 s", Modifier.announced())
            LinearProgressIndicator(progress = { (10 - p.secondsRemaining) / 10f }, modifier = Modifier.fillMaxWidth())
        }
        if (state.capture == CaptureState.ERROR) Text(state.message, Modifier.announced(), color = colors.error)
        state.playback.error?.let { Text(it, color = colors.error) }
        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalArrangement = Arrangement.spacedBy(8.dp),
            itemVerticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.selectableGroup(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Velocidad", Modifier.padding(end = 6.dp), color = colors.onSurfaceVariant)
                listOf(.75f to "0,75×", 1f to "1×", 1.25f to "1,25×").forEach { (value, label) ->
                    val active = speed == value
                    val available = value in session.speeds && (speech == null || value in speech.speeds)
                    Surface(onClick = {
                        runCatching { session.selectSpeed(value); speech?.selectSpeed(value) }.onSuccess { speed = value }
                        state = session.state()
                    }, enabled = available && !capturing, shape = MaterialTheme.shapes.small,
                        color = if (active) colors.onBackground else Color.Transparent,
                        contentColor = if (active) colors.background else colors.onBackground,
                        border = if (active) null else BorderStroke(1.dp, colors.outline),
                        modifier = Modifier.focusOutline().heightIn(min = 44.dp).widthIn(min = 64.dp).semantics {
                            contentDescription = "Velocidad $label"; selected = active; role = Role.RadioButton }) {
                        Box(contentAlignment = Alignment.Center) { Text(label, Modifier.padding(horizontal = 12.dp),
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal) }
                    }
                }
            }
            if (speech != null) Text("Voz sintética Antton, generada en este equipo", style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant)
        }
        Text("La grabación dura como mucho 10 segundos, no sale del equipo y se borra al salir de aquí. No se evalúa la pronunciación.",
            style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
        if (state.capture == CaptureState.READY) FocusTextButton(onClick = { session.cancel(); state = session.state() },
            Modifier.semantics { contentDescription = "Borrar mi grabación" }) { Text("Borrar mi grabación") }
        reference?.let { ref ->
            FocusTextButton(onClick = { session.playReference(ref.second); state = session.state() }, enabled = !capturing,
                modifier = Modifier.semantics { contentDescription = "Escuchar el audio de la lección" }) { Text("Escuchar el audio de la lección") }
        }
        val others = context.phrases.filter { it != phrase }
        if (others.isNotEmpty()) Column(Modifier.fillMaxWidth().padding(top = 8.dp)) {
            HorizontalDivider(color = colors.outlineVariant)
            Text("Más frases de esta unidad", Modifier.padding(vertical = 12.dp).semantics { heading() },
                style = MaterialTheme.typography.titleLarge)
            others.forEach { other ->
                Row(Modifier.fillMaxWidth().heightIn(min = 52.dp), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SpeakButton(speech, other, other)
                    TextButton(onClick = { current = other; session.cancel(); state = session.state() },
                        Modifier.weight(1f).focusOutline().semantics { contentDescription = "Practicar frase: $other" },
                        colors = ButtonDefaults.textButtonColors(contentColor = colors.onBackground)) {
                        Text(other, Modifier.fillMaxWidth(), style = MaterialTheme.typography.titleMedium, fontFamily = StudyDisplay,
                            fontWeight = FontWeight.Normal)
                    }
                }
                HorizontalDivider(color = colors.outlineVariant)
            }
        }
        if (store != null) {
            ReportFaultLink(store, ReportPlace(context.lesson.packageRef.id, context.lesson.packageRef.version, context.unitTitle, phrase = phrase),
                onResult = { reportNotice = it })
            if (reportNotice.isNotEmpty()) Text(reportNotice, Modifier.announced().semantics { contentDescription = "Estado del fallo: $reportNotice" })
        }
    } else if (reference != null) {
        FocusButton(onClick = { session.playReference(reference.second); state = session.state() }, enabled = !capturing,
            modifier = Modifier.semantics { contentDescription = "Escuchar el audio de la lección" }) { Text("Escuchar el audio de la lección") }
    }
    LaunchedEffect(consent) { if (consent) cancelFocus.requestFocus() }
    if (consent) AlertDialog(onDismissRequest = { consent = false; returnRecord = true }, title = { Text("Grabarme ahora") },
        text = { Text("Se abrirá el micrófono hasta 10 segundos. La grabación se queda en este equipo y se borra al salir o al borrarla. " +
            "No se evalúa la voz ni la pronunciación. Windows puede bloquear el micrófono en sus ajustes de privacidad.") },
        confirmButton = { FocusTextButton(onClick = { consent = false; returnRecord = true; session.record(); state = session.state() },
            Modifier.semantics { contentDescription = "Empezar a grabar" }) { Text("Empezar a grabar") } },
        dismissButton = { FocusTextButton(onClick = { consent = false; returnRecord = true }, Modifier.focusRequester(cancelFocus)
            .semantics { contentDescription = "Cancelar la grabación" }) { Text("Cancelar") } })
}
