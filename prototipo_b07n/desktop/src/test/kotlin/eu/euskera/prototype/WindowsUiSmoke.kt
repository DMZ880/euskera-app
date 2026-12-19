package eu.euskera.prototype

import java.awt.GraphicsEnvironment
import java.awt.Window
import java.awt.event.WindowEvent
import java.io.File
import java.nio.file.Files
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import javax.accessibility.*
import javax.swing.SwingUtilities
import javax.swing.Timer
import kotlin.concurrent.thread
import kotlin.system.exitProcess

/** Real Compose window + Java accessibility actions; no Robot, screenshots or repository assertions. */
object WindowsUiSmoke {
    @JvmStatic fun main(args: Array<String>) {
        check(System.getProperty("os.name").startsWith("Windows")) { "UI_ENVIRONMENT: Windows required" }
        check(!GraphicsEnvironment.isHeadless()) { "UI_ENVIRONMENT: a graphical desktop is required; compilation is not a UI PASS" }
        if (args.isNotEmpty()) { session(args[0], File(args[1])); return }
        val root = Files.createTempDirectory("euskera-ui-smoke-").toFile().canonicalFile
        val output = File(System.getProperty("ui.smoke.output", "build/ui-smoke")).absoluteFile.apply { mkdirs() }
        listOf("result.txt", "create.log", "reopen.log", "controlled-failure.log").forEach { File(output, it).delete() }
        try {
            check(root.listFiles()!!.isEmpty()) { "PROFILE: expected an empty temporary directory" }
            check(runSession("progress-empty", root, File(output, "progress-empty.log")) == 0) { "PROGRESS_EMPTY: no-data panel failed" }
            check(runSession("create", root, File(output, "create.log")) == 0) { "CREATE: learning journey failed; see create.log" }
            check(runSession("reopen", root, File(output, "reopen.log")) == 0) { "REOPEN: progress/card did not survive; see reopen.log" }
            check(runSession("restore", root, File(output, "restore.log")) == 0) { "RESTORE: import into empty profile failed; see restore.log" }
            check(runSession("restored-reopen", root, File(output, "restored-reopen.log")) == 0) { "RESTORED_REOPEN: restored data did not survive; see restored-reopen.log" }
            check(runSession("adaptive", root, File(output, "adaptive.log")) == 0) { "ADAPTIVE: evidence did not change recommendation or pending blocked continuation; see adaptive.log" }
            check(runSession("assessment", root, File(output, "assessment.log")) == 0) { "ASSESSMENT: reserved journey failed" }
            check(runSession("assessment-reopen", root, File(output, "assessment-reopen.log")) == 0) { "ASSESSMENT_REOPEN: evidence did not survive offline" }
            check(runSession("assessment-empty", root, File(output, "assessment-empty.log")) == 0) { "ASSESSMENT_EMPTY: missing bank blocked practice" }
            println("PASS B19 real UI: empty/data panels, measured activity, summaries, practice navigation, restore and offline reopen")
            println("PASS B18 real UI: isolated reserved tasks, per-skill pending/absent coverage, offline reopen and missing bank")
            println("PASS B17 real UI: valid evidence changes recommended activity; pending human task permits next activity")
            println("PASS B16 portable ZIP: real export/import/confirmation, empty target, double import, new JVM, exact UI date/progress/card")
            println("PASS UI journey: answer/feedback, word/card, normal close, new JVM, progress/card restored")
            // Deliberate DATA fault, only after the positive run and only in this throwaway profile.
            // The very same UI verifier must fail specifically at the missing-card assertion.
            Store(File(root, "profile")).use { it.exec("DELETE FROM vocabulary_cards") }
            val log = File(output, "controlled-failure.log")
            val code = runSession("reopen", root, log)
            val missingCardFailure = log.readText(Charsets.UTF_8).lineSequence().any {
                it.startsWith("java.lang.IllegalStateException: UI_ASSERT[REOPEN_CARD]:")
            }
            check(code == 1 && missingCardFailure) {
                "FAULT_DETECTION: expected missing-card UI failure, got exit=$code; see controlled-failure.log"
            }
            println("PASS controlled failure: same reopen verifier rejected a missing persisted card (expected FAIL)")
            File(output, "result.txt").writeText("PASS real Windows UI journey\nPASS controlled missing-card detection\n", Charsets.UTF_8)
        } finally {
            // Resolve and validate the absolute deletion target: never accept a user-supplied profile.
            check(root.parentFile == File(System.getProperty("java.io.tmpdir")).canonicalFile && root.name.startsWith("euskera-ui-smoke-"))
            root.deleteRecursively()
        }
    }

