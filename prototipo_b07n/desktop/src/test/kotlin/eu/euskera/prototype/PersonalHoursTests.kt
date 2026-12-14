package eu.euskera.prototype

import eu.euskera.prototype.content.*
import eu.euskera.prototype.evaluation.*
import org.junit.Test
import java.io.File
import java.nio.file.Files
import kotlin.test.*

/** Shipped D07 «¿A qué hora abre y cierra?»: typed answers, variants, negatives, unknowns, and earlier units' progress untouched. */
class PersonalHoursTests {
    private val packageId = "euskera.personal.horarios"
    private fun isolated(block: (File) -> Unit) {
        val root = Files.createTempDirectory("d07-test-").toFile().canonicalFile
        try { block(root) } finally {
            check(root.parentFile == File(System.getProperty("java.io.tmpdir")).canonicalFile && root.name.startsWith("d07-test-"))
            root.deleteRecursively()
        }
    }
    private fun resource(path: String) = requireNotNull(javaClass.getResourceAsStream("/personal-practice/$path")).use { it.readBytes() }

    @Test fun everyAnswerVariantNegativeAndUnknownHasItsDeclaredOutcomeAndNoLetterWins() = isolated { root ->
        val repo = PersonalPracticeCatalog.open(root)
        val lesson = repo.lessons().single { it.packageRef.id == packageId }
        assertEquals(16, lesson.steps.size) // situation + input + 14 tasks
        assertEquals("A1", repo.level(lesson))
        assertTrue(repo.sourcePracticeNotice(lesson)!!.contains("sin revisión profesional"))
        fun result(step: String, raw: String) = repo.evaluate(lesson, lesson.steps.single { it.id == step }.exercise!!, raw, ResponseOrigin.USER)
        val accepted = mapOf(
            "write-ask" to listOf("Zer ordu da?", "Zer ordu da", "Zer ordu da, mesedez?", " zer ORDU da? "),
            "write-open" to listOf("Zer ordutan irekitzen dute arratsaldean?", "Zer ordutan irekitzen dute arratsaldean"),
            "write-close" to listOf("Zer ordutan ixten dute taberna?", "Zer ordutan ixten dute taberna"),
            "gap-open-close" to listOf("""["irekitzen","ixten"]""", """["Irekitzen"," ixten"]"""),
            "write-pm" to listOf("Arratsaldeko bostak dira.", "Arratsaldeko bostak dira"),
            "write-half" to listOf("Hamaika eta erdiak dira.", "Hamaika eta erdiak dira"),
            "gloss-quarter" to listOf("Son las cuatro y cuarto.", "Son las cuatro y cuarto", "son las cuatro y cuarto"),
            "gloss-minus" to listOf("Son las tres menos cinco.", "son las tres menos cinco"),
            "write-film" to listOf("Hurrengo filma sei eta erdietan hasiko da.", "Hurrengo filma sei eta erdietan hasiko da"),
            "write-interval" to listOf("Goizeko zortzietatik gaueko bederatzi eta erdietara", "Zortzietatik gaueko bederatzi eta erdietara"),
            "gloss-split" to listOf("De diez de la mañana a dos del mediodía y de cuatro de la tarde a diez de la noche.",
                "De diez de la mañana a dos del mediodia y de cuatro de la tarde a diez de la noche", "De 10:00 a 14:00 y de 16:00 a 22:00"),
            "write-digits" to listOf("bederatzietatik ordu batera", "bederatzietatik ordu bata arte"),
            "write-routine" to listOf("Zazpietan, gutxi gora behera.", "Zazpietan, gutxi gora behera", "Zazpietan"))
        for ((key, answers) in accepted) for (answer in answers) {
            assertEquals(EvaluationOutcome.ACCEPTED, result(key, answer).outcome, "$key:$answer")
            val explanation = assertNotNull(repo.correctionExplanation(lesson, lesson.steps.single { it.id == key }.exercise!!))
            assertTrue(explanation.references.isNotEmpty())
        }
        val rejected = mapOf(
            "write-ask" to listOf("Zer ordutan?", "Zer ordutan"),
            "write-open" to listOf("Zer ordutan ixten dute taberna?"),
            "write-close" to listOf("Zer ordutan ixten dute jatetxea?", "Zer ordutan irekitzen dute arratsaldean?"),
            "gap-open-close" to listOf("""["ixten","irekitzen"]"""),
            "write-pm" to listOf("Goizeko hamarrak dira."),
            "write-half" to listOf("Hamaikak eta laurden dira."),
            "gloss-quarter" to listOf("Son las cuatro y media."),
            "gloss-minus" to listOf("Son las tres y cinco."),
            "write-interval" to listOf("Goizeko bederatzietatik eguerdiko ordu bat eta erdietara."),
            "write-digits" to listOf("hiruretatik bost eta erdietara"))
        for ((key, answers) in rejected) for (answer in answers) assertEquals(EvaluationOutcome.REJECTED, result(key, answer).outcome, "$key:$answer")
        // Not covered by the dossier: pending, never «wrong». A gap needs a JSON array; anything else is pending too.
        for (key in accepted.keys) {
            val unknown = if (key == "gap-open-close") """["otra","respuesta"]""" else "otra respuesta no contrastada"
            assertEquals(EvaluationOutcome.NEEDS_REVIEW, result(key, unknown).outcome, key)
        }
        // Spelling choices the sources disagree on are never decided by the unit: R01 writes «gorabehera» in one word, R02 in three.
        assertEquals(EvaluationOutcome.NEEDS_REVIEW, result("write-routine", "Zazpietan, gutxi gorabehera.").outcome)
        // The point of the unit: a bare letter or a guess never passes any task.
        for (key in accepted.keys + "free-hours") for (letter in listOf("A", "B", "C"))
            assertNotEquals(EvaluationOutcome.ACCEPTED, result(key, letter).outcome, "$key:$letter")
        // Free production is always pending review, even when it equals the comparison model.
        assertEquals(EvaluationOutcome.NEEDS_REVIEW, result("free-hours", "Zer ordutan irekitzen dute arratsaldean? Zer ordutan ixten dute taberna?").outcome)
    }

