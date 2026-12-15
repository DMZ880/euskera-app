package eu.euskera.prototype

import eu.euskera.prototype.content.*
import eu.euskera.prototype.evaluation.*
import kotlinx.serialization.json.*
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.io.File
import java.nio.file.Files
import java.time.Instant
import kotlin.test.*

/** Real shipped learning unit. No fictional reviewer, language answers or authority fixture. */
class PersonalPracticeTests {
    private lateinit var root: File
    private lateinit var home: File
    private lateinit var repo: ContentRepository
    private lateinit var lesson: Lesson
    private val prefix = "b20.personal.identity."
    @Before fun setup() {
        root = Files.createTempDirectory("personal-practice-test-").toFile().canonicalFile
        home = File(root, "profile"); repo = PersonalPracticeCatalog.open(home); lesson = repo.lessons().single { it.packageRef.id == "euskera.personal.identidad" }
    }
    @After fun cleanup() {
        check(root.parentFile == File(System.getProperty("java.io.tmpdir")).canonicalFile && root.name.startsWith("personal-practice-test-"))
        root.deleteRecursively()
    }
    private fun catalogSource() = File(home, "content-catalog").listFiles()!!.single { Regex("[a-f0-9]{64}").matches(it.name) && File(it, "manifest.json").readText().contains("euskera.personal.identidad") }
    private fun exercise(key: String) = ContentRef(prefix + key, "1.0.0")
    private fun evaluate(key: String, raw: String) = repo.evaluate(lesson, exercise(key), raw, ResponseOrigin.USER)
    @Test fun b27ReadingWordHasTheSamePinnedSourceOnWindowsAndAndroid() {
        val entry=repo.vocabulary(lesson,"input").single()
        assertEquals("Ni",entry.form); assertEquals("input",entry.stepId)
        assertEquals("yo",entry.senses.single().meaningEs)
        val altered = assertFailsWith<IllegalArgumentException> { repo.vocabulary(lesson.copy(manifestSha256="0".repeat(64)),"input") }
        assertEquals("LESSON_IDENTITY",altered.message)
        assertTrue(repo.vocabulary(lesson,"read-name").isEmpty())
        val outside = assertFailsWith<IllegalArgumentException> { repo.vocabulary(lesson,"practice") }
        assertEquals("VOCAB_STEP_OUTSIDE_UNIT",outside.message)
        Store(File(root,"data")).use { s ->
            val service=VocabularyService(repo,SqliteVocabularyRepository(s))
            val card=service.add(lesson,"input",entry.id,entry.senses.single().id,"frase de prueba")
            assertEquals("input",card.stepId); assertEquals("yo",card.meaningEs)
        }
    }

