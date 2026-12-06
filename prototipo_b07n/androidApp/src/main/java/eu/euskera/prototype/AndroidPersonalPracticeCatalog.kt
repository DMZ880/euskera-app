package eu.euskera.prototype

import eu.euskera.prototype.content.*
import eu.euskera.prototype.evaluation.*
import kotlinx.serialization.json.*
import java.io.File
import android.content.Context

/** Shipped ORIGINAL personal content only. No UI self-approval, network or test authority. */
class AndroidPersonalPracticeCatalog(private val context: Context) {
    private val MANIFEST_SHA = "2ee3c2eb710f842da786b2b5835937b509332cba288ed182ceaa759733eed9a4"
    private val DOSSIER_SHA = "9d8bd19534ab13ba7b739b29574bbf15e754a7d99e1a9a7efb81afe39727a1e8"
    private val RESOURCE = "personal-practice/"

    private fun resource(path: String): ByteArray = context.assets.open(RESOURCE + path).use {
        it.readBytesLimited(256 * 1024)
    }

    internal fun authority(): ContentAuthority {
        val dossierBytes = resource("checks.json")
        require(sha(dossierBytes) == DOSSIER_SHA) { "PERSONAL_DOSSIER_INTEGRITY" }
        val dossier = contentJson(dossierBytes)
        dossier.fields("profile_version", "package", "manifest_sha256", "status", "professional_review",
            "provenance_note", "rights_basis_es", "sources", "corrections")
        require(dossier.text("profile_version") == "source-checked-personal-1" && dossier.text("status") == "source_checked_personal" &&
            !dossier.flag("professional_review") && dossier.text("manifest_sha256") == MANIFEST_SHA && dossier.text("rights_basis_es").isNotBlank())
        val manifestBytes = resource("identity/manifest.json")
        require(sha(manifestBytes) == MANIFEST_SHA) { "PERSONAL_MANIFEST_INTEGRITY" }
        val manifest = contentJson(manifestBytes)
        val packageRef = PackageRef(manifest.text("package_id"), manifest.text("package_version"))
        require(reference(dossier.getValue("package")) == ContentRef(packageRef.id, packageRef.version))
        val sources = dossier.list("sources").map { it.jsonObject }.associateBy { it.text("id") }
        require(sources.size == dossier.list("sources").size && sources.isNotEmpty())
        sources.values.forEach { s ->
            s.fields("id", "url", "title", "locator", "checked_on", "finding_es")
            require(java.net.URI(s.text("url")).let { it.scheme == "https" && it.host in setOf("www.ikasbil.eus", "www.euskaltzaindia.eus", "www.euskadi.eus") })
            require(s.text("locator").isNotBlank() && s.text("finding_es").isNotBlank())
        }
        val files = manifest.list("artifacts").map { it.jsonObject }.associate { it.text("path") to resource("identity/" + it.text("path")) }
        val bodies = parseBodies(manifest, files)
        val corrections = dossier.list("corrections").map { raw -> raw.jsonObject.let { c ->
            c.fields("exercise", "definition_sha256", "explanation_es", "source_ids", "answers", "rejected_responses", "negative_basis_es", "automatic")
            val ref = reference(c.getValue("exercise")); val exercise = bodies.exercises.getValue(ref)
            val ids = c.strings("source_ids")
            require(ids.isNotEmpty() && ids.distinct().size == ids.size && ids.all { it in sources })
            require(c.text("definition_sha256") == DeterministicEvaluator.fingerprint(exercise.content))
            require(c.flag("automatic") == !exercise.humanReview)
            // The dossier must account for EVERY accepted solution and variant, not just one model.
            val answers = c.list("answers").map { it.jsonObject }
            answers.forEach { a ->
                a.fields("parts", "source_ids", "basis_es")
                require(a.strings("source_ids").isNotEmpty() && a.strings("source_ids").all { it in ids } && a.text("basis_es").isNotBlank())
            }
            require(answers.map { it.strings("parts") } == (exercise.content.solutions + exercise.content.variants.orEmpty()).map { it.parts })
            val negatives = c.list("rejected_responses").map { row -> row.jsonArray.map { it.jsonPrimitive.content } }
            require(c.text("negative_basis_es").isNotBlank())
            val explanation = c.text("explanation_es") + "\n" + ids.joinToString("\n") { id ->
                val s = sources.getValue(id); "${s.text("title")} · ${s.text("locator")}" }
            ref to SourceCorrection(SourcePracticeEvidence(c.text("definition_sha256"), DOSSIER_SHA,
                ids.map { sources.getValue(it).text("url") }, negatives), explanation)
        } }
        require(corrections.map { it.first }.distinct().size == corrections.size && corrections.map { it.first }.toSet() == bodies.exercises.keys)
        val grant = PersonalPracticeGrant(packageRef, MANIFEST_SHA, dossier.text("provenance_note"), corrections.toMap())
        // Rights are derived only from the shipped, pinned original manifest and its pinned dossier.
        // No reviewer_id, professional dictamen or DefinitionReview is created here.
        val snapshot = EvidenceSnapshot(rights = manifest.list("artifacts").map { rightsRecord(manifest, it.jsonObject) }, personalPractice = listOf(grant))
        return ContentAuthority { snapshot }
    }

    fun open(home: File): ContentRepository {
        val repository = DirectoryContentRepository.personalPractice(File(home, "content-catalog"), authority())
        val manifestBytes = resource("identity/manifest.json")
        require(sha(manifestBytes) == MANIFEST_SHA)
        val manifest = contentJson(manifestBytes)
        val stage = File.createTempFile("euskera-personal-", "", context.cacheDir).canonicalFile.also { check(it.delete() && it.mkdir()) }
        try {
            File(stage, "manifest.json").writeBytes(manifestBytes)
            manifest.list("artifacts").map { it.jsonObject.text("path") }.forEach { path ->
                require(Regex("[a-z0-9][a-z0-9.-]*\\.json").matches(path))
                File(stage, path).writeBytes(resource("identity/$path"))
            }
            val admission = repository.importPackage(stage)
            check(admission.status == AdmissionStatus.ACCEPTED) { "Práctica personal no admitida: ${admission.reasons}" }
            // B20's pinned original unit has no vocabulary rows. Offer only the
            // "Ni = yo" pair stated verbatim in its input, tied to this exact manifest.
            return object : ContentRepository by repository {
                override fun vocabulary(lesson: Lesson, stepId: String): List<VocabularyEntry> {
                    val original = repository.vocabulary(lesson, stepId)
                    if (lesson.manifestSha256 != MANIFEST_SHA || lesson.packageRef.id != "euskera.personal.identidad" ||
                        stepId != "input" || lesson.steps.singleOrNull { it.id == stepId }?.textEu?.contains("Ni") != true) return original
                    return original + VocabularyEntry("b25-personal-ni", "input", "Ni", "ni", null,
                        listOf(VocabularySense("yo", "yo")))
                }
            }
        } finally {
            check(stage.parentFile == context.cacheDir.canonicalFile && stage.name.startsWith("euskera-personal-"))
            stage.deleteRecursively()
        }
    }
}
