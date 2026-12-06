package eu.euskera.prototype

import eu.euskera.prototype.content.*
import eu.euskera.prototype.evaluation.*
import kotlinx.serialization.json.*
import java.time.Instant
import java.util.UUID

enum class ErrorStatus { UNCONFIRMED, CONFIRMED, RETRACTED }
data class ErrorObservation(val id: String, val attemptEventId: String, val status: ErrorStatus,
    val confirmedBy: String? = null, val memory: MemoryState? = null, val reviews: Int = 0,
    val taxonomy: String = "izan.person.singular.identification")
data class ErrorSupport(val fragment: String, val correction: String, val reason: String, val sources: List<String>,
    val reviewPrompt: String)

/** Versioned, minimal references in the existing opaque B10 log. No transcript/audio duplication.
 * Local confirmation is a study choice, never professional review. Retraction is terminal.
 */
object ErrorObservationEvents {
    const val VERSION = "b24-1"
    const val RULE = "b20-gap-ni-person-1"
    val kinds = setOf("error_observed", "error_status_changed", "error_review_recorded")
    fun identity(attempt: String): String = UUID.nameUUIDFromBytes(("$VERSION:$RULE:$attempt").toByteArray(Charsets.UTF_8)).toString()
    fun validate(e: LearningEvent) {
        require(e.kind in kinds && e.schemaVersion == 1 && e.occurredAt != null)
        val p = e.payload
        require(p.string("version") == VERSION)
        when (e.kind) {
            "error_observed" -> {
                require(p.keys == setOf("version", "attempt_event_id", "rule_id"))
                val target = p.string("attempt_event_id")
                require(UUID.fromString(target).toString() == target && p.string("rule_id") == RULE && e.entityId == identity(target))
            }
            "error_status_changed" -> {
                require(p.keys == setOf("version", "status", "confirmed_by"))
                require(p.string("status") in setOf("confirmed", "retracted") && p.string("confirmed_by") == "local_user")
            }
            else -> {
                require(p.keys == setOf("version", "grade", "algorithm_version", "parameters_version"))
                require(p.number("grade") in 1..4 && p.string("algorithm_version") == ReviewConfiguration.algorithm &&
                    p.string("parameters_version") == ReviewConfiguration.json)
            }
        }
    }
    fun rebuild(events: List<LearningEvent>, at: Instant = Instant.MAX): List<ErrorObservation> {
        LearningReplay.rebuild(events) // Validate envelopes and conflicting event UUIDs before deduplication.
        val result = linkedMapOf<String, ErrorObservation>()
        val attempts = events.filter { it.kind == "attempt_recorded" }.associateBy { it.id }
        events.distinctBy { it.id }.filter { it.kind in kinds && runCatching { validate(it); Instant.parse(it.occurredAt) <= at }.getOrDefault(false) }
            .sortedWith(compareBy({ Instant.parse(it.occurredAt) }, { it.logicalTime }, { it.deviceId }, { it.id })).forEach { e ->
                val old = result[e.entityId]
                when (e.kind) {
                    "error_observed" -> {
                        val attempt = attempts[e.payload.string("attempt_event_id")]
                        if (old == null && attempt?.occurredAt != null && Instant.parse(attempt.occurredAt) <= Instant.parse(e.occurredAt))
                            result[e.entityId] = ErrorObservation(e.entityId, attempt.id, ErrorStatus.UNCONFIRMED)
                    }
                    "error_status_changed" -> if (old != null && old.status != ErrorStatus.RETRACTED) {
                        val status = if (e.payload.string("status") == "confirmed") ErrorStatus.CONFIRMED else ErrorStatus.RETRACTED
                        result[e.entityId] = old.copy(status = status, confirmedBy = if (status == ErrorStatus.CONFIRMED) "local_user" else old.confirmedBy)
                    }
                    "error_review_recorded" -> if (old?.status == ErrorStatus.CONFIRMED) {
                        result[e.entityId] = old.copy(memory = Fsrs5().review(old.memory, e.payload.number("grade"), Instant.parse(e.occurredAt)), reviews = old.reviews + 1)
                    }
                }
            }
        return result.values.toList()
    }
    fun retractedAttempts(events: List<LearningEvent>, at: Instant): Set<String> =
        if (events.none { it.kind in kinds }) emptySet() else rebuild(events, at)
            .filter { it.status == ErrorStatus.RETRACTED && it.confirmedBy != null }.map { it.attemptEventId }.toSet()
}

/** Deliberately narrow documentary binding, not a general mismatch-to-error conversion.
 * Revalidate the exact historical B12 trace and current B20 admission at proposal/confirmation/review.
 */
