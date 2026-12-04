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
    content: eu.euskera.prototype.content.ContentRepository? = null, audioSession: AudioSession? = null) {
    val lessonContent = remember(store, content) { content ?: eu.euskera.prototype.content.DirectoryContentRepository(File(store.directory, "content-catalog")) }
    var text by remember { mutableStateOf("Kaixo! Zer moduz? Ñ ñ · Etxea · agur\u0301") }
    var items by remember { mutableStateOf(store.attempts()) }
    var status by remember { mutableStateOf("Listo. Datos locales · sin cuenta ni conexión.") }
    var busy by remember { mutableStateOf(false) }
    val session = remember(store, audio, audioSession) { audioSession ?: AudioSession(audio, File(store.directory, "ephemeral")) }
    var reference by remember { mutableStateOf<Pair<String, () -> ByteArray>?>(null) }
    var preview by remember { mutableStateOf<BackupPreview?>(null) }
    var includeMedia by remember { mutableStateOf(false) }
    val scope=rememberCoroutineScope()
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
                LessonPanel(store, lessonContent) { lesson, media -> reference = media.id to { lessonContent.audioBytes(lesson, media) } }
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
                AudioPanel(session, reference)
                HorizontalDivider()
                Text("3. Copia de seguridad",style=MaterialTheme.typography.titleLarge)
                Text("ZIP propio v1 sin firma. Incluye historial de texto y borrados; no contiene credenciales ni modelos. Solo admite el perfil técnico de este prototipo.")
                Row { Checkbox(includeMedia,{ includeMedia=it }); Text("Incluir los tonos técnicos guardados",Modifier.padding(top=12.dp)) }
                Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    Button(onClick={ files.export(includeMedia,::update) },enabled=!busy) { Text("Exportar ZIP…") }
                    OutlinedButton(onClick={ files.importPreview { p,message -> scope.launch { preview=p; status=message } } },enabled=!busy) { Text("Importar ZIP…") }
                }
                Text("Límites del spike: 16 MiB por ZIP y total descomprimido, 4 MiB por archivo, 100 entradas y 1.000 eventos. No es sincronización entre dispositivos.")
                Text("Almacenamiento: ${store.directory.absolutePath}",style=MaterialTheme.typography.labelSmall)
            }
            preview?.let { p -> AlertDialog(onDismissRequest={ preview=null },title={ Text("Revisar antes de importar") },text={ Text(p.description+"\nSe rechazan conflictos de UUID y se conservan los borrados locales. Confirma solo una copia propia de confianza. En un equipo nuevo esta copia no permite conocer borrados posteriores.") },confirmButton={ TextButton(onClick={ preview=null; work { Backup.restore(store,p); "Importación completada sin duplicar UUID. Puedes repetirla para comprobarlo." } }) { Text("Confirmar importación") } },dismissButton={ TextButton(onClick={ preview=null; update("Importación cancelada; datos anteriores conservados.") }) { Text("Cancelar") } }) }
        }
    }
}
