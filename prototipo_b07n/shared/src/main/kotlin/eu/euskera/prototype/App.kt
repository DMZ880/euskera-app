package eu.euskera.prototype

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import kotlinx.coroutines.*
import java.io.File

interface FilePort {
    fun export(includeMedia: Boolean, done: (String) -> Unit)
    fun importPreview(done: (BackupPreview?, String) -> Unit)
    fun clearPrivateCaches() {}
    /** Puts [text] on the system clipboard; false where the platform offers none. */
    fun copyText(text: String): Boolean = false
    /** Asks where to save [text] as a .txt file and reports the result in Spanish. */
    fun saveText(suggestedName: String, text: String, done: (String) -> Unit) { done("Guardar como archivo no está disponible en esta plataforma.") }
}
/** The host's file and clipboard port, for panels deep in the tree («Señalar un fallo», Fallos señalados). */
val LocalFiles = staticCompositionLocalOf<FilePort?> { null }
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
    var destination by remember { mutableStateOf(StudyDestination.TODAY) }
    var week by remember { mutableStateOf<StudyWeek?>(null) }
    var dueCount by remember { mutableIntStateOf(0) }
    var technicalNotes by remember { mutableStateOf(false) }
    var text by remember { mutableStateOf("") }
    var items by remember { mutableStateOf(store.attempts()) }
    var status by remember { mutableStateOf("Listo. Datos locales · sin cuenta ni conexión.") }
    var deleting by remember { mutableStateOf(false) }
    var fontMultiplier by remember { mutableStateOf(1f) }
    var sounds by remember { mutableStateOf(true) }
    val soundsOn = rememberUpdatedState(sounds)
    val playSound = remember { { cue: SoundCue -> if (soundsOn.value) StudySounds.play(cue) } }
    var darkMode by remember { mutableStateOf<Boolean?>(null) }
    var busy by remember { mutableStateOf(false) }
    // First-run screen: decided once per launch, so an erase brings it back at the next start, not mid-session.
    var firstRun by remember(store) { mutableStateOf(runCatching { FirstRun.pending(store) }.getOrDefault(false)) }
    var lastLesson by remember { mutableStateOf<eu.euskera.prototype.content.Lesson?>(null) }
    var lessonFocus by remember { mutableStateOf<FocusBar?>(null) }
    var reviewFocus by remember { mutableStateOf<FocusBar?>(null) }
    val audioContext = remember(lastLesson) { lastLesson?.let { AudioContext(it, lessonPhrases(it)) } }
    // Concentration mode: an open lesson, or a review session under way, hides the menus and the footer.
    val focusBar = when (destination) { StudyDestination.LEARN -> lessonFocus; StudyDestination.REVIEW -> reviewFocus; else -> null }
    LaunchedEffect(destination) { readStudyData {
        val progress = SqliteProgressRepository(store)
        week = studyWeek(progress.events(), java.time.Instant.now(), java.time.ZoneId.systemDefault())
        dueCount = CardReviewService(SqliteVocabularyRepository(store), progress).session(java.time.Instant.now(), 1).pending
    } }
    val session = remember(store, audio, audioSession) { audioSession ?: AudioSession(audio, File(store.directory, "ephemeral")) }
    var reference by remember { mutableStateOf<Pair<String, () -> ByteArray>?>(null) }
    var preview by remember { mutableStateOf<BackupPreview?>(null) }
    val importFocus = remember { FocusRequester() }
    val importCancel = remember { FocusRequester() }
    var returnImport by remember { mutableStateOf(false) }
    LaunchedEffect(returnImport,busy) { if(returnImport && !busy) { importFocus.requestFocus(); returnImport=false } }
    LaunchedEffect(preview) { if(preview != null) importCancel.requestFocus() }
    var pendingTextDelete by remember { mutableStateOf<String?>(null) }
    val textDeleteCancel = remember { FocusRequester() }
    val textHeading = remember { FocusRequester() }
    var returnText by remember { mutableStateOf(false) }
    LaunchedEffect(returnText,busy) { if(returnText && !busy) { textHeading.requestFocus(); returnText=false } }
    LaunchedEffect(pendingTextDelete) { if(pendingTextDelete != null) textDeleteCancel.requestFocus() }
    var incompatibility by remember { mutableStateOf<String?>(null) }
    var restored by remember { mutableIntStateOf(0) }
    val scope=rememberCoroutineScope()
    // The profile erase, shared by Ajustes y datos and the gear in the header.
    val prepareErase: () -> Unit = { tracker.pause(); session.cancel(); reference=null; lastLesson=null; lessonFocus=null; reviewFocus=null; preview=null; text=""; deleting=true; busy=true }
    val finishErase: (String) -> Unit = { message ->
        tracker.resetAfterDeletion(SqliteProgressRepository(store))
        status=message; restored++; items=store.attempts(); deleting=false; busy=false
    }
    val gearFocus = remember { FocusRequester() }
    var headerErase by remember { mutableStateOf(false) }
    var eraseNotice by remember { mutableStateOf<String?>(null) }
    var returnGear by remember { mutableStateOf(false) }
    LaunchedEffect(returnGear,busy) { if(returnGear && !busy) { gearFocus.requestFocus(); returnGear=false } }
    LaunchedEffect(destination) { if(!deleting) eraseNotice=null }
    fun update(message: String) { scope.launch { status=message; busy=false; items=withContext(Dispatchers.IO) { store.attempts() } } }
    fun work(action: () -> String) {
        busy=true
        scope.launch {
            try { status=withContext(Dispatchers.IO) { action() }; items=withContext(Dispatchers.IO) { store.attempts() } }
            catch(t: Throwable) { status="No se completó: operación no disponible" }
            finally { busy=false }
        }
    }
    val density = androidx.compose.ui.platform.LocalDensity.current
    CompositionLocalProvider(androidx.compose.ui.platform.LocalDensity provides androidx.compose.ui.unit.Density(density.density,density.fontScale*fontMultiplier)) {
        val dark = darkMode ?: androidx.compose.foundation.isSystemInDarkTheme()
        StudyTheme(dark) { CompositionLocalProvider(LocalStudySounds provides playSound, LocalFiles provides files) {
            Surface(Modifier.fillMaxSize(), color=MaterialTheme.colorScheme.background) {
                if(firstRun) Column(Modifier.fillMaxSize()) {
                    StudyHeader(fontMultiplier, { fontMultiplier=it }, dark, { darkMode=it }, null, gearFocus, eraseEnabled=false,
                        sounds=sounds, onSounds={ sounds=it })
                    FirstRunScreen { firstRun=false; destination=StudyDestination.TODAY
                        scope.launch { runCatching { withContext(Dispatchers.IO) { FirstRun.done(store) } } } }
                } else BoxWithConstraints(Modifier.fillMaxSize()) {
                    val wide = maxWidth >= 1000.dp && fontMultiplier < 1.5f
                    Column(Modifier.fillMaxSize().keyboardTraversal()) {
                    StudyHeader(fontMultiplier, { fontMultiplier=it }, dark, { darkMode=it }, week, gearFocus, eraseEnabled=!busy,
                        sounds=sounds, onSounds={ sounds=it }, onErase={ headerErase=true }, focus=focusBar,
                        onExitFocus={ destination=StudyDestination.TODAY })
                    Row(Modifier.weight(1f).fillMaxWidth()) {
                        if (wide && focusBar==null) Surface(Modifier.width(232.dp).fillMaxHeight(), color=MaterialTheme.colorScheme.surface) {
                            Column(Modifier.padding(horizontal = 12.dp, vertical = 24.dp)) {
                                StudyNavigation(destination, true, !busy, mapOf(StudyDestination.REVIEW to dueCount)) { next ->
                                    destination=next
                                }
                            }
                        }
                        Column(Modifier.weight(1f).fillMaxHeight()) {
                            if (!wide && focusBar==null) Surface(color=MaterialTheme.colorScheme.surface) {
                                Column(Modifier.fillMaxWidth().padding(12.dp)) {
                                    StudyNavigation(destination, false, !busy, mapOf(StudyDestination.REVIEW to dueCount)) { next ->
                                        destination=next
                                    }
                                }
                            }
                            val scroll = remember(destination) { androidx.compose.foundation.ScrollState(0) }
                            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(scroll).padding(if(wide) 32.dp else 16.dp),
                            verticalArrangement=Arrangement.spacedBy(12.dp)) {
                                // The side menu already lists the subsections when it is shown.
                                if(!wide && focusBar==null) StudySubNavigation(destination, !busy) { destination=it }
                                eraseNotice?.let { notice ->
                                    Surface(color=MaterialTheme.colorScheme.surfaceVariant, shape=MaterialTheme.shapes.medium) {
                                        FlowRow(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement=Arrangement.SpaceBetween,
                                            itemVerticalAlignment=Alignment.CenterVertically) {
                                            Text(notice, Modifier.announced().semantics { contentDescription="Resultado del borrado: $notice" })
                                            FocusTextButton(onClick={ eraseNotice=null }) { Text("Entendido") }
                                        }
                                    }
                                }
                                if(!deleting) {
                                    CompositionLocalProvider(LocalStudyActivity provides tracker) { key(restored) {
                                            LessonPanel(store, lessonContent, assessment, assessmentRevision,
                                            destination=destination, onNavigate={ destination=it },
                                            onTurnPracticeOpen = { session.cancel(); reference = null },
                                            onLesson = { if(it!=null) lastLesson=it }, onFocus = { lessonFocus=it }, onReviewFocus = { reviewFocus=it }) { lesson, media ->
                                                reference = media.id to { lessonContent.audioBytes(lesson, media) }; destination=StudyDestination.AUDIO
                                            }
                                            if(destination==StudyDestination.PROGRESS) StudyCard {
                                                Column(Modifier.studyActivity(tracker)) { AssessmentPanel(assessment) { assessmentRevision++ } }
                                            }
                                    } }
                                } else Text("Borrado en curso. No cierres hasta recibir el resultado.",Modifier.announced())
                                if(destination==StudyDestination.MATERIALS) StudyResourcesPanel()
                                if(destination==StudyDestination.AUDIO && !deleting)
                                    AudioPanel(session, reference, audioContext, store) { destination=StudyDestination.LEARN }
                                if(destination==StudyDestination.REPORTS && !deleting) ReportsPanel(store, restored)
                                if(destination==StudyDestination.SETTINGS) {
                                    StudyHeading("Ajustes y datos", "Copias, privacidad y notas. El tamaño de texto y el modo oscuro están en el engranaje de la cabecera.")
                                    StudyCard {
                                        FocusTextButton(onClick={ technicalNotes=!technicalNotes }) { Text(if(technicalNotes) "Ocultar notas personales" else "Notas personales y diagnóstico") }
                                        if(technicalNotes) {
                                            Text("Notas personales",Modifier.focusRequester(textHeading).reading(),style=MaterialTheme.typography.titleLarge)
                                            OutlinedTextField(text,{ if(it.length<=4096) text=it },Modifier.fillMaxWidth(),label={ Text("Texto original (se conserva exactamente)") },minLines=2)
                                            FocusButton(onClick={ work { store.save(text); "Guardado en SQLite. Cierra y abre para comprobarlo." } },enabled=!busy && text.isNotEmpty()) { Text("Guardar texto") }
                                            Text("${items.size} textos guardados. La clave de comparación usa NFC; el original no se modifica.")
                                            items.takeLast(8).reversed().forEach { row ->
                                                Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp)) {
                                                        Text(row[1]); Text("ID: ${row[0]}",style=MaterialTheme.typography.labelSmall)
                                                        FocusTextButton(onClick={ pendingTextDelete=row[0] },enabled=!busy) { Text("Borrar este texto") }
                                                } }
                                            }
                                            HorizontalDivider()
                                        }
                                    }
                                    StudyCard {
                                        Text("Copias de seguridad",style=MaterialTheme.typography.titleLarge)
                                        Text("Copia personal v2 sin cifrar ni firma: progreso, vocabulario, historial de repaso y todos los medios locales guardados del prototipo. No incluye catálogo curricular, aprobaciones, credenciales, modelos ni grabaciones efímeras. Guarda el ZIP en un lugar privado; sus hashes solo verifican integridad.")
                                        FlowRow(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                                            FocusButton(onClick={ busy=true; files.export(true,::update) },Modifier.semantics { contentDescription="Exportar copia local" },enabled=!busy) { Text("Exportar ZIP…") }
                                            FocusOutlinedButton(onClick={ busy=true; files.importPreview { p,message -> scope.launch {
                                                        incompatibility=p?.let { withContext(Dispatchers.IO) { ProductBackup.incompatibility(store,it) } }
                                                        preview=p; status=incompatibility ?: message; busy=false
                                            } } },Modifier.focusRequester(importFocus).semantics { contentDescription="Importar copia local" },enabled=!busy) { Text("Importar ZIP…") }
                                        }
                                        Text("Límites de la copia: 16 MiB por ZIP y total descomprimido, 4 MiB por archivo, 100 entradas; hasta 1.000 eventos técnicos, 1.000 educativos y 1.000 tarjetas. No es sincronización entre dispositivos.")
                                        Text(status,Modifier.announced().semantics { contentDescription="Estado de la copia: $status" })
                                    }
                                    StudyCard {
                                        PrivacyPanel(store,enabled=!busy,clearCaches={ files.clearPrivateCaches() },onPrepare=prepareErase,onFinished=finishErase)
                                    }
                                    StudyCard { WhyThisApp() }
                                    StudyCard {
                                        Text("Acerca de este espacio",style=MaterialTheme.typography.titleLarge)
                                        Text("Lecciones, vocabulario y repaso funcionan sin gateway y sin IA. El tutor local (IA) es opcional: se inicia desde una lección, funciona en este PC y no guarda conversaciones.",
                                        Modifier.semantics { contentDescription="Disponibilidad del estudio" })
                                        Text("El catálogo disponible se muestra en Estudiar. Consulta su alcance en cada lectura. Consulta: fichas locales B22. Tutor IA: local y opcional, con material de la lección. Conversación: práctica guiada por turnos o con el tutor. Sincronización automática entre dispositivos: pendiente.")
                                        Text("$platform · almacenamiento: ${store.directory.absolutePath}",style=MaterialTheme.typography.labelSmall)
                                        LicenseNoticesPanel()
                                    }
                                }
                                if(focusBar==null) Spacer(Modifier.height(24.dp))
                                if(focusBar==null) HorizontalDivider(color=MaterialTheme.colorScheme.outlineVariant)
                                if(focusBar==null) FlowRow(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.SpaceBetween, itemVerticalAlignment=Alignment.CenterVertically) {
                                    Text("Sin cuenta. Tu progreso se guarda solo en este equipo.", style=MaterialTheme.typography.bodySmall,
                                        color=MaterialTheme.colorScheme.onSurfaceVariant)
                                    FocusTextButton(onClick={ destination=StudyDestination.SETTINGS }, enabled=!busy) { Text("Acerca de las fuentes y el alcance") }
                                }
                            }
                        }
                    }
                    }
                }
                if(headerErase) PrivacyEraseDialog(startAtConfirmation=true,onClose={ headerErase=false; returnGear=true }) {
                    scope.eraseProfile(store,{ files.clearPrivateCaches() },prepareErase) { message -> finishErase(message); eraseNotice=message }
                }
                pendingTextDelete?.let { id ->
                    fun dismiss() { pendingTextDelete=null; returnText=true }
                    AlertDialog(onDismissRequest=::dismiss,title={ Text("Borrar este texto") },
                    text={ Text("Se borrará del perfil, SQLite y copias automáticas internas. Los ZIP ya exportados siguen existiendo.",Modifier.reading()) },
                    confirmButton={ FocusTextButton(onClick={ dismiss(); work { store.delete(id); PrivacyData.cleanTechnicalDeletion(store); "Texto borrado y almacenamiento compactado. Las copias externas siguen existiendo." } }) { Text("Confirmar borrado de texto") } },
                    dismissButton={ FocusTextButton(onClick=::dismiss,Modifier.focusRequester(textDeleteCancel)) { Text("Cancelar") } })
                }
                preview?.let { p -> AlertDialog(onDismissRequest={ preview=null; returnImport=true },title={ Text("Revisar antes de importar") },text={ Text((incompatibility ?: "Compatible con este destino. No habilita contenido en cuarentena.")+"\n"+p.description+"\nSe rechazan conflictos de UUID y se conservan los borrados locales. Confirma solo una copia propia de confianza. En un equipo nuevo esta copia no permite conocer borrados posteriores.") },confirmButton={ FocusTextButton(onClick={ preview=null; returnImport=true; work { Backup.restore(store,p); restored++; "Importación completada sin duplicar UUID. Puedes repetirla para comprobarlo." } },Modifier.semantics { contentDescription="Confirmar importación local" },enabled=incompatibility==null) { Text("Confirmar importación") } },dismissButton={ FocusTextButton(onClick={ preview=null; returnImport=true; update("Importación cancelada; datos anteriores conservados.") },Modifier.focusRequester(importCancel)) { Text("Cancelar") } }) }
            }
        } }
    }
}