    private fun runSession(mode: String, root: File, log: File): Int {
        val java = File(System.getProperty("java.home"), "bin/java.exe").absolutePath
        // Java argfile avoids the Windows command line length limit; contains no secrets.
        val argfile = File(root, "launch.args")
        val runtimeHome = File(root, "runtime-home").apply { mkdirs() }
        // Keep the native DLL and its ICU data adjacent, without Skiko's extra hash directory.
        // Long sandbox TEMP paths otherwise exceed the native Windows loader's path buffer.
        // Both resources come unchanged from the already locked/verified runtime JAR.
        val native = File(root, "native").apply { mkdirs() }
        for (name in listOf("skiko-windows-x64.dll", "icudtl.dat")) {
            val target = File(native, name)
            if (!target.exists()) requireNotNull(javaClass.getResourceAsStream("/$name")) { "UI_ENVIRONMENT: missing runtime resource $name" }
                .use { input -> target.outputStream().use { input.copyTo(it) } }
        }
        fun quote(value: String) = "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\""
        argfile.writeText(listOf("--enable-native-access=ALL-UNNAMED", "-Dfile.encoding=UTF-8", "-Djava.awt.headless=false",
            "-Dstdout.encoding=UTF-8", "-Dstderr.encoding=UTF-8",
            quote("-Duser.home=${runtimeHome.path}"),
            quote("-Dskiko.library.path=${native.path}"),
            "-cp", quote(System.getProperty("java.class.path")), WindowsUiSmoke::class.java.name, mode, quote(root.path)).joinToString("\n"), Charsets.UTF_8)
        val process = ProcessBuilder(java, "@${argfile.path}").redirectErrorStream(true).redirectOutput(log).start()
        try {
            check(process.waitFor(150, TimeUnit.SECONDS)) { "UI_TIMEOUT[$mode]: process did not finish in 150s" }
            val text = log.readText(Charsets.UTF_8)
            print(text)
            check(!text.contains("FocusRequester is not initialized")) { "UI_UNATTACHED_FOCUS:$mode" }
            return process.exitValue()
        } finally { if (process.isAlive) { process.destroyForcibly(); process.waitFor(10, TimeUnit.SECONDS) } }
    }

