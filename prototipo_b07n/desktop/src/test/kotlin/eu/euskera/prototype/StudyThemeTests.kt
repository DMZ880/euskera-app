package eu.euskera.prototype

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import org.junit.Test
import kotlin.test.*

class StudyThemeTests {
    private fun textPairs(s: ColorScheme) = mapOf(
        "onBackground/background" to (s.onBackground to s.background),
        "onSurface/surface" to (s.onSurface to s.surface),
        "onSurfaceVariant/surface" to (s.onSurfaceVariant to s.surface),
        "onSurfaceVariant/surfaceVariant" to (s.onSurfaceVariant to s.surfaceVariant),
        "onPrimary/primary" to (s.onPrimary to s.primary),
        "primary/background" to (s.primary to s.background),
        "onPrimaryContainer/primaryContainer" to (s.onPrimaryContainer to s.primaryContainer),
        "onSecondary/secondary" to (s.onSecondary to s.secondary),
        "secondary/surface" to (s.secondary to s.surface),
        "onSecondaryContainer/secondaryContainer" to (s.onSecondaryContainer to s.secondaryContainer),
        "error/surface" to (s.error to s.surface),
        "onError/error" to (s.onError to s.error),
        "onErrorContainer/errorContainer" to (s.onErrorContainer to s.errorContainer)
    )

    private fun assertAa(name: String, s: ColorScheme) = textPairs(s).forEach { (pair, colors) ->
        val ratio = StudyPalette.contrast(colors.first, colors.second)
        assertTrue(ratio >= 4.5, "$name $pair: contraste $ratio < 4,5")
    }

    @Test fun lightSchemeMeetsAaForText() = assertAa("claro", StudyPalette.light)

    @Test fun darkSchemeMeetsAaForText() = assertAa("oscuro", StudyPalette.dark)

    @Test fun outlinesAreVisibleAsComponentBorders() {
        listOf(StudyPalette.light, StudyPalette.dark).forEach { s ->
            assertTrue(StudyPalette.contrast(s.outline, s.background) >= 3.0)
            assertTrue(StudyPalette.contrast(s.onSurface, s.surface) >= 3.0, "contorno de foco")
        }
    }

    @Test fun lightSchemeKeepsReferenceIvoryAndInk() {
        assertEquals(Color(0xFFFFFAF0), StudyPalette.light.background)
        assertEquals(Color(0xFF121212), StudyPalette.light.onBackground)
        assertEquals(Color(0xFF121212), StudyPalette.dark.background)
    }

    @Test fun headerTextAndSymbolAreReadable() {
        assertTrue(StudyPalette.contrast(StudyPalette.Ivory, StudyPalette.HeaderBlack) >= 7.0)
        assertTrue(StudyPalette.contrast(StudyPalette.Yellow, StudyPalette.HeaderBlack) >= 7.0)
        // Display settings panel under the header: captions, labels and the selected size.
        assertTrue(StudyPalette.contrast(StudyPalette.Ivory, StudyPalette.HeaderPanel) >= 7.0)
        assertTrue(StudyPalette.contrast(StudyPalette.HeaderMuted, StudyPalette.HeaderPanel) >= 4.5)
        assertTrue(StudyPalette.contrast(StudyPalette.Ink, StudyPalette.Yellow) >= 7.0)
    }

    @Test fun twelveDistinctUnitTonesAllReadable() {
        val tones = StudyPalette.unitTones
        assertEquals(12, tones.size)
        assertEquals(12, tones.map { it.background }.distinct().size)
        tones.forEachIndexed { i, t ->
            assertTrue(StudyPalette.contrast(t.ink, t.background) >= 4.5, "unidad ${i + 1}: texto")
            assertTrue(StudyPalette.contrast(t.accent, t.background) >= 4.5, "unidad ${i + 1}: acento")
        }
    }

    @Test fun unitToneIsStableAndWraps() {
        assertEquals(StudyPalette.unitTones[0], StudyPalette.toneFor(0))
        assertEquals(StudyPalette.unitTones[11], StudyPalette.toneFor(11))
        assertEquals(StudyPalette.toneFor(0), StudyPalette.toneFor(12))
        assertEquals(StudyPalette.toneFor(11), StudyPalette.toneFor(-1))
    }
}
