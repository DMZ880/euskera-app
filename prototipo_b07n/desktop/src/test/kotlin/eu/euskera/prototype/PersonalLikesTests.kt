package eu.euskera.prototype

import eu.euskera.prototype.content.*
import eu.euskera.prototype.evaluation.*
import org.junit.Test
import java.io.File
import java.nio.file.Files
import kotlin.test.*

/** Shipped D09 «Qué me gusta y cómo estoy»: typed answers, variants, negatives, unknowns, and earlier units' progress untouched. */
class PersonalLikesTests {
    private val packageId = "euskera.personal.gustos"
    private fun isolated(block: (File) -> Unit) {
        val root = Files.createTempDirectory("d09-test-").toFile().canonicalFile
        try { block(root) } finally {
            check(root.parentFile == File(System.getProperty("java.io.tmpdir")).canonicalFile && root.name.startsWith("d09-test-"))
            root.deleteRecursively()
        }
    }
    private fun resource(path: String) = requireNotNull(javaClass.getResourceAsStream("/personal-practice/$path")).use { it.readBytes() }

    @Test fun everyAnswerVariantNegativeAndUnknownHasItsDeclaredOutcomeAndNoLetterWins() = isolated { root ->
        val repo = PersonalPracticeCatalog.open(root)
        val lesson = repo.lessons().single { it.packageRef.id == packageId }
        assertEquals(17, lesson.steps.size) // situation + input + 15 tasks
        assertEquals("A1", repo.level(lesson))
        assertTrue(repo.sourcePracticeNotice(lesson)!!.contains("sin revisión profesional"))
        fun result(step: String, raw: String) = repo.evaluate(lesson, lesson.steps.single { it.id == step }.exercise!!, raw, ResponseOrigin.USER)
        val accepted = mapOf(
            "write-read" to listOf("Irakurtzea gustatzen zait.", "Irakurtzea gustatzen zait", " irakurtzea GUSTATZEN zait "),
            "write-city" to listOf("Hiri hau gustatzen zait.", "Hiri hau gustatzen zait"),
            "write-prefer" to listOf("Nahiago dut zinemara joan.", "Nahiago dut zinemara joan"),
            "gap-like" to listOf("""["gustatzen","Nahiago"]""", """["Gustatzen"," nahiago"]"""),
            "gloss-walk" to listOf("Me gustaría pasear", "me gustaria pasear"),
            "write-hungry" to listOf("Gose naiz.", "Gose naiz"),
            "write-thirsty" to listOf("Egarri naiz.", "Egarri naiz"),
            "gloss-cold" to listOf("Tengo frío", "tengo frio"),
            "gloss-hot" to listOf("Tengo calor"),
            "write-well" to listOf("Oso ondo nago.", "Oso ondo nago"),
            "write-notwell" to listOf("Ez nago oso ondo.", "Ez nago oso ondo"),
            "gloss-hard" to listOf("Es difícil", "es dificil"),
            "write-easy" to listOf("Erraza da.", "Erraza da"),
            "gloss-books" to listOf("¿Qué clase de libros le gusta leer?", "Qué clase de libros le gusta leer", "que clase de libros le gusta leer"))
        for ((key, answers) in accepted) for (answer in answers) {
            assertEquals(EvaluationOutcome.ACCEPTED, result(key, answer).outcome, "$key:$answer")
            val explanation = assertNotNull(repo.correctionExplanation(lesson, lesson.steps.single { it.id == key }.exercise!!))
            assertTrue(explanation.references.isNotEmpty())
        }
        val rejected = mapOf(
            "write-read" to listOf("Hiri hau gustatzen zait."),
            "write-city" to listOf("Irakurtzea gustatzen zait."),
            "write-prefer" to listOf("Irakurtzea gustatzen zait."),
            "gap-like" to listOf("""["Nahiago","gustatzen"]"""),
            "gloss-walk" to listOf("Me gusta pasear"),
            "write-hungry" to listOf("Egarri naiz."),
            "write-thirsty" to listOf("Gose naiz."),
            "gloss-cold" to listOf("Tengo calor"),
            "gloss-hot" to listOf("Tengo frío"),
            "write-well" to listOf("Ez nago oso ondo."),
            "write-notwell" to listOf("Oso ondo nago."),
            "gloss-hard" to listOf("Es fácil"),
            "write-easy" to listOf("Zaila da."),
            "gloss-books" to listOf("¿Qué clase de libros te gusta leer?"))
        for ((key, answers) in rejected) for (answer in answers) assertEquals(EvaluationOutcome.REJECTED, result(key, answer).outcome, "$key:$answer")
        // Not covered by the dossier: pending, never «wrong». A gap needs a JSON array; anything else is pending too.
        for (key in accepted.keys) {
            val unknown = if (key == "gap-like") """["otra","respuesta"]""" else "otra respuesta no contrastada"
            assertEquals(EvaluationOutcome.NEEDS_REVIEW, result(key, unknown).outcome, key)
        }
        // The point of the unit: a bare letter or a guess never passes any task.
        for (key in accepted.keys + "free-likes") for (letter in listOf("A", "B", "C"))
            assertNotEquals(EvaluationOutcome.ACCEPTED, result(key, letter).outcome, "$key:$letter")
        // Free production is always pending review, even when it equals the comparison model.
        assertEquals(EvaluationOutcome.NEEDS_REVIEW, result("free-likes", "Irakurtzea gustatzen zait. Gose naiz.").outcome)
    }

