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

/** Shipped B20 evidence, synthetic learner choices. No linguistic reviewer or ASR service fixture. */
class ErrorObservationTests {
    private lateinit var root: File
    private lateinit var store: Store
    private lateinit var content: ContentRepository
    private lateinit var progress: ProgressRepository
    private lateinit var service: ErrorObservationService
    private lateinit var lesson: Lesson
    private var tick = 0L
    private val base = Instant.parse("2026-12-06T09:00:00Z")
    @Before fun setup() {
        root = Files.createTempDirectory("euskera-errors-test-").toFile().canonicalFile
        content = PersonalPracticeCatalog.open(File(root, "catalog")); lesson = content.lessons().single { it.packageRef.id == "euskera.personal.identidad" }
        store = Store(File(root, "profile")); progress = SqliteProgressRepository(store)
        service = ErrorObservationService(content, progress)
    }
    @After fun cleanup() {
        store.close()
        check(root.parentFile == File(System.getProperty("java.io.tmpdir")).canonicalFile && root.name.startsWith("euskera-errors-test-"))
        root.deleteRecursively()
    }
    private fun stamp(): EventStamp {
        val now = base.plusSeconds(++tick).toString()
        return EventStamp(uuid(), uuid(), "00000000-0000-4000-8000-000000000024", tick, now, now)
    }
    private fun attempt(key: String = "gap-ni", raw: String = "[\"zara\"]", origin: ResponseOrigin = ResponseOrigin.USER): String {
        val step = lesson.steps.single { it.id == key }; val s = stamp()
        val result = content.evaluate(lesson, step.exercise!!, raw, origin)
        val context = obj("package_id" to str(lesson.packageRef.id), "package_version" to str(lesson.packageRef.version),
            "manifest_sha256" to str(lesson.manifestSha256), "unit_id" to str(lesson.unit.id), "unit_version" to str(lesson.unit.version), "step_id" to str(step.id))
        val trace = obj("trace_version" to str("b12-lesson-attempt-1.0.0"), "lesson_context" to context, "evaluation" to strictJson(result.traceJson))
        progress.append(LearningEvent(s.eventId, s.entityId, s.deviceId, s.logicalTime, s.recordedAt, s.occurredAt,
            "attempt_recorded", JsonObject(result.toAttemptPayload() + ("evaluation_ref" to str(canonicalJson(trace))))))
        return s.eventId
    }
    private fun confirmed(): String {
        val id = service.propose(attempt(), stamp()); service.change(id, ErrorStatus.CONFIRMED, stamp()); return id
    }
    @Test fun explicitChoiceReviewReopenAndTerminalRetractionPreserveHistoryAndIndependentCard() {
        val attempt = attempt(); val id = service.propose(attempt, stamp())
        val support = service.support(attempt)!!
        assertContains(support.fragment, "zara"); assertContains(support.correction, "naiz")
        assertContains(support.reason, "primera persona"); assertContains(support.sources.first(), "PDF 21")
        assertEquals(ErrorStatus.UNCONFIRMED, service.observations().single().status)
        assertTrue(service.active(base.plusSeconds(50)).isEmpty())
        assertFails { service.rate(id, 3, stamp()) }
        service.change(id, ErrorStatus.CONFIRMED, stamp())
        val confirmedAt = base.plusSeconds(tick)
        assertEquals("local_user", service.observations().single().confirmedBy)
        val planBefore = AdaptivePlanService(content, progress).calculate(confirmedAt).observations.single()
        assertFalse(planBefore.confirmed) // personal choice never becomes competent mastery evidence
        assertFalse(planBefore.retracted)
        val rating = stamp(); assertTrue(service.rate(id, 3, rating)); assertFalse(service.rate(id, 3, rating))
        val memory = service.observations().single().memory!!
        assertEquals(Fsrs5().review(null, 3, Instant.parse(rating.occurredAt)), memory)
        val card = VocabularyCard(uuid(), "independent", "1.0.0", "a".repeat(64), "unit", "1", "step", "word", "naiz", null,
            "sense", "significado sintético", null, "contexto", "frase personal", "nota")
        SqliteVocabularyRepository(store).add(card)
        store.close(); store = Store(File(root, "profile")); progress = SqliteProgressRepository(store); service = ErrorObservationService(content, progress)
        assertEquals(memory, service.observations().single().memory)
        service.change(id, ErrorStatus.RETRACTED, stamp())
        assertTrue(service.active(base.plusSeconds(100)).isEmpty())
        assertEquals(1, service.observations().single().reviews)
        assertEquals(memory, service.observations().single().memory)
        assertEquals(listOf(card), SqliteVocabularyRepository(store).cards())
        assertFalse(attempt in ProgressPanelEvents.retracted(progress.events(), confirmedAt))
        assertTrue(attempt in ProgressPanelEvents.retracted(progress.events(), base.plusSeconds(100)))
        val planAfter = AdaptivePlanService(content, progress).calculate(base.plusSeconds(100)).observations.single()
        assertTrue(planAfter.retracted); assertEquals("needs_review", planAfter.outcome)
        assertEquals(ErrorStatus.CONFIRMED, service.observations(confirmedAt).single().status)
        assertEquals(1, service.active(confirmedAt).size) // current withdrawal must not rewrite earlier counts
        assertFails { service.change(id, ErrorStatus.CONFIRMED, stamp()) }
        assertFails { service.rate(id, 3, stamp()) }
        assertEquals("[\"zara\"]", progress.state().attempts.single().original)
    }
    @Test fun retryAndRepeatedDecisionsDoNotDuplicate() {
        val attempt = attempt(); val s = stamp(); val id = service.propose(attempt, s)
        assertEquals(id, service.propose(attempt, stamp()))
        service.change(id, ErrorStatus.CONFIRMED, stamp()); service.change(id, ErrorStatus.CONFIRMED, stamp())
        assertEquals(3, progress.events().size)
        service.change(id, ErrorStatus.RETRACTED, stamp()); service.change(id, ErrorStatus.RETRACTED, stamp())
        assertEquals(4, progress.events().size)
    }
    @Test fun validPresentationVariantsAndUnlistedOrderNeverBecomeErrors() {
        for (raw in listOf("Xabi", "Xabi naiz", "Ni Xabi naiz.")) {
            val id = attempt("introduce", raw); assertNull(service.support(id)); assertFails { service.propose(id, stamp()) }
        }
        val id = attempt("order", "[\"person\",\"question\",\"verb\"]")
        assertFails { service.propose(id, stamp()) }; assertTrue(service.observations().isEmpty())
    }
    @Test fun unsupportedCorrectionUnknownVariantAndOpenResponseAreExcluded() {
        for ((key, raw) in listOf("gap-ni" to "[\"n.a.i.z\"]", "gap-zu" to "[\"zera\"]", "own-reading" to "Texto propio sin evaluar")) {
            val id = attempt(key, raw); assertNull(service.support(id)); assertFails { service.propose(id, stamp()) }
        }
        // Even B20's rejected reading answer is not a linguistic error by discrepancy alone.
        val reading = attempt("read-name", "Iker"); assertNull(service.support(reading))
        assertTrue(service.candidates().isEmpty())
    }
    @Test fun incorrectSyntheticTranscriptCannotBeAttributedToLearner() {
        val actuallySaid = "naiz"; val wrongTranscript = "zara"
        assertNotEquals(actuallySaid, wrongTranscript)
        for (origin in listOf(ResponseOrigin.ASR, ResponseOrigin.AI, ResponseOrigin.HUMAN_CONFIRMED)) {
            val id = attempt(raw = "[\"$wrongTranscript\"]", origin = origin)
            assertNull(service.support(id)); assertFails { service.propose(id, stamp()) }
        }
        assertTrue(service.observations().isEmpty()) // no ASR integration or audio created
    }
    @Test fun missingOrAlteredEvidenceCannotBeConfirmed() {
        val attempt = attempt(); val id = service.propose(attempt, stamp())
        val noExplanation = object : ContentRepository by content {
            override fun correctionExplanation(lesson: Lesson, exercise: ContentRef): CorrectionExplanation? = null
        }
        val denied = ErrorObservationService(noExplanation, progress)
        assertNull(denied.support(attempt)); assertFails { denied.change(id, ErrorStatus.CONFIRMED, stamp()) }
        val wrongSource = object : ContentRepository by content {
            override fun correctionExplanation(lesson: Lesson, exercise: ContentRef) = CorrectionExplanation("Falsa regla", listOf("https://example.invalid"))
        }
        assertNull(ErrorObservationService(wrongSource, progress).support(attempt))
        assertEquals(ErrorStatus.UNCONFIRMED, service.observations().single().status)
    }
    @Test fun rejectionIsTerminalAndDoesNotInventConfirmationOrInvalidateAttempt() {
        val attempt = attempt(); val id = service.propose(attempt, stamp())
        service.change(id, ErrorStatus.RETRACTED, stamp())
        assertNull(service.observations().single().confirmedBy)
        assertFalse(attempt in ProgressPanelEvents.retracted(progress.events(), Instant.MAX))
        assertFails { service.change(id, ErrorStatus.CONFIRMED, stamp()) }
    }
    @Test fun b19WithdrawalImmediatelyRemovesErrorFromReviewAndBlocksConfirmation() {
        val id = confirmed(); val attempt = service.observations().single().attemptEventId
        val s = stamp()
        progress.append(LearningEvent(s.eventId, s.entityId, s.deviceId, s.logicalTime, s.recordedAt, s.occurredAt,
            "attempt_evaluation_retracted", obj("version" to str("b19-1"), "attempt_event_id" to str(attempt))))
        assertTrue(service.active(Instant.MAX).isEmpty()); assertFails { service.rate(id, 3, stamp()) }
    }
    @Test fun backupRoundtripTwiceAndOlderSnapshotCannotResurrectRetraction() {
        val id = confirmed(); service.rate(id, 3, stamp())
        val before = File(root, "before.zip"); ProductBackup.export(store, before)
        service.change(id, ErrorStatus.RETRACTED, stamp())
        val after = File(root, "after.zip"); ProductBackup.export(store, after)
        val original = progress.events()
        Store(File(root, "restored")).use { dest ->
            Backup.restore(dest, Backup.preview(after)); Backup.restore(dest, Backup.preview(after))
            val p = SqliteProgressRepository(dest); assertEquals(original, p.events())
            val restored = ErrorObservationService(content, p)
            assertEquals(service.observations(), restored.observations()); assertTrue(restored.active(Instant.MAX).isEmpty())
            Backup.restore(dest, Backup.preview(before))
            assertEquals(original, p.events()); assertEquals(ErrorStatus.RETRACTED, restored.observations().single().status)
            assertEquals("4", dest.scalar("PRAGMA user_version"))
        }
    }
    @Test fun sqlFailureRollsBackProposalConfirmationReviewAndRestore() {
        val attempt = attempt()
        fun fail(action: () -> Unit) {
            val before = progress.events()
            store.exec("CREATE TRIGGER b24_failure BEFORE UPDATE ON learning_state BEGIN SELECT RAISE(ABORT,'test_failure'); END")
            assertFails(action); assertEquals(before, progress.events()); progress.state()
            store.exec("DROP TRIGGER b24_failure")
        }
        fail { service.propose(attempt, stamp()) }
        val id = service.propose(attempt, stamp())
        fail { service.change(id, ErrorStatus.CONFIRMED, stamp()) }
        service.change(id, ErrorStatus.CONFIRMED, stamp())
        fail { service.rate(id, 3, stamp()) }; service.rate(id, 3, stamp())
        fail { service.change(id, ErrorStatus.RETRACTED, stamp()) }
        assertEquals(ErrorStatus.CONFIRMED, service.observations().single().status)
        val zip = File(root, "recovery.zip"); ProductBackup.export(store, zip)
        Store(File(root, "rollback")).use { dest ->
            dest.exec("CREATE TRIGGER b24_failure BEFORE UPDATE ON learning_state BEGIN SELECT RAISE(ABORT,'test_failure'); END")
            assertFails { Backup.restore(dest, Backup.preview(zip)) }
            assertTrue(SqliteProgressRepository(dest).events().isEmpty())
            dest.exec("DROP TRIGGER b24_failure"); Backup.restore(dest, Backup.preview(zip))
            assertEquals(progress.events(), SqliteProgressRepository(dest).events())
        }
    }
    @Test fun historicalTraceContextAndDossierMustMatchExactCurrentEvidence() {
        attempt()
        val original = progress.events().single()
        val trace = strictJson(original.payload.string("evaluation_ref")).jsonObject
        val alterations = listOf(
            JsonObject(trace + ("lesson_context" to obj("package_id" to str("another.package")))),
            JsonObject(trace + ("evaluation" to obj("source_practice" to obj("status" to str("source_checked_personal"))))))
        for (altered in alterations) {
            val e = original.copy(id = uuid(), entityId = uuid(), payload = JsonObject(original.payload + ("evaluation_ref" to str(canonicalJson(altered)))))
            progress.append(e)
            assertNull(service.support(e.id)); assertFails { service.propose(e.id, stamp()) }
        }
    }
    @Test fun preB24BackupAndAbsentCatalogPreserveDataWithoutInventingAuthority() {
        val attempt = attempt()
        val old = File(root, "pre-b24.zip"); ProductBackup.export(store, old)
        Store(File(root, "old-restored")).use { dest ->
            Backup.restore(dest, Backup.preview(old))
            val restored = ErrorObservationService(content, SqliteProgressRepository(dest))
            assertTrue(restored.observations().isEmpty()); assertEquals(listOf(attempt), restored.candidates())
        }
        val id = service.propose(attempt, stamp()); service.change(id, ErrorStatus.CONFIRMED, stamp())
        val absent = object : ContentRepository by content { override fun lessons(): List<Lesson> = emptyList() }
        val offlineWithoutCatalog = ErrorObservationService(absent, progress)
        assertTrue(offlineWithoutCatalog.active(Instant.MAX).isEmpty())
        assertEquals(ErrorStatus.CONFIRMED, offlineWithoutCatalog.observations().single().status)
        assertFails { offlineWithoutCatalog.rate(id, 3, stamp()) }
    }
    @Test fun strictVersionsAndPureReplayConserveUnknownEventsWithoutApplyingThem() {
        val id = confirmed(); val events = progress.events()
        assertEquals(service.observations(), ErrorObservationEvents.rebuild(events.reversed() + events))
        val future = events.last().copy(id = uuid(), payload = JsonObject(events.last().payload + ("version" to str("b24-2"))))
        assertFails { progress.append(future) }
        assertEquals(service.observations(), ErrorObservationEvents.rebuild(events + future))
        val malformed = future.copy(payload = obj("version" to str("b24-1"), "status" to str("confirmed"), "confirmed_by" to str("professional")))
        assertFails { progress.append(malformed) }
        assertFails { service.rate(id, 0, stamp()) }
        val early = stamp().copy(occurredAt = base.toString())
        assertFails { service.change(id, ErrorStatus.RETRACTED, early) }
    }
    @Test fun divergentRestoredReviewHistoryIsRejectedWithoutChangingLocalHistory() {
        val id = confirmed()
        val common = File(root, "common.zip"); ProductBackup.export(store, common)
        Store(File(root, "divergent")).use { dest ->
            Backup.restore(dest, Backup.preview(common))
            val p = SqliteProgressRepository(dest); val other = ErrorObservationService(content, p)
            other.rate(id, 1, stamp())
            service.rate(id, 4, stamp())
            val divergent = File(root, "divergent.zip"); ProductBackup.export(dest, divergent)
            val original = progress.events()
            assertFails { Backup.restore(store, Backup.preview(divergent)) }
            assertEquals(original, progress.events())
        }
    }
}
