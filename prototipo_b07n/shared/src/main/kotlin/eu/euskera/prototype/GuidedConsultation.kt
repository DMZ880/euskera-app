package eu.euskera.prototype

import eu.euskera.prototype.content.Lesson
import java.text.Normalizer
import java.util.Locale

enum class SupportStatus(val wire: String) { SUPPORTED("supported"), UNCERTAIN("uncertain"), ABSTAIN("abstain") }

data class GuidedSource(val id: String, val title: String, val locator: String, val url: String,
    val version: String, val checkedOn: String = "2026-12-06")
data class GuidedClaim(val id: String, val textEs: String, val examplesEu: String, val sourceIds: List<String>)
data class GuidedCard(val id: String, val titleEs: String, val titleEu: String, val keywords: List<String>,
    val claims: List<GuidedClaim>, val limitationEs: String, val status: SupportStatus,
    val version: String = "1.0.0", val permission: String = "encargo-b22-2026-12-06:private/consult,index_private",
    val origin: String = "Original por Codex, GPT-6; revisión del servicio no expuesta; sin revisión profesional")
data class GuidedReply(val status: SupportStatus, val card: GuidedCard? = null, val sources: List<GuidedSource> = emptyList())

/** Closed original catalog, never a scanner over documents, keys, student profiles or assessment repositories.
 * Search finds candidate TITLES; only explicit card selection displays its fixed explanation. No query evaluation.
 * Bindings record documentary correspondence; they do not prove linguistic validation by a professional.
 */
object GuidedConsultation {
    const val VERSION = "b22-guided-1.0.0"
    const val NOTICE = "Consulta guiada local · fichas preescritas contrastadas con fuentes, sin revisión profesional. No es un tutor IA."
    const val ABSTENTION = "No puedo responder con respaldo suficiente en estas fichas. No se considera un error. Prueba con una duda de la lección o consulta una referencia especializada."
    private const val HABE = "HABE-A1E01"
    private const val IZAN = "ETXEPARE-IZAN"
    private const val PRONOUNS = "EUSKALTZAINDIA-NI-ZU"
    private const val NOR = "EUSKALTZAINDIA-NOR"
    val sources: List<GuidedSource> = listOf(
        GuidedSource(HABE, "HABE · Bagoaz A1E01 · Nor zara zu?", "Guía del profesor, página PDF 2, §§3.1–3.2",
            "https://www.ikasbil.eus/documents/20928/15578709/A1E01i.pdf/0502112b-830e-4207-b1af-ea4a53bfd4bb#page=2",
            "A1E01i.pdf; edición no indicada; localizador B20, comprobado 06/12/2026"),
        GuidedSource(IZAN, "Igartua y Zabaltza · Instituto Vasco Etxepare · Breve historia de la lengua vasca",
            "Página PDF 21, tabla española de izan y *edun, presente, tres primeras filas",
            "https://www.euskadi.eus/web01-a2aznscp/es/k75aWebPublicacionesWar/k75aObtenerPublicacionDigitalServlet?C_IDIOM=es&FORMATO=.pdf&N_EDIC=0001&N_LIBR=051143&R01HNoPortal=true#page=21", "2012, ISBN 978-84-614-9752-2"),
        GuidedSource(PRONOUNS, "Euskaltzaindia · Euskararen Gramatika", "§13.3.1a (ni) y §13.3.3a (zu)",
            "https://www.euskaltzaindia.eus/index.php?Itemid=&kodea=1303&lang=eu-ES&option=com_liburuak&task=gramatika",
            "Versión web consultada 06/12/2026; sin revisión inmutable publicada en la ficha"),
        GuidedSource(NOR, "Euskaltzaindia · Euskararen Gramatika", "§13.10.3a, primer párrafo, nor interrogativo",
            "https://www.euskaltzaindia.eus/index.php?Itemid=1765&kodea=131003&lang=eu-ES&option=com_liburuak&task=gramatika",
            "Versión web consultada 06/12/2026; sin revisión inmutable publicada en la ficha")
    )
    private val forms = GuidedClaim("singular-izan", "En estas identificaciones en presente: primera persona singular → naiz; segunda → zara; tercera → da.",
        "Ni Leire naiz. Zu Markel zara. Ane da.", listOf(IZAN, PRONOUNS))
    private val presentations = GuidedClaim("presentation-variants", "En una presentación como la de la lección puedes responder con el nombre solo, con nombre + naiz o con ni + nombre + naiz. Omitir ni en estos modelos es una variante válida.",
        "Leire. / Leire naiz. / Ni Leire naiz.", listOf(HABE))
    private val question = GuidedClaim("identity-question", "Nor pregunta por personas. En el primer encuentro de la lección, Nor zara zu? permite preguntar quién es la otra persona; el contexto concreta que se pide el nombre.",
        "Nor zara zu? — Leire naiz.", listOf(NOR, HABE))
    private val pronouns = GuidedClaim("speaker-listener", "Ni es la primera persona singular y remite a quien habla. Zu es la segunda persona singular de uso neutro habitual.",
        "Ni Leire naiz. Zu Markel zara.", listOf(PRONOUNS, IZAN))
    private val model = GuidedClaim("question-model", "La guía de HABE ofrece el modelo Nor zara (zu)? para preguntar el nombre en una presentación.",
        "Nor zara? / Nor zara zu?", listOf(HABE))
    // Exact claim -> exact supporting source set, checked against the actual sections in FUENTES.md.
    // An existing but irrelevant source fails closed. New claims require a new documentary check.
    private val bindings = listOf(forms, presentations, question, pronouns, model).associateBy { it.id }
    val cards: List<GuidedCard> = listOf(
        GuidedCard("izan", "¿Cuándo uso naiz, zara y da?", "Noiz erabili naiz, zara eta da?",
            listOf("izan", "naiz", "zara", "da", "verbo", "presente", "aditza", "pertsona", "conjugación"),
            listOf(forms), "Se limita a la identificación singular en presente de B20; no explica otros tiempos, auxiliares o tratamientos.", SupportStatus.SUPPORTED),
        GuidedCard("variants", "¿Puedo presentarme sin ni?", "Ni gabe aurkez naiteke?",
            listOf("presentarme", "presentación", "sin ni", "omitir", "variante", "Leire naiz", "Xabi naiz", "ni gabe", "aurkez", "izena"),
            listOf(presentations), "Son modelos válidos en este encuentro; no se afirma que agoten las presentaciones ni que uno sea mejor por estilo.", SupportStatus.SUPPORTED),
        GuidedCard("nor", "¿Qué pregunta Nor zara zu?", "Zer galdetzen du Nor zara zu galderak?",
            listOf("nor", "quién", "pregunta", "identidad", "nombre", "galdetzen", "galdera"),
            listOf(question), "Esta explicación se refiere al contexto de primer encuentro, no a todos los usos de nor.", SupportStatus.SUPPORTED),
        GuidedCard("pronouns", "¿A quién se refieren ni y zu?", "Nor dira ni eta zu?",
            listOf("pronombre", "ni", "zu", "habla", "escucha", "yo", "tú", "izenordain", "hiztun", "entzule"),
            listOf(pronouns), "No se extiende a hika ni a tratamientos regionales.", SupportStatus.SUPPORTED),
        GuidedCard("order", "¿Es el único orden posible?", "Hitz ordena bakarra da?",
            listOf("orden", "ordenar", "único", "hitz", "ordena", "bakarra"),
            listOf(model), "Respaldo parcial: esta fuente muestra un modelo; no justifica declarar incorrectos todos los demás órdenes. No puedo resolver aquí su naturalidad o foco; no los marco como error.", SupportStatus.UNCERTAIN),
        GuidedCard("zera", "¿Y si encuentro zera en lugar de zara?", "Zera ala zara?",
            listOf("zera", "dialecto", "regional", "euskalki"),
            listOf(forms), "Respaldo parcial: la tabla respalda zara en el modelo de B20, pero no resuelve el uso de zera. No puedo juzgar esa variante con estas fuentes; no la marco como error.", SupportStatus.UNCERTAIN)
    )

