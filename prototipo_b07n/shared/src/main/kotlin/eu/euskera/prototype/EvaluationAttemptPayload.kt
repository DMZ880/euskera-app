package eu.euskera.prototype

import eu.euskera.prototype.evaluation.EvaluationResult
import eu.euskera.prototype.evaluation.ResponseOrigin
import kotlinx.serialization.json.*

/** B10 event v1 bridge: no change to schema, replay, IDs, timestamps or append semantics. */
fun EvaluationResult.toAttemptPayload(): JsonObject = obj(
    "exercise_id" to str(exercise.id), "exercise_version" to str(exercise.version),
    "response_original" to (original?.let(::str) ?: JsonNull),
    "response_origin" to str(when (responseOrigin) {
        ResponseOrigin.USER -> "user"
        ResponseOrigin.HUMAN_CONFIRMED -> "human_confirmed"
        ResponseOrigin.ASR -> "asr"
        ResponseOrigin.AI -> "ai"
        ResponseOrigin.UNKNOWN -> "unknown"
    }),
    "outcome" to str(outcome.wire), "evaluation_origin" to str("rule"),
    "evaluation_ref" to str(traceJson)
)
