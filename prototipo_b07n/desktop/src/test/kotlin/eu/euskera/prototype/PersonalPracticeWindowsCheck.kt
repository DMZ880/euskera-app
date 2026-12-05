package eu.euskera.prototype

import eu.euskera.prototype.main as normalWindowsMain
import java.awt.GraphicsEnvironment
import java.io.File
import java.nio.file.Files
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread
import kotlin.system.exitProcess

/** Exercises the NORMAL main, shipped real unit and real window. Only profile/output are isolated. */
object PersonalPracticeWindowsCheck {
    @JvmStatic fun main(args: Array<String>) {
        check(System.getProperty("os.name").startsWith("Windows") && !GraphicsEnvironment.isHeadless())
        if (args.isNotEmpty()) { session(args.single()); return }
        val root = Files.createTempDirectory("euskera-personal-ui-").toFile().canonicalFile
        val output = File(System.getProperty("personal.ui.output", "build/reports/personal-practice-windows")).absoluteFile.apply { mkdirs() }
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
                    check(process.exitValue() == 0) { "PERSONAL_UI_FAILED:$mode; see $log" }
                } finally { if (process.isAlive) { process.destroyForcibly(); process.waitFor(10, TimeUnit.SECONDS) } }
            }
            File(output, "result.txt").writeText("PASS Windows normal main: original source-checked unit, varied exercises, visible explanations/sources, pending unknown variants, normal close and progress in two new JVMs.\n", Charsets.UTF_8)
        } finally {
            check(root.parentFile == File(System.getProperty("java.io.tmpdir")).canonicalFile && root.name.startsWith("euskera-personal-ui-"))
            root.deleteRecursively()
        }
    }
    private fun session(mode: String) {
        thread(name = "personal-practice-accessibility", isDaemon = true) {
            try {
                val ui = AccessibleUi()
                ui.read("Disponibilidad del estudio", "B21_OFFLINE_CORE") { it.contains("Lecciones, vocabulario y repaso funcionan sin gateway") }
                ui.click("Actualizar lecciones")
                ui.click("Abrir lección: Quién es quién en el taller · lectura inicial")
                ui.read("Estado de validación de la unidad", "PERSONAL_NOTICE") { it.contains("sin revisión profesional") }
                fun step(label: String) = ui.text("Paso actual de la lección", label, "STEP:$label")
                fun answer(raw: String, status: String) {
                    ui.enter("Respuesta 1 de la lección", raw); ui.click("Enviar respuesta")
                    ui.read("Estado de la lección", "ANSWER:$raw") { it.startsWith(status) }
                    ui.read("Explicación de la corrección", "EXPLANATION:$raw") { it.isNotBlank() }
                    ui.read("Fuente de la corrección 1", "PUBLIC_SOURCE:$raw") { it.startsWith("https://www.") }
                }
                val accepted = "Respuesta respaldada por las fuentes"
                val rejected = "Esta alternativa concreta no corresponde"
                val pending = "Pendiente de revisión; no se considera un error confirmado."
                if (mode == "first") {
                    ui.read("Paso actual de la lección", "SITUATION") { it.startsWith("Quién es quién en el taller.") }
                    ui.click("Continuar lección")
                    ui.read("Paso actual de la lección", "INPUT") { it.startsWith("Lee este primer encuentro") }
                    ui.click("Continuar lección")
                    ui.read("Paso actual de la lección", "OBSERVE") { it.startsWith("Para estas identificaciones") }
                    ui.click("Continuar lección"); step("1 · Leer quién habla")
                    answer("Iker", rejected); answer("Nahia", accepted)
                    ui.read("Fuente de la corrección 1", "HABE_EXACT_PAGE") { it.endsWith("#page=2") }
                    ui.click("Continuar lección"); step("2 · Completar mi presentación")
                    answer("zara", rejected); answer("naiz", accepted)
                    ui.click("Continuar lección"); step("3 · Leer a quién te diriges")
                    answer("zera", pending); answer("zara", accepted)
                    ui.click("Continuar lección"); step("4 · Entender la pregunta")
                } else if (mode == "resume") {
                    step("4 · Entender la pregunta")
                    answer("B", rejected); answer("A", accepted)
                    ui.click("Continuar lección"); step("5 · Reconstruir un modelo")
                    ui.click("Ordenar ficha: question"); ui.click("Ordenar ficha: verb"); ui.click("Ordenar ficha: person")
                    ui.click("Enviar respuesta")
                    ui.read("Estado de la lección", "ORDER_ACCEPTED") { it.startsWith(accepted) }
                    ui.read("Explicación de la corrección", "ORDER_NOT_UNIQUE_RULE") { it.contains("Otros órdenes quedan pendientes") }
                    ui.click("Continuar lección"); step("6 · Identificar a otra persona")
                    answer("da", accepted)
                    ui.click("Continuar lección"); step("7 · Elegir una respuesta válida")
                    answer("Xabi naiz", accepted)
                    ui.click("Continuar lección"); step("8 · Explicar lo que has leído")
                    answer("Habla Uxue, que dice su nombre.", pending)
                    ui.click("Continuar lección"); step("9 · Leer otro encuentro")
                    answer("Peru", accepted)
                    ui.click("Continuar lección")
                    ui.read("Recorrido de la lección", "COMPLETED") { it.contains("No acredita dominio ni nivel A1") }
                } else {
                    check(mode == "completed")
                    ui.read("Recorrido de la lección", "COMPLETION_SURVIVES_NEW_JVM") { it.startsWith("Recorrido enviado.") }
                    ui.click("Abrir progreso")
                    ui.read("Progreso reading", "NOT_COMPETENT_EVIDENCE") { it.contains("0 rechazos confirmados") }
                    ui.click("Abrir evaluaciones")
                    ui.read("Estado de evaluación", "NO_RESERVED_PROMOTION") { it.startsWith("No hay evaluaciones disponibles") }
                }
                println("PASS personal practice session $mode through normal Windows main and real accessible UI")
                ui.close()
            } catch (e: Throwable) { e.printStackTrace(); exitProcess(1) }
        }
        normalWindowsMain(emptyArray())
    }
}
