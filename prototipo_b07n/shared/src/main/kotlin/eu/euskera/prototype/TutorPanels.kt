package eu.euskera.prototype

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import eu.euskera.prototype.content.ContentRepository
import eu.euskera.prototype.content.Lesson
import eu.euskera.prototype.content.LessonStep

/** Supplied by the Windows host; every other platform keeps the "not available" tutor. */
val LocalTutor = staticCompositionLocalOf<TutorService> { UnavailableTutor }

@Composable fun rememberTutorController(): TutorController {
    val service = LocalTutor.current
    val scope = rememberCoroutineScope()
    val controller = remember(service) { TutorController(service, scope) }
    LaunchedEffect(controller) { controller.refresh() }
    DisposableEffect(controller) { onDispose { controller.clear() } }
    return controller
}

/** Runtime status line with the "Iniciar tutor" action. Nothing here blocks studying. */
@Composable fun TutorRuntimeStatus(controller: TutorController) {
    val availability by controller.availability.collectAsState()
    val view by controller.view.collectAsState()
    val loading = availability == TutorAvailability.Loading || view.phase == TutorPhase.LOADING_MODEL
    when (val a = availability) {
        null -> Text("Comprobando el tutor local…")
        TutorAvailability.Ready -> Text("Tutor local listo · funciona en este PC, sin conexión.", Modifier.semantics { contentDescription = "Estado del tutor: listo" })
        TutorAvailability.Loading -> Unit
        TutorAvailability.Stopped -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FocusOutlinedButton(onClick = { controller.startRuntime() }, enabled = !loading,
                modifier = Modifier.semantics { contentDescription = "Iniciar tutor local" }) { Text("Iniciar tutor") }
            Text("El tutor está apagado. Tarda unos segundos en cargar.", Modifier.padding(top = 10.dp))
        }
        is TutorAvailability.Unavailable -> Text(a.reason, Modifier.semantics { contentDescription = "Estado del tutor: no disponible" })
    }
    if (loading) {
        Text("Cargando el modelo del tutor… (unos 15 s)", Modifier.announced().semantics { contentDescription = "Estado del tutor: cargando" })
        LinearProgressIndicator(Modifier.fillMaxWidth())
    }
}

/** Generated text with its label, sources, cancel button and state. Shown for one mode or all. */
@Composable fun TutorOutput(controller: TutorController, modes: Set<TutorMode>) {
    val view by controller.view.collectAsState()
    if (view.mode !in modes || view.phase == TutorPhase.IDLE) {
        if (view.phase == TutorPhase.ERROR && view.mode == null && modes.size > 1) Text(view.message, Modifier.announced())
        return
    }
    Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = MaterialTheme.shapes.small, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(TutorPrompts.AI_LABEL, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.semantics { contentDescription = "Aviso: ${TutorPrompts.AI_LABEL}" })
            val checked = view.grounding?.quotes.orEmpty()
            if (view.phase == TutorPhase.DONE && checked.isNotEmpty()) {
                Text("Lo que dice el curso (cita comprobada en el material):", style = MaterialTheme.typography.labelMedium)
                SelectionContainer { Column { checked.forEach { Text("«$it»", Modifier.semantics { contentDescription = "Cita comprobada: $it" }) } } }
                Text("Explicación de la IA (no comprobada; puede añadir cosas que el curso no dice):", style = MaterialTheme.typography.labelMedium)
            }
            if (view.text.isNotEmpty() && !(view.mode == TutorMode.CONVERSE && view.phase == TutorPhase.DONE)) SelectionContainer {
                Text(view.text, Modifier.reading().semantics { contentDescription = "Respuesta del tutor: ${view.text}" })
            }
            val state = when (view.phase) {
                TutorPhase.GENERATING -> if (view.text.isEmpty()) "Pensando…" else "Escribiendo…"
                TutorPhase.DONE -> "Terminado" + (view.latency?.let { " · $it" } ?: "")
                TutorPhase.CANCELLED, TutorPhase.ERROR, TutorPhase.LOADING_MODEL -> view.message
                TutorPhase.IDLE -> ""
            }
            Text(state, Modifier.announced().semantics { contentDescription = "Estado de la respuesta del tutor: $state" },
                style = MaterialTheme.typography.bodySmall)
            view.warning?.let { Text(it, Modifier.semantics { contentDescription = "Aviso del tutor: $it" }, color = MaterialTheme.colorScheme.error) }
            view.grounding?.takeIf { it.grounded && view.phase == TutorPhase.DONE }?.let { g ->
                if (g.abstained) Text("El tutor indica que el curso no cubre esta duda.", style = MaterialTheme.typography.bodySmall)
            }
            if (view.phase == TutorPhase.GENERATING) {
                LinearProgressIndicator(Modifier.fillMaxWidth())
                FocusOutlinedButton(onClick = { controller.cancel() }, modifier = Modifier.semantics { contentDescription = "Cancelar respuesta del tutor" }) { Text("Cancelar") }
            }
            if (view.sources.isNotEmpty()) {
                Text("Material del curso entregado al tutor:", style = MaterialTheme.typography.labelMedium)
                SelectionContainer { Column { view.sources.forEach { Text(it, style = MaterialTheme.typography.bodySmall) } } }
            } else if (view.mode == TutorMode.CONVERSE) Text("Conversación libre: no usa material del curso. No se guarda.", style = MaterialTheme.typography.bodySmall)
        }
    }
}

