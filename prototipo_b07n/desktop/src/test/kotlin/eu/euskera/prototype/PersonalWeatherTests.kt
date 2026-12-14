package eu.euskera.prototype

import eu.euskera.prototype.content.*
import eu.euskera.prototype.evaluation.*
import org.junit.Test
import java.io.File
import java.nio.file.Files
import kotlin.test.*

/** Shipped D12 «El tiempo»: typed answers, variants, negatives, unknowns, and earlier units' progress untouched. */
class PersonalWeatherTests {
    private val packageId = "euskera.personal.tiempo"
    private fun isolated(block: (File) -> Unit) {
        val root = Files.createTempDirectory("d12-test-").toFile().canonicalFile
        try { block(root) } finally {
            check(root.parentFile == File(System.getProperty("java.io.tmpdir")).canonicalFile && root.name.startsWith("d12-test-"))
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
            "gloss-rain" to listOf("Está lloviendo", "Esta lloviendo", "Llueve"),
            "gloss-snow" to listOf("Está nevando", "Esta nevando", "Nieva"),
            "gloss-wind" to listOf("Hace viento", "Hay viento"),
            "gloss-cloudy" to listOf("Está nublado", "Esta nublado"),
            "gloss-question" to listOf("¿Qué tiempo hace hoy?", "Qué tiempo hace hoy", "¿Qué tiempo hay hoy?"),
            "gloss-good-weather" to listOf("Hoy hace buen tiempo", "Hace buen tiempo hoy"),
            "write-cold" to listOf("Hotz egiten du.", "Hotz egiten du"),
            "write-hot" to listOf("Bero handia egiten du.", "Bero handia egiten du"),
            "write-question" to listOf("Zer eguraldi dago gaur?", "Zer eguraldi dago gaur", "Ze eguraldi dago gaur?"),
            "write-started-rain" to listOf("Euria hasi du.", "Euria hasi du"),
            "write-bad-weather" to listOf("Eguraldi txarra dago gaur.", "Eguraldi txarra dago gaur"),
            "gap-cold-snow" to listOf("""["egiten","ari"]""", """["Egiten"," ari"]"""),
            "gap-bad-what" to listOf("""["txarra","eguraldi"]""", """["Txarra"," eguraldi"]"""),
            "gloss-fog" to listOf("Hay niebla", "Hay bruma"))
        for ((key, answers) in accepted) for (answer in answers) {
            assertEquals(EvaluationOutcome.ACCEPTED, result(key, answer).outcome, "$key:$answer")
            val explanation = assertNotNull(repo.correctionExplanation(lesson, lesson.steps.single { it.id == key }.exercise!!))
            assertTrue(explanation.references.isNotEmpty())
        }
        val rejected = mapOf(
            "gloss-rain" to listOf("Está nevando"),
            "gloss-snow" to listOf("Está lloviendo"),
            "gloss-wind" to listOf("Hace frío"),
            "gloss-cloudy" to listOf("Está despejado"),
            "gloss-question" to listOf("Hoy hace buen tiempo"),
            "gloss-good-weather" to listOf("Hoy hace mal tiempo"),
            "write-cold" to listOf("Bero egiten du."),
            "write-hot" to listOf("Hotz handia egiten du."),
            "write-question" to listOf("Eguraldi ona dago gaur."),
            "write-started-rain" to listOf("Euria ari du."),
            "write-bad-weather" to listOf("Eguraldi ona dago gaur."),
            "gap-cold-snow" to listOf("""["ari","egiten"]"""),
            "gap-bad-what" to listOf("""["eguraldi","txarra"]"""),
            "gloss-fog" to listOf("Hay humedad"))
        for ((key, answers) in rejected) for (answer in answers) assertEquals(EvaluationOutcome.REJECTED, result(key, answer).outcome, "$key:$answer")
        // Not covered by the dossier: pending, never «wrong». A gap needs a JSON array; anything else is pending too.
        for (key in accepted.keys) {
            val unknown = if (key.startsWith("gap-")) """["otra","respuesta"]""" else "otra respuesta no contrastada"
            assertEquals(EvaluationOutcome.NEEDS_REVIEW, result(key, unknown).outcome, key)
        }
        // The point of the unit: a bare letter or a guess never passes any task.
        for (key in accepted.keys + "free-weather") for (letter in listOf("A", "B", "C"))
            assertNotEquals(EvaluationOutcome.ACCEPTED, result(key, letter).outcome, "$key:$letter")
        // Free production is always pending review, even when it equals the comparison model.
        assertEquals(EvaluationOutcome.NEEDS_REVIEW, result("free-weather", "Zer eguraldi dago gaur? Eguraldi ona dago gaur.").outcome)
    }

