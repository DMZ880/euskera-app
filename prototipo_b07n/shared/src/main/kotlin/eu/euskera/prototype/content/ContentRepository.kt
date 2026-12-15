package eu.euskera.prototype.content

import eu.euskera.prototype.readBytesLimited
import eu.euskera.prototype.LocalWav
import eu.euskera.prototype.evaluation.*
import kotlinx.serialization.json.*
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

enum class AdmissionStatus { ACCEPTED, REJECTED, QUARANTINED }
enum class AdmissionBasis { PROFESSIONAL_REVIEW, SOURCE_CHECKED_PERSONAL }
data class Admission(val status: AdmissionStatus, val reasons: List<String>, val packageRef: PackageRef? = null,
    val basis: AdmissionBasis? = null)
data class DefinitionReview(val packageRef: PackageRef, val exercise: ContentRef, val definitionSha256: String,
    val reviewerId: String, val competenceEvidenceRef: String, val reviewEvidenceRef: String)

/** Local operator authority, supplied OUTSIDE packages. There are no real approvals by default.
 * A fresh snapshot is consulted for import, open, evaluation and every journey operation.
 * The host owns authentication/protection of this source; JSON assertions are not evidence.
 */
data class MediaConsent(val packageRef: PackageRef, val artifact: ContentRef, val sha256: String, val evidenceRef: String)

data class SourceCorrection(val evidence: SourcePracticeEvidence, val explanationEs: String)
/** Exact host-supplied grant for a source-checked personal package; not a professional approval. */
data class PersonalPracticeGrant(val packageRef: PackageRef, val manifestSha256: String,
    val provenanceNote: String, val corrections: Map<ContentRef, SourceCorrection>)
data class CorrectionExplanation(val textEs: String, val references: List<String>)

data class EvidenceSnapshot(val rights: List<JsonObject> = emptyList(), val reviews: List<JsonObject> = emptyList(),
    val definitions: List<DefinitionReview> = emptyList(), val revokedPackages: Set<PackageRef> = emptySet(), val mediaConsents: Set<MediaConsent> = emptySet(),
    val personalPractice: List<PersonalPracticeGrant> = emptyList())
fun interface ContentAuthority { fun current(): EvidenceSnapshot }

interface ContentRepository {
    fun importPackage(directory: File): Admission
    fun inspect(directory: File): Admission
    fun lessons(): List<Lesson>
    fun open(packageRef: PackageRef, unit: ContentRef): Lesson
    fun exercise(lesson: Lesson, exercise: ContentRef): LessonExercise
    fun vocabulary(lesson: Lesson, stepId: String): List<VocabularyEntry> = emptyList()
    fun audio(lesson: Lesson): List<ContentRef> = emptyList()
    fun audioBytes(lesson: Lesson, media: ContentRef): ByteArray = error("UNSUPPORTED_MEDIA_PROFILE")
    fun level(lesson: Lesson): String? = null
    fun sourcePracticeNotice(lesson: Lesson): String? = null
    fun correctionExplanation(lesson: Lesson, exercise: ContentRef): CorrectionExplanation? = null
    fun evaluate(lesson: Lesson, exercise: ContentRef, original: String?, origin: ResponseOrigin): EvaluationResult
}

internal data class PackageSnapshot(val manifest: JsonObject, val files: Map<String, ByteArray>, val manifestHash: String,
    val bodies: ParsedBodies, val evidence: Map<ContentRef, EvaluationEvidence>, val personalPractice: PersonalPracticeGrant? = null) {
    val ref get() = PackageRef(manifest.text("package_id"), manifest.text("package_version"))
}
private class AdmissionFailure(val code: String) : IllegalArgumentException(code)

/** Directory-only, offline importer. No archive extraction, URL fetching, scripts or HTML.
 * Accepted snapshots are copied atomically to a private catalog; rejected/quarantined inputs
 * never enter it. Same-process writers serialize; multiple host processes are unsupported.
 */
