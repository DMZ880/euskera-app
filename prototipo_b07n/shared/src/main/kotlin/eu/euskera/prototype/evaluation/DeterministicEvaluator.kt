package eu.euskera.prototype.evaluation

import java.security.MessageDigest
import java.text.Normalizer
import kotlinx.serialization.json.*

data class ContentRef(val id: String, val version: String)

sealed interface ResponseShape {
    /** Response is a JSON string array in slotIds order. Each slot is compared separately. */
    data class Gap(val slotIds: List<String>) : ResponseShape
    /** Response is a JSON array of occurrence IDs, never a sentence split on whitespace. */
    data class Ordering(val tokenIds: List<String>) : ResponseShape
    data object Translation : ResponseShape
}

enum class UnicodeMode { EXACT, NFC }
enum class CaseMode { EXACT, ASCII_INSENSITIVE }
enum class SpaceMode { EXACT, TRIM_ASCII_SPACE }

/** Only explicitly listed ASCII punctuation may be ignored; accents are never removed. */
data class TextComparison(
    val unicode: UnicodeMode = UnicodeMode.EXACT,
    val case: CaseMode = CaseMode.EXACT,
    val spaces: SpaceMode = SpaceMode.EXACT,
    val ignoredPunctuation: Set<Char> = emptySet()
)

data class EvaluationRule(
    val id: String = DeterministicEvaluator.RULE_ID,
    val version: String = DeterministicEvaluator.RULE_VERSION,
    val text: TextComparison = TextComparison()
)

/** parts: one translation, one string per gap, or the full ordered list of token IDs. */
data class DeclaredAnswer(
    val ref: ContentRef,
    val parts: List<String>,
    val requiredContext: Map<String, String> = emptyMap(),
    /** Prose or unsupported constraints must remain explicit and block automatic grading. */
    val unsupportedConstraints: List<String> = emptyList()
)

data class EvaluationContent(
    val exercise: ContentRef,
    val shape: ResponseShape,
    val solutions: List<DeclaredAnswer>,
    /** null means variants are missing; empty means explicitly no additional variants. */
    val variants: List<DeclaredAnswer>?,
    /** Fixed editorial context, never supplied by the learner to unlock a variant. */
    val context: Map<String, String> = emptyMap(),
    val rule: EvaluationRule = EvaluationRule(),
    /** Only a reviewed closed set permits a non-match to be rejected. */
    val closedAnswerSet: Boolean = false
)

/**
 * Separate trusted snapshot for the ENTIRE definition, including constraints and rule.
 * Supplied by a future content adapter after B09 admission and competent review.
 * A declaration inside an untrusted package is not evidence. Tests use fictional snapshots.
 */
data class EvaluationEvidence(
    val definitionSha256: String,
    val admissionEvidenceRef: String,
    val reviewerId: String,
    val competenceEvidenceRef: String,
    val reviewEvidenceRef: String
)

/** Personal practice only. These references are source checks, never human review credentials. */
data class SourcePracticeEvidence(
    val definitionSha256: String,
    val dossierSha256: String,
    val references: List<String>,
    val rejectedResponses: List<List<String>> = emptyList()
)

enum class ResponseOrigin { USER, HUMAN_CONFIRMED, ASR, AI, UNKNOWN }
enum class EvaluationOutcome(val wire: String) {
    ACCEPTED("accepted"), REJECTED("rejected"), NEEDS_REVIEW("needs_review")
}

@ConsistentCopyVisibility
data class EvaluationResult internal constructor(
    val original: String?,
    val exercise: ContentRef,
    val outcome: EvaluationOutcome,
    val reason: String,
    val matchedAnswer: ContentRef?,
    /** Immutable serialized snapshot; does not retain mutable caller collections. */
    val traceJson: String,
    val responseOrigin: ResponseOrigin
)

/** Pure offline domain service. No UI, storage, clock, random IDs, AI or network. */
object DeterministicEvaluator {
    const val RULE_ID = "declared-exact"
    const val RULE_VERSION = "1.0.0"
    const val ENGINE_VERSION = "1.0.0"
    const val MAX_RESPONSE_CHARS = 4096

