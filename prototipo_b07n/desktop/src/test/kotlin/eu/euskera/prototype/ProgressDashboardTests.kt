package eu.euskera.prototype

import eu.euskera.prototype.content.*
import eu.euskera.prototype.evaluation.ResponseOrigin
import kotlinx.serialization.json.*
import org.junit.Test
import java.io.File
import java.nio.file.Files
import java.time.*
import java.util.zip.ZipFile
import kotlin.test.*

class ProgressDashboardTests {
    private val now = Instant.parse("2026-12-05T12:00:00Z")
    private class Memory : ProgressRepository {
        val log = mutableListOf<LearningEvent>()
        override fun append(event: LearningEvent): Boolean {
            LearningReplay.rebuild(log + event)
            if (log.any { it.id == event.id }) return false
            log.add(event); return true
        }
        override fun events() = log.toList()
        override fun state() = LearningReplay.rebuild(log)
        override fun rebuild() = state()
    }
    private class Clock(var at: Instant, var nano: Long = 0) {
        fun advance(ms: Long) { at = at.plusMillis(ms); nano += ms * 1_000_000 }
    }
    private fun projection(events: List<LearningEvent>, at: Instant = now, evidence: List<PlanEvidence> = emptyList()) =
        ProgressDashboardProjection.calculate(events, evidence, mapOf("p/a" to setOf("reading")), at, ReviewCalendar.zone)
    private fun total(repo: ProgressRepository, at: Instant = now) = projection(repo.events(), at).activeByDate.values.sum()
    private fun interval(start: Instant, end: Instant) = LearningEvent(uuid(), uuid(), uuid(), 0, end.toString(), end.toString(),
        "study_active_interval", obj("version" to str("b19-1"), "start" to str(start.toString()), "end" to str(end.toString())))
    private fun review(card: String, at: Instant, grade: Int, logical: Long) = LearningEvent(uuid(), uuid(), uuid(), logical,
        at.toString(), at.toString(), "review_recorded", obj("card_id" to str(card), "attempt_id" to JsonNull,
            "grade" to JsonPrimitive(grade), "grade_origin" to str("user"), "algorithm_version" to str(ReviewConfiguration.algorithm),
            "parameters_version" to str(ReviewConfiguration.json)))
    private fun stamp(logical: Long, at: Instant = now) = EventStamp(uuid(), uuid(), uuid(), logical, at.toString(), at.toString())

