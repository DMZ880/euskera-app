package eu.euskera.prototype

import eu.euskera.prototype.content.*
import eu.euskera.prototype.evaluation.*
import org.junit.Test
import java.io.File
import java.nio.file.Files
import kotlin.test.*

/** Actual shipped D05, including source variants, production boundaries and old-profile upgrade. */
class PersonalDataTests {
    private fun isolated(block: (File) -> Unit) {
        val root = Files.createTempDirectory("d05-test-").toFile().canonicalFile
        try { block(root) } finally {
            check(root.parentFile == File(System.getProperty("java.io.tmpdir")).canonicalFile && root.name.startsWith("d05-test-"))
            root.deleteRecursively()
        }
    }
    @Test fun allSolutionsVariantsNegativesAndUnknownsHaveTheirDeclaredOutcome() = isolated { root ->
        val repo = PersonalPracticeCatalog.open(root)
        val lesson = repo.lessons().single { it.packageRef.id == "euskera.personal.datos" }
        assertEquals(9, lesson.steps.size)
        assertEquals("A1", repo.level(lesson))
        assertTrue(repo.sourcePracticeNotice(lesson)!!.contains("sin revisión profesional"))
        fun result(step: String, raw: String) = repo.evaluate(lesson, lesson.steps.single { it.id==step }.exercise!!, raw, ResponseOrigin.USER)
        val accepted = mapOf("name" to listOf("A", " a "), "person" to listOf("Iker"),
            "place" to listOf("Gasteiz", "Gasteizen"), "question" to listOf("Non bizi zara?", "Non bizi zara"),
            "reply" to listOf("Gasteizen bizi naiz.", "Gasteizen bizi naiz"), "transfer" to listOf("C"))
        for ((key, answers) in accepted) for (answer in answers) {
            assertEquals(EvaluationOutcome.ACCEPTED, result(key, answer).outcome, "$key:$answer")
            val explanation = assertNotNull(repo.correctionExplanation(lesson, lesson.steps.single { it.id==key }.exercise!!))
            assertTrue(explanation.references.isNotEmpty())
        }
        for ((key, wrong) in mapOf("name" to "B", "person" to "Leire", "place" to "Zarautzen", "transfer" to "B"))
            assertEquals(EvaluationOutcome.REJECTED, result(key, wrong).outcome)
        for (key in accepted.keys) assertEquals(EvaluationOutcome.NEEDS_REVIEW, result(key, "otra respuesta no contrastada").outcome)
        assertEquals(EvaluationOutcome.NEEDS_REVIEW, result("write", "Nola duzu izena? Maialen dut izena. Non bizi zara? Gasteizen bizi naiz.").outcome)
        assertFalse(GuidedConsultation.supports(lesson))
    }
    @Test fun existingJourneyAndCardsSurviveCatalogUpgradeAndD05Reopen() = isolated { root ->
        fun resource(path: String) = requireNotNull(javaClass.getResourceAsStream("/personal-practice/$path")).use { it.readBytes() }
        // Simulate the real previous host: D05 is absent, old pins and bytes are unchanged.
        val old = PersonalPracticePackages.open(root, root) { path ->
            if(path.startsWith("personal-data") || path.startsWith("personal-places") || path.startsWith("personal-hours") || path.startsWith("personal-drinks") || path.startsWith("personal-likes") || path.startsWith("personal-mornings") || path.startsWith("personal-family") || path.startsWith("personal-weather") || path.startsWith("personal-appointment")) error("not in previous build") else resource(path)
        }
        assertEquals(2, old.lessons().size)
        val identity = old.lessons().single { it.packageRef.id=="euskera.personal.identidad" }
        var clock=0L
        fun stamp(store: Store) = EventStamp(uuid(),uuid(),store.deviceId(),clock++,"2026-12-08T10:00:00Z","2026-12-08T10:00:00Z")
        lateinit var before: JourneyProgress
        lateinit var oldCard: VocabularyCard
        Store(root).use { store ->
            val journey=LessonJourney(old,SqliteProgressRepository(store))
            journey.completeStep(identity,"situation",null,stamp(store))
            before=journey.state(identity)
            oldCard=VocabularyService(old,SqliteVocabularyRepository(store)).add(identity,"input","b25-personal-ni","yo", "Ni")
        }
        val current=PersonalPracticeCatalog.open(root)
        val lesson=current.lessons().single { it.packageRef.id=="euskera.personal.datos" }
        assertEquals(12,current.lessons().size)
        assertEquals(listOf("euskera.personal.identidad", "euskera.personal.datos", "euskera.personal.lugares", "euskera.personal.lugares-escritura", "euskera.personal.horarios", "euskera.personal.bebidas", "euskera.personal.gustos", "euskera.personal.mananas", "euskera.personal.familia", "euskera.personal.tiempo", "euskera.personal.cita", "euskera.personal.autobus"), current.lessons().map { it.packageRef.id })
        val words=current.vocabulary(lesson,"input")
        assertEquals(setOf("izena","Non","bizi naiz"),words.map { it.form }.toSet())
        lateinit var after: JourneyProgress
        lateinit var newCards: List<VocabularyCard>
        Store(root).use { store ->
            val progress=SqliteProgressRepository(store)
            val journey=LessonJourney(current,progress)
            assertEquals(before,journey.state(identity))
            val service=VocabularyService(current,SqliteVocabularyRepository(store))
            assertEquals(oldCard,service.cards().single())
            for(word in words) {
                val a=service.add(lesson,"input",word.id,word.senses.single().id,"ejemplo propio")
                assertEquals(a,service.add(lesson,"input",word.id,word.senses.single().id,"duplicado"))
            }
            for(step in lesson.steps) {
                val attempt=if(step.exercise==null) null else {
                    val s=stamp(store)
                    val answer=mapOf("name" to "A","person" to "Iker","place" to "Gasteizen","question" to "Non bizi zara?",
                        "reply" to "Gasteizen bizi naiz.","write" to "texto original de prueba","transfer" to "C").getValue(step.id)
                    journey.submit(lesson,step.id,answer,ResponseOrigin.USER,s)
                    s.entityId
                }
                journey.completeStep(lesson,step.id,attempt,stamp(store))
            }
            after=journey.state(lesson)
            assertTrue(after.submitted)
            newCards=service.cards()
            assertEquals(4,newCards.size)
            assertTrue(AdaptivePlanService(current,progress).calculate(java.time.Instant.parse("2026-12-08T11:00:00Z")).observations.none { it.confirmed })
        }
        val reopened=PersonalPracticeCatalog.open(root)
        Store(root).use { store ->
            val journey=LessonJourney(reopened,SqliteProgressRepository(store))
            assertEquals(before,journey.state(identity))
            assertEquals(after,journey.state(lesson))
            assertEquals(newCards,SqliteVocabularyRepository(store).cards())
        }
    }
    @Test fun savedCardRequiresCurrentBytesAndTheExactDeclaredSense() = isolated { root ->
        val repo=PersonalPracticeCatalog.open(root)
        val lesson=repo.lessons().single { it.packageRef.id=="euskera.personal.datos" }
        Store(root).use { store ->
            val word=repo.vocabulary(lesson,"input").first()
            val service=VocabularyService(repo,SqliteVocabularyRepository(store))
            val card=service.add(lesson,"input",word.id,word.senses.single().id,"")
            assertTrue(hasCurrentCardSource(repo,card))
            assertFalse(hasCurrentCardSource(repo,card.copy(meaningEs="acepción inventada")))
            val dir=File(root,"content-catalog").listFiles()!!.single {
                File(it,"manifest.json").takeIf(File::isFile)?.readText()?.contains("euskera.personal.datos")==true
            }
            File(dir,"unit.json").appendText(" ")
            assertFalse(hasCurrentCardSource(repo,card))
            assertEquals(listOf(card),service.cards()) // Failure hides source content, never erases personal history.
        }
    }
}
