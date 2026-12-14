package eu.euskera.prototype

import eu.euskera.prototype.content.*
import eu.euskera.prototype.evaluation.*
import org.junit.Test
import java.io.File
import java.nio.file.Files
import kotlin.test.*

/** Shipped D10 «Mi mañana y mis horarios»: typed answers, variants, negatives, unknowns, and earlier units' progress untouched. */
class PersonalMorningsTests {
    private val packageId = "euskera.personal.mananas"
    private fun isolated(block: (File) -> Unit) {
        val root = Files.createTempDirectory("d10-test-").toFile().canonicalFile
        try { block(root) } finally {
            check(root.parentFile == File(System.getProperty("java.io.tmpdir")).canonicalFile && root.name.startsWith("d10-test-"))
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
            "gloss-breakfast" to listOf("¿Y cuándo desayunas?", "Y cuándo desayunas", "y cuando desayunas", "¿Y desayunas?"),
            "gloss-after" to listOf("¿Y qué haces después, durante la mañana?", "Y qué haces después, durante la mañana", "Y que haces despues, durante la mañana"),
            "gloss-shift" to listOf("Tengo el turno de tarde"),
            "gap-until" to listOf("""["joaten","arte"]""", """["Joaten"," arte"]"""),
            "write-work" to listOf("Eta zer ordutan hasten zara lanean?", "Eta zer ordutan hasten zara lanean", " eta zer ORDUTAN hasten zara lanean? "),
            "write-shift" to listOf("Arratsaldeko txanda daukat.", "Arratsaldeko txanda daukat"),
            "gloss-one" to listOf("Hasta la una"),
            "write-two" to listOf("ordu biak arte", "Ordu biak arte"),
            "gap-routine" to listOf("""["dutxatu","duzu"]""", """["Dutxatu"," duzu"]"""),
            "write-breakfast" to listOf("Segidan egiten dut, dutxatu eta jantzi ondoren.", "Segidan egiten dut, dutxatu eta jantzi ondoren"),
            "write-after" to listOf("Eta zer egiten duzu gero, goizean zehar?", "Eta zer egiten duzu gero, goizean zehar"),
            "write-shopping" to listOf("Erosketak egitera joaten naiz ordu biak arte, orduan bazkaltzen dut.", "Erosketak egitera joaten naiz ordu biak arte, orduan bazkaltzen dut"),
            "write-breakfast-q" to listOf("Eta gosaldu?", "Eta gosaldu"),
            "gloss-untilq" to listOf("¿Hasta qué hora?", "Hasta qué hora", "hasta que hora"))
        for ((key, answers) in accepted) for (answer in answers) {
            assertEquals(EvaluationOutcome.ACCEPTED, result(key, answer).outcome, "$key:$answer")
            val explanation = assertNotNull(repo.correctionExplanation(lesson, lesson.steps.single { it.id == key }.exercise!!))
            assertTrue(explanation.references.isNotEmpty())
        }
        val rejected = mapOf(
            "gloss-breakfast" to listOf("¿Y cuándo comes?"),
            "gloss-after" to listOf("¿Y a qué hora empiezas a trabajar?"),
            "gloss-shift" to listOf("Tengo el turno de mañana"),
            "gap-until" to listOf("""["arte","joaten"]"""),
            "write-work" to listOf("Eta zer ordutan jaikitzen zara lanean?"),
            "write-shift" to listOf("Goizeko txanda daukat."),
            "gloss-one" to listOf("Hasta las dos"),
            "write-two" to listOf("ordu bata arte"),
            "gap-routine" to listOf("""["duzu","dutxatu"]"""),
            "write-after" to listOf("Eta zer egiten duzu gero, arratsaldean zehar?"),
            "write-breakfast-q" to listOf("Eta bazkaldu?"),
            "gloss-untilq" to listOf("¿A qué hora?"))
        for ((key, answers) in rejected) for (answer in answers) assertEquals(EvaluationOutcome.REJECTED, result(key, answer).outcome, "$key:$answer")
        // Not covered by the dossier: pending, never «wrong». A gap needs a JSON array; anything else is pending too.
        for (key in accepted.keys) {
            val unknown = if (key.startsWith("gap-")) """["otra","respuesta"]""" else "otra respuesta no contrastada"
            assertEquals(EvaluationOutcome.NEEDS_REVIEW, result(key, unknown).outcome, key)
        }
        // The point of the unit: a bare letter or a guess never passes any task.
        for (key in accepted.keys + "free-morning") for (letter in listOf("A", "B", "C"))
            assertNotEquals(EvaluationOutcome.ACCEPTED, result(key, letter).outcome, "$key:$letter")
        // Free production is always pending review, even when it equals the comparison model.
        assertEquals(EvaluationOutcome.NEEDS_REVIEW, result("free-morning", "Arratsaldeko txanda daukat. Erosketak egitera joaten naiz ordu biak arte.").outcome)
    }

