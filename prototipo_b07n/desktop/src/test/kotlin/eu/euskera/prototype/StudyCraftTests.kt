package eu.euskera.prototype

import org.junit.Test
import kotlin.math.abs
import kotlin.test.*

/** The app's own sounds and hand-drawn strokes: generated in code, so they can be checked without a window or speakers. */
class StudyCraftTests {
    private fun seconds(samples: ShortArray) = samples.size.toDouble() / StudySounds.SAMPLE_RATE

    @Test fun cuesAreShort() = SoundCue.entries.forEach { cue ->
        val length = seconds(StudySounds.synthesize(cue))
        assertTrue(length in 0.2..0.8, "$cue dura $length s")
    }

    @Test fun cuesStayQuietAtTheFixedPeak() = SoundCue.entries.forEach { cue ->
        val peak = StudySounds.synthesize(cue).maxOf { abs(it.toInt()) }
        val limit = StudySounds.PEAK * Short.MAX_VALUE
        assertTrue(peak <= limit + 1 && peak >= limit * 0.95, "$cue: pico $peak, límite $limit")
    }

    @Test fun cuesStartAndEndWithoutClicks() = SoundCue.entries.forEach { cue ->
        val samples = StudySounds.synthesize(cue)
        assertTrue(abs(samples.first().toInt()) < 200, "$cue empieza en ${samples.first()}")
        assertTrue(abs(samples.last().toInt()) < 50, "$cue termina en ${samples.last()}")
    }

    @Test fun cuesAreDeterministicAndDistinct() {
        SoundCue.entries.forEach { assertContentEquals(StudySounds.synthesize(it), StudySounds.synthesize(it)) }
        val all = SoundCue.entries.map { StudySounds.synthesize(it).toList() }
        assertEquals(all.size, all.distinct().size)
    }

    @Test fun handStrokeIsStablePerSeedAndSpansTheWidth() {
        val a = handStroke(300f, 12f, seed = 4)
        assertEquals(a, handStroke(300f, 12f, seed = 4))
        assertNotEquals(a, handStroke(300f, 12f, seed = 5))
        assertEquals(0f, a.first().x); assertEquals(300f, a.last().x)
        assertTrue(a.all { it.y in -1.2f..13.2f }, "el trazo se sale de su franja: $a")
    }
}
