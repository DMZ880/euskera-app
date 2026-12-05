package eu.euskera.prototype

import eu.euskera.prototype.content.*
import eu.euskera.prototype.evaluation.*
import kotlinx.serialization.json.*
import java.time.Duration
import java.time.Instant

/** Learner view contains the current prompt/response controls only. Never solutions or rubrics. */
data class AssessmentQuestion(val sessionId: String, val prompt: String, val skill: String,
    val shape: ResponseShape, val tokens: Map<String, String>, val position: Int, val total: Int)
data class AssessmentSkillReport(val skill: String, val samples: Int, val accepted: Int, val rejected: Int,
    val pending: Int, val freshIndependent: Int, val lastAt: Instant?)
data class AssessmentReport(val at: Instant, val skills: List<AssessmentSkillReport>) {
    fun planMessage(): String {
        val samples = skills.sumOf { it.freshIndependent }
        return "Evaluación reservada: $samples muestras nuevas, independientes, confirmadas y actuales. " +
            skills.joinToString("; ") { "${ASSESSMENT_SKILL_LABELS.getValue(it.skill)}: ${it.freshIndependent}" } + ". " +
            "Cobertura limitada a las destrezas indicadas; sin nivel asignado. Conserva la práctica recomendada."
    }
}

/** Allowlisted B18 event profile, stored in the existing B10 append-only log. No answers,
 * prompts, answer IDs, traceJson, audio, rubric text or reviewer personal data may enter it.
 * Unsigned B16 personal backups carry history, never editorial authority.
 */
object AssessmentEvents {
    val kinds = setOf("assessment_exposed", "assessment_result")
    private val hash = Regex("[a-f0-9]{64}")
    fun validate(e: LearningEvent) {
        require(e.kind in kinds && e.schemaVersion == 1 && e.occurredAt != null)
        val p = e.payload
        require(p.string("version") == "b18-1")
        if (e.kind == "assessment_exposed") {
            require(p.keys == setOf("version", "offer", "item", "revision", "skill", "signatures", "definition", "independent"))
            listOf("offer", "item", "revision", "definition").forEach { require(hash.matches(p.string(it))) }
            require(p.string("skill") in listOf("reading", "listening", "writing", "speaking", "interaction"))
            val signatures = p.getValue("signatures").jsonArray
            require(signatures.size in 1..16 && signatures.distinct().size == signatures.size)
            signatures.forEach { require(it.jsonPrimitive.isString && hash.matches(it.jsonPrimitive.content)) }
            require(p.getValue("independent").jsonPrimitive.let { !it.isString && it.booleanOrNull != null })
        } else {
            require(p.keys == setOf("version", "exposure_id", "outcome", "engine", "definition"))
            require(java.util.UUID.fromString(p.string("exposure_id")).toString() == p.string("exposure_id"))
            require(p.string("outcome") in setOf("accepted", "rejected", "needs_review"))
            require(p.string("engine") == "deterministic-evaluator:${DeterministicEvaluator.ENGINE_VERSION}")
            require(hash.matches(p.string("definition")))
        }
    }
}

class AssessmentService(private val bank: ReservedAssessmentRepository, private val progress: ProgressRepository) {
    private data class Session(val offer: String, val items: List<ReservedItem>, val independent: Boolean,
        var index: Int = 0, var exposure: LearningEvent? = null)
    private val sessions = mutableMapOf<String, Session>()
    fun available() = bank.available()
    private fun signatureHashes(item: ReservedItem) = item.signatures.map { sha(it.toByteArray(Charsets.UTF_8)) }.sorted()
    private fun event(kind: String, entity: String, payload: JsonObject, at: Instant): LearningEvent {
        val time = at.toString()
        return LearningEvent(uuid(), entity, DEVICE, (progress.events().maxOfOrNull { it.logicalTime } ?: -1) + 1,
            time, time, kind, payload).also(AssessmentEvents::validate)
    }
    @Synchronized fun start(offer: String, independent: Boolean, at: Instant): AssessmentQuestion {
        val items = bank.resolve(offer)
        val id = uuid()
        sessions[id] = Session(offer, items, independent)
        return try { expose(id, at) } catch (e: Exception) { sessions.remove(id); throw e }
    }
    private fun expose(id: String, at: Instant): AssessmentQuestion {
        val s = sessions.getValue(id)
        val item = bank.resolve(s.offer)[s.index]
        require(item.revision == s.items[s.index].revision)
        val e = event("assessment_exposed", uuid(), obj("version" to str("b18-1"), "offer" to str(s.offer),
            "item" to str(item.identity), "revision" to str(item.revision), "skill" to str(item.skill),
            "signatures" to JsonArray(signatureHashes(item).map(::str)),
            "definition" to str(DeterministicEvaluator.fingerprint(item.exercise.content)), "independent" to JsonPrimitive(s.independent)), at)
        // Commit BEFORE returning the prompt. Closing/crashing/abandoning still consumes novelty.
        progress.append(e)
        s.exposure = e
        return AssessmentQuestion(id, item.exercise.promptEs, item.skill, item.exercise.content.shape,
            item.exercise.tokens.toMap(), s.index + 1, s.items.size)
    }
    /** One submission per exposure. No per-item feedback, retry or keys. Response/trace stay in memory
     * only during B11's call and are discarded; this intentionally prevents B16 leaking the bank.
     */
    @Synchronized fun submit(session: String, response: String, at: Instant): AssessmentQuestion? {
        val s = sessions.getValue(session)
        val exposure = requireNotNull(s.exposure)
        require(at >= Instant.parse(exposure.occurredAt))
        require(response.length <= 4096)
        val item = s.items[s.index]
        val evaluated = bank.evaluate(item, response)
        val priorSignatures = progress.events().filter { it.kind == "assessment_exposed" && it.id != exposure.id && it.logicalTime <= exposure.logicalTime }
            .flatMap { e -> runCatching { AssessmentEvents.validate(e); e.payload.getValue("signatures").jsonArray.map { it.jsonPrimitive.content } }.getOrDefault(emptyList()) }.toSet()
        // Repeated guessing must not become a key-discovery oracle.
        val known = signatureHashes(item).any { it in priorSignatures }
        val outcome = if (item.exercise.humanReview || known) "needs_review" else evaluated.outcome.wire
        val result = event("assessment_result", exposure.entityId, obj("version" to str("b18-1"),
            "exposure_id" to str(exposure.id), "outcome" to str(outcome),
            "engine" to str("deterministic-evaluator:${DeterministicEvaluator.ENGINE_VERSION}"),
            "definition" to str(DeterministicEvaluator.fingerprint(item.exercise.content))), at)
        progress.append(result)
        s.exposure = null
        s.index++
        if (s.index == s.items.size) { sessions.remove(session); return null }
        return expose(session, at)
    }
    @Synchronized fun abandon(session: String) { sessions.remove(session) }

