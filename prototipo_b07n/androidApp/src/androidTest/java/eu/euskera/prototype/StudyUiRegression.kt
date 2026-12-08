package eu.euskera.prototype

import android.app.Activity
import android.app.Instrumentation
import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.view.accessibility.AccessibilityNodeInfo
import java.io.File

/** Real Android accessibility actions against the normal Activity in the isolated .uxtest APK.
 * No content fixtures, injected approvals, repository assertions, network or audio permissions.
 */
object StudyUiRegression {
    fun run(instrumentation: Instrumentation, reopen: Boolean, personalData: Boolean = false) {
        val report=StringBuilder()
        var host: Activity?=null
        try {
            check(instrumentation.targetContext.packageName.endsWith(".uxtest")) { "Isolated test application required" }
            host=instrumentation.startActivitySync(Intent(instrumentation.targetContext,MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            fun nodes(): List<AccessibilityNodeInfo> {
                // Compose reuses semantics IDs as a lesson advances. Always inspect current nodes.
                if(android.os.Build.VERSION.SDK_INT>=33) instrumentation.uiAutomation.clearCache()
                return buildList {
                fun visit(node: AccessibilityNodeInfo) {
                    add(node)
                    for(i in 0 until node.childCount) node.getChild(i)?.let(::visit)
                }
                instrumentation.uiAutomation.rootInActiveWindow?.let(::visit)
                }
            }
            fun find(selector: String) = nodes().filter {
                val description=it.contentDescription?.toString()
                description==selector || description?.startsWith("$selector: ")==true
            }.singleOrNull()
            fun await(code: String, condition: () -> Boolean) {
                val until=System.nanoTime()+30_000_000_000L
                while(System.nanoTime()<until) {
                    if(condition()) { report.appendLine("PASS $code"); instrumentation.sendStatus(0,Bundle().apply { putString("stream","PASS $code\n") }); return }
                    Thread.sleep(100)
                }
                error("ANDROID_UI[$code]: ${nodes().joinToString { "${it.contentDescription}=${it.text}" }}")
            }
            fun awaitNode(selector: String, code: String, operation: (AccessibilityNodeInfo) -> Boolean) {
                var direction=AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD
                await(code) {
                    val node=find(selector)
                    if(node!=null) operation(node)
                    else {
                        val scroll=nodes().firstOrNull { it.isScrollable }
                        if(scroll!=null && !scroll.performAction(direction)) {
                            direction=if(direction==AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD)
                                AccessibilityNodeInfo.ACTION_SCROLL_FORWARD else AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD
                        }
                        false
                    }
                }
            }
            fun actionTarget(node: AccessibilityNodeInfo, action: Int): AccessibilityNodeInfo? {
                fun descendant(n: AccessibilityNodeInfo): AccessibilityNodeInfo? {
                    if(n.actionList.any { it.id==action }) return n
                    for(i in 0 until n.childCount) n.getChild(i)?.let { descendant(it)?.let { found -> return found } }
                    return null
                }
                descendant(node)?.let { return it }
                var ancestor=node.parent
                while(ancestor!=null) {
                    if(ancestor.actionList.any { it.id==action } || (action==AccessibilityNodeInfo.ACTION_CLICK && ancestor.isClickable)) return ancestor
                    ancestor=ancestor.parent
                }
                return null
            }
            fun click(selector: String) = awaitNode(selector,"click $selector") {
                val target=actionTarget(it,AccessibilityNodeInfo.ACTION_CLICK)
                if(target!=null && !target.isVisibleToUser) { target.performAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SHOW_ON_SCREEN.id); false }
                else target?.let { button -> button.isEnabled && button.performAction(AccessibilityNodeInfo.ACTION_CLICK) }==true
            }
            fun text(node: AccessibilityNodeInfo, selector: String): String {
                fun read(n: AccessibilityNodeInfo): String {
                    if(n.text!=null) return n.text.toString()
                    return (0 until n.childCount).mapNotNull { n.getChild(it) }.joinToString(" ") { read(it) }
                }
                actionTarget(node,AccessibilityNodeInfo.ACTION_SET_TEXT)?.takeIf { it.isEditable }?.let { return it.text?.toString().orEmpty() }
                return read(node).ifBlank { node.contentDescription?.toString()?.substringAfter("$selector: ","").orEmpty() }
            }
            fun read(selector: String, expected: String, code: String) = awaitNode(selector,code) { text(it,selector).contains(expected) }
            fun enter(selector: String, value: String) {
                awaitNode(selector,"edit $selector") {
                    actionTarget(it,AccessibilityNodeInfo.ACTION_SET_TEXT)?.let { field -> field.isEnabled && field.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT,
                        Bundle().apply { putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,value) }) }==true
                }
                read(selector,value,"entered $selector")
            }
            fun screenshot(name: String) {
                val file=File(instrumentation.targetContext.cacheDir,"study-$name.png")
                instrumentation.uiAutomation.takeScreenshot()?.let { bitmap ->
                    file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG,100,it) }; bitmap.recycle()
                    report.appendLine("SCREENSHOT ${file.name}")
                } ?: error("Android screenshot unavailable")
            }
            if(personalData) {
                val title="Abrir lección: Nombre y residencia · práctica A1 propuesta"
                awaitNode(title,"D05 automatic catalog") { it.isEnabled }
                click(title)
                fun next()=click("Continuar lección")
                fun step(label: String)=read("Paso actual de la lección",label,"D05 step $label")
                fun answer(raw: String, status: String, basis: String) {
                    enter("Respuesta 1 de la lección",raw); click("Enviar respuesta")
                    read("Estado de la lección",status,"D05 answer $raw")
                    read("Explicación de la corrección",basis,"D05 explanation $basis")
                    awaitNode("Abrir fuente de la corrección 1","D05 source action available") { actionTarget(it,AccessibilityNodeInfo.ACTION_CLICK)?.isEnabled==true }
                }
                if(!reopen) {
                    next()
                    step("Lee el diálogo.")
                    awaitNode("Continuar lección","D05 input ready for capture") { actionTarget(it,AccessibilityNodeInfo.ACTION_CLICK)?.isEnabled==true }
                    screenshot("d05-input"); next()
                    step("1 · Reconocer la pregunta del nombre")
                    answer("B","Esta alternativa concreta no corresponde","residencia")
                    answer("A","Respuesta respaldada","nombre"); next()
                    step("2 · Identificar a quien responde")
                    answer("Iker","Respuesta respaldada","Iker"); next()
                    step("3 · Distinguir las dos residencias")
                    answer("Gasteizen","Respuesta respaldada","Gasteiz"); next()
                    step("4 · Pedir el dato que falta")
                } else {
                    step("4 · Pedir el dato que falta")
                    answer("Non bizi zara","Respuesta respaldada","signo final"); next()
                    step("5 · Responder con un modelo")
                    answer("Gasteizen bizi naiz","Respuesta respaldada","vivo"); next()
                    step("6 · Tu intercambio escrito")
                    answer("Nola duzu izena? Maialen dut izena. Non bizi zara? Gasteizen bizi naiz.","Pendiente de revisión","needs_review"); next()
                    step("7 · Otra pareja, datos nuevos")
                    answer("B","Esta alternativa concreta no corresponde","June")
                    answer("C","Respuesta respaldada","Unai")
                    awaitNode("Continuar lección","D05 transfer ready for capture") { actionTarget(it,AccessibilityNodeInfo.ACTION_CLICK)?.isEnabled==true }
                    screenshot("d05-transfer")
                    click("Seleccionar palabra: bizi naiz")
                    click("Elegir acepción: vivo; primera persona en Gasteizen bizi naiz")
                    click("Añadir acepción al vocabulario"); click("Ver tarjetas guardadas")
                    read("Forma de la tarjeta","Recuerda: bizi naiz","D05 saved card ready")
                    click("Iniciar repaso"); click("Revelar respuesta de repaso"); click("Valorar repaso: 3")
                    read("Estado del repaso","Valoración guardada","D05 card rated")
                    click("Ir a estudiar"); next()
                    read("Recorrido de la lección","Recorrido enviado.","D05 completed checkpoint")
                }
                report.appendLine("PASS D05 ${if(reopen) "completed" else "saved"} checkpoint")
                val activity=host
                instrumentation.runOnMainSync { activity.finish() }
                instrumentation.finish(Activity.RESULT_OK,Bundle().apply { putString("stream","\n$report") })
                return
            }
            val b20="Abrir lección: Quién es quién en el taller · lectura inicial"
            awaitNode(b20,"automatic personal catalog") { it.isEnabled }
            awaitNode("Abrir lección: ¿Qué autobús me conviene? · lectura A2 propuesta","both shipped units") { it.isEnabled }
            screenshot(if(reopen) "reopened-home" else "home")
            click(b20)
            if(!reopen) {
                click("Continuar lección")
                read("Paso actual de la lección","Lee este primer encuentro","input step")
                click("Continuar lección")
                read("Paso actual de la lección","Para estas identificaciones","observation step")
                click("Continuar lección")
                read("Paso actual de la lección","1 · Leer quién habla","first task")
                awaitNode("Enviar respuesta","empty answer disabled") { actionTarget(it,AccessibilityNodeInfo.ACTION_CLICK)?.isEnabled==false }
                enter("Respuesta 1 de la lección","Nahia")
                click("Ir a repaso")
                read("Carga de repaso","Pendientes:","review navigation")
                click("Ir a estudiar")
                read("Respuesta 1 de la lección","Nahia","draft survives navigation")
                click("Enviar respuesta")
                read("Estado de la lección","Respuesta respaldada","correction with shipped sources")
                screenshot("correction")
                click("Seleccionar palabra: Ni"); click("Elegir acepción: yo")
                click("Añadir acepción al vocabulario"); click("Ver tarjetas guardadas")
                read("Forma de la tarjeta","Recuerda: Ni","context card saved")
                click("Iniciar repaso")
                read("Pregunta de repaso","Recuerda: Ni","recall question")
                click("Revelar respuesta de repaso"); click("Valorar repaso: 3")
                read("Estado del repaso","Valoración guardada","rating saved")
                click("Ir a estudiar"); click("Continuar lección")
                read("Paso actual de la lección","2 · Completar mi presentación","checkpoint saved")
            } else {
                read("Paso actual de la lección","2 · Completar mi presentación","checkpoint after process restart")
                click("Ir a repaso")
                read("Forma de la tarjeta","Recuerda: Ni","card after process restart")
                read("Carga de repaso","Pendientes: 0","schedule after process restart")
                click("Ir a ajustes"); click("Tamaño de texto 200")
                awaitNode("Importar copia local","settings at 200 percent") { it.isEnabled }
                click("Ir a estudiar")
                read("Paso actual de la lección","2 · Completar mi presentación","learning at 200 percent")
                screenshot("text-200")
            }
            val activity=host
            instrumentation.runOnMainSync { activity.finish() }
            instrumentation.finish(Activity.RESULT_OK,Bundle().apply { putString("stream","\n$report") })
        } catch(e: Throwable) {
            report.appendLine("FAIL ${e.stackTraceToString()}")
            host?.let { activity -> instrumentation.runOnMainSync { activity.finish() } }
            instrumentation.finish(Activity.RESULT_CANCELED,Bundle().apply { putString("stream","\n$report") })
        }
    }
}
