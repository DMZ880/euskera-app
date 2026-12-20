package eu.euskera.prototype

import androidx.compose.ui.window.*
import kotlinx.coroutines.cancel
import androidx.compose.runtime.*
import androidx.compose.ui.unit.dp
import java.io.File
import java.awt.FileDialog
import java.awt.Frame
import java.awt.event.WindowAdapter
import java.awt.event.WindowEvent
import java.util.concurrent.Executors
import javax.swing.SwingUtilities

fun main(args: Array<String>) {
    installPrivateFailureHandler()
    if(args.firstOrNull()=="--probe") { Probe.run(args.drop(1)); return }
    val home=(System.getProperty("euskera.data") ?: System.getenv("EUSKERA_DATA_HOME"))?.let(::File) ?: File(System.getenv("LOCALAPPDATA") ?: System.getProperty("user.home"),"EuskeraB07N")
    runDesktop(home, content = PersonalPracticeCatalog.open(home))
}

/** Host seam for admitted catalogs. Normal main supplies the pinned personal practice catalog. */
internal fun runDesktop(home: File, content: eu.euskera.prototype.content.ContentRepository? = null,
    assessments: eu.euskera.prototype.content.ReservedAssessmentRepository? = null,
    selectBackup: ((Int) -> File?)? = null) {
    val store=Store(home); val audio=DesktopAudio(); val io=Executors.newSingleThreadExecutor()
    val studyActivity = StudyActivityTracker(SqliteProgressRepository(store))
    val audioSession = AudioSession(audio, File(home, "ephemeral"))
    // Optional local tutor; the server is stopped on exit only if this app launched it.
    val tutor = LlamaServerTutor(LlamaConfig.resolve())
    // Optional Basque voice (Bloque 3): own player and temporary folder outside the profile, deleted on exit.
    val voiceDir = PiperSpeech.temporaryDirectory()
    val speechScope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.SupervisorJob() + kotlinx.coroutines.Dispatchers.Default)
    val speech = SpeechController(PiperSpeech(PiperConfig.resolve(), voiceDir), AudioSession(DesktopAudio(), voiceDir), speechScope)
    fun closeSpeech() { runCatching { speech.close() }; speechScope.cancel(); voiceDir.deleteRecursively() }
    Runtime.getRuntime().addShutdownHook(Thread { runCatching { tutor.close() }; runCatching { closeSpeech() } })
    val files=object: FilePort {
        fun pick(mode: Int,done: (File?) -> Unit) {
            if(selectBackup!=null) { done(selectBackup(mode)); return }
            val d=FileDialog(null as Frame?,if(mode==FileDialog.SAVE) "Exportar copia propia" else "Importar copia propia",mode)
            d.file="euskera-backup.zip"; d.isVisible=true
            done(d.file?.let { File(d.directory,it) }); d.dispose()
        }
        override fun export(includeMedia: Boolean,done: (String) -> Unit) = pick(FileDialog.SAVE) { file ->
            if(file==null) done("Exportación cancelada") else io.submit {
                try { ProductBackup.export(store,file); done("Copia v2 exportada sin cifrar al archivo elegido") }
                catch(t: Throwable) { done("Exportación rechazada: operación no disponible") }
            }.let { Unit }
        }
        override fun importPreview(done: (BackupPreview?,String) -> Unit) = pick(FileDialog.LOAD) { file ->
            if(file==null) done(null,"Importación cancelada") else io.submit {
                try { val p=Backup.preview(file); done(p,p.description) }
                catch(t: Throwable) { done(null,"Copia rechazada antes del commit: operación no disponible") }
            }.let { Unit }
        }
        override fun copyText(text: String): Boolean = runCatching {
            java.awt.Toolkit.getDefaultToolkit().systemClipboard.setContents(java.awt.datatransfer.StringSelection(text), null)
        }.isSuccess
        override fun saveText(suggestedName: String, text: String, done: (String) -> Unit) {
            val d=FileDialog(null as Frame?,"Guardar fallos señalados",FileDialog.SAVE)
            d.file=suggestedName; d.isVisible=true
            val file=d.file?.let { File(d.directory,if(it.endsWith(".txt",ignoreCase=true)) it else "$it.txt") }; d.dispose()
            if(file==null) done("Guardado cancelado.") else io.submit {
                try { file.writeText(text,Charsets.UTF_8); done("Guardado en ${file.name}.") }
                catch(t: Throwable) { done("No se pudo guardar el archivo.") }
            }
        }
    }
    application {
        Window(onCloseRequest={ studyActivity.pause(); audioSession.close(); tutor.close(); closeSpeech(); io.shutdown(); store.close(); exitApplication() },title="Euskera",state=rememberWindowState(width=1180.dp,height=820.dp)) {
            DisposableEffect(Unit) {
                val listener=object: WindowAdapter() {
                    override fun windowIconified(e: WindowEvent?) { studyActivity.foreground(false); audioSession.cancel(suspended = true); speech.stop() }
                    override fun windowDeactivated(e: WindowEvent?) { studyActivity.foreground(false); audioSession.cancel(suspended = true) }
                    override fun windowGainedFocus(e: WindowEvent?) { studyActivity.foreground(true) }
                    override fun windowLostFocus(e: WindowEvent?) { studyActivity.foreground(false) }
                }
                window.addWindowFocusListener(listener)
                window.addWindowListener(listener)
                onDispose { window.removeWindowListener(listener); window.removeWindowFocusListener(listener) }
            }
            CompositionLocalProvider(LocalTutor provides tutor, LocalSpeech provides speech) {
                PrototypeApp(store,audio,files,"Windows x64", content = content, audioSession = audioSession, assessments = assessments, studyActivity = studyActivity)
            }
        }
    }
}
