package eu.euskera.prototype

import eu.euskera.prototype.content.*
import eu.euskera.prototype.evaluation.ResponseOrigin
import kotlinx.serialization.json.*
import org.junit.Test
import java.io.File
import java.nio.file.Files
import java.time.Instant
import kotlin.test.*

class AdaptivePlanTests {
    private val now = Instant.parse("2026-12-05T12:00:00Z")
    private val activity = PlanActivity("p/unit/a", "Práctica A", setOf("reading"), emptySet(), true)
    private val next = PlanActivity("p/unit/b", "Práctica B", setOf("writing"), setOf(activity.id), true)
    private fun e(id: String, days: Long, outcome: String = "accepted", task: String = "known", transfer: Boolean = false,
        independent: Boolean = true, confirmed: Boolean = true) = PlanEvidence(id, activity.id, task,
        if (transfer) "new-context" else "model", setOf("reading"), now.minusSeconds(days * 86400), outcome, independent, transfer, confirmed)
    private fun project(events: List<PlanEvidence>, at: Instant = now) = AdaptivePlanner.calculate(listOf(activity, next), events, at)
    private fun ready(events: List<PlanEvidence>, at: Instant = now) = project(events, at).evidence.getValue(activity.id).single().ready
    private fun passing() = listOf(e("first", 3), e("second", 2), e("transfer", 1, task = "new", transfer = true))

    @Test fun thresholdNeedsTwoSeparatedOccasionsAndConfirmedNovelTransfer() {
        assertTrue(ready(passing()))
        assertFalse(ready(passing().take(2)))
        assertFalse(ready(passing().map { if (it.transfer) it.copy(confirmed = false) else it }))
        assertFalse(ready(passing().map { if (it.transfer) it.copy(outcome = "needs_review") else it }))
        assertFalse(ready(passing().map { if (it.transfer) it.copy(contextId = "model") else it }))
        assertFalse(ready(passing().map { if (it.transfer) it.copy(taskId = "known") else it }))
        assertFalse(ready(passing() + e("prior-exposure", 4, task = "new", outcome = "needs_review", confirmed = false)))
        val short = passing().map { if (it.id == "second") it.copy(at = now.minusSeconds(3 * 86400 - 86399)) else it }
        assertFalse(ready(short))
    }

    @Test fun eightyPercentIsProvisionalAndAppliesPerSkill() {
        val samples = (2L..3L).flatMap { day -> (1..5).map { task -> e("$day-$task", day, if (task == 5) "rejected" else "accepted", "task-$task") } }
        assertTrue(ready(samples + e("transfer", 1, task = "new", transfer = true)))
        assertFalse(ready(samples.map { if (it.taskId == "task-4") it.copy(outcome = "rejected") else it } + e("transfer", 1, task = "new", transfer = true)))
        val twoSkills = AdaptivePlanner.calculate(listOf(activity.copy(skills = setOf("reading", "writing"))), passing(), now)
        assertTrue(twoSkills.evidence.getValue(activity.id).single { it.skill == "reading" }.ready)
        assertFalse(twoSkills.evidence.getValue(activity.id).single { it.skill == "writing" }.ready)
        assertTrue(twoSkills.levelMessage.startsWith("Sin nivel asignado"))
    }

    @Test fun assistedUnknownAndPendingNeverBecomeErrorsOrIndependentSuccess() {
        assertFalse(ready(passing().map { it.copy(independent = false) }))
        val before = project(passing())
        val pending = project(passing() + e("pending", 0, "needs_review", task = "open", confirmed = false))
        assertEquals(before.evidence.getValue(activity.id).single().weightedAccuracy, pending.evidence.getValue(activity.id).single().weightedAccuracy)
        assertTrue(pending.evidence.getValue(activity.id).single().ready)
        assertEquals(1, pending.evidence.getValue(activity.id).single().pending)
        assertEquals(0, pending.evidence.getValue(activity.id).single().rejected)
        assertEquals(before.choices, pending.choices)
    }

