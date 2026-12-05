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
 * Source opening invokes the production URI handler. Browser page observation is recorded separately.
 */
object GuidedConsultationWindowsCheck {
    @JvmStatic fun main(args: Array<String>) {
        check(System.getProperty("os.name").startsWith("Windows") && !GraphicsEnvironment.isHeadless())
        if (args.firstOrNull() == "session") { session(args[1]); return }
        val mode = args.firstOrNull() ?: "all"
        check(mode in listOf("first", "all"))
        val root = Files.createTempDirectory("euskera-guided-ui-").toFile().canonicalFile
        val output = File(System.getProperty("guided.ui.output", "build/reports/guided-consultation-windows")).absoluteFile.apply { mkdirs() }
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
                check(process.waitFor(150, TimeUnit.SECONDS)) { "GUIDED_UI_TIMEOUT:$mode" }
                print(log.readText(Charsets.UTF_8))
                check(process.exitValue() == 0) { "GUIDED_UI_FAILED:$mode; see $log" }
            } finally { if (process.isAlive) { process.destroyForcibly(); process.waitFor(10, TimeUnit.SECONDS) } }
            File(output, "$mode-result.txt").writeText("PASS ${Instant.now()} Windows normal main: $mode; B20 guided cards and source URI handoff, gateway not used. Browser page loading is a separate observation.\n", Charsets.UTF_8)
        } finally {
            check(root.parentFile == File(System.getProperty("java.io.tmpdir")).canonicalFile && root.name.startsWith("euskera-guided-ui-"))
            root.deleteRecursively()
        }
    }
    private fun session(mode: String) {
        thread(name = "guided-consultation-accessibility", isDaemon = true) {
            try {
                val ui = AccessibleUi()
                ui.read("Disponibilidad del estudio", "OFFLINE_CORE") { it.contains("sin gateway") }
                ui.click("Actualizar lecciones")
                ui.click("Abrir lección: Quién es quién en el taller · lectura inicial")
                ui.click("Consultar una duda")
                ui.read("Modo de consulta", "GUIDED_LABEL") { it.contains("No es un tutor IA") && it.contains("sin revisión profesional") }
                fun search(query: String, id: String, status: String) {
                    ui.enter("Buscar duda local", query); ui.click("Buscar fichas")
                    awaitAbsent("Respaldo de la consulta", "SEARCH_IS_NOT_AN_ANSWER")
                    ui.click("Consultar ficha: $id")
                    ui.read("Respaldo de la consulta", "STATUS:$id") { it.startsWith(status) }
                }
                search("presentarme sin ni", "variants", "supported")
                val original = ui.read("Explicación guiada", "VALID_VARIANT") { it.contains("variante válida") }
                ui.read("URL guiada: HABE-A1E01", "EXACT_PAGE") { it.endsWith("#page=2") }
                ui.click("Abrir fuente guiada: HABE-A1E01")
                val opened = ui.read("Apertura de fuente guiada", "URI_HANDLER_RESULT") { it.isNotBlank() }
                println("Source handler result: $opened")
                check(opened == "Fuente enviada al navegador: HABE-A1E01") { "SOURCE_NOT_OPENED: $opened" }
                println("CHECKPOINT_FIRST_USEFUL ${Instant.now()}: B20 -> Consultar una duda -> supported variant + source opened via OS browser handler")
                if (mode == "all") {
                    search("ni gabe aurkez", "variants", "supported")
                    ui.text("Explicación guiada", original, "EQUIVALENT_ES_EU")
                    search("naiz", "izan", "supported")
                    ui.read("Ejemplos guiados", "IZAN_EXAMPLES") { it.contains("Ni Leire naiz") && it.contains("Ane da") }
                    search("hitz ordena bakarra", "order", "uncertain")
                    ui.read("Límite de la consulta", "PARTIAL_NO_FALSE_ERROR") { it.contains("no los marco como error") }
                    search("zera", "zera", "uncertain")
                    ui.read("Límite de la consulta", "UNKNOWN_VARIANT_NOT_ERROR") { it.contains("no la marco como error") }
                    ui.enter("Buscar duda local", "subjuntivo hipotético remoto"); ui.click("Buscar fichas")
                    ui.read("Respaldo de la consulta", "ABSTAIN") { it.startsWith("abstain") }
                    ui.read("Explicación guiada", "NO_INVENTED_RULE") { it.startsWith("No puedo responder") }
                    awaitAbsent("Abrir fuente guiada: HABE-A1E01", "NO_DECORATIVE_CITATION")
                    ui.click("Consultar una duda")
                    awaitAbsent("Buscar duda local", "QUERY_CLEARED_ON_CLOSE")
                    // B20 remains usable after consultation, without a gateway.
                    ui.click("Continuar lección"); ui.click("Continuar lección"); ui.click("Continuar lección")
                    ui.click("Cambiar uso de ayudas")
                    ui.read("Cambiar uso de ayudas", "INDEPENDENT_BEFORE_CONSULTATION") { it.startsWith("Sin ayudas") }
                    ui.click("Consultar una duda")
                    ui.read("Cambiar uso de ayudas", "CONSULTATION_COUNTS_AS_HELP") { it.startsWith("Con ayudas") }
                    ui.click("Consultar una duda")
                    ui.enter("Respuesta 1 de la lección", "Nahia"); ui.click("Enviar respuesta")
                    ui.read("Estado de la lección", "B20_STILL_USABLE") { it.startsWith("Respuesta respaldada por las fuentes") }
                }
                println("PASS B22 real Windows main: $mode")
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
