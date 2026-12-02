package eu.euskera.prototype

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import java.io.File
import java.util.concurrent.Executors

class MainActivity : ComponentActivity() {
    private lateinit var store: Store
    private lateinit var audio: AndroidAudio
    private val worker=Executors.newSingleThreadExecutor()
    private var exportPending: Pair<File,(String)->Unit>?=null
    private var importPending: ((BackupPreview?,String)->Unit)?=null
    private val permission=registerForActivityResult(ActivityResultContracts.RequestPermission()) { allowed -> audio.permissionResult(allowed) }
    private val createBackup=registerForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
        val pending=exportPending; exportPending=null
        if(pending!=null) worker.submit {
            try {
                if(uri==null) pending.second("Exportación cancelada") else {
                    contentResolver.openOutputStream(uri,"wt")!!.use { out -> pending.first.inputStream().use { it.copyTo(out) } }
                    pending.second("ZIP exportado al documento elegido")
                }
            } catch(t: Throwable) { pending.second("Exportación no completada: ${t.message}") }
            finally { pending.first.delete() }
        }
    }
    private val openBackup=registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val done=importPending; importPending=null
        if(done!=null) worker.submit {
            val temp=File(cacheDir,"import-${uuid()}.zip")
            try {
                if(uri==null) done(null,"Importación cancelada") else {
                    temp.writeBytes(contentResolver.openInputStream(uri)!!.use { it.readBytesLimited(Backup.TOTAL_LIMIT) })
                    val p=Backup.preview(temp); done(p,p.description)
                }
            } catch(t: Throwable) { done(null,"Copia rechazada: ${t.message}") }
            finally { temp.delete() }
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        store=Store(File(filesDir,"EuskeraB07N"))
        audio=AndroidAudio(this, { permission.launch(Manifest.permission.RECORD_AUDIO) })
        val files=object: FilePort {
            override fun export(includeMedia: Boolean,done: (String)->Unit) {
                worker.submit {
                    val f=File(cacheDir,"export-${uuid()}.zip")
                    try { Backup.export(store,f,includeMedia); runOnUiThread { exportPending=f to done; createBackup.launch("euskera-backup.zip") } }
                    catch(t: Throwable) { f.delete(); done("Exportación rechazada: ${t.message}") }
                }
            }
            override fun importPreview(done: (BackupPreview?,String)->Unit) { importPending=done; openBackup.launch(arrayOf("application/zip","application/octet-stream")) }
        }
        setContent { PrototypeApp(store,audio,files,"Android · v${BuildConfig.VERSION_NAME}") }
    }
    override fun onStop() { audio.stop(); File(store.directory,"ephemeral").listFiles()?.forEach { it.delete() }; super.onStop() }
    override fun onDestroy() { audio.close(); worker.shutdown(); store.close(); super.onDestroy() }
}
