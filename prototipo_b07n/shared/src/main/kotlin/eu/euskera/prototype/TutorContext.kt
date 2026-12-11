package eu.euskera.prototype

import eu.euskera.prototype.content.ContentRepository
import eu.euskera.prototype.content.Lesson
import eu.euskera.prototype.content.LessonPhase
import eu.euskera.prototype.content.LessonStep

/** One piece of course material, copied verbatim from the content repository. [complete] is false when
 * [text] is a literal prefix cut at [TutorContextBuilder.MAX_FRAGMENT_CHARS]. */
data class TutorFragment(val id: String, val label: String, val text: String, val references: List<String> = emptyList(),
    val complete: Boolean = true)
/** The learner's own answer and the deterministic evaluator's outcome. Never material, never persisted. */
data class TutorAttempt(val answer: String, val outcome: String)

data class TutorContext(val lessonTitle: String, val fragments: List<TutorFragment>, val attempt: TutorAttempt?) {
    fun materialBlock(): String = buildString {
        append("MATERIAL DEL CURSO (lección: ").append(lessonTitle).append("). Es la única base permitida.\n")
        fragments.forEach { append('[').append(it.id).append("] ").append(it.label).append(": ").append(it.text).append('\n') }
        attempt?.let {
            append("\nRESPUESTA DEL ALUMNO (no es material del curso): \"").append(it.answer).append("\"\n")
            append("RESULTADO DEL EVALUADOR DE LA APP: ").append(TutorPrompts.outcomeMeaning(it.outcome)).append('\n')
        }
    }
    /** What the UI shows as "material entregado": fragment labels plus their documentary references. */
    val sources: List<String> get() = fragments.map { f ->
        "[${f.id}] ${f.label}" + if (f.references.isEmpty()) "" else " · " + f.references.joinToString(" · ")
    }
}

/** Gathers ONLY learner-visible practice material: it takes a [ContentRepository] (practice catalog),
 * which the reserved bank deliberately does not implement, so B18 items, keys or solutions cannot enter.
 * The dossier correction explanation is included only after the learner has answered the step,
 * so the tutor never receives (or leaks) the explanation of a task still pending.
 */
object TutorContextBuilder {
    const val MAX_FRAGMENT_CHARS = 1200
    const val MAX_TOTAL_CHARS = 5000
    const val MAX_GUIDED_CARDS = 2
    const val DOSSIER_LABEL = "Explicación del dossier de fuentes para este ejercicio"

    fun build(content: ContentRepository, lesson: Lesson, step: LessonStep?, attempt: TutorAttempt? = null,
        question: String? = null): TutorContext {
        val raw = mutableListOf<TutorFragment>()
        fun add(label: String, text: String?, refs: List<String> = emptyList()) {
            val clean = text?.trim().orEmpty()
            if (clean.isNotEmpty()) raw += TutorFragment("", label, clean.take(MAX_FRAGMENT_CHARS), refs, clean.length <= MAX_FRAGMENT_CHARS)
        }
        if (step != null) add("Paso actual de la lección", listOfNotNull(step.textEs, step.textEu).joinToString("\n"))
        lesson.steps.filter { it.phase == LessonPhase.INPUT && it != step }.forEach { input ->
            add("Explicación y modelo de la lección", listOfNotNull(input.textEs, input.textEu).joinToString("\n"))
        }
        val exerciseRef = step?.exercise
        if (exerciseRef != null) {
            runCatching { content.exercise(lesson, exerciseRef) }.getOrNull()?.let { e ->
                add("Enunciado del ejercicio", (listOf(e.promptEs) + e.criteriaEs).joinToString("\n"))
            }
            if (attempt != null) runCatching { content.correctionExplanation(lesson, exerciseRef) }.getOrNull()?.let { c ->
                add(DOSSIER_LABEL, c.textEs, c.references)
            }
        }
        // B22 cards declare their scope as the B20 identity reading; outside it they only add noise.
        if (GuidedConsultation.supports(lesson)) guidedCards(listOfNotNull(question, step?.textEu, attempt?.answer)).forEach { (label, text, refs) -> add(label, text, refs) }
        var total = 0
        val fragments = raw.takeWhile { f -> total += f.label.length + f.text.length; total <= MAX_TOTAL_CHARS }
            .mapIndexed { index, f -> f.copy(id = "F${index + 1}") }
        return TutorContext(lesson.titleEs.substringBefore(" · "), fragments, attempt?.copy(answer = attempt.answer.take(600)))
    }