class DirectoryContentRepository private constructor(private val catalog: File, private val authority: ContentAuthority,
    private val reserved: Boolean, private val otherCatalog: File, private val allowPersonalPractice: Boolean = false) : ContentRepository {
    constructor(catalog: File, authority: ContentAuthority = ContentAuthority { EvidenceSnapshot() },
        reservedCatalog: File = File(catalog.parentFile, "reserved-assessments")) : this(catalog, authority, false, reservedCatalog)
    companion object {
        fun personalPractice(catalog: File, authority: ContentAuthority,
            reservedCatalog: File = File(catalog.parentFile, "reserved-assessments")) =
            DirectoryContentRepository(catalog, authority, false, reservedCatalog, true)
        internal fun reserved(catalog: File, practiceCatalog: File, authority: ContentAuthority) = DirectoryContentRepository(catalog, authority, true, practiceCatalog)
        private val writerLock = Any()
        const val MANIFEST_LIMIT = 256 * 1024
        const val ARTIFACT_LIMIT = 4 * 1024 * 1024
        const val TOTAL_LIMIT = 16 * 1024 * 1024
        private val device = Regex("(?:con|prn|aux|nul|com[1-9]|lpt[1-9])")
    }
    private fun safePath(path: String): Boolean = path != "manifest.json" && path.split('/').all { part ->
        Regex("[a-z0-9][a-z0-9_.-]*").matches(part) && !part.endsWith('.') && !device.matches(part.substringBefore('.'))
    }
    /** [file] was already checked by [ContentFiles.verify] (canonical path, no link) while walking the inventory. */
    private fun bytes(file: File, limit: Int): ByteArray {
        require(file.isFile) { "FILE_LINK_OR_TYPE" }
        require(file.length() in 1..limit.toLong()) { "FILE_SIZE" }
        return file.inputStream().use { it.readBytesLimited(limit) }
    }
    private fun read(directory: File): Map<String, ByteArray> {
        val root = directory.absoluteFile
        ContentFiles.verify(root) // canonical path and no link: resolving it again on Windows costs as much as the read
        require(root.isDirectory) { "ROOT_LINK_OR_TYPE" }
        val files = linkedMapOf<String, ByteArray>()
        var entries = 0
        var total = 0L
        fun walk(dir: File, prefix: String) {
            val children = dir.listFiles() ?: error("INVENTORY_READ")
            require(children.size <= 256) { "INVENTORY_LIMIT" }
            children.sortedBy { it.name }.forEach { file ->
                require(++entries <= 256) { "INVENTORY_LIMIT" }
                ContentFiles.verify(file) // the INVENTORY_LINK check: canonical path and no link
                val path = prefix + file.name
                require(path == "manifest.json" || safePath(path)) { "PATH" }
                if (file.isDirectory) walk(file, "$path/") else {
                    val b = bytes(file, if (path == "manifest.json") MANIFEST_LIMIT else ARTIFACT_LIMIT)
                    total += b.size; require(total <= TOTAL_LIMIT + MANIFEST_LIMIT) { "TOTAL_SIZE" }
                    files[path] = b
                }
            }
        }
        walk(root, "")
        require("manifest.json" in files) { "MANIFEST_MISSING" }
        return files
    }
    private fun validate(files: Map<String, ByteArray>): Pair<Admission, PackageSnapshot?> {
        val m = contentJson(files.getValue("manifest.json"))
        validateSchema(m, manifestSchema)
        require(m.text("package_version").substringBefore('.') == "1") { "PACKAGE_VERSION" }
        exactDate(m.text("created_at"))
        val ref = PackageRef(m.text("package_id"), m.text("package_version"))
        val manifestHash = digest(files.getValue("manifest.json"))
        val artifacts = m.list("artifacts").map { it.jsonObject }
        require(artifacts.size <= 100 && artifacts.map { it.text("id") }.distinct().size == artifacts.size) { "ARTIFACT_IDS" }
        val objectives = m.list("objectives").map { it.jsonObject.text("id") }
        require(objectives.distinct().size == objectives.size) { "OBJECTIVE_IDS" }
        val byId = artifacts.associateBy { it.text("id") }
        val paths = artifacts.map { it.text("path") }
        require(paths.distinct().size == paths.size && paths.all(::safePath)) { "PATH" }
        require(files.keys == paths.toSet() + "manifest.json") { "INVENTORY_UNDECLARED_OR_MISSING" }
        require(paths.sumOf { files.getValue(it).size.toLong() } <= TOTAL_LIMIT) { "TOTAL_SIZE" }
        fun resolve(r: ContentRef, kind: String): JsonObject = byId.getValue(r.id).also {
            require(it.text("version") == r.version && it.text("kind") == kind) { "REFERENCE_VERSION_OR_KIND" }
        }
        val roots = m.list("units").map { reference(it) }
        roots.forEach { resolve(it, "unit") }
        val graph = linkedMapOf<String, List<String>>()
        val blocked = linkedSetOf<String>()
        val rejected = linkedSetOf<String>()
        val trust = authority.current()
        val personal = if (allowPersonalPractice && !reserved && m.text("audience") == "practice")
            trust.personalPractice.singleOrNull { it.packageRef == ref && it.manifestSha256 == manifestHash && it.provenanceNote.isNotBlank() } else null
        if (personal != null) require(m.list("objectives").all { it.jsonObject.strings("skills") == listOf("reading") } &&
            artifacts.none { it.text("kind") in setOf("media", "transcript") }) { "PERSONAL_READING_ONLY" }
        if (ref in trust.revokedPackages || m.text("release_state") == "withdrawn") rejected.add("WITHDRAWN")
        if (m.text("release_state") != "candidate") blocked.add("DRAFT")
        if (m.text("level_status") != "reviewed" && personal == null) blocked.add("LEVEL")
        // Purpose is enforced by separate capabilities; neither profile offers indexing/distribution.
        if (m.text("audience") != if (reserved) "reserved_assessment" else "practice") blocked.add("AUDIENCE")
        if (reserved) require(m.text("level") == "A1") { "ASSESSMENT_LEVEL" }
        artifacts.forEach { a ->
            val id = a.text("id")
            require(a.text("version").substringBefore('.') == "1") { "ARTIFACT_VERSION" }
            val data = files.getValue(a.text("path"))
            require(data.size == a.getValue("bytes").jsonPrimitive.int && digest(data) == a.text("sha256")) { "HASH_OR_SIZE:$id" }
            require(a.strings("objective_ids").all { it in objectives }) { "OBJECTIVE_REFERENCE" }
            if (a.text("kind") == "media") {
                val media = a.getValue("media").jsonObject
                require(media.text("mime") == "audio/wav" && a.text("path").endsWith(".wav") &&
                    media["transcript"] == JsonNull && media.text("origin") in setOf("human", "synthetic") && a.list("relations").isEmpty()) { "UNSUPPORTED_MEDIA_PROFILE" }
                LocalWav.validate(data)
                if (media.text("origin") == "human") {
                    val consent = media["consent_evidence_ref"] as? JsonPrimitive
                    if (consent == null || MediaConsent(ref, ContentRef(id, a.text("version")), a.text("sha256"), consent.content) !in trust.mediaConsents) blocked.add("MEDIA_CONSENT:$id")
                } else require(media["consent_evidence_ref"] == JsonNull) { "SYNTHETIC_CONSENT" }
            } else require(a["media"] == JsonNull && a.text("kind") != "transcript") { "UNSUPPORTED_MEDIA_PROFILE" }
            val relations = a.list("relations").map { it.jsonObject }
            relations.forEach { resolve(reference(it.getValue("target")), it.text("role")) }
            graph[id] = relations.map { reference(it.getValue("target")).id }
            val roles = relations.map { it.text("role") }.toSet()
            require(a.text("kind") != "unit" || "exercise" in roles) { "UNIT_EMPTY" }
            require(a.text("kind") != "exercise" || roles.containsAll(setOf("solution", "variant", "rubric"))) { "EXERCISE_LINKS" }
            val source = a.getValue("source").jsonObject
            val rights = a.getValue("rights").jsonObject
            val review = a.getValue("review").jsonObject
            require(source.text("kind") != "generated_ai" || source["generation"] != JsonNull) { "GENERATION_MISSING" }
            if (source["generation"] != JsonNull) {
                val g = source.getValue("generation").jsonObject
                if ((g["revision"] == JsonNull || g.list("missing_evidence").isNotEmpty()) && personal == null) blocked.add("GENERATION:$id")
            }
            if (rights.text("status") == "denied" || review.text("status") == "rejected") rejected.add("DENIED:$id")
            if (rights.text("status") != "verified" || source["rights_holder"] == JsonNull || rights["license_or_permission"] == JsonNull ||
                rights["evidence_ref"] == JsonNull || rights.list("missing_evidence").isNotEmpty() || rightsRecord(m, a) !in trust.rights) blocked.add("RIGHTS:$id")
            if ("consult" !in rights.strings("allowed_actions")) blocked.add("ACTION:$id")
            if (review["reviewed_at"] != JsonNull) exactDate(review.text("reviewed_at"))
            if (personal != null) {
                require(review.text("status") == "pending" && review["reviewer_id"] == JsonNull && review["reviewed_at"] == JsonNull) { "PERSONAL_NOT_PROFESSIONAL" }
            } else if (review.text("status") != "validated" || listOf("reviewer_id", "reviewed_at", "evidence_ref").any { review[it] == JsonNull } ||
                review.list("missing_evidence").isNotEmpty() || reviewRecord(m, a) !in trust.reviews) blocked.add("REVIEW:$id")
        }
        val visited = mutableSetOf<String>(); val active = mutableSetOf<String>()
        fun visit(id: String) {
            require(id !in active) { "REFERENCE_CYCLE" }
            if (!visited.add(id)) return
            active.add(id); graph.getValue(id).forEach(::visit); active.remove(id)
        }
        roots.forEach { visit(it.id) }; require(visited == byId.keys) { "REFERENCE_ORPHAN" }
        if (m.text("audience") != if (reserved) "reserved_assessment" else "practice") {
            return Admission(if (rejected.isNotEmpty()) AdmissionStatus.REJECTED else AdmissionStatus.QUARANTINED,
                listOf("AUDIENCE"), ref) to null
        }
        val bodies = parseBodies(m, files)
        val evidence = linkedMapOf<ContentRef, EvaluationEvidence>()
        bodies.exercises.forEach { (exerciseRef, exercise) ->
            if (personal != null) {
                val correction = personal.corrections[exerciseRef]
                if (correction == null || correction.evidence.definitionSha256 != DeterministicEvaluator.fingerprint(exercise.content) ||
                    correction.explanationEs.isBlank() || correction.evidence.references.isEmpty() ||
                    exercise.content.closedAnswerSet) blocked.add("SOURCE_CHECK:${exerciseRef.id}")
                else if (!exercise.humanReview) {
                    val diagnostic = DeterministicEvaluator.evaluateSourcePractice(exercise.content, null, ResponseOrigin.USER, correction.evidence)
                    if (diagnostic.reason != "missing_response") blocked.add("SOURCE_CHECK:${exerciseRef.id}")
                }
            } else if (!exercise.humanReview) {
                val review = byId.getValue(exerciseRef.id).getValue("review").jsonObject
                val fingerprint = DeterministicEvaluator.fingerprint(exercise.content)
                val record = trust.definitions.singleOrNull { it.packageRef == ref && it.exercise == exerciseRef && it.definitionSha256 == fingerprint &&
                    it.reviewerId == (review["reviewer_id"] as? JsonPrimitive)?.content && it.reviewEvidenceRef == (review["evidence_ref"] as? JsonPrimitive)?.content && it.competenceEvidenceRef.isNotBlank() }
                if (record == null) blocked.add("DEFINITION_REVIEW:${exerciseRef.id}") else evidence[exerciseRef] = EvaluationEvidence(fingerprint,
                    "${if (reserved) "b18:reserved_assessment" else "b12:consult:practice"}:${ref.id}:${ref.version}:$manifestHash", record.reviewerId, record.competenceEvidenceRef, record.reviewEvidenceRef)
            }
        }
        if (reserved) validateAssessmentBodies(m, bodies)
        val status = if (rejected.isNotEmpty()) AdmissionStatus.REJECTED else if (blocked.isNotEmpty()) AdmissionStatus.QUARANTINED else AdmissionStatus.ACCEPTED
        return Admission(status, rejected.toList() + blocked, ref, if (status != AdmissionStatus.ACCEPTED) null else
            if (personal != null) AdmissionBasis.SOURCE_CHECKED_PERSONAL else AdmissionBasis.PROFESSIONAL_REVIEW) to
            PackageSnapshot(m, files, manifestHash, bodies, evidence, personal)
    }
    private fun checked(directory: File): Pair<Admission, PackageSnapshot?> = try { validate(read(directory)) }
        catch (e: Exception) { Admission(AdmissionStatus.REJECTED, listOf(if (reserved) "INVALID_RESERVED_PACKAGE" else "INVALID:invalid")) to null }
    override fun inspect(directory: File): Admission = checked(directory).first
    private fun slot(ref: PackageRef) = File(catalog, digest((ref.id + "\n" + ref.version).toByteArray(Charsets.UTF_8)))
    private fun checkCatalog() {
        require(catalog.absoluteFile == catalog.canonicalFile) { "CATALOG_LINK" }
        require(catalog.mkdirs() || catalog.isDirectory) { "CATALOG_DIRECTORY" }
        ContentFiles.verify(catalog)
    }
    override fun importPackage(directory: File): Admission = synchronized(writerLock) {
        val (admission, snapshot) = checked(directory)
        if (admission.status != AdmissionStatus.ACCEPTED || snapshot == null) return@synchronized admission
        try {
            checkCatalog()
            val installed = catalog.listFiles()?.filter { Regex("[a-f0-9]{64}").matches(it.name) } ?: error("CATALOG_READ")
            // Both partition writers use the same lock. Compare even revoked historical snapshots:
            // changing audience, IDs or package version must not launder a known item.
            val incoming = isolationSignatures(snapshot.manifest, snapshot.files, snapshot.bodies)
            partitionDirectories(otherCatalog).forEach { old ->
                val oldFiles = read(old); val oldManifest = contentJson(oldFiles.getValue("manifest.json"))
                val signatures = isolationSignatures(oldManifest, oldFiles, parseBodies(oldManifest, oldFiles))
                require(incoming.values.flatten().toSet().intersect(signatures.values.flatten().toSet()).isEmpty()) { "PARTITION_OVERLAP" }
            }
            if (reserved) installed.forEach { old ->
                val oldFiles = read(old); val oldManifest = contentJson(oldFiles.getValue("manifest.json"))
                val previous = isolationSignatures(oldManifest, oldFiles, parseBodies(oldManifest, oldFiles))
                incoming.forEach { (id, hashes) -> previous.forEach { (oldId, oldHashes) ->
                    require(id == oldId || hashes.intersect(oldHashes).isEmpty()) { "RENAMED_ASSESSMENT_ITEM" }
                } }
            }
            require(installed.size < 100 || slot(snapshot.ref).exists()) { "CATALOG_LIMIT" }
            // Version identity survives process restart and applies across package revisions.
            installed.forEach { previous ->
                val oldFiles = read(previous)
                val old = contentJson(oldFiles.getValue("manifest.json"))
                if (old.text("package_id") == snapshot.ref.id) {
                    if (old.text("package_version") == snapshot.ref.version) require(oldFiles.keys == snapshot.files.keys && oldFiles.all { (p, b) -> b.contentEquals(snapshot.files.getValue(p)) }) { "IMMUTABLE_PACKAGE" }
                    val oldArtifacts = old.list("artifacts").map { it.jsonObject }.associateBy { it.text("id") to it.text("version") }
                    snapshot.manifest.list("artifacts").forEach { raw -> raw.jsonObject.let { a ->
                        oldArtifacts[a.text("id") to a.text("version")]?.let { before -> require(before.text("sha256") == a.text("sha256")) { "IMMUTABLE_ARTIFACT" } }
                    } }
                }
            }
            val target = slot(snapshot.ref)
            if (!target.exists()) {
                val staging = File(catalog, ".staging-${UUID.randomUUID()}")
                require(staging.mkdir())
                try {
                    snapshot.files.forEach { (path, data) ->
                        val file = File(staging, path); val parent = requireNotNull(file.parentFile)
                        require(parent.mkdirs() || parent.isDirectory)
                        FileOutputStream(file).use { it.write(data); it.fd.sync() }
                    }
                    require(staging.renameTo(target)) { "CATALOG_COMMIT" }
                } finally {
                    if (staging.exists()) {
                        ContentFiles.verify(staging)
                        require(staging.canonicalFile.parentFile == catalog.canonicalFile && staging.name.startsWith(".staging-"))
                        staging.deleteRecursively()
                    }
                }
            }
            admission
        } catch (e: Exception) { Admission(AdmissionStatus.REJECTED, listOf(if (reserved) "RESERVED_CATALOG_REJECTED" else "CATALOG:operación no disponible"), snapshot.ref) }
    }
    internal fun admitted(ref: PackageRef): PackageSnapshot {
        val (admission, snapshot) = checked(slot(ref))
        if (admission.status != AdmissionStatus.ACCEPTED || snapshot?.ref != ref) throw AdmissionFailure("CONTENT_UNAVAILABLE:${admission.status}")
        return snapshot
    }
    override fun open(packageRef: PackageRef, unit: ContentRef): Lesson {
        check(!reserved) { "ASSESSMENT_ONLY" }
        return lesson(admitted(packageRef), unit)
    }
    private fun lesson(p: PackageSnapshot, unit: ContentRef): Lesson {
        val (title, steps) = p.bodies.units.getValue(unit)
        val objectives = p.manifest.list("objectives").associate { it.jsonObject.let { o -> o.text("id") to o.strings("skills") } }
        val artifacts = p.manifest.list("artifacts").associate { it.jsonObject.let { a -> reference(buildJsonObject { put("id", a.getValue("id")); put("version", a.getValue("version")) }) to a } }
        val skills = steps.filter { it.exercise != null }.associate { step ->
            step.id to artifacts.getValue(step.exercise!!).strings("objective_ids").flatMap { objectives.getValue(it) }.toSet()
        }
        return Lesson(p.ref, p.manifestHash, unit, title, steps, p.bodies.planning[unit], skills)
    }
    override fun lessons(): List<Lesson> {
        check(!reserved) { "ASSESSMENT_ONLY" }
        if (!catalog.exists()) return emptyList()
        ContentFiles.verify(catalog)
        require(catalog.absoluteFile == catalog.canonicalFile) { "CATALOG_LINK" }
        val entries = catalog.listFiles() ?: error("CATALOG_READ")
        require(entries.size <= 256) { "CATALOG_LIMIT" }
        return entries.filter { Regex("[a-f0-9]{64}").matches(it.name) }.sortedBy { it.name }.flatMap { dir ->
            val (admission, p) = checked(dir)
            if (admission.status != AdmissionStatus.ACCEPTED || p == null || slot(p.ref) != dir) emptyList() else
                p.bodies.units.keys.map { unit -> lesson(p, unit) }
        }
    }
    private fun forLesson(lesson: Lesson): PackageSnapshot = admitted(lesson.packageRef).also {
        check(!reserved) { "ASSESSMENT_ONLY" }
        require(it.manifestHash == lesson.manifestSha256 && lesson.unit in it.bodies.units) { "LESSON_IDENTITY" }
    }
    override fun exercise(lesson: Lesson, exercise: ContentRef): LessonExercise {
        val p = forLesson(lesson)
        require(p.bodies.units.getValue(lesson.unit).second.any { it.exercise == exercise }) { "EXERCISE_OUTSIDE_UNIT" }
        return p.bodies.exercises.getValue(exercise)
    }
    override fun vocabulary(lesson: Lesson, stepId: String): List<VocabularyEntry> {
        val p = forLesson(lesson) // Renew admission and hash before exposing any sense.
        require(p.bodies.units.getValue(lesson.unit).second.any { it.id == stepId }) { "VOCAB_STEP_OUTSIDE_UNIT" }
        return p.bodies.vocabulary.getValue(lesson.unit).filter { it.stepId == stepId }
    }
    private fun linkedAudio(p: PackageSnapshot, lesson: Lesson): List<ContentRef> {
        val owners = setOf(lesson.unit) + p.bodies.units.getValue(lesson.unit).second.mapNotNull { it.exercise }
        return p.manifest.list("artifacts").map { it.jsonObject }.filter { ContentRef(it.text("id"), it.text("version")) in owners }
            .flatMap { it.list("relations") }.map { it.jsonObject }.filter { it.text("role") == "media" }
            .map { reference(it.getValue("target")) }.distinct()
    }
    override fun audio(lesson: Lesson): List<ContentRef> = linkedAudio(forLesson(lesson), lesson)
    override fun audioBytes(lesson: Lesson, media: ContentRef): ByteArray {
        val p = forLesson(lesson) // Renew rights, review, consent, paths, sizes and hashes at each use.
        require(media in linkedAudio(p, lesson)) { "MEDIA_OUTSIDE_UNIT" }
        val artifact = p.manifest.list("artifacts").map { it.jsonObject }.single { it.text("id") == media.id && it.text("version") == media.version }
        return p.files.getValue(artifact.text("path")).copyOf().also { LocalWav.validate(it) }
    }
    override fun evaluate(lesson: Lesson, exercise: ContentRef, original: String?, origin: ResponseOrigin): EvaluationResult {
        val p = forLesson(lesson)
        require(p.bodies.units.getValue(lesson.unit).second.any { it.exercise == exercise })
        val e = p.bodies.exercises.getValue(exercise)
        if (p.personalPractice != null && !e.humanReview)
            return DeterministicEvaluator.evaluateSourcePractice(e.content, original, origin, p.personalPractice.corrections.getValue(exercise).evidence)
        return DeterministicEvaluator.evaluate(e.content, original, origin, if (e.humanReview) null else p.evidence.getValue(exercise))
    }
    override fun level(lesson: Lesson): String = forLesson(lesson).manifest.text("level")
    override fun sourcePracticeNotice(lesson: Lesson): String? {
        val snapshot = forLesson(lesson)
        return snapshot.personalPractice?.let {
            "Práctica personal contrastada con fuentes · sin revisión profesional · nivel editorial ${snapshot.manifest.text("level")} propuesto. No es una evaluación reservada."
        }
    }
    override fun correctionExplanation(lesson: Lesson, exercise: ContentRef): CorrectionExplanation? =
        forLesson(lesson).personalPractice?.corrections?.get(exercise)?.let { CorrectionExplanation(it.explanationEs, it.evidence.references) }
    internal fun reservedSnapshots(): List<PackageSnapshot> {
        check(reserved)
        return partitionDirectories(catalog).mapNotNull { dir ->
            val (a, p) = checked(dir)
            p?.takeIf { a.status == AdmissionStatus.ACCEPTED && slot(it.ref) == dir }
        }
    }
}

