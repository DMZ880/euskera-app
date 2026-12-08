package eu.euskera.prototype

import eu.euskera.prototype.content.*
import eu.euskera.prototype.evaluation.*
import kotlinx.serialization.json.*
import org.junit.Test
import java.io.File
import java.nio.file.Files
import kotlin.test.*

class BusA2Tests {
    private fun resources(path: String) = requireNotNull(javaClass.getResourceAsStream("/personal-practice/$path")).use { it.readBytes() }
    private fun isolated(block: (File) -> Unit) {
        val root = Files.createTempDirectory("b32-test-").toFile().canonicalFile
        try { block(root) } finally {
            check(root.parentFile == File(System.getProperty("java.io.tmpdir")).canonicalFile && root.name.startsWith("b32-test-"))
            root.deleteRecursively()
        }
    }
    @Test fun independentPinsRejectOnlyAffectedPackageForEveryTamper() = isolated { root ->
        for (pin in PersonalPracticePackages.pins) {
            assertEquals(1, PersonalPracticePackages.checked(pin, ::resources).personalPractice.size)
            for (file in listOf(pin.dossier, pin.folder + "manifest.json", pin.folder + "unit.json")) {
                val read: (String) -> ByteArray = { path -> resources(path).let { if (path == file) it + 32.toByte() else it } }
                val trust = PersonalPracticePackages.authority(read).current()
                assertEquals(PersonalPracticePackages.pins.size - 1, trust.personalPractice.size, file)
                val repo = PersonalPracticePackages.open(File(root, file.replace('/', '-')), root, read)
                assertEquals(trust.personalPractice.map { it.packageRef }.toSet(), repo.lessons().map { it.packageRef }.toSet(), file)
            }
        }
    }
    @Test fun missingOrAlteredGrantCannotAuthorizeOtherPackage() = isolated { root ->
        val repo = PersonalPracticeCatalog.open(root)
        val original = PersonalPracticeCatalog.authority().current()
        assertEquals(PersonalPracticePackages.pins.size, repo.lessons().size)
        val bus = repo.lessons().single { it.packageRef.id=="euskera.personal.autobus" }
        assertEquals("A2",repo.level(bus))
        assertTrue(repo.sourcePracticeNotice(bus)!!.contains("A2 propuesto"))
        assertFalse(repo.sourcePracticeNotice(bus)!!.contains("A1 propuesto"))
        assertTrue(original.reviews.isEmpty() && original.definitions.isEmpty())
        for (grant in original.personalPractice) {
            for (replacement in listOf<PersonalPracticeGrant?>(null, grant.copy(manifestSha256 = "0".repeat(64)),
                grant.copy(corrections = grant.corrections.mapValues { (_, c) -> c.copy(evidence = c.evidence.copy(dossierSha256 = "invalid")) }))) {
                val trust = original.copy(personalPractice = original.personalPractice.filter { it != grant } + listOfNotNull(replacement))
                val checked = DirectoryContentRepository.personalPractice(File(root, "content-catalog"), ContentAuthority { trust })
                assertEquals(original.personalPractice.filter { it != grant }.map { it.packageRef }.toSet(), checked.lessons().map { it.packageRef }.toSet())
            }
        }
    }
    @Test fun documentedAnswersUnknownVariantsAndFormalBoundaries() = isolated { root ->
        val repo = PersonalPracticeCatalog.open(root)
        val lesson = repo.lessons().single { it.packageRef.id == "euskera.personal.autobus" }
        assertEquals(6, lesson.steps.count { it.exercise != null })
        fun result(step: String, raw: String) = repo.evaluate(lesson, lesson.steps.single { it.id == step }.exercise!!, raw, ResponseOrigin.USER)
        for ((key, answer) in mapOf("warmup" to "08:10", "table" to "09:15", "notice" to "A", "guided" to "A", "transfer" to "B")) {
            val r = result(key, answer)
            assertEquals(EvaluationOutcome.ACCEPTED, r.outcome)
            assertEquals(JsonNull, strictJson(r.traceJson).jsonObject["evidence"])
            assertNotNull(repo.correctionExplanation(lesson, r.exercise))
        }
        for (wrong in listOf("A", "C", "D")) assertEquals(EvaluationOutcome.REJECTED, result("transfer", wrong).outcome)
        assertEquals(EvaluationOutcome.REJECTED, result("table", "08:35").outcome)
        assertEquals(EvaluationOutcome.NEEDS_REVIEW, result("transfer", "E zerbitzua hartuko nuke").outcome)
        assertEquals(EvaluationOutcome.NEEDS_REVIEW, result("explain", "B sigue funcionando y llega antes de las 09:30.").outcome)
        assertEquals(EvaluationOutcome.NEEDS_REVIEW, result("explain", "otra explicación").outcome)
        assertFalse(GuidedConsultation.supports(lesson)) // B22/B23/B24 remain scoped to B20.
        val strict = DirectoryContentRepository(File(root, "strict"), PersonalPracticeCatalog.authority())
        val reserved = ReservedAssessmentRepository(File(root, "reserved"), File(root, "practice"), PersonalPracticeCatalog.authority())
        val installed = File(root, "content-catalog").listFiles()!!.filter { File(it, "manifest.json").exists() }
        for (dir in installed) {
            assertEquals(AdmissionStatus.QUARANTINED, strict.inspect(dir).status)
            // Reserved profile currently supports A1 only, so A2 is rejected before the review gate.
            val level = contentJson(File(dir, "manifest.json").readBytes()).text("level")
            assertEquals(if (level == "A2") AdmissionStatus.REJECTED else AdmissionStatus.QUARANTINED, reserved.inspect(dir).status)
        }
        assertTrue(reserved.available().isEmpty())
    }
    @Test fun bothJourneysSurviveReopenWithoutCompetentEvidence() = isolated { root ->
        var repo = PersonalPracticeCatalog.open(root)
        val before = mutableMapOf<String, JourneyProgress>()
        Store(root).use { store ->
            val progress = SqliteProgressRepository(store); val journey = LessonJourney(repo, progress)
            var clock = 0L
            fun stamp() = EventStamp(uuid(), uuid(), store.deviceId(), clock++, "2026-12-07T18:00:00Z", "2026-12-07T18:00:00Z")
            for (lesson in repo.lessons()) {
                for (step in lesson.steps.takeWhile { it.exercise == null }) journey.completeStep(lesson, step.id, null, stamp())
                val step = lesson.steps.first { it.exercise != null }; val s = stamp()
                journey.submit(lesson, step.id, if (lesson.packageRef.id.endsWith("autobus")) "08:10" else "Nahia", ResponseOrigin.USER, s)
                journey.completeStep(lesson, step.id, s.entityId, stamp())
                before[lesson.packageRef.id] = journey.state(lesson)
            }
            assertTrue(AdaptivePlanService(repo, progress).calculate(java.time.Instant.parse("2026-12-07T19:00:00Z")).observations.none { it.confirmed })
        }
        repo = PersonalPracticeCatalog.open(root)
        Store(root).use { store ->
            val journey = LessonJourney(repo, SqliteProgressRepository(store))
            for (lesson in repo.lessons()) assertEquals(before.getValue(lesson.packageRef.id), journey.state(lesson))
        }
    }
}