    fun supports(lesson: Lesson): Boolean = lesson.packageRef.id == "euskera.personal.identidad" &&
        lesson.packageRef.version == "1.0.0" && lesson.unit.id == "b20.personal.identity.unit" && lesson.unit.version == "1.0.0" &&
        lesson.manifestSha256 == "2ee3c2eb710f842da786b2b5835937b509332cba288ed182ceaa759733eed9a4"

    private fun normalized(s: String) = Normalizer.normalize(s, Normalizer.Form.NFD)
        .replace(Regex("\\p{M}+"), "").lowercase(Locale.ROOT).replace(Regex("[^\\p{L}\\p{N}]+"), " ").trim()

    fun search(query: String): List<GuidedCard> {
        if (query.isBlank() || query.length > 256) return emptyList()
        val tokens = normalized(query).split(' ').filter { it.isNotBlank() }.toSet()
        return cards.map { card -> card to card.keywords.count { keyword ->
            normalized(keyword).split(' ').all { it in tokens }
        } }.filter { it.second > 0 }.sortedByDescending { it.second }.map { it.first }
    }

    fun select(id: String): GuidedReply = checked(cards.singleOrNull { it.id == id }, sources)

    internal fun checked(card: GuidedCard?, availableSources: List<GuidedSource>): GuidedReply {
        if (card == null || card !in cards || card.status == SupportStatus.ABSTAIN || card.claims.isEmpty() ||
            card.claims.any { it != bindings[it.id] }) return GuidedReply(SupportStatus.ABSTAIN)
        val ids = card.claims.flatMap { it.sourceIds }.distinct()
        // Full records, not only IDs or URL existence: no substitution of page, locator, title or version.
        val resolved = ids.map { id -> availableSources.singleOrNull { it.id == id } }
        if (resolved.any { it == null || it !in sources }) return GuidedReply(SupportStatus.ABSTAIN)
        return GuidedReply(card.status, card, resolved.filterNotNull())
    }
}
