package eu.euskera.prototype

import eu.euskera.prototype.main as normalWindowsMain
import java.awt.GraphicsEnvironment
import java.io.File
import java.nio.file.Files
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread
import kotlin.system.exitProcess

/** Shipping main and real controls, no routing helper or injected learning state. */
object PersonalDataWindowsCheck {
    @JvmStatic fun main(args: Array<String>) {
        check(System.getProperty("os.name").startsWith("Windows") && !GraphicsEnvironment.isHeadless())
        if(args.isNotEmpty()) { session(args.single()); return }
        val root=Files.createTempDirectory("euskera-d05-ui-").toFile().canonicalFile
        val output=File(System.getProperty("d05.ui.output","build/reports/d05-windows")).absoluteFile.apply { mkdirs() }
        File(output,"result.txt").delete()
        try {
            for(name in listOf("skiko-windows-x64.dll","icudtl.dat")) {
                val target=File(root,"native/$name"); target.parentFile.mkdirs()
                requireNotNull(javaClass.getResourceAsStream("/$name")).use { input -> target.outputStream().use { input.copyTo(it) } }
            }
            fun quote(s: String)="\""+s.replace("\\","\\\\").replace("\"","\\\"")+"\""
            for(mode in listOf("first","resume","completed")) {
                val argfile=File(root,"$mode.args")
                argfile.writeText(listOf("--enable-native-access=ALL-UNNAMED","-Dfile.encoding=UTF-8","-Dstdout.encoding=UTF-8","-Dstderr.encoding=UTF-8",
                    quote("-Duser.home=${File(root,"runtime-home").apply { mkdirs() }.path}"),
                    quote("-Dskiko.library.path=${File(root,"native").path}"),quote("-Deuskera.data=${File(root,"profile").path}"),
                    quote("-Dd05.ui.output=${output.path}"),"-cp",quote(System.getProperty("java.class.path")),javaClass.name,mode).joinToString("\n"),Charsets.UTF_8)
                val log=File(output,"$mode.log")
                val process=ProcessBuilder(File(System.getProperty("java.home"),"bin/java.exe").absolutePath,"@${argfile.path}")
                    .redirectErrorStream(true).redirectOutput(log).start()
                try {
                    check(process.waitFor(180,TimeUnit.SECONDS)) { "D05_UI_TIMEOUT:$mode" }
                    val result=log.readText(Charsets.UTF_8); print(result)
                    check(!result.contains("FocusRequester is not initialized") && !result.contains("EUSKERA_UNEXPECTED_FAILURE")) { "D05_APP_FAILURE:$mode" }
                    check(process.exitValue()==0) { "D05_UI_FAILED:$mode; see $log" }
                } finally { if(process.isAlive) { process.destroyForcibly(); process.waitFor(10,TimeUnit.SECONDS) } }
            }
            File(output,"result.txt").writeText("PASS D05 normal Windows main: automatic three-unit catalog, all activities, source feedback, declared variants, pending production, card/review, completion and reopen in three JVMs; explicit navigation.\n")
        } finally {
            check(root.parentFile==File(System.getProperty("java.io.tmpdir")).canonicalFile && root.name.startsWith("euskera-d05-ui-"))
            root.deleteRecursively()
        }
    }
    private fun session(mode: String) {
        thread(name="personal-data-accessibility",isDaemon=true) {
            try {
                val ui=AccessibleUi(autoRoute=false)
                val title="Abrir lección: Nombre y residencia · práctica A1 propuesta"
                ui.read(title,"D05_AUTOMATIC_CATALOG",timeoutSeconds=90) { it in setOf("Empezar lectura","Continuar lectura","Ver mi recorrido") }
                ui.click(title)
                fun next()=ui.click("Continuar lección")
                fun step(label: String)=ui.text("Paso actual de la lección",label,"STEP:$label")
                fun answer(raw: String, status: String, basis: String) {
                    ui.enter("Respuesta 1 de la lección",raw); ui.click("Enviar respuesta")
                    ui.read("Estado de la lección","ANSWER:$raw") { it.startsWith(status) }
                    ui.read("Explicación de la corrección","BASIS:$basis") { it.contains(basis) }
                    ui.read("Fuente de la corrección 1","SOURCE") { it.startsWith("https://www.") }
                    ui.enabled("Abrir fuente de la corrección 1",true,"D05_OPEN_SOURCE_AVAILABLE")
                }
                val accepted="Respuesta respaldada"
                val rejected="Esta alternativa concreta no corresponde"
                val pending="Pendiente de revisión"
                fun screenshot(name: String) {
                    ui.enabled("Continuar lección",true,"D05_SCREENSHOT_READY")
                    val bounds=java.util.concurrent.atomic.AtomicReference<java.awt.Rectangle>()
                    javax.swing.SwingUtilities.invokeAndWait { bounds.set(java.awt.Window.getWindows().single { it.isShowing && it is java.awt.Frame }.bounds) }
                    javax.imageio.ImageIO.write(java.awt.Robot().createScreenCapture(bounds.get()),"png",File(System.getProperty("d05.ui.output"),"$name.png"))
                }
                when(mode) {
                    "first" -> {
                        next(); ui.read("Paso actual de la lección","D05_INPUT") { it.startsWith("Lee el diálogo.") }
                        screenshot("input")
                        next(); step("1 · Reconocer la pregunta del nombre")
                        ui.enabled("Enviar respuesta",false,"D05_EMPTY_DISABLED")
                        answer("B",rejected,"residencia"); answer("A",accepted,"nombre"); next()
                        step("2 · Identificar a quien responde")
                        answer("Iker",accepted,"Iker"); next()
                        step("3 · Distinguir las dos residencias")
                        answer("Gasteizen",accepted,"Gasteiz"); next()
                        step("4 · Pedir el dato que falta")
                    }
                    "resume" -> {
                        step("4 · Pedir el dato que falta")
                        answer("Non bizi zara",accepted,"signo final"); next()
                        step("5 · Responder con un modelo")
                        answer("Gasteizen bizi naiz",accepted,"vivo"); next()
                        step("6 · Tu intercambio escrito")
                        answer("Nola duzu izena? Maialen dut izena. Non bizi zara? Gasteizen bizi naiz.",pending,"needs_review"); next()
                        step("7 · Otra pareja, datos nuevos")
                        answer("Zarautzen bizi naiz",pending,"Unai")
                        answer("B",rejected,"June"); answer("C",accepted,"Unai")
                        screenshot("transfer")
                        ui.click("Seleccionar palabra: bizi naiz")
                        ui.click("Elegir acepción: vivo; primera persona en Gasteizen bizi naiz")
                        ui.click("Añadir acepción al vocabulario"); ui.click("Ver tarjetas guardadas")
                        ui.text("Forma de la tarjeta","Recuerda: bizi naiz","D05_SAVED_CARD_READY")
                        ui.click("Iniciar repaso")
                        ui.read("Estado del repaso","D05_SESSION_READY") { it.startsWith("Recuerda antes de revelar.") }
                        ui.text("Pregunta de repaso","Recuerda: bizi naiz","D05_RECALL_QUESTION")
                        ui.click("Revelar respuesta de repaso"); ui.click("Valorar repaso: 3")
                        ui.read("Estado del repaso","D05_RATING") { it.startsWith("Valoración guardada") }
                        ui.click("Ir a estudiar"); next()
                        ui.read("Recorrido de la lección","D05_COMPLETED") { it.startsWith("Recorrido enviado.") }
                    }
                    "completed" -> {
                        ui.read("Recorrido de la lección","D05_REOPEN_COMPLETED") { it.startsWith("Recorrido enviado.") }
                        ui.click("Salir de la lección")
                        ui.click("Ir a repaso")
                        ui.text("Forma de la tarjeta","Recuerda: bizi naiz","D05_REOPEN_CARD")
                        ui.read("Carga de repaso","D05_REOPEN_RATING") { it.startsWith("Pendientes: 0") }
                    }
                    else -> error("Unknown mode")
                }
                println("PASS D05 session $mode through shipping main and explicit navigation")
                ui.close()
            } catch(t: Throwable) { t.printStackTrace(); exitProcess(1) }
        }
        normalWindowsMain(emptyArray())
    }
}