    /** Reuses the B22 search and its checked selection: only supported/uncertain cards with resolved sources. */
    internal fun guidedCards(queries: List<String>): List<Triple<String, String, List<String>>> =
        queries.flatMap { GuidedConsultation.search(it.take(256)) }.distinct().take(MAX_GUIDED_CARDS).mapNotNull { card ->
            val reply = GuidedConsultation.select(card.id)
            val selected = reply.card ?: return@mapNotNull null
            if (reply.status == SupportStatus.ABSTAIN) return@mapNotNull null
            val text = selected.claims.joinToString("\n") { "${it.textEs} Ejemplos: ${it.examplesEu}" } + "\nLímite: ${selected.limitationEs}"
            Triple("Ficha B22 «${selected.titleEs}» (${reply.status.wire})", text,
                reply.sources.map { "${it.title}, ${it.locator}" })
        }
}

/** "Solo lo comprobado" (decisión de Juan, 10/12/2026): for doubts and «Explícame esto» the model only CHOOSES
 * fragment ids; the screen shows those fragments verbatim with their sources. No model-written text reaches the UI
 * in these two uses. An empty, malformed or unknown selection means "the course does not cover this yet".
 */
object TutorSelector {
    const val NONE = "NINGUNO"
    const val NOT_COVERED = "El curso no cubre esta duda todavía."
    const val MAX_SELECTED = 3
    private val grammar = Regex("^\\[?F\\d+]?(\\s*(,|;|\\s|\\sy\\s)\\s*\\[?F\\d+]?)*$", RegexOption.IGNORE_CASE)
    private val id = Regex("F\\d+", RegexOption.IGNORE_CASE)

    /** Fragments to show, in the model's order, or empty. Anything but a bare list of known ids (or NINGUNO) is rejected. */
    fun parse(output: String, context: TutorContext): List<TutorFragment> {
        val clean = output.trim().removeSuffix(".").trim()
        if (clean.isEmpty() || clean.equals(NONE, ignoreCase = true) || clean.length > 40 || !grammar.matches(clean)) return emptyList()
        val ids = id.findAll(clean).map { it.value.uppercase() }.distinct().toList()
        val known = context.fragments.associateBy { it.id }
        if (ids.size > MAX_SELECTED || ids.any { it !in known }) return emptyList()
        return ids.map { known.getValue(it) }
    }

    /** What the screen shows. «Explícame esto» always starts with the exercise's dossier explanation (deterministic);
     * for a question, a fragment the model chose must also share a content word with it (filter only removes). */
    fun choose(mode: TutorMode, output: String?, context: TutorContext, question: String?): List<TutorFragment> {
        val anchored = if (mode == TutorMode.EXPLAIN) context.fragments.filter { it.label == TutorContextBuilder.DOSSIER_LABEL } else emptyList()
        val picked = output?.let { parse(it, context) }.orEmpty().filter { question == null || overlaps(question, it.text + " " + it.label) }
        return (anchored + picked).distinct().take(MAX_SELECTED)
    }

    private val stop = setOf("como", "digo", "decir", "dice", "dices", "porque", "para", "esta", "este", "esto", "estas", "estos", "cuando",
        "donde", "significa", "quiere", "puedo", "puede", "sobre", "entre", "tiene", "tengo", "hace", "hacer", "pero", "todo", "cual",
        "algo", "bien", "leccion", "frase", "palabra", "euskera", "vasco", "ejercicio", "respuesta", "diferencia", "usar", "uso")
    private fun tokens(s: String) = java.text.Normalizer.normalize(s.lowercase(), java.text.Normalizer.Form.NFD)
        .replace(Regex("\\p{M}+"), "").split(Regex("[^\\p{L}]+")).filter { it.length >= 4 && it !in stop }
    /** Shared stem (first 5 letters, or the whole word if shorter) between the question and the fragment. */
    fun overlaps(question: String, text: String): Boolean {
        val stems = tokens(text).map { it.take(5) }.toSet()
        return tokens(question).any { it.take(5) in stems }
    }
}

object TutorPrompts {
    const val AI_LABEL = "Generado por IA local; puede equivocarse"
    const val MAX_HISTORY = 8

    fun outcomeMeaning(wire: String) = when (wire) {
        "accepted" -> "accepted · la respuesta coincide con una respuesta respaldada por las fuentes"
        "rejected" -> "rejected · esta alternativa concreta no corresponde al texto o a la regla indicada"
        else -> "needs_review · pendiente de revisión; NO es un error confirmado"
    }

    private fun selectorSystem(context: TutorContext) = """
        Tarea: decidir si el material de un curso de euskera responde a la duda de un alumno. NO expliques nada, NO escribas frases.
        Un fragmento vale SOLO si contiene la respuesta a esa duda concreta (la regla, la forma o la traducción que pide). Que hable del mismo tema o tenga palabras parecidas NO basta.
        Responde SOLO con los identificadores de los fragmentos que la responden (como mucho ${TutorSelector.MAX_SELECTED}), separados por comas, por ejemplo: F2
        Si ninguno la responde, o si dudas, responde exactamente: ${TutorSelector.NONE}
        Ejemplo: material [F1] «Kaixo: hola.» [F2] «Horario: salida 08:10.»
        Duda: ¿Qué significa kaixo? → F1
        Duda: ¿Cómo digo "salgo a las nueve"? → ${TutorSelector.NONE}
        Duda: ¿Cómo se forma el pasado? → ${TutorSelector.NONE}

    """.trimIndent() + "\n" + context.materialBlock()

