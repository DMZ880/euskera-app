package eu.euskera.prototype.content

import eu.euskera.prototype.*
import eu.euskera.prototype.evaluation.*
import kotlinx.serialization.json.*
import java.io.File
import java.util.UUID

/** Shared JVM/Android technical fixtures. All positive permissions/reviews are hypothetical,
 * made in memory for tests ONLY. No authority register is written or packaged in the app.
 */
object ContentScenarios {
    val names = listOf("pilotQuarantine", "admissionAndSnapshot", "missingAuthority", "pendingAndDenied", "schemaAndVersions",
        "hashAndSize", "references", "inventoryAndPaths", "bodySyntax", "bodyLinksAndPhases", "reviewBinding", "definitionReview",
        "immutableVersions", "revocation", "deterministicEvaluation", "journeyAndReopen", "journeyGuards", "historyWithoutContent",
        "checkpointReplay", "b11Unicode", "b10RollbackAndBackup", "audioAdmission", "audioAuthority", "audioConsent", "audioFormats", "audioIntegrity", "audioRevocation")
    private val packageRef = PackageRef("euskera.demo.presentarse", "1.0.0")
    private val unit = ContentRef("b12.demo.unit", "1.0.0")
    private fun id(name: String) = UUID.nameUUIDFromBytes(name.toByteArray(Charsets.UTF_8)).toString()
    private fun JsonObject.with(key: String, value: JsonElement) = JsonObject(this + (key to value))
    private fun JsonObject.withText(key: String, value: String) = with(key, JsonPrimitive(value))
    private fun requireFailure(block: () -> Unit) { check(runCatching(block).isFailure) { "Expected failure" } }
    private class Fixture(val root: File, pilot: Map<String, ByteArray>) {
        val source = File(root, "source").apply { mkdirs() }
        val catalog = File(root, "catalog")
        var trust = EvidenceSnapshot()
        val repo = DirectoryContentRepository(catalog, ContentAuthority { trust })
        init { pilot.forEach { (name, bytes) -> File(source, name).writeBytes(bytes) }; candidate(); approve() }
        fun manifest() = contentJson(File(source, "manifest.json").readBytes())
        fun writeManifest(m: JsonObject) = File(source, "manifest.json").writeText(m.toString(), Charsets.UTF_8)
        fun editManifest(change: (JsonObject) -> JsonObject) = writeManifest(change(manifest()))
        fun editArtifacts(change: (JsonObject) -> JsonObject) = editManifest { m -> m.with("artifacts", JsonArray(m.list("artifacts").map { change(it.jsonObject) })) }
        fun editBody(name: String, change: (JsonObject) -> JsonObject) {
            val f = File(source, "$name.json"); f.writeText(change(contentJson(f.readBytes())).toString(), Charsets.UTF_8)
            editArtifacts { a -> if (a.text("path") != f.name) a else a.withText("sha256", digest(f.readBytes())).with("bytes", JsonPrimitive(f.length())) }
        }
        private fun candidate() {
            editManifest { it.withText("release_state", "candidate").withText("level_status", "reviewed") }
            editArtifacts { a -> a.with("source", obj("kind" to str("original"), "locator" to str("test-only"), "authors" to JsonArray(listOf(str("test.author"))), "rights_holder" to str("test.holder"), "generation" to JsonNull))
                .with("rights", obj("status" to str("verified"), "license_or_permission" to str("hypothetical-test-permission"), "scope" to str("private"), "allowed_actions" to JsonArray(listOf(str("consult"))), "evidence_ref" to str("test.rights"), "missing_evidence" to JsonArray(emptyList())))
                .with("review", obj("status" to str("validated"), "reviewer_id" to str("test.reviewer"), "reviewed_at" to str("2026-12-04T12:00:00Z"), "evidence_ref" to str("test.review"), "missing_evidence" to JsonArray(emptyList()))) }
        }
        fun approve() {
            val m = manifest(); val artifacts = m.list("artifacts").map { it.jsonObject }
            val files = artifacts.associate { it.text("path") to File(source, it.text("path")).readBytes() }
            val definitions = parseBodies(m, files).exercises.filterValues { !it.humanReview }.map { (r, e) ->
                DefinitionReview(PackageRef(m.text("package_id"), m.text("package_version")), r, DeterministicEvaluator.fingerprint(e.content), "test.reviewer", "test.competence", "test.review")
            }
            trust = EvidenceSnapshot(artifacts.map { rightsRecord(m, it) }, artifacts.map { reviewRecord(m, it) }, definitions)
        }
        fun addAudio(origin: String = "synthetic") {
            val bytes = Wav.tone(1); File(source, "reference.wav").writeBytes(bytes)
            val m = manifest(); val template = m.list("artifacts").first().jsonObject
            val media = template.withText("id", "b13.demo.audio").withText("kind", "media").withText("path", "reference.wav")
                .withText("sha256", digest(bytes)).with("bytes", JsonPrimitive(bytes.size)).with("relations", JsonArray(emptyList()))
                .with("media", obj("mime" to str("audio/wav"), "origin" to str(origin), "transcript" to JsonNull,
                    "consent_evidence_ref" to if (origin == "human") str("test.consent") else JsonNull))
            val relation = obj("role" to str("media"), "target" to obj("id" to str("b13.demo.audio"), "version" to str("1.0.0")))
            val artifacts = m.list("artifacts").map { raw -> raw.jsonObject.let { a ->
                if (a.text("kind") == "unit") a.with("relations", JsonArray(a.list("relations") + relation)) else a
            } } + media
            writeManifest(m.with("artifacts", JsonArray(artifacts))); approve()
        }
        fun changeAudio(bytes: ByteArray) {
            File(source, "reference.wav").writeBytes(bytes)
            editArtifacts { a -> if (a.text("kind") == "media") a.withText("sha256", digest(bytes)).with("bytes", JsonPrimitive(bytes.size)) else a }
            approve()
        }
        fun accept(): Lesson {
            val admission = repo.importPackage(source); check(admission.status == AdmissionStatus.ACCEPTED) { admission.toString() }
            return repo.open(PackageRef(manifest().text("package_id"), manifest().text("package_version")), unit)
        }
        fun status(expected: AdmissionStatus) { val a = repo.inspect(source); check(a.status == expected) { a.toString() } }
        fun stamp(n: Int) = EventStamp(id("event$n"), id("entity$n"), id("device"), n.toLong(), "2026-12-04T12:00:00Z", "2026-12-04T12:00:00Z")
    }