    @Test fun journeyAndCardsSurviveReopen() = isolated { root ->
        val repo = PersonalPracticeCatalog.open(root)
        val lesson = repo.lessons().single { it.packageRef.id == packageId }
        var clock = 0L
        fun stamp(store: Store) = EventStamp(uuid(), uuid(), store.deviceId(), clock++, "2026-12-12T10:00:00Z", "2026-12-12T10:00:00Z")
        val words = repo.vocabulary(lesson, "input")
        assertEquals(setOf("gustatzen zait", "Nahiago dut", "Gose naiz", "Hotz naiz", "Zaila da"), words.map { it.form }.toSet())
        val answers = mapOf("write-read" to "Irakurtzea gustatzen zait.", "write-city" to "Hiri hau gustatzen zait.", "write-prefer" to "Nahiago dut zinemara joan.",
            "gap-like" to """["gustatzen","Nahiago"]""", "gloss-walk" to "Me gustaría pasear", "write-hungry" to "Gose naiz.", "write-thirsty" to "Egarri naiz.",
            "gloss-cold" to "Tengo frío", "gloss-hot" to "Tengo calor", "write-well" to "Oso ondo nago.", "write-notwell" to "Ez nago oso ondo.",
            "gloss-hard" to "Es difícil", "write-easy" to "Erraza da.", "free-likes" to "texto original de prueba", "gloss-books" to "¿Qué clase de libros le gusta leer?")
        lateinit var after: JourneyProgress
        lateinit var cards: List<VocabularyCard>
        Store(root).use { store ->
            val journey = LessonJourney(repo, SqliteProgressRepository(store))
            val service = VocabularyService(repo, SqliteVocabularyRepository(store))
            for (word in words) service.add(lesson, "input", word.id, word.senses.single().id, "ejemplo propio")
            for (step in lesson.steps) {
                val attempt = if (step.exercise == null) null else {
                    val s = stamp(store)
                    journey.submit(lesson, step.id, answers.getValue(step.id), ResponseOrigin.USER, s)
                    s.entityId
                }
                journey.completeStep(lesson, step.id, attempt, stamp(store))
            }
            after = journey.state(lesson)
            assertTrue(after.submitted)
            cards = service.cards()
            assertEquals(5, cards.size)
        }
        val reopened = PersonalPracticeCatalog.open(root)
        Store(root).use { store ->
            assertEquals(after, LessonJourney(reopened, SqliteProgressRepository(store)).state(lesson))
            assertEquals(cards, SqliteVocabularyRepository(store).cards())
        }
    }

