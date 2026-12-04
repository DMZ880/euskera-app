package eu.euskera.prototype

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.*
import java.io.File

interface FilePort {
    fun export(includeMedia: Boolean, done: (String) -> Unit)
    fun importPreview(done: (BackupPreview?, String) -> Unit)
}
@Composable fun PrototypeApp(store: Store, audio: AudioPort, files: FilePort, platform: String,
    content: eu.euskera.prototype.content.ContentRepository? = null) {
    val lessonContent = remember(store, content) { content ?: eu.euskera.prototype.content.DirectoryContentRepository(File(store.directory, "content-catalog")) }
    var text by remember { mutableStateOf("Kaixo! Zer moduz? Ñ ñ · Etxea · agur\u0301") }
    var items by remember { mutableStateOf(store.attempts()) }
    var status by remember { mutableStateOf("Listo. Datos locales · sin cuenta ni conexión.") }
    var busy by remember { mutableStateOf(false) }
    var consent by remember { mutableStateOf(false) }
    var capturing by remember { mutableStateOf(false) }
    var captureProgress by remember { mutableStateOf<CaptureProgress?>(null) }
    var audioStatus by remember { mutableStateOf("Prepara una grabación para probar el micrófono.") }
    var audioSession by remember { mutableIntStateOf(0) }
    var preview by remember { mutableStateOf<BackupPreview?>(null) }
    var includeMedia by remember { mutableStateOf(false) }
    val scope=rememberCoroutineScope()
    val ephemeral=remember { File(store.directory,"ephemeral").apply { mkdirs() } }
    val recording=remember { File(ephemeral,"recording.wav") }
    fun update(message: String) { scope.launch { status=message; items=withContext(Dispatchers.IO) { store.attempts() } } }
    fun work(action: () -> String) {
        busy=true
        scope.launch {
            try { status=withContext(Dispatchers.IO) { action() }; items=withContext(Dispatchers.IO) { store.attempts() } }
            catch(t: Throwable) { status="No se completó: ${t.message ?: t.javaClass.simpleName}" }
            finally { busy=false }
        }
    }
    MaterialTheme(colorScheme=lightColorScheme()) {
        Surface(Modifier.fillMaxSize()) {
            Column(Modifier.padding(24.dp).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)) {
                Text("Euskera · prototipo B07.N",style=MaterialTheme.typography.headlineMedium)
                Text("$platform · fixtures propios · sin evaluación lingüística")
                Text(status,style=MaterialTheme.typography.bodyLarge)
                LessonPanel(store, lessonContent)
                HorizontalDivider()
                Text("1. Texto y SQLite",style=MaterialTheme.typography.titleLarge)
                OutlinedTextField(text,{ if(it.length<=4096) text=it },Modifier.fillMaxWidth(),label={ Text("Texto original (se conserva exactamente)") },minLines=2)
                Button(onClick={ work { store.save(text); "Guardado en SQLite. Cierra y abre para comprobarlo." } },enabled=!busy && text.isNotEmpty()) { Text("Guardar texto") }
                Text("${items.size} textos guardados. La clave de comparación usa NFC; el original no se modifica.")
                items.takeLast(8).reversed().forEach { row ->
                    Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp)) {
                        Text(row[1]); Text("ID: ${row[0]}",style=MaterialTheme.typography.labelSmall)
                        TextButton(onClick={ work { store.delete(row[0]); "Borrado con tombstone. Las copias externas anteriores siguen existiendo." } },enabled=!busy) { Text("Borrar este texto") }
                    } }
                }
                HorizontalDivider()
                Text("2. Audio local",style=MaterialTheme.typography.titleLarge)
                Text("Tonos propios de 440 Hz, PCM mono 16 kHz. Volumen moderado. Reproducción a 1×; otras velocidades quedan pendientes en Windows.")
                Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    listOf(5,30).forEach { seconds -> Button(onClick={ work {
                        val bytes=Wav.tone(seconds); val hash=sha(bytes); val f=File(store.media,"$hash.wav"); f.writeBytes(bytes)
                        store.transaction { store.exec("INSERT OR IGNORE INTO media VALUES(?,?)",hash,bytes.size.toString()) }
                        audio.play(f,1f); "Reproduciendo tono de $seconds s. Audibilidad pendiente de tu comprobación."
                    } },enabled=!busy && !capturing) { Text("Tono $seconds s") } }
                }
                Text("El micrófono solo se abre tras tu confirmación. Captura máxima de 10 s; se detiene al cancelar, minimizar o salir de la aplicación. Grabación efímera, excluida del respaldo.")
                Text(audioStatus)
                captureProgress?.takeIf { capturing }?.let { progress ->
                    Text("Quedan ${progress.secondsRemaining} s · ${progress.input} · habla ahora")
                    LinearProgressIndicator(progress={ progress.level }, modifier=Modifier.fillMaxWidth())
                    Text("Nivel de entrada: la barra debe moverse al hablar.")
                }
                Button(onClick={ consent=true },enabled=!busy && !capturing) { Text("Preparar grabación…") }
                Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick={ work { require(recording.exists()) { "No hay grabación temporal" }; audio.play(recording,1f); "Reproduciendo tu grabación temporal." } },enabled=!busy && !capturing && recording.isFile) { Text("Escuchar grabación") }
                    OutlinedButton(onClick={ audioSession++; audio.stop(); recording.delete(); capturing=false; captureProgress=null; audioStatus="Audio detenido y grabación temporal borrada."; update(audioStatus) }) { Text("Detener / cancelar") }
                }
                HorizontalDivider()
                Text("3. Copia de seguridad",style=MaterialTheme.typography.titleLarge)
                Text("ZIP propio v1 sin firma. Incluye historial de texto y borrados; no contiene credenciales ni modelos. Solo admite el perfil técnico de este prototipo.")
                Row { Checkbox(includeMedia,{ includeMedia=it }); Text("Incluir los tonos técnicos guardados",Modifier.padding(top=12.dp)) }
                Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    Button(onClick={ files.export(includeMedia,::update) },enabled=!busy && !capturing) { Text("Exportar ZIP…") }
                    OutlinedButton(onClick={ files.importPreview { p,message -> scope.launch { preview=p; status=message } } },enabled=!busy && !capturing) { Text("Importar ZIP…") }
                }
                Text("Límites del spike: 16 MiB por ZIP y total descomprimido, 4 MiB por archivo, 100 entradas y 1.000 eventos. No es sincronización entre dispositivos.")
                Text("Almacenamiento: ${store.directory.absolutePath}",style=MaterialTheme.typography.labelSmall)
            }
            if(consent) AlertDialog(onDismissRequest={ consent=false },title={ Text("Permiso explícito de micrófono") },text={ Text("Se grabarán hasta 10 segundos de tu voz solo en este dispositivo. No se envía audio ni se evalúa pronunciación. Windows/Android puede denegar el permiso del sistema. La grabación temporal se elimina al cancelar o cerrar.") },confirmButton={ TextButton(onClick={
                consent=false
                audioSession++
                val session=audioSession
                audio.stop(); recording.delete()
                capturing=true; captureProgress=null
                audioStatus="Esperando al micrófono. Si Android lo pide, concede el permiso y habla durante 10 s."
                try {
                    audio.record(recording, { message -> scope.launch {
                        if(audioSession==session) { capturing=false; captureProgress=null; audioStatus=message; update(message) }
                    } }, { progress -> scope.launch {
                        if(audioSession==session) { captureProgress=progress; audioStatus="Grabando. Habla cerca del micrófono." }
                    } })
                } catch(t: Exception) { capturing=false; audioStatus="No se pudo iniciar la grabación: ${t.message}" }
            }) { Text("Autorizo grabar ahora") } },dismissButton={ TextButton(onClick={ consent=false; update("Micrófono no activado.") }) { Text("No permitir") } })
            preview?.let { p -> AlertDialog(onDismissRequest={ preview=null },title={ Text("Revisar antes de importar") },text={ Text(p.description+"\nSe rechazan conflictos de UUID y se conservan los borrados locales. Confirma solo una copia propia de confianza. En un equipo nuevo esta copia no permite conocer borrados posteriores.") },confirmButton={ TextButton(onClick={ preview=null; work { Backup.restore(store,p); "Importación completada sin duplicar UUID. Puedes repetirla para comprobarlo." } }) { Text("Confirmar importación") } },dismissButton={ TextButton(onClick={ preview=null; update("Importación cancelada; datos anteriores conservados.") }) { Text("Cancelar") } }) }
        }
    }
}