    @Test fun repeatsDoNotCreateOccasionsOrReplaceFirstFailure() {
        val firstFailure = e("first", 3, "rejected")
        val retry = firstFailure.copy(id = "retry", at = firstFailure.at.plusSeconds(60), outcome = "accepted")
        assertFalse(ready(listOf(firstFailure, retry) + passing().drop(1)))
        assertFalse(ready((0..10).map { e("repeat-$it", 2).copy(at = now.minusSeconds(2 * 86400).plusSeconds(it.toLong())) } + passing().last()))
        assertFalse(ready(listOf(e("assisted-first", 3, independent = false), e("independent-retry", 3).copy(at = now.minusSeconds(3 * 86400 - 60))) + passing().drop(1)))
    }

    @Test fun decayFutureUnknownAndStableDeduplication() {
        assertFalse(ready(passing(), now.plusSeconds(31L * 86400)))
        assertTrue(project(passing(), now.plusSeconds(31L * 86400)).choices.first { it.activityId == activity.id }.reason.startsWith("Evidencia antigua"))
        assertEquals(project(passing()), project((passing() + passing()).reversed()))
        assertEquals(project(emptyList()), project(listOf(e("future", -1))))
        val conflict = project(passing() + passing().first().copy(outcome = "rejected"))
        assertFalse(conflict.evidence.getValue(activity.id).single().ready)
        assertTrue(conflict.diagnostics.any { it.contains("conflicto") })
        val original = project(listOf(e("good", 0), e("bad", 30, "rejected", "bad"))).evidence.getValue(activity.id).single()
        assertEquals(2.0 / 3.0, original.weightedAccuracy!!, 1e-10)
    }

    @Test fun graphsAreAdvisoryAndStableEvenWithMissingReferencesOrCycles() {
        val cycle = listOf(activity.copy(prerequisites = setOf(next.id)), next)
        val plan = AdaptivePlanner.calculate(cycle, passing(), now)
        assertEquals(2, plan.choices.size)
        assertEquals(2, plan.diagnostics.size)
        assertFalse(plan.evidence.getValue(activity.id).single().ready)
        assertEquals(plan, AdaptivePlanner.calculate(cycle.reversed(), passing().reversed(), now))
        val missing = AdaptivePlanner.calculate(listOf(activity.copy(prerequisites = setOf("absent"))), passing(), now)
        assertEquals(1, missing.choices.size)
        assertTrue(missing.choices.single().reason.contains("Evidencia insuficiente"))
        assertTrue(AdaptivePlanner.calculate(listOf(activity.copy(metadata = false)), passing(), now).choices.single().reason.contains("Evidencia insuficiente"))
        assertTrue(AdaptivePlanner.calculate(emptyList(), emptyList(), now).choices.isEmpty())
    }

    @Test fun fsrsCannotAffectMasteryOrAbsorbPlanAndFocusKeepsAlternatives() {
        val a = AdaptivePlanner.calculate(listOf(activity, next), passing(), now, 0)
        val b = AdaptivePlanner.calculate(listOf(activity, next), passing(), now, 100000)
        assertEquals(a.evidence, b.evidence); assertEquals(a.choices, b.choices)
        val focus = AdaptivePlanner.calculate(listOf(activity, next), emptyList(), now, focus = "writing")
        assertEquals(next.id, focus.choices.first().activityId)
        assertEquals(2, focus.choices.size)
        assertEquals(next.id, a.choices.first().activityId) // completed prerequisite moves the next unit first
    }

    private fun fixture(block: (File, DirectoryContentRepository, Store, LessonJourney, Lesson) -> Unit) {
        val root = Files.createTempDirectory("b17-fixture-").toFile().canonicalFile
        try {
            val repo = UiSmokeFixture.repository(root, true)
            Store(File(root, "profile")).use { store ->
                val lesson = repo.lessons().single()
                block(root, repo, store, LessonJourney(repo, SqliteProgressRepository(store)), lesson)
            }
        } finally {
            check(root.parentFile == File(System.getProperty("java.io.tmpdir")).canonicalFile && root.name.startsWith("b17-fixture-"))
            root.deleteRecursively()
        }
    }
    private fun stamp(logical: Long, at: Instant = now) = EventStamp(uuid(), uuid(), uuid(), logical, at.toString(), at.toString())
    private fun start(journey: LessonJourney, lesson: Lesson) {
        journey.completeStep(lesson, "situation", null, stamp(0))
        journey.completeStep(lesson, "input", null, stamp(1))
    }