    private fun ref(r: ContentRef) = buildJsonObject { put("id", r.id); put("version", r.version) }
    private fun strings(parts: Collection<String>) = JsonArray(parts.map(::JsonPrimitive))
    private fun textPolicy(p: TextComparison) = buildJsonObject {
        put("unicode", p.unicode.name); put("case", p.case.name); put("spaces", p.spaces.name)
        put("ignored_punctuation", strings(p.ignoredPunctuation.sorted().map { it.toString() }))
    }
    private fun definition(c: EvaluationContent): JsonObject = buildJsonObject {
        put("contract_version", "1.0.0"); put("exercise", ref(c.exercise))
        put("shape", when (val s = c.shape) {
            is ResponseShape.Gap -> buildJsonObject { put("type", "gap"); put("slot_ids", strings(s.slotIds)) }
            is ResponseShape.Ordering -> buildJsonObject { put("type", "ordering"); put("token_ids", strings(s.tokenIds)) }
            ResponseShape.Translation -> buildJsonObject { put("type", "translation") }
        })
        fun answers(values: List<DeclaredAnswer>) = JsonArray(values.map { a -> buildJsonObject {
            put("ref", ref(a.ref)); put("parts", strings(a.parts))
            put("required_context", JsonObject(a.requiredContext.mapValues { JsonPrimitive(it.value) }))
            put("unsupported_constraints", strings(a.unsupportedConstraints))
        } })
        put("solutions", answers(c.solutions)); put("variants", c.variants?.let(::answers) ?: JsonNull)
        put("context", JsonObject(c.context.mapValues { JsonPrimitive(it.value) }))
        put("rule", buildJsonObject {
            put("id", c.rule.id); put("version", c.rule.version); put("text", textPolicy(c.rule.text))
        })
        put("closed_answer_set", c.closedAnswerSet)
    }
    private fun canonical(j: JsonElement): String {
        fun sorted(v: JsonElement): JsonElement = when (v) {
            is JsonObject -> JsonObject(v.toSortedMap().mapValues { sorted(it.value) })
            is JsonArray -> JsonArray(v.map(::sorted))
            else -> v
        }
        return sorted(j).toString()
    }
    /** Hashes exact definition strings, without normalizing away editorial changes. */
    fun fingerprint(content: EvaluationContent): String = MessageDigest.getInstance("SHA-256")
        .digest(canonical(definition(content)).toByteArray(Charsets.UTF_8))
        .joinToString("") { (it.toInt() and 255).toString(16).padStart(2, '0') }

    private fun validUnicode(s: String): Boolean {
        var i = 0
        while (i < s.length) {
            val c = s[i++]
            if (c.isHighSurrogate()) {
                if (i == s.length || !s[i++].isLowSurrogate()) return false
            } else if (c.isLowSurrogate()) return false
        }
        return true
    }
    private fun validRef(r: ContentRef) = r.id.isNotBlank() && r.version.isNotBlank() &&
        validUnicode(r.id) && validUnicode(r.version)
    private fun validIds(ids: List<String>) = ids.isNotEmpty() && ids.size <= 128 &&
        ids.distinct().size == ids.size && ids.all { it.isNotBlank() && validUnicode(it) }
    private fun normalize(s: String, p: TextComparison): String {
        var v = if (p.unicode == UnicodeMode.NFC) Normalizer.normalize(s, Normalizer.Form.NFC) else s
        if (p.case == CaseMode.ASCII_INSENSITIVE) v = v.map { if (it in 'A'..'Z') it + 32 else it }.joinToString("")
        v = v.filterNot { it in p.ignoredPunctuation }
        if (p.spaces == SpaceMode.TRIM_ASCII_SPACE) v = v.trim(' ')
        return v
    }
    private fun validPunctuation(c: Char) = c.code in 33..47 || c.code in 58..64 ||
        c.code in 91..96 || c.code in 123..126