    /** «Explícame esto»: which fragments explain the result of the learner's answer. */
    fun explain(context: TutorContext) = TutorRequest(listOf(
        ChatMessage(ChatRole.SYSTEM, selectorSystem(context)),
        ChatMessage(ChatRole.USER, "Duda: ¿por qué mi respuesta a este ejercicio tiene ese resultado?")), maxTokens = 24, temperature = 0.0)

    /** «Pregúntale al tutor»: which fragments answer the question. */
    fun ask(context: TutorContext, question: String) = TutorRequest(listOf(
        ChatMessage(ChatRole.SYSTEM, selectorSystem(context)),
        ChatMessage(ChatRole.USER, "Duda: " + question.trim().take(600))), maxTokens = 24, temperature = 0.0)

    /** Basque-only conversation. The model answered in Spanish in the 10/12 trial, hence the Basque
     * instructions, a short worked example and [looksSpanish] with one retry. */
    private val conversationSystem = """
        Euskara-irakasle atsegina zara, eta ikasle hasiberri batekin hizketan ari zara (A1–A2 maila).
        Arauak: erantzun beti euskaraz, inoiz ez gaztelaniaz. Gehienez bi esaldi labur eta erraz.
        Amaitu galdera erraz batekin, elkarrizketak jarrai dezan. Ikasleak gaztelaniaz idazten badu ere, erantzun euskaraz.
        Ez zuzendu ikaslearen akatsak hemen.
    """.trimIndent()
    const val BASQUE_REMINDER = "(Erantzun euskaraz bakarrik, bi esaldi laburretan.)"

    fun converse(history: List<ChatMessage>, reminder: Boolean = false): TutorRequest {
        val recent = history.filter { it.role != ChatRole.SYSTEM }.takeLast(MAX_HISTORY).map { it.copy(content = it.content.take(600)) }
        val turns = if (reminder && recent.isNotEmpty() && recent.last().role == ChatRole.USER)
            recent.dropLast(1) + recent.last().copy(content = recent.last().content + "\n" + BASQUE_REMINDER) else recent
        return TutorRequest(listOf(ChatMessage(ChatRole.SYSTEM, conversationSystem),
            ChatMessage(ChatRole.USER, "Kaixo!"),
            ChatMessage(ChatRole.ASSISTANT, "Kaixo! Ondo nago, eskerrik asko. Eta zu, zer moduz?")) + turns,
            maxTokens = 120, temperature = 0.4)
    }

    fun correct(sentence: String, context: TutorContext?) = TutorRequest(listOf(
        ChatMessage(ChatRole.SYSTEM, """
            Eres corrector de frases de euskera para un alumno hispanohablante de nivel A1–A2. Revisa SOLO la frase del alumno.
            Responde en español con este formato y nada más:
            Frase corregida: <la frase corregida, o «ya es correcta»>
            Cambio: <una línea que diga qué cambia>
            Base: <el fragmento [Fn] del material que lo respalda; si no hay ninguno, escribe «sin base en el curso: corrección orientativa»>
            No inventes reglas gramaticales ni nombres de casos.

        """.trimIndent() + "\n" + (context?.materialBlock() ?: "MATERIAL DEL CURSO: ninguno para esta frase.\n")),
        ChatMessage(ChatRole.USER, "Frase del alumno: " + sentence.trim().take(600))), maxTokens = 200, temperature = 0.1)

    private val spanishWords = setOf("el", "la", "los", "las", "que", "de", "y", "es", "estoy", "gracias", "tú", "tu", "muy", "pero",
        "con", "para", "por", "bien", "qué", "cómo", "como", "está", "estás", "hola", "yo", "eso", "significa", "en", "un", "una")
    private val basqueWords = setOf("eta", "da", "naiz", "zara", "zer", "nola", "bai", "ez", "dut", "duzu", "dago", "nago", "zaude",
        "ondo", "eskerrik", "asko", "kaixo", "zu", "ni", "nire", "zure", "egun", "on", "bizi", "moduz", "gaur", "oso")
    fun looksSpanish(text: String): Boolean {
        val words = text.lowercase().split(Regex("[^\\p{L}]+")).filter { it.isNotBlank() }
        val es = words.count { it in spanishWords } + text.count { it == '¿' || it == '¡' } * 2
        val eu = words.count { it in basqueWords }
        return es >= 2 && es > eu
    }
}
