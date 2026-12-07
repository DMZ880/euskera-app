package eu.euskera.prototype

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog

/** Closing disposes drafts, transcript and consultation. No background jobs or audio are created. */
@Composable fun GuidedTurnPracticePanel(onClose: () -> Unit) {
    var help by remember { mutableStateOf(TurnHelp.SESSION) }
    var session by remember { mutableStateOf<GuidedTurnPractice?>(null) }
    var draft by remember { mutableStateOf("") }
    val tracker = LocalStudyActivity.current
    fun close() { session = session?.cancel(); draft = ""; onClose() }
    Dialog(onDismissRequest = { close() }) {
        Surface(Modifier.widthIn(max = 760.dp).fillMaxWidth().heightIn(max = 760.dp), shape = MaterialTheme.shapes.large) {
            Column(Modifier.keyboardTraversal().padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(GuidedTurnPractice.TITLE, style = MaterialTheme.typography.titleLarge)
                Text(GuidedTurnPractice.NOTICE, Modifier.semantics { contentDescription = "Modo de práctica por turnos" })
                Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).studyActivity(tracker),
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(GuidedTurnPractice.GOAL, Modifier.semantics { contentDescription = "Objetivo por turnos" })
                    Text(GuidedTurnPractice.CONTEXT, Modifier.semantics { contentDescription = "Contexto por turnos" })
                    Text("Solo texto local en memoria. Al cancelar o cerrar se descartan el borrador y la sesión. No se guarda historial ni se usa micrófono.")
                    val active = session
                    if (active == null) {
                        Text("Cuándo mostrar ayuda (consulta opcional, sin corrección):")
                        TurnHelp.entries.forEach { option ->
                            FocusTextButton(onClick = { help = option; tracker?.signal() },
                                modifier = Modifier.semantics { contentDescription = "Elegir ayuda: ${option.name}" }) {
                                Text("${if (help == option) "✓ " else ""}${option.label}")
                            }
                        }
                        Text("Ayuda elegida: ${help.label}", Modifier.semantics { contentDescription = "Ayuda por turnos" })
                        FocusButton(onClick = { session = GuidedTurnPractice.start(help); tracker?.signal() },
                            modifier = Modifier.semantics { contentDescription = "Empezar sesión por turnos" }) { Text("Empezar · 4 turnos") }
                    } else key(active.sessionId) {
                        Text("Ayuda elegida: ${active.help.label}", Modifier.semantics { contentDescription = "Ayuda por turnos" })
                        Text("Tus respuestas conservan el contexto. Son texto tuyo sin evaluar; no hay respuestas de un interlocutor.")
                        SelectionContainer { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            active.turns.forEachIndexed { index, turn ->
                                Text("${index + 1} · Consigna preescrita: ${turn.prompt.title}")
                                Text(turn.original, Modifier.semantics { contentDescription = "Texto del turno ${index + 1}" })
                            }
                        } }
                        when (active.phase) {
                            TurnPhase.WRITING -> {
                                Text("Turno ${active.turns.size + 1} de 4", Modifier.semantics { contentDescription = "Paso por turnos" })
                                Text("Propuestas preescritas para este paso; elige una. No dependen del significado de tu respuesta.")
                                active.proposals.forEachIndexed { index, proposal ->
                                    FocusTextButton(onClick = { session = session?.choose(index, active.key); tracker?.signal() },
                                        modifier = Modifier.semantics { contentDescription = "Elegir propuesta: $index" }) {
                                        Text("${if (active.choice == index) "✓ " else ""}${proposal.title}")
                                    }
                                }
                                Text("Consigna preescrita: ${active.prompt!!.instruction}", Modifier.semantics { contentDescription = "Consigna por turnos" })
                                OutlinedTextField(draft, { if (it.length <= GuidedTurnPractice.MAX_RESPONSE) draft = it },
                                    Modifier.fillMaxWidth().semantics { contentDescription = "Respuesta abierta por turnos" },
                                    label = { Text("Tus palabras en euskera · máximo 2.000 caracteres") }, minLines = 2)
                                FocusButton(onClick = {
                                    val next = session?.submit(draft, active.key)
                                    if (next != session) { session = next; draft = ""; tracker?.signal() }
                                },
                                    modifier = Modifier.semantics { contentDescription = "Enviar turno" }, enabled = draft.isNotBlank()) { Text("Añadir mi respuesta") }
                            }
                            TurnPhase.REVIEW -> {
                                Text("Turno añadido sin evaluar. Relee tu texto antes de seguir.", Modifier.semantics { contentDescription = "Estado por turnos" })
                                FocusButton(onClick = { session = session?.advance(active.key); tracker?.signal() },
                                    modifier = Modifier.semantics { contentDescription = "Siguiente turno" }) { Text("Siguiente turno") }
                            }
                            TurnPhase.COMPLETED -> Text("Sesión terminada · 4 respuestas propias, sin evaluar. Revisa por tu cuenta si tus textos cumplen el objetivo de presentarte y proponer un encuentro. No acredita dominio ni nivel.",
                                Modifier.semantics { contentDescription = "Estado por turnos" })
                            TurnPhase.CANCELLED -> Unit
                        }
                        if (active.showHelp) key(active.turns.size) {
                            Text(GuidedTurnPractice.HELP_NOTICE, Modifier.semantics { contentDescription = "Ayuda disponible por turnos" })
                            GuidedConsultationPanel()
                        }
                    }
                }
                FocusOutlinedButton(onClick = { close() }, modifier = Modifier.semantics { contentDescription = "Cerrar práctica por turnos" }) {
                    Text(if (session?.phase == TurnPhase.COMPLETED) "Cerrar sesión" else "Cancelar práctica")
                }
            }
        }
    }
}