    @Test fun openAppAndEnablingMeasurementAloneNeverCountAsStudy() {
        val log = Memory(); val clock = Clock(now.minusSeconds(600))
        val tracker = StudyActivityTracker(log, { clock.at }, { clock.nano })
        repeat(100) { clock.advance(1000); tracker.tick() }
        tracker.start()
        repeat(100) { clock.advance(1000); tracker.tick() }
        tracker.pause()
        assertEquals(0, total(log)); assertTrue(log.log.isEmpty())
    }
    @Test fun idleLeaseStopsAtSixtySecondsAndResumesOnlyOnInteraction() {
        val log = Memory(); val clock = Clock(now.minusSeconds(200))
        val tracker = StudyActivityTracker(log, { clock.at }, { clock.nano })
        tracker.start(); tracker.signal()
        repeat(90) { clock.advance(1000); tracker.tick() }
        assertEquals(60_000, total(log))
        tracker.signal(); repeat(7) { clock.advance(1000); tracker.tick() }; tracker.pause()
        assertEquals(67_000, total(log))
        repeat(80) { clock.advance(1000); tracker.tick(); tracker.signal() }
        assertEquals(67_000, total(log))
    }
    @Test fun pausesBackgroundCloseAndReopeningNeverBridgeGaps() {
        val log = Memory(); val clock = Clock(now.minusSeconds(1000))
        val tracker = StudyActivityTracker(log, { clock.at }, { clock.nano })
        fun seconds(n: Int) = repeat(n) { clock.advance(1000); tracker.tick() }
        tracker.start(); tracker.signal(); seconds(8); tracker.foreground(false)
        seconds(200); tracker.signal(); tracker.foreground(true); seconds(10)
        assertEquals(8000, total(log))
        tracker.signal(); seconds(4); tracker.pause(); seconds(10)
        assertEquals(12000, total(log))
        val reopened = StudyActivityTracker(log, { clock.at }, { clock.nano })
        clock.advance(100_000); reopened.tick(); reopened.pause()
        assertEquals(12000, total(log))
    }
    @Test fun suspensionAndWallClockJumpsDiscardUnverifiedTime() {
        for (wallJump in listOf(0L, 3_600_000L, -3_600_000L)) {
            val log = Memory(); val clock = Clock(now.minusSeconds(7200))
            val tracker = StudyActivityTracker(log, { clock.at }, { clock.nano })
            tracker.start(); tracker.signal(); repeat(3) { clock.advance(1000); tracker.tick() }
            clock.advance(10_000); clock.at = clock.at.plusMillis(wallJump); tracker.tick()
            repeat(10) { clock.advance(1000); tracker.tick() }; tracker.pause()
            assertEquals(3000, total(log), "jump=$wallJump")
        }
    }
    @Test fun continuousInteractionBatchesMinutesAndAbruptCloseDoesNotInventRecovery() {
        val log = Memory(); val clock = Clock(now.minusSeconds(600).plusNanos(123456))
        val tracker = StudyActivityTracker(log, { clock.at }, { clock.nano })
        tracker.start(); tracker.signal()
        repeat(300) { index ->
            clock.advance(1000); tracker.tick()
            if (index % 30 == 29) tracker.signal()
        }
        tracker.pause()
        assertEquals(300_000, total(log))
        assertTrue(log.log.size <= 6, "Do not emit an input log or one event per heartbeat")
        val crashed = StudyActivityTracker(log, { clock.at }, { clock.nano })
        crashed.start(); crashed.signal(); clock.advance(1000); crashed.tick()
        // Simulate process loss without pause: a new tracker must not resume a stale segment.
        val reopened = StudyActivityTracker(log, { clock.at }, { clock.nano })
        clock.advance(100000); reopened.tick(); reopened.pause()
        assertEquals(300_000, total(log))
    }
    @Test fun failedMeasurementRetriesSameUuidAndStopsCollectingUntilRestarted() {
        val memory = Memory()
        var fail = true
        val repo = object : ProgressRepository by memory {
            override fun append(event: LearningEvent): Boolean {
                if (fail) error("controlled IO failure")
                return memory.append(event)
            }
        }
        val clock = Clock(now.minusSeconds(200))
        val tracker = StudyActivityTracker(repo, { clock.at }, { clock.nano })
        tracker.start(); tracker.signal(); repeat(3) { clock.advance(1000); tracker.tick() }; tracker.pause()
        assertNotNull(tracker.failure); assertEquals(0, total(memory))
        repeat(10) { clock.advance(1000); tracker.signal(); tracker.tick() }
        fail = false; tracker.flush(); tracker.flush()
        assertEquals(3000, total(memory)); assertEquals(1, memory.log.size)
    }
    @Test fun overlappingDevicesAndDuplicatesCountUnionSplitAtCivilMidnight() {
        val midnight = Instant.parse("2026-12-04T23:00:00Z") // Europe/Madrid
        val a = interval(midnight.minusSeconds(20), midnight.plusSeconds(20))
        val b = interval(midnight, midnight.plusSeconds(40))
        val p = projection(listOf(b, a, a))
        assertEquals(mapOf(LocalDate.parse("2026-12-04") to 20_000L, LocalDate.parse("2026-12-05") to 40_000L), p.activeByDate)
        assertEquals(p, projection(listOf(a, b)))
        assertFails { projection(listOf(a, a.copy(payload = b.payload))) }
    }
    @Test fun calendarDstAndPeriodClippingUseActualSecondsAndExplicitZone() {
        for (date in listOf("2026-03-29T00:59:50Z", "2026-10-25T00:59:50Z")) {
            val start = Instant.parse(date)
            val event = interval(start, start.plusSeconds(30))
            assertEquals(30_000, projection(listOf(event), start.plusSeconds(40)).activeByDate.values.sum())
            val clipped = projection(listOf(event), start.plusSeconds(10))
            assertEquals(10_000, clipped.activeByDate.values.sum())
        }
        val from = now.minusSeconds(30L * 86400)
        assertEquals(10_000, total(Memory().apply { log += interval(from.minusSeconds(10), from.plusSeconds(10)) }))
    }
    @Test fun historicalAttemptsWithDurationsOrUnknownSignalsNeverInventMeasuredMinutes() {
        val event = LearningEvent(uuid(), uuid(), uuid(), 0, now.toString(), null, "attempt_recorded",
            obj("duration_active_ms" to JsonPrimitive(600000)))
        val p = projection(listOf(event, interval(now.minusSeconds(10), now).copy(schemaVersion = 2)))
        assertTrue(p.activeByDate.isEmpty()); assertEquals(0, p.measuredIntervals)
        assertEquals(1, p.unmappedAttempts); assertNull(p.observedRecall.fraction)
        assertTrue(p.skills.all { it.recentIndependent == 0 })
    }
    @Test fun delayedRecallExcludesFirstIntradayAndFutureReviewsAndIsNotTargetRetention() {
        val card = uuid(); val start = now.minusSeconds(10 * 86400)
        val events = listOf(review(card, start, 3, 0), review(card, start.plusSeconds(60), 3, 1)) +
            (1L..5L).map { review(card, start.plusSeconds(it * 86400 + 60), if (it == 5L) 1 else 3, it + 1) }
        val p = projection(events + review(card, now.plusSeconds(10), 4, 20))
        assertEquals(ObservedRate(4, 5), p.observedRecall); assertEquals(0.8, p.observedRecall.fraction)
        assertEquals(1, p.predictionSamples); assertNotEquals(0.9, p.meanPrediction)
        assertEquals(p, projection((events + events).reversed()))
        assertTrue(p.skills.all { it.attempts == 0 && it.recentIndependent == 0 })
        assertNull(projection(events.take(3)).observedRecall.fraction)
    }
    @Test fun unsupportedFsrsAndUnknownTimesAreNotObservedRecall() {
        val card = uuid(); val a = review(card, now.minusSeconds(2 * 86400), 3, 1)
        val b = review(card, now, 3, 2)
        for (bad in listOf(b.copy(occurredAt = null), b.copy(schemaVersion = 2),
            b.copy(payload = JsonObject(b.payload + ("parameters_version" to str("unsupported")))))) {
            val p = projection(listOf(a, bad))
            assertEquals(0, p.observedRecall.samples)
        }
    }
    @Test fun coverageKeepsHelpPendingRepetitionNewTransferAndMasterySeparate() {
        fun e(id: String, seconds: Long, task: String = id, independent: Boolean = true, confirmed: Boolean = true,
            outcome: String = "accepted", transfer: Boolean = false) = PlanEvidence(id, "p@1/unit/a", task, "context-$id",
                setOf("reading"), now.minusSeconds(seconds), outcome, independent, transfer, confirmed)
        val events = listOf(e("prior", 500, "repeat", independent = false), e("retry", 400, "repeat", transfer = true),
            e("new", 300, transfer = true), e("pending", 200, outcome = "needs_review", confirmed = false),
            e("wrong", 100, outcome = "rejected"), e("future", -1))
        val s = projection(emptyList(), evidence = events).skills.single { it.skill == "reading" }
        assertEquals(5, s.attempts); assertEquals(3, s.recentIndependent); assertEquals(1, s.assistedOrUnknown)
        assertEquals(1, s.pending); assertEquals(1, s.rejected); assertEquals(1, s.repeated)
        assertEquals(ObservedRate(1, 1), s.transfer); assertNull(s.transfer.fraction)
        assertEquals(now.minusSeconds(100), s.lastAt)
        assertEquals(s, projection(emptyList(), evidence = (events + events).reversed()).skills.single { it.skill == "reading" })
        val changedVersion = events + e("renamed-version", 0, "new", transfer = true).copy(activityId = "p@2/unit/a")
        assertEquals(1, projection(emptyList(), evidence = changedVersion).skills.single { it.skill == "reading" }.transfer.samples)
    }
    @Test fun transferFloorAndUnknownHistoricalExposuresDoNotManufactureNovelty() {
        val evidence = (1..5).map { i -> PlanEvidence("transfer-$i", "p@1/unit/a", "task-$i", "context-$i",
            setOf("reading"), now.minusSeconds(100L - i), if (i == 5) "rejected" else "accepted", true, true, true) }
        fun rate(history: List<LearningEvent>, rows: List<PlanEvidence> = evidence) =
            projection(history, evidence = rows).skills.single { it.skill == "reading" }.transfer
        assertEquals(0.8, rate(emptyList()).fraction)
        assertNull(rate(emptyList(), evidence.take(4)).fraction)
        val unknown = LearningEvent(uuid(), uuid(), uuid(), 0, now.toString(), null, "attempt_recorded", obj())
        assertEquals(0, rate(listOf(unknown)).samples)
        val future = unknown.copy(occurredAt = now.plusSeconds(10).toString())
        assertEquals(5, rate(listOf(future)).samples)
        assertEquals(0, projection(listOf(future)).unmappedAttempts)
        assertEquals(1, rate(emptyList(), evidence.map { it.copy(contextId = "same") }).samples)
    }