    private fun session(mode: String, root: File) {
        require(mode in setOf("create", "reopen", "restore", "restored-reopen", "adaptive", "assessment", "assessment-reopen", "assessment-empty", "progress-empty"))
        require(root.canonicalFile.parentFile == File(System.getProperty("java.io.tmpdir")).canonicalFile && root.name.startsWith("euskera-ui-smoke-"))
        val assessmentMode = mode.startsWith("assessment")
        val assessmentFixture = if (assessmentMode && mode != "assessment-empty") AssessmentFixture(File(root,"assessment-fixture").apply { mkdirs() }).also {
            if (mode == "assessment") it.install()
        } else null
        val fixtureRoot = if (mode == "progress-empty") File(root, "progress-empty-fixture").apply { mkdirs() } else if (mode == "adaptive") File(root, "adaptive-fixture").apply { check(mkdir()) } else root
        val repo = UiSmokeFixture.repository(fixtureRoot, install = mode in setOf("create", "adaptive", "progress-empty"), alternative = mode == "adaptive")
        val home = File(root, if (mode == "progress-empty") "progress-empty-profile" else if (assessmentMode) "assessment-profile" else if(mode == "adaptive") "adaptive-profile" else if(mode in setOf("restore","restored-reopen")) "restored-profile" else "profile")
        if (mode in setOf("create","restore")) check(!home.exists())
        thread(name = "UI-accessibility-driver", isDaemon = true) {
            try {
                val ui = AccessibleUi()
                ui.read("Disponibilidad del estudio", "B21_OFFLINE_CORE", timeoutSeconds = 90) { it.contains("Lecciones, vocabulario y repaso funcionan sin gateway") }
                if (mode == "progress-empty") {
                    ui.click("Abrir progreso")
                    ui.text("Tiempo activo de progreso", "Sin medición de tiempo activo", "B19_NO_MEASUREMENT")
                    ui.read("Retención observada", "B19_INSUFFICIENT_RECALL") { it.contains("Datos insuficientes (0/0") }
                    ui.read("Progreso reading", "B19_NO_SAMPLES") { it.startsWith("Lectura: 0 intentos") && it.contains("0 rechazos confirmados") }
                    ui.read("Progreso reservado reading", "B19_NO_RESERVED_BANK") { it.contains("0 muestras nuevas admisibles") }
                    ui.click("Practicar desde progreso")
                    ui.text("Paso actual de la lección", "Situación exclusiva de prueba UI.", "B19_NO_DATA_PRACTICE")
                    ui.close(); return@thread
                }
                if (assessmentMode) {
                    ui.click("Abrir evaluaciones")
                    if (mode == "assessment-empty") {
                        ui.text("Estado de evaluación", "No hay evaluaciones disponibles", "B18_NO_BANK")
                        ui.read("Evidencia de evaluación reading", "B18_HISTORY_WITHOUT_BANK") { it.startsWith("Lectura: 2 muestras;") && it.contains("0 nuevas admisibles") }
                        ui.click("Practicar recomendación")
                        ui.text("Paso actual de la lección", "Situación exclusiva de prueba UI.", "B18_PRACTICE_WITHOUT_BANK")
                        ui.close(); return@thread
                    }
                    if (mode == "assessment") {
                        ui.click("Evaluación sin ayudas")
                        ui.click("Iniciar evaluación 1")
                        for (i in 1..3) {
                            ui.read("Tarea de evaluación", "B18_QUESTION_$i") { it.isNotBlank() }
                            ui.enter("Respuesta de evaluación 1", "reserved-secret-$i")
                            ui.click("Enviar tarea de evaluación")
                        }
                        ui.text("Estado de evaluación", "Evaluación terminada. Evidencia por destreza.", "B18_COMPLETED")
                    }
                    ui.read("Evidencia de evaluación reading", "B18_READING") { it.startsWith("Lectura: 2 muestras; 2 aceptadas, 0 rechazadas, 0 pendientes; 2 nuevas admisibles") }
                    ui.read("Evidencia de evaluación writing", "B18_WRITING_PENDING") { it.startsWith("Escritura: 1 muestras; 0 aceptadas, 0 rechazadas, 1 pendientes; 0 nuevas admisibles") }
                    val labels = mapOf("listening" to "Comprensión oral", "speaking" to "Expresión oral", "interaction" to "Interacción oral")
                    for ((skill,label) in labels) ui.text("Evidencia de evaluación $skill", "$label: Sin evidencia", "B18_ABSENT_$skill")
                    ui.click("Abrir progreso")
                    ui.read("Progreso reservado reading", "B19_RESERVED_SUMMARY_ONLY") { it.startsWith("Lectura reservada: 2 muestras nuevas admisibles; 2 enviadas históricas") }
                    ui.close(); return@thread
                }
                if (mode == "adaptive") {
                    ui.text("Actividad del plan", UiSmokeFixture.title, "B17_INITIAL_ACTIVITY")
                    ui.click("Practicar recomendación")
                    ui.click("Continuar lección")
                    ui.text("Paso actual de la lección", "Modelo exclusivo de prueba UI.", "B17_INPUT")
                    ui.click("Continuar lección")
                    ui.click("Cambiar uso de ayudas")
                    ui.enter("Respuesta 1 de la lección", "kaixo")
                    ui.click("Enviar respuesta")
                    ui.text("Estado de la lección", "Coincide con una respuesta declarada para esta tarea.", "B17_VALID_EVIDENCE")
                    ui.text("Actividad del plan", UiSmokeFixture.alternative, "B17_DIFFERENT_ACTIVITY_FROM_EVIDENCE")
                    ui.click("Continuar lección")
                    ui.enter("Respuesta 1 de la lección", "respuesta dudosa")
                    ui.click("Enviar respuesta")
                    ui.text("Estado de la lección", "Pendiente de revisión; no se considera un error confirmado. Puedes volver a intentarlo.", "B17_HUMAN_PENDING")
                    ui.click("Continuar lección")
                    ui.text("Paso actual de la lección", "Revisión exclusiva de prueba UI.", "B17_NEXT_AFTER_PENDING")
                    ui.text("Actividad del plan", UiSmokeFixture.alternative, "B17_ALTERNATIVE_STILL_AVAILABLE")
                    ui.click("Practicar recomendación")
                    ui.text("Paso actual de la lección", "Situación exclusiva de prueba UI.", "B17_CHOSE_ALTERNATIVE")
                    ui.close()
                    return@thread
                }
                fun importCopy() {
                    ui.click("Importar copia local")
                    ui.click("Confirmar importación local")
                    ui.read("Estado de la copia","B16_IMPORT_COMMITTED") { it.startsWith("Importación completada") }
                }
                if(mode=="restore") importCopy()
                ui.click("Actualizar lecciones")
                ui.click("Abrir lección: ${UiSmokeFixture.title}")
                // Concentration: the open lesson replaces the menus with «Salir» and the unit in the header.
                ui.read("En foco", "FOCUS_HEADER") { it.isNotBlank() }
                ui.absent("Ir a repaso", "FOCUS_HIDES_MENUS")
                if (mode == "create") {
                    ui.text("Paso actual de la lección", "Situación exclusiva de prueba UI.", "OPEN_LESSON")
                    ui.click("Continuar lección")
                    ui.text("Paso actual de la lección", "Modelo exclusivo de prueba UI.", "INPUT")
                    ui.click("Continuar lección")
                    ui.text("Paso actual de la lección", UiSmokeFixture.practice, "PRACTICE")
                    ui.click("Medición de estudio")
                    ui.read("Motivo del plan", "B17_NO_EVIDENCE") { it.startsWith("Evidencia insuficiente") }
                    ui.click("Cambiar uso de ayudas")
                    ui.enter("Respuesta 1 de la lección", "incorrecta")
                    ui.click("Enviar respuesta")
                    ui.text("Estado de la lección", "No coincide con el conjunto cerrado revisado de esta tarea. Puedes volver a intentarlo.", "REJECTED_FEEDBACK")
                    // A rejected answer shows at once what changes against the nearest declared answer.
                    ui.description("Diferencia con la respuesta contrastada", "DIFF_ON_REJECTED") { it.contains("Tu respuesta: incorrecta.") && it.contains("«incorrecta» → «kaixo»") }
                    ui.absent("Comparar con la respuesta contrastada", "DIFF_NO_TOGGLE_WHEN_REJECTED")
                    // «Señalar un fallo»: the own answer only goes in when ticked; the preview is exactly what is copied.
                    ui.click("Señalar un fallo")
                    ui.enabled("Guardar y copiar el fallo", false, "REPORT_NEEDS_KIND")
                    ui.click("Tipo de fallo: Mi respuesta también vale")
                    ui.description("Texto del fallo", "REPORT_WITHOUT_ANSWER") { it.contains("Tipo: mi respuesta también vale") && !it.contains("Mi respuesta: ") }
                    ui.click("Incluir mi respuesta en el fallo")
                    ui.enter("Comentario del fallo", "comentario de prueba")
                    val report = ui.description("Texto del fallo", "REPORT_PREVIEW") { it.contains("Mi respuesta: incorrecta") && it.contains("Comentario: comentario de prueba") }
                    check(root.name !in report && System.getProperty("user.name") !in report) { "UI_ASSERT[REPORT_NO_PERSONAL_DATA]" }
                    ui.click("Guardar y copiar el fallo")
                    ui.read("Estado del fallo", "REPORT_SAVED") { it.startsWith("Fallo guardado y copiado") }
                    val copied = java.awt.Toolkit.getDefaultToolkit().systemClipboard.getData(java.awt.datatransfer.DataFlavor.stringFlavor) as String
                    check(copied == report) { "UI_ASSERT[REPORT_CLIPBOARD]: $copied" }
                    println("PASS UI_ASSERT[REPORT_CLIPBOARD]")
                    ui.read("Motivo del plan", "B17_REJECTED_RECOMMENDATION") { it.startsWith("Reforzar:") }
                    ui.enter("Respuesta 1 de la lección", "kaixo")
                    ui.click("Enviar respuesta")
                    ui.text("Estado de la lección", "Coincide con una respuesta declarada para esta tarea.", "ACCEPTED_FEEDBACK")
                    ui.read("Motivo del plan", "B17_ACCEPTED_RECOMMENDATION_CHANGED") { it.startsWith("Continuar:") }
                    ui.click("Seleccionar palabra: kaixo")
                    ui.click("Elegir acepción: ${UiSmokeFixture.meaning}")
                    ui.enter("Frase personal de la tarjeta", UiSmokeFixture.sentence)
                    ui.click("Añadir acepción al vocabulario")
                    ui.text("Forma de la tarjeta", "Recuerda: kaixo", "SAVE_CARD")
                    ui.click("Continuar lección")
                }
                ui.text("Paso actual de la lección", UiSmokeFixture.checkpoint, "REOPEN_PROGRESS")
                ui.text("Forma de la tarjeta", "Recuerda: kaixo", "REOPEN_CARD")
                ui.click("Revelar u ocultar tarjeta: kaixo")
                ui.text("Acepción de la tarjeta", UiSmokeFixture.meaning, "REOPEN_SENSE")
                ui.click("Editar tarjeta: kaixo")
                ui.text("Frase guardada de la tarjeta", UiSmokeFixture.sentence, "REOPEN_SENTENCE")
                if (mode == "create") {
                    ui.enter("Límite de tarjetas por sesión", "1")
                    ui.click("Iniciar repaso")
                    ui.text("Pregunta de repaso", "Recuerda: kaixo", "FSRS_QUESTION")
                    ui.absent("Valorar repaso: 3", "FSRS_RECALL_BEFORE_REVEAL")
                    ui.click("Revelar respuesta de repaso")
                    ui.click("Valorar repaso: 3")
                    ui.read("Estado del repaso", "FSRS_RATING_SAVED") { it.startsWith("Valoración guardada. Próximo repaso:") }
                    // Wait for the resolved card origin: "Comprobando origen" is a transient label and must not be recorded.
                    val next = ui.read("Próxima fecha de tarjeta", "FSRS_NEXT_DATE") {
                        !it.startsWith("Comprobando origen") && it.contains(" / UTC ") && runCatching {
                            java.time.Instant.parse(it.substringAfter(" / UTC ")) > java.time.Instant.now()
                        }.getOrDefault(false)
                    }
                    // This is a captured UI assertion, not a database read or injected schedule.
                    File(root,"review-next.txt").writeText(next,Charsets.UTF_8)
                    println("PASS FSRS UI next date: $next")
                    ui.text("Carga de repaso", "Pendientes: 0. Zona del calendario: Europe/Madrid", "FSRS_NO_LONGER_DUE")
                    ui.click("Abrir progreso")
                    ui.read("Progreso reading", "B19_OBSERVED_PRACTICE") { it.startsWith("Lectura: 2 intentos") && it.contains("2 independientes confirmados") && it.contains("1 rechazos confirmados") }
                    val measured = ui.read("Tiempo activo de progreso", "B19_MEASURED_ACTIVE") { it.startsWith("Tiempo activo medido:") && it.substringAfter(": ").substringBefore(" s").toLongOrNull()?.let { seconds -> seconds > 0 } == true }
                    File(root, "progress-active.txt").writeText(measured, Charsets.UTF_8)
                    ui.read("Retención observada", "B19_FIRST_REVIEW_NOT_RETENTION") { it.contains("Datos insuficientes (0/0") }
                    ui.click("Abrir progreso")
                    ui.click("Exportar copia local")
                    ui.read("Estado de la copia","B16_EXPORT_COMPLETE") { it.startsWith("Copia v2 exportada sin cifrar") }
                } else {
                    ui.text("Próxima fecha de tarjeta",File(root,"review-next.txt").readText(Charsets.UTF_8),"FSRS_REOPEN_EXACT_DATE")
                    ui.text("Carga de repaso", "Pendientes: 0. Zona del calendario: Europe/Madrid", "FSRS_REOPEN_NO_LONGER_DUE")
                }
                if (mode != "create") {
                    ui.click("Abrir progreso")
                    ui.text("Tiempo activo de progreso", File(root, "progress-active.txt").readText(Charsets.UTF_8), "B19_REOPEN_RESTORED_ACTIVE")
                    ui.read("Progreso reading", "B19_REOPEN_RESTORED_SAMPLES") { it.startsWith("Lectura: 2 intentos") }
                    ui.click("Abrir progreso")
                }
                if(mode=="restore") importCopy() // Same selected archive; no duplicated IDs or changed date on next reopen.
                if(mode=="restored-reopen") {
                    ui.read("Motivo del plan", "B17_RESTORED_RECOMMENDATION") { it.startsWith("Continuar:") }
                    ui.enter("Respuesta 1 de la lección", "respuesta dudosa")
                    ui.click("Enviar respuesta")
                    ui.text("Estado de la lección", "Pendiente de revisión; no se considera un error confirmado. Puedes volver a intentarlo.", "B17_PENDING")
                    // A pending answer is not an error: the comparison waits behind a button and offers «Mi respuesta también vale».
                    ui.absent("Diferencia con la respuesta contrastada", "PENDING_DIFF_FOLDED")
                    ui.click("Comparar con la respuesta contrastada")
                    ui.description("Diferencia con la respuesta contrastada", "PENDING_DIFF") { it.contains("«respuesta dudosa» → «kaixo»") }
                    ui.enabled("Mi respuesta también vale", true, "PENDING_REPORT_OFFERED")
                    ui.click("Continuar lección")
                    ui.text("Paso actual de la lección", "Revisión exclusiva de prueba UI.", "B17_PENDING_DID_NOT_BLOCK_NEXT")
                    ui.read("Motivo del plan", "B17_PENDING_DID_NOT_PENALIZE") { it.startsWith("Continuar:") }
                }
                // Reported faults stay on this device and outside the portable copy.
                when (mode) {
                    "create" -> {
                        ui.read("Recuento de fallos", "REPORTS_LISTED") { it.startsWith("Tienes 1 guardado en este equipo.") }
                        ui.description("Fallo señalado 1", "REPORT_ENTRY") { it.startsWith("Mi respuesta también vale") }
                        ui.click("Copiar fallo 1")
                        ui.read("Estado de los fallos", "REPORT_COPIED") { it == "Fallo 1 copiado." }
                        // Escuchar y repetir offers the open unit's Basque lines.
                        ui.description("Frase para repetir", "AUDIO_PHRASE") { it == "kaixo" }
                        ui.enabled("Escucharme", false, "AUDIO_NOTHING_RECORDED")
                        ui.click("Grabarme"); ui.click("Cancelar la grabación")
                    }
                    "reopen" -> {
                        ui.read("Recuento de fallos", "REPORTS_SURVIVE_REOPEN") { it.startsWith("Tienes 1 guardado en este equipo.") }
                        ui.click("Borrar fallo 1"); ui.click("Confirmar borrado del fallo")
                        ui.read("Recuento de fallos", "REPORT_DELETED") { it.startsWith("Todavía no has señalado ningún fallo.") }
                    }
                    "restore" -> ui.read("Recuento de fallos", "REPORTS_NOT_IN_BACKUP") { it.startsWith("Todavía no has señalado ningún fallo.") }
                }
                println("PASS session $mode: all assertions through real window accessibility")
                ui.close()
            } catch (e: Throwable) {
                e.printStackTrace()
                // A failed assertion must not leave the window/Gradle worker alive.
                exitProcess(1)
            }
        }
        // Same launcher, window, lifecycle, PrototypeApp and LessonPanel as the shipping desktop entry point.
        runDesktop(home, repo, assessments = assessmentFixture?.bank) { selection ->
            check(selection==java.awt.FileDialog.SAVE || selection==java.awt.FileDialog.LOAD)
            // Only the native file chooser is deterministic in tests. Real FilePort, codecs, IO,
            // preview/preflight dialog and transaction are the shipping implementations.
            println("TEST_FILE_SELECTION: isolated portable.zip")
            File(root,"portable.zip")
        }
    }
}