    fun run(name: String, root: File, pilot: Map<String, ByteArray>, schema: ByteArray? = null, frozenV1: String? = null) {
        check(name in names); check(root.mkdirs() || root.isDirectory)
        if (name == "pilotQuarantine") {
            val source = File(root, "unmodified").apply { mkdirs() }
            pilot.forEach { (path, data) -> File(source, path).writeBytes(data) }
            val catalog = File(root, "catalog")
            val repo = DirectoryContentRepository(catalog)
            check(repo.inspect(source).status == AdmissionStatus.QUARANTINED)
            check(repo.importPackage(source).status == AdmissionStatus.QUARANTINED && !catalog.exists())
            requireFailure { repo.open(packageRef, unit) }
            schema?.let { check(Json.parseToJsonElement(it.toString(Charsets.UTF_8)) == manifestSchema) }
            return
        }
        val f = Fixture(root, pilot)
        fun case(label: String, test: (Fixture) -> Unit) = test(Fixture(File(root, label).apply { mkdirs() }, pilot))
        when (name) {
            "audioAdmission" -> {
                f.addAudio(); val lesson = f.accept()
                val media = ContentRef("b13.demo.audio", "1.0.0")
                check(f.repo.audio(lesson) == listOf(media))
                check(f.repo.audioBytes(lesson, media).contentEquals(Wav.tone(1)))
                val first = f.repo.audioBytes(lesson, media); first[0] = 0
                check(f.repo.audioBytes(lesson, media)[0] != 0.toByte())
                requireFailure { f.repo.audioBytes(lesson, ContentRef("outside.audio", "1.0.0")) }
            }
            "audioAuthority" -> {
                f.addAudio(); f.trust = EvidenceSnapshot(); f.status(AdmissionStatus.QUARANTINED)
                check(f.repo.importPackage(f.source).status == AdmissionStatus.QUARANTINED && !f.catalog.exists())
                f.approve(); f.editArtifacts { a -> if (a.text("kind") == "media") a.with("rights", a.getValue("rights").jsonObject.withText("status", "denied")) else a }
                f.status(AdmissionStatus.REJECTED)
            }
            "audioConsent" -> {
                f.addAudio("human"); f.status(AdmissionStatus.QUARANTINED)
                f.trust = f.trust.copy(mediaConsents = setOf(MediaConsent(packageRef, ContentRef("b13.demo.audio", "1.0.0"), digest(Wav.tone(1)), "test.consent")))
                val lesson = f.accept(); check(f.repo.audio(lesson).size == 1)
                f.trust = f.trust.copy(mediaConsents = emptySet())
                requireFailure { f.repo.audioBytes(lesson, ContentRef("b13.demo.audio", "1.0.0")) }
            }
            "audioFormats" -> {
                for ((i, bytes) in listOf(Wav.tone(1).also { it[22] = 2 }, Wav.tone(1).also { it[34] = 8 }, Wav.tone(1).copyOf(100), ByteArray(LocalWav.LIMIT + 1)).withIndex()) case("format$i") { c ->
                    c.addAudio(); c.changeAudio(bytes); c.status(AdmissionStatus.REJECTED)
                }
                case("mime") { c -> c.addAudio(); c.editArtifacts { a -> if (a.text("kind") == "media") a.with("media", a.getValue("media").jsonObject.withText("mime", "audio/mpeg")) else a }; c.status(AdmissionStatus.REJECTED) }
                case("transcript") { c -> c.addAudio(); c.editArtifacts { a -> if (a.text("kind") == "media") a.with("media", a.getValue("media").jsonObject.with("transcript", obj("id" to str("other.transcript"), "version" to str("1.0.0")))) else a }; c.status(AdmissionStatus.REJECTED) }
            }
            "audioIntegrity" -> {
                f.addAudio(); val lesson = f.accept()
                val media = ContentRef("b13.demo.audio", "1.0.0")
                File(f.source, "reference.wav").writeBytes(Wav.tone(2)) // Source change cannot replace the admitted snapshot.
                check(f.repo.audioBytes(lesson, media).contentEquals(Wav.tone(1)))
                f.status(AdmissionStatus.REJECTED)
                val installed = f.catalog.listFiles()!!.single()
                File(installed, "reference.wav").writeBytes(Wav.tone(2))
                requireFailure { f.repo.audioBytes(lesson, media) }
            }
            "audioRevocation" -> {
                f.addAudio(); val lesson = f.accept(); val media = ContentRef("b13.demo.audio", "1.0.0")
                f.trust = f.trust.copy(revokedPackages = setOf(packageRef))
                requireFailure { f.repo.audio(lesson) }; requireFailure { f.repo.audioBytes(lesson, media) }
            }
            "admissionAndSnapshot" -> {
                val lesson = f.accept()
                check(f.repo.importPackage(f.source).status == AdmissionStatus.ACCEPTED)
                File(f.source, "gap.json").writeText("changed after admission")
                check(f.repo.open(packageRef, unit) == lesson)
                check(f.catalog.listFiles()!!.size == 1)
            }
            "missingAuthority" -> {
                f.trust = EvidenceSnapshot(); f.status(AdmissionStatus.QUARANTINED)
                check(f.repo.importPackage(f.source).status == AdmissionStatus.QUARANTINED && !f.catalog.exists())
                File(f.source, "authority.json").writeText("{}")
                f.status(AdmissionStatus.REJECTED)
            }
            "pendingAndDenied" -> {
                for ((field, value) in listOf("rights" to "pending", "review" to "pending", "rights" to "denied", "review" to "rejected")) case("$field-$value") { c ->
                    c.editArtifacts { a -> a.with(field, a.getValue(field).jsonObject.withText("status", value)) }
                    c.status(if (value in listOf("denied", "rejected")) AdmissionStatus.REJECTED else AdmissionStatus.QUARANTINED)
                }
            }
            "schemaAndVersions" -> {
                for (field in listOf("schema_version", "package_version")) case(field) { c -> c.editManifest { it.withText(field, "2.0.0") }; c.status(AdmissionStatus.REJECTED) }
                case("missing") { c -> c.editArtifacts { JsonObject(it - "review") }; c.status(AdmissionStatus.REJECTED) }
                case("unknown") { c -> c.editManifest { it.withText("script", "run") }; c.status(AdmissionStatus.REJECTED) }
                case("duplicate") { c -> val file = File(c.source, "manifest.json"); file.writeText(file.readText().replaceFirst("{", "{\"title\":\"duplicate\",")); c.status(AdmissionStatus.REJECTED) }
                case("utf8") { c -> File(c.source, "manifest.json").writeBytes(byteArrayOf(0xc3.toByte(), 0x28)); c.status(AdmissionStatus.REJECTED) }
                case("nfc") { c -> c.editManifest { it.withText("title", "n\u0303") }; c.status(AdmissionStatus.REJECTED) }
                case("date") { c -> c.editManifest { it.withText("created_at", "2026-02-31T12:00:00Z") }; c.status(AdmissionStatus.REJECTED) }
            }
            "hashAndSize" -> {
                case("hash") { c -> val file = File(c.source, "gap.json"); file.writeText(file.readText().replace("prompt_es", "prompt_en")); c.status(AdmissionStatus.REJECTED) }
                case("size") { c -> c.editArtifacts { it.with("bytes", JsonPrimitive(1)) }; c.status(AdmissionStatus.REJECTED) }
                case("limit") { c -> File(c.source, "gap.json").writeBytes(ByteArray(DirectoryContentRepository.ARTIFACT_LIMIT + 1)); c.status(AdmissionStatus.REJECTED) }
                case("manifest-limit") { c -> File(c.source, "manifest.json").writeBytes(ByteArray(DirectoryContentRepository.MANIFEST_LIMIT + 1)); c.status(AdmissionStatus.REJECTED) }
            }
            "references" -> {
                case("version") { c -> c.editManifest { it.with("units", JsonArray(listOf(obj("id" to str(unit.id), "version" to str("1.0.1"))))) }; c.status(AdmissionStatus.REJECTED) }
                case("objective") { c -> c.editArtifacts { it.with("objective_ids", JsonArray(listOf(str("absent.objective")))) }; c.status(AdmissionStatus.REJECTED) }
                case("cycle") { c -> c.editArtifacts { a -> if (a.text("kind") != "unit") a else a.with("relations", JsonArray(a.list("relations") + obj("role" to str("unit"), "target" to obj("id" to str(unit.id), "version" to str(unit.version))))) }; c.status(AdmissionStatus.REJECTED) }
                case("orphan") { c -> c.editArtifacts { a -> if (a.text("kind") != "unit") a else a.with("relations", JsonArray(a.list("relations").drop(1))) }; c.status(AdmissionStatus.REJECTED) }
                case("type") { c -> c.editArtifacts { a -> if (a.text("id") != "b12.demo.gap-solution") a else a.withText("kind", "variant") }; c.status(AdmissionStatus.REJECTED) }
            }
            "inventoryAndPaths" -> {
                case("extra") { c -> File(c.source, "extra.json").writeText("{}"); c.status(AdmissionStatus.REJECTED) }
                for ((index, path) in listOf("../outside.json", "/absolute.json", "c:/bad.json", "con.json", "gap.json.", "UPPER.json", "a\\b.json").withIndex()) case("path$index") { c ->
                    c.editArtifacts { it.withText("path", path) }; c.status(AdmissionStatus.REJECTED)
                }
                case("entries") { c -> repeat(257) { File(c.source, "extra-$it.json").writeText("{}") }; c.status(AdmissionStatus.REJECTED) }
            }
            "bodySyntax" -> {
                for ((index, change) in listOf<(JsonObject) -> JsonObject>(
                    { it.withText("body_version", "2.0.0") }, { it.withText("command", "anything") },
                    { it.with("rule", it.getValue("rule").jsonObject.withText("id", "execute_prose")) },
                    { it.with("shape", obj("type" to str("free_script"))) }
                ).withIndex()) case("syntax$index") { c -> c.editBody("gap", change); c.status(AdmissionStatus.REJECTED) }
                case("prose") { c -> c.editBody("gap-solution") { it.with("answers", JsonArray(listOf(obj("id" to str("model"), "parts" to JsonArray(listOf(str("naiz"))), "required_context" to str("si es formal"))))) }; c.status(AdmissionStatus.REJECTED) }
            }
            "bodyLinksAndPhases" -> {
                case("bodyref") { c -> c.editBody("gap") { it.with("solutions", JsonArray(listOf(obj("id" to str("absent.solution"), "version" to str("1.0.0"))))) }; c.status(AdmissionStatus.REJECTED) }
                case("phase") { c -> c.editBody("unit") { it.with("steps", JsonArray(it.list("steps").reversed())) }; c.status(AdmissionStatus.REJECTED) }
                case("production") { c -> c.editBody("production-rubric") { it.withText("mode", "declared_exact") }; c.status(AdmissionStatus.REJECTED) }
                case("wronganswer") { c -> c.editBody("order-solution") { it.with("answers", JsonArray(listOf(obj("id" to str("model"), "parts" to JsonArray(listOf(str("ni"), str("ni"), str("naiz"))), "required_context" to JsonObject(emptyMap()))))) }; c.status(AdmissionStatus.REJECTED) }
            }
            "reviewBinding" -> {
                case("objectives") { c -> c.editManifest { m -> m.with("objectives", JsonArray(m.list("objectives").map { it.jsonObject.withText("description", "changed objective") })) }; c.status(AdmissionStatus.QUARANTINED) }
                case("body") { c -> c.editBody("gap") { it.withText("prompt_es", "Changed task") }; c.status(AdmissionStatus.QUARANTINED) }
                case("audience") { c -> c.editManifest { it.withText("audience", "reserved_assessment") }; c.status(AdmissionStatus.QUARANTINED) }
                case("rights") { c -> c.editArtifacts { a -> a.with("rights", a.getValue("rights").jsonObject.withText("license_or_permission", "changed-permission")) }; c.status(AdmissionStatus.QUARANTINED) }
            }
            "definitionReview" -> {
                f.trust = f.trust.copy(definitions = f.trust.definitions.map { it.copy(definitionSha256 = "0".repeat(64)) }); f.status(AdmissionStatus.QUARANTINED)
                f.approve(); f.trust = f.trust.copy(definitions = emptyList()); f.status(AdmissionStatus.QUARANTINED)
                f.approve(); f.trust = f.trust.copy(definitions = f.trust.definitions.map { it.copy(competenceEvidenceRef = "") }); f.status(AdmissionStatus.QUARANTINED)
            }
            "immutableVersions" -> {
                val oldLesson = f.accept(); val oldManifest = f.manifest()
                val oldGap = File(f.source, "gap.json").readBytes(); val oldTrust = f.trust
                Store(File(root, "db")).use { store -> LessonJourney(f.repo, SqliteProgressRepository(store)).completeStep(oldLesson, "situation", null, f.stamp(1)) }
                f.editManifest { it.withText("title", "new title same version") }; f.approve()
                check(f.repo.importPackage(f.source).status == AdmissionStatus.REJECTED)
                File(f.source, "gap.json").writeBytes(oldGap)
                f.writeManifest(oldManifest.withText("package_version", "1.0.1")); f.approve()
                f.trust = f.trust.copy(rights = oldTrust.rights + f.trust.rights, reviews = oldTrust.reviews + f.trust.reviews,
                    definitions = oldTrust.definitions + f.trust.definitions)
                val newLesson = f.accept()
                check(f.repo.lessons().size == 2)
                Store(File(root, "db")).use { store ->
                    val journey = LessonJourney(f.repo, SqliteProgressRepository(store))
                    check(journey.state(oldLesson).completedStepIds == listOf("situation"))
                    check(journey.state(newLesson).completedStepIds.isEmpty())
                }
                f.editManifest { it.withText("package_version", "1.0.1") }; f.editBody("gap") { it.withText("prompt_es", "changed bytes same artifact version") }; f.approve()
                check(f.repo.importPackage(f.source).status == AdmissionStatus.REJECTED)
            }
            "revocation" -> {
                val lesson = f.accept(); f.trust = f.trust.copy(revokedPackages = setOf(packageRef))
                requireFailure { f.repo.open(packageRef, unit) }; requireFailure { f.repo.evaluate(lesson, ContentRef("b12.demo.gap", "1.0.0"), "[\"naiz\"]", ResponseOrigin.USER) }
                f.trust = EvidenceSnapshot(); requireFailure { f.repo.exercise(lesson, ContentRef("b12.demo.gap", "1.0.0")) }
            }
            "deterministicEvaluation" -> {
                val lesson = f.accept(); val gap = ContentRef("b12.demo.gap", "1.0.0")
                val a = f.repo.evaluate(lesson, gap, "[\"naiz\"]", ResponseOrigin.USER)
                repeat(5) { check(f.repo.evaluate(lesson, gap, "[\"naiz\"]", ResponseOrigin.USER) == a) }
                check(a.outcome == EvaluationOutcome.ACCEPTED)
                check(f.repo.evaluate(lesson, gap, "[\"zara\"]", ResponseOrigin.USER).outcome == EvaluationOutcome.REJECTED)
                check(f.repo.evaluate(lesson, gap, "[\"naiz\"]", ResponseOrigin.ASR).outcome == EvaluationOutcome.NEEDS_REVIEW)
                check(f.repo.evaluate(lesson, ContentRef("b12.demo.order", "1.0.0"), "[\"ni\",\"ane\",\"naiz\"]", ResponseOrigin.USER).outcome == EvaluationOutcome.ACCEPTED)
                check(f.repo.evaluate(lesson, ContentRef("b12.demo.production", "1.0.0"), "Kaixo. Ni Ane naiz.", ResponseOrigin.USER).outcome == EvaluationOutcome.NEEDS_REVIEW)
            }
            "journeyAndReopen", "historyWithoutContent" -> {
                val lesson = f.accept(); val db = File(root, "db"); val originals = mutableListOf<String>()
                var sequence = 1
                Store(db).use { store ->
                    val p = SqliteProgressRepository(store); val journey = LessonJourney(f.repo, p)
                    lesson.steps.forEach { step ->
                        check(journey.state(lesson).nextStep?.id == step.id)
                        val attemptId = step.exercise?.let {
                            val raw = when (step.id) { "gap" -> "[\"naiz\"]"; "order" -> "[\"ni\",\"ane\",\"naiz\"]"; "translation" -> "Ni Ane naiz."; else -> "  Nire n\u0303 izena\n" }
                            val stamp = f.stamp(sequence++); originals.add(raw)
                            journey.submit(lesson, step.id, raw, ResponseOrigin.USER, stamp)
                            journey.submit(lesson, step.id, raw, ResponseOrigin.USER, stamp) // identical retry
                            stamp.entityId
                        }
                        val stamp = f.stamp(sequence++)
                        check(journey.completeStep(lesson, step.id, attemptId, stamp))
                        check(!journey.completeStep(lesson, step.id, attemptId, stamp))
                    }
                    check(journey.state(lesson).submitted && p.state().attempts.size == 5)
                    check(p.state().attempts.map { it.original } == originals)
                    check(p.state().attempts.takeLast(2).all { it.outcome == "needs_review" })
                    store.backupDatabase(File(root, "full.sqlite"))
                }
                if (name == "historyWithoutContent") f.trust = EvidenceSnapshot()
                Store(db).use { store ->
                    val p = SqliteProgressRepository(store); check(p.state() == p.rebuild())
                    check(p.state().attempts.map { it.original } == originals)
                    check(p.events().size == 12)
                    if (name == "journeyAndReopen") {
                        val reopened = DirectoryContentRepository(f.catalog, ContentAuthority { f.trust })
                        check(LessonJourney(reopened, p).state(lesson).submitted)
                    } else requireFailure { LessonJourney(f.repo, p).state(lesson) }
                }
                val restored = File(root, "restored").apply { mkdirs() }
                File(root, "full.sqlite").copyTo(File(restored, "euskera.sqlite"))
                Store(restored).use { check(SqliteProgressRepository(it).state().attempts.map { it.original } == originals) }
            }
            "journeyGuards" -> {
                val lesson = f.accept()
                Store(File(root, "db")).use { store ->
                    val p = SqliteProgressRepository(store); val journey = LessonJourney(f.repo, p)
                    requireFailure { journey.completeStep(lesson, "input", null, f.stamp(1)) }
                    requireFailure { journey.submit(lesson, "gap", "x", ResponseOrigin.USER, f.stamp(1)) }
                    journey.completeStep(lesson, "situation", null, f.stamp(1)); journey.completeStep(lesson, "input", null, f.stamp(2))
                    requireFailure { journey.completeStep(lesson, "gap", id("absent"), f.stamp(3)) }
                    journey.submit(lesson, "gap", "[\"zara\"]", ResponseOrigin.USER, f.stamp(3))
                    journey.submit(lesson, "gap", "[\"naiz\"]", ResponseOrigin.USER, f.stamp(4))
                    requireFailure { journey.completeStep(lesson, "gap", f.stamp(4).entityId, f.stamp(0)) }
                    check(p.state().attempts.map { it.outcome } == listOf("rejected", "accepted"))
                    journey.completeStep(lesson, "gap", f.stamp(4).entityId, f.stamp(5))
                    requireFailure { journey.completeStep(lesson, "order", f.stamp(4).entityId, f.stamp(6)) }
                    requireFailure { journey.submit(lesson, "gap", "different", ResponseOrigin.USER, f.stamp(4)) }
                    check(p.state().attempts.size == 2)
                }
            }
            "checkpointReplay" -> {
                val lesson = f.accept()
                Store(File(root, "db")).use { store ->
                    val p = SqliteProgressRepository(store); val journey = LessonJourney(f.repo, p)
                    journey.completeStep(lesson, "situation", null, f.stamp(1))
                    val first = p.events().single()
                    p.append(first.copy(id = id("future"), entityId = id("future.entity"), schemaVersion = 2))
                    p.append(first.copy(id = id("wrong"), entityId = id("wrong.entity"), logicalTime = 3, payload = JsonObject(emptyMap())))
                    check(journey.state(lesson).completedStepIds == listOf("situation"))
                    val reverse = object : ProgressRepository by p { override fun events() = p.events().reversed() }
                    check(LessonJourney(f.repo, reverse).state(lesson) == journey.state(lesson))
                }
            }
            "b11Unicode" -> {
                val definition = EvaluationContent(ContentRef("test.unicode", "1.0.0"), ResponseShape.Translation,
                    listOf(DeclaredAnswer(ContentRef("test.answer", "1.0.0"), listOf("ñ"))), emptyList(),
                    rule = EvaluationRule(text = TextComparison(unicode = UnicodeMode.NFC)), closedAnswerSet = true)
                val evidence = EvaluationEvidence(DeterministicEvaluator.fingerprint(definition), "test.admission", "test.reviewer", "test.competence", "test.review")
                val result = DeterministicEvaluator.evaluate(definition, "n\u0303", ResponseOrigin.USER, evidence)
                check(result.outcome == EvaluationOutcome.ACCEPTED && result.original == "n\u0303")
                check(DeterministicEvaluator.evaluate(definition, "n", ResponseOrigin.USER, evidence).outcome == EvaluationOutcome.REJECTED)
                check(DeterministicEvaluator.evaluate(definition, "ñ", ResponseOrigin.AI, evidence).outcome == EvaluationOutcome.NEEDS_REVIEW)
            }
            "b10RollbackAndBackup" -> {
                check(frozenV1 != null) { "Frozen v1 DDL required" }
                val db = File(root, "legacy").apply { mkdirs() }
                androidx.sqlite.driver.bundled.BundledSQLiteDriver().open(File(db, "euskera.sqlite").absolutePath).use { c ->
                    frozenV1.lineSequence().map { it.trim().removeSuffix(";") }.filter { it.isNotEmpty() }.forEach { sql -> c.prepare(sql).use { it.step() } }
                }
                requireFailure { Store(db) { if (it == 2) error("controlled rollback") } }
                androidx.sqlite.driver.bundled.BundledSQLiteDriver().open(File(db, "euskera.sqlite").absolutePath).use { c ->
                    c.prepare("PRAGMA user_version").use { check(it.step() && it.getLong(0) == 1L) }
                }
                Store(db).use { store -> check(store.scalar("PRAGMA user_version") == "3"); check(store.attempts().size == 1); check(SqliteProgressRepository(store).events().isEmpty()) }
            }
        }
    }
}
