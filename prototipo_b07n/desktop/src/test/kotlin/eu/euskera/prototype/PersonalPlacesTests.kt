package eu.euskera.prototype

import eu.euskera.prototype.content.*
import eu.euskera.prototype.evaluation.*
import org.junit.Test
import java.io.File
import java.nio.file.Files
import kotlin.test.*

/** Shipped D06 «Lugares y servicios»: every declared solution, variant, negative and unknown, plus reopen. */
class PersonalPlacesTests {
    private fun isolated(block: (File) -> Unit) {
        val root = Files.createTempDirectory("d06-test-").toFile().canonicalFile
        try { block(root) } finally {
            check(root.parentFile == File(System.getProperty("java.io.tmpdir")).canonicalFile && root.name.startsWith("d06-test-"))
            root.deleteRecursively()
        }
    }
    @Test fun allSolutionsVariantsNegativesAndUnknownsHaveTheirDeclaredOutcome() = isolated { root ->
        val repo = PersonalPracticeCatalog.open(root)
        val lesson = repo.lessons().single { it.packageRef.id == "euskera.personal.lugares" }
        assertEquals(9, lesson.steps.size)
        assertEquals("A1", repo.level(lesson))
        assertTrue(repo.sourcePracticeNotice(lesson)!!.contains("sin revisión profesional"))
        fun result(step: String, raw: String) = repo.evaluate(lesson, lesson.steps.single { it.id == step }.exercise!!, raw, ResponseOrigin.USER)
        val accepted = mapOf("ask" to listOf("A", " a "), "service" to listOf("posta bulego", "posta bulegoa"),
            "direction" to listOf("A"), "question" to listOf("Non dago udaletxea?", "Non dago udaletxea"),
            "distance" to listOf("B"), "transfer" to listOf("B"))
        for ((key, answers) in accepted) for (answer in answers) {
            assertEquals(EvaluationOutcome.ACCEPTED, result(key, answer).outcome, "$key:$answer")
            val explanation = assertNotNull(repo.correctionExplanation(lesson, lesson.steps.single { it.id == key }.exercise!!))
            assertTrue(explanation.references.isNotEmpty())
        }
        for ((key, wrong) in mapOf("ask" to "B", "service" to "liburudenda", "direction" to "B", "distance" to "A", "transfer" to "A"))
            assertEquals(EvaluationOutcome.REJECTED, result(key, wrong).outcome, key)
        assertEquals(EvaluationOutcome.REJECTED, result("transfer", "C").outcome)
        for (key in accepted.keys) assertEquals(EvaluationOutcome.NEEDS_REVIEW, result(key, "otra respuesta no contrastada").outcome)
        assertEquals(EvaluationOutcome.NEEDS_REVIEW, result("write", "Non dago botika bat? Hurrengo kalean eskuinetara hartu. Hurbil dago?").outcome)
    }
    @Test fun journeyAndCardsSurviveReopen() = isolated { root ->
        val repo = PersonalPracticeCatalog.open(root)
        val lesson = repo.lessons().single { it.packageRef.id == "euskera.personal.lugares" }
        var clock = 0L
        fun stamp(store: Store) = EventStamp(uuid(), uuid(), store.deviceId(), clock++, "2026-12-11T10:00:00Z", "2026-12-11T10:00:00Z")
        val words = repo.vocabulary(lesson, "input")
        assertEquals(setOf("Non dago", "eskuinetara", "Hurbil dago"), words.map { it.form }.toSet())
        lateinit var after: JourneyProgress
        lateinit var cards: List<VocabularyCard>
        Store(root).use { store ->
            val journey = LessonJourney(repo, SqliteProgressRepository(store))
            val service = VocabularyService(repo, SqliteVocabularyRepository(store))
            for (word in words) service.add(lesson, "input", word.id, word.senses.single().id, "ejemplo propio")
            for (step in lesson.steps) {
                val attempt = if (step.exercise == null) null else {
                    val s = stamp(store)
                    val answer = mapOf("ask" to "A", "service" to "posta bulego", "direction" to "A", "question" to "Non dago udaletxea?",
                        "distance" to "B", "write" to "texto original de prueba", "transfer" to "B").getValue(step.id)
                    journey.submit(lesson, step.id, answer, ResponseOrigin.USER, s)
                    s.entityId
                }
                journey.completeStep(lesson, step.id, attempt, stamp(store))
            }
            after = journey.state(lesson)
            assertTrue(after.submitted)
            cards = service.cards()
            assertEquals(3, cards.size)
        }
        val reopened = PersonalPracticeCatalog.open(root)
        Store(root).use { store ->
            assertEquals(after, LessonJourney(reopened, SqliteProgressRepository(store)).state(lesson))
            assertEquals(cards, SqliteVocabularyRepository(store).cards())
        }
    }
}
