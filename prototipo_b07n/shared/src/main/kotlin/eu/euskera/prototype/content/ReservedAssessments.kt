package eu.euskera.prototype.content

import eu.euskera.prototype.canonicalJson
import eu.euskera.prototype.nfc
import eu.euskera.prototype.evaluation.*
import kotlinx.serialization.json.*
import java.io.File
import java.util.Locale

/** Hashes only. Never use these inventories as a search/indexing source. */
internal fun isolationSignatures(m: JsonObject, files: Map<String, ByteArray>, bodies: ParsedBodies): Map<String, Set<String>> {
    fun normalized(text: String) = nfc(text).lowercase(Locale.ROOT).replace(Regex("\\s+"), " ").trim()
    fun textHash(text: String) = "text:" + digest(normalized(text).toByteArray(Charsets.UTF_8))
    val result = linkedMapOf<String, Set<String>>()
    bodies.exercises.forEach { (ref, e) ->
        result[ref.id] = setOf("identity:${ref.id}", textHash(e.promptEs),
            "presentation:" + digest(canonicalJson(buildJsonObject {
                put("prompt", normalized(e.promptEs))
                put("tokens", JsonArray(e.tokens.values.map(::normalized).sorted().map(::JsonPrimitive)))
            }).toByteArray(Charsets.UTF_8)))
    }
    bodies.units.forEach { (ref, unit) ->
        unit.second.filter { it.textEs.isNotBlank() || !it.textEu.isNullOrBlank() }.forEach { step ->
            result["${ref.id}/${step.id}"] = listOfNotNull(step.textEs.takeIf { it.isNotBlank() }, step.textEu).map(::textHash).toSet()
        }
        bodies.planning[ref]?.tasks?.forEach { task ->
            val exercise = unit.second.single { it.id == task.stepId }.exercise!!
            result[exercise.id] = result.getValue(exercise.id) + "task:${task.taskId}"
        }
    }
    m.list("artifacts").map { it.jsonObject }.filter { it.text("kind") == "media" }.forEach { a ->
        result[a.text("id")] = setOf("identity:${a.text("id")}", "media:" + digest(files.getValue(a.text("path"))))
    }
    return result
}

internal fun validateAssessmentBodies(m: JsonObject, b: ParsedBodies) {
    // Text-only assessment profile. Audio/recording assessment requires its own admission and UI.
    require(m.list("artifacts").none { it.jsonObject.text("kind") in setOf("media", "transcript") }) { "ASSESSMENT_MEDIA_UNSUPPORTED" }
    val objectives = m.list("objectives").associate { it.jsonObject.let { o -> o.text("id") to o.strings("skills").toSet() } }
    val exerciseArtifacts = m.list("artifacts").map { it.jsonObject }.filter { it.text("kind") == "exercise" }
    require(exerciseArtifacts.all { a -> a.strings("objective_ids").flatMap { objectives.getValue(it) }.toSet().let {
        it.size == 1 && it.single() in setOf("reading", "writing")
    } }) { "ASSESSMENT_SKILL_UNSUPPORTED" }
    require(exerciseArtifacts.all { a ->
        val e = b.exercises.getValue(ContentRef(a.text("id"), a.text("version")))
        val skill = a.strings("objective_ids").flatMap { objectives.getValue(it) }.distinct().single()
        if (skill == "writing") e.humanReview else !e.humanReview && e.content.closedAnswerSet
    }) { "ASSESSMENT_RUBRIC_SKILL" }
    val tasks = b.planning.values.flatMap { requireNotNull(it).tasks }
    require(tasks.map { it.taskId }.distinct().size == tasks.size && tasks.all { t ->
        listOf(t.taskId, t.contextId).all { Regex("[a-z][a-z0-9_.-]{0,127}").matches(it) }
    }) { "ASSESSMENT_TASK_IDENTITIES" }
    val refs = b.units.values.flatMap { it.second.mapNotNull { step -> step.exercise } }
    require(refs.distinct().size == refs.size) { "ASSESSMENT_DUPLICATE_ITEM" }
    val prompts = b.exercises.values.map { nfc(it.promptEs).lowercase(Locale.ROOT).replace(Regex("\\s+"), " ").trim() }
    require(prompts.distinct().size == prompts.size) { "ASSESSMENT_DUPLICATE_PROMPT" }
}

data class AssessmentOffer(val id: String, val skills: Set<String>, val items: Int)
internal data class ReservedItem(val snapshot: PackageSnapshot, val unit: ContentRef, val step: LessonStep,
    val task: PlanningTask, val skill: String, val signatures: Set<String>) {
    val exercise get() = snapshot.bodies.exercises.getValue(step.exercise!!)
    val identity get() = digest(step.exercise!!.id.toByteArray(Charsets.UTF_8))
    val revision get() = digest((snapshot.manifestHash + DeterministicEvaluator.fingerprint(exercise.content)).toByteArray(Charsets.UTF_8))
}

/** Separate capability: deliberately does NOT implement ContentRepository. No generic content,
 * search, media, keys, RAG, indexing, training or backup accessor. Host-only import/authority.
 */
class ReservedAssessmentRepository(catalog: File, practiceCatalog: File,
    authority: ContentAuthority = ContentAuthority { EvidenceSnapshot() }) {
    private val source = DirectoryContentRepository.reserved(catalog, practiceCatalog, authority)
    fun importPackage(directory: File): Admission = source.importPackage(directory)
    fun inspect(directory: File): Admission = source.inspect(directory)
    fun available(): List<AssessmentOffer> = source.reservedSnapshots().flatMap { p -> p.bodies.units.keys.map { unit ->
        val items = items(p, unit)
        AssessmentOffer(offerId(p, unit), items.map { it.skill }.toSet(), items.size)
    } }.sortedBy { it.id }
    private fun offerId(p: PackageSnapshot, unit: ContentRef) = digest(listOf("b18-offer-1", p.ref.id, p.ref.version,
        p.manifestHash, unit.id, unit.version).joinToString("\n").toByteArray(Charsets.UTF_8))
    internal fun resolve(id: String): List<ReservedItem> {
        val p = source.reservedSnapshots().single { snapshot -> snapshot.bodies.units.keys.any { offerId(snapshot, it) == id } }
        return items(p, p.bodies.units.keys.single { offerId(p, it) == id })
    }
    private fun items(p: PackageSnapshot, unit: ContentRef): List<ReservedItem> {
        val signatures = isolationSignatures(p.manifest, p.files, p.bodies)
        val objectives = p.manifest.list("objectives").associate { it.jsonObject.let { o -> o.text("id") to o.strings("skills") } }
        return p.bodies.units.getValue(unit).second.map { step ->
            val a = p.manifest.list("artifacts").map { it.jsonObject }.single { it.text("id") == step.exercise!!.id }
            ReservedItem(p, unit, step, p.bodies.planning.getValue(unit)!!.tasks.single { it.stepId == step.id },
                a.strings("objective_ids").flatMap { objectives.getValue(it) }.distinct().single(), signatures.getValue(step.exercise!!.id))
        }
    }
    internal fun evaluate(item: ReservedItem, response: String?): EvaluationResult {
        // Renew authority, integrity and the exact revision before every use.
        val p = source.admitted(item.snapshot.ref)
        require(p.manifestHash == item.snapshot.manifestHash)
        val e = p.bodies.exercises.getValue(item.step.exercise!!)
        return DeterministicEvaluator.evaluate(e.content, response, ResponseOrigin.USER,
            if (e.humanReview) null else p.evidence.getValue(item.step.exercise))
    }
}