    @Test fun realAdapterReadsOnlyAdmittedContextAndKeepsHistoricalHelpUnknown() = fixture { _, repo, store, journey, lesson ->
        start(journey, lesson)
        val service = AdaptivePlanService(repo, SqliteProgressRepository(store))
        journey.submit(lesson, "practice", "kaixo", ResponseOrigin.USER, stamp(2))
        var s = service.calculate(now).plan.evidence.values.single().first()
        assertEquals(1, s.assistedOrUnknown); assertEquals(0, s.occasions)
        journey.submit(lesson, "practice", "kaixo", ResponseOrigin.USER, stamp(3), "b17:independent")
        assertTrue(service.calculate(now).plan.choices.single().reason.startsWith("Continuar:"))
        val raw = SqliteProgressRepository(store).events().last { it.kind == "attempt_recorded" }
        // A B10 accepted flag alone, wrong context or modified B11 fingerprint is insufficient.
        val wrapper = strictJson(raw.payload.string("evaluation_ref")).jsonObject
        val trace = wrapper.getValue("evaluation").jsonObject
        val corruptions = listOf(
            JsonObject(trace + ("definition_sha256" to JsonPrimitive("0".repeat(64)))),
            JsonObject(trace + ("evidence" to buildJsonObject {})),
            JsonObject(trace + ("evidence" to JsonObject(trace.getValue("evidence").jsonObject + ("admission_ref" to JsonPrimitive("other-package"))))),
            JsonObject(trace + ("exercise" to buildJsonObject { put("id", "other.exercise"); put("version", "1.0.0") }))
        )
        corruptions.forEachIndexed { index, corrupted ->
            val tampered = JsonObject(wrapper + ("evaluation" to corrupted))
            SqliteProgressRepository(store).append(raw.copy(id = uuid(), entityId = uuid(), logicalTime = 4L + index,
                payload = JsonObject(raw.payload + ("evaluation_ref" to JsonPrimitive(tampered.toString())))))
        }
        s = service.calculate(now).plan.evidence.values.single().first()
        assertEquals(4, s.pending)
        assertFalse(s.ready)
    }

    @Test fun pendingHumanTaskDoesNotBlockJourneyOrCountAsTransfer() = fixture { _, repo, store, journey, lesson ->
        start(journey, lesson)
        val practice = stamp(2)
        journey.submit(lesson, "practice", "kaixo", ResponseOrigin.USER, practice, "b17:independent")
        journey.completeStep(lesson, "practice", practice.entityId, stamp(3))
        val human = stamp(4)
        assertEquals("needs_review", journey.submit(lesson, "production", "kaixo", ResponseOrigin.USER, human, "b17:independent").outcome.wire)
        journey.completeStep(lesson, "production", human.entityId, stamp(5))
        assertEquals("review", journey.state(lesson).nextStep?.id)
        val report = AdaptivePlanService(repo, SqliteProgressRepository(store)).calculate(now).plan.evidence.values.single().first()
        assertEquals(1, report.accepted); assertEquals(0, report.rejected); assertEquals(1, report.pending); assertFalse(report.ready)
    }

    @Test fun planningMetadataIsHashBoundAndAbsentMetadataDoesNotDisablePractice() = fixture { root, repo, _, _, _ ->
        assertTrue(DirectoryContentRepository(File(root, "fixture-catalog")).lessons().isEmpty())
        val source = File(root, "fixture-source")
        val unit = File(source, "unit.json")
        unit.appendText(" ")
        assertEquals(AdmissionStatus.REJECTED, repo.inspect(source).status)
        val other = File(root, "legacy").apply { mkdirs() }
        val legacy = UiSmokeFixture.repository(other, true, planning = false)
        Store(File(root, "legacy-profile")).use { store ->
            val lesson = legacy.lessons().single()
            val journey = LessonJourney(legacy, SqliteProgressRepository(store))
            start(journey, lesson)
            journey.submit(lesson, "practice", "kaixo", ResponseOrigin.USER, stamp(2), "b17:independent")
            val plan = AdaptivePlanService(legacy, SqliteProgressRepository(store)).calculate(now).plan
            assertEquals(1, plan.choices.size)
            assertTrue(plan.choices.single().reason.contains("Evidencia insuficiente"))
            val report = plan.evidence.values.single().first()
            assertEquals(1, report.accepted); assertEquals(0, report.pending)
            assertEquals(0, report.occasions); assertNull(report.weightedAccuracy); assertFalse(report.ready)
        }
    }

