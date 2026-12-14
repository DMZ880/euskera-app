package eu.euskera.prototype

import eu.euskera.prototype.content.*
import eu.euskera.prototype.evaluation.*
import org.junit.Test
import java.io.File
import java.nio.file.Files
import kotlin.test.*

/** Shipped D08 «¿Qué quieres beber?»: typed answers, variants, negatives, unknowns, and earlier units' progress untouched. */
class PersonalDrinksTests {
    private val packageId = "euskera.personal.bebidas"
    private fun isolated(block: (File) -> Unit) {
        val root = Files.createTempDirectory("d08-test-").toFile().canonicalFile
        try { block(root) } finally {
            check(root.parentFile == File(System.getProperty("java.io.tmpdir")).canonicalFile && root.name.startsWith("d08-test-"))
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
            "write-thirst" to listOf("Egarri zara?", "Egarri zara", " EGARRI zara? "),
            "write-water" to listOf("Baso bat ur nahi duzu?", "Baso bat ur nahi duzu"),
            "write-juice" to listOf("Zuku bat?", "Zuku bat", "zuku bat"),
            "gap-water-juice" to listOf("""["ur","zuku"]""", """["Ur"," zuku"]"""),
            "gloss-wine" to listOf("¿Quizás vino?", "Quizás vino", "quizas vino", "¿Tal vez vino?"),
            "write-soft" to listOf("Edo freskagarri bat?", "Edo freskagarri bat"),
            "gloss-cider" to listOf("También tenemos sidra", "tambien tenemos sidra"),
            "write-txakoli" to listOf("Txakolina ere bai", "txakolina ere bai"),
            "gloss-beer" to listOf("¡Ah! ¡Tú quieres una cerveza!", "Ah! Tu quieres una cerveza"),
            "write-black" to listOf("Kafe hutsa", "kafe hutsa"),
            "gloss-decaf" to listOf("Descafeinado", "descafeinado"),
            "write-latte" to listOf("Kafesnea", "kafesnea"),
            "gloss-little-milk" to listOf("¿Y café con un poco de leche?", "Y cafe con un poco de leche"),
            "write-no-coffee" to listOf("Eta kafea gustatzen ez bazaizu?", "Eta kafea gustatzen ez bazaizu"))
        for ((key, answers) in accepted) for (answer in answers) {
            assertEquals(EvaluationOutcome.ACCEPTED, result(key, answer).outcome, "$key:$answer")
            val explanation = assertNotNull(repo.correctionExplanation(lesson, lesson.steps.single { it.id == key }.exercise!!))
            assertTrue(explanation.references.isNotEmpty())
        }
        val rejected = mapOf(
            "write-water" to listOf("Zuku bat?"),
            "write-juice" to listOf("Baso bat ur nahi duzu?"),
            "gap-water-juice" to listOf("""["zuku","ur"]"""),
            "gloss-wine" to listOf("¿Quizás cerveza?"),
            "write-soft" to listOf("Zuku bat?"),
            "gloss-cider" to listOf("No tenemos sidra", "También tenemos chacolí"),
            "write-txakoli" to listOf("Sagardoa ere badugu"),
            "gloss-beer" to listOf("¡Ah! ¡Tú quieres un vino!"),
            "write-black" to listOf("Kafesnea"),
            "gloss-decaf" to listOf("Cortado"),
            "write-latte" to listOf("Ebakia"),
            "gloss-little-milk" to listOf("¿Y café con leche y en taza grande?"),
            "write-no-coffee" to listOf("Eta kafea esne pixka batekin?"))
        for ((key, answers) in rejected) for (answer in answers) assertEquals(EvaluationOutcome.REJECTED, result(key, answer).outcome, "$key:$answer")
        // Not covered by the dossier: pending, never «wrong». A gap needs a JSON array; anything else is pending too.
        for (key in accepted.keys) {
            val unknown = if (key == "gap-water-juice") """["otra","respuesta"]""" else "otra respuesta no contrastada"
            assertEquals(EvaluationOutcome.NEEDS_REVIEW, result(key, unknown).outcome, key)
        }
        // The point of the unit: a bare letter or a guess never passes any task.
        for (key in accepted.keys + "free-offer") for (letter in listOf("A", "B", "C"))
            assertNotEquals(EvaluationOutcome.ACCEPTED, result(key, letter).outcome, "$key:$letter")
        // Free production is always pending review, even when it equals the comparison model.
        assertEquals(EvaluationOutcome.NEEDS_REVIEW, result("free-offer", "Baso bat ur nahi duzu? Zuku bat?").outcome)
    }

