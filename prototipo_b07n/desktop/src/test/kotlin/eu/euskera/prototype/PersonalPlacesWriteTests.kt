package eu.euskera.prototype

import eu.euskera.prototype.content.*
import eu.euskera.prototype.evaluation.*
import org.junit.Test
import java.io.File
import java.nio.file.Files
import kotlin.test.*

/** Shipped D06b «Lugares y servicios · escribir»: typed answers, variants, negatives, unknowns, and D06 progress untouched. */
class PersonalPlacesWriteTests {
    private val packageId = "euskera.personal.lugares-escritura"
    private fun isolated(block: (File) -> Unit) {
        val root = Files.createTempDirectory("d06b-test-").toFile().canonicalFile
        try { block(root) } finally {
            check(root.parentFile == File(System.getProperty("java.io.tmpdir")).canonicalFile && root.name.startsWith("d06b-test-"))
            root.deleteRecursively()
        }
    }
    private fun resource(path: String) = requireNotNull(javaClass.getResourceAsStream("/personal-practice/$path")).use { it.readBytes() }

    @Test fun everyAnswerVariantNegativeAndUnknownHasItsDeclaredOutcomeAndNoLetterWins() = isolated { root ->
        val repo = PersonalPracticeCatalog.open(root)
        val lesson = repo.lessons().single { it.packageRef.id == packageId }
        assertEquals(13, lesson.steps.size) // situation + input + 11 tasks
        assertEquals("A1", repo.level(lesson))
        assertTrue(repo.sourcePracticeNotice(lesson)!!.contains("sin revisión profesional"))
        fun result(step: String, raw: String) = repo.evaluate(lesson, lesson.steps.single { it.id == step }.exercise!!, raw, ResponseOrigin.USER)
        val accepted = mapOf(
            "write-post" to listOf("Non dago posta bulego bat?", "Non dago posta bulego bat", " non dago POSTA bulego bat? "),
            "write-book" to listOf("Non dago liburudenda bat?", "Non dago liburudenda bat"),
            "gloss-far" to listOf("¿Está lejos?", "Está lejos", "Esta lejos", "¿Queda lejos?", "queda lejos"),
            "gloss-near" to listOf("¿Está cerca?", "esta cerca", "¿Queda cerca?"),
            "write-left" to listOf("Hurrengo kalean ezkerretara hartu.", "Hurrengo kalean ezkerretara hartu"),
            "gap-state" to listOf("""["udaletxera","udaletxean"]""", """["Udaletxera"," udaletxean"]"""),
            "write-is" to listOf("Juliana udaletxean dago.", "Juliana udaletxean dago"),
            "gloss-goes" to listOf("Juliana va al ayuntamiento.", "Juliana va al ayuntamiento"),
            "write-straight" to listOf("Beti zuzen!", "Beti zuzen"),
            "write-right" to listOf("Hurrengo kalean eskuinetara hartu.", "Hurrengo kalean eskuinetara hartu"))
        for ((key, answers) in accepted) for (answer in answers) {
            assertEquals(EvaluationOutcome.ACCEPTED, result(key, answer).outcome, "$key:$answer")
            val explanation = assertNotNull(repo.correctionExplanation(lesson, lesson.steps.single { it.id == key }.exercise!!))
            assertTrue(explanation.references.isNotEmpty())
        }
        val rejected = mapOf(
            "write-post" to listOf("Non dago liburudenda bat?", "Non dago udaletxea"),
            "write-book" to listOf("Non dago posta bulego bat?"),
            "gloss-far" to listOf("¿Está cerca?", "esta cerca"),
            "gloss-near" to listOf("¿Está lejos?"),
            "write-left" to listOf("Hurrengo kalean eskuinetara hartu."),
            "gap-state" to listOf("""["udaletxean","udaletxera"]"""),
            "write-is" to listOf("Juliana udaletxera doa."),
            "gloss-goes" to listOf("Juliana está en el ayuntamiento."),
            "write-right" to listOf("Hurrengo kalean ezkerretara hartu"))
        for ((key, answers) in rejected) for (answer in answers) assertEquals(EvaluationOutcome.REJECTED, result(key, answer).outcome, "$key:$answer")
        // Not covered by the dossier: pending, never «wrong». A gap needs a JSON array; anything else is pending too.
        for (key in accepted.keys) {
            val unknown = if (key == "gap-state") """["otra","respuesta"]""" else "otra respuesta no contrastada"
            assertEquals(EvaluationOutcome.NEEDS_REVIEW, result(key, unknown).outcome, key)
        }
        // The point of the unit: a bare letter or a guess never passes any task.
        for (key in accepted.keys + "free-pair") for (letter in listOf("A", "B", "C"))
            assertNotEquals(EvaluationOutcome.ACCEPTED, result(key, letter).outcome, "$key:$letter")
        // Free production is always pending review, even when it equals the comparison model.
        assertEquals(EvaluationOutcome.NEEDS_REVIEW, result("free-pair", "Non dago posta bulego bat? Urrun dago?").outcome)
    }