    private fun flatArray(s: String): Boolean {
        var quoted = false
        var escaped = false
        var opened = false
        for (c in s) {
            if (quoted) {
                if (escaped) escaped = false else if (c == '\\') escaped = true else if (c == '"') quoted = false
            } else when (c) {
                '"' -> quoted = true
                '{' -> return false
                '[' -> if (opened) return false else opened = true
            }
        }
        return opened
    }

    fun evaluate(
        content: EvaluationContent,
        original: String?,
        origin: ResponseOrigin,
        evidence: EvaluationEvidence?
    ): EvaluationResult = evaluateInternal(content, original, origin, evidence, null)

    /** A separate entry point; reserved assessments continue to require EvaluationEvidence. */
    internal fun evaluateSourcePractice(content: EvaluationContent, original: String?, origin: ResponseOrigin,
        evidence: SourcePracticeEvidence): EvaluationResult = evaluateInternal(content, original, origin, null, evidence)

    private fun evaluateInternal(
        content: EvaluationContent,
        original: String?,
        origin: ResponseOrigin,
        evidence: EvaluationEvidence?,
        sourcePractice: SourcePracticeEvidence?
    ): EvaluationResult {
        val digest = fingerprint(content)
        val supportedRule = content.rule.id == RULE_ID && content.rule.version == RULE_VERSION
        fun result(outcome: EvaluationOutcome, reason: String, match: ContentRef? = null): EvaluationResult {
            val trace = canonical(buildJsonObject {
                put("trace_version", "1.0.0"); put("engine_id", "deterministic-evaluator"); put("engine_version", ENGINE_VERSION)
                put("exercise", ref(content.exercise)); put("definition_sha256", digest)
                put("requested_rule_id", content.rule.id); put("requested_rule_version", content.rule.version)
                put("applied_rule_id", if (supportedRule) JsonPrimitive(RULE_ID) else JsonNull)
                put("applied_rule_version", if (supportedRule) JsonPrimitive(RULE_VERSION) else JsonNull)
                put("text_policy", textPolicy(content.rule.text)); put("closed_answer_set", content.closedAnswerSet)
                put("outcome", outcome.wire); put("reason", reason); put("matched_answer", match?.let(::ref) ?: JsonNull)
                put("evidence", evidence?.let { e -> buildJsonObject {
                    put("definition_sha256", e.definitionSha256); put("admission_ref", e.admissionEvidenceRef)
                    put("reviewer_id", e.reviewerId); put("competence_ref", e.competenceEvidenceRef); put("review_ref", e.reviewEvidenceRef)
                } } ?: JsonNull)
                if (sourcePractice != null) put("source_practice", buildJsonObject {
                    put("status", "source_checked_personal"); put("definition_sha256", sourcePractice.definitionSha256)
                    put("dossier_sha256", sourcePractice.dossierSha256); put("references", strings(sourcePractice.references))
                })
            })
            return EvaluationResult(original, content.exercise, outcome, reason, match, trace, origin)
        }
        fun pending(reason: String) = result(EvaluationOutcome.NEEDS_REVIEW, reason)
        if (!supportedRule) return pending("unsupported_rule")
        if (!validRef(content.exercise)) return pending("invalid_exercise_reference")
        if (content.solutions.isEmpty()) return pending("missing_solutions")
        val variants = content.variants ?: return pending("missing_variants")
        val answers = content.solutions + variants
        if (answers.map { it.ref }.distinct().size != answers.size || answers.any { !validRef(it.ref) })
            return pending("invalid_answer_reference")
        if (content.rule.text.ignoredPunctuation.any { !validPunctuation(it) }) return pending("unsupported_text_policy")
        if (content.context.any { it.key.isBlank() || !validUnicode(it.key) || !validUnicode(it.value) })
            return pending("invalid_context")
        if (answers.any { it.unsupportedConstraints.isNotEmpty() }) return pending("unsupported_constraints")
        if (answers.any { a -> a.requiredContext.any { it.key.isBlank() || !validUnicode(it.key) || !validUnicode(it.value) } })
            return pending("invalid_constraints")
        if (answers.any { a -> a.requiredContext.keys.any { it !in content.context } }) return pending("missing_context")
        val shapeValid = when (val s = content.shape) {
            is ResponseShape.Gap -> validIds(s.slotIds)
            is ResponseShape.Ordering -> validIds(s.tokenIds) && content.rule.text == TextComparison()
            ResponseShape.Translation -> true
        }
        if (!shapeValid) return pending("unsupported_shape")
        fun validAnswer(a: DeclaredAnswer): Boolean {
            if (a.parts.any { it.isBlank() || !validUnicode(it) }) return false
            return when (val s = content.shape) {
                is ResponseShape.Gap -> a.parts.size == s.slotIds.size
                is ResponseShape.Ordering -> a.parts.size == s.tokenIds.size && a.parts.toSet() == s.tokenIds.toSet()
                ResponseShape.Translation -> a.parts.size == 1
            }
        }
        if (answers.any { !validAnswer(it) }) return pending("invalid_answer_data")
        if (sourcePractice != null) {
            if (sourcePractice.definitionSha256 != digest || !Regex("[a-f0-9]{64}").matches(sourcePractice.dossierSha256) ||
                sourcePractice.references.isEmpty() || sourcePractice.references.any { !it.startsWith("https://") || !validUnicode(it) } ||
                content.closedAnswerSet || sourcePractice.rejectedResponses.any { !validAnswer(DeclaredAnswer(ContentRef("source:negative", "1.0.0"), it)) })
                return pending("missing_or_stale_source_check")
        } else if (evidence == null || listOf(evidence.admissionEvidenceRef, evidence.reviewerId,
                evidence.competenceEvidenceRef, evidence.reviewEvidenceRef).any { it.isBlank() || !validUnicode(it) } || evidence.definitionSha256 != digest)
            return pending("missing_or_stale_evidence")
        val applicable = answers.filter { a -> a.requiredContext.all { content.context[it.key] == it.value } }
        if (content.solutions.none { it in applicable }) return pending("no_applicable_solution")
        if (origin !in setOf(ResponseOrigin.USER, ResponseOrigin.HUMAN_CONFIRMED)) return pending("unconfirmed_response")
        if (original == null || original.isBlank()) return pending("missing_response")
        if (original.length > MAX_RESPONSE_CHARS || !validUnicode(original)) return pending("unsupported_response")
        val parts = if (content.shape == ResponseShape.Translation) listOf(original) else {
            // Flat JSON arrays only. Bound length/depth before invoking the JSON parser.
            if (!flatArray(original)) return pending("malformed_response")
            val array = runCatching { Json.parseToJsonElement(original) as? JsonArray }.getOrNull()
                ?: return pending("malformed_response")
            if (array.size > 128 || array.any { it !is JsonPrimitive || !it.isString }) return pending("malformed_response")
            array.map { it.jsonPrimitive.content }
        }
        if (parts.any { it.isBlank() }) return pending("incomplete_response")
        if (parts.any { !validUnicode(it) }) return pending("unsupported_response")
        fun comparable(values: List<String>) = if (content.shape is ResponseShape.Ordering) values
            else values.map { normalize(it, content.rule.text) }
        // A destructive opt-in policy must not turn a response/reference into no answer.
        if (applicable.any { comparable(it.parts).any(String::isEmpty) }) return pending("empty_normalized_reference")
        if (comparable(parts).any(String::isEmpty)) return pending("empty_normalized_response")
        val match = applicable.firstOrNull { comparable(it.parts) == comparable(parts) }
        return when {
            match != null -> result(EvaluationOutcome.ACCEPTED, "declared_answer_match", match.ref)
            sourcePractice != null && sourcePractice.rejectedResponses.any { comparable(it) == comparable(parts) } ->
                result(EvaluationOutcome.REJECTED, "source_checked_explicit_non_match")
            content.closedAnswerSet -> result(EvaluationOutcome.REJECTED, "closed_set_non_match")
            else -> pending("open_set_non_match")
        }
    }
}
