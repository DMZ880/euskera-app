package eu.euskera.prototype

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.*
import java.io.File

interface FilePort {
    fun export(includeMedia: Boolean, done: (String) -> Unit)
    fun importPreview(done: (BackupPreview?, String) -> Unit)
}
@Composable fun PrototypeApp(store: Store, audio: AudioPort, files: FilePort, platform: String,
    content: eu.euskera.prototype.content.ContentRepository? = null, audioSession: AudioSession? = null,
    assessments: eu.euskera.prototype.content.ReservedAssessmentRepository? = null, studyActivity: StudyActivityTracker? = null) {
    val tracker = remember(store, studyActivity) { studyActivity ?: StudyActivityTracker(SqliteProgressRepository(store)) }
    LaunchedEffect(tracker) { while (isActive) { delay(1000); withContext(Dispatchers.IO) { tracker.tick() } } }
    DisposableEffect(tracker) { onDispose { tracker.pause() } }
    val lessonContent = remember(store, content) { content ?: eu.euskera.prototype.content.DirectoryContentRepository(File(store.directory, "content-catalog")) }
    val bank = remember(store, assessments) { assessments ?: eu.euskera.prototype.content.ReservedAssessmentRepository(
        File(store.directory, "reserved-assessments"), File(store.directory, "content-catalog")) }
    val assessment = remember(store, bank) { AssessmentService(bank, SqliteProgressRepository(store)) }
    var assessmentRevision by remember { mutableIntStateOf(0) }
    var text by remember { mutableStateOf("Kaixo! Zer moduz? Ñ ñ · Etxea · agur\u0301") }
    var items by remember { mutableStateOf(store.attempts()) }
    var status by remember { mutableStateOf("Listo. Datos locales · sin cuenta ni conexión.") }
    var busy by remember { mutableStateOf(false) }
    val session = remember(store, audio, audioSession) { audioSession ?: AudioSession(audio, File(store.directory, "ephemeral")) }
    var reference by remember { mutableStateOf<Pair<String, () -> ByteArray>?>(null) }
    var preview by remember { mutableStateOf<BackupPreview?>(null) }
    var incompatibility by remember { mutableStateOf<String?>(null) }
    var restored by remember { mutableIntStateOf(0) }
    val scope=rememberCoroutineScope()
    fun update(message: String) { scope.launch { status=message; busy=false; items=withContext(Dispatchers.IO) { store.attempts() } } }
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
                Text("Lecciones, vocabulario y repaso funcionan sin gateway. La IA del PC es opcional; no hay modelos conectados.",
                    Modifier.semantics { contentDescription="Disponibilidad del estudio" })
                Text(status,Modifier.semantics { contentDescription="Estado de la copia: $status" },style=MaterialTheme.typography.bodyLarge)
                CompositionLocalProvider(LocalStudyActivity provides tracker) { key(restored) {
                    LessonPanel(store, lessonContent, assessment, assessmentRevision,
                        onTurnPracticeOpen = { session.cancel(); reference = null }) { lesson, media -> reference = media.id to { lessonContent.audioBytes(lesson, media) } }
                    Column(Modifier.studyActivity(tracker)) { AssessmentPanel(assessment) { assessmentRevision++ } }
                } }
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
                Text("Copia personal v2 sin cifrar ni firma: progreso, vocabulario, historial de repaso y todos los medios locales guardados del prototipo. No incluye catálogo curricular, aprobaciones, credenciales, modelos ni grabaciones efímeras. Guarda el ZIP en un lugar privado; sus hashes solo verifican integridad.")
                Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    Button(onClick={ busy=true; files.export(true,::update) },Modifier.semantics { contentDescription="Exportar copia local" },enabled=!busy) { Text("Exportar ZIP…") }
                    OutlinedButton(onClick={ busy=true; files.importPreview { p,message -> scope.launch {
                        incompatibility=p?.let { withContext(Dispatchers.IO) { ProductBackup.incompatibility(store,it) } }
                        preview=p; status=incompatibility ?: message; busy=false
                    } } },Modifier.semantics { contentDescription="Importar copia local" },enabled=!busy) { Text("Importar ZIP…") }
                }
                Text("Límites de la copia: 16 MiB por ZIP y total descomprimido, 4 MiB por archivo, 100 entradas; hasta 1.000 eventos técnicos, 1.000 educativos y 1.000 tarjetas. No es sincronización entre dispositivos.")
                Text("Almacenamiento: ${store.directory.absolutePath}",style=MaterialTheme.typography.labelSmall)
            }
            preview?.let { p -> AlertDialog(onDismissRequest={ preview=null },title={ Text("Revisar antes de importar") },text={ Text((incompatibility ?: "Compatible con este destino. No habilita contenido en cuarentena.")+"\n"+p.description+"\nSe rechazan conflictos de UUID y se conservan los borrados locales. Confirma solo una copia propia de confianza. En un equipo nuevo esta copia no permite conocer borrados posteriores.") },confirmButton={ TextButton(onClick={ preview=null; work { Backup.restore(store,p); restored++; "Importación completada sin duplicar UUID. Puedes repetirla para comprobarlo." } },Modifier.semantics { contentDescription="Confirmar importación local" },enabled=incompatibility==null) { Text("Confirmar importación") } },dismissButton={ TextButton(onClick={ preview=null; update("Importación cancelada; datos anteriores conservados.") }) { Text("Cancelar") } }) }
        }
    }
}
