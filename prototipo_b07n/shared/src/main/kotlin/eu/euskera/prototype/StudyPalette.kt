package eu.euskera.prototype

import androidx.compose.foundation.Canvas
import androidx.compose.ui.draw.drawBehind
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.drawText
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Colour decisions in one place, so contrast can be checked without opening a window. */
object StudyPalette {
    val Ivory = Color(0xFFFFFAF0)
    val Ink = Color(0xFF121212)
    val HeaderBlack = Color(0xFF101010)
    /** Display settings panel that unfolds under the black header. */
    val HeaderPanel = Color(0xFF1E1E1E)
    val Yellow = Color(0xFFFFDC26)
    /** Secondary text on the black header (AA on HeaderBlack). */
    val HeaderMuted = Color(0xFFB4AEA2)

    val light: ColorScheme = lightColorScheme(
        primary = Ink, onPrimary = Ivory,
        primaryContainer = Yellow, onPrimaryContainer = Ink,
        secondary = Color(0xFF202ECC), onSecondary = Ivory,
        secondaryContainer = Color(0xFFE4E6FA), onSecondaryContainer = Ink,
        background = Ivory, onBackground = Ink,
        surface = Color(0xFFFFFDF7), onSurface = Ink,
        surfaceVariant = Color(0xFFF3EDDF), onSurfaceVariant = Color(0xFF4F4A42),
        error = Color(0xFFA1311B), onError = Ivory,
        errorContainer = Color(0xFFFBE1D9), onErrorContainer = Color(0xFF5A1606),
        outline = Color(0xFF7A746A), outlineVariant = Color(0xFFDDD5C4)
    )

    val dark: ColorScheme = darkColorScheme(
        primary = Yellow, onPrimary = Ink,
        primaryContainer = Color(0xFF3A3300), onPrimaryContainer = Color(0xFFFFF3B0),
        secondary = Color(0xFFA9B0FF), onSecondary = Ink,
        secondaryContainer = Color(0xFF262B5C), onSecondaryContainer = Ivory,
        background = Ink, onBackground = Ivory,
        surface = Color(0xFF1E1E1E), onSurface = Ivory,
        surfaceVariant = Color(0xFF2B2B2B), onSurfaceVariant = Color(0xFFCFC9BC),
        error = Color(0xFFFF8A70), onError = Ink,
        errorContainer = Color(0xFF5A1606), onErrorContainer = Color(0xFFFFDAD0),
        outline = Color(0xFF8F897E), outlineVariant = Color(0xFF3D3A35)
    )

    /** One cover colour per unit, in catalogue order: background, light text and accent. */
    data class UnitTone(val background: Color, val accent: Color, val ink: Color = Ivory)

    val unitTones = listOf(
        UnitTone(Color(0xFF202ECC), Color(0xFFFFDC26)),
        UnitTone(Color(0xFF692782), Color(0xFFFFB38A)),
        UnitTone(Color(0xFF09473B), Color(0xFF95E0BE)),
        UnitTone(Color(0xFFB3261E), Color(0xFFFFE3B3)),
        UnitTone(Color(0xFF0B5C8E), Color(0xFFBFE6FF)),
        UnitTone(Color(0xFF7A3E00), Color(0xFFFFD27A)),
        UnitTone(Color(0xFF3D2C8D), Color(0xFFC9C2FF)),
        UnitTone(Color(0xFF8C1C5A), Color(0xFFFFC2E0)),
        UnitTone(Color(0xFF1F5C2E), Color(0xFFD4F28A)),
        UnitTone(Color(0xFF5B4636), Color(0xFFF2D9B8)),
        UnitTone(Color(0xFF00626A), Color(0xFFA8F0EA)),
        UnitTone(Color(0xFF121212), Color(0xFFFFDC26))
    )

    /** Stable tone for the unit at [index] of the catalogue; more units than tones reuse them in order. */
    fun toneFor(index: Int): UnitTone = unitTones[Math.floorMod(index, unitTones.size)]

    /** WCAG 2.x contrast ratio between two opaque colours. */
    fun contrast(a: Color, b: Color): Double {
        val la = a.luminance().toDouble(); val lb = b.luminance().toDouble()
        return (maxOf(la, lb) + 0.05) / (minOf(la, lb) + 0.05)
    }
}

