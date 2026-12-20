package eu.euskera.prototype

import eu.euskera.prototype.main as normalWindowsMain
import java.awt.GraphicsEnvironment
import java.io.File
import java.nio.file.Files
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread
import kotlin.system.exitProcess

/** Exercises the NORMAL main, shipped real unit and real window. Only profile/output are isolated. */
object StudyExperienceWindowsCheck {
    @JvmStatic fun main(args: Array<String>) {
        check(System.getProperty("os.name").startsWith("Windows") && !GraphicsEnvironment.isHeadless())
        if (args.isNotEmpty()) { session(args.single()); return }
        val root = Files.createTempDirectory("euskera-experience-ui-").toFile().canonicalFile
        val output = File(System.getProperty("experience.ui.output", "build/reports/study-experience-windows")).absoluteFile.apply { mkdirs() }
        File(output,"result.txt").delete()
        try {
            for (name in listOf("skiko-windows-x64.dll", "icudtl.dat")) {
                val target = File(root, "native/$name"); target.parentFile.mkdirs()
                requireNotNull(javaClass.getResourceAsStream("/$name")).use { input -> target.outputStream().use { input.copyTo(it) } }
            }
            fun quote(s: String) = "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\""
            for (mode in listOf("first", "reopen")) {
                val argfile = File(root, "launch-$mode.args")
                val runtimeHome = File(root, "runtime-home").apply { mkdirs() }
                argfile.writeText(listOf("--enable-native-access=ALL-UNNAMED", "-Dfile.encoding=UTF-8",
                    "-Dstdout.encoding=UTF-8", "-Dstderr.encoding=UTF-8", "-Djava.awt.headless=false",
                    quote("-Duser.home=${runtimeHome.path}"), quote("-Dskiko.library.path=${File(root, "native").path}"),
                    quote("-Deuskera.data=${File(root, "profile").path}"), "-cp", quote(System.getProperty("java.class.path")),
                    javaClass.name, mode).joinToString("\n"), Charsets.UTF_8)
                val log = File(output, "$mode.log")
                val process = ProcessBuilder(File(System.getProperty("java.home"), "bin/java.exe").absolutePath, "@${argfile.path}")
                    .redirectErrorStream(true).redirectOutput(log).start()
                try {
                    check(process.waitFor(150, TimeUnit.SECONDS)) { "PERSONAL_UI_TIMEOUT:$mode" }
                    print(log.readText(Charsets.UTF_8))
                    check(!log.readText(Charsets.UTF_8).contains("FocusRequester is not initialized")) { "UNATTACHED_KEYBOARD_FOCUS:$mode" }
                    check(!log.readText(Charsets.UTF_8).contains("EUSKERA_UNEXPECTED_FAILURE")) { "UNEXPECTED_APPLICATION_FAILURE:$mode" }
                    check(process.exitValue() == 0) { "PERSONAL_UI_FAILED:$mode; see $log" }
                } finally { if (process.isAlive) { process.destroyForcibly(); process.waitFor(10, TimeUnit.SECONDS) } }
            }
            File(output, "result.txt").writeText("PASS normal Windows main: automatic catalog, empty-answer prevention, navigation preserves draft, correction, word/card/review, checkpoint and reopen, narrow window and 200 percent text. No auto-routing.\n", Charsets.UTF_8)
        } finally {
            check(root.parentFile == File(System.getProperty("java.io.tmpdir")).canonicalFile && root.name.startsWith("euskera-experience-ui-"))
            root.deleteRecursively()
        }
    }
    private fun session(mode: String) {
        thread(name="study-experience-accessibility",isDaemon=true) {
            try {
                val ui=AccessibleUi(autoRoute=false, skipFirstRun=false)
                // A new profile opens on the first-run screen, before any menu; a reopened one never shows it again.
                if(mode=="first") {
                    ui.read("Antes de la primera unidad","FIRST_RUN_SCREEN", timeoutSeconds = 90) { it.isNotBlank() }
                    ui.absent("Ir a estudiar","FIRST_RUN_WITHOUT_MENUS")
                    ui.click(FIRST_RUN_START)
                }
                // No refresh button, test repository or authority is used to get started.
                // Allow the same cold-start budget as WindowsUiSmoke before the first window is shown.
                ui.read("Abrir lección: Quién es quién en el taller · lectura inicial","AUTOMATIC_CATALOG", timeoutSeconds = 90) { it.contains("lectura") }
                ui.absent("Privacidad y datos","NO_TECHNICAL_CONTROLS_ON_HOME")
                ui.absent("Exportar copia local","BACKUPS_IN_SETTINGS")
                ui.click("Abrir lección: Quién es quién en el taller · lectura inicial")
                if(mode!="first") ui.absent("Antes de la primera unidad","FIRST_RUN_ONLY_ONCE")
                // Concentration: with the lesson open, the menus give way to «Salir» and the step in the header.
                ui.read("En foco","FOCUS_HEADER") { it.isNotBlank() }
                ui.absent("Ir a repaso","FOCUS_HIDES_MENUS")
                if(mode=="first") {
                    ui.click("Continuar lección")
                    ui.read("Paso actual de la lección","B20_INPUT_READY") { it.startsWith("Lee este primer encuentro") }
                    ui.click("Continuar lección")
                    ui.read("Paso actual de la lección","B20_OBSERVATION_READY") { it.startsWith("Para estas identificaciones") }
                    ui.click("Continuar lección")
                    ui.text("Paso actual de la lección","1 · Leer quién habla","INITIAL_EXERCISE")
                    ui.enabled("Enviar respuesta",false,"EMPTY_RESPONSE_DISABLED")
                    ui.enter("Respuesta 1 de la lección","   ")
                    ui.enabled("Enviar respuesta",false,"WHITESPACE_DISABLED")
                    ui.enter("Respuesta 1 de la lección","Nahia")
                    ui.click("Salir de la lección")
                    ui.click("Ir a repaso")
                    ui.read("Carga de repaso","REVIEW_DESTINATION_READY") { it.startsWith("Pendientes:") }
                    ui.absent("Respuesta 1 de la lección","EXERCISE_NOT_MIXED_WITH_REVIEW")
                    ui.click("Ir a estudiar")
                    ui.text("Respuesta 1 de la lección","Nahia","DRAFT_SURVIVES_REVIEW")
                    ui.click("Salir de la lección")
                    ui.click("Subsecciones de Progreso")
                    ui.click("Ir al plan")
                    ui.read("Actividad del plan","PLAN_NAVIGATION") { it.isNotBlank() }
                    ui.click("Ir a estudiar")
                    ui.text("Respuesta 1 de la lección","Nahia","DRAFT_SURVIVES_PLAN")
                    ui.click("Enviar respuesta")
                    ui.read("Estado de la lección","CORRECTION") { it.startsWith(LessonFeedback.ACCEPTED) }
                    ui.click("Seleccionar palabra: Ni")
                    ui.click("Elegir acepción: yo")
                    ui.click("Añadir acepción al vocabulario")
                    ui.click("Ver tarjetas guardadas")
                    ui.text("Forma de la tarjeta","Recuerda: Ni","CARD_DIRECT_NAVIGATION")
                    ui.click("Iniciar repaso")
                    ui.text("Pregunta de repaso","Recuerda: Ni","REVIEW_QUESTION")
                    ui.absent("Valorar repaso: 3","RECALL_BEFORE_REVEAL")
                    ui.click("Revelar respuesta de repaso"); ui.click("Valorar repaso: 3")
                    ui.read("Estado del repaso","REVIEW_SAVED") { it.startsWith("Valoración guardada") }
                    ui.click("Ir a estudiar")
                    ui.text("Respuesta 1 de la lección","Nahia","CORRECTED_RESPONSE_SURVIVES_REVIEW")
                    ui.click("Continuar lección")
                    ui.text("Paso actual de la lección","2 · Completar mi presentación","CHECKPOINT")
                } else {
                    ui.text("Paso actual de la lección","2 · Completar mi presentación","CHECKPOINT_NEW_PROCESS")
                    ui.click("Salir de la lección")
                    ui.click("Ir a repaso")
                    ui.text("Forma de la tarjeta","Recuerda: Ni","CARD_NEW_PROCESS")
                    ui.read("Carga de repaso","RATING_NEW_PROCESS") { it.startsWith("Pendientes: 0") }
                    ui.click("Subsecciones de Más")
                    ui.click("Ir a ajustes")
                    ui.read("Disponibilidad del estudio","OFFLINE_CAPABILITIES") { it.contains("sin internet") }
                    javax.swing.SwingUtilities.invokeAndWait {
                        java.awt.Window.getWindows().single { it.isShowing && it is java.awt.Frame }.setSize(720,850)
                    }
                    ui.click("Ajustes de pantalla")
                    ui.click("Tamaño de texto 200")
                    ui.read("Importar copia local","SCALED_SETTINGS") { it.contains("Importar") }
                    ui.click("Ir a estudiar")
                    ui.text("Paso actual de la lección","2 · Completar mi presentación","NARROW_SCALED_LEARNING")
                    // The gear's erase reuses the profile erase and still needs the confirmation checkbox; cancel it.
                    ui.click("Borrar datos de estudio")
                    ui.enabled("Confirmar borrado del perfil",false,"HEADER_ERASE_NEEDS_CONFIRMATION")
                    ui.click("Cancelar y volver")
                    ui.text("Paso actual de la lección","2 · Completar mi presentación","HEADER_ERASE_CANCELLED_KEEPS_DATA")
                }
                println("PASS study experience $mode through shipping main and explicit navigation")
                ui.close()
            } catch(e: Throwable) { e.printStackTrace(); exitProcess(1) }
        }
        normalWindowsMain(emptyArray())
    }
}
