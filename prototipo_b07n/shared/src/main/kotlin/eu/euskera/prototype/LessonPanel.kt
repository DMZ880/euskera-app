package eu.euskera.prototype

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import eu.euskera.prototype.content.*
import eu.euskera.prototype.evaluation.ResponseOrigin
import eu.euskera.prototype.evaluation.ResponseShape
import kotlinx.coroutines.*
import kotlinx.serialization.json.*
import java.time.Instant
import java.util.UUID

/** Learner UI receives only admitted content. Operator approvals/import are a separate API. */
@Composable fun LessonPanel(store: Store, content: ContentRepository, assessment: AssessmentService? = null,
    assessmentRevision: Int = 0, onTurnPracticeOpen: () -> Unit = {},
    onAudio: (Lesson, eu.euskera.prototype.evaluation.ContentRef) -> Unit = { _, _ -> }) {
    val tracker = LocalStudyActivity.current
    val progress = remember(store) { SqliteProgressRepository(store) }
    val journey = remember(content, progress) { LessonJourney(content, progress) }
    val vocabulary = remember(store, content) { VocabularyService(content, SqliteVocabularyRepository(store)) }
    var cards by remember { mutableStateOf(vocabulary.cards()) }
    var entries by remember { mutableStateOf<List<VocabularyEntry>>(emptyList()) }
    var chosen by remember { mutableStateOf<VocabularyEntry?>(null) }
    var chosenSense by remember { mutableStateOf<VocabularySense?>(null) }
    var sentence by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf<String?>(null) }
    var personalNote by remember { mutableStateOf("") }
    var revealed by remember { mutableStateOf<String?>(null) }
    var audioRefs by remember { mutableStateOf<List<eu.euskera.prototype.evaluation.ContentRef>>(emptyList()) }
    var lessons by remember { mutableStateOf<List<Lesson>>(emptyList()) }
    var lesson by remember { mutableStateOf<Lesson?>(null) }
    var state by remember { mutableStateOf<JourneyProgress?>(null) }
    var exercise by remember { mutableStateOf<LessonExercise?>(null) }
    var parts by remember { mutableStateOf<List<String>>(emptyList()) }
    var tokenOrder by remember { mutableStateOf<List<String>>(emptyList()) }
    var attemptId by remember { mutableStateOf<String?>(null) }
    var pending by remember { mutableStateOf<Pair<String, EventStamp>?>(null) }
    var recovery by remember { mutableStateOf<String?>(null) }
    var status by remember { mutableStateOf("Carga las lecciones disponibles. Cada unidad indica su estado de validación.") }
    var explanation by remember { mutableStateOf<CorrectionExplanation?>(null) }
    var busy by remember { mutableStateOf(false) }
    var planRevision by remember { mutableStateOf(0) }
    var independent by remember { mutableStateOf(false) }
    var repeatedStep by remember { mutableStateOf<LessonStep?>(null) }
    var turnPracticeOpen by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    // Installation-local producer identity; no hardware identifier or network service.
    val device = remember(store) { UUID.nameUUIDFromBytes(("b12:" + store.directory.absolutePath).toByteArray(Charsets.UTF_8)).toString() }
    fun stamp(): EventStamp {
        val now = Instant.now().toString()
        return EventStamp(uuid(), uuid(), device, (progress.events().maxOfOrNull { it.logicalTime } ?: -1) + 1, now, now)
    }
    fun work(action: () -> Unit) {
        tracker?.signal()
        busy = true
        scope.launch {
            try { withContext(Dispatchers.IO) { action() } }
            catch (e: Exception) {
                recovery = pending?.first ?: recovery
                lesson = null; state = null; exercise = null; lessons = emptyList()
                status = "No se completó la operación. La respuesta se conserva en esta sesión; vuelve a cargar la lección. ${e.message}"
            }
            finally { busy = false; planRevision++ }
        }
    }
    fun refresh(selected: Lesson, repeat: LessonStep? = null) {
        explanation = null
        val current = journey.state(selected)
        state = current
        repeatedStep = repeat
        independent = false
        val activeStep = repeat ?: current.nextStep
        audioRefs = content.audio(selected)
        exercise = activeStep?.exercise?.let { content.exercise(selected, it) }
        entries = activeStep?.let { vocabulary.choices(selected, it.id) } ?: emptyList()
        chosen = null; chosenSense = null; sentence = ""
        parts = List((exercise?.content?.shape as? ResponseShape.Gap)?.slotIds?.size ?: 1) { "" }
        tokenOrder = emptyList(); attemptId = null; pending = null
    }
    ProgressPanel(store, content, assessment, planRevision + assessmentRevision, { planRevision++ }) { available -> work {
        refresh(available, if (journey.state(available).submitted) available.steps.firstOrNull { it.exercise != null } else null)
        lesson = available
    } }
    Column(Modifier.studyActivity(tracker), verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Text("Lecciones", style = MaterialTheme.typography.titleLarge)
    PlanPanel(store, content, planRevision + assessmentRevision, busy, assessment) { available -> work {
        refresh(available, if (journey.state(available).submitted) available.steps.firstOrNull { it.exercise != null } else null)
        lesson = available
    } }
    Text(status, Modifier.semantics { contentDescription = "Estado de la lección: $status" })
    recovery?.let { raw -> OutlinedTextField(raw, {}, Modifier.fillMaxWidth(), readOnly = true, label = { Text("Respuesta sin confirmar; puedes copiarla") }) }
    OutlinedButton(onClick = { work { lessons = content.lessons(); status = if (lessons.isEmpty()) "No hay lecciones aprobadas disponibles." else "Lecciones disponibles offline; consulta el estado de cada unidad." } }, modifier = Modifier.semantics { contentDescription = "Actualizar lecciones" }, enabled = !busy) { Text("Actualizar lecciones") }
    lessons.forEach { available ->
        TextButton(onClick = { work { refresh(available); lesson = available } }, modifier = Modifier.semantics { contentDescription = "Abrir lección: ${available.titleEs}" }, enabled = !busy) { Text(available.titleEs) }
    }
    val selected = lesson
    val step = repeatedStep ?: state?.nextStep
    selected?.let { l ->
        content.sourcePracticeNotice(l)?.let { notice -> Text(notice, Modifier.semantics { contentDescription = "Estado de validación de la unidad: $notice" }) }
        if (GuidedConsultation.supports(l) && content.sourcePracticeNotice(l) != null) {
            key(l.packageRef, l.manifestSha256) {
                if (turnPracticeOpen) GuidedTurnPracticePanel(onClose = { turnPracticeOpen = false })
                else {
                    OutlinedButton(onClick = { onTurnPracticeOpen(); independent = false; turnPracticeOpen = true; tracker?.signal() },
                        modifier = Modifier.semantics { contentDescription = "Abrir práctica por turnos" }) { Text(GuidedTurnPractice.TITLE) }
                    GuidedConsultationPanel(onConsulted = { independent = false })
                }
            }
        }
        l.steps.filter { it.exercise != null && it.id in state?.completedStepIds.orEmpty() }.forEach { visited ->
            TextButton(onClick = { work { refresh(l, visited) } }, enabled = !busy) { Text("Repetir: ${visited.textEs}") }
        }
    }
    if (selected != null && step != null) {
        audioRefs.forEach { media -> TextButton(onClick = { onAudio(selected, media) }, enabled = !busy) { Text("Usar referencia de audio: ${media.id}") } }
        Text(step.phase.name, style = MaterialTheme.typography.labelLarge)
        Text(step.textEs, Modifier.semantics { contentDescription = "Paso actual de la lección: ${step.textEs}" }); step.textEu?.let { Text(it) }
        if (entries.isNotEmpty()) {
            Text("Vocabulario de este paso", style = MaterialTheme.typography.titleMedium)
            entries.forEach { entry -> TextButton(onClick = {
                chosen = entry; chosenSense = null; sentence = step.textEu ?: ""
            }, modifier = Modifier.semantics { contentDescription = "Seleccionar palabra: ${entry.form}" }, enabled = !busy) { Text("Seleccionar: ${entry.form}") } }
            chosen?.let { entry ->
                Text("${entry.form} · ${entry.lemma ?: "sin lema"} · ${entry.category ?: "sin categoría"}")
                entry.senses.forEach { sense -> TextButton(onClick = { chosenSense = sense }, modifier = Modifier.semantics { contentDescription = "Elegir acepción: ${sense.meaningEs}" }, enabled = !busy) {
                    Text("${sense.meaningEs}${if (chosenSense == sense) " ✓" else ""}")
                } }
                chosenSense?.let { sense ->
                    OutlinedTextField(sentence, { if (it.length <= 4096) sentence = it }, Modifier.fillMaxWidth().semantics { contentDescription = "Frase personal de la tarjeta" },
                        label = { Text("Frase personal editable") })
                    Button(onClick = { work {
                        val saved = vocabulary.add(selected, step.id, entry.id, sense.id, sentence)
                        cards = vocabulary.cards(); status = "Tarjeta ${saved.id} guardada. Un duplicado conserva tus ediciones."
                    } }, modifier = Modifier.semantics { contentDescription = "Añadir acepción al vocabulario" }, enabled = !busy) { Text("Añadir acepción al vocabulario") }
                }
            }
        }
        exercise?.let { e ->
            Text(e.promptEs)
            e.criteriaEs.forEach { Text(it) }
            TextButton(onClick = { independent = !independent; attemptId = null; pending = null }, enabled = !busy,
                modifier = Modifier.semantics { contentDescription = "Cambiar uso de ayudas" }) {
                Text(if (independent) "Sin ayudas externas ni consulta del modelo (declarado)" else "Con ayudas / consulta del modelo; pulsa para declarar intento independiente")
            }
            if (e.content.shape is ResponseShape.Ordering) {
                e.tokens.forEach { (id, label) -> TextButton(onClick = { tokenOrder = tokenOrder + id; attemptId = null },
                    modifier = Modifier.semantics { contentDescription = "Ordenar ficha: $id" }, enabled = !busy && id !in tokenOrder) { Text(label) } }
                Text(tokenOrder.joinToString(" ") { e.tokens.getValue(it) })
                TextButton(onClick = { tokenOrder = emptyList(); attemptId = null }, enabled = !busy) { Text("Reordenar") }
            } else parts.forEachIndexed { index, value ->
                OutlinedTextField(value, { new -> if (new.length <= 4096) { parts = parts.toMutableList().also { it[index] = new }; attemptId = null } },
                    Modifier.fillMaxWidth().semantics { contentDescription = "Respuesta ${index + 1} de la lección" }, enabled = !busy, label = { Text(if (parts.size == 1) "Tu respuesta" else "Hueco ${index + 1}") })
            }
            Button(onClick = { work {
                val raw = when (e.content.shape) {
                    is ResponseShape.Ordering -> JsonArray(tokenOrder.map(::JsonPrimitive)).toString()
                    is ResponseShape.Gap -> JsonArray(parts.map(::JsonPrimitive)).toString()
                    ResponseShape.Translation -> parts.single()
                }
                val submission = pending?.takeIf { it.first == raw } ?: (raw to stamp()).also { pending = it }
                val result = journey.submit(selected, step.id, raw, ResponseOrigin.USER, submission.second, if (independent) "b17:independent" else "b17:assisted")
                explanation = content.correctionExplanation(selected, step.exercise!!)
                attemptId = submission.second.entityId; pending = null; recovery = null
                status = when (result.outcome.wire) {
                    "accepted" -> if (explanation != null) "Respuesta respaldada por las fuentes de esta práctica personal." else "Coincide con una respuesta declarada para esta tarea."
                    "rejected" -> if (explanation != null) "Esta alternativa concreta no corresponde al texto o a la regla indicada. Consulta la explicación y vuelve a intentarlo." else "No coincide con el conjunto cerrado revisado de esta tarea. Puedes volver a intentarlo."
                    else -> "Pendiente de revisión; no se considera un error confirmado. Puedes volver a intentarlo."
                }
            } }, modifier = Modifier.semantics { contentDescription = "Enviar respuesta" }, enabled = !busy) { Text("Enviar respuesta") }
            explanation?.let { correction ->
                androidx.compose.foundation.text.selection.SelectionContainer {
                    Column {
                        Text(correction.textEs, Modifier.semantics { contentDescription = "Explicación de la corrección: ${correction.textEs}" })
                        correction.references.forEachIndexed { index, reference ->
                            Text(reference, Modifier.semantics { contentDescription = "Fuente de la corrección ${index + 1}: $reference" })
                        }
                    }
                }
            }
        }
        Button(onClick = { work { if (repeatedStep == null) journey.completeStep(selected, step.id, attemptId, stamp()); refresh(selected) } },
            modifier = Modifier.semantics { contentDescription = "Continuar lección" }, enabled = !busy && (step.exercise == null || attemptId != null)) { Text("Continuar") }
    }
    if (state?.submitted == true) {
        val completion = "Recorrido enviado. Las tareas abiertas siguen pendientes de revisión. No acredita dominio ni nivel A1."
        Text(completion, Modifier.semantics { contentDescription = "Recorrido de la lección: $completion" })
    }
    ErrorObservationPanel(store, content, planRevision) { planRevision++ }
    ReviewPanel(store, content, cards)
    Text("Tarjetas personales (${cards.size})", style = MaterialTheme.typography.titleLarge)
    cards.forEach { card -> Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp)) {
        val admitted = runCatching {
            val current = content.open(PackageRef(card.packageId, card.packageVersion),
                eu.euskera.prototype.evaluation.ContentRef(card.unitId, card.unitVersion))
            require(current.manifestSha256 == card.manifestSha256)
            require(content.vocabulary(current, card.stepId).any { entry ->
                entry.id == card.entryId && entry.form == card.form && entry.senses.any { it.id == card.senseId && it.meaningEs == card.meaningEs }
            })
        }.isSuccess
        val cardText = if (admitted) "Recuerda: ${card.form}" else "Tarjeta guardada: origen no disponible"
        Text(cardText, Modifier.semantics { contentDescription = "Forma de la tarjeta: $cardText" })
        if (admitted) {
            Text("Origen: ${card.packageId} / ${card.stepId}", style = MaterialTheme.typography.labelSmall)
            TextButton(onClick = { revealed = if (revealed == card.id) null else card.id }, modifier = Modifier.semantics { contentDescription = "Revelar u ocultar tarjeta: ${card.form}" }) { Text(if (revealed == card.id) "Ocultar" else "Revelar") }
            if (revealed == card.id) { Text(card.meaningEs, Modifier.semantics { contentDescription = "Acepción de la tarjeta: ${card.meaningEs}" }); Text(card.context) }
        }
        TextButton(onClick = { editing = card.id; sentence = card.sentence; personalNote = card.note }, modifier = Modifier.semantics { contentDescription = "Editar tarjeta: ${card.form}" }) { Text("Editar frase y nota") }
        if (editing == card.id) {
            OutlinedTextField(sentence, { if (it.length <= 4096) sentence = it }, Modifier.fillMaxWidth().semantics { contentDescription = "Frase guardada de la tarjeta" }, label = { Text("Frase") })
            OutlinedTextField(personalNote, { if (it.length <= 4096) personalNote = it }, Modifier.fillMaxWidth(), label = { Text("Nota personal") })
            Button(onClick = { work {
                vocabulary.edit(card.id, sentence, personalNote)
                cards = vocabulary.cards(); editing = null; status = "Texto personal actualizado."
            } }, enabled = !busy) { Text("Guardar edición") }
        }
    } } }
}
}
