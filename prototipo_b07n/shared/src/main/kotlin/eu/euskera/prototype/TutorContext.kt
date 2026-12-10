package eu.euskera.prototype

import eu.euskera.prototype.content.ContentRepository
import eu.euskera.prototype.content.Lesson
import eu.euskera.prototype.content.LessonPhase
import eu.euskera.prototype.content.LessonStep

/** One citable piece of course material handed to the model. */
data class TutorFragment(val id: String, val label: String, val text: String, val references: List<String> = emptyList())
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

    fun build(content: ContentRepository, lesson: Lesson, step: LessonStep?, attempt: TutorAttempt? = null,
        question: String? = null): TutorContext {
        val raw = mutableListOf<Pair<String, Pair<String, List<String>>>>()
        fun add(label: String, text: String?, refs: List<String> = emptyList()) {
            val clean = text?.trim().orEmpty()
            if (clean.isNotEmpty()) raw += label to (clean.take(MAX_FRAGMENT_CHARS) to refs)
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
                add("Explicación del dossier de fuentes para este ejercicio", c.textEs, c.references)
            }
        }
        // B22 cards declare their scope as the B20 identity reading; outside it they only add noise.
        if (GuidedConsultation.supports(lesson)) guidedCards(listOfNotNull(question, step?.textEu, attempt?.answer)).forEach { (label, text, refs) -> add(label, text, refs) }
        var total = 0
        val fragments = raw.takeWhile { (label, body) -> total += label.length + body.first.length; total <= MAX_TOTAL_CHARS }
            .mapIndexed { index, (label, body) -> TutorFragment("F${index + 1}", label, body.first, body.second) }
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

object TutorPrompts {
    const val NO_BASIS = "No tengo base en el curso para explicarlo con seguridad."
    const val AI_LABEL = "Generado por IA local; puede equivocarse"
    const val MAX_HISTORY = 8

    fun outcomeMeaning(wire: String) = when (wire) {
        "accepted" -> "accepted · la respuesta coincide con una respuesta respaldada por las fuentes"
        "rejected" -> "rejected · esta alternativa concreta no corresponde al texto o a la regla indicada"
        else -> "needs_review · pendiente de revisión; NO es un error confirmado"
    }

    private fun groundedSystem(context: TutorContext) = """
        Eres el tutor de euskera de una aplicación de estudio. El alumno es hispanohablante de nivel A1–A2.
        Responde en español y en este formato exacto:
        Cita: «<frase copiada LITERALMENTE del material>» [Fn]
        Explicación: <2 a 4 frases cortas que expliquen la cita, sin añadir nada que no esté en el material>
        Reglas obligatorias:
        1. Explica SOLO con el MATERIAL DEL CURSO de abajo. No uses conocimientos propios de gramática vasca: ni reglas, ni nombres de casos, ni sufijos, ni etimologías que no aparezcan en el material.
        2. La cita debe copiarse letra por letra de un fragmento; la app la comprobará.
        3. Si ningún fragmento responde directamente a la pregunta, o solo en parte, responde SOLO: «$NO_BASIS» y, en otra línea, «Relee: [Fn]» con el fragmento más cercano.
        4. Si el resultado es needs_review, no digas que la respuesta es incorrecta.
        5. No inventes ejemplos nuevos en euskera; usa solo los que aparecen en el material.
        6. No reveles la solución de un ejercicio que el alumno todavía no ha respondido.
        Ejemplo, con un material donde [F1] dice «Kaixo: hola.»:
        Pregunta: ¿Qué significa kaixo? → Cita: «Kaixo: hola.» [F1]
        Explicación: Kaixo es un saludo que equivale a hola.
        Pregunta: ¿Cómo se forma el pasado? → $NO_BASIS
        Relee: [F1]

    """.trimIndent() + "\n" + context.materialBlock()

    fun explain(context: TutorContext) = TutorRequest(listOf(
        ChatMessage(ChatRole.SYSTEM, groundedSystem(context)),
        ChatMessage(ChatRole.USER, "Explícame el resultado de mi respuesta en este ejercicio, citando el material.")))

    fun ask(context: TutorContext, question: String) = TutorRequest(listOf(
        ChatMessage(ChatRole.SYSTEM, groundedSystem(context)),
        ChatMessage(ChatRole.USER, question.trim().take(600))))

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

/** Deterministic check of the model's citations against the material actually delivered.
 * A quote counts only if it appears verbatim (ignoring case and spacing) in the fragment it cites. */
data class GroundingCheck(val abstained: Boolean, val quotes: List<String>, val unverifiedQuotes: Int, val unknownFragments: Set<String>) {
    val verifiedQuotes get() = quotes.size
    val grounded get() = abstained || (verifiedQuotes > 0 && unverifiedQuotes == 0 && unknownFragments.isEmpty())
    val warning: String? get() = if (grounded) null else
        "No he podido comprobar que esta explicación salga del material del curso. Tómala con cautela."
}
object TutorGrounding {
    private val quote = Regex("[«\"“]([^»\"”]{4,400})[»\"”]\\s*((?:\\[F\\d+]\\s*)*)")
    private val ref = Regex("\\[(F\\d+)]")
    private fun norm(s: String) = s.lowercase().replace(Regex("\\s+"), " ").trim().trimEnd('.', ',', ';', ':')
    fun check(answer: String, context: TutorContext): GroundingCheck {
        val known = context.fragments.associateBy { it.id }
        val abstained = answer.contains(TutorPrompts.NO_BASIS.removeSuffix("."))
        val ok = mutableListOf<String>(); var bad = 0
        quote.findAll(answer).forEach { m ->
            val text = norm(m.groupValues[1])
            if (text == norm(TutorPrompts.NO_BASIS)) return@forEach
            val cited = ref.findAll(m.groupValues[2]).map { it.groupValues[1] }.toList()
            val pool = if (cited.isEmpty()) known.values.toList() else cited.mapNotNull { known[it] }
            if (pool.any { norm(it.text).contains(text) }) ok += m.groupValues[1].trim() else bad++
        }
        val unknown = ref.findAll(answer).map { it.groupValues[1] }.filter { it !in known }.toSet()
        // The same quote may appear twice (nested quotes in the explanation); keep the longest distinct ones.
        val quotes = ok.distinctBy(::norm).let { all -> all.filter { q -> all.none { it != q && norm(it).contains(norm(q)) } } }
        return GroundingCheck(abstained, quotes, bad, unknown)
    }
}
