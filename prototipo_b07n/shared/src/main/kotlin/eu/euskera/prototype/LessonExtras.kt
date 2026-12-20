package eu.euskera.prototype

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import eu.euskera.prototype.content.Lesson
import eu.euskera.prototype.content.LessonExercise
import eu.euskera.prototype.content.LessonStep
import eu.euskera.prototype.evaluation.ResponseShape

/**
 * What the concentration header shows instead of the brand and the week: the unit (or «Repaso»), where you are and how
 * much is done. [total] 0 means no step bar; [detail] replaces «paso N de M».
 */
data class FocusBar(val title: String, val position: Int, val total: Int, val done: Int, val accent: Color, val detail: String? = null) {
    val label: String get() = detail ?: "paso $position de $total"
}

/** Declared answers (solutions and variants) as the learner would have typed them, for the comparison only. */
fun declaredTexts(e: LessonExercise): List<String> = (e.content.solutions + e.content.variants.orEmpty()).map { answer ->
    when (e.content.shape) {
        is ResponseShape.Ordering -> answer.parts.joinToString(" ") { e.tokens[it] ?: it }
        is ResponseShape.Gap -> answer.parts.joinToString(" / ")
        ResponseShape.Translation -> answer.parts.joinToString(" ")
    }
}

/** Where a fault is reported from inside a lesson. Long reading texts are not copied: the unit and step identify them. */
fun reportPlace(lesson: Lesson, step: LessonStep, answer: String?) = ReportPlace(lesson.packageRef.id, lesson.packageRef.version,
    lesson.titleEs.substringBefore(" · "), step.id, step.exercise?.id, step.exercise?.version,
    step.textEu?.takeIf { it.length <= 120 && '\n' !in it }, answer)

/**
 * Two lines, the learner's answer over the nearest declared one. A rejected answer is marked as an error: what changes
 * is struck through in the answer and highlighted in the declared one. A pending answer is not an error: both sides are
 * only underlined, without red.
 */
@Composable fun AnswerComparisonView(comparison: AnswerComparison, rejected: Boolean, speech: SpeechController?) {
    val colors = MaterialTheme.colorScheme
    val learnerMark = if (rejected) SpanStyle(color = colors.error, textDecoration = TextDecoration.LineThrough)
        else SpanStyle(color = colors.secondary, textDecoration = TextDecoration.Underline)
    val referenceMark = if (rejected) SpanStyle(background = StudyPalette.Yellow, color = StudyPalette.Ink, fontWeight = FontWeight.Bold)
        else SpanStyle(color = colors.secondary, textDecoration = TextDecoration.Underline)
    fun line(pieces: List<DiffPiece>, mark: SpanStyle) = buildAnnotatedString {
        pieces.forEach { p -> if (p.changed) withStyle(mark) { append(p.text) } else append(p.text) }
    }
    Column(Modifier.fillMaxWidth().semantics { contentDescription = "Diferencia con la respuesta contrastada: ${comparison.describe()}" },
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        @Composable fun row(label: String, content: @Composable () -> Unit) = FlowRow(Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp), itemVerticalAlignment = Alignment.CenterVertically) {
            Text(label, Modifier.widthIn(min = 180.dp), style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
            content()
        }
        row("Tu respuesta") {
            Text(line(comparison.learner, learnerMark), style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Normal))
        }
        row("Respuesta contrastada") {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(line(comparison.reference, referenceMark), style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Normal))
                SpeakButton(speech, comparison.referenceText, "la respuesta contrastada")
            }
        }
        Text(if (rejected) "Tachado: lo que cambia en tu respuesta. Resaltado: lo que pide la respuesta contrastada."
            else "Subrayado: donde las dos frases no coinciden. Tu versión puede ser válida; las fuentes de esta unidad no la recogen.",
            style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
    }
}