    @Test fun journeyAndCardsSurviveReopen() = isolated { root ->
        val repo = PersonalPracticeCatalog.open(root)
        val lesson = repo.lessons().single { it.packageRef.id == packageId }
        var clock = 0L
        fun stamp(store: Store) = EventStamp(uuid(), uuid(), store.deviceId(), clock++, "2026-12-13T10:00:00Z", "2026-12-13T10:00:00Z")
        val words = repo.vocabulary(lesson, "input")
        assertEquals(setOf("Euria ari du", "Elurra ari du", "Haizea dabil", "Hotz egiten du", "Bero egiten du"), words.map { it.form }.toSet())
        val answers = mapOf("gloss-rain" to "Está lloviendo", "gloss-snow" to "Está nevando", "gloss-wind" to "Hace viento", "gloss-cloudy" to "Está nublado",
            "gloss-question" to "¿Qué tiempo hace hoy?", "gloss-good-weather" to "Hoy hace buen tiempo", "write-cold" to "Hotz egiten du.",
            "write-hot" to "Bero handia egiten du.", "write-question" to "Zer eguraldi dago gaur?", "write-started-rain" to "Euria hasi du.",
            "write-bad-weather" to "Eguraldi txarra dago gaur.", "gap-cold-snow" to """["egiten","ari"]""", "gap-bad-what" to """["txarra","eguraldi"]""",
            "free-weather" to "texto original de prueba", "gloss-fog" to "Hay niebla")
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

    /** Published units are frozen: their manifest hash is part of every saved step and card. D12 must arrive without touching either. */
    @Test fun savedD06D10AndD11ProgressAndCardsSurviveTheArrivalOfD12() = isolated { root ->
        // Real previous host: same pins and bytes, D12 absent.
        val old = PersonalPracticePackages.open(root, root) { path ->
            if (path.startsWith("personal-weather") || path.startsWith("personal-appointment")) error("not in previous build") else resource(path)
        }
        assertEquals(listOf("euskera.personal.identidad", "euskera.personal.datos", "euskera.personal.lugares", "euskera.personal.lugares-escritura", "euskera.personal.horarios", "euskera.personal.bebidas", "euskera.personal.gustos", "euskera.personal.mananas", "euskera.personal.familia", "euskera.personal.autobus"),
            old.lessons().map { it.packageRef.id })
        val d06 = old.lessons().single { it.packageRef.id == "euskera.personal.lugares" }
        val d11 = old.lessons().single { it.packageRef.id == "euskera.personal.familia" }
        val d10 = old.lessons().single { it.packageRef.id == "euskera.personal.mananas" }
        assertEquals("8d640e30e911d55f42dc94fc3468a3961ea23b00c9faf6228f18d2bd27ea912a", d06.manifestSha256, "D06 is frozen: any edit would orphan saved progress")
        assertEquals("019e3c19d6283eb602cb9f268db7509c35221f9e4d55bc2efe414d5bdda5d7cc", d11.manifestSha256, "D11 is frozen: any edit would orphan saved progress")
        assertEquals("e50a753f62e383ad559fa078a93cf05414530b1c30bd65748ce1781f042fa6ca", d10.manifestSha256, "D10 is frozen: any edit would orphan saved progress")
        var clock = 0L
        fun stamp(store: Store) = EventStamp(uuid(), uuid(), store.deviceId(), clock++, "2026-12-13T10:00:00Z", "2026-12-13T10:00:00Z")
        val d06Answers = mapOf("ask" to "A", "meaning" to "A", "direction" to "A", "question" to "Non dago udaletxea?", "distance" to "B", "state" to "B",
            "write" to "texto original de prueba", "transfer" to "B")
        lateinit var beforeD06: JourneyProgress
        lateinit var beforeD11: JourneyProgress
        lateinit var oldCards: List<VocabularyCard>
        Store(root).use { store ->
            val journey = LessonJourney(old, SqliteProgressRepository(store))
            val service = VocabularyService(old, SqliteVocabularyRepository(store))
            val first = old.vocabulary(d06, "input").first()
            service.add(d06, "input", first.id, first.senses.single().id, "ejemplo propio")
            val second = old.vocabulary(d11, "input").first()
            service.add(d11, "input", second.id, second.senses.single().id, "ejemplo propio")
            for (step in d06.steps) {
                val attempt = if (step.exercise == null) null else {
                    val s = stamp(store); journey.submit(d06, step.id, d06Answers.getValue(step.id), ResponseOrigin.USER, s); s.entityId
                }
                journey.completeStep(d06, step.id, attempt, stamp(store))
            }
            journey.completeStep(d11, "situation", null, stamp(store))
            beforeD06 = journey.state(d06)
            beforeD11 = journey.state(d11)
            assertTrue(beforeD06.submitted)
            assertEquals(listOf("situation"), beforeD11.completedStepIds.toList())
            oldCards = service.cards()
            assertEquals(2, oldCards.size)
        }
        val current = PersonalPracticeCatalog.open(root)
        assertEquals(listOf("euskera.personal.identidad", "euskera.personal.datos", "euskera.personal.lugares", "euskera.personal.lugares-escritura", "euskera.personal.horarios", "euskera.personal.bebidas", "euskera.personal.gustos", "euskera.personal.mananas", "euskera.personal.familia", packageId, "euskera.personal.cita", "euskera.personal.autobus"),
            current.lessons().map { it.packageRef.id })
        val sameD06 = current.lessons().single { it.packageRef.id == "euskera.personal.lugares" }
        val sameD11 = current.lessons().single { it.packageRef.id == "euskera.personal.familia" }
        assertEquals(d06.manifestSha256, sameD06.manifestSha256)
        assertEquals(d11.manifestSha256, sameD11.manifestSha256)
        Store(root).use { store ->
            val journey = LessonJourney(current, SqliteProgressRepository(store))
            assertEquals(beforeD06, journey.state(sameD06))
            assertEquals(beforeD11, journey.state(sameD11))
            assertEquals(oldCards, SqliteVocabularyRepository(store).cards())
            val sibling = current.lessons().single { it.packageRef.id == packageId }
            assertFalse(journey.state(sibling).completedStepIds.any(), "D12 starts clean: it never inherits steps of earlier units")
        }
    }
}
