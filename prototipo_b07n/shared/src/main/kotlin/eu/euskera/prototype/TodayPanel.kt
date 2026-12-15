package eu.euskera.prototype

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import eu.euskera.prototype.content.*
import java.time.DayOfWeek
import java.time.Instant
import java.time.ZoneId

/**
 * Read-only queries for the Hoy screen and header. They run beside other screens' work on the same store, so a
 * failed read is retried a couple of times instead of leaving an empty shelf. The store's lock is not held for the
 * whole computation: that would stall the study-time heartbeat.
 */
suspend fun <T> readStudyData(block: () -> T): T? = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
    repeat(3) { attempt ->
        runCatching { block() }.onSuccess { return@withContext it }
            .onFailure { if (attempt == 2) System.err.println("Hoy: lectura no disponible (${it::class.simpleName}: ${it.message})") }
        kotlinx.coroutines.delay(150L * (attempt + 1))
    }
    null
}

/** The shelf could not be read: say it plainly and let the learner try again. Nothing is lost by retrying. */
@Composable fun UnitsReadFailed(onRetry: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("No se han podido leer tus unidades. Tu progreso sigue guardado.", Modifier.weight(1f, fill = false).announced())
        Button(onRetry, Modifier.focusOutline().semantics { contentDescription = "Volver a leer las unidades" }) { Text("Volver a intentarlo") }
    }
}

/** Monday-first days of the current week with at least one learning event. */
fun studyWeek(events: List<LearningEvent>, now: Instant, zone: ZoneId): StudyWeek {
    val today = now.atZone(zone).toLocalDate()
    val monday = today.with(DayOfWeek.MONDAY)
    val studied = events.mapNotNull { e -> runCatching { Instant.parse(e.occurredAt ?: e.recordedAt).atZone(zone).toLocalDate() }.getOrNull() }
        .filter { !it.isBefore(monday) && !it.isAfter(today) }
        .map { it.dayOfWeek.value - 1 }.toSet()
    return StudyWeek(studied, today.dayOfWeek.value - 1)
}

/** A sourced phrase for a cover or the Hoy screen: the vocabulary form, its meaning and, when given, its example. */
data class UnitPhrase(val form: String, val meaningEs: String, val example: String?)

/** Splits a vocabulary sense written as «meaning; en Example, note» without altering the Basque text. */
fun unitPhrase(entry: VocabularyEntry): UnitPhrase {
    val sense = entry.senses.firstOrNull()?.meaningEs.orEmpty()
    val example = sense.substringAfter("; en ", "").substringBefore(", ").trim().takeIf { it.isNotEmpty() }
    return UnitPhrase(entry.form, sense.substringBefore(";").trim(), example)
}

/** What a unit looks like on the shelf and on Hoy, computed off the UI thread. */
data class UnitSummary(val lesson: Lesson, val index: Int, val level: String?, val progress: JourneyProgress,
    val phrase: UnitPhrase?, val currentPhrase: UnitPhrase?) {
    val done get() = progress.completedStepIds.size
    val total get() = lesson.steps.size
    val started get() = done > 0 || progress.submitted
    val title get() = lesson.titleEs.substringBefore(" · ")
    val stepNumber get() = (lesson.steps.indexOf(progress.nextStep).takeIf { it >= 0 } ?: (total - 1)) + 1
}

/** Cover phrase and level per lesson; they only change with the package, so they are kept between recomputations. */
class UnitCoverCache { internal val entries = java.util.concurrent.ConcurrentHashMap<String, Pair<String?, UnitPhrase?>>() }

private fun Lesson.key() = "$manifestSha256/${unit.id}@${unit.version}"

/** First vocabulary entry of [steps], asking for as few steps as possible: each call re-verifies the whole package. */
private fun firstPhrase(lesson: Lesson, content: ContentRepository, steps: List<LessonStep>): UnitPhrase? = steps.firstNotNullOfOrNull { step ->
    runCatching { content.vocabulary(lesson, step.id) }.getOrDefault(emptyList()).firstOrNull()
}?.let(::unitPhrase)

fun unitSummaries(lessons: List<Lesson>, content: ContentRepository, journey: LessonJourney, cache: UnitCoverCache = UnitCoverCache()): List<UnitSummary> {
    val units = lessons.mapIndexed { i, lesson ->
        val (level, phrase) = cache.entries.getOrPut(lesson.key()) {
            // Readings declare their vocabulary on the input steps: look there first.
            val ordered = lesson.steps.sortedBy { if (it.phase == LessonPhase.INPUT) 0 else 1 }
            runCatching { content.level(lesson) }.getOrNull() to firstPhrase(lesson, content, ordered)
        }
        UnitSummary(lesson, i, level, journey.state(lesson), phrase, phrase)
    }
    // Only the unit shown on Hoy needs the phrase closest to where the learner is (current step, else the last seen).
    val next = nextUnit(units) ?: return units
    val reached = next.lesson.steps.indexOf(next.progress.nextStep).takeIf { it >= 0 } ?: next.lesson.steps.lastIndex
    val current = firstPhrase(next.lesson, content, next.lesson.steps.take(reached + 1).reversed().take(4)) ?: next.phrase
    return units.map { if (it === next) it.copy(currentPhrase = current) else it }
}

