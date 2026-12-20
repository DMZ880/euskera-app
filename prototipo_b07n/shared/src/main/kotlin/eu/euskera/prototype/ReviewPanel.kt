package eu.euskera.prototype

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import eu.euskera.prototype.content.*
import eu.euskera.prototype.evaluation.ContentRef
import kotlinx.coroutines.*
import java.time.Instant
import java.time.format.DateTimeFormatter
import java.util.UUID

/** Validation reads and hashes package files. Never perform it during main-thread composition.
 * Loading reveals no source content; actions still renew admission on the IO dispatcher. */
@Composable internal fun rememberCardSourceAvailability(content: ContentRepository, card: VocabularyCard, revision: Any): Boolean? {
    var admitted by remember(content,card,revision) { mutableStateOf<Boolean?>(null) }
    LaunchedEffect(content,card,revision) {
        admitted = withContext(Dispatchers.IO) { hasCurrentCardSource(content,card) }
    }
    return admitted
}

/** Small addition to the existing lesson screen, same controls/theme; no test-only product path. */
@Composable fun ReviewPanel(store: Store, content: ContentRepository, cards: List<VocabularyCard>, startFocus: FocusRequester? = null,
    onSession: (Int) -> Unit = {}) {
    val localStart = remember { FocusRequester() }
    val startRequester = startFocus ?: localStart
    val revealRequester = remember { FocusRequester() }
    val answerRequester = remember { FocusRequester() }
    var requestedFocus by remember { mutableStateOf<FocusRequester?>(null) }
    val progress = remember(store) { SqliteProgressRepository(store) }
    val review = remember(store) { CardReviewService(SqliteVocabularyRepository(store),progress) }
    val device = remember(store) { store.deviceId() }
    var projection by remember { mutableStateOf(ReviewProjection(emptyMap(),emptySet(),emptyList())) }
    var pendingCount by remember { mutableStateOf(0) }
    var limit by remember { mutableStateOf("10") }
    var queue by remember { mutableStateOf<List<VocabularyCard>>(emptyList()) }
    var revealed by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var sourceRevision by remember { mutableStateOf(0) }
    val activeCard = queue.firstOrNull()
    // Cards left in the running session: the concentration header shows it and hides the menus meanwhile.
    LaunchedEffect(queue.size) { onSession(queue.size) }
    DisposableEffect(Unit) { onDispose { onSession(0) } }
    val activeAdmitted = activeCard?.let { rememberCardSourceAvailability(content,it,sourceRevision to revealed) }
    LaunchedEffect(requestedFocus,busy,activeCard?.id,revealed,activeAdmitted) {
        if(!busy && (activeCard==null || activeAdmitted!=null)) requestedFocus?.let { requested ->
            // Wait for the newly revealed/queued control to be attached in the next layout frame.
            // IO may publish queue and focus state before that control has entered the focus tree.
            val target = if((requested==revealRequester && (queue.isEmpty() || activeAdmitted!=true)) ||
                (requested==answerRequester && (!revealed || queue.isEmpty() || activeAdmitted!=true))) startRequester else requested
            withFrameNanos { }
            target.requestFocus(); requestedFocus=null
        }
    }
    var message by remember { mutableStateOf("Intenta recordar antes de revelar. FSRS programa memoria de tarjetas; no mide dominio lingüístico.") }
    var retry by remember { mutableStateOf<Pair<String,EventStamp>?>(null) }
    val scope = rememberCoroutineScope()
    val tracker = LocalStudyActivity.current
    fun stamp(key: String): EventStamp = retry?.takeIf { it.first == key }?.second ?: run {
        val now = Instant.now().toString()
        EventStamp(uuid(),uuid(),device,(progress.events().maxOfOrNull { it.logicalTime } ?: -1)+1,now,now)
            .also { retry = key to it }
    }
    fun refresh() { projection = review.projection(); pendingCount = review.session(Instant.now(),1).pending }
    fun work(action: () -> Unit) {
        if(busy) return
        tracker?.signal()
        busy = true
        scope.launch {
            try { withContext(Dispatchers.IO) { action(); refresh() } }
            catch (e: Exception) { message = "No se pudo confirmar la operación: operación no disponible. Puedes reintentar con la misma valoración." }
            finally { busy = false; sourceRevision++ }
        }
    }
    LaunchedEffect(cards) {
        queue=queue.filter { c -> cards.any { it.id==c.id } }
        try { withContext(Dispatchers.IO) { refresh() }; sourceRevision++ }
        catch(e: CancellationException) { throw e }
        catch(_: Exception) { message="No se pudo actualizar el repaso. Vuelve a abrir la sesión." }
    }
    Text("Repaso espaciado",style = MaterialTheme.typography.titleLarge)
    Text(message,Modifier.announced().semantics { contentDescription = "Estado del repaso: $message" })
    Text("Pendientes: $pendingCount. Zona del calendario: ${ReviewConfiguration.zone}",
        Modifier.semantics { contentDescription = "Carga de repaso: $pendingCount" })
    OutlinedTextField(limit,{ if (it.length <= 3 && it.all(Char::isDigit)) limit = it },
        Modifier.semantics { contentDescription = "Límite de tarjetas por sesión" },label = { Text("Máximo por sesión (1–100)") },enabled = !busy)
    FocusButton(onClick = { work {
        queue = review.session(Instant.now(),limit.toInt()) { hasCurrentCardSource(content,it) }.cards
        revealed = false; retry = null
        message = if (queue.isEmpty()) "No hay tarjetas disponibles para esta sesión. El resto de pendientes se conserva." else "Recuerda antes de revelar."
        requestedFocus = if(queue.isEmpty()) startRequester else revealRequester
    } },Modifier.focusRequester(startRequester).semantics { contentDescription = "Iniciar repaso" },enabled = !busy && (limit.toIntOrNull() ?: 0) in 1..100) { Text("Iniciar repaso") }
    FocusTextButton(onClick = { work { } },enabled = !busy) { Text("Actualizar pendientes") }
    queue.firstOrNull()?.let { card ->
        val admitted = activeAdmitted
        if (admitted == null) Text("Comprobando el origen de la tarjeta…")
        else if (!admitted) Text("Origen no disponible: no se muestra ni se valora la tarjeta.")
        else Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp)) {
            Text("Recuerda: ${card.form}",Modifier.semantics { contentDescription = "Pregunta de repaso: ${card.form}" })
            FocusButton(onClick = { revealed = true; requestedFocus=answerRequester },Modifier.focusRequester(revealRequester).semantics { contentDescription = "Revelar respuesta de repaso" },enabled = !busy && !revealed) { Text("Revelar respuesta") }
            if (revealed) {
                Text(card.meaningEs,Modifier.focusRequester(answerRequester).reading().announced()); Text(card.context,Modifier.reading()); Text(card.sentence,Modifier.reading())
                listOf("Otra vez (olvido)","Difícil","Bien","Fácil").forEachIndexed { index,label ->
                    FocusTextButton(onClick = { work {
                        require(hasCurrentCardSource(content,card)) { "REVIEW_SOURCE_UNAVAILABLE" }
                        review.rate(card.id,index+1,stamp("${card.id}:grade:$index"))
                        refresh()
                        val due = requireNotNull(projection.cards[card.id]?.memory?.due)
                        message = "Valoración guardada. Próximo repaso: $due (${ReviewConfiguration.zone})."
                        retry = null; queue = queue.drop(1); revealed = false
                        requestedFocus = if(queue.isEmpty()) startRequester else revealRequester
                    } },Modifier.semantics { contentDescription = "Valorar repaso: ${index+1}"; stateDescription=label },enabled = !busy) { Text(label) }
                }
            }
            FocusTextButton(onClick = { work {
                val s = stamp("${card.id}:postpone")
                review.policy(card.id,"postpone",ReviewCalendar.nextDayStart(Instant.parse(s.occurredAt)),s)
                retry = null; queue = queue.drop(1); revealed = false; message = "Aplazada al próximo día; sin valoración de recuerdo."
                requestedFocus = if(queue.isEmpty()) startRequester else revealRequester
            } },Modifier.semantics { contentDescription = "Aplazar repaso al próximo día" },enabled = !busy) { Text("Aplazar al próximo día") }
        } }
    }
    if (projection.issues.isNotEmpty()) Text("Hay ${projection.issues.size} eventos de repaso incompatibles. Sus tarjetas quedan pendientes de revisión técnica.")
    cards.forEach { card ->
        val s = projection.cards[card.id] ?: CardSchedule()
        val due = s.due?.let { DateTimeFormatter.ISO_OFFSET_DATE_TIME.format(it.atZone(ReviewCalendar.zone))+" / UTC $it" } ?: "pendiente de primer repaso"
        val admitted = rememberCardSourceAvailability(content,card,sourceRevision)
        val sourceLabel = when(admitted) { true -> card.form; false -> "Origen no disponible"; null -> "Comprobando origen" }
        Text("$sourceLabel: ${if (s.paused) "pausada; " else ""}$due",
            Modifier.semantics { contentDescription = "Próxima fecha de tarjeta: ${card.id}: $due; pausada=${s.paused}" })
        FocusTextButton(onClick = { work {
            val op = if (s.paused) "resume" else "pause"
            review.policy(card.id,op,null,stamp("${card.id}:$op")); retry = null
            queue = queue.filterNot { it.id == card.id }; revealed = false
            message = if (s.paused) "Repaso reanudado; historial conservado." else "Tarjeta pausada; historial conservado."
        } },enabled = !busy) { Text(if (s.paused) "Reanudar repaso" else "Pausar repaso") }
    }
}
