package eu.euskera.prototype

import eu.euskera.prototype.content.*
import eu.euskera.prototype.evaluation.DeterministicEvaluator
import kotlinx.serialization.json.*
import java.time.Instant

data class AvailablePlan(val plan: AdaptivePlan, val lessons: Map<String, Lesson>, val observations: List<PlanEvidence> = emptyList())

/** Adapter only: renew content admission, join B12 context to B10 history, verify B11 trace.
 * Unknown help in historical attempts stays unknown. No retroactive reinterpretation or writes.
 */
class AdaptivePlanService(private val content: ContentRepository, private val progress: ProgressRepository,
    private val assessment: AssessmentService? = null) {
    companion object {
        fun key(lesson: Lesson) = "${lesson.packageRef.id}@${lesson.packageRef.version}/${lesson.manifestSha256}/unit/${lesson.unit.id}@${lesson.unit.version}"
    }
    fun calculate(at: Instant, dueCards: Int = 0, focus: String? = null, history: List<LearningEvent>? = null): AvailablePlan {
        val lessons = content.lessons().associateBy(::key).toSortedMap()
        val activities = lessons.map { (id, l) -> PlanActivity(id, l.titleEs, l.skillsByStep.values.flatten().toSet(),
            l.planning?.prerequisites?.map { ref -> key(l.copy(unit = ref)) }?.toSet() ?: emptySet(), l.planning != null) }
        val events = history ?: progress.events()
        val state = LearningReplay.rebuild(events)
        val byEvent = events.associateBy { it.id }
        val evidence = state.attempts.mapNotNull { attempt -> runCatching {
            val event = byEvent.getValue(attempt.eventId)
            val wrapper = strictJson(event.payload.string("evaluation_ref")).jsonObject
            require(wrapper.keys == setOf("trace_version", "lesson_context", "evaluation") && wrapper.string("trace_version") == "b12-lesson-attempt-1.0.0")
            val context = wrapper.getValue("lesson_context").jsonObject
            require(context.keys == setOf("package_id", "package_version", "manifest_sha256", "unit_id", "unit_version", "step_id"))
            val lesson = lessons.values.single { l -> context.string("package_id") == l.packageRef.id && context.string("package_version") == l.packageRef.version &&
                context.string("manifest_sha256") == l.manifestSha256 && context.string("unit_id") == l.unit.id && context.string("unit_version") == l.unit.version }
            val step = lesson.steps.single { it.id == context.string("step_id") && it.exercise?.id == attempt.exerciseId && it.exercise?.version == attempt.exerciseVersion }
            val task = lesson.planning?.tasks?.singleOrNull { it.stepId == step.id }
            val exercise = content.exercise(lesson, requireNotNull(step.exercise))
            val trace = wrapper.getValue("evaluation").jsonObject
            val trusted = runCatching {
                require(!exercise.humanReview && attempt.issues.isEmpty())
                require(event.payload.string("evaluation_origin") == "rule")
                require(trace.string("trace_version") == "1.0.0" && trace.string("engine_id") == "deterministic-evaluator" && trace.string("engine_version") == DeterministicEvaluator.ENGINE_VERSION)
                require(trace.string("definition_sha256") == DeterministicEvaluator.fingerprint(exercise.content))
                require(trace.string("outcome") == attempt.outcome && trace.getValue("evidence") != JsonNull)
                require(trace.string("applied_rule_id") == DeterministicEvaluator.RULE_ID && trace.string("applied_rule_version") == DeterministicEvaluator.RULE_VERSION)
                val evidence = trace.getValue("evidence").jsonObject
                require(evidence.keys == setOf("definition_sha256", "admission_ref", "reviewer_id", "competence_ref", "review_ref"))
                require(evidence.string("definition_sha256") == trace.string("definition_sha256"))
                require(evidence.string("admission_ref") == "b12:consult:practice:${lesson.packageRef.id}:${lesson.packageRef.version}:${lesson.manifestSha256}")
                require(listOf("reviewer_id", "competence_ref", "review_ref").all { evidence.string(it).isNotBlank() })
                require(trace.getValue("exercise") == buildJsonObject { put("id", step.exercise.id); put("version", step.exercise.version) })
                require(trace.string("reason") == if (attempt.outcome == "accepted") "declared_answer_match" else "closed_set_non_match")
                if (attempt.outcome == "rejected") require(exercise.content.closedAnswerSet)
            }.isSuccess && attempt.outcome in setOf("accepted", "rejected")
            PlanEvidence(event.entityId, key(lesson), task?.taskId ?: step.exercise.id, task?.contextId ?: "unknown",
                lesson.skillsByStep[step.id] ?: emptySet(), Instant.parse(requireNotNull(event.occurredAt)), attempt.outcome,
                event.payload["assistance"] == JsonPrimitive("b17:independent"), task?.transfer == true, trusted,
                event.logicalTime, event.deviceId, event.id, mapped = task != null)
        }.getOrNull() }
        val withdrawn = ProgressPanelEvents.retracted(events.distinctBy { it.id }, at)
        val effective = evidence.map { if (it.eventId in withdrawn) it.copy(outcome = "needs_review", confirmed = false, retracted = true) else it }
        val plan = AdaptivePlanner.calculate(activities, effective, at, dueCards, focus)
        // Reserved measurement stays separate from practice occasions, prerequisites and FSRS.
        // No validated level policy exists: report admissible coverage without inferring a level.
        val report = runCatching { assessment?.report(at, events) }.getOrNull()
        return AvailablePlan(if (report == null) plan else plan.copy(levelMessage = report.planMessage()), lessons, effective)
    }
}
