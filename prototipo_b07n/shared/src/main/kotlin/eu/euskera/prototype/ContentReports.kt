package eu.euskera.prototype

import kotlinx.serialization.json.*
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption

/** Version shown in a reported fault. Keep it equal to packageVersion in desktop/build.gradle.kts (a test checks it). */
const val APP_VERSION = "0.4.0"

/** What the learner says is wrong. [label] is the option in the dialog; [wire] goes into the copied text. */
enum class ReportKind(val wire: String, val label: String) {
    WRONG_BASQUE("wrong_basque", "El euskera de la app está mal"),
    MY_ANSWER_VALID("my_answer_valid", "Mi respuesta también vale"),
    CONFUSING("confusing", "La explicación o la traducción confunde"),
    AUDIO("audio", "El audio se oye mal"),
    OTHER("other", "Otra cosa");
    /** Lower-case form for the copied text. */
    val inText: String get() = label.replaceFirstChar { it.lowercase() }
    companion object { fun parse(wire: String) = entries.single { it.wire == wire } }
}

/** Where the fault was seen: a unit and step, and optionally its task and the Basque phrase on screen. */
data class ReportPlace(val unitId: String, val unitVersion: String, val unitTitle: String, val stepId: String? = null,
    val taskId: String? = null, val taskVersion: String? = null, val phrase: String? = null, val answer: String? = null) {
    /** One line for the dialog and the list: unit title, then the step. */
    val summary: String get() = listOfNotNull(unitTitle, stepId?.let { "paso $it" }).joinToString(" · ")
}

/**
 * A fault in the course content noted by the learner. Kept only on this computer: nothing is sent over the network.
 * [answer] is the learner's own answer and is only present when they ticked the box to include it.
 */
data class ContentReport(val id: String, val kind: ReportKind, val place: ReportPlace, val comment: String, val answer: String?) {
    /**
     * Text the learner pastes in the Reddit thread or a repository issue. Every line is indented four spaces, which
     * Reddit and GitHub show as a block with the line breaks kept. No name, path, device, date or progress.
     */
    fun text(version: String = APP_VERSION): String = buildList {
        add("Fallo señalado · euskera $version")
        add("Unidad: ${place.unitId} ${place.unitVersion} (${place.unitTitle})")
        place.stepId?.let { add("Paso: $it") }
        place.taskId?.let { add("Tarea: $it ${place.taskVersion.orEmpty()}".trimEnd()) }
        place.phrase?.let { add("Frase: $it") }
        add("Tipo: ${kind.inText}")
        answer?.let { add("Mi respuesta: $it") }
        if (comment.isNotBlank()) add("Comentario: $comment")
    }.joinToString("\n") { "    " + ContentReports.oneLine(it) }
}

/** Reports live in one small JSON file of the profile, outside SQLite, the learning log and the ZIP backup. */
object ContentReports {
    const val FILE = "content-reports.json"
    const val MAX_REPORTS = 200
    const val MAX_COMMENT = 500
    const val MAX_ANSWER = 300
    private const val MAX_FIELD = 300

    /** Control characters and line breaks become spaces, so a comment cannot forge another field of the text. */
    internal fun oneLine(s: String) = nfc(s).map { if (it.isISOControl() || it == ' ' || it == ' ') ' ' else it }
        .joinToString("").replace(Regex(" {2,}"), " ").trim()
    private fun clean(s: String, max: Int) = oneLine(s).take(max)

    fun list(store: Store): List<ContentReport> = synchronized(store) { read(File(store.directory, FILE)) }

    fun add(store: Store, kind: ReportKind, place: ReportPlace, comment: String, includeAnswer: Boolean): ContentReport = synchronized(store) {
        val file = File(store.directory, FILE)
        val current = read(file)
        check(current.size < MAX_REPORTS) { "REPORTS_FULL" }
        val safePlace = place.copy(unitId = clean(place.unitId, MAX_FIELD), unitVersion = clean(place.unitVersion, 40),
            unitTitle = clean(place.unitTitle, MAX_FIELD), stepId = place.stepId?.let { clean(it, MAX_FIELD) },
            taskId = place.taskId?.let { clean(it, MAX_FIELD) }, taskVersion = place.taskVersion?.let { clean(it, 40) },
            phrase = place.phrase?.let { clean(it, MAX_FIELD) }?.takeIf { it.isNotEmpty() }, answer = null)
        val answer = if (includeAnswer) place.answer?.let { clean(it, MAX_ANSWER) }?.takeIf { it.isNotEmpty() } else null
        val report = ContentReport(uuid(), kind, safePlace, clean(comment, MAX_COMMENT), answer)
        write(file, current + report)
        report
    }

    fun remove(store: Store, id: String) = synchronized(store) {
        val file = File(store.directory, FILE)
        write(file, read(file).filter { it.id != id })
    }

    /** All reports, ready to paste, separated by a blank line. */
    fun allText(reports: List<ContentReport>, version: String = APP_VERSION) = reports.joinToString("\n\n") { it.text(version) }

    /** Part of erasing the profile. */
    fun erase(store: Store) = synchronized(store) {
        for (name in listOf(FILE, "$FILE.tmp")) File(store.directory, name).let { check(!it.exists() || it.delete()) { "REPORTS_DELETE" } }
    }

    private fun read(file: File): List<ContentReport> {
        if (!file.exists()) return emptyList()
        require(file.length() <= 1024 * 1024) { "REPORTS_SIZE" }
        val root = strictJson(file.readText(Charsets.UTF_8)).jsonObject
        require(root["version"]?.jsonPrimitive?.int == 1) { "REPORTS_VERSION" }
        return root.getValue("reports").jsonArray.map { item ->
            val o = item.jsonObject
            fun opt(key: String) = o[key]?.takeIf { it !is JsonNull }?.jsonPrimitive?.content
            ContentReport(o.string("id"), ReportKind.parse(o.string("kind")),
                ReportPlace(o.string("unit_id"), o.string("unit_version"), o.string("unit_title"), opt("step_id"),
                    opt("task_id"), opt("task_version"), opt("phrase")),
                o.string("comment"), opt("answer"))
        }
    }

    private fun write(file: File, reports: List<ContentReport>) {
        fun n(v: String?) = v?.let(::JsonPrimitive) ?: JsonNull
        val body = obj("version" to JsonPrimitive(1), "reports" to JsonArray(reports.map { r ->
            obj("id" to str(r.id), "kind" to str(r.kind.wire), "unit_id" to str(r.place.unitId), "unit_version" to str(r.place.unitVersion),
                "unit_title" to str(r.place.unitTitle), "step_id" to n(r.place.stepId), "task_id" to n(r.place.taskId),
                "task_version" to n(r.place.taskVersion), "phrase" to n(r.place.phrase), "comment" to str(r.comment), "answer" to n(r.answer))
        }))
        if (reports.isEmpty()) { check(!file.exists() || file.delete()) { "REPORTS_DELETE" }; return }
        val temp = File(file.parentFile, "${file.name}.tmp")
        temp.writeText(body.toString(), Charsets.UTF_8)
        Files.move(temp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
    }
}

/** The first-run screen is shown once per profile; erasing the profile shows it again at the next start. */
object FirstRun {
    const val FILE = "first-run-seen"
    fun pending(store: Store) = !File(store.directory, FILE).exists()
    fun done(store: Store) { File(store.directory, FILE).let { if (!it.exists()) it.writeText("1", Charsets.UTF_8) } }
    fun reset(store: Store) { File(store.directory, FILE).let { check(!it.exists() || it.delete()) { "FIRST_RUN_DELETE" } } }
}
