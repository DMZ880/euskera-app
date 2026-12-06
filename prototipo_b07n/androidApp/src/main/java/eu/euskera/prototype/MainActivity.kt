package eu.euskera.prototype

import android.Manifest
import android.os.Bundle
import android.os.Build
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import java.io.File
import java.util.concurrent.Executors

class MainActivity : ComponentActivity() {
    private lateinit var store: Store
    private lateinit var studyActivity: StudyActivityTracker
    private lateinit var audio: AndroidAudio
    private lateinit var audioSession: AudioSession
    private val noisy = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == AudioManager.ACTION_AUDIO_BECOMING_NOISY && ::audioSession.isInitialized) audioSession.cancel(suspended = true)
        }
    }
    private val worker=Executors.newSingleThreadExecutor()
    private var exportPending: Pair<File,(String)->Unit>?=null
    private var importPending: ((BackupPreview?,String)->Unit)?=null
    private fun clearPrivateCaches() {
        cacheDir.listFiles().orEmpty().filter { it.name.matches(Regex("(?:export-|import-|\\.b16-)[a-f0-9-]{36}\\.zip")) }.forEach { file ->
            check(file.canonicalFile.parentFile == cacheDir.canonicalFile && file.isFile && file.delete()) { "PRIVACY_CACHE_PENDING" }
        }
        removeAudioTemporaries(File(cacheDir,"b13-audio").canonicalFile)
    }
    private val permission=registerForActivityResult(ActivityResultContracts.RequestPermission()) { allowed -> audio.permissionResult(allowed) }
    private val createBackup=registerForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
        val pending=exportPending; exportPending=null
        if(pending!=null) worker.submit {
            try {
                if(uri==null) pending.second("Exportación cancelada") else {
                    contentResolver.openOutputStream(uri,"wt")!!.use { out -> pending.first.inputStream().use { it.copyTo(out) } }
                    pending.second("ZIP exportado al documento elegido")
                }
            } catch(t: Throwable) { pending.second("Exportación no completada: operación no disponible") }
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
            } catch(t: Throwable) { done(null,"Copia rechazada: operación no disponible") }
            finally { temp.delete() }
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        installPrivateFailureHandler()
        super.onCreate(savedInstanceState)
        clearPrivateCaches()
        store=Store(File(filesDir,"EuskeraB07N").canonicalFile)
        studyActivity = StudyActivityTracker(SqliteProgressRepository(store))
        audio=AndroidAudio(this, { permission.launch(Manifest.permission.RECORD_AUDIO) })
        removeAudioTemporaries(File(store.directory, "ephemeral"))
        audioSession = AudioSession(audio, File(cacheDir, "b13-audio").canonicalFile)
        val filter = IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY)
        if (Build.VERSION.SDK_INT >= 33) registerReceiver(noisy, filter, Context.RECEIVER_NOT_EXPORTED) else registerReceiver(noisy, filter)
        val files=object: FilePort {
            override fun clearPrivateCaches() { this@MainActivity.clearPrivateCaches() }
            override fun export(includeMedia: Boolean,done: (String)->Unit) {
                worker.submit {
                    val f=File(cacheDir,"export-${uuid()}.zip")
                    try { ProductBackup.export(store,f); runOnUiThread { exportPending=f to done; createBackup.launch("euskera-backup.zip") } }
                    catch(t: Throwable) { f.delete(); done("Exportación rechazada: operación no disponible") }
                }
            }
            override fun importPreview(done: (BackupPreview?,String)->Unit) { importPending=done; openBackup.launch(arrayOf("application/zip","application/octet-stream")) }
        }
        val content = AndroidPersonalPracticeCatalog(this).open(store.directory)
        setContent { PrototypeApp(store,audio,files,"Android · v${BuildConfig.VERSION_NAME}", content = content,
            audioSession = audioSession, studyActivity = studyActivity) }
    }
    override fun onResume() { super.onResume(); if (::studyActivity.isInitialized) studyActivity.foreground(true) }
    override fun onPause() { studyActivity.foreground(false); super.onPause() }
    override fun onWindowFocusChanged(hasFocus: Boolean) { super.onWindowFocusChanged(hasFocus); if (::studyActivity.isInitialized) studyActivity.foreground(hasFocus) }
    override fun onStop() { audioSession.cancel(suspended = true); super.onStop() }
    override fun onDestroy() { studyActivity.pause(); unregisterReceiver(noisy); audioSession.close(); worker.shutdown(); store.close(); super.onDestroy() }
}
