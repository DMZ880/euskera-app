package eu.euskera.prototype

import eu.euskera.prototype.content.*
import eu.euskera.prototype.evaluation.DeterministicEvaluator
import kotlinx.serialization.json.*
import java.io.File

/** Entirely synthetic, original test package. Never reads or approves either A1 pilot. */
internal object UiSmokeFixture {
    const val title = "Recorrido exclusivo de prueba UI"
    const val practice = "Práctica de prueba: escribe la palabra indicada."
    const val checkpoint = "Checkpoint de prueba: práctica enviada; producción pendiente."
    const val meaning = "Acepción sintética de prueba"
    const val sentence = "Mi frase de prueba: kaixo, ñ."
    const val alternative = "Otra actividad exclusiva de prueba UI"
    private const val pkg = "test.ui.smoke"
    private const val version = "1.0.0"
    private fun json(raw: String) = Json.parseToJsonElement(raw).jsonObject
    private fun ref(id: String) = json("""{"id":"$pkg.$id","version":"$version"}""")
    private fun relation(role: String, id: String) = buildJsonObject { put("role", role); put("target", ref(id)) }

    fun repository(root: File, install: Boolean, planning: Boolean = true, alternative: Boolean = false): DirectoryContentRepository {
        val source = File(root, "fixture-source")
        val files = linkedMapOf<String, JsonObject>()
        fun body(name: String, raw: String) { files[name] = json(raw) }
        body("unit", """{"body_version":"1.0.0","title_es":"$title","steps":[
            {"id":"situation","phase":"SITUATION","text_es":"Situación exclusiva de prueba UI.","text_eu":null,"exercise":null},
            {"id":"input","phase":"INPUT","text_es":"Modelo exclusivo de prueba UI.","text_eu":"kaixo","exercise":null},
            {"id":"practice","phase":"PRACTICE","text_es":"$practice","text_eu":"kaixo","exercise":${ref("practice")}},
            {"id":"production","phase":"PRODUCTION","text_es":"$checkpoint","text_eu":null,"exercise":${ref("production")}},
            {"id":"review","phase":"REVIEW","text_es":"Revisión exclusiva de prueba UI.","text_eu":null,"exercise":${ref("review")}}
        ],"vocabulary":[{"id":"word","step_id":"practice","form":"kaixo","lemma":null,"category":null,
            "senses":[{"id":"sense","meaning_es":"$meaning"}]}]}""")
        if (planning) files["unit"] = JsonObject(files.getValue("unit") + ("planning" to json("""{
            "version":"1.0.0","prerequisites":[],"tasks":[
            {"step_id":"practice","task_id":"known","context_id":"model","transfer":false},
            {"step_id":"production","task_id":"production","context_id":"personal","transfer":true},
            {"step_id":"review","task_id":"new","context_id":"novel","transfer":true}]}""")))
        if (alternative) files["unitz"] = JsonObject(files.getValue("unit") + ("title_es" to JsonPrimitive(UiSmokeFixture.alternative)))
        for (name in listOf("practice", "production", "review")) {
            body(name, """{"body_version":"1.0.0","prompt_es":"Prueba mecánica: escribe kaixo.",
                "shape":{"type":"translation"},"solutions":[${ref("$name-solution")}],
                "variants":[${ref("$name-variant")}],"rubric":${ref("$name-rubric")},
                "context":{"task":"ui_smoke"},"closed_answer_set":${name != "production"},
                "rule":{"id":"declared-exact","version":"1.0.0","unicode":"EXACT","case":"EXACT","spaces":"EXACT","ignored_punctuation":[]}}""")
            body("$name-solution", """{"body_version":"1.0.0","answers":[{"id":"answer","parts":["kaixo"],"required_context":{}}]}""")
            body("$name-variant", """{"body_version":"1.0.0","answers":[]}""")
            body("$name-rubric", """{"body_version":"1.0.0","mode":"${if (name == "production") "human_review" else "declared_exact"}",
                "criteria_es":["Fixture mecánico; no acredita lengua ni nivel."],"uncertain_outcome":"needs_review"}""")
        }
        val bytes = files.mapKeys { "${it.key}.json" }.mapValues { it.value.toString().toByteArray(Charsets.UTF_8) }
        val artifacts = files.map { (name, _) -> buildJsonObject {
            val kind = when { name.startsWith("unit") -> "unit"; '-' in name -> name.substringAfter('-'); else -> "exercise" }
            put("id", "$pkg.$name"); put("version", version); put("kind", kind); put("path", "$name.json")
            put("sha256", digest(bytes.getValue("$name.json"))); put("bytes", bytes.getValue("$name.json").size)
            put("objective_ids", JsonArray(listOf(JsonPrimitive("$pkg.objective"))))
            // Hypothetical authority, matching existing B12 fixtures; never a real editorial record.
            put("source", json("""{"kind":"original","locator":"test-only:ui-smoke","authors":["test.fixture"],"rights_holder":"test.fixture","generation":null}"""))
            put("rights", json("""{"status":"verified","license_or_permission":"hypothetical-test-only","scope":"private","allowed_actions":["consult"],"evidence_ref":"test.rights","missing_evidence":[]}"""))
            put("review", json("""{"status":"validated","reviewer_id":"test.reviewer","reviewed_at":"2026-12-04T12:00:00Z","evidence_ref":"test.review","missing_evidence":[]}"""))
            put("relations", JsonArray(when (kind) {
                "unit" -> listOf("practice", "production", "review").map { relation("exercise", it) }
                "exercise" -> listOf("solution", "variant", "rubric").map { relation(it, "$name-$it") }
                else -> emptyList()
            }))
            put("media", JsonNull)
        } }
        val manifest = buildJsonObject {
            put("schema_version", version); put("package_id", pkg); put("package_version", version)
            put("created_at", "2026-12-04T12:00:00Z"); put("title", title); put("language", "eu"); put("variety", "test-only")
            put("level", "A1"); put("level_status", "reviewed"); put("release_state", "candidate"); put("audience", "practice")
            put("objectives", JsonArray(listOf(json("""{"id":"$pkg.objective","description":"Fixture técnico; sin validación educativa.","skills":["reading","writing"]}"""))))
            put("units", JsonArray(files.keys.filter { it.startsWith("unit") }.map(::ref))); put("artifacts", JsonArray(artifacts))
        }
        if (install) {
            check(source.mkdir()) { "FIXTURE: expected a new source directory" }
            bytes.forEach { (name, data) -> File(source, name).writeBytes(data) }
            File(source, "manifest.json").writeText(manifest.toString(), Charsets.UTF_8)
        }
        val definitions = parseBodies(manifest, bytes).exercises.filterValues { !it.humanReview }.map { (r, e) ->
            DefinitionReview(PackageRef(pkg, version), r, DeterministicEvaluator.fingerprint(e.content), "test.reviewer", "test.competence", "test.review")
        }
        val trust = EvidenceSnapshot(artifacts.map { rightsRecord(manifest, it) }, artifacts.map { reviewRecord(manifest, it) }, definitions)
        val catalog = File(root, "fixture-catalog")
        val repo = DirectoryContentRepository(catalog, ContentAuthority { trust })
        if (install) {
            check(DirectoryContentRepository(File(root, "untrusted-catalog")).inspect(source).status == AdmissionStatus.QUARANTINED)
            val admission = repo.importPackage(source)
            check(admission.status == AdmissionStatus.ACCEPTED) { "FIXTURE_ADMISSION: $admission" }
        }
        return repo
    }
}
