package eu.euskera.prototype

import eu.euskera.prototype.main as normalWindowsMain
import java.awt.GraphicsEnvironment
import java.io.File
import java.nio.file.Files
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread
import kotlin.system.exitProcess

/** Exercises the NORMAL main, shipped real unit and real window. Only profile/output are isolated. */
object BusA2WindowsCheck {
    @JvmStatic fun main(args: Array<String>) {
        check(System.getProperty("os.name").startsWith("Windows") && !GraphicsEnvironment.isHeadless())
        if (args.isNotEmpty()) { session(args.single()); return }
        val root = Files.createTempDirectory("euskera-b32-ui-").toFile().canonicalFile
        val output = File(System.getProperty("b32.ui.output", "build/reports/b32-windows")).absoluteFile.apply { mkdirs() }
        try {
            for (name in listOf("skiko-windows-x64.dll", "icudtl.dat")) {
                val target = File(root, "native/$name"); target.parentFile.mkdirs()
                requireNotNull(javaClass.getResourceAsStream("/$name")).use { input -> target.outputStream().use { input.copyTo(it) } }
            }
            fun quote(s: String) = "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\""
            for (mode in listOf("first", "resume", "completed")) {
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
                    check(!log.readText(Charsets.UTF_8).contains("FocusRequester is not initialized")) { "B32_UNATTACHED_FOCUS:$mode" }
                    check(process.exitValue() == 0) { "PERSONAL_UI_FAILED:$mode; see $log" }
                } finally { if (process.isAlive) { process.destroyForcibly(); process.waitFor(10, TimeUnit.SECONDS) } }
            }
            File(output, "result.txt").writeText("PASS B32 Windows normal main: both personal units, six activities, accepted/rejected/pending feedback, independent B20/B32 progress after normal close in three JVMs.\n", Charsets.UTF_8)
        } finally {
            check(root.parentFile == File(System.getProperty("java.io.tmpdir")).canonicalFile && root.name.startsWith("euskera-b32-ui-"))
            root.deleteRecursively()
        }
    }
    private fun session(mode: String) {
        thread(name = "bus-a2-accessibility", isDaemon = true) {
            try {
                val ui = AccessibleUi()
                ui.read("Disponibilidad del estudio", "OFFLINE") { it.contains("sin gateway") }
                ui.click("Actualizar lecciones")
                fun b20() = ui.click("Abrir lección: Quién es quién en el taller · lectura inicial")
                fun bus() = ui.click("Abrir lección: ¿Qué autobús me conviene? · lectura A2 propuesta")
                fun step(label: String) = ui.text("Paso actual de la lección", label, "STEP:$label")
                fun next() = ui.click("Continuar lección")
                val accepted = "Respuesta respaldada por las fuentes"
                val rejected = "Esta alternativa concreta no corresponde"
                val pending = "Pendiente de revisión; no se considera un error confirmado."
                fun answer(raw: String, status: String, basis: String) {
                    ui.enter("Respuesta 1 de la lección", raw); ui.click("Enviar respuesta")
                    ui.read("Estado de la lección", "ANSWER:$raw") { it.startsWith(status) }
                    ui.read("Explicación de la corrección", "BASIS:$basis") { it.contains(basis) }
                    ui.read("Fuente de la corrección 1", "SOURCE") { it.startsWith("https://www.") }
                }
                if(mode == "first") {
                    b20()
                    next()
                    ui.read("Paso actual de la lección","B20_INPUT_READY") { it.startsWith("Lee este primer encuentro") }
                    next()
                    ui.read("Paso actual de la lección","B20_OBSERVATION_READY") { it.startsWith("Para estas identificaciones") }
                    next()
                    step("1 · Leer quién habla")
                    answer("Nahia", accepted, "Nahia"); next()
                    step("2 · Completar mi presentación")
                    bus()
                    ui.read("Estado de validación de la unidad", "PERSONAL") { it.contains("sin revisión profesional") }
                    ui.absent("Mostrar ayuda de la lectura","NO_UNAVAILABLE_A2_TOOLS")
                    next()
                    ui.read("Paso actual de la lección","B32_INPUT_READY") { it.startsWith("Observa la tabla y el aviso") }
                    next()
                    step("1 · Calentamiento A1: leer una hora")
                    answer("08:50", rejected, "08:10")
                    answer("08:10", accepted, "203"); next()
                    step("2 · Práctica guiada: salida y llegada")
                } else if(mode == "resume") {
                    b20(); step("2 · Completar mi presentación")
                    bus(); step("2 · Práctica guiada: salida y llegada")
                    answer("09:15", accepted, "fila B"); next()
                    step("3 · Comprender el cambio del sábado")
                    answer("B", rejected, "larunbat honetan"); answer("A", accepted, "A"); next()
                    step("4 · Combinar horario y aviso")
                    answer("B", rejected, "cancelado"); answer("A", accepted, "09:15"); next()
                    step("5 · Explicar tu elección sin nota")
                    answer("B sigue funcionando y llega antes de las 09:30.", pending, "needs_review"); next()
                    step("6 · Tarea final: otro trayecto, otro aviso")
                    answer("E zerbitzua hartuko nuke", pending, "biblioteca")
                    answer("A", rejected, "cancelado")
                    answer("B", accepted, "10:55"); next()
                    ui.read("Recorrido de la lección", "COMPLETED") { it.startsWith("Recorrido enviado.") }
                } else {
                    check(mode == "completed")
                    bus(); ui.read("Recorrido de la lección", "REOPEN_COMPLETED") { it.startsWith("Recorrido enviado.") }
                    b20(); step("2 · Completar mi presentación")
                    answer("zara", rejected, "naiz"); answer("naiz", accepted, "naiz")
                    ui.click("Abrir evaluaciones")
                    ui.read("Estado de evaluación", "NO_RESERVED") { it.startsWith("No hay evaluaciones disponibles") }
                }
                println("PASS B32 session $mode through normal Windows main and real accessible UI")
                ui.close()
            } catch (e: Throwable) { e.printStackTrace(); exitProcess(1) }
        }
        normalWindowsMain(emptyArray())
    }
}
