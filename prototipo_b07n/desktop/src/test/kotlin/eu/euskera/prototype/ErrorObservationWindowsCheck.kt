package eu.euskera.prototype

import eu.euskera.prototype.main as normalWindowsMain
import java.awt.GraphicsEnvironment
import java.io.File
import java.nio.file.Files
import java.time.Instant
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread
import kotlin.system.exitProcess

/** NORMAL main, shipped source-checked B20, real Compose/accessibility, three separate JVMs.
 * Synthetic learner actions in a separate profile. No replacement evaluator/catalog/UI or ASR.
 */
object ErrorObservationWindowsCheck {
    @JvmStatic fun main(args: Array<String>) {
        check(System.getProperty("os.name").startsWith("Windows") && !GraphicsEnvironment.isHeadless())
        if (args.firstOrNull() == "session") { session(args[1]); return }
        val firstOnly = args.firstOrNull() == "first"
        val root = Files.createTempDirectory("euskera-errors-ui-").toFile().canonicalFile
        val output = File(System.getProperty("errors.ui.output", "build/reports/errors-windows")).absoluteFile.apply { mkdirs() }
        try {
            for (name in listOf("skiko-windows-x64.dll", "icudtl.dat")) {
                val target = File(root, "native/$name"); target.parentFile.mkdirs()
                requireNotNull(javaClass.getResourceAsStream("/$name")).use { input -> target.outputStream().use { input.copyTo(it) } }
            }
            fun quote(s: String) = "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\""
            val runtimeHome = File(root, "runtime-home").apply { mkdirs() }
            for (mode in if (firstOnly) listOf("first") else listOf("first", "retract", "final")) {
                val argfile = File(root, "launch-$mode.args")
                argfile.writeText(listOf("--enable-native-access=ALL-UNNAMED", "-Dfile.encoding=UTF-8",
                    "-Dstdout.encoding=UTF-8", "-Dstderr.encoding=UTF-8", "-Djava.awt.headless=false",
                    quote("-Duser.home=${runtimeHome.path}"), quote("-Dskiko.library.path=${File(root, "native").path}"),
                    quote("-Deuskera.data=${File(root, "profile").path}"), "-cp", quote(System.getProperty("java.class.path")),
                    javaClass.name, "session", mode).joinToString("\n"), Charsets.UTF_8)
                val log = File(output, "$mode.log")
                val process = ProcessBuilder(File(System.getProperty("java.home"), "bin/java.exe").absolutePath, "@${argfile.path}")
                    .redirectErrorStream(true).redirectOutput(log).start()
                try {
                    check(process.waitFor(180, TimeUnit.SECONDS)) { "ERRORS_UI_TIMEOUT:$mode" }
                    print(log.readText(Charsets.UTF_8)); check(process.exitValue() == 0) { "ERRORS_UI_FAILED:$mode; see $log" }
                } finally { if (process.isAlive) { process.destroyForcibly(); process.waitFor(10, TimeUnit.SECONDS) } }
                if (mode == "first") {
                    val backup = File(output, "first-useful-${uuid()}.zip")
                    Store(File(root, "profile")).use { ProductBackup.export(it, backup) }
                    File(output, "CHECKPOINT.txt").writeText("${Instant.now()} PASS primer recorrido útil: propuesta → confirmar → repasar → cierre normal.\nCopia sintética B16: ${backup.path}\nReanudar por importación en perfil aislado con la app B24; catálogo B20 se instala aparte. Sin commit.\n", Charsets.UTF_8)
                }
            }
            File(output, "result.txt").writeText("PASS ${Instant.now()} Windows normal main: ${if (firstOnly) "first useful" else "proposal/confirmation/review/close/new JVM/retract/close/third JVM"}; no gateway/ASR/audio.\n", Charsets.UTF_8)
        } finally {
            check(root.parentFile == File(System.getProperty("java.io.tmpdir")).canonicalFile && root.name.startsWith("euskera-errors-ui-"))
            root.deleteRecursively()
        }
    }
    private fun session(mode: String) {
        thread(name = "errors-accessibility", isDaemon = true) {
            try {
                val ui = AccessibleUi()
                ui.read("Disponibilidad del estudio", "OFFLINE_CORE") { it.contains("sin gateway") }
                ui.click("Actualizar lecciones")
                ui.click("Abrir lección: Quién es quién en el taller · lectura inicial")
                if (mode == "first") {
                    ui.read("Paso actual de la lección", "B20_SITUATION") { it.startsWith("Quién es quién en el taller.") }
                    ui.click("Continuar lección"); ui.click("Continuar lección"); ui.click("Continuar lección")
                    ui.text("Paso actual de la lección", "1 · Leer quién habla", "B20_READING")
                    ui.enter("Respuesta 1 de la lección", "Nahia"); ui.click("Enviar respuesta")
                    ui.read("Estado de la lección", "READING_OK") { it.startsWith("Respuesta respaldada") }
                    ui.click("Continuar lección")
                    ui.text("Paso actual de la lección", "2 · Completar mi presentación", "B20_CLOSED_GAP")
                    ui.enter("Respuesta 1 de la lección", "zara"); ui.click("Enviar respuesta")
                    ui.read("Estado de la lección", "DOCUMENTED_NEGATIVE") { it.startsWith("Esta alternativa concreta") }
                    ui.click("Examinar propuesta")
                    ui.read("Observación", "UNCONFIRMED") { it == "Propuesta sin confirmar" }
                    ui.read("Recuento de errores", "NO_ACTIVE_ERROR_BEFORE_CHOICE") { it.contains("Confirmados activos: 0") }
                    ui.read("Fragmento B24", "MINIMUM_FRAGMENT") { it.contains("Ni Oier zara") }
                    ui.read("Motivo B24", "DOCUMENTARY_BASIS") { it.contains("primera persona") && it.contains("variantes dialectales") }
                    ui.read("Fuente B24 1", "EXACT_SOURCE") { it.contains("PDF 21") && it.endsWith("#page=21") }
                    ui.click("Confirmar error")
                    ui.read("Observación", "EXPLICIT_LOCAL_CONFIRMATION") { it.startsWith("Confirmado para mi repaso") && it.contains("sin revisión profesional") }
                    ui.click("Repasar error B24")
                    ui.absent("Fragmento B24", "ANSWER_HIDDEN_FOR_RECALL")
                    ui.click("Revelar repaso B24"); ui.click("Valorar error B24: 3")
                    ui.text("Historial B24", "Taxonomía: persona de izan en identificación singular. Historial de recuerdo: 1 valoraciones.", "REVIEW_RECORDED")
                    ui.read("Fecha B24", "DATE_SAVED") { it.startsWith("Próximo repaso: 20") }
                    println("CHECKPOINT_FIRST_USEFUL ${Instant.now()}: B20 documented negative, pending proposal, explicit personal confirmation and review; normal close follows")
                } else {
                    ui.read("Historial B24", "REVIEW_SURVIVED_NEW_JVM") { it.contains("1 valoraciones") }
                    if (mode == "retract") {
                        ui.read("Recuento de errores", "CONFIRMATION_SURVIVED_CLOSE") { it.contains("Confirmados activos: 1") }
                        ui.click("Retirar error")
                    }
                    ui.read("Observación", "RETRACTION_EFFECTIVE") { it.startsWith("Corrección retractada") }
                    ui.read("Recuento de errores", "ZERO_ACTIVE_AFTER_RETRACTION") { it.contains("Confirmados activos: 0") }
                    ui.absent("Revelar repaso B24", "NO_WITHDRAWN_REVIEW")
                    ui.absent("Confirmar error", "NO_RECONFIRM_WITHDRAWN")
                }
                Store(File(System.getProperty("euskera.data"))).use { store ->
                    val p = SqliteProgressRepository(store); val observations = ErrorObservationEvents.rebuild(p.events())
                    check(observations.single().reviews == 1)
                    check(observations.single().status == if (mode == "first") ErrorStatus.CONFIRMED else ErrorStatus.RETRACTED)
                    check(p.state().attempts.count { it.original == "[\"zara\"]" } == 1)
                    check(File(store.directory, "ephemeral").walkTopDown().none { it.isFile })
                }
                println("PASS B24 Windows main: $mode")
                ui.close()
            } catch (e: Throwable) { e.printStackTrace(); exitProcess(1) }
        }
        normalWindowsMain(emptyArray())
    }
}
