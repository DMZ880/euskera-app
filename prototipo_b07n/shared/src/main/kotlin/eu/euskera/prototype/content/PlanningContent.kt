package eu.euskera.prototype.content

import eu.euskera.prototype.evaluation.ContentRef
import kotlinx.serialization.json.*

/** Optional, reviewed unit-body extension. IDs describe authored tasks, never inferred language rules. */
data class PlanningTask(val stepId: String, val taskId: String, val contextId: String, val transfer: Boolean)
data class PlanningMetadata(val prerequisites: List<ContentRef>, val tasks: List<PlanningTask>)

internal fun parsePlanning(body: JsonObject, steps: List<LessonStep>): PlanningMetadata? {
    val p = body["planning"]?.jsonObject ?: return null
    p.fields("version", "prerequisites", "tasks")
    require(p.text("version") == "1.0.0") { "PLANNING_VERSION" }
    val prerequisites = p.list("prerequisites").map(::reference)
    require(prerequisites.size <= 100 && prerequisites.distinct().size == prerequisites.size) { "PLANNING_PREREQUISITES" }
    val tasks = p.list("tasks").map { raw -> raw.jsonObject.let {
        it.fields("step_id", "task_id", "context_id", "transfer")
        val task = PlanningTask(it.text("step_id"), it.text("task_id"), it.text("context_id"), it.flag("transfer"))
        require(listOf(task.taskId, task.contextId).all { id -> Regex("[a-z][a-z0-9_.-]{0,127}").matches(id) })
        require(steps.any { step -> step.id == task.stepId && step.exercise != null }) { "PLANNING_STEP" }
        task
    } }
    require(tasks.size <= 32 && tasks.map { it.stepId }.distinct().size == tasks.size) { "PLANNING_TASKS" }
    return PlanningMetadata(prerequisites, tasks)
}