/** Upper bound for one accessibility wait. Success returns as soon as the control is ready (50 ms polling), so a larger
 * bound only matters on a slow shared runner; it never relaxes what is asserted. */
internal const val DEFAULT_WAIT_SECONDS = 60L
internal const val FIRST_RUN_START = "Empezar a estudiar"

/** [skipFirstRun]: press «Empezar» on the first-run screen whenever it shows, so older journeys start at Inicio. */
internal class AccessibleUi(private val autoRoute: Boolean = true, private val skipFirstRun: Boolean = true) {
    private var firstRunPassed = false
    private fun nodes(): List<AccessibleContext> {
        val result = mutableListOf<AccessibleContext>()
        fun visit(context: AccessibleContext) {
            result += context
            for (i in 0 until context.accessibleChildrenCount) context.getAccessibleChild(i)?.accessibleContext?.let(::visit)
        }
        Window.getWindows().filter { it.isShowing }.forEach { it.accessibleContext?.let(::visit) }
        return result
    }

    // Poll readiness on the EDT with a deadline. The 50ms timer is a polling cadence, never a fixed wait
    // before an action; success is determined solely by the live accessibility state.
    private fun await(code: String, selector: String, timeoutSeconds: Long = DEFAULT_WAIT_SECONDS, operation: (AccessibleContext) -> Boolean) {
        val done = CountDownLatch(1)
        val failure = AtomicReference<Throwable?>()
        val last = AtomicReference("")
        lateinit var timer: Timer
        SwingUtilities.invokeAndWait {
            timer = Timer(50) {
                try {
                    // Press it once: right after the click the old node can linger, detached, for a frame or two.
                    if (skipFirstRun && !firstRunPassed && selector != FIRST_RUN_START) nodes().singleOrNull { it.accessibleDescription == FIRST_RUN_START }
                        ?.accessibleAction?.let { action -> (0 until action.accessibleActionCount)
                            .firstOrNull { action.getAccessibleActionDescription(it) == AccessibleAction.CLICK }
                            ?.let { if (action.doAccessibleAction(it)) firstRunPassed = true } }
                    val matching = nodes().filter {
                        it.accessibleDescription == selector || it.accessibleDescription?.startsWith("$selector: ") == true
                    }
                    check(matching.size <= 1) { "Ambiguous accessibility selector: $selector" }
                    // Do not initialize Compose's lazy AccessibleText while a field is disabled:
                    // this runtime caches the read-only adapter for that node's lifetime.
                    last.set(matching.singleOrNull()?.accessibleName ?: "control absent")
                    if (matching.singleOrNull()?.let(operation) == true) { timer.stop(); done.countDown() }
                } catch (e: Throwable) {
                    nodes().forEach { println("A11Y role=${it.accessibleRole} label=${it.accessibleDescription} name=${it.accessibleName} states=${it.accessibleStateSet}") }
                    failure.set(e); timer.stop(); done.countDown()
                }
            }
            timer.start()
        }
        val ready = done.await(timeoutSeconds, TimeUnit.SECONDS)
        val windows = AtomicReference("")
        SwingUtilities.invokeAndWait {
            timer.stop()
            if (!ready) windows.set(Window.getWindows().joinToString { window ->
                "${window.javaClass.simpleName}(showing=${window.isShowing}, displayable=${window.isDisplayable})"
            })
        }
        failure.get()?.let { throw AssertionError("UI_ASSERT[$code]: $selector", it) }
        if (!ready) SwingUtilities.invokeAndWait {
            nodes().forEach { node -> println("A11Y_TIMEOUT role=${node.accessibleRole} label=${node.accessibleDescription} name=${node.accessibleName} states=${node.accessibleStateSet}") }
        }
        check(ready) { "UI_ASSERT[$code]: $selector; last observed: ${last.get()}; windows: ${windows.get()}" }
        println("PASS UI_ASSERT[$code]")
    }