/** "Pregúntale al tutor" and "Practicar conversación" inside a lesson. Memory only, nothing is stored. */
@Composable fun TutorLessonCard(controller: TutorController, content: ContentRepository, lesson: Lesson, step: LessonStep?, attempt: TutorAttempt?) {
    val availability by controller.availability.collectAsState()
    val view by controller.view.collectAsState()
    val ready = availability == TutorAvailability.Ready
    val generating = view.phase == TutorPhase.GENERATING
    var question by remember(lesson) { mutableStateOf("") }
    var conversation by remember(lesson) { mutableStateOf(false) }
    StudyCard {
        Text("Tutor local (IA)", style = MaterialTheme.typography.titleLarge)
        Text("Explica solo con el material de esta lección y dice cuándo no tiene base. No corrige ni guarda nada: lo que escribas aquí se descarta al salir.",
            style = MaterialTheme.typography.bodySmall)
        TutorRuntimeStatus(controller)
        OutlinedTextField(question, { if (it.length <= 600) question = it }, Modifier.fillMaxWidth().semantics { contentDescription = "Pregunta para el tutor" },
            label = { Text("Pregúntale al tutor sobre esta lección") }, enabled = ready, minLines = 1)
        FocusButton(onClick = {
            val context = TutorContextBuilder.build(content, lesson, step, attempt, question)
            controller.run(TutorMode.ASK, TutorPrompts.ask(context, question), context.sources, grounding = context)
        }, enabled = ready && !generating && question.isNotBlank(), modifier = Modifier.semantics { contentDescription = "Preguntar al tutor" }) { Text("Preguntar") }
        TutorOutput(controller, setOf(TutorMode.ASK))
        HorizontalDivider()
        FocusTextButton(onClick = { conversation = !conversation; if (!conversation) controller.clear() },
            modifier = Modifier.semantics { contentDescription = "Practicar conversación con el tutor" }) {
            Text(if (conversation) "Cerrar conversación" else "Practicar conversación")
        }
        if (conversation) TutorConversation(controller, ready, content, lesson, step)
    }
}

@Composable private fun TutorConversation(controller: TutorController, ready: Boolean, content: ContentRepository, lesson: Lesson, step: LessonStep?) {
    val view by controller.view.collectAsState()
    var history by remember { mutableStateOf<List<ChatMessage>>(emptyList()) }
    var draft by remember { mutableStateOf("") }
    val generating = view.phase == TutorPhase.GENERATING
    Text("Escribe en euskera. El tutor responde solo en euskera, con frases cortas de nivel A1–A2. Pulsa «Corrígeme» para revisar tu último mensaje.",
        style = MaterialTheme.typography.bodySmall)
    SelectionContainer { Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        history.forEach { m -> Text((if (m.role == ChatRole.USER) "Tú: " else "Tutor (IA): ") + m.content) }
    } }
    OutlinedTextField(draft, { if (it.length <= 600) draft = it }, Modifier.fillMaxWidth().semantics { contentDescription = "Mensaje para la conversación" },
        label = { Text("Tu mensaje en euskera") }, enabled = ready)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FocusButton(onClick = {
            val next = history + ChatMessage(ChatRole.USER, draft.trim())
            history = next; draft = ""
            controller.run(TutorMode.CONVERSE, TutorPrompts.converse(next), retryIfSpanish = { TutorPrompts.converse(next, it) }) { reply ->
                history = next + ChatMessage(ChatRole.ASSISTANT, reply)
            }
        }, enabled = ready && !generating && draft.isNotBlank(), modifier = Modifier.semantics { contentDescription = "Enviar mensaje" }) { Text("Enviar") }
        val last = history.lastOrNull { it.role == ChatRole.USER }
        FocusOutlinedButton(onClick = {
            val sentence = last!!.content
            val context = TutorContextBuilder.build(content, lesson, step, null, sentence)
            controller.run(TutorMode.CORRECT, TutorPrompts.correct(sentence, context), context.sources)
        }, enabled = ready && !generating && last != null, modifier = Modifier.semantics { contentDescription = "Corregir mi último mensaje" }) { Text("Corrígeme") }
        FocusTextButton(onClick = { controller.clear(); history = emptyList(); draft = "" }, enabled = history.isNotEmpty()) { Text("Empezar de nuevo") }
    }
    TutorOutput(controller, setOf(TutorMode.CONVERSE, TutorMode.CORRECT))
}