    @Test fun journeyAndCardsSurviveReopen() = isolated { root ->
        val repo = PersonalPracticeCatalog.open(root)
        val lesson = repo.lessons().single { it.packageRef.id == packageId }
        var clock = 0L
        fun stamp(store: Store) = EventStamp(uuid(), uuid(), store.deviceId(), clock++, "2026-12-13T10:00:00Z", "2026-12-13T10:00:00Z")
        val words = repo.vocabulary(lesson, "input")
        assertEquals(setOf("gosaldu", "Erosketak egitera", "arte", "txanda", "hasten zara"), words.map { it.form }.toSet())
        val answers = mapOf("gloss-breakfast" to "¿Y cuándo desayunas?", "gloss-after" to "¿Y qué haces después, durante la mañana?", "gloss-shift" to "Tengo el turno de tarde",
            "gap-until" to """["joaten","arte"]""", "write-work" to "Eta zer ordutan hasten zara lanean?", "write-shift" to "Arratsaldeko txanda daukat.",
            "gloss-one" to "Hasta la una", "write-two" to "ordu biak arte", "gap-routine" to """["dutxatu","duzu"]""",
            "write-breakfast" to "Segidan egiten dut, dutxatu eta jantzi ondoren.", "write-after" to "Eta zer egiten duzu gero, goizean zehar?",
            "write-shopping" to "Erosketak egitera joaten naiz ordu biak arte, orduan bazkaltzen dut.", "write-breakfast-q" to "Eta gosaldu?",
            "free-morning" to "texto original de prueba", "gloss-untilq" to "¿Hasta qué hora?")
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

    /** Published units are frozen: their manifest hash is part of every saved step and card. D10 must arrive without touching either. */
    @Test fun savedD06D08AndD09ProgressAndCardsSurviveTheArrivalOfD10() = isolated { root ->
        // Real previous host: same pins and bytes, D10 absent.
        val old = PersonalPracticePackages.open(root, root) { path ->
            if (path.startsWith("personal-mornings") || path.startsWith("personal-family") || path.startsWith("personal-weather") || path.startsWith("personal-appointment")) error("not in previous build") else resource(path)
        }
        assertEquals(listOf("euskera.personal.identidad", "euskera.personal.datos", "euskera.personal.lugares", "euskera.personal.lugares-escritura", "euskera.personal.horarios", "euskera.personal.bebidas", "euskera.personal.gustos", "euskera.personal.autobus"),
            old.lessons().map { it.packageRef.id })
        val d06 = old.lessons().single { it.packageRef.id == "euskera.personal.lugares" }
        val d08 = old.lessons().single { it.packageRef.id == "euskera.personal.bebidas" }
        val d09 = old.lessons().single { it.packageRef.id == "euskera.personal.gustos" }
        assertEquals("8d640e30e911d55f42dc94fc3468a3961ea23b00c9faf6228f18d2bd27ea912a", d06.manifestSha256, "D06 is frozen: any edit would orphan saved progress")
        assertEquals("6abfbd494944f1d088b84227be9896ed5b13e8a73f703694edd772198e6c3aee", d08.manifestSha256, "D08 is frozen: any edit would orphan saved progress")
        assertEquals("d98c25745280ee157be63d84d48f665d8c256135e2ba8bfc58a6b9afff9a5948", d09.manifestSha256, "D09 is frozen: any edit would orphan saved progress")
        var clock = 0L
        fun stamp(store: Store) = EventStamp(uuid(), uuid(), store.deviceId(), clock++, "2026-12-13T10:00:00Z", "2026-12-13T10:00:00Z")
        val d06Answers = mapOf("ask" to "A", "meaning" to "A", "direction" to "A", "question" to "Non dago udaletxea?", "distance" to "B", "state" to "B",
            "write" to "texto original de prueba", "transfer" to "B")
        lateinit var beforeD06: JourneyProgress
        lateinit var beforeD09: JourneyProgress
        lateinit var oldCards: List<VocabularyCard>
        Store(root).use { store ->
            val journey = LessonJourney(old, SqliteProgressRepository(store))
            val service = VocabularyService(old, SqliteVocabularyRepository(store))
            val first = old.vocabulary(d06, "input").first()
            service.add(d06, "input", first.id, first.senses.single().id, "ejemplo propio")
            val second = old.vocabulary(d09, "input").first()
            service.add(d09, "input", second.id, second.senses.single().id, "ejemplo propio")
            for (step in d06.steps) {
                val attempt = if (step.exercise == null) null else {
                    val s = stamp(store); journey.submit(d06, step.id, d06Answers.getValue(step.id), ResponseOrigin.USER, s); s.entityId
                }
                journey.completeStep(d06, step.id, attempt, stamp(store))
            }
            journey.completeStep(d09, "situation", null, stamp(store))
            beforeD06 = journey.state(d06)
            beforeD09 = journey.state(d09)
            assertTrue(beforeD06.submitted)
            assertEquals(listOf("situation"), beforeD09.completedStepIds.toList())
            oldCards = service.cards()
            assertEquals(2, oldCards.size)
        }
        val current = PersonalPracticeCatalog.open(root)
        assertEquals(listOf("euskera.personal.identidad", "euskera.personal.datos", "euskera.personal.lugares", "euskera.personal.lugares-escritura", "euskera.personal.horarios", "euskera.personal.bebidas", "euskera.personal.gustos", packageId, "euskera.personal.familia", "euskera.personal.tiempo", "euskera.personal.cita", "euskera.personal.autobus"),
            current.lessons().map { it.packageRef.id })
        val sameD06 = current.lessons().single { it.packageRef.id == "euskera.personal.lugares" }
        val sameD09 = current.lessons().single { it.packageRef.id == "euskera.personal.gustos" }
        assertEquals(d06.manifestSha256, sameD06.manifestSha256)
        assertEquals(d09.manifestSha256, sameD09.manifestSha256)
        Store(root).use { store ->
            val journey = LessonJourney(current, SqliteProgressRepository(store))
            assertEquals(beforeD06, journey.state(sameD06))
            assertEquals(beforeD09, journey.state(sameD09))
            assertEquals(oldCards, SqliteVocabularyRepository(store).cards())
            val sibling = current.lessons().single { it.packageRef.id == packageId }
            assertFalse(journey.state(sibling).completedStepIds.any(), "D10 starts clean: it never inherits steps of earlier units")
        }
    }
}