    @Test fun exactPersonalAdmissionHasNoProfessionalIdentity() {
        val admission = repo.inspect(catalogSource())
        assertEquals(AdmissionStatus.ACCEPTED, admission.status)
        assertEquals(AdmissionBasis.SOURCE_CHECKED_PERSONAL, admission.basis)
        val trust = PersonalPracticeCatalog.authority().current()
        assertTrue(trust.reviews.isEmpty() && trust.definitions.isEmpty())
        assertContains(repo.sourcePracticeNotice(lesson)!!, "sin revisión profesional")
        val result = evaluate("read-name", "Nahia")
        assertEquals(EvaluationOutcome.ACCEPTED, result.outcome)
        val trace = strictJson(result.traceJson).jsonObject
        assertEquals(JsonNull, trace["evidence"])
        assertEquals("source_checked_personal", trace.getValue("source_practice").jsonObject.string("status"))
        assertFalse(result.traceJson.contains("reviewer_id"))
        assertContains(repo.correctionExplanation(lesson, exercise("read-name"))!!.references.first(), "#page=2")
    }
    @Test fun correctedOptionsAreSpecificAndUnknownAlternativesRemainPending() {
        assertEquals(EvaluationOutcome.ACCEPTED, evaluate("gap-ni", "[\"naiz\"]").outcome)
        assertEquals(EvaluationOutcome.REJECTED, evaluate("gap-ni", "[\"zara\"]").outcome)
        assertEquals(EvaluationOutcome.ACCEPTED, evaluate("gap-zu", "[\"zara\"]").outcome)
        assertEquals(EvaluationOutcome.REJECTED, evaluate("gap-zu", "[\"da\"]").outcome)
        assertEquals(EvaluationOutcome.NEEDS_REVIEW, evaluate("gap-zu", "[\"zera\"]").outcome)
        assertEquals(EvaluationOutcome.ACCEPTED, evaluate("gap-third", "[\"da\"]").outcome)
        assertEquals(EvaluationOutcome.REJECTED, evaluate("meaning", "B").outcome)
        assertEquals(EvaluationOutcome.NEEDS_REVIEW, evaluate("meaning", "Quisiera aclarar el contexto").outcome)
        assertEquals(EvaluationOutcome.NEEDS_REVIEW, evaluate("gap-ni", "[\"n.a.i.z\"]").outcome)
        assertEquals(EvaluationOutcome.NEEDS_REVIEW, evaluate("introduce", "X.a.b.i").outcome)
    }
    @Test fun documentedVariantsAndOriginalArePreservedWithoutClosingLanguage() {
        for (raw in listOf("Ni Xabi naiz.", "Xabi naiz", "Xabi", "  XABI.  ")) {
            val result = evaluate("introduce", raw)
            assertEquals(EvaluationOutcome.ACCEPTED, result.outcome)
            assertEquals(raw, result.original)
        }
        assertEquals(EvaluationOutcome.NEEDS_REVIEW, evaluate("introduce", "Xabi dut izena").outcome)
        assertEquals(EvaluationOutcome.NEEDS_REVIEW, evaluate("order", "[\"person\",\"question\",\"verb\"]").outcome)
        assertEquals(EvaluationOutcome.ACCEPTED, evaluate("order", "[\"question\",\"verb\",\"person\"]").outcome)
        assertEquals(EvaluationOutcome.NEEDS_REVIEW, evaluate("own-reading", "Habla Uxue y dice su nombre.").outcome)
    }
    @Test fun strictPracticeAndReservedCapabilitiesDoNotAcceptPersonalAuthority() {
        val authority = PersonalPracticeCatalog.authority()
        val strict = DirectoryContentRepository(File(root, "strict"), authority)
        assertEquals(AdmissionStatus.QUARANTINED, strict.inspect(catalogSource()).status)
        val reserved = ReservedAssessmentRepository(File(root, "reserved"), File(root, "practice"), authority)
        assertEquals(AdmissionStatus.QUARANTINED, reserved.inspect(catalogSource()).status)
        assertTrue(reserved.available().isEmpty())
        val e = repo.exercise(lesson, exercise("introduce"))
        assertEquals(EvaluationOutcome.NEEDS_REVIEW, DeterministicEvaluator.evaluate(e.content, "Xabi", ResponseOrigin.USER, null).outcome)
    }
    @Test fun oldPilotsKeepTheirOriginalDispositionEvenInPersonalMode() {
        // B09's illustrative bodies are not executable B12 bodies: Kotlin rejects them.
        // The separate B09 editorial CLI still quarantines that draft. B12 is executable but quarantined.
        val expected = mapOf("../../contenido_b09/piloto" to AdmissionStatus.REJECTED,
            "../../contenido_b12/piloto" to AdmissionStatus.QUARANTINED)
        val strict = DirectoryContentRepository(File(root, "strict-pilots"))
        for ((directory, status) in expected) {
            val source = File(directory).canonicalFile
            assertEquals(status, strict.inspect(source).status)
            assertEquals(status, repo.inspect(source).status)
        }
    }
    @Test fun tamperedBytesAndRehashedUnapprovedRevisionAreNotAdmitted() {
        val copy = File(root, "modified"); catalogSource().copyRecursively(copy)
        val file = File(copy, "gap-ni.json"); file.appendText(" ")
        assertEquals(AdmissionStatus.REJECTED, repo.inspect(copy).status)
        val m = contentJson(File(copy, "manifest.json").readBytes())
        val changed = JsonObject(m + ("artifacts" to JsonArray(m.list("artifacts").map { raw -> raw.jsonObject.let { a ->
            if (a.text("path") != "gap-ni.json") a else JsonObject(a + mapOf("bytes" to JsonPrimitive(file.length()), "sha256" to JsonPrimitive(sha(file.readBytes()))))
        } })))
        File(copy, "manifest.json").writeText(changed.toString(), Charsets.UTF_8)
        assertEquals(AdmissionStatus.QUARANTINED, repo.inspect(copy).status)
        assertEquals(lesson.manifestSha256, repo.lessons().single { it.packageRef.id == "euskera.personal.identidad" }.manifestSha256)
    }
    @Test fun removingGrantOrRevokingPackageBlocksFurtherUse() {
        var snapshot = PersonalPracticeCatalog.authority().current()
        val renewable = DirectoryContentRepository.personalPractice(File(home, "content-catalog"), ContentAuthority { snapshot })
        val packages = snapshot.personalPractice.map { it.packageRef }.toSet()
        assertEquals(packages, renewable.lessons().map { it.packageRef }.toSet())
        snapshot = snapshot.copy(personalPractice = emptyList())
        assertTrue(renewable.lessons().isEmpty())
        assertFails { renewable.evaluate(lesson, exercise("read-name"), "Nahia", ResponseOrigin.USER) }
        snapshot = PersonalPracticeCatalog.authority().current().copy(revokedPackages = setOf(lesson.packageRef))
        assertEquals(packages - lesson.packageRef, renewable.lessons().map { it.packageRef }.toSet())
    }
    @Test fun personalGrantDoesNotBypassRights() {
        val snapshot = PersonalPracticeCatalog.authority().current().copy(rights = emptyList())
        val denied = DirectoryContentRepository.personalPractice(File(root, "no-rights"), ContentAuthority { snapshot })
        val result = denied.inspect(catalogSource())
        assertEquals(AdmissionStatus.QUARANTINED, result.status)
        assertTrue(result.reasons.any { it.startsWith("RIGHTS:") })
    }
    @Test fun personalGrantRequiresExactDefinitionAndCompleteSources() {
        val snapshot = PersonalPracticeCatalog.authority().current()
        val grant = snapshot.personalPractice.single { it.packageRef == lesson.packageRef }
        val ref = exercise("gap-ni"); val correction = grant.corrections.getValue(ref)
        for (invalid in listOf(correction.copy(evidence = correction.evidence.copy(definitionSha256 = "0".repeat(64))),
            correction.copy(evidence = correction.evidence.copy(references = emptyList())))) {
            val trust = snapshot.copy(personalPractice = listOf(grant.copy(corrections = grant.corrections + (ref to invalid))))
            val repository = DirectoryContentRepository.personalPractice(File(root, "invalid-check"), ContentAuthority { trust })
            val result = repository.inspect(catalogSource())
            assertEquals(AdmissionStatus.QUARANTINED, result.status)
            assertTrue(result.reasons.any { it.startsWith("SOURCE_CHECK:") })
        }
    }
    @Test fun progressBackupAndReopenDoNotInventCompetentEvidence() {
        val responses = mapOf("read-name" to "Nahia", "gap-ni" to "[\"naiz\"]", "gap-zu" to "[\"zara\"]",
            "meaning" to "A", "order" to "[\"question\",\"verb\",\"person\"]", "gap-third" to "[\"da\"]",
            "introduce" to "Xabi naiz", "own-reading" to "Uxue se presenta.", "new-reading" to "Peru")
        var logical = 0L
        fun stamp(): EventStamp {
            val at = Instant.parse("2026-12-05T12:00:00Z").plusSeconds(logical).toString()
            return EventStamp(uuid(), uuid(), "00000000-0000-4000-8000-000000000020", logical++, at, at)
        }
        val backup = File(root, "personal.zip")
        lateinit var events: List<LearningEvent>
        Store(home).use { store ->
            val progress = SqliteProgressRepository(store); val journey = LessonJourney(repo, progress)
            for (step in lesson.steps) {
                val attempt = step.exercise?.let { val s = stamp(); journey.submit(lesson, step.id, responses.getValue(step.id), ResponseOrigin.USER, s, "b17:independent"); s.entityId }
                journey.completeStep(lesson, step.id, attempt, stamp())
            }
            assertTrue(journey.state(lesson).submitted)
            events = progress.events()
            val plan = AdaptivePlanService(repo, progress).calculate(Instant.parse("2026-12-05T13:00:00Z"))
            assertEquals(9, plan.observations.size)
            assertTrue(plan.observations.none { it.confirmed })
            ProductBackup.export(store, backup)
        }
        val restoredHome = File(root, "restored")
        Store(restoredHome).use { store ->
            val preview = Backup.preview(backup); Backup.restore(store, preview); Backup.restore(store, preview)
            assertEquals(events, SqliteProgressRepository(store).events())
        }
        val reopened = PersonalPracticeCatalog.open(restoredHome)
        Store(restoredHome).use { store ->
            assertTrue(LessonJourney(reopened, SqliteProgressRepository(store)).state(reopened.lessons().single { it.packageRef.id == "euskera.personal.identidad" }).submitted)
            assertEquals(9, SqliteProgressRepository(store).events().count { it.kind == "attempt_recorded" })
        }
    }