    fun report(at: Instant, history: List<LearningEvent> = progress.events()): AssessmentReport {
        val reservedHistory = history.filter { it.kind in AssessmentEvents.kinds }
        val valid = reservedHistory.filter { runCatching { AssessmentEvents.validate(it) }.isSuccess }
        val events = valid.groupBy { it.id }.values.filter { g -> g.distinct().size == 1 }.map { it.first() }
            .sortedWith(compareBy({ it.logicalTime }, { it.deviceId }, { it.id }))
        val seen = mutableSetOf<String>()
        val reports = mutableListOf<Triple<LearningEvent, LearningEvent?, Boolean>>()
        events.filter { it.kind == "assessment_exposed" && Instant.parse(it.occurredAt) <= at }
            .groupBy { it.entityId }.values.filter { it.size == 1 }.map { it.single() }.forEach { exposed ->
            val p = exposed.payload
            val signatures = p.getValue("signatures").jsonArray.map { it.jsonPrimitive.content }
            val novel = signatures.none { it in seen }
            seen.addAll(signatures)
            val results = events.filter { it.kind == "assessment_result" && it.entityId == exposed.entityId && it.payload.string("exposure_id") == exposed.id }
            val result = results.singleOrNull()?.takeIf { it.logicalTime > exposed.logicalTime &&
                Instant.parse(it.occurredAt) >= Instant.parse(exposed.occurredAt) && Instant.parse(it.occurredAt) <= at &&
                it.payload.string("definition") == p.string("definition") }
            val live = runCatching { bank.resolve(p.string("offer")).single { it.identity == p.string("item") && it.revision == p.string("revision") } }.getOrNull()
            val confirmed = live != null && !live.exercise.humanReview && signatureHashes(live) == signatures &&
                p.string("definition") == DeterministicEvaluator.fingerprint(live.exercise.content) && live.skill == p.string("skill") &&
                result?.payload?.string("outcome") in setOf("accepted", "rejected")
            val time = result?.occurredAt?.let(Instant::parse)
            val admissible = novel && confirmed && p.getValue("independent") == JsonPrimitive(true) && time != null &&
                time <= at && Duration.between(time, at).seconds <= 30L * 86400 &&
                Duration.between(Instant.parse(exposed.occurredAt), at).seconds <= 30L * 86400
            reports.add(Triple(exposed, result, admissible))
        }
        return AssessmentReport(at, SKILLS.map { skill ->
            val rows = reports.filter { it.first.payload.string("skill") == skill && Instant.parse(it.first.occurredAt) <= at }
            AssessmentSkillReport(skill, rows.count { it.second != null },
                rows.count { it.second?.payload?.string("outcome") == "accepted" },
                rows.count { it.second?.payload?.string("outcome") == "rejected" },
                rows.count { it.second == null || it.second?.payload?.string("outcome") == "needs_review" },
                rows.count { it.third }, rows.map { Instant.parse(it.second?.occurredAt ?: it.first.occurredAt) }.filter { it <= at }.maxOrNull())
        })
    }
    companion object {
        val SKILLS = listOf("listening", "reading", "writing", "speaking", "interaction")
        private const val DEVICE = "00000000-0000-4000-8000-000000000018"
    }
}

internal val ASSESSMENT_SKILL_LABELS = mapOf("listening" to "Comprensión oral", "reading" to "Lectura",
    "writing" to "Escritura", "speaking" to "Expresión oral", "interaction" to "Interacción oral")