/** The unit to continue: one in progress, else the first not yet started. */
fun nextUnit(units: List<UnitSummary>): UnitSummary? =
    units.firstOrNull { it.started && !it.progress.submitted } ?: units.firstOrNull { !it.started }

/** Big coloured card with the phrase to practise now and a single way to go on. */
@Composable fun TodayHero(unit: UnitSummary, enabled: Boolean, onContinue: () -> Unit) {
    val tone = StudyPalette.toneFor(unit.index)
    val speech = LocalSpeech.current
    Surface(color = tone.background, contentColor = tone.ink, shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(horizontal = 32.dp, vertical = 28.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(if (unit.started) "Sigues con: ${unit.title}" else "Para empezar: ${unit.title}", color = tone.accent, fontWeight = FontWeight.Bold)
                Text("paso ${unit.stepNumber} de ${unit.total}", color = tone.accent, style = MaterialTheme.typography.titleMedium.copy(fontFamily = StudyPoster))
            }
            val phrase = unit.currentPhrase
            if (phrase != null) {
                Text(phrase.example ?: phrase.form, Modifier.padding(bottom = 6.dp)
                    .handUnderline(tone.accent, seed = (phrase.example ?: phrase.form).hashCode(), thickness = 4.dp)
                    .semantics { contentDescription = "Frase de hoy en euskera: ${phrase.example ?: phrase.form}" },
                    style = MaterialTheme.typography.displayMedium.copy(lineHeight = 52.sp), fontWeight = FontWeight.Bold)
                Text(if (phrase.example != null) "${phrase.form}: ${phrase.meaningEs}" else phrase.meaningEs,
                    color = tone.accent, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Normal))
            } else Text(unit.title, style = MaterialTheme.typography.displaySmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp),
                itemVerticalAlignment = Alignment.CenterVertically) {
                Button(onContinue, Modifier.focusOutline().heightIn(min = 52.dp).semantics { contentDescription = "Seguir la unidad: ${unit.lesson.titleEs}" },
                    enabled, colors = ButtonDefaults.buttonColors(containerColor = StudyPalette.Ivory, contentColor = StudyPalette.Ink)) {
                    Text(if (unit.started) "Seguir la unidad" else "Empezar la unidad", fontWeight = FontWeight.Bold)
                }
                // SpeakButton paints in the theme's primary colour: use the cover's accent so it reads on any unit colour.
                phrase?.let { MaterialTheme(colorScheme = MaterialTheme.colorScheme.copy(primary = tone.accent, onSurface = tone.ink)) {
                    SpeakButton(speech, it.example ?: it.form, "la frase de hoy") } }
            }
            UnitTicks(unit, tone.accent, tone.ink.copy(alpha = 0.28f))
        }
    }
}

/** One short segment per step: done, current and pending. */
@Composable private fun UnitTicks(unit: UnitSummary, done: Color, pending: Color) {
    Row(Modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = "${unit.done} de ${unit.total} pasos recorridos" },
        horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        repeat(unit.total) { i ->
            Box(Modifier.weight(1f).height(6.dp).background(if (i < unit.done) done else pending, RoundedCornerShape(3.dp)))
        }
    }
}

/** How many cards are due, three of them, and one button. */
@Composable fun ReviewSummary(due: Int, sample: List<VocabularyCard>, total: Int, onReview: () -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().height(6.dp).background(MaterialTheme.colorScheme.onBackground))
        Column(Modifier.padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (total == 0) Text("Aún no has guardado palabras", style = MaterialTheme.typography.headlineSmall)
            else Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.semantics(mergeDescendants = true) { }) {
                Text(due.toString(), style = MaterialTheme.typography.displayLarge.copy(fontFamily = StudyPoster))
                Text(if (due == 1) "palabra para repasar hoy" else "palabras para repasar hoy", style = MaterialTheme.typography.bodyLarge)
            }
            sample.forEach { card ->
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(card.form, fontWeight = FontWeight.Bold)
                    Text(card.meaningEs.substringBefore(";"), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (due > sample.size && sample.isNotEmpty()) Text("y ${due - sample.size} más", color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (total == 0) Text("En una unidad, elige una palabra y guárdala: aparecerá aquí.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Button(onReview, Modifier.focusOutline().fillMaxWidth().heightIn(min = 52.dp).semantics { contentDescription = "Repasar ahora" },
                colors = ButtonDefaults.buttonColors(containerColor = StudyPalette.Yellow, contentColor = StudyPalette.Ink)) {
                Text(if (due > 0) "Repasar ahora" else "Ver mis tarjetas", fontWeight = FontWeight.Bold)
            }
        }
    }
}

