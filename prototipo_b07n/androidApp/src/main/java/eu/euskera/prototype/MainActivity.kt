package eu.euskera.prototype

import android.Manifest
import android.content.pm.PackageManager
import android.media.*
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import java.io.File
import java.io.ByteArrayOutputStream
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicLong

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
        audio=AndroidAudio(this) { permission.launch(Manifest.permission.RECORD_AUDIO) }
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
        setContent { PrototypeApp(store,audio,files,"Android · dispositivo pendiente de validar") }
    }
    override fun onStop() { audio.stop(); File(store.directory,"ephemeral").listFiles()?.forEach { it.delete() }; super.onStop() }
    override fun onDestroy() { audio.close(); worker.shutdown(); store.close(); super.onDestroy() }
}

class AndroidAudio(private val activity: ComponentActivity, private val requestPermission: () -> Unit): AudioPort {
    private val generation=AtomicLong()
    @Volatile private var player: MediaPlayer?=null
    @Volatile private var recorder: AudioRecord?=null
    @Volatile private var capture: File?=null
    private var pending: Pair<File,(String)->Unit>?=null
    @Synchronized override fun stop() {
        generation.incrementAndGet(); pending=null
        player?.let { runCatching { it.stop() }; it.release() }; player=null
        recorder?.let { runCatching { it.stop() } }; recorder=null
        capture?.delete(); capture=null
    }
    override fun play(file: File,speed: Float) {
        stop(); val p=MediaPlayer()
        try { p.setDataSource(file.absolutePath); p.prepare(); p.playbackParams=PlaybackParams().setSpeed(speed).setPitch(1f); player=p; p.start() }
        catch(t: Throwable) { p.release(); throw t }
    }
    @Synchronized override fun record(file: File,finished: (String)->Unit) {
        stop(); pending=file to finished
        if(activity.checkSelfPermission(Manifest.permission.RECORD_AUDIO)==PackageManager.PERMISSION_GRANTED) permissionResult(true) else requestPermission()
    }
    @Synchronized fun permissionResult(allowed: Boolean) {
        val job=pending ?: return; pending=null
        if(!allowed) { job.second("Permiso denegado: el micrófono permanece cerrado. Texto disponible."); return }
        val token=generation.get(); capture=job.first
        Thread({
            var r: AudioRecord?=null
            try {
                val minimum=AudioRecord.getMinBufferSize(16000,AudioFormat.CHANNEL_IN_MONO,AudioFormat.ENCODING_PCM_16BIT)
                r=AudioRecord(MediaRecorder.AudioSource.MIC,16000,AudioFormat.CHANNEL_IN_MONO,AudioFormat.ENCODING_PCM_16BIT,maxOf(6400,minimum))
                synchronized(this) { if(generation.get()!=token) return@Thread; require(r.state==AudioRecord.STATE_INITIALIZED); recorder=r; r.startRecording() }
                val out=ByteArrayOutputStream(); val bytes=ByteArray(3200)
                while(out.size()<320000 && generation.get()==token) { val n=r.read(bytes,0,minOf(bytes.size,320000-out.size())); require(n>0); out.write(bytes,0,n) }
                synchronized(this) { if(generation.get()==token && out.size()==320000) { job.first.writeBytes(Wav.wrap(out.toByteArray())); capture=null; job.second("Grabación temporal de 10 s lista") } }
            } catch(t: Throwable) { if(generation.get()==token) job.second("Captura detenida o no disponible: ${t.javaClass.simpleName}") }
            finally { runCatching { r?.stop() }; r?.release(); synchronized(this) { if(recorder===r) recorder=null } }
        },"microphone-explicit-consent").apply { isDaemon=true; start() }
    }
}
