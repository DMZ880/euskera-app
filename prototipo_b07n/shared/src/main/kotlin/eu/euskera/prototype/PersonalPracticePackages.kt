package eu.euskera.prototype

import eu.euskera.prototype.content.*
import eu.euskera.prototype.evaluation.*
import kotlinx.serialization.json.*
import java.io.File

internal data class PersonalPackagePin(val folder: String, val dossier: String, val manifestSha: String, val dossierSha: String)

/** Host authorization list, outside untrusted packages. One failed package never authorizes or hides another. */
internal object PersonalPracticePackages {
    val pins = listOf(
        PersonalPackagePin("identity/", "checks.json", "2ee3c2eb710f842da786b2b5835937b509332cba288ed182ceaa759733eed9a4", "9d8bd19534ab13ba7b739b29574bbf15e754a7d99e1a9a7efb81afe39727a1e8"),
        PersonalPackagePin("personal-data/", "personal-data-checks.json", "da161b13bda4a9dd71481e8c72271ffd8d74c66af2a05158437c4056adcbd3ad", "dbcb5db72f7cac8d21f6e91ae53934de184003727a125852db94e763b562b60c"),
        PersonalPackagePin("personal-places/", "personal-places-checks.json", "8d640e30e911d55f42dc94fc3468a3961ea23b00c9faf6228f18d2bd27ea912a", "ef1d2172dec4f2cc29c572230d1f99ea8a6f3b3729f972d883c891ba88232d27"),
        PersonalPackagePin("personal-places-write/", "personal-places-write-checks.json", "43341bfd7f9eaae18079d524ed50b5ff43aef06493c5ca7f68e3fedf2bc617c3", "af04c3090c7a3d567d20c98a7e0941f230e02a47f781b5202a3a3592eedde9f0"),
        PersonalPackagePin("personal-hours/", "personal-hours-checks.json", "4f321deb5d65beb586b9df0160c20c3ba2fe0c6ece021e35dc61643b199f5f43", "7eadbc636b2b52964c1e809ba4c27dc7fc450cac033c126fb5ac2490b8e6052f"),
        PersonalPackagePin("personal-drinks/", "personal-drinks-checks.json", "6abfbd494944f1d088b84227be9896ed5b13e8a73f703694edd772198e6c3aee", "cfdee32384e0d5e0960a1eb0e7d559fc759b4f80f4cc06c2849f9968b3ff5073"),
        PersonalPackagePin("personal-likes/", "personal-likes-checks.json", "d98c25745280ee157be63d84d48f665d8c256135e2ba8bfc58a6b9afff9a5948", "42a5cb0a755f88f22dd0f0dc95f15391e4d8e89c2a0b14ad04dd9282153483a9"),
        PersonalPackagePin("personal-mornings/", "personal-mornings-checks.json", "e50a753f62e383ad559fa078a93cf05414530b1c30bd65748ce1781f042fa6ca", "3f7647e7dc375e1d16ed946a65f10aa9db2f8795d3d5e88e7021f13ce8e63f39"),
        PersonalPackagePin("personal-family/", "personal-family-checks.json", "019e3c19d6283eb602cb9f268db7509c35221f9e4d55bc2efe414d5bdda5d7cc", "2b2ac01756470b37e055d5ff60ee13fbb27bcfb52cb5cb735dfeec2681aaee53"),
        PersonalPackagePin("personal-weather/", "personal-weather-checks.json", "48e658dfd82f29b36a727664b68bfb593bd008c4417d6719d05116a9223d0249", "b992d977fd1f295b66a47065a0a267b867645f40943cd18efff3ae5c0236e66e"),
        PersonalPackagePin("personal-appointment/", "personal-appointment-checks.json", "f7da92f75826a6603cc240a3d31e796de093010298a39d5a9cd92a0e77e77bb6", "58a1aa7ce2c75af50638d2d5b2a8a45b81777d764e5f418a89c5ac4a0130d7b2"),
        PersonalPackagePin("bus-a2/","bus-a2-checks.json", "53985431987d702db31afdc94101eda35737909d13ba209506da2ad06749fa9a", "9426c2319758475dc6b2ca282264f7b1f94ad0693e1f104b9b038abb3a592389")
    )
    internal fun checked(pin: PersonalPackagePin, read: (String) -> ByteArray): EvidenceSnapshot {
        val MANIFEST_SHA = pin.manifestSha
        val DOSSIER_SHA = pin.dossierSha
        val dossierBytes = read(pin.dossier)
        require(sha(dossierBytes) == DOSSIER_SHA) { "PERSONAL_DOSSIER_INTEGRITY" }
        val dossier = contentJson(dossierBytes)
        dossier.fields("profile_version", "package", "manifest_sha256", "status", "professional_review",
            "provenance_note", "rights_basis_es", "sources", "corrections")
        require(dossier.text("profile_version") == "source-checked-personal-1" && dossier.text("status") == "source_checked_personal" &&
            !dossier.flag("professional_review") && dossier.text("manifest_sha256") == MANIFEST_SHA && dossier.text("rights_basis_es").isNotBlank())
        val manifestBytes = read(pin.folder + "manifest.json")
        require(sha(manifestBytes) == MANIFEST_SHA) { "PERSONAL_MANIFEST_INTEGRITY" }
        val manifest = contentJson(manifestBytes)
        val packageRef = PackageRef(manifest.text("package_id"), manifest.text("package_version"))
        require(reference(dossier.getValue("package")) == ContentRef(packageRef.id, packageRef.version))
        val sources = dossier.list("sources").map { it.jsonObject }.associateBy { it.text("id") }
        require(sources.size == dossier.list("sources").size && sources.isNotEmpty())
        sources.values.forEach { s ->
            s.fields("id", "url", "title", "locator", "checked_on", "finding_es")
            require(java.net.URI(s.text("url")).let { it.scheme == "https" && it.host in setOf("www.ikasbil.eus", "www.euskaltzaindia.eus", "www.euskadi.eus", "www.osakidetza.euskadi.eus") })
            require(s.text("locator").isNotBlank() && s.text("finding_es").isNotBlank())
        }
        val files = manifest.list("artifacts").map { it.jsonObject }.associate { it.text("path") to read(pin.folder + it.text("path")) }
        manifest.list("artifacts").map { it.jsonObject }.forEach { artifact ->
            val bytes = files.getValue(artifact.text("path"))
            require(sha(bytes) == artifact.text("sha256") && bytes.size.toLong() == artifact.getValue("bytes").jsonPrimitive.long) { "PERSONAL_ARTIFACT_INTEGRITY" }
        }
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
        return snapshot
    }

