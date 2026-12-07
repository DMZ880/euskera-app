package eu.euskera.prototype

import eu.euskera.prototype.content.*
import eu.euskera.prototype.evaluation.*
import kotlinx.serialization.json.*

internal object BundledErrorSupport {
    fun support(content: ContentRepository, progress: ProgressRepository, attemptEventId: String): ErrorSupport? = runCatching {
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
}
