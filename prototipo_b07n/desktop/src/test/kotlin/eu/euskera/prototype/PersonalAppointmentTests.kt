package eu.euskera.prototype

import eu.euskera.prototype.content.*
import eu.euskera.prototype.evaluation.*
import org.junit.Test
import java.io.File
import java.nio.file.Files
import kotlin.test.*

/** Shipped D13 «Cita médica»: typed answers, variants, negatives, unknowns, and earlier units' progress untouched. */
class PersonalAppointmentTests {
    private val packageId = "euskera.personal.cita"
    private fun isolated(block: (File) -> Unit) {
        val root = Files.createTempDirectory("d13-test-").toFile().canonicalFile
        try { block(root) } finally {
            check(root.parentFile == File(System.getProperty("java.io.tmpdir")).canonicalFile && root.name.startsWith("d13-test-"))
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
            "gloss-id" to listOf("¿Me deja el carnet/DNI, por favor?", "Me deja el carnet, por favor", "Me deja el DNI, por favor"),
            "gloss-weight" to listOf("¿Cuánto pesa?", "Cuánto pesas"),
            "gloss-height" to listOf("¿Cuánto mide?", "¿Qué altura tiene?", "Cual es su altura"),
            "gloss-wait" to listOf("Puede pasar a la sala de espera", "Puedes ir a la sala de espera"),
            "gloss-results" to listOf("¿Tiene cita para el resultado?", "Tienes cita para los resultados"),
            "gloss-name" to listOf("¿Nombre y apellidos, por favor?", "Nombre y apellidos, por favor"),
            "gloss-certificate" to listOf("Aquí tiene el certificado", "Aqui tienes el certificado"),
            "write-morning" to listOf("Egun on.", "Egun on"),
            "write-afternoon" to listOf("Arratsalde on.", "Arratsalde on"),
            "write-thanks" to listOf("Eskerrik asko.", "Eskerrik asko"),
            "write-certificate" to listOf("Hemen duzu ziurtagiria"),
            "gap-weight-height" to listOf("""["pisatzen","altuera"]""", """["Pisatzen"," altuera"]"""),
            "gap-wait-certificate" to listOf("""["zaitezke","ziurtagiria"]""", """["Zaitezke"," ziurtagiria"]"""),
            "gloss-appointment" to listOf("Tiene la cita el 7 de noviembre, viernes, a las 12:00, en el Hospital de Zumarraga", "Tienes la cita el 7 de noviembre, viernes, a las 12:00, en el Hospital de Zumarraga"))
        for ((key, answers) in accepted) for (answer in answers) {
            assertEquals(EvaluationOutcome.ACCEPTED, result(key, answer).outcome, "$key:$answer")
            val explanation = assertNotNull(repo.correctionExplanation(lesson, lesson.steps.single { it.id == key }.exercise!!))
            assertTrue(explanation.references.isNotEmpty())
        }
        val rejected = mapOf(
            "gloss-id" to listOf("¿Me deja la tarjeta, por favor?"),
            "gloss-weight" to listOf("¿Cuánto mide?"),
            "gloss-height" to listOf("¿Cuánto pesa?"),
            "gloss-wait" to listOf("Puede pasar a la consulta"),
            "gloss-results" to listOf("¿Tiene el carnet?"),
            "gloss-name" to listOf("¿Me deja el carnet/DNI, por favor?"),
            "gloss-certificate" to listOf("Aquí tiene el carnet"),
            "write-morning" to listOf("Arratsalde on."),
            "write-afternoon" to listOf("Egun on."),
            "write-thanks" to listOf("Egun on."),
            "write-certificate" to listOf("Itxarongelara joan zaitezke."),
            "gap-weight-height" to listOf("""["altuera","pisatzen"]"""),
            "gap-wait-certificate" to listOf("""["ziurtagiria","zaitezke"]"""),
            "gloss-appointment" to listOf("Tiene la cita el 8 de junio, martes, a las 9:00, en el Hospital de Txagorritxu"))
        for ((key, answers) in rejected) for (answer in answers) assertEquals(EvaluationOutcome.REJECTED, result(key, answer).outcome, "$key:$answer")
        // Not covered by the dossier: pending, never «wrong». A gap needs a JSON array; anything else is pending too.
        for (key in accepted.keys) {
            val unknown = if (key.startsWith("gap-")) """["otra","respuesta"]""" else "otra respuesta no contrastada"
            assertEquals(EvaluationOutcome.NEEDS_REVIEW, result(key, unknown).outcome, key)
        }
        // The point of the unit: a bare letter or a guess never passes any task.
        for (key in accepted.keys + "free-reception") for (letter in listOf("A", "B", "C"))
            assertNotEquals(EvaluationOutcome.ACCEPTED, result(key, letter).outcome, "$key:$letter")
        // Free production is always pending review, even when it equals the comparison model.
        assertEquals(EvaluationOutcome.NEEDS_REVIEW, result("free-reception", "Egun on. Hemen duzu ziurtagiria Eskerrik asko.").outcome)
    }

