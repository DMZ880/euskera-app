package eu.euskera.prototype

import java.time.Instant
import java.util.UUID
import kotlinx.serialization.json.*

/** Local learning contract, independent of Compose, network and inference engines. */
data class LearningEvent(
    val id: String,
    val entityId: String,
    val deviceId: String,
    val logicalTime: Long,
    val recordedAt: String,
    val occurredAt: String?,
    val kind: String,
    val payload: JsonObject,
    val schemaVersion: Int = 1,
    val profileId: String = PROFILE
) {
    fun json() = obj(
        "id" to str(id), "entity_id" to str(entityId), "device_id" to str(deviceId),
        "logical_time" to JsonPrimitive(logicalTime), "recorded_at" to str(recordedAt),
        "occurred_at" to (occurredAt?.let(::str) ?: JsonNull), "kind" to str(kind),
        "payload" to payload, "schema_version" to JsonPrimitive(schemaVersion), "profile_id" to str(profileId)
    )

    fun validateEnvelope() {
        listOf(id, entityId, deviceId, profileId).forEach { require(UUID.fromString(it).toString() == it) { "UUID inválido" } }
        require(profileId == PROFILE) { "Perfil no soportado" }
        require(logicalTime >= 0 && schemaVersion > 0)
        fun utc(value: String) { require(Instant.parse(value).toString() == value) { "UTC canónico requerido" } }
        utc(recordedAt); occurredAt?.let(::utc)
        require(kind.matches(Regex("[a-z][a-z0-9_]{0,63}")))
        val body = canonicalJson(json())
        require(body.toByteArray(Charsets.UTF_8).size <= 64 * 1024) { "Evento mayor de 64 KiB" }
        strictJson(body) // Same depth/collection limits at write and read boundaries.
    }

    companion object {
        fun parse(j: JsonObject): LearningEvent {
            require(j.keys == setOf("id", "entity_id", "device_id", "logical_time", "recorded_at", "occurred_at", "kind", "payload", "schema_version", "profile_id"))
            return LearningEvent(j.string("id"), j.string("entity_id"), j.string("device_id"),
                j.getValue("logical_time").jsonPrimitive.also { require(!it.isString) }.long,
                j.string("recorded_at"), j["occurred_at"].let { if (it == JsonNull) null else j.string("occurred_at") },
                j.string("kind"), j.getValue("payload").jsonObject, j.number("schema_version"), j.string("profile_id")
            ).also { it.validateEnvelope() }
        }
    }
}

/** Key order is not event content. Strings (including decomposed Unicode) stay exact. */
fun canonicalJson(value: JsonElement): String {
    fun sorted(element: JsonElement): JsonElement = when (element) {
        is JsonObject -> JsonObject(element.toSortedMap().mapValues { sorted(it.value) })
        is JsonArray -> JsonArray(element.map(::sorted))
        else -> element
    }
    return sorted(value).toString()
}

data class AttemptRecord(
    val id: String, val eventId: String, val exerciseId: String?, val exerciseVersion: String?,
    val original: String?, val responseOrigin: String?, val outcome: String, val issues: List<String>
) {
    fun json() = obj("id" to str(id), "event_id" to str(eventId),
        "exercise_id" to (exerciseId?.let(::str) ?: JsonNull), "exercise_version" to (exerciseVersion?.let(::str) ?: JsonNull),
        "original" to (original?.let(::str) ?: JsonNull), "response_origin" to (responseOrigin?.let(::str) ?: JsonNull),
        "outcome" to str(outcome), "issues" to JsonArray(issues.map(::str)))
}

data class ReviewRecord(
    val id: String, val eventId: String, val cardId: String?, val attemptId: String?,
    val grade: Int?, val algorithmVersion: String?, val parametersVersion: String?, val issues: List<String>
) {
    fun json() = obj("id" to str(id), "event_id" to str(eventId), "card_id" to (cardId?.let(::str) ?: JsonNull),
        "attempt_id" to (attemptId?.let(::str) ?: JsonNull), "grade" to (grade?.let(::JsonPrimitive) ?: JsonNull),
        "algorithm_version" to (algorithmVersion?.let(::str) ?: JsonNull),
        "parameters_version" to (parametersVersion?.let(::str) ?: JsonNull), "issues" to JsonArray(issues.map(::str)))
}

data class LearningState(val attempts: List<AttemptRecord>, val reviews: List<ReviewRecord>, val pendingEvents: List<String>) {
    fun json() = obj("projection_version" to JsonPrimitive(1), "attempts" to JsonArray(attempts.map { it.json() }),
        "reviews" to JsonArray(reviews.map { it.json() }), "pending_events" to JsonArray(pendingEvents.map(::str)))
}

object LearningReplay {
    private val order = compareBy<LearningEvent>({ it.logicalTime }, { it.deviceId }, { it.id })
    private fun JsonObject.text(key: String) = (get(key) as? JsonPrimitive)?.takeIf { it.isString }?.content
    private fun JsonObject.nonblank(key: String) = text(key)?.takeIf { it.isNotBlank() }
    private fun validId(value: String?) = value?.takeIf { runCatching { UUID.fromString(it).toString() == it }.getOrDefault(false) }