    private fun shipped(path: String) = requireNotNull(javaClass.getResourceAsStream("/personal-practice/$path")).use { it.readBytes() }

    /** Reopening used to re-import every pinned package against the whole catalog (startup took minutes on Windows). */
    @Test fun reopeningAnInstalledCatalogDoesNotImportAgainButServesTheSameLessons() {
        val reads = mutableListOf<String>()
        fun counted(path: String) = shipped(path).also { reads += path }
        val first = PersonalPracticePackages.open(File(root, "reopen"), root) { counted(it) }.lessons().map { it.packageRef to it.manifestSha256 }
        val firstReads = reads.size; reads.clear()
        val reopened = PersonalPracticePackages.open(File(root, "reopen"), root) { counted(it) }
        assertEquals(first, reopened.lessons().map { it.packageRef to it.manifestSha256 })
        // An import stages every artifact again; a skipped one only reads the manifest to name the package.
        assertTrue(reads.size < firstReads, "reopen read ${reads.size} files, first open $firstReads")
        assertEquals(PersonalPracticePackages.pins.size, first.size)
    }

    /** The pins are verified once per catalog, not again on every lesson list, unit or vocabulary read. */
    @Test fun pinnedPackagesAreVerifiedOncePerCatalogNotOnEveryRead() {
        val dossierReads = mutableMapOf<String, Int>()
        val catalog = PersonalPracticePackages.open(File(root, "once"), root) { path ->
            if (PersonalPracticePackages.pins.any { it.dossier == path }) dossierReads.merge(path, 1, Int::plus)
            shipped(path)
        }
        val before = dossierReads.toMap()
        repeat(3) { catalog.lessons().forEach { runCatching { catalog.vocabulary(it, it.steps.first().id) } } }
        assertEquals(before, dossierReads.toMap())
    }

    /** Skipping the import must not trust an installed copy that was changed on disk. */
    @Test fun reopeningStillRefusesAnInstalledPackageChangedOnDisk() {
        val installed = catalogSource()
        val unit = installed.listFiles()!!.first { it.name != "manifest.json" && it.isFile }
        unit.appendBytes(byteArrayOf(32))
        val reopened = PersonalPracticeCatalog.open(home).lessons().map { it.packageRef.id }
        assertFalse("euskera.personal.identidad" in reopened)
        assertEquals(PersonalPracticePackages.pins.size - 1, reopened.size)
    }
}