    private fun available(read: (String) -> ByteArray) = pins.mapNotNull { pin ->
        runCatching { pin to checked(pin, read) }.getOrElse {
            System.err.println("PERSONAL_PACKAGE_UNAVAILABLE:${pin.folder}")
            null
        }
    }
    /**
     * The pinned packages are verified once per authority, not on every content read: [read] serves bytes shipped
     * inside the app, which cannot change while it runs, and re-verifying all of them on each read made startup and the
     * Hoy shelf take minutes (every import, lesson list and vocabulary lookup repeated the full check of every pin).
     * Each catalog read still re-verifies its own installed package against this snapshot.
     */
    fun authority(read: (String) -> ByteArray): ContentAuthority {
        val snapshot by lazy {
            val snapshots = available(read).map { it.second }
            EvidenceSnapshot(rights = snapshots.flatMap { it.rights }, personalPractice = snapshots.flatMap { it.personalPractice })
        }
        return ContentAuthority { snapshot }
    }
    fun open(home: File, tempRoot: File, read: (String) -> ByteArray): ContentRepository {
        val repository = DirectoryContentRepository.personalPractice(File(home, "content-catalog"), authority(read))
        for ((pin, _) in available(read)) {
            // Reopening: the identical pinned package is already installed. Its manifest hash fixes every artifact, and
            // importing it again could not change what is served, only re-read the whole catalog once per package.
            val installed = runCatching {
                val manifest = contentJson(read(pin.folder + "manifest.json"))
                repository.admitted(PackageRef(manifest.text("package_id"), manifest.text("package_version"))).manifestHash
            }.getOrNull()
            if (installed == pin.manifestSha) continue
            val stage = File.createTempFile("euskera-personal-", "", tempRoot).canonicalFile
            check(stage.delete() && stage.mkdir())
            try {
                val bytes = read(pin.folder + "manifest.json")
                require(sha(bytes) == pin.manifestSha)
                val manifest = contentJson(bytes)
                File(stage, "manifest.json").writeBytes(bytes)
                manifest.list("artifacts").map { it.jsonObject.text("path") }.forEach { path ->
                    require(Regex("[a-z0-9][a-z0-9.-]*\\.json").matches(path))
                    File(stage, path).writeBytes(read(pin.folder + path))
                }
                val admission = repository.importPackage(stage)
                check(admission.status == AdmissionStatus.ACCEPTED) { "PERSONAL_PACKAGE_ADMISSION:${pin.folder}:${admission.reasons}" }
            } catch (e: Exception) {
                // Admission is still all-or-nothing for EACH package. No authority is taken from a package flag.
                System.err.println("PERSONAL_PACKAGE_IMPORT_FAILED:${pin.folder}")
            } finally {
                check(stage.parentFile == tempRoot.canonicalFile && stage.name.startsWith("euskera-personal-"))
                stage.deleteRecursively()
            }
        }
        // Filesystem hash order has no educational meaning. Keep the authored sequence on both hosts.
        val ordered = object : ContentRepository by repository {
            override fun lessons() = repository.lessons().sortedBy { lesson ->
                pins.indexOfFirst { it.manifestSha == lesson.manifestSha256 }.let { if (it < 0) Int.MAX_VALUE else it }
            }
        }
        return personalReadingVocabulary(ordered, pins.first().manifestSha)
    }
}