/** Four-armed Basque symbol drawn from circle arcs (each arm: one large and two small half circles). */
@Composable fun Lauburu(color: Color, modifier: Modifier = Modifier, size: Dp = 32.dp) {
    Canvas(modifier.size(size)) {
        val r = this.size.minDimension / 2f
        val c = Offset(this.size.width / 2f, this.size.height / 2f)
        val arm = Path().apply {
            moveTo(c.x, c.y)
            arcTo(Rect(Offset(c.x, c.y - r / 2f), r / 2f), 90f, 180f, false)
            arcTo(Rect(Offset(c.x, c.y - 3f * r / 4f), r / 4f), 270f, 180f, false)
            arcTo(Rect(Offset(c.x, c.y - r / 4f), r / 4f), 270f, -180f, false)
            close()
        }
        repeat(4) { i -> rotate(90f * i, c) { drawPath(arm, color) } }
    }
}

/** Gear for the display settings: eight teeth around a ring, drawn here so no icon set is needed. */
@Composable fun GearIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 24.dp) {
    Canvas(modifier.size(size)) {
        val r = this.size.minDimension / 2f
        val c = Offset(this.size.width / 2f, this.size.height / 2f)
        val tooth = Size(r * 0.38f, r * 0.5f)
        repeat(8) { i -> rotate(45f * i, c) {
            drawRoundRect(color, Offset(c.x - tooth.width / 2f, c.y - r), tooth, CornerRadius(r * 0.1f))
        } }
        drawCircle(color, r * 0.53f, c, style = Stroke(width = r * 0.42f))
    }
}

