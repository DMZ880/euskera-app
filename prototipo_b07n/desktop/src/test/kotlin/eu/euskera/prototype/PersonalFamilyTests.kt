package eu.euskera.prototype

import eu.euskera.prototype.content.*
import eu.euskera.prototype.evaluation.*
import org.junit.Test
import java.io.File
import java.nio.file.Files
import kotlin.test.*

/** Shipped D11 «Mi familia»: typed answers, variants, negatives, unknowns, and earlier units' progress untouched. */
class PersonalFamilyTests {
    private val packageId = "euskera.personal.familia"
    private fun isolated(block: (File) -> Unit) {
        val root = Files.createTempDirectory("d11-test-").toFile().canonicalFile
        try { block(root) } finally {
            check(root.parentFile == File(System.getProperty("java.io.tmpdir")).canonicalFile && root.name.startsWith("d11-test-"))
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
            "gloss-aunt-q" to listOf("La hermana de nuestro padre, ¿qué es?", "La hermana de nuestro padre, qué es", "¿Quién es la hermana de nuestro padre?"),
            "gloss-aunt" to listOf("Es nuestra tía", "Es nuestra tia", "Es tía"),
            "gloss-uncle" to listOf("Nuestro tío", "Tío", "El tío"),
            "gloss-cousins" to listOf("Son nuestros primos", "Son primos", "Son primas y primos", "Nuestras/os primas/os"),
            "gloss-grandparents" to listOf("Son nuestros abuelos", "Son abuelos", "Son nuestras/os abuelas/os"),
            "gloss-parents" to listOf("Nuestro padre y nuestra madre son nuestros progenitores", "Nuestro padre y nuestra madre son nuestros padres"),
            "write-aunt" to listOf("Izeba da.", "Izeba da"),
            "write-uncle" to listOf("Osaba.", "Osaba"),
            "write-cousins" to listOf("Lehengusuak dira.", "Lehengusuak dira"),
            "write-grandparents-q" to listOf("Eta gure gurasoen gurasoak?", "Eta gure gurasoen gurasoak"),
            "write-ask-father" to listOf("Zer moduz (dago) zure aita?", "Zer moduz (dago) zure aita"),
            "gap-aunt-parents" to listOf("""["arreba","gurasoak"]""", """["Arreba"," gurasoak"]"""),
            "gap-brother-what" to listOf("""["neba","zer"]""", """["Neba"," zer"]"""),
            "gloss-cousins-word" to listOf("Primos y primas", "Primos", "Los primos y las primas"))
        for ((key, answers) in accepted) for (answer in answers) {
            assertEquals(EvaluationOutcome.ACCEPTED, result(key, answer).outcome, "$key:$answer")
            val explanation = assertNotNull(repo.correctionExplanation(lesson, lesson.steps.single { it.id == key }.exercise!!))
            assertTrue(explanation.references.isNotEmpty())
        }
        val rejected = mapOf(
            "gloss-aunt-q" to listOf("El hermano de nuestro padre, ¿qué es?"),
            "gloss-aunt" to listOf("Es nuestro tío"),
            "gloss-uncle" to listOf("Nuestra tía"),
            "gloss-cousins" to listOf("Son nuestros abuelos"),
            "gloss-grandparents" to listOf("Son nuestros padres"),
            "gloss-parents" to listOf("Nuestro padre y nuestra madre son nuestros abuelos"),
            "write-aunt" to listOf("Osaba."),
            "write-uncle" to listOf("Izeba da."),
            "write-cousins" to listOf("Aitona-amonak dira."),
            "write-grandparents-q" to listOf("Eta gure amaren neba?"),
            "write-ask-father" to listOf("Zer moduz (dago) zure ama?"),
            "gap-aunt-parents" to listOf("""["gurasoak","arreba"]"""),
            "gap-brother-what" to listOf("""["zer","neba"]"""),
            "gloss-cousins-word" to listOf("Abuelos"))
        for ((key, answers) in rejected) for (answer in answers) assertEquals(EvaluationOutcome.REJECTED, result(key, answer).outcome, "$key:$answer")
        // Not covered by the dossier: pending, never «wrong». A gap needs a JSON array; anything else is pending too.
        for (key in accepted.keys) {
            val unknown = if (key.startsWith("gap-")) """["otra","respuesta"]""" else "otra respuesta no contrastada"
            assertEquals(EvaluationOutcome.NEEDS_REVIEW, result(key, unknown).outcome, key)
        }
        // The point of the unit: a bare letter or a guess never passes any task.
        for (key in accepted.keys + "free-family") for (letter in listOf("A", "B", "C"))
            assertNotEquals(EvaluationOutcome.ACCEPTED, result(key, letter).outcome, "$key:$letter")
        // Free production is always pending review, even when it equals the comparison model.
        assertEquals(EvaluationOutcome.NEEDS_REVIEW, result("free-family", "Gure aitaren arreba, nor da? Izeba da.").outcome)
    }

