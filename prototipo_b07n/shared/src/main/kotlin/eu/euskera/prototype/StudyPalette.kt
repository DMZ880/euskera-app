package eu.euskera.prototype

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Colour decisions in one place, so contrast can be checked without opening a window. */
object StudyPalette {
    val Ivory = Color(0xFFFFFAF0)
    val Ink = Color(0xFF121212)
    val HeaderBlack = Color(0xFF101010)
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