    @Test fun journeyAndCardsSurviveReopen() = isolated { root ->
        val repo = PersonalPracticeCatalog.open(root)
        val lesson = repo.lessons().single { it.packageRef.id == packageId }
        var clock = 0L
        fun stamp(store: Store) = EventStamp(uuid(), uuid(), store.deviceId(), clock++, "2026-12-11T10:00:00Z", "2026-12-11T10:00:00Z")
        val words = repo.vocabulary(lesson, "input")
        assertEquals(setOf("ur", "Zuku", "ardoa", "garagardo", "Kafesnea"), words.map { it.form }.toSet())
        val answers = mapOf("write-thirst" to "Egarri zara?", "write-water" to "Baso bat ur nahi duzu?", "write-juice" to "Zuku bat?",
            "gap-water-juice" to """["ur","zuku"]""", "gloss-wine" to "¿Quizás vino?", "write-soft" to "Edo freskagarri bat?",
            "gloss-cider" to "También tenemos sidra", "write-txakoli" to "Txakolina ere bai", "gloss-beer" to "¡Ah! ¡Tú quieres una cerveza!",
            "write-black" to "Kafe hutsa", "gloss-decaf" to "Descafeinado", "write-latte" to "Kafesnea",
            "gloss-little-milk" to "¿Y café con un poco de leche?", "free-offer" to "texto original de prueba", "write-no-coffee" to "Eta kafea gustatzen ez bazaizu?")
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

    /** Published units are frozen: their manifest hash is part of every saved step and card. D08 must arrive without touching either. */
    @Test fun savedD06D06bAndD07ProgressAndCardsSurviveTheArrivalOfD08() = isolated { root ->
        // Real previous host: same pins and bytes, D08 absent.
        val old = PersonalPracticePackages.open(root, root) { path ->
            if (path.startsWith("personal-drinks") || path.startsWith("personal-likes") || path.startsWith("personal-mornings") || path.startsWith("personal-family") || path.startsWith("personal-weather") || path.startsWith("personal-appointment")) error("not in previous build") else resource(path)
        }
        assertEquals(listOf("euskera.personal.identidad", "euskera.personal.datos", "euskera.personal.lugares", "euskera.personal.lugares-escritura", "euskera.personal.horarios", "euskera.personal.autobus"),
            old.lessons().map { it.packageRef.id })
        val d06 = old.lessons().single { it.packageRef.id == "euskera.personal.lugares" }
        val d06b = old.lessons().single { it.packageRef.id == "euskera.personal.lugares-escritura" }
        val d07 = old.lessons().single { it.packageRef.id == "euskera.personal.horarios" }
        assertEquals("8d640e30e911d55f42dc94fc3468a3961ea23b00c9faf6228f18d2bd27ea912a", d06.manifestSha256, "D06 is frozen: any edit would orphan saved progress")
        assertEquals("43341bfd7f9eaae18079d524ed50b5ff43aef06493c5ca7f68e3fedf2bc617c3", d06b.manifestSha256, "D06b is frozen: any edit would orphan saved progress")
        assertEquals("4f321deb5d65beb586b9df0160c20c3ba2fe0c6ece021e35dc61643b199f5f43", d07.manifestSha256, "D07 is frozen: any edit would orphan saved progress")
        var clock = 0L
        fun stamp(store: Store) = EventStamp(uuid(), uuid(), store.deviceId(), clock++, "2026-12-11T10:00:00Z", "2026-12-11T10:00:00Z")
        val d06Answers = mapOf("ask" to "A", "meaning" to "A", "direction" to "A", "question" to "Non dago udaletxea?", "distance" to "B", "state" to "B",
            "write" to "texto original de prueba", "transfer" to "B")
        lateinit var beforeD06: JourneyProgress
        lateinit var beforeD07: JourneyProgress
        lateinit var oldCards: List<VocabularyCard>
        Store(root).use { store ->
            val journey = LessonJourney(old, SqliteProgressRepository(store))
            val service = VocabularyService(old, SqliteVocabularyRepository(store))
            val first = old.vocabulary(d06, "input").first()
            service.add(d06, "input", first.id, first.senses.single().id, "ejemplo propio")
            val second = old.vocabulary(d07, "input").first()
            service.add(d07, "input", second.id, second.senses.single().id, "ejemplo propio")
            for (step in d06.steps) {
                val attempt = if (step.exercise == null) null else {
                    val s = stamp(store); journey.submit(d06, step.id, d06Answers.getValue(step.id), ResponseOrigin.USER, s); s.entityId
                }
                journey.completeStep(d06, step.id, attempt, stamp(store))
            }
            journey.completeStep(d07, "situation", null, stamp(store))
            beforeD06 = journey.state(d06)
            beforeD07 = journey.state(d07)
            assertTrue(beforeD06.submitted)
            assertEquals(listOf("situation"), beforeD07.completedStepIds.toList())
            oldCards = service.cards()
            assertEquals(2, oldCards.size)
        }
        val current = PersonalPracticeCatalog.open(root)
        assertEquals(listOf("euskera.personal.identidad", "euskera.personal.datos", "euskera.personal.lugares", "euskera.personal.lugares-escritura", "euskera.personal.horarios", packageId, "euskera.personal.gustos", "euskera.personal.mananas", "euskera.personal.familia", "euskera.personal.tiempo", "euskera.personal.cita", "euskera.personal.autobus"),
            current.lessons().map { it.packageRef.id })
        val sameD06 = current.lessons().single { it.packageRef.id == "euskera.personal.lugares" }
        val sameD07 = current.lessons().single { it.packageRef.id == "euskera.personal.horarios" }
        assertEquals(d06.manifestSha256, sameD06.manifestSha256)
        assertEquals(d07.manifestSha256, sameD07.manifestSha256)
        Store(root).use { store ->
            val journey = LessonJourney(current, SqliteProgressRepository(store))
            assertEquals(beforeD06, journey.state(sameD06))
            assertEquals(beforeD07, journey.state(sameD07))
            assertEquals(oldCards, SqliteVocabularyRepository(store).cards())
            val sibling = current.lessons().single { it.packageRef.id == packageId }
            assertFalse(journey.state(sibling).completedStepIds.any(), "D08 starts clean: it never inherits steps of earlier units")
        }
    }
}