    private fun fixture(block: (File, Store, DirectoryContentRepository) -> Unit) {
        val root = Files.createTempDirectory("b19-fixture-").toFile().canonicalFile
        try { val content = UiSmokeFixture.repository(root, true)
            Store(File(root, "profile")).use { block(root, it, content) }
        } finally {
            check(root.parentFile == File(System.getProperty("java.io.tmpdir")).canonicalFile && root.name.startsWith("b19-fixture-"))
            root.deleteRecursively()
        }
    }
    private fun submit(store: Store, content: DirectoryContentRepository): LearningEvent {
        val progress = SqliteProgressRepository(store); val journey = LessonJourney(content, progress); val lesson = content.lessons().single()
        journey.completeStep(lesson, "situation", null, stamp(0, now.minusSeconds(5)))
        journey.completeStep(lesson, "input", null, stamp(1, now.minusSeconds(4)))
        journey.submit(lesson, "practice", "incorrecta", ResponseOrigin.USER, stamp(2, now.minusSeconds(3)), "b17:independent")
        return progress.events().single { it.kind == "attempt_recorded" }
    }
    @Test fun retractionRemovesConfirmedErrorAndB17ReinforcementWithoutChangingOriginal() = fixture { _, store, content ->
        val attempt = submit(store, content); val progress = SqliteProgressRepository(store)
        val service = ProgressDashboardService(progress, AdaptivePlanService(content, progress))
        val before = service.calculate(now)
        assertTrue(before.second.plan.choices.first().reason.startsWith("Reforzar:"))
        assertEquals(1, before.first.skills.single { it.skill == "reading" }.rejected)
        service.retract(attempt.id, now); service.retract(attempt.id, now)
        val after = service.calculate(now)
        assertFalse(after.second.plan.choices.first().reason.startsWith("Reforzar:"))
        val s = after.first.skills.single { it.skill == "reading" }
        assertEquals(0, s.rejected); assertEquals(0, s.recentIndependent); assertEquals(1, s.pending); assertEquals(1, s.retracted)
        assertEquals(attempt, progress.events().single { it.id == attempt.id })
        assertEquals(1, progress.events().count { it.kind == "attempt_evaluation_retracted" })
        assertEquals(before.second.plan.choices, service.calculate(now.minusSeconds(1)).second.plan.choices)
    }
    @Test fun backupDoubleRestoreReopenOldCopiesAndNoReservedLeak() = fixture { root, store, content ->
        val attempt = submit(store, content); val progress = SqliteProgressRepository(store)
        val old = File(root, "old.zip"); ProductBackup.export(store, old)
        val bank = AssessmentFixture(File(root, "bank-fixture").apply { mkdirs() }).apply { install() }.bank
        val assessment = AssessmentService(bank, progress)
        val q = assessment.start(assessment.available().first().id, true, now.minusSeconds(2))
        assessment.submit(q.sessionId, "reserved-secret-1", now.minusSeconds(1))
        val service = ProgressDashboardService(progress, AdaptivePlanService(content, progress), assessment)
        service.retract(attempt.id, now)
        progress.append(interval(now.minusSeconds(20), now.minusSeconds(10)))
        val expected = service.calculate(now)
        val zip = File(root, "b19.zip"); ProductBackup.export(store, zip)
        ZipFile(zip).use { archive -> archive.entries().asSequence().forEach { entry ->
            val bytes = archive.getInputStream(entry).readBytes().toString(Charsets.UTF_8)
            assertFalse(bytes.contains("reserved-secret")); assertFalse(bytes.contains("Synthetic reserved task"))
            assertFalse(entry.name.contains("reserved-assessments"))
        } }
        val target = File(root, "restored")
        Store(target).use { dest ->
            Backup.restore(dest, Backup.preview(zip)); Backup.restore(dest, Backup.preview(zip))
            assertEquals(progress.events(), SqliteProgressRepository(dest).events())
            val restored = ProgressDashboardService(SqliteProgressRepository(dest), AdaptivePlanService(content, SqliteProgressRepository(dest)),
                AssessmentService(bank, SqliteProgressRepository(dest))).calculate(now)
            assertEquals(expected, restored)
        }
        Store(target).use { reopened ->
            Backup.restore(reopened, Backup.preview(old)) // An older copy must not resurrect withdrawn evidence.
            val p = SqliteProgressRepository(reopened)
            assertEquals(expected, ProgressDashboardService(p, AdaptivePlanService(content, p), AssessmentService(bank, p)).calculate(now))
            val empty = ReservedAssessmentRepository(File(root, "no-bank"), File(root, "no-practice"))
            val without = ProgressDashboardService(p, AdaptivePlanService(content, p), AssessmentService(empty, p)).calculate(now)
            assertTrue(without.first.assessment!!.skills.all { it.freshIndependent == 0 })
            assertTrue(without.second.plan.choices.isNotEmpty()); assertEquals(10000, total(p))
        }
        Store(File(root, "old-profile")).use { dest ->
            Backup.restore(dest, Backup.preview(old)); Backup.restore(dest, Backup.preview(old))
            assertEquals(0, total(SqliteProgressRepository(dest)))
        }
    }
    @Test fun appendAndBackupRejectMalformedNewEventsWithoutSchemaChange() = fixture { root, store, _ ->
        val valid = interval(now.minusSeconds(10), now)
        val invalid = valid.copy(payload = JsonObject(valid.payload + ("text" to str("must not persist"))))
        val progress = SqliteProgressRepository(store)
        assertFails { progress.append(invalid) }; assertTrue(progress.events().isEmpty())
        progress.append(valid); assertFalse(progress.append(valid))
        assertEquals("4", store.rows("PRAGMA user_version").single().single())
        store.exec("CREATE TRIGGER b19_injected_failure BEFORE UPDATE ON learning_state BEGIN SELECT RAISE(ABORT,'b19_failure'); END")
        assertFails { progress.append(interval(now.minusSeconds(5), now)) }
        assertEquals(listOf(valid), progress.events())
        store.exec("DROP TRIGGER b19_injected_failure")
        ProductBackup.export(store, File(root, "good.zip"))
    }
}