    @Test fun journeyAndCardsSurviveReopen() = isolated { root ->
        val repo = PersonalPracticeCatalog.open(root)
        val lesson = repo.lessons().single { it.packageRef.id == packageId }
        var clock = 0L
        fun stamp(store: Store) = EventStamp(uuid(), uuid(), store.deviceId(), clock++, "2026-12-11T10:00:00Z", "2026-12-11T10:00:00Z")
        val words = repo.vocabulary(lesson, "input")
        assertEquals(setOf("Urrun dago", "ezkerretara", "Beti zuzen", "udaletxera doa"), words.map { it.form }.toSet())
        val answers = mapOf("write-post" to "Non dago posta bulego bat?", "write-book" to "Non dago liburudenda bat?", "gloss-far" to "¿Está lejos?",
            "gloss-near" to "¿Está cerca?", "write-left" to "Hurrengo kalean ezkerretara hartu.", "gap-state" to """["udaletxera","udaletxean"]""",
            "write-is" to "Juliana udaletxean dago.", "gloss-goes" to "Juliana va al ayuntamiento.", "write-straight" to "Beti zuzen!",
            "free-pair" to "texto original de prueba", "write-right" to "Hurrengo kalean eskuinetara hartu.")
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
            assertEquals(4, cards.size)
        }
        val reopened = PersonalPracticeCatalog.open(root)
        Store(root).use { store ->
            assertEquals(after, LessonJourney(reopened, SqliteProgressRepository(store)).state(lesson))
            assertEquals(cards, SqliteVocabularyRepository(store).cards())
        }
    }

    /** The reason D06 is frozen: its manifest hash is part of every saved step and card. D06b must arrive without touching either. */
    @Test fun savedD06ProgressAndCardsSurviveTheArrivalOfD06b() = isolated { root ->
        // Real previous host: same pins and bytes, D06b absent.
        val old = PersonalPracticePackages.open(root, root) { path ->
            if (path.startsWith("personal-places-write") || path.startsWith("personal-hours") || path.startsWith("personal-drinks") || path.startsWith("personal-likes") || path.startsWith("personal-mornings") || path.startsWith("personal-family") || path.startsWith("personal-weather") || path.startsWith("personal-appointment")) error("not in previous build") else resource(path)
        }
        assertEquals(listOf("euskera.personal.identidad", "euskera.personal.datos", "euskera.personal.lugares", "euskera.personal.autobus"), old.lessons().map { it.packageRef.id })
        val d06 = old.lessons().single { it.packageRef.id == "euskera.personal.lugares" }
        assertEquals("8d640e30e911d55f42dc94fc3468a3961ea23b00c9faf6228f18d2bd27ea912a", d06.manifestSha256, "D06 is frozen: any edit would orphan saved progress")
        var clock = 0L
        fun stamp(store: Store) = EventStamp(uuid(), uuid(), store.deviceId(), clock++, "2026-12-11T10:00:00Z", "2026-12-11T10:00:00Z")
        val d06Answers = mapOf("ask" to "A", "meaning" to "A", "direction" to "A", "question" to "Non dago udaletxea?", "distance" to "B", "state" to "B",
            "write" to "texto original de prueba", "transfer" to "B")
        lateinit var before: JourneyProgress
        lateinit var oldCards: List<VocabularyCard>
        Store(root).use { store ->
            val journey = LessonJourney(old, SqliteProgressRepository(store))
            val service = VocabularyService(old, SqliteVocabularyRepository(store))
            val first = old.vocabulary(d06, "input").first()
            service.add(d06, "input", first.id, first.senses.single().id, "ejemplo propio")
            for (step in d06.steps) {
                val attempt = if (step.exercise == null) null else {
                    val s = stamp(store); journey.submit(d06, step.id, d06Answers.getValue(step.id), ResponseOrigin.USER, s); s.entityId
                }
                journey.completeStep(d06, step.id, attempt, stamp(store))
            }
            before = journey.state(d06)
            assertTrue(before.submitted)
            oldCards = service.cards()
            assertEquals(1, oldCards.size)
        }
        val current = PersonalPracticeCatalog.open(root)
        assertEquals(listOf("euskera.personal.identidad", "euskera.personal.datos", "euskera.personal.lugares", packageId, "euskera.personal.horarios", "euskera.personal.bebidas", "euskera.personal.gustos", "euskera.personal.mananas", "euskera.personal.familia", "euskera.personal.tiempo", "euskera.personal.cita", "euskera.personal.autobus"), current.lessons().map { it.packageRef.id })
        val same = current.lessons().single { it.packageRef.id == "euskera.personal.lugares" }
        assertEquals(d06.manifestSha256, same.manifestSha256)
        Store(root).use { store ->
            assertEquals(before, LessonJourney(current, SqliteProgressRepository(store)).state(same))
            assertEquals(oldCards, SqliteVocabularyRepository(store).cards())
            val sibling = current.lessons().single { it.packageRef.id == packageId }
            assertFalse(LessonJourney(current, SqliteProgressRepository(store)).state(sibling).completedStepIds.any(), "D06b starts clean: it never inherits D06 steps")
        }
    }
}
