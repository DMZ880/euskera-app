package eu.euskera.prototype

import eu.euskera.prototype.content.VocabularyEntry
import eu.euskera.prototype.content.VocabularySense
import kotlinx.serialization.json.JsonObject
import org.junit.Test
import java.time.Instant
import java.time.ZoneId
import kotlin.test.*

class TodayPanelTests {
    private val zone = ZoneId.of("Europe/Madrid")
    private fun event(at: String, occurred: String? = null) =
        LearningEvent("e-$at", "x", "d", 0, at, occurred, "attempt", JsonObject(emptyMap()))

    @Test fun weekCountsOnlyThisWeekByLocalDay() {
        // Thursday 2026-12-17, 10:00 in Madrid.
        val now = Instant.parse("2026-12-17T09:00:00Z")
        val week = studyWeek(listOf(
            event("2026-12-14T08:00:00Z"),                       // Monday
            event("2026-12-14T20:00:00Z"),                       // Monday again
            event("2026-12-15T23:30:00Z"),                       // Wednesday 00:30 local
            event("2026-12-13T10:00:00Z"),                       // previous Sunday
            event("2026-12-20T10:00:00Z"),                       // future
            event("2026-12-01T10:00:00Z", "2026-12-17T08:00:00Z") // occurred today, recorded earlier
        ), now, zone)
        assertEquals(setOf(0, 2, 3), week.studied)
        assertEquals(3, week.today)
    }

    @Test fun weekIgnoresUnreadableTimes() {
        val week = studyWeek(listOf(event("not-a-time")), Instant.parse("2026-12-14T12:00:00Z"), zone)
        assertTrue(week.studied.isEmpty())
        assertEquals(0, week.today)
    }

    private fun entry(form: String, meaning: String) = VocabularyEntry("id", "step", form, null, null, listOf(VocabularySense("s", meaning)))

    @Test fun phraseSplitsMeaningAndExampleWithoutChangingBasque() {
        val p = unitPhrase(entry("irekitzen dute", "abren; en Zer ordutan irekitzen dute arratsaldean?"))
        assertEquals(UnitPhrase("irekitzen dute", "abren", "Zer ordutan irekitzen dute arratsaldean?"), p)
        val q = unitPhrase(entry("Non dago", "¿dónde está/hay…?; en Non dago posta bulego bat?, pregunta por un lugar"))
        assertEquals("Non dago posta bulego bat?", q.example)
        assertEquals("¿dónde está/hay…?", q.meaningEs)
    }

    @Test fun phraseWithoutExampleKeepsTheForm() {
        val p = unitPhrase(entry("Ni", "yo"))
        assertEquals(UnitPhrase("Ni", "yo", null), p)
    }

    @Test fun fiveMainSectionsKeepStableSelectors() {
        assertEquals(listOf("Ir a inicio", "Ir a estudiar", "Ir a repaso", "Abrir progreso", "Ir a más"), StudyDestination.main.map { it.selector })
        assertTrue(StudyDestination.main.all { it.basque != null })
        assertEquals(StudyDestination.entries.size, StudyDestination.entries.map { it.selector }.distinct().size)
        assertEquals(StudyDestination.AUDIO, StudyDestination.MORE.landing)
        assertEquals(StudyDestination.PROGRESS, StudyDestination.PLAN.group)
        assertEquals(listOf(StudyDestination.AUDIO, StudyDestination.MATERIALS, StudyDestination.SETTINGS, StudyDestination.REPORTS), StudyDestination.children(StudyDestination.MORE))
    }
}