    /** Published units are frozen: their manifest hash is part of every saved step and card. D09 must arrive without touching either. */
    @Test fun savedD06D07AndD08ProgressAndCardsSurviveTheArrivalOfD09() = isolated { root ->
        // Real previous host: same pins and bytes, D09 absent.
        val old = PersonalPracticePackages.open(root, root) { path ->
            if (path.startsWith("personal-likes") || path.startsWith("personal-mornings") || path.startsWith("personal-family") || path.startsWith("personal-weather") || path.startsWith("personal-appointment")) error("not in previous build") else resource(path)
        }
        assertEquals(listOf("euskera.personal.identidad", "euskera.personal.datos", "euskera.personal.lugares", "euskera.personal.lugares-escritura", "euskera.personal.horarios", "euskera.personal.bebidas", "euskera.personal.autobus"),
            old.lessons().map { it.packageRef.id })
        val d06 = old.lessons().single { it.packageRef.id == "euskera.personal.lugares" }
        val d07 = old.lessons().single { it.packageRef.id == "euskera.personal.horarios" }
        val d08 = old.lessons().single { it.packageRef.id == "euskera.personal.bebidas" }
        assertEquals("8d640e30e911d55f42dc94fc3468a3961ea23b00c9faf6228f18d2bd27ea912a", d06.manifestSha256, "D06 is frozen: any edit would orphan saved progress")
        assertEquals("4f321deb5d65beb586b9df0160c20c3ba2fe0c6ece021e35dc61643b199f5f43", d07.manifestSha256, "D07 is frozen: any edit would orphan saved progress")
        assertEquals("6abfbd494944f1d088b84227be9896ed5b13e8a73f703694edd772198e6c3aee", d08.manifestSha256, "D08 is frozen: any edit would orphan saved progress")
        var clock = 0L
        fun stamp(store: Store) = EventStamp(uuid(), uuid(), store.deviceId(), clock++, "2026-12-12T10:00:00Z", "2026-12-12T10:00:00Z")
        val d06Answers = mapOf("ask" to "A", "meaning" to "A", "direction" to "A", "question" to "Non dago udaletxea?", "distance" to "B", "state" to "B",
            "write" to "texto original de prueba", "transfer" to "B")
        lateinit var beforeD06: JourneyProgress
        lateinit var beforeD08: JourneyProgress
        lateinit var oldCards: List<VocabularyCard>
        Store(root).use { store ->
            val journey = LessonJourney(old, SqliteProgressRepository(store))
            val service = VocabularyService(old, SqliteVocabularyRepository(store))
            val first = old.vocabulary(d06, "input").first()
            service.add(d06, "input", first.id, first.senses.single().id, "ejemplo propio")
            val second = old.vocabulary(d08, "input").first()
            service.add(d08, "input", second.id, second.senses.single().id, "ejemplo propio")
            for (step in d06.steps) {
                val attempt = if (step.exercise == null) null else {
                    val s = stamp(store); journey.submit(d06, step.id, d06Answers.getValue(step.id), ResponseOrigin.USER, s); s.entityId
                }
                journey.completeStep(d06, step.id, attempt, stamp(store))
            }
            journey.completeStep(d08, "situation", null, stamp(store))
            beforeD06 = journey.state(d06)
            beforeD08 = journey.state(d08)
            assertTrue(beforeD06.submitted)
            assertEquals(listOf("situation"), beforeD08.completedStepIds.toList())
            oldCards = service.cards()
            assertEquals(2, oldCards.size)
        }
        val current = PersonalPracticeCatalog.open(root)
        assertEquals(listOf("euskera.personal.identidad", "euskera.personal.datos", "euskera.personal.lugares", "euskera.personal.lugares-escritura", "euskera.personal.horarios", "euskera.personal.bebidas", packageId, "euskera.personal.mananas", "euskera.personal.familia", "euskera.personal.tiempo", "euskera.personal.cita", "euskera.personal.autobus"),
            current.lessons().map { it.packageRef.id })
        val sameD06 = current.lessons().single { it.packageRef.id == "euskera.personal.lugares" }
        val sameD08 = current.lessons().single { it.packageRef.id == "euskera.personal.bebidas" }
        assertEquals(d06.manifestSha256, sameD06.manifestSha256)
        assertEquals(d08.manifestSha256, sameD08.manifestSha256)
        Store(root).use { store ->
            val journey = LessonJourney(current, SqliteProgressRepository(store))
            assertEquals(beforeD06, journey.state(sameD06))
            assertEquals(beforeD08, journey.state(sameD08))
            assertEquals(oldCards, SqliteVocabularyRepository(store).cards())
            val sibling = current.lessons().single { it.packageRef.id == packageId }
            assertFalse(journey.state(sibling).completedStepIds.any(), "D09 starts clean: it never inherits steps of earlier units")
        }
    }
}