    @Test fun backupRoundtripRebuildsIdenticalPlanWithoutCatalogAndDoesNotInventAdmission() = fixture { root, repo, store, journey, lesson ->
        start(journey, lesson)
        journey.submit(lesson, "practice", "kaixo", ResponseOrigin.USER, stamp(2), "b17:independent")
        val source = AdaptivePlanService(repo, SqliteProgressRepository(store)).calculate(now).plan
        val zip = File(root, "b17.zip")
        ProductBackup.export(store, zip)
        val target = File(root, "restored")
        Store(target).use { dest ->
            Backup.restore(dest, Backup.preview(zip)); Backup.restore(dest, Backup.preview(zip))
            assertEquals(SqliteProgressRepository(store).events(), SqliteProgressRepository(dest).events())
            val unavailable = DirectoryContentRepository(File(root, "empty-catalog"))
            assertTrue(AdaptivePlanService(unavailable, SqliteProgressRepository(dest)).calculate(now).plan.choices.isEmpty())
            assertEquals(source, AdaptivePlanService(repo, SqliteProgressRepository(dest)).calculate(now).plan)
        }
        Store(target).use { reopened -> assertEquals(source, AdaptivePlanService(repo, SqliteProgressRepository(reopened)).calculate(now).plan) }
    }

    @Test fun pendingNearDayBoundaryDoesNotManufactureSeparatedSuccesses() {
        val events = listOf(e("anchor", 3, "needs_review", "pending", confirmed = false),
            e("late", 3).copy(at = now.minusSeconds(3 * 86400 - 23 * 3600)), e("second", 2), passing().last())
        assertFalse(ready(events))
    }

    @Test fun newConfirmedFailureCannotBeHiddenBehindOldPassingOccasions() {
        assertFalse(ready(passing() + e("latest-failure", 0, "rejected", task = "known")))
        assertTrue(project(passing() + e("latest-failure", 0, "rejected")).choices.first().reason.startsWith("Reforzar:"))
    }

    @Test fun sameInstantUsesLogicalOrderForRepeatsAndChangingEvidenceChangesActivity() {
        val failure = e("z", 2, "rejected").copy(logicalTime = 1)
        val retry = e("a", 2).copy(logicalTime = 2)
        assertEquals(0.0, project(listOf(retry, failure)).evidence.getValue(activity.id).single().weightedAccuracy)
        val unrelated = next.copy(prerequisites = emptySet())
        assertEquals(activity.id, AdaptivePlanner.calculate(listOf(activity, unrelated), emptyList(), now).choices.first().activityId)
        assertEquals(unrelated.id, AdaptivePlanner.calculate(listOf(activity, unrelated), listOf(e("good", 0)), now).choices.first().activityId)
    }

    @Test fun metadataParserRejectsUnknownVersionDuplicateTasksAndMissingSteps() {
        val step = LessonStep("practice", LessonPhase.PRACTICE, "Test", null, eu.euskera.prototype.evaluation.ContentRef("test.exercise", "1.0.0"))
        val task = """{"step_id":"practice","task_id":"test","context_id":"context","transfer":false}"""
        fun body(version: String = "1.0.0", tasks: String = task) = Json.parseToJsonElement("""{"planning":{"version":"$version","prerequisites":[],"tasks":[$tasks]}}""").jsonObject
        assertEquals(1, parsePlanning(body(), listOf(step))!!.tasks.size)
        assertFails { parsePlanning(body(version = "2.0.0"), listOf(step)) }
        assertFails { parsePlanning(body(tasks = "$task,$task"), listOf(step)) }
        assertFails { parsePlanning(body(), emptyList()) }
        assertNull(parsePlanning(buildJsonObject {}, listOf(step)))
    }

    @Test fun missingMappingKeepsEvaluationOutcomesButCannotEstablishMastery() {
        val report = project(passing().map { it.copy(mapped = false) }).evidence.getValue(activity.id).single()
        assertEquals(3, report.accepted); assertEquals(0, report.pending); assertEquals(0, report.occasions)
        assertNull(report.weightedAccuracy); assertFalse(report.ready)
        assertTrue(project(passing().map { it.copy(mapped = false) }).choices.first().reason.contains("metadatos"))
    }
}