private enum class ShelfFilter(val label: String) { ALL("Todas"), STARTED("Empezadas"), NEW("Sin empezar") }

/** The units as coloured covers in a grid, with a filter. [current] is marked as where the learner is. */
@Composable fun UnitShelf(units: List<UnitSummary>, current: UnitSummary?, enabled: Boolean, title: String, onOpen: (UnitSummary) -> Unit) {
    var filter by remember { mutableStateOf(ShelfFilter.ALL) }
    FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalArrangement = Arrangement.spacedBy(8.dp),
        itemVerticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.semantics { heading() })
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ShelfFilter.entries.forEach { f ->
                FilterChip(selected = filter == f, onClick = { filter = f }, label = { Text(f.label) },
                    modifier = Modifier.focusOutline().heightIn(min = 44.dp).semantics { contentDescription = "Filtrar unidades: ${f.label}" })
            }
        }
    }
    val shown = units.filter { when (filter) { ShelfFilter.ALL -> true; ShelfFilter.STARTED -> it.started; ShelfFilter.NEW -> !it.started } }
    if (shown.isEmpty()) Text(when (filter) {
        ShelfFilter.STARTED -> "Aún no has empezado ninguna. La primera que abras aparecerá aquí."
        ShelfFilter.NEW -> "Ya has empezado todas las unidades."
        ShelfFilter.ALL -> "Esta copia no trae unidades todavía."
    }, color = MaterialTheme.colorScheme.onSurfaceVariant)
    FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        shown.forEach { unit -> UnitCover(unit, unit.lesson == current?.lesson, enabled) { onOpen(unit) } }
    }
}

@Composable private fun UnitCover(unit: UnitSummary, here: Boolean, enabled: Boolean, onOpen: () -> Unit) {
    val tone = StudyPalette.toneFor(unit.index)
    val tag = when { unit.progress.submitted -> "Hecha"; here -> "Aquí vas"; else -> unit.level?.let { "$it propuesto" } ?: "" }
    // Same action names as the former list buttons, which the Windows checks and screen readers announce.
    val action = when { unit.progress.submitted -> "Ver mi recorrido"; unit.done > 0 -> "Continuar lectura"; else -> "Empezar lectura" }
    Surface(onClick = onOpen, enabled = enabled, color = tone.background, contentColor = tone.ink, shape = MaterialTheme.shapes.large,
        modifier = Modifier.focusOutline().padding(3.dp)
            .then(if (here) Modifier.border(3.dp, MaterialTheme.colorScheme.onBackground, MaterialTheme.shapes.large).padding(5.dp) else Modifier)
            .width(176.dp).heightIn(min = 236.dp)
            .clearAndSetSemantics {
                contentDescription = "Abrir lección: ${unit.lesson.titleEs}"; text = androidx.compose.ui.text.AnnotatedString(action)
                stateDescription = "${unit.done} de ${unit.total} pasos"; role = Role.Button
                onClick(action) { if (enabled) onOpen(); enabled }; if (!enabled) disabled()
            }) {
        Column(Modifier.padding(16.dp).heightIn(min = 204.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                // Big poster number; a finished unit gets the hand stamp instead of a tag.
                Text((unit.index + 1).toString().padStart(2, '0'), color = tone.accent,
                    style = MaterialTheme.typography.displaySmall.copy(fontFamily = StudyPoster, fontWeight = FontWeight.Bold, lineHeight = 36.sp))
                if (unit.progress.submitted) DoneStamp(unit.index + 1, tone.accent, size = 58.dp, turn = -8f - (unit.index % 3) * 4f)
                else Text(tag, color = tone.accent, style = MaterialTheme.typography.labelMedium)
            }
            Spacer(Modifier.height(4.dp))
            Text(unit.phrase?.form ?: "Lectura", style = MaterialTheme.typography.headlineMedium.copy(fontFamily = StudyPoster, fontWeight = FontWeight.SemiBold),
                maxLines = 3, overflow = TextOverflow.Ellipsis)
            Text(unit.title, style = MaterialTheme.typography.bodyMedium, maxLines = 3, overflow = TextOverflow.Ellipsis)
            Box(Modifier.fillMaxWidth().height(5.dp).background(tone.ink.copy(alpha = 0.25f), RoundedCornerShape(3.dp))) {
                Box(Modifier.fillMaxWidth(if (unit.total == 0) 0f else unit.done.toFloat() / unit.total).fillMaxHeight()
                    .background(tone.accent, RoundedCornerShape(3.dp)))
            }
        }
    }
}