    @Test fun journeyAndCardsSurviveReopen() = isolated { root ->
        val repo = PersonalPracticeCatalog.open(root)
        val lesson = repo.lessons().single { it.packageRef.id == packageId }
        var clock = 0L
        fun stamp(store: Store) = EventStamp(uuid(), uuid(), store.deviceId(), clock++, "2026-12-14T10:00:00Z", "2026-12-14T10:00:00Z")
        val words = repo.vocabulary(lesson, "input")
        assertEquals(setOf("Eskerrik asko", "Itxarongelara joan zaitezke", "Zenbat pisatzen duzu", "Hitzordua duzu", "Hemen duzu ziurtagiria"), words.map { it.form }.toSet())
        val answers = mapOf("gloss-id" to "¿Me deja el carnet/DNI, por favor?", "gloss-weight" to "¿Cuánto pesa?", "gloss-height" to "¿Cuánto mide?", "gloss-wait" to "Puede pasar a la sala de espera",
            "gloss-results" to "¿Tiene cita para el resultado?", "gloss-name" to "¿Nombre y apellidos, por favor?", "gloss-certificate" to "Aquí tiene el certificado",
            "write-morning" to "Egun on.", "write-afternoon" to "Arratsalde on.", "write-thanks" to "Eskerrik asko.", "write-certificate" to "Hemen duzu ziurtagiria",
            "gap-weight-height" to """["pisatzen","altuera"]""", "gap-wait-certificate" to """["zaitezke","ziurtagiria"]""",
            "free-reception" to "texto original de prueba", "gloss-appointment" to "Tiene la cita el 7 de noviembre, viernes, a las 12:00, en el Hospital de Zumarraga")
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

    /** Published units are frozen: their manifest hash is part of every saved step and card. D13 must arrive without touching either. */
    @Test fun savedD06D11AndD12ProgressAndCardsSurviveTheArrivalOfD13() = isolated { root ->
        // Real previous host: same pins and bytes, D13 absent.
        val old = PersonalPracticePackages.open(root, root) { path ->
            if (path.startsWith("personal-appointment")) error("not in previous build") else resource(path)
        }
        assertEquals(listOf("euskera.personal.identidad", "euskera.personal.datos", "euskera.personal.lugares", "euskera.personal.lugares-escritura", "euskera.personal.horarios", "euskera.personal.bebidas", "euskera.personal.gustos", "euskera.personal.mananas", "euskera.personal.familia", "euskera.personal.tiempo", "euskera.personal.autobus"),
            old.lessons().map { it.packageRef.id })
        val d06 = old.lessons().single { it.packageRef.id == "euskera.personal.lugares" }
        val d11 = old.lessons().single { it.packageRef.id == "euskera.personal.familia" }
        val d12 = old.lessons().single { it.packageRef.id == "euskera.personal.tiempo" }
        assertEquals("8d640e30e911d55f42dc94fc3468a3961ea23b00c9faf6228f18d2bd27ea912a", d06.manifestSha256, "D06 is frozen: any edit would orphan saved progress")
        assertEquals("019e3c19d6283eb602cb9f268db7509c35221f9e4d55bc2efe414d5bdda5d7cc", d11.manifestSha256, "D11 is frozen: any edit would orphan saved progress")
        assertEquals("48e658dfd82f29b36a727664b68bfb593bd008c4417d6719d05116a9223d0249", d12.manifestSha256, "D12 is frozen: any edit would orphan saved progress")
        var clock = 0L
        fun stamp(store: Store) = EventStamp(uuid(), uuid(), store.deviceId(), clock++, "2026-12-14T10:00:00Z", "2026-12-14T10:00:00Z")
        val d06Answers = mapOf("ask" to "A", "meaning" to "A", "direction" to "A", "question" to "Non dago udaletxea?", "distance" to "B", "state" to "B",
            "write" to "texto original de prueba", "transfer" to "B")
        lateinit var beforeD06: JourneyProgress
        lateinit var beforeD11: JourneyProgress
        lateinit var beforeD12: JourneyProgress
        lateinit var oldCards: List<VocabularyCard>
        Store(root).use { store ->
            val journey = LessonJourney(old, SqliteProgressRepository(store))
            val service = VocabularyService(old, SqliteVocabularyRepository(store))
            val first = old.vocabulary(d06, "input").first()
            service.add(d06, "input", first.id, first.senses.single().id, "ejemplo propio")
            val second = old.vocabulary(d12, "input").first()
            service.add(d12, "input", second.id, second.senses.single().id, "ejemplo propio")
            for (step in d06.steps) {
                val attempt = if (step.exercise == null) null else {
                    val s = stamp(store); journey.submit(d06, step.id, d06Answers.getValue(step.id), ResponseOrigin.USER, s); s.entityId
                }
                journey.completeStep(d06, step.id, attempt, stamp(store))
            }
            journey.completeStep(d11, "situation", null, stamp(store))
            journey.completeStep(d12, "situation", null, stamp(store))
            beforeD06 = journey.state(d06)
            beforeD11 = journey.state(d11)
            beforeD12 = journey.state(d12)
            assertTrue(beforeD06.submitted)
            assertEquals(listOf("situation"), beforeD11.completedStepIds.toList())
            assertEquals(listOf("situation"), beforeD12.completedStepIds.toList())
            oldCards = service.cards()
            assertEquals(2, oldCards.size)
        }
        val current = PersonalPracticeCatalog.open(root)
        assertEquals(listOf("euskera.personal.identidad", "euskera.personal.datos", "euskera.personal.lugares", "euskera.personal.lugares-escritura", "euskera.personal.horarios", "euskera.personal.bebidas", "euskera.personal.gustos", "euskera.personal.mananas", "euskera.personal.familia", "euskera.personal.tiempo", packageId, "euskera.personal.autobus"),
            current.lessons().map { it.packageRef.id })
        val sameD06 = current.lessons().single { it.packageRef.id == "euskera.personal.lugares" }
        val sameD11 = current.lessons().single { it.packageRef.id == "euskera.personal.familia" }
        val sameD12 = current.lessons().single { it.packageRef.id == "euskera.personal.tiempo" }
        assertEquals(d06.manifestSha256, sameD06.manifestSha256)
        assertEquals(d11.manifestSha256, sameD11.manifestSha256)
        assertEquals(d12.manifestSha256, sameD12.manifestSha256)
        Store(root).use { store ->
            val journey = LessonJourney(current, SqliteProgressRepository(store))
            assertEquals(beforeD06, journey.state(sameD06))
            assertEquals(beforeD11, journey.state(sameD11))
            assertEquals(beforeD12, journey.state(sameD12))
            assertEquals(oldCards, SqliteVocabularyRepository(store).cards())
            val sibling = current.lessons().single { it.packageRef.id == packageId }
            assertFalse(journey.state(sibling).completedStepIds.any(), "D13 starts clean: it never inherits steps of earlier units")
        }
    }
}