    /** No clock, random IDs, catalog, AI or scheduler calls: all evidence is in the events. */
    fun rebuild(events: List<LearningEvent>): LearningState {
        events.forEach { it.validateEnvelope() }
        val unique = events.groupBy { it.id }.values.map { group ->
            require(group.map { canonicalJson(it.json()) }.distinct().size == 1) { "Conflicto de UUID" }
            group.first()
        }.sortedWith(order)
        val attempts = linkedMapOf<String, AttemptRecord>()
        val reviews = linkedMapOf<String, ReviewRecord>()
        val pending = mutableListOf<String>()
        unique.forEach { e ->
            if (e.schemaVersion != 1 || e.kind !in setOf("attempt_recorded", "review_recorded")) { pending.add(e.id); return@forEach }
            if (e.kind == "attempt_recorded") {
                if (e.entityId in attempts) { pending.add(e.id); return@forEach }
                val p = e.payload
                val issues = mutableListOf<String>()
                val exercise = p.nonblank("exercise_id"); val version = p.nonblank("exercise_version")
                val original = p.text("response_original"); val responseOrigin = p.text("response_origin")
                val requested = p.text("outcome")
                if (exercise == null || version == null) issues.add("missing_exercise_reference")
                if (original.isNullOrBlank()) issues.add("incomplete_response")
                if (e.occurredAt == null) issues.add("unknown_occurrence_time")
                if (responseOrigin !in setOf("user", "human_confirmed", "asr", "ai", "unknown")) issues.add("unknown_response_origin")
                if (requested !in setOf("accepted", "rejected", "needs_review")) issues.add("unknown_outcome")
                val confirmed = p.text("evaluation_origin") in setOf("human", "rule") && p.nonblank("evaluation_ref") != null &&
                    responseOrigin in setOf("user", "human_confirmed")
                if (requested in setOf("accepted", "rejected") && !confirmed) issues.add("unconfirmed_evaluation")
                if (p.keys.any { it !in setOf("exercise_id", "exercise_version", "response_original", "response_origin", "outcome", "evaluation_origin", "evaluation_ref", "assistance", "duration_active_ms") }) issues.add("unknown_fields")
                val duration = p["duration_active_ms"]
                if (duration != null && duration != JsonNull && ((duration as? JsonPrimitive)?.takeIf { !it.isString }?.longOrNull?.let { it >= 0 } != true)) issues.add("invalid_duration")
                if (p["assistance"] != null && p["assistance"] != JsonNull && p.text("assistance") == null) issues.add("invalid_assistance")
                val outcome = if (issues.isEmpty() && confirmed && requested in setOf("accepted", "rejected")) requested!! else "needs_review"
                attempts[e.entityId] = AttemptRecord(e.entityId, e.id, exercise, version, original, responseOrigin, outcome, issues)
            }
        }
        // Resolve attempt links after collecting attempts; input arrival order cannot lose a relation.
        unique.filter { it.schemaVersion == 1 && it.kind == "review_recorded" }.forEach { e ->
            if (e.entityId in reviews) { pending.add(e.id); return@forEach }
            val p = e.payload; val issues = mutableListOf<String>()
            val card = validId(p.text("card_id")); val attempt = validId(p.text("attempt_id"))
            val grade = (p["grade"] as? JsonPrimitive)?.takeIf { !it.isString }?.intOrNull?.takeIf { it in 1..4 }
            val algorithm = p.nonblank("algorithm_version"); val parameters = p.nonblank("parameters_version")
            if (card == null) issues.add("missing_card_reference")
            if (p["attempt_id"] != null && p["attempt_id"] != JsonNull && attempt == null) issues.add("invalid_attempt_reference")
            if (attempt != null && attempt !in attempts) issues.add("missing_attempt")
            if (grade == null) issues.add("invalid_grade")
            if (algorithm == null || parameters == null) issues.add("missing_algorithm_metadata")
            if (e.occurredAt == null) issues.add("unknown_occurrence_time")
            if (p.text("grade_origin") != "user") issues.add("unconfirmed_grade")
            if (p.keys.any { it !in setOf("card_id", "attempt_id", "grade", "grade_origin", "algorithm_version", "parameters_version", "replay_version") }) issues.add("unknown_fields")
            if (p["replay_version"] != null && p["replay_version"] != str("b26-1")) issues.add("unknown_replay_version")
            reviews[e.entityId] = ReviewRecord(e.entityId, e.id, card, attempt, grade, algorithm, parameters, issues)
        }
        return LearningState(attempts.values.toList(), reviews.values.toList(), pending.distinct().sorted())
    }
}

interface ProgressRepository {
    /** False is an identical retry. Envelope errors and conflicting IDs throw; nothing is acknowledged. */
    fun append(event: LearningEvent): Boolean
    fun events(): List<LearningEvent>
    fun state(): LearningState
    fun rebuild(): LearningState
}
