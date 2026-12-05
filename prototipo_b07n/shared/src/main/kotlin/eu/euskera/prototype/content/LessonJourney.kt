package eu.euskera.prototype.content

import eu.euskera.prototype.*
import eu.euskera.prototype.evaluation.*
import kotlinx.serialization.json.*

/** Host-created stable metadata. Retry with the SAME IDs/time; no hidden clock or random IDs. */
data class EventStamp(val eventId: String, val entityId: String, val deviceId: String, val logicalTime: Long,
    val recordedAt: String, val occurredAt: String?)
data class JourneyProgress(val completedStepIds: List<String>, val nextStep: LessonStep?, val submitted: Boolean)

/** Domain orchestration. Completion means submitted/viewed, never competence or A1 accreditation.
 * Checkpoints use a B12 event kind; B10 preserves them opaquely in pendingEvents. B12 replays
 * them separately without changing SQLite 2, the B10 event envelope or projection 1.
 */
class LessonJourney(private val content: ContentRepository, private val progress: ProgressRepository) {
    private fun fresh(lesson: Lesson) = content.open(lesson.packageRef, lesson.unit).also {
        require(it.manifestSha256 == lesson.manifestSha256) { "LESSON_CHANGED" }
    }
    private fun context(lesson: Lesson, step: LessonStep): JsonObject = buildJsonObject {
        put("package_id", lesson.packageRef.id); put("package_version", lesson.packageRef.version)
        put("manifest_sha256", lesson.manifestSha256); put("unit_id", lesson.unit.id); put("unit_version", lesson.unit.version)
        put("step_id", step.id)
    }
    private fun event(stamp: EventStamp, kind: String, payload: JsonObject) = LearningEvent(stamp.eventId, stamp.entityId,
        stamp.deviceId, stamp.logicalTime, stamp.recordedAt, stamp.occurredAt, kind, payload)
    private val order = compareBy<LearningEvent>({ it.logicalTime }, { it.deviceId }, { it.id })

    private fun matchingAttempt(events: List<LearningEvent>, attemptId: String, lesson: Lesson, step: LessonStep): LearningEvent? =
        events.sortedWith(order).firstOrNull { it.entityId == attemptId && it.kind == "attempt_recorded" && it.schemaVersion == 1 }?.takeIf { e ->
            runCatching {
                val p = e.payload
                require(p.text("exercise_id") == step.exercise!!.id && p.text("exercise_version") == step.exercise.version)
                val trace = strictJson(p.text("evaluation_ref")).jsonObject
                trace.fields("trace_version", "lesson_context", "evaluation")
                require(trace.text("trace_version") == "b12-lesson-attempt-1.0.0" && trace["lesson_context"] == context(lesson, step))
            }.isSuccess
        }

    fun state(lesson: Lesson): JourneyProgress {
        val current = fresh(lesson)
        val events = progress.events().sortedWith(order)
        val done = mutableListOf<String>()
        events.filter { it.kind == "lesson_step_completed" && it.schemaVersion == 1 }.forEach { e ->
            val next = current.steps.getOrNull(done.size) ?: return@forEach
            val valid = runCatching {
                val p = e.payload; p.fields("body_version", "lesson_context", "attempt_id")
                require(p.text("body_version") == "1.0.0" && p["lesson_context"] == context(current, next))
                if (next.exercise == null) require(p["attempt_id"] == JsonNull) else {
                    val attempt = matchingAttempt(events, p.text("attempt_id"), current, next) ?: error("MISSING_ATTEMPT")
                    require(order.compare(attempt, e) < 0) { "CHECKPOINT_BEFORE_ATTEMPT" }
                }
            }.isSuccess
            if (valid) done.add(next.id)
        }
        return JourneyProgress(done, current.steps.getOrNull(done.size), done.size == current.steps.size)
    }

    fun submit(lesson: Lesson, stepId: String, original: String?, origin: ResponseOrigin, stamp: EventStamp, assistance: String? = null): EvaluationResult {
        require(assistance == null || assistance in setOf("b17:independent", "b17:assisted"))
        val current = fresh(lesson)
        val step = current.steps.single { it.id == stepId }
        // Allows a second attempt at a visited task, but cannot skip unseen phases.
        val position = state(current).completedStepIds.size
        require(current.steps.indexOf(step) <= position && step.exercise != null) { "STEP_NOT_AVAILABLE" }
        val result = content.evaluate(current, step.exercise, original, origin)
        val trace = buildJsonObject {
            put("trace_version", "b12-lesson-attempt-1.0.0"); put("lesson_context", context(current, step))
            put("evaluation", strictJson(result.traceJson))
        }
        val payload = JsonObject(result.toAttemptPayload() + ("evaluation_ref" to JsonPrimitive(canonicalJson(trace))) +
            ("assistance" to (assistance?.let(::JsonPrimitive) ?: JsonNull)))
        // If append fails, nothing is acknowledged: caller retains original and stamp for retry.
        progress.append(event(stamp, "attempt_recorded", payload))
        return result
    }

    fun completeStep(lesson: Lesson, stepId: String, attemptId: String?, stamp: EventStamp): Boolean {
        val current = fresh(lesson)
        val step = current.steps.single { it.id == stepId }
        val payload = buildJsonObject {
            put("body_version", "1.0.0"); put("lesson_context", context(current, step)); put("attempt_id", attemptId?.let(::JsonPrimitive) ?: JsonNull)
        }
        val checkpoint = event(stamp, "lesson_step_completed", payload)
        val existing = progress.events().singleOrNull { it.id == stamp.eventId }
        if (existing != null) { require(existing == checkpoint) { "CHECKPOINT_CONFLICT" }; return progress.append(checkpoint) }
        require(state(current).nextStep?.id == stepId) { "STEP_OUT_OF_ORDER" }
        if (step.exercise != null) {
            val attempt = matchingAttempt(progress.events(), requireNotNull(attemptId), current, step) ?: error("ATTEMPT_OUTSIDE_STEP")
            require(order.compare(attempt, checkpoint) < 0) { "CHECKPOINT_BEFORE_ATTEMPT" }
        } else require(attemptId == null)
        return progress.append(checkpoint)
    }
}
