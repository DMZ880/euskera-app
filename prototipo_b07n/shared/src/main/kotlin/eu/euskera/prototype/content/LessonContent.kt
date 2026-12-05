package eu.euskera.prototype.content

import eu.euskera.prototype.evaluation.*
import kotlinx.serialization.json.*

data class PackageRef(val id: String, val version: String)
enum class LessonPhase { SITUATION, INPUT, PRACTICE, PRODUCTION, REVIEW }
data class LessonStep(val id: String, val phase: LessonPhase, val textEs: String, val textEu: String?, val exercise: ContentRef?)
data class Lesson(val packageRef: PackageRef, val manifestSha256: String, val unit: ContentRef, val titleEs: String, val steps: List<LessonStep>,
    val planning: PlanningMetadata? = null, val skillsByStep: Map<String, Set<String>> = emptyMap())
data class VocabularySense(val id: String, val meaningEs: String)
data class VocabularyEntry(val id: String, val stepId: String, val form: String, val lemma: String?, val category: String?, val senses: List<VocabularySense>)
data class LessonExercise(
    val promptEs: String, val tokens: Map<String, String>, val content: EvaluationContent,
    val humanReview: Boolean, val criteriaEs: List<String>
)
internal data class ParsedBodies(val units: Map<ContentRef, Pair<String, List<LessonStep>>>, val exercises: Map<ContentRef, LessonExercise>,
    val vocabulary: Map<ContentRef, List<VocabularyEntry>>, val planning: Map<ContentRef, PlanningMetadata?>)

internal fun reference(v: JsonElement): ContentRef = v.jsonObject.let {
    it.fields("id", "version"); ContentRef(it.text("id"), it.text("version"))
}
private fun JsonObject.refList(name: String) = list(name).map(::reference).also { require(it.distinct().size == it.size) { "BODY_DUPLICATE_REF" } }
private fun JsonObject.context(name: String): Map<String, String> = getValue(name).jsonObject.mapValues { (_, v) ->
    v.jsonPrimitive.also { require(it.isString && it.content.isNotBlank()) }.content
}.also { require(it.size <= 32 && it.keys.all { k -> Regex("[a-z][a-z0-9_]{0,63}").matches(k) }) }
private fun ids(values: List<String>) { require(values.isNotEmpty() && values.size <= 128 && values.distinct().size == values.size && values.all { Regex("[a-z][a-z0-9_-]{0,63}").matches(it) }) { "BODY_IDS" } }