    @Test fun journeyAndCardsSurviveReopen() = isolated { root ->
        val repo = PersonalPracticeCatalog.open(root)
        val lesson = repo.lessons().single { it.packageRef.id == packageId }
        var clock = 0L
        fun stamp(store: Store) = EventStamp(uuid(), uuid(), store.deviceId(), clock++, "2026-12-13T10:00:00Z", "2026-12-13T10:00:00Z")
        val words = repo.vocabulary(lesson, "input")
        assertEquals(setOf("gurasoak", "izeba", "osaba", "Lehengusuak", "Aitona-amonak"), words.map { it.form }.toSet())
        val answers = mapOf("gloss-aunt-q" to "La hermana de nuestro padre, ¿qué es?", "gloss-aunt" to "Es nuestra tía", "gloss-uncle" to "Nuestro tío",
            "gloss-cousins" to "Son nuestros primos", "gloss-grandparents" to "Son nuestros abuelos",
            "gloss-parents" to "Nuestro padre y nuestra madre son nuestros progenitores", "write-aunt" to "Izeba da.", "write-uncle" to "Osaba.",
            "write-cousins" to "Lehengusuak dira.", "write-grandparents-q" to "Eta gure gurasoen gurasoak?", "write-ask-father" to "Zer moduz (dago) zure aita?",
            "gap-aunt-parents" to """["arreba","gurasoak"]""", "gap-brother-what" to """["neba","zer"]""",
            "free-family" to "texto original de prueba", "gloss-cousins-word" to "Primos y primas")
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

    /** Published units are frozen: their manifest hash is part of every saved step and card. D11 must arrive without touching either. */
    @Test fun savedD06D09AndD10ProgressAndCardsSurviveTheArrivalOfD11() = isolated { root ->
        // Real previous host: same pins and bytes, D11 absent.
        val old = PersonalPracticePackages.open(root, root) { path ->
            if (path.startsWith("personal-family") || path.startsWith("personal-weather") || path.startsWith("personal-appointment")) error("not in previous build") else resource(path)
        }
        assertEquals(listOf("euskera.personal.identidad", "euskera.personal.datos", "euskera.personal.lugares", "euskera.personal.lugares-escritura", "euskera.personal.horarios", "euskera.personal.bebidas", "euskera.personal.gustos", "euskera.personal.mananas", "euskera.personal.autobus"),
            old.lessons().map { it.packageRef.id })
        val d06 = old.lessons().single { it.packageRef.id == "euskera.personal.lugares" }
        val d09 = old.lessons().single { it.packageRef.id == "euskera.personal.gustos" }
        val d10 = old.lessons().single { it.packageRef.id == "euskera.personal.mananas" }
        assertEquals("8d640e30e911d55f42dc94fc3468a3961ea23b00c9faf6228f18d2bd27ea912a", d06.manifestSha256, "D06 is frozen: any edit would orphan saved progress")
        assertEquals("d98c25745280ee157be63d84d48f665d8c256135e2ba8bfc58a6b9afff9a5948", d09.manifestSha256, "D09 is frozen: any edit would orphan saved progress")
        assertEquals("e50a753f62e383ad559fa078a93cf05414530b1c30bd65748ce1781f042fa6ca", d10.manifestSha256, "D10 is frozen: any edit would orphan saved progress")
        var clock = 0L
        fun stamp(store: Store) = EventStamp(uuid(), uuid(), store.deviceId(), clock++, "2026-12-13T10:00:00Z", "2026-12-13T10:00:00Z")
        val d06Answers = mapOf("ask" to "A", "meaning" to "A", "direction" to "A", "question" to "Non dago udaletxea?", "distance" to "B", "state" to "B",
            "write" to "texto original de prueba", "transfer" to "B")
        lateinit var beforeD06: JourneyProgress
        lateinit var beforeD10: JourneyProgress
        lateinit var oldCards: List<VocabularyCard>
        Store(root).use { store ->
            val journey = LessonJourney(old, SqliteProgressRepository(store))
            val service = VocabularyService(old, SqliteVocabularyRepository(store))
            val first = old.vocabulary(d06, "input").first()
            service.add(d06, "input", first.id, first.senses.single().id, "ejemplo propio")
            val second = old.vocabulary(d10, "input").first()
            service.add(d10, "input", second.id, second.senses.single().id, "ejemplo propio")
            for (step in d06.steps) {
                val attempt = if (step.exercise == null) null else {
                    val s = stamp(store); journey.submit(d06, step.id, d06Answers.getValue(step.id), ResponseOrigin.USER, s); s.entityId
                }
                journey.completeStep(d06, step.id, attempt, stamp(store))
            }
            journey.completeStep(d10, "situation", null, stamp(store))
            beforeD06 = journey.state(d06)
            beforeD10 = journey.state(d10)
            assertTrue(beforeD06.submitted)
            assertEquals(listOf("situation"), beforeD10.completedStepIds.toList())
            oldCards = service.cards()
            assertEquals(2, oldCards.size)
        }
        val current = PersonalPracticeCatalog.open(root)
        assertEquals(listOf("euskera.personal.identidad", "euskera.personal.datos", "euskera.personal.lugares", "euskera.personal.lugares-escritura", "euskera.personal.horarios", "euskera.personal.bebidas", "euskera.personal.gustos", "euskera.personal.mananas", packageId, "euskera.personal.tiempo", "euskera.personal.cita", "euskera.personal.autobus"),
            current.lessons().map { it.packageRef.id })
        val sameD06 = current.lessons().single { it.packageRef.id == "euskera.personal.lugares" }
        val sameD10 = current.lessons().single { it.packageRef.id == "euskera.personal.mananas" }
        assertEquals(d06.manifestSha256, sameD06.manifestSha256)
        assertEquals(d10.manifestSha256, sameD10.manifestSha256)
        Store(root).use { store ->
            val journey = LessonJourney(current, SqliteProgressRepository(store))
            assertEquals(beforeD06, journey.state(sameD06))
            assertEquals(beforeD10, journey.state(sameD10))
            assertEquals(oldCards, SqliteVocabularyRepository(store).cards())
            val sibling = current.lessons().single { it.packageRef.id == packageId }
            assertFalse(journey.state(sibling).completedStepIds.any(), "D11 starts clean: it never inherits steps of earlier units")
        }
    }
}