private fun partitionDirectories(root: File): List<File> {
    if (!root.exists()) return emptyList()
    ContentFiles.verify(root)
    val entries = requireNotNull(root.listFiles()); require(entries.size <= 256)
    return entries.filter { Regex("[a-f0-9]{64}").matches(it.name) }.sortedBy { it.name }
}

/** B09 exact record shapes, including all reviewed context, not just the artifact hash. */
internal fun rightsRecord(m: JsonObject, a: JsonObject): JsonObject = buildJsonObject {
    put("package_id", m.getValue("package_id")); put("package_version", m.getValue("package_version"))
    listOf("id", "version", "sha256", "source").forEach { put(if (it == "id") "artifact_id" else it, a.getValue(it)) }
    put("rights_holder", a.getValue("source").jsonObject.getValue("rights_holder"))
    val rights = a.getValue("rights").jsonObject
    listOf("license_or_permission", "scope", "allowed_actions", "evidence_ref").forEach { put(it, rights.getValue(it)) }
}
internal fun reviewRecord(m: JsonObject, a: JsonObject): JsonObject = buildJsonObject {
    listOf("package_id", "package_version", "language", "variety", "level", "objectives", "audience").forEach { put(it, m.getValue(it)) }
    listOf("id", "version", "sha256", "kind", "media", "objective_ids", "relations").forEach { put(if (it == "id") "artifact_id" else it, a.getValue(it)) }
    val review = a.getValue("review").jsonObject
    listOf("reviewer_id", "reviewed_at", "evidence_ref").forEach { put(it, review.getValue(it)) }
}