/** Small pennant for «Señalar un fallo»: a pole and a notched flag, in strokes. */
@Composable fun FlagIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 18.dp) {
    Canvas(modifier.size(size)) {
        val w = this.size.width; val h = this.size.height
        val stroke = Stroke(width = w * 0.1f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawLine(color, Offset(w * 0.22f, h * 0.9f), Offset(w * 0.22f, h * 0.14f), stroke.width, StrokeCap.Round)
        val flag = Path().apply { moveTo(w * 0.22f, h * 0.16f); lineTo(w * 0.78f, h * 0.16f); lineTo(w * 0.64f, h * 0.36f)
            lineTo(w * 0.78f, h * 0.56f); lineTo(w * 0.22f, h * 0.56f) }
        drawPath(flag, color, style = stroke)
    }
}

/** Loudspeaker with one or two sound waves: the same mark beside every Basque phrase that can be heard. */
@Composable fun SpeakerIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 20.dp, waves: Int = 1) {
    Canvas(modifier.size(size)) {
        val w = this.size.width; val h = this.size.height
        val stroke = Stroke(width = w * 0.09f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val body = Path().apply { moveTo(w * 0.14f, h * 0.38f); lineTo(w * 0.32f, h * 0.38f); lineTo(w * 0.54f, h * 0.2f)
            lineTo(w * 0.54f, h * 0.8f); lineTo(w * 0.32f, h * 0.62f); lineTo(w * 0.14f, h * 0.62f); close() }
        drawPath(body, color, style = stroke)
        for (i in 0 until waves) {
            val r = w * (0.16f + 0.14f * i)
            drawArc(color, -50f, 100f, false, Offset(w * 0.56f - r, h * 0.5f - r), Size(2 * r, 2 * r), style = stroke)
        }
    }
}

/** Microphone for «Grabarme». */
@Composable fun MicIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 20.dp) {
    Canvas(modifier.size(size)) {
        val w = this.size.width; val h = this.size.height
        val stroke = Stroke(width = w * 0.09f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawRoundRect(color, Offset(w * 0.37f, h * 0.1f), Size(w * 0.26f, h * 0.46f), CornerRadius(w * 0.13f), style = stroke)
        drawArc(color, 0f, 180f, false, Offset(w * 0.22f, h * 0.2f), Size(w * 0.56f, h * 0.5f), style = stroke)
        drawLine(color, Offset(w * 0.5f, h * 0.72f), Offset(w * 0.5f, h * 0.9f), stroke.width, StrokeCap.Round)
    }
}

/** Disclosure arrow: [turn] 0 points right (folded), 1 points down (unfolded). */
@Composable fun Chevron(turn: Float, color: Color, modifier: Modifier = Modifier, size: Dp = 20.dp) {
    Canvas(modifier.size(size)) {
        val w = this.size.width; val h = this.size.height
        rotate(90f * turn, Offset(w / 2f, h / 2f)) {
            val path = Path().apply { moveTo(w * 0.38f, h * 0.2f); lineTo(w * 0.68f, h * 0.5f); lineTo(w * 0.38f, h * 0.8f) }
            drawPath(path, color, style = Stroke(width = w * 0.13f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}

/**
 * Points of a line that wobbles like a pen stroke. Deterministic for a [seed], so the same word keeps the same
 * stroke between frames and launches; [wobble] is the largest offset as a fraction of the height.
 */
fun handStroke(width: Float, height: Float, seed: Int, wobble: Float = 0.35f): List<Offset> {
    val random = java.util.Random(seed.toLong())
    val steps = maxOf(4, (width / 28f).toInt())
    val mid = height * 0.55f
    return (0..steps).map { i ->
        val x = width * i / steps
        // The pen starts a little low, rises and tails off, as a quick underline does.
        val drift = (i.toFloat() / steps - 0.5f) * height * 0.25f
        Offset(x, mid - drift + (random.nextFloat() - 0.5f) * 2f * wobble * height)
    }
}

/** Draws a hand stroke across this scope's width, inside the horizontal band that starts at [top] and is [band] tall. */
fun androidx.compose.ui.graphics.drawscope.DrawScope.drawHandStroke(color: Color, seed: Int, top: Float, band: Float, thickness: Float) {
    val points = handStroke(size.width, band, seed).map { Offset(it.x, it.y + top) }
    val path = Path().apply {
        moveTo(points.first().x, points.first().y)
        points.zipWithNext().forEach { (a, b) -> quadraticTo(a.x, a.y, (a.x + b.x) / 2f, (a.y + b.y) / 2f) }
        lineTo(points.last().x, points.last().y)
    }
    drawPath(path, color, style = Stroke(width = thickness, cap = StrokeCap.Round, join = StrokeJoin.Round))
    // A thinner second pass, slightly offset: ink that went over the line twice.
    translate(left = thickness * 0.6f, top = thickness * 0.35f) {
        drawPath(path, color.copy(alpha = color.alpha * 0.55f), style = Stroke(width = thickness * 0.45f, cap = StrokeCap.Round))
    }
}

/** Underlines this element with a hand stroke just below its bottom edge (it draws outside its bounds, no layout change). */
fun Modifier.handUnderline(color: Color, seed: Int, thickness: Dp = 3.dp): Modifier = this.then(
    Modifier.drawBehind { drawHandStroke(color, seed, size.height - thickness.toPx(), thickness.toPx() * 2.5f, thickness.toPx()) })

/**
 * Round rubber stamp for a finished unit: double ring, the unit number and a tick, turned a few degrees as if pressed
 * by hand. No words, so nothing has to be translated or checked.
 */
@Composable fun DoneStamp(number: Int, color: Color, modifier: Modifier = Modifier, size: Dp = 64.dp, turn: Float = -12f) {
    val measurer = androidx.compose.ui.text.rememberTextMeasurer()
    val style = androidx.compose.ui.text.TextStyle(color = color, fontFamily = StudyPoster, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
        fontSize = androidx.compose.ui.unit.TextUnit(size.value * 0.3f, androidx.compose.ui.unit.TextUnitType.Sp))
    Canvas(modifier.size(size)) {
        val r = this.size.minDimension / 2f
        val c = Offset(this.size.width / 2f, this.size.height / 2f)
        rotate(turn, c) {
            drawCircle(color, r * 0.94f, c, style = Stroke(width = r * 0.09f))
            drawCircle(color, r * 0.76f, c, style = Stroke(width = r * 0.04f))
            val label = measurer.measure(number.toString().padStart(2, '0'), style)
            drawText(label, topLeft = Offset(c.x - label.size.width / 2f, c.y - r * 0.5f - label.size.height * 0.1f))
            val tick = Path().apply { moveTo(c.x - r * 0.32f, c.y + r * 0.22f); lineTo(c.x - r * 0.08f, c.y + r * 0.44f); lineTo(c.x + r * 0.36f, c.y + r * 0.02f) }
            drawPath(tick, color, style = Stroke(width = r * 0.12f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}
