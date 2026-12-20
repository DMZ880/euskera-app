package eu.euskera.prototype

import eu.euskera.prototype.main as normalWindowsMain
import java.awt.GraphicsEnvironment
import java.io.File
import java.nio.file.Files
import java.time.Instant
import java.util.concurrent.TimeUnit
import java.util.concurrent.CountDownLatch
import java.awt.Window
import javax.accessibility.AccessibleContext
import javax.swing.SwingUtilities
import javax.swing.Timer
import kotlin.concurrent.thread
import kotlin.system.exitProcess

/** NORMAL main and shipped B20 catalog, real Windows/Compose/accessibility; isolated synthetic profile.
 * No provider, authority, audio, evaluator or UI substitution is injected.
 */
object GuidedTurnPracticeWindowsCheck {
    @JvmStatic fun main(args: Array<String>) {
        check(System.getProperty("os.name").startsWith("Windows") && !GraphicsEnvironment.isHeadless())
        if (args.firstOrNull() == "session") { session(args[1]); return }
        val mode = args.firstOrNull() ?: "all"
        check(mode in listOf("first", "all"))
        val root = Files.createTempDirectory("euskera-turns-ui-").toFile().canonicalFile
        val output = File(System.getProperty("turns.ui.output", "build/reports/guided-turn-practice-windows")).absoluteFile.apply { mkdirs() }
        try {
            for (name in listOf("skiko-windows-x64.dll", "icudtl.dat")) {
                val target = File(root, "native/$name"); target.parentFile.mkdirs()
                requireNotNull(javaClass.getResourceAsStream("/$name")).use { input -> target.outputStream().use { input.copyTo(it) } }
            }
            fun quote(s: String) = "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\""
            val runtimeHome = File(root, "runtime-home").apply { mkdirs() }
            val argfile = File(root, "launch.args")
            argfile.writeText(listOf("--enable-native-access=ALL-UNNAMED", "-Dfile.encoding=UTF-8",
                "-Dstdout.encoding=UTF-8", "-Dstderr.encoding=UTF-8", "-Djava.awt.headless=false",
                quote("-Duser.home=${runtimeHome.path}"), quote("-Dskiko.library.path=${File(root, "native").path}"),
                quote("-Deuskera.data=${File(root, "profile").path}"), "-cp", quote(System.getProperty("java.class.path")),
                javaClass.name, "session", mode).joinToString("\n"), Charsets.UTF_8)
            val log = File(output, "$mode.log")
            val process = ProcessBuilder(File(System.getProperty("java.home"), "bin/java.exe").absolutePath, "@${argfile.path}")
                .redirectErrorStream(true).redirectOutput(log).start()
            try {
                check(process.waitFor(240, TimeUnit.SECONDS)) { "TURNS_UI_TIMEOUT:$mode" }
                print(log.readText(Charsets.UTF_8))
                check(process.exitValue() == 0) { "TURNS_UI_FAILED:$mode; see $log" }
            } finally { if (process.isAlive) { process.destroyForcibly(); process.waitFor(10, TimeUnit.SECONDS) } }
            File(output, "$mode-result.txt").writeText("PASS ${Instant.now()} Windows normal main: $mode; B23 guided turns with own text, context and scheduled B22 help; no provider/audio.\n", Charsets.UTF_8)
        } finally {
            check(root.parentFile == File(System.getProperty("java.io.tmpdir")).canonicalFile && root.name.startsWith("euskera-turns-ui-"))
            root.deleteRecursively()
        }
    }
    private fun session(mode: String) {
        thread(name = "guided-turns-accessibility", isDaemon = true) {
            try {
                val ui = AccessibleUi()
                ui.read("Disponibilidad del estudio", "OFFLINE_CORE") { it.contains("sin internet") }
                ui.click("Actualizar lecciones")
                ui.click("Abrir lección: Quién es quién en el taller · lectura inicial")
                fun open(help: String = "SESSION") {
                    ui.click("Abrir práctica por turnos")
                    ui.read("Modo de práctica por turnos", "HONEST_MODE") { it.contains("preescritas") && it.contains("no interpreta") }
                    ui.read("Objetivo por turnos", "VISIBLE_GOAL") { it.contains("encuentro") }
                    ui.read("Contexto por turnos", "VISIBLE_CONTEXT") { it.contains("taller") }
                    ui.read("Ayuda por turnos", "DEFAULT_SESSION_HELP") { it.endsWith("Al final de la sesión") }
                    if (help != "SESSION") ui.click("Elegir ayuda: $help")
                    ui.click("Empezar sesión por turnos")
                    ui.text("Paso por turnos", "Turno 1 de 4", "SESSION_READY")
                }
                val originals = listOf("Kaixo! June naiz.", "Eta zu, nor zara?", "Bihar kafetegian?", "Agur! Bihar arte.")
                fun complete(help: String) {
                    originals.forEachIndexed { index, text ->
                        ui.text("Paso por turnos", "Turno ${index + 1} de 4", "TURN_READY:$index")
                        awaitAbsent("Ayuda disponible por turnos", "NO_HELP_WHILE_WRITING:$index")
                        if (index == 1) ui.click("Elegir propuesta: 1")
                        if (index == 3) ui.click("Elegir propuesta: 1")
                        val prompt = ui.read("Consigna por turnos", "PREWRITTEN_PROMPT:$index") { it.startsWith("Consigna preescrita:") }
                        if (index == 1) check(prompt.contains("Añade algo de ti"))
                        if (index == 3) check(prompt.contains("cambia un dato"))
                        ui.enter("Respuesta abierta por turnos", text)
                        ui.click("Enviar turno")
                        originals.take(index + 1).forEachIndexed { previous, original ->
                            ui.text("Texto del turno ${previous + 1}", original, "CONTEXT:$index:$previous")
                        }
                        ui.read("Estado por turnos", "NOT_EVALUATED:$index") { it.contains("sin evaluar") }
                        if (help == "TURN" || (help == "SESSION" && index == 3)) {
                            ui.read("Ayuda disponible por turnos", "HELP_WHEN_REQUESTED:$index") { it.contains("no cubren") }
                            ui.click("Consultar una duda")
                            ui.click("Consultar ficha: variants")
                            ui.read("Respaldo de la consulta", "B22_REUSED:$index") { it.startsWith("supported") }
                            ui.read("URL guiada: HABE-A1E01", "SOURCE_VISIBLE:$index") { it.endsWith("#page=2") }
                        } else awaitAbsent("Ayuda disponible por turnos", "HELP_DEFERRED_OR_DISABLED:$index")
                        if (index < 3) ui.click("Siguiente turno")
                    }
                    ui.read("Estado por turnos", "SESSION_COMPLETE") { it.startsWith("Sesión terminada") && it.contains("Revisa por tu cuenta") && it.contains("No acredita") }
                    ui.click("Cerrar práctica por turnos")
                    awaitAbsent("Modo de práctica por turnos", "CLOSED")
                }
                open(); complete("SESSION")
                println("CHECKPOINT_FIRST_USEFUL ${Instant.now()}: normal Windows main; four different own responses retained, prewritten choices, help only at session end with B22 sources; normal close")
                if (mode == "all") {
                    open("TURN"); complete("TURN")
                    open("NONE"); complete("NONE")
                    // Cancel with unsent draft and then with a completed turn and open consultation.
                    open("TURN")
                    ui.enter("Respuesta abierta por turnos", "Borrador sintético privado")
                    ui.click("Cerrar práctica por turnos")
                    awaitAbsent("Respuesta abierta por turnos", "DRAFT_CANCELLED")
                    open("TURN")
                    awaitAbsent("Texto del turno 1", "NO_OLD_TRANSCRIPT")
                    ui.text("Respuesta abierta por turnos", "", "NO_OLD_DRAFT")
                    ui.enter("Respuesta abierta por turnos", "Beste izen bat")
                    ui.click("Enviar turno")
                    ui.click("Consultar una duda"); ui.click("Consultar ficha: variants")
                    ui.read("Respaldo de la consulta", "CONSULTATION_OPEN_BEFORE_CANCEL") { it.startsWith("supported") }
                    ui.click("Cerrar práctica por turnos")
                    awaitAbsent("Respaldo de la consulta", "CANCEL_CLEARS_CONSULTATION")
                    open()
                    ui.text("Paso por turnos", "Turno 1 de 4", "CANCEL_RESTARTS_FIRST_STEP")
                    awaitAbsent("Texto del turno 1", "NO_LATE_TRANSCRIPT")
                    awaitAbsent("Ayuda disponible por turnos", "NO_LATE_HELP")
                    ui.click("Cerrar práctica por turnos")
                    awaitAbsent("Modo de práctica por turnos", "RETURN_TO_B20")
                    // Still at the original B20 step: B23 does not submit lesson attempts.
                    ui.read("Paso actual de la lección", "B20_CONTEXT_PRESERVED") { it.startsWith("Quién es quién en el taller.") }
                    ui.click("Consultar una duda"); ui.click("Consultar ficha: variants")
                    ui.read("Respaldo de la consulta", "B22_AFTER_B23") { it.startsWith("supported") }
                    ui.click("Consultar una duda")
                    awaitAbsent("Respaldo de la consulta", "B22_NORMAL_CLOSE")
                    ui.click("Continuar lección"); ui.click("Continuar lección"); ui.click("Continuar lección")
                    ui.click("Cambiar uso de ayudas")
                    ui.read("Cambiar uso de ayudas", "B20_INDEPENDENT_BEFORE_B23") { it.startsWith("Sin ayudas") }
                    open()
                    ui.click("Cerrar práctica por turnos")
                    awaitAbsent("Modo de práctica por turnos", "RETURN_TO_EXERCISE")
                    ui.read("Cambiar uso de ayudas", "B23_COUNTS_AS_HELP_FOR_ACTIVE_B20_ATTEMPT") { it.startsWith("Con ayudas") }
                }
                // No B23 persistence, audio or educational evaluation events were introduced.
                Store(File(System.getProperty("euskera.data"))).use { store ->
                    val events = SqliteProgressRepository(store).events()
                    // The all journey explicitly advances the three B20 introductory steps above.
                    check(events.size == (if (mode == "all") 3 else 0) && events.all { it.kind == "lesson_step_completed" }) {
                        "B23_MUST_NOT_WRITE_EDUCATIONAL_EVENTS"
                    }
                    check(File(store.directory, "ephemeral").walkTopDown().none { it.isFile }) { "B23_MUST_NOT_RECORD_AUDIO" }
                }
                println("PASS B23 real Windows main: $mode; provider disconnect N/A, no provider connected; no ASR/TTS/audio")
                ui.close()
            } catch (e: Throwable) { e.printStackTrace(); exitProcess(1) }
        }
        normalWindowsMain(emptyArray())
    }

    /** Wait for Compose recomposition; absence immediately after a click is not a readiness condition. */
    private fun awaitAbsent(selector: String, code: String) {
        val ready = CountDownLatch(1)
        lateinit var timer: Timer
        fun contains(node: AccessibleContext): Boolean = node.accessibleDescription == selector ||
            (0 until node.accessibleChildrenCount).any { index -> node.getAccessibleChild(index)?.accessibleContext?.let(::contains) == true }
        SwingUtilities.invokeAndWait {
            timer = Timer(50) {
                if (Window.getWindows().filter { it.isShowing }.none { it.accessibleContext?.let(::contains) == true }) {
                    timer.stop(); ready.countDown()
                }
            }.also { it.start() }
        }
        val completed = ready.await(20, TimeUnit.SECONDS)
        SwingUtilities.invokeAndWait { timer.stop() }
        check(completed) { "UI_ASSERT[$code]: unexpected $selector" }
        println("PASS UI_ASSERT[$code]")
    }
}