    /** Explicit section routing shared by the old multi-feature regression journeys.
     * Uses only the shipping navigation/disclosure buttons; never fills data or changes assertions.
     * StudyExperienceWindowsCheck exercises navigation directly without this helper.
     */
    private var routing = false
    private fun route(selector: String) {
        if(routing || !autoRoute) return
        fun present(label: String): Boolean {
            val result=AtomicReference(false)
            SwingUtilities.invokeAndWait { result.set(nodes().any { it.accessibleDescription==label || it.accessibleDescription?.startsWith("$label: ")==true }) }
            return result.get()
        }
        if(present(selector) && !selector.startsWith("Abrir lección") && selector!="Actualizar lecciones") return
        // Text size, light/dark mode and the header erase live behind the gear in the header.
        if(selector.startsWith("Tamaño de texto ") || selector in listOf("Modo oscuro","Borrar datos de estudio")) {
            routing=true
            try { click("Ajustes de pantalla") } finally { routing=false }
            return
        }
        val destination = when {
            selector=="Disponibilidad del estudio" || selector=="Estado de la copia" || selector in listOf("Importar copia local","Exportar copia local","Privacidad y datos") -> "Ir a ajustes"
            selector=="Abrir evaluaciones" -> "Abrir progreso"
            selector in listOf("Recuento de fallos","Estado de los fallos") || selector.startsWith("Copiar fallo") || selector.startsWith("Borrar fallo") || selector.startsWith("Fallo señalado") -> "Ir a fallos señalados"
            selector in listOf("Frase para repetir","Grabarme","Escucharme","Escuchar la frase") -> "Ir a audio"
            selector in listOf("Actividad del plan","Motivo del plan","Practicar recomendación","Actualizar plan") -> "Ir al plan"
            selector.startsWith("Progreso ") || selector in listOf("Retención observada","Tiempo activo de progreso","Practicar desde progreso") -> "Abrir progreso"
            selector in listOf("Estado de errores","Recuento de errores","Observación","Examinar propuesta","Confirmar error","Retirar error") ||
                selector.startsWith("Fragmento B24") || selector.startsWith("Motivo B24") || selector.startsWith("Fuente B24") ||
                selector.contains("B24") || selector in listOf("Forma de la tarjeta","Acepción de la tarjeta","Frase guardada de la tarjeta","Carga de repaso","Pregunta de repaso","Estado del repaso","Próxima fecha de tarjeta","Límite de tarjetas por sesión","Iniciar repaso","Revelar respuesta de repaso") ||
                selector.startsWith("Revelar u ocultar tarjeta") || selector.startsWith("Editar tarjeta") || selector.startsWith("Valorar repaso") -> "Ir a repaso"
            selector in listOf("Actualizar lecciones","Paso actual de la lección","Continuar lección","Enviar respuesta","Cambiar uso de ayudas","Estado de la lección","Estado de validación de la unidad","Abrir práctica por turnos","Consultar una duda") ||
                selector.startsWith("Abrir lección") || selector.startsWith("Respuesta ") || selector.startsWith("Explicación de la corrección") || selector.startsWith("Fuente de la corrección") ||
                selector.startsWith("Seleccionar palabra") || selector.startsWith("Elegir acepción") || selector=="Medición de estudio" || selector.startsWith("Repetir:") -> "Ir a estudiar"
            else -> null
        }
        routing=true
        try {
            // Mi plan lives under Progreso and Ajustes under Más. In the side menu, unfold the group with its arrow
            // (which never navigates, so Mi plan does not pass through the Progreso panel); in a narrow window,
            // where there is no arrow, open the main section first.
            val parent = mapOf("Ir al plan" to "Abrir progreso", "Ir a ajustes" to "Ir a más", "Ir a audio" to "Ir a más", "Ir a materiales" to "Ir a más",
                "Ir a fallos señalados" to "Ir a más")[destination]
            val fold = mapOf("Abrir progreso" to "Subsecciones de Progreso", "Ir a más" to "Subsecciones de Más")[parent]
            // Concentration mode hides the menus while a lesson or a review session is open. Poll until the control
            // itself, the menus or «Salir» are on screen (a redraw can briefly show none of them), then decide.
            val reopening = selector=="Actualizar lecciones" || selector.startsWith("Abrir lección")
            val ownExit = mapOf("Ir a estudiar" to "Salir de la lección", "Ir a repaso" to "Salir del repaso")[destination]
            if(destination!=null) {
                val deadline = System.nanoTime() + DEFAULT_WAIT_SECONDS * 1_000_000_000L
                var settled = false
                while(System.nanoTime() < deadline) {
                    if(skipFirstRun && !firstRunPassed && present(FIRST_RUN_START)) { click(FIRST_RUN_START); firstRunPassed = true; continue }
                    if(!reopening && present(selector)) break
                    val exit = listOf("Salir de la lección","Salir del repaso").firstOrNull(::present)
                    if(exit != null && exit == ownExit) break // already in that section, with the lesson or session open
                    if(exit != null) { click(exit); await("FOCUS_LEFT:$exit", "Ir a inicio") { true }; continue }
                    // The menus must still be there a moment later: a review that has just started hides them on its next frame.
                    if(present("Ir a inicio") && !settled) { settled = true; Thread.sleep(200); continue }
                    if(present("Ir a inicio")) {
                        if(parent!=null && !present(destination)) { if(fold!=null && present(fold)) click(fold) else click(parent) }
                        click(destination); break
                    }
                    Thread.sleep(50)
                }
            }
            if(selector=="Actualizar lecciones" || selector.startsWith("Abrir lección")) {
                if(present("Volver a lecciones")) click("Volver a lecciones")
            }
            if(selector=="Estado de validación de la unidad" && !present(selector)) click("Mostrar fuentes de la lectura")
            if(selector in listOf("Abrir práctica por turnos","Consultar una duda") && !present(selector)) click("Mostrar ayuda de la lectura")
            if(selector.startsWith("Repetir:") && !present(selector)) click("Mostrar ejercicios anteriores")
        } finally { routing=false }
    }
    fun navigate(selector: String) {
        routing=true
        try { click(selector) } finally { routing=false }
    }
    fun click(selector: String) {
        route(selector)
        await("ACTION:$selector", selector) { node ->
        if (!node.accessibleStateSet.contains(AccessibleState.ENABLED)) false else {
            val action = node.accessibleAction ?: error("No accessible action for $selector")
            val click = (0 until action.accessibleActionCount).single { action.getAccessibleActionDescription(it) == AccessibleAction.CLICK }
            check(action.doAccessibleAction(click)) { "Click was rejected: $selector" }; true
        }
    }

    }

