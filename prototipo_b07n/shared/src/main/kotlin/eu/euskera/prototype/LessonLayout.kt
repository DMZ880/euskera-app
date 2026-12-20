package eu.euskera.prototype

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** What the lesson says after an answer. Short on purpose: the diff and the explanation carry the detail. */
object LessonFeedback {
    const val ACCEPTED = "Correcto: coincide con las fuentes de esta práctica."
    const val ACCEPTED_DECLARED = "Correcto: coincide con una respuesta prevista."
    const val REJECTED = "No es correcto. Lee la explicación y vuelve a intentarlo."
    const val REJECTED_DECLARED = "No es correcto. Vuelve a intentarlo."
    const val PENDING = "No estaba prevista: queda pendiente de revisión y no cuenta como error."
    const val DONE = "Unidad terminada. Las respuestas no previstas siguen pendientes de revisión."
    const val CARD_SAVED = "Guardada en tu repaso."

    fun status(outcome: String, explained: Boolean) = when (outcome) {
        "accepted" -> if (explained) ACCEPTED else ACCEPTED_DECLARED
        "rejected" -> if (explained) REJECTED else REJECTED_DECLARED
        else -> PENDING
    }
}

/** A source link reads better as its site than as the whole address. */
fun sourceSite(url: String): String = runCatching { java.net.URI(url).host?.removePrefix("www.") }.getOrNull()
    ?.takeIf { it.isNotBlank() } ?: url.take(40)

/**
 * Rounded secondary action. [onTone] paints it for a coloured unit band (light border on the unit colour); otherwise
 * it follows the theme. [selected] fills it, for toggles.
 */
@Composable fun LessonChip(label: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true,
    selected: Boolean = false, onTone: StudyPalette.UnitTone? = null) {
    val scheme = MaterialTheme.colorScheme
    val border = onTone?.ink?.copy(alpha = 0.55f) ?: scheme.outline
    val fill = if (selected) (onTone?.accent ?: scheme.onBackground) else Color.Transparent
    val ink = if (selected) (onTone?.background ?: scheme.background) else (onTone?.ink ?: scheme.onBackground)
    Surface(onClick = onClick, enabled = enabled, shape = RoundedCornerShape(50), color = fill,
        contentColor = if (enabled) ink else ink.copy(alpha = 0.45f),
        border = if (selected) null else BorderStroke(1.dp, if (enabled) border else border.copy(alpha = 0.35f)),
        modifier = modifier.focusOutline().heightIn(min = 40.dp).semantics { if (selected) stateDescription = "Activado" }) {
        Box(Modifier.padding(horizontal = 16.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
            Text(label, style = MaterialTheme.typography.labelLarge)
        }
    }
}

/** Small tag in the unit's colours naming the kind of step («Ahora, practica»). */
@Composable fun PhaseTag(label: String, tone: StudyPalette.UnitTone) {
    Surface(color = tone.background, contentColor = tone.accent, shape = RoundedCornerShape(50)) {
        Text(label, Modifier.padding(horizontal = 12.dp, vertical = 4.dp), style = MaterialTheme.typography.labelLarge)
    }
}

/** The main button of a step, filled with the unit colour (yellow where the unit colour would vanish on the background). */
@Composable fun toneButtonColors(tone: StudyPalette.UnitTone): ButtonColors {
    val background = MaterialTheme.colorScheme.background
    val usable = StudyPalette.contrast(tone.background, background) >= 1.6
    return ButtonDefaults.buttonColors(containerColor = if (usable) tone.background else StudyPalette.Yellow,
        contentColor = if (usable) tone.ink else StudyPalette.Ink)
}

/** Coloured strip with the result of an answer: green when it matches, red when it is wrong, blue when it waits for review. */
@Composable fun ResultBanner(outcome: String, content: @Composable RowScope.() -> Unit) {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val (fill, ink, mark) = when (outcome) {
        "accepted" -> Triple(if (dark) Color(0xFF173F27) else Color(0xFFDCF2E3), if (dark) Color(0xFFC8F0D4) else Color(0xFF0E4A28), "✓")
        "rejected" -> Triple(MaterialTheme.colorScheme.errorContainer, MaterialTheme.colorScheme.onErrorContainer, "✕")
        else -> Triple(MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer, "?")
    }
    Surface(color = fill, contentColor = ink, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(Modifier.size(32.dp).background(ink, RoundedCornerShape(50)).clearAndSetSemantics { }, contentAlignment = Alignment.Center) {
                Text(mark, color = fill, fontWeight = FontWeight.Bold)
            }
            content()
        }
    }
}

/** Small caption above a group inside a step («Vocabulario de este paso»). */
@Composable fun StepCaption(text: String) =
    Text(text, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
