package eu.euskera.prototype

import eu.euskera.prototype.content.*
import eu.euskera.prototype.evaluation.DeterministicEvaluator
import kotlinx.serialization.json.*
import java.io.File

/** Synthetic mechanics only. No A1 material, real rights, real reviewer or production approvals. */
internal class AssessmentFixture(val root: File) {
    val source = File(root, "reserved-source").apply { mkdirs() }
    val practiceCatalog = File(root, "content-catalog")
    val catalog = File(root, "reserved-assessments")
    var trust = EvidenceSnapshot()
    val bank get() = ReservedAssessmentRepository(catalog, practiceCatalog, ContentAuthority { trust })
    var manifest: JsonObject
        get() = contentJson(File(source, "manifest.json").readBytes())
        set(value) { File(source, "manifest.json").writeText(value.toString(), Charsets.UTF_8) }
    init {
        if (!File(source, "manifest.json").exists()) {
        val base = File(root, "scaffold").apply { mkdirs() }
        UiSmokeFixture.repository(base, true)
        File(base, "fixture-source").listFiles()!!.forEach { f ->
            File(source, f.name).writeText(f.readText(Charsets.UTF_8).replace("test.ui.smoke", "test.b18"), Charsets.UTF_8)
        }
        val unit = contentJson(File(source, "unit.json").readBytes())
        val refs = unit.getValue("steps").jsonArray.map { it.jsonObject }.filter { it["exercise"] != JsonNull }
        File(source, "unit.json").writeText(buildJsonObject {
            put("body_version", "1.0.0"); put("title_es", "Synthetic reserved fixture")
            put("items", JsonArray(refs.map { step -> buildJsonObject {
                put("exercise", step.getValue("exercise")); put("task_id", "assessment-${step.text("id")}"); put("context_id", "reserved-context")
            } }))
        }.toString(), Charsets.UTF_8)
        listOf("practice", "production", "review").forEachIndexed { index, name ->
            editBody("$name.json") { b -> JsonObject(b + ("prompt_es" to str("Synthetic reserved task ${index + 1}: input an opaque marker."))) }
            editBody("$name-solution.json") { b -> JsonObject(b + ("answers" to JsonArray(listOf(obj(
                "id" to str("answer"), "parts" to JsonArray(listOf(str("reserved-secret-${index + 1}"))), "required_context" to obj()))))) }
        }
        val m = manifest
        val artifacts = m.getValue("artifacts").jsonArray.map { raw -> raw.jsonObject.let { a ->
            JsonObject(a + ("objective_ids" to JsonArray(listOf(str(if (a.text("id").contains("production")) "test.writing" else "test.reading")))))
        } }
        manifest = JsonObject(m + mapOf("audience" to str("reserved_assessment"), "artifacts" to JsonArray(artifacts),
            "objectives" to JsonArray(listOf(obj("id" to str("test.reading"), "description" to str("Synthetic reading mechanics"), "skills" to JsonArray(listOf(str("reading")))),
                obj("id" to str("test.writing"), "description" to str("Synthetic open mechanics"), "skills" to JsonArray(listOf(str("writing"))))))))
        }
        authorize()
    }
    fun editBody(path: String, edit: (JsonObject) -> JsonObject) {
        val file = File(source, path); file.writeText(edit(contentJson(file.readBytes())).toString(), Charsets.UTF_8)
    }
    fun authorize(parse: Boolean = true) {
        val m = manifest
        val artifacts = m.getValue("artifacts").jsonArray.map { raw -> raw.jsonObject.let { a ->
            val bytes = File(source, a.text("path")).readBytes()
            JsonObject(a + mapOf("sha256" to str(digest(bytes)), "bytes" to JsonPrimitive(bytes.size)))
        } }
        manifest = JsonObject(m + ("artifacts" to JsonArray(artifacts)))
        val current = manifest
        val bytes = artifacts.associate { it.text("path") to File(source, it.text("path")).readBytes() }
        val definitions = if (!parse) trust.definitions else parseBodies(current, bytes).exercises.filterValues { !it.humanReview }.map { (r, e) ->
            DefinitionReview(PackageRef(current.text("package_id"), current.text("package_version")), r,
                DeterministicEvaluator.fingerprint(e.content), "test.reviewer", "test.competence", "test.review")
        }
        trust = EvidenceSnapshot(artifacts.map { rightsRecord(current, it) }, artifacts.map { reviewRecord(current, it) }, definitions)
    }
    fun install() { check(bank.importPackage(source).status == AdmissionStatus.ACCEPTED) { "SYNTHETIC_ADMISSION_FAILED" } }
}