    fun enter(selector: String, value: String) {
        route(selector)
        await("EDIT:$selector", selector) { node ->
            if (!node.accessibleStateSet.contains(AccessibleState.ENABLED)) false else {
                editable(node).setTextContents(value); true
            }
        }
        text(selector, value, "ENTERED:$selector")
    }
    fun text(selector: String, expected: String, code: String) { route(selector); await(code, selector) { renderedText(it) == expected } }
    fun read(selector: String, code: String, timeoutSeconds: Long = DEFAULT_WAIT_SECONDS, accept: (String) -> Boolean): String {
        route(selector)
        val result = AtomicReference("")
        await(code,selector,timeoutSeconds) { node -> renderedText(node).let { text ->
            if (accept(text)) { result.set(text); true } else false
        } }
        return result.get()
    }
    /** The control's accessible description after «[selector]: », for composite views with no single text node. */
    fun description(selector: String, code: String, accept: (String) -> Boolean): String {
        route(selector)
        val result = AtomicReference("")
        await(code, selector) { node -> node.accessibleDescription.orEmpty().removePrefix(selector).removePrefix(": ").let { text ->
            if (accept(text)) { result.set(text); true } else false
        } }
        return result.get()
    }
    fun enabled(selector: String, expected: Boolean, code: String) = await(code,selector) {
        it.accessibleStateSet.contains(AccessibleState.ENABLED)==expected
    }
    fun selected(selector: String, code: String) = await(code,selector) {
        it.accessibleStateSet.contains(AccessibleState.SELECTED)
    }
    fun absent(selector: String, code: String) {
        SwingUtilities.invokeAndWait {
            check(nodes().none { it.accessibleDescription == selector }) { "UI_ASSERT[$code]: unexpected $selector" }
        }
        println("PASS UI_ASSERT[$code]")
    }
    private fun descendants(node: AccessibleContext): List<AccessibleContext> = buildList {
        add(node)
        for (i in 0 until node.accessibleChildrenCount) node.getAccessibleChild(i)?.accessibleContext?.let { addAll(descendants(it)) }
    }
    private fun editable(node: AccessibleContext): AccessibleEditableText = descendants(node)
        .mapNotNull { it.accessibleEditableText }.singleOrNull() ?: error("Expected one editable descendant of ${node.accessibleDescription}")
    private fun renderedText(node: AccessibleContext): String {
        // Material's decoration container owns the label, while BasicTextField owns editing/text.
        val text = descendants(node).mapNotNull { it.accessibleEditableText }.singleOrNull()
            ?: node.accessibleText ?: return node.accessibleName.orEmpty()
        return (0 until text.charCount).joinToString("") { text.getAtIndex(AccessibleText.CHARACTER, it).orEmpty() }
    }
    fun close() = SwingUtilities.invokeAndWait {
        Window.getWindows().filter { it.isShowing }.forEach { it.dispatchEvent(WindowEvent(it, WindowEvent.WINDOW_CLOSING)) }
    }
}