/** Executable body profile 1.0.0: plain text and enumerated operations only, no prose rules. */
internal fun parseBodies(manifest: JsonObject, files: Map<String, ByteArray>): ParsedBodies {
    val artifacts = manifest.list("artifacts").map { it.jsonObject }
    val byRef = artifacts.associateBy { ContentRef(it.text("id"), it.text("version")) }
    val bodies = byRef.filterValues { it.text("kind") != "media" }.mapValues { (_, a) -> contentJson(files.getValue(a.text("path"))).also { require(it.text("body_version") == "1.0.0") { "BODY_VERSION" } } }
    val units = linkedMapOf<ContentRef, Pair<String, List<LessonStep>>>()
    val exercises = linkedMapOf<ContentRef, LessonExercise>()
    val vocabulary = linkedMapOf<ContentRef, List<VocabularyEntry>>()
    val planning = linkedMapOf<ContentRef, PlanningMetadata?>()
    fun targets(a: JsonObject, role: String) = a.list("relations").map { it.jsonObject }.filter { it.text("role") == role }.map { reference(it.getValue("target")) }
    byRef.forEach { (ref, a) ->
        if (a.text("kind") == "media") return@forEach
        val b = bodies.getValue(ref)
        when (a.text("kind")) {
            "unit" -> {
                if (manifest.text("audience") == "reserved_assessment") {
                    b.fields("body_version", "title_es", "items")
                    val items = b.list("items").map { it.jsonObject }
                    require(items.isNotEmpty() && items.size <= 32) { "ASSESSMENT_ITEMS" }
                    items.forEach { it.fields("exercise", "task_id", "context_id") }
                    val steps = items.mapIndexed { i, item -> LessonStep("item-$i", LessonPhase.REVIEW, "", null, reference(item.getValue("exercise"))) }
                    require(steps.mapNotNull { it.exercise }.distinct().size == steps.size &&
                        steps.mapNotNull { it.exercise }.toSet() == targets(a, "exercise").toSet()) { "ASSESSMENT_LINKS" }
                    require(a.list("relations").all { it.jsonObject.text("role") == "exercise" }) { "ASSESSMENT_UNIT_ROLES" }
                    units[ref] = b.text("title_es") to steps
                    planning[ref] = PlanningMetadata(emptyList(), items.mapIndexed { i, item ->
                        PlanningTask("item-$i", item.text("task_id"), item.text("context_id"), true)
                    })
                    vocabulary[ref] = emptyList()
                    return@forEach
                }
                require(b.keys.containsAll(setOf("body_version", "title_es", "steps")) && b.keys.all { it in setOf("body_version", "title_es", "steps", "vocabulary", "planning") }) { "BODY_FIELDS" }
                val steps = b.list("steps").map { raw -> raw.jsonObject.let { s ->
                    s.fields("id", "phase", "text_es", "text_eu", "exercise")
                    LessonStep(s.text("id"), LessonPhase.valueOf(s.text("phase")), s.text("text_es"),
                        if (s["text_eu"] == JsonNull) null else s.text("text_eu"),
                        if (s["exercise"] == JsonNull) null else reference(s.getValue("exercise")))
                } }
                ids(steps.map { it.id }); require(steps.size <= 32) { "BODY_STEPS" }
                require(steps.map { it.phase }.distinct() == LessonPhase.entries.toList()) { "BODY_PHASES" }
                require(steps.zipWithNext().all { (x, y) -> x.phase.ordinal <= y.phase.ordinal }) { "BODY_PHASE_ORDER" }
                require(steps.filter { it.phase in setOf(LessonPhase.SITUATION, LessonPhase.INPUT) }.all { it.exercise == null })
                require(steps.filter { it.phase in setOf(LessonPhase.PRACTICE, LessonPhase.PRODUCTION, LessonPhase.REVIEW) }.all { it.exercise != null })
                val refs = steps.mapNotNull { it.exercise }
                require(refs.distinct().size == refs.size && refs.toSet() == targets(a, "exercise").toSet()) { "BODY_UNIT_LINKS" }
                require(a.list("relations").all { it.jsonObject.text("role") in setOf("exercise", "media") }) { "BODY_UNIT_ROLES" }
                units[ref] = b.text("title_es") to steps
                planning[ref] = parsePlanning(b, steps)
                val entries = b["vocabulary"]?.jsonArray?.map { raw -> raw.jsonObject.let { item ->
                    item.fields("id", "step_id", "form", "lemma", "category", "senses")
                    val form = item.text("form"); val stepId = item.text("step_id")
                    val source = steps.single { it.id == stepId }.textEu ?: error("VOCAB_STEP_TEXT")
                    require(form in source && form.length <= 256) { "VOCAB_FORM" }
                    val senses = item.list("senses").map { rawSense -> rawSense.jsonObject.let { sense ->
                        sense.fields("id", "meaning_es")
                        VocabularySense(sense.text("id"), sense.text("meaning_es").also { require(it.length <= 512) })
                    } }
                    ids(senses.map { it.id }); require(senses.size <= 16) { "VOCAB_SENSES" }
                    fun optional(key: String) = if (item[key] == JsonNull) null else item.text(key).also { require(it.length <= 256) }
                    VocabularyEntry(item.text("id"), stepId, form, optional("lemma"), optional("category"), senses)
                } } ?: emptyList()
                if (entries.isNotEmpty()) ids(entries.map { it.id })
                require(entries.size <= 128) { "VOCAB_ENTRIES" }
                vocabulary[ref] = entries
            }
            "exercise" -> {
                b.fields("body_version", "prompt_es", "shape", "solutions", "variants", "rubric", "context", "closed_answer_set", "rule")
                val shapeBody = b.getValue("shape").jsonObject
                val tokens = linkedMapOf<String, String>()
                val shape = when (shapeBody.text("type")) {
                    "gap" -> { shapeBody.fields("type", "slot_ids"); ResponseShape.Gap(shapeBody.strings("slot_ids").also(::ids)) }
                    "ordering" -> {
                        shapeBody.fields("type", "tokens")
                        shapeBody.list("tokens").forEach { raw -> raw.jsonObject.let { t ->
                            t.fields("id", "text"); require(tokens.put(t.text("id"), t.text("text")) == null) { "BODY_TOKEN_DUPLICATE" }
                        } }
                        ids(tokens.keys.toList()); ResponseShape.Ordering(tokens.keys.toList())
                    }
                    "translation" -> { shapeBody.fields("type"); ResponseShape.Translation }
                    else -> error("BODY_SHAPE")
                }
                val solutions = b.refList("solutions"); val variants = b.refList("variants"); val rubricRef = reference(b.getValue("rubric"))
                require(solutions.isNotEmpty() && variants.isNotEmpty()) { "BODY_ANSWER_REFS" }
                require(solutions == targets(a, "solution") && variants == targets(a, "variant") && listOf(rubricRef) == targets(a, "rubric")) { "BODY_EXERCISE_LINKS" }
                require(a.list("relations").all { it.jsonObject.text("role") in setOf("solution", "variant", "rubric", "media") })
                fun answers(refs: List<ContentRef>, variant: Boolean): List<DeclaredAnswer> = refs.flatMap { answerRef ->
                    val body = bodies.getValue(answerRef)
                    body.fields("body_version", "answers")
                    val answers = body.list("answers").map { raw -> raw.jsonObject.let { ans ->
                        ans.fields("id", "parts", "required_context")
                        require(Regex("[a-z][a-z0-9_-]{0,63}").matches(ans.text("id")))
                        // Child identity preserves the artifact identity/version in traces.
                        DeclaredAnswer(ContentRef(answerRef.id + ":" + ans.text("id"), answerRef.version), ans.strings("parts"), ans.context("required_context"))
                    } }
                    require(variant || answers.isNotEmpty()) { "BODY_SOLUTIONS" }
                    require(answers.size <= 128 && answers.map { it.ref }.distinct().size == answers.size)
                    answers
                }
                val rule = b.getValue("rule").jsonObject
                rule.fields("id", "version", "unicode", "case", "spaces", "ignored_punctuation")
                require(rule.text("id") == DeterministicEvaluator.RULE_ID && rule.text("version") == DeterministicEvaluator.RULE_VERSION) { "BODY_RULE" }
                val punctuation = rule.strings("ignored_punctuation")
                require(punctuation.distinct().size == punctuation.size && punctuation.all { it.length == 1 })
                val comparison = TextComparison(UnicodeMode.valueOf(rule.text("unicode")), CaseMode.valueOf(rule.text("case")), SpaceMode.valueOf(rule.text("spaces")), punctuation.map { it.single() }.toSet())
                val rubric = bodies.getValue(rubricRef)
                rubric.fields("body_version", "mode", "criteria_es", "uncertain_outcome")
                require(rubric.text("mode") in setOf("declared_exact", "human_review") && rubric.text("uncertain_outcome") == "needs_review") { "BODY_RUBRIC" }
                val criteria = rubric.strings("criteria_es"); require(criteria.isNotEmpty() && criteria.size <= 16)
                val content = EvaluationContent(ref, shape, answers(solutions, false), answers(variants, true), b.context("context"),
                    EvaluationRule(rule.text("id"), rule.text("version"), comparison), b.flag("closed_answer_set"))
                // B11 validates the same executable definition. No evidence is supplied here.
                val diagnostic = DeterministicEvaluator.evaluate(content, null, ResponseOrigin.USER, null)
                require(diagnostic.reason == "missing_or_stale_evidence") { "BODY_DEFINITION:${diagnostic.reason}" }
                require(content.solutions.any { x -> x.requiredContext.all { content.context[it.key] == it.value } }) { "BODY_CONTEXT" }
                require(rubric.text("mode") != "human_review" || !content.closedAnswerSet) { "BODY_OPEN_RUBRIC" }
                exercises[ref] = LessonExercise(b.text("prompt_es"), tokens, content, rubric.text("mode") == "human_review", criteria)
            }
            "solution", "variant" -> b.fields("body_version", "answers")
            "rubric" -> b.fields("body_version", "mode", "criteria_es", "uncertain_outcome")
            else -> error("BODY_UNSUPPORTED_KIND") // Media is a later, separately validated profile.
        }
        if (a.text("kind") in setOf("solution", "variant", "rubric")) require(a.list("relations").isEmpty()) { "BODY_LEAF" }
    }
    units.values.forEach { (_, steps) -> steps.filter { it.phase == LessonPhase.PRODUCTION }.forEach { require(exercises.getValue(it.exercise!!).humanReview) { "BODY_PRODUCTION_RUBRIC" } } }
    val identities = mutableMapOf<Pair<String, String>, Triple<String, String?, String?>>()
    vocabulary.values.flatten().forEach { entry -> entry.senses.forEach { sense ->
        val key = entry.form to sense.id
        val value = Triple(sense.meaningEs, entry.lemma, entry.category)
        val previous = identities.putIfAbsent(key, value)
        require(previous == null || previous == value) { "VOCAB_SENSE_CONFLICT" }
    } }
    return ParsedBodies(units, exercises, vocabulary, planning)
}