class ErrorObservationService(private val content: ContentRepository, private val progress: ProgressRepository) {
    fun observations(at: Instant = Instant.MAX) = ErrorObservationEvents.rebuild(progress.events(), at)
    fun support(attemptEventId: String): ErrorSupport? = runCatching {
        val events = progress.events()
        val e = events.single { it.id == attemptEventId && it.kind == "attempt_recorded" && it.schemaVersion == 1 }
        require(e.occurredAt != null)
        val record = LearningReplay.rebuild(events).attempts.single { it.eventId == e.id }
        require(record.issues.isEmpty() && record.responseOrigin == "user" && record.outcome == "rejected")
        require(record.exerciseId == "b20.personal.identity.gap-ni" && record.exerciseVersion == "1.0.0")
        // Only this exact documented negative. Other persons/tasks, style and ordering are out of scope.
        require(record.original == "[\"zara\"]")
        val lesson = content.lessons().single { GuidedConsultation.supports(it) }
        require(content.sourcePracticeNotice(lesson) != null)
        val step = lesson.steps.single { it.exercise?.id == record.exerciseId }
        val trace = strictJson(e.payload.string("evaluation_ref")).jsonObject
        require(trace.keys == setOf("trace_version", "lesson_context", "evaluation") && trace.string("trace_version") == "b12-lesson-attempt-1.0.0")
        val context = obj("package_id" to str(lesson.packageRef.id), "package_version" to str(lesson.packageRef.version),
            "manifest_sha256" to str(lesson.manifestSha256), "unit_id" to str(lesson.unit.id), "unit_version" to str(lesson.unit.version), "step_id" to str(step.id))
        require(trace["lesson_context"] == context)
        val current = content.evaluate(lesson, step.exercise!!, record.original, ResponseOrigin.USER)
        require(current.outcome == EvaluationOutcome.REJECTED && trace["evaluation"] == strictJson(current.traceJson))
        require(DeterministicEvaluator.fingerprint(content.exercise(lesson, step.exercise).content) == "1c2dc88c67e50d883f58a07c4b0f7d0697bf6c256a26e964cbc98ff301a52a79")
        val explanation = requireNotNull(content.correctionExplanation(lesson, step.exercise))
        val sources = GuidedConsultation.select("izan").also { require(it.status == SupportStatus.SUPPORTED) }.sources
        require(explanation.references == sources.map { it.url })
        ErrorSupport("Ni Oier zara. (hueco: zara)", "Ni Oier naiz. (hueco: naiz)", explanation.textEs,
            sources.map { "${it.title} · ${it.locator}\n${it.url}" }, "Ni Oier ___")
    }.getOrNull()

    fun candidates(at: Instant = Instant.MAX): List<String> {
        val events = progress.events()
        val withdrawn = ProgressPanelEvents.retracted(events, at)
        return events.filter { it.kind == "attempt_recorded" && it.id !in withdrawn && it.occurredAt != null &&
            Instant.parse(it.occurredAt) <= at && support(it.id) != null }.map { it.id }
    }
    private fun append(id: String, kind: String, payload: JsonObject, stamp: EventStamp): Boolean {
        val e = LearningEvent(stamp.eventId, id, stamp.deviceId, stamp.logicalTime, stamp.recordedAt, stamp.occurredAt, kind, payload)
        e.validateEnvelope(); ErrorObservationEvents.validate(e)
        return progress.append(e)
    }
    fun propose(attempt: String, stamp: EventStamp): String {
        val id = ErrorObservationEvents.identity(attempt)
        if (observations().any { it.id == id }) return id
        require(attempt in candidates(Instant.parse(stamp.occurredAt))) { "ERROR_WITHOUT_SUPPORT" }
        require(Instant.parse(stamp.occurredAt) >= Instant.parse(progress.events().single { it.id == attempt }.occurredAt))
        append(id, "error_observed", obj("version" to str(ErrorObservationEvents.VERSION), "attempt_event_id" to str(attempt), "rule_id" to str(ErrorObservationEvents.RULE)), stamp)
        return id
    }
    fun change(id: String, status: ErrorStatus, stamp: EventStamp) {
        require(status != ErrorStatus.UNCONFIRMED)
        val old = observations().single { it.id == id }
        if (old.status == status) return
        require(old.status != ErrorStatus.RETRACTED) { "ERROR_RETRACTION_TERMINAL" }
        chronological(id, stamp)
        if (status == ErrorStatus.CONFIRMED) require(old.attemptEventId in candidates(Instant.parse(stamp.occurredAt))) { "ERROR_WITHOUT_SUPPORT" }
        append(id, "error_status_changed", obj("version" to str(ErrorObservationEvents.VERSION),
            "status" to str(if (status == ErrorStatus.CONFIRMED) "confirmed" else "retracted"), "confirmed_by" to str("local_user")), stamp)
    }
    private fun chronological(id: String, stamp: EventStamp) {
        require(stamp.occurredAt != null)
        val last = progress.events().filter { it.entityId == id }.maxOf { Instant.parse(it.occurredAt) }
        require(Instant.parse(stamp.occurredAt) >= last) { "ERROR_ACTION_BEFORE_HISTORY" }
    }
    fun active(at: Instant): List<ErrorObservation> {
        val candidates = candidates(at).toSet()
        return observations(at).filter { it.status == ErrorStatus.CONFIRMED && it.attemptEventId in candidates }
    }
    fun rate(id: String, grade: Int, stamp: EventStamp): Boolean {
        val payload = obj("version" to str(ErrorObservationEvents.VERSION), "grade" to JsonPrimitive(grade),
            "algorithm_version" to str(ReviewConfiguration.algorithm), "parameters_version" to str(ReviewConfiguration.json))
        // A retry of a successful event is a no-op even if its item is no longer due.
        if (progress.events().any { it.id == stamp.eventId }) return append(id, "error_review_recorded", payload, stamp)
        chronological(id, stamp)
        val old = active(Instant.parse(stamp.occurredAt)).single { it.id == id }
        require(old.memory == null || old.memory.due <= Instant.parse(stamp.occurredAt)) { "ERROR_REVIEW_NOT_DUE" }
        return append(id, "error_review_recorded", payload, stamp)
    }
}