    @Test fun journeyAndCardsSurviveReopen() = isolated { root ->
        val repo = PersonalPracticeCatalog.open(root)
        val lesson = repo.lessons().single { it.packageRef.id == packageId }
        var clock = 0L
        fun stamp(store: Store) = EventStamp(uuid(), uuid(), store.deviceId(), clock++, "2026-12-11T10:00:00Z", "2026-12-11T10:00:00Z")
        val words = repo.vocabulary(lesson, "input")
        assertEquals(setOf("irekitzen dute", "ixten dute", "eta erdiak", "eta laurden", "gutxi"), words.map { it.form }.toSet())
        val answers = mapOf("write-ask" to "Zer ordu da?", "write-open" to "Zer ordutan irekitzen dute arratsaldean?", "write-close" to "Zer ordutan ixten dute taberna?",
            "gap-open-close" to """["irekitzen","ixten"]""", "write-pm" to "Arratsaldeko bostak dira.", "write-half" to "Hamaika eta erdiak dira.",
            "gloss-quarter" to "Son las cuatro y cuarto.", "gloss-minus" to "Son las tres menos cinco.", "write-film" to "Hurrengo filma sei eta erdietan hasiko da.",
            "write-interval" to "Goizeko zortzietatik gaueko bederatzi eta erdietara",
            "gloss-split" to "De diez de la mañana a dos del mediodía y de cuatro de la tarde a diez de la noche.", "write-digits" to "bederatzietatik ordu batera",
            "free-hours" to "texto original de prueba", "write-routine" to "Zazpietan, gutxi gora behera.")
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

    /** Published units are frozen: their manifest hash is part of every saved step and card. D07 must arrive without touching either. */
    @Test fun savedD06AndD06bProgressAndCardsSurviveTheArrivalOfD07() = isolated { root ->
        // Real previous host: same pins and bytes, D07 absent.
        val old = PersonalPracticePackages.open(root, root) { path ->
            if (path.startsWith("personal-hours") || path.startsWith("personal-drinks") || path.startsWith("personal-likes") || path.startsWith("personal-mornings") || path.startsWith("personal-family") || path.startsWith("personal-weather") || path.startsWith("personal-appointment")) error("not in previous build") else resource(path)
        }
        assertEquals(listOf("euskera.personal.identidad", "euskera.personal.datos", "euskera.personal.lugares", "euskera.personal.lugares-escritura", "euskera.personal.autobus"),
            old.lessons().map { it.packageRef.id })
        val d06 = old.lessons().single { it.packageRef.id == "euskera.personal.lugares" }
        val d06b = old.lessons().single { it.packageRef.id == "euskera.personal.lugares-escritura" }
        assertEquals("8d640e30e911d55f42dc94fc3468a3961ea23b00c9faf6228f18d2bd27ea912a", d06.manifestSha256, "D06 is frozen: any edit would orphan saved progress")
        assertEquals("43341bfd7f9eaae18079d524ed50b5ff43aef06493c5ca7f68e3fedf2bc617c3", d06b.manifestSha256, "D06b is frozen: any edit would orphan saved progress")
        var clock = 0L
        fun stamp(store: Store) = EventStamp(uuid(), uuid(), store.deviceId(), clock++, "2026-12-11T10:00:00Z", "2026-12-11T10:00:00Z")
        val d06Answers = mapOf("ask" to "A", "meaning" to "A", "direction" to "A", "question" to "Non dago udaletxea?", "distance" to "B", "state" to "B",
            "write" to "texto original de prueba", "transfer" to "B")
        lateinit var beforeD06: JourneyProgress
        lateinit var beforeD06b: JourneyProgress
        lateinit var oldCards: List<VocabularyCard>
        Store(root).use { store ->
            val journey = LessonJourney(old, SqliteProgressRepository(store))
            val service = VocabularyService(old, SqliteVocabularyRepository(store))
            val first = old.vocabulary(d06, "input").first()
            service.add(d06, "input", first.id, first.senses.single().id, "ejemplo propio")
            val second = old.vocabulary(d06b, "input").first()
            service.add(d06b, "input", second.id, second.senses.single().id, "ejemplo propio")
            for (step in d06.steps) {
                val attempt = if (step.exercise == null) null else {
                    val s = stamp(store); journey.submit(d06, step.id, d06Answers.getValue(step.id), ResponseOrigin.USER, s); s.entityId
                }
                journey.completeStep(d06, step.id, attempt, stamp(store))
            }
            journey.completeStep(d06b, "situation", null, stamp(store))
            beforeD06 = journey.state(d06)
            beforeD06b = journey.state(d06b)
            assertTrue(beforeD06.submitted)
            assertEquals(listOf("situation"), beforeD06b.completedStepIds.toList())
            oldCards = service.cards()
            assertEquals(2, oldCards.size)
        }
        val current = PersonalPracticeCatalog.open(root)
        assertEquals(listOf("euskera.personal.identidad", "euskera.personal.datos", "euskera.personal.lugares", "euskera.personal.lugares-escritura", packageId, "euskera.personal.bebidas", "euskera.personal.gustos", "euskera.personal.mananas", "euskera.personal.familia", "euskera.personal.tiempo", "euskera.personal.cita", "euskera.personal.autobus"),
            current.lessons().map { it.packageRef.id })
        val sameD06 = current.lessons().single { it.packageRef.id == "euskera.personal.lugares" }
        val sameD06b = current.lessons().single { it.packageRef.id == "euskera.personal.lugares-escritura" }
        assertEquals(d06.manifestSha256, sameD06.manifestSha256)
        assertEquals(d06b.manifestSha256, sameD06b.manifestSha256)
        Store(root).use { store ->
            val journey = LessonJourney(current, SqliteProgressRepository(store))
            assertEquals(beforeD06, journey.state(sameD06))
            assertEquals(beforeD06b, journey.state(sameD06b))
            assertEquals(oldCards, SqliteVocabularyRepository(store).cards())
            val sibling = current.lessons().single { it.packageRef.id == packageId }
            assertFalse(journey.state(sibling).completedStepIds.any(), "D07 starts clean: it never inherits steps of earlier units")
        }
    }
}
