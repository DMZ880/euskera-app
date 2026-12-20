package eu.euskera.prototype

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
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
assessmentRevision: Int = 0, destination: StudyDestination = StudyDestination.LEARN,
onNavigate: (StudyDestination) -> Unit = {}, onTurnPracticeOpen: () -> Unit = {},
onLesson: (Lesson?) -> Unit = {}, onFocus: (FocusBar?) -> Unit = {}, onReviewFocus: (FocusBar?) -> Unit = {},
onAudio: (Lesson, eu.euskera.prototype.evaluation.ContentRef) -> Unit = { _, _ -> }) {
    val tracker = LocalStudyActivity.current
    val sound = LocalStudySounds.current
    val uriHandler = LocalUriHandler.current
    var sourceOpening by remember { mutableStateOf("") }
    val progress = remember(store) { SqliteProgressRepository(store) }
    val journey = remember(content, progress) { LessonJourney(content, progress) }
    val vocabulary = remember(store, content) { VocabularyService(content, SqliteVocabularyRepository(store)) }
    var cards by remember { mutableStateOf(vocabulary.cards()) }
    var entries by remember { mutableStateOf<List<VocabularyEntry>>(emptyList()) }
    var vocabularyStep by remember { mutableStateOf("") }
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
    var status by remember { mutableStateOf("Cargando tus lecciones…") }
    var catalogLoading by remember { mutableStateOf(true) }
    var showSources by remember { mutableStateOf(false) }
    var showTools by remember { mutableStateOf(false) }
    var showReference by remember { mutableStateOf(false) }
    var showVisited by remember { mutableStateOf(false) }
    var explanation by remember { mutableStateOf<CorrectionExplanation?>(null) }
    var busy by remember { mutableStateOf(false) }
    var planRevision by remember { mutableStateOf(0) }
    var units by remember { mutableStateOf<List<UnitSummary>>(emptyList()) }
    // A shelf read that failed three times: say so and offer a retry instead of an endless progress bar.
    var unitsFailed by remember { mutableStateOf(false) }
    var unitsAttempt by remember { mutableIntStateOf(0) }
    val coverCache = remember(content) { UnitCoverCache() }
    val review = remember(store, progress) { CardReviewService(SqliteVocabularyRepository(store), progress) }
    var dueCards by remember { mutableStateOf<ReviewSession?>(null) }
    var independent by remember { mutableStateOf(false) }
    var repeatedStep by remember { mutableStateOf<LessonStep?>(null) }
    val turnOpener = remember { FocusRequester() }
    var returnTurn by remember { mutableStateOf(false) }
    LaunchedEffect(returnTurn) { if(returnTurn) { turnOpener.requestFocus(); returnTurn=false } }
    var turnPracticeOpen by remember { mutableStateOf(false) }
    // Optional local AI tutor: memory only, never stored as attempt, evaluation or confirmed error.
    val tutor = rememberTutorController()
    val speech = LocalSpeech.current
    val tutorAvailability by tutor.availability.collectAsState()
    val tutorView by tutor.view.collectAsState()
    var tutorAttempt by remember { mutableStateOf<TutorAttempt?>(null) }
    var comparing by remember { mutableStateOf(false) }
    var reportNotice by remember { mutableStateOf("") }
    var vocabularyNotice by remember { mutableStateOf("") }
    // Study-time measurement is opt-in: the learner starts it from the unit band; leaving for Progreso and the like pauses it.
    var measuring by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val correctionFocus = remember { FocusRequester() }
    val stepFocus = remember { FocusRequester() }
    val cardsHeadingFocus = remember { FocusRequester() }
    var focusCorrection by remember { mutableStateOf(false) }
    var focusStep by remember { mutableStateOf(false) }
    var focusCards by remember { mutableStateOf(false) }
    val reviewStartFocus = remember { FocusRequester() }
    var focusReview by remember { mutableStateOf(false) }
    LaunchedEffect(focusCorrection,busy,destination,lesson,explanation) {
        if(focusCorrection && !busy && destination==StudyDestination.LEARN && lesson!=null && explanation!=null) {
            withFrameNanos { }
            if(focusCorrection && !busy && destination==StudyDestination.LEARN && lesson!=null && explanation!=null) {
                correctionFocus.requestFocus(); focusCorrection=false
            }
        }
    }
    LaunchedEffect(focusStep,busy,destination,lesson,state?.nextStep?.id,repeatedStep?.id) {
        if(focusStep && !busy && destination==StudyDestination.LEARN && lesson!=null) {
            withFrameNanos { }
            if(focusStep && !busy && destination==StudyDestination.LEARN && lesson!=null) { stepFocus.requestFocus(); focusStep=false }
        }
    }
    LaunchedEffect(focusCards,busy,destination) {
        if(focusCards && !busy && destination==StudyDestination.REVIEW) {
            withFrameNanos { }
            if(focusCards && !busy && destination==StudyDestination.REVIEW) { cardsHeadingFocus.requestFocus(); focusCards=false }
        }
    }
    LaunchedEffect(focusReview,busy,destination,lesson) {
        if(focusReview && !busy && destination==StudyDestination.LEARN && lesson!=null) {
            withFrameNanos { }
            if(focusReview && !busy && destination==StudyDestination.LEARN && lesson!=null) { reviewStartFocus.requestFocus(); focusReview=false }
        }
    }
    // Installation-local producer identity; no hardware identifier or network service.
    val device = remember(store) { store.deviceId() }
    fun stamp(): EventStamp {
        val now = Instant.now().toString()
        return EventStamp(uuid(), uuid(), device, (progress.events().maxOfOrNull { it.logicalTime } ?: -1) + 1, now, now)
    }
    fun work(action: () -> Unit) {
        if(busy) return
        tracker?.signal()
        busy = true
        scope.launch {
            try { withContext(Dispatchers.IO) { action() } }
            catch (e: Exception) {
                recovery = pending?.first ?: recovery
                lesson = null; state = null; exercise = null; lessons = emptyList()
                status = "No se completó la operación. La respuesta se conserva en esta sesión; vuelve a cargar la lección. operación no disponible"
            }
            finally { busy = false; planRevision++ }
        }
    }
    fun refresh(selected: Lesson, repeat: LessonStep? = null) {
        sourceOpening = ""
        explanation = null; focusCorrection=false; focusReview=false
        tutorAttempt = null; tutor.clear(); comparing = false; reportNotice = ""; vocabularyNotice = ""
        val current = journey.state(selected)
        state = current
        focusStep = current.nextStep != null || repeat != null
        repeatedStep = repeat
        independent = false
        val activeStep = repeat ?: current.nextStep
        audioRefs = content.audio(selected)
        exercise = activeStep?.exercise?.let { content.exercise(selected, it) }
        // Keep the reading's declared vocabulary available after the correction, with its real source.
        val source = activeStep?.takeIf { vocabulary.choices(selected,it.id).isNotEmpty() }
        ?: selected.steps.takeWhile { it != activeStep }.lastOrNull { vocabulary.choices(selected,it.id).isNotEmpty() }
        vocabularyStep = source?.id ?: ""
        entries = source?.let { vocabulary.choices(selected,it.id) } ?: emptyList()
        chosen = null; chosenSense = null; sentence = ""
        parts = List((exercise?.content?.shape as? ResponseShape.Gap)?.slotIds?.size ?: 1) { "" }
        tokenOrder = emptyList(); attemptId = null; pending = null
    }
    // The open lesson drives «Escuchar y repetir» and the concentration header.
    LaunchedEffect(lesson) { onLesson(lesson) }
    run {
        val l = lesson; val st = state
        val current = repeatedStep ?: st?.nextStep
        val bar = if (l == null) null else FocusBar(l.titleEs.substringBefore(" · "),
            (l.steps.indexOf(current).takeIf { it >= 0 } ?: (l.steps.size - 1)) + 1, l.steps.size,
            st?.completedStepIds.orEmpty().size, StudyPalette.toneFor(lessons.indexOf(l).coerceAtLeast(0)).accent)
        LaunchedEffect(bar) { onFocus(bar) }
    }
    LaunchedEffect(content) {
        try {
            lessons = withContext(Dispatchers.IO) { content.lessons().sortedBy { listOf("A1","A2","B1","B2","C1","C2").indexOf(content.level(it)).let { rank -> if(rank<0) 99 else rank } } }
            status = if(lessons.isEmpty()) "Esta copia no incluye lecciones." else ""
        } catch (_: Exception) { status = "No se pudo cargar el catálogo. Vuelve a intentarlo con Actualizar lecciones." }
        finally { catalogLoading=false }
    }
    LaunchedEffect(lessons, planRevision, destination, lesson, unitsAttempt) {
        // Only while the shelf is on screen: with a lesson open this would compete with the study-time heartbeat for the store.
        if(destination==StudyDestination.TODAY || (destination==StudyDestination.LEARN && lesson==null)) {
            val read = readStudyData { unitSummaries(lessons, content, journey, coverCache) }
            if (read != null) units = read
            unitsFailed = read == null
            if(destination==StudyDestination.TODAY) dueCards = readStudyData { review.session(Instant.now(), 3) { hasCurrentCardSource(content, it) } }
        }
    }
    fun open(unit: UnitSummary) = work {
        refresh(unit.lesson); lesson=unit.lesson; showSources=false; showTools=false; showReference=false
        onNavigate(StudyDestination.LEARN)
    }
    LaunchedEffect(destination) {
        if(destination in setOf(StudyDestination.PROGRESS,StudyDestination.SETTINGS,StudyDestination.AUDIO,StudyDestination.MATERIALS)) { tracker?.pause(); measuring=false }
    }
    ProgressPanel(store, content, assessment, planRevision + assessmentRevision, { planRevision++ },
    showDashboard=destination==StudyDestination.PROGRESS) { available -> work {
            refresh(available, if (journey.state(available).submitted) available.steps.firstOrNull { it.exercise != null } else null)
            lesson = available; onNavigate(StudyDestination.LEARN)
    } }
    if(destination==StudyDestination.PLAN) {
        StudyHeading("Mi plan", "Qué practicar ahora y por qué se recomienda.")
        StudyCard {
            PlanPanel(store, content, planRevision + assessmentRevision, busy, assessment) { available -> work {
                    refresh(available, if(journey.state(available).submitted) available.steps.firstOrNull { it.exercise!=null } else null)
                    lesson=available; onNavigate(StudyDestination.LEARN)
            } }
        }
    }
    Column(Modifier.studyActivity(tracker), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if(destination==StudyDestination.TODAY) {
            val next = nextUnit(units)
            val shelfLoading = catalogLoading || (lessons.isNotEmpty() && units.isEmpty() && !unitsFailed)
            if(shelfLoading) LinearProgressIndicator(Modifier.fillMaxWidth().semantics { contentDescription = "Cargando tus unidades" })
            if(unitsFailed && units.isEmpty()) UnitsReadFailed { unitsAttempt++ }
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val side = maxWidth >= 860.dp
                @Composable fun hero(m: Modifier) = Box(m) {
                    if(next!=null) TodayHero(next, !busy) { open(next) }
                    else if(units.isNotEmpty()) StudyCard { Text("Has recorrido todas las unidades", style=MaterialTheme.typography.headlineSmall)
                        Text("Puedes repasar tus tarjetas o volver a cualquier unidad.") }
                    else if(!shelfLoading) Text(status, Modifier.announced())
                }
                @Composable fun reviewCard(m: Modifier) = Box(m) {
                    ReviewSummary(dueCards?.pending ?: 0, dueCards?.cards.orEmpty(), cards.size) { onNavigate(StudyDestination.REVIEW) }
                }
                if(side) Row(horizontalArrangement=Arrangement.spacedBy(20.dp)) { hero(Modifier.weight(2f)); reviewCard(Modifier.weight(1f)) }
                else Column(verticalArrangement=Arrangement.spacedBy(16.dp)) { hero(Modifier.fillMaxWidth()); reviewCard(Modifier.fillMaxWidth()) }
            }
            Spacer(Modifier.height(16.dp))
            if(units.isNotEmpty()) UnitShelf(units, next, !busy, "Tus ${units.size} unidades") { open(it) }
        }
        if(destination==StudyDestination.LEARN) {
            if(lesson==null) {
                if(catalogLoading || (lessons.isNotEmpty() && units.isEmpty() && !unitsFailed)) LinearProgressIndicator(Modifier.fillMaxWidth())
                if(unitsFailed && units.isEmpty()) UnitsReadFailed { unitsAttempt++ }
                if(units.isNotEmpty()) UnitShelf(units, nextUnit(units), !busy, "Unidades") { open(it) }
                if(status.isNotEmpty()) Text(status, Modifier.announced().semantics { contentDescription = "Estado de la lección: $status" },
                    style=MaterialTheme.typography.bodySmall, color=MaterialTheme.colorScheme.onSurfaceVariant)
                FocusTextButton(onClick = { work { lessons=content.lessons().sortedBy { listOf("A1","A2","B1","B2","C1","C2").indexOf(content.level(it)).let { rank -> if(rank<0) 99 else rank } }; status=if(lessons.isEmpty()) "No hay lecciones aprobadas disponibles." else "" } },
                modifier=Modifier.semantics { contentDescription="Actualizar lecciones" },enabled=!busy) { Text("Actualizar lecciones", style=MaterialTheme.typography.bodySmall) }
            }
            recovery?.let { raw -> OutlinedTextField(raw, {}, Modifier.fillMaxWidth(), readOnly = true, label = { Text("Respuesta sin confirmar; puedes copiarla") }) }
            val selected = lesson
            val step = repeatedStep ?: state?.nextStep
            val tone = StudyPalette.toneFor(lessons.indexOf(selected).coerceAtLeast(0))
            selected?.let { l ->
                // Unit band: number, title and the few things you can do around the step, as chips on the unit colour.
                Surface(color=tone.background, contentColor=tone.ink, shape=MaterialTheme.shapes.large, modifier=Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(horizontal=28.dp, vertical=22.dp), verticalArrangement=Arrangement.spacedBy(16.dp)) {
                        Row(verticalAlignment=androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement=Arrangement.spacedBy(18.dp)) {
                            lessons.indexOf(l).takeIf { it>=0 }?.let { index ->
                                Text((index+1).toString().padStart(2,'0'), Modifier.clearAndSetSemantics { }, color=tone.accent, fontFamily=StudyPoster,
                                    fontWeight=FontWeight.Bold, style=MaterialTheme.typography.displaySmall)
                            }
                            Text(l.titleEs.substringBefore(" · "), Modifier.weight(1f).semantics { heading() }, style=MaterialTheme.typography.headlineMedium)
                        }
                        FlowRow(horizontalArrangement=Arrangement.spacedBy(8.dp), verticalArrangement=Arrangement.spacedBy(8.dp)) {
                            LessonChip("← Unidades", { focusStep=false; focusCorrection=false; focusReview=false; lesson=null; showSources=false; showTools=false },
                                Modifier.semantics { contentDescription="Volver a lecciones" }, enabled=!busy, onTone=tone)
                            LessonChip("Explicación y modelo", { showReference=!showReference }, Modifier.semantics { contentDescription="Consultar explicación inicial" },
                                selected=showReference, onTone=tone)
                            LessonChip("Repetir un ejercicio", { showVisited=!showVisited }, Modifier.semantics { contentDescription="Mostrar ejercicios anteriores" },
                                enabled=!busy && l.steps.any { it.exercise!=null && it.id in state?.completedStepIds.orEmpty() }, selected=showVisited, onTone=tone)
                            audioRefs.forEach { media -> LessonChip("Audio: ${media.id}", { onAudio(l, media) }, enabled=!busy, onTone=tone) }
                            LessonChip(if(measuring) "● Midiendo el tiempo" else "Medir el tiempo", {
                                if (measuring) tracker?.pause() else tracker?.start(); measuring = !measuring
                            }, Modifier.semantics { contentDescription = "Medición de estudio" }, selected=measuring, onTone=tone)
                        }
                    }
                }
                if(showReference) Surface(color=MaterialTheme.colorScheme.surfaceVariant, shape=MaterialTheme.shapes.medium, modifier=Modifier.fillMaxWidth()) {
                    SelectionContainer { Column(Modifier.padding(20.dp), verticalArrangement=Arrangement.spacedBy(14.dp)) {
                        l.steps.filter { it.phase==LessonPhase.INPUT }.forEach { input ->
                            Text(input.textEs, style=MaterialTheme.typography.bodyMedium, color=MaterialTheme.colorScheme.onSurfaceVariant)
                            input.textEu?.let { Row(verticalAlignment=androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                                Text(it, Modifier.weight(1f), style=MaterialTheme.typography.titleMedium); SpeakButton(speech, it, "el texto en euskera") } }
                        }
                    } }
                }
                if(showVisited) FlowRow(horizontalArrangement=Arrangement.spacedBy(8.dp), verticalArrangement=Arrangement.spacedBy(8.dp)) {
                    l.steps.filter { it.exercise != null && it.id in state?.completedStepIds.orEmpty() }.forEach { visited ->
                        FocusTextButton(onClick = { work { refresh(l, visited) } }, enabled = !busy) { Text("Repetir: ${visited.textEs}") }
                    }
                }
            }
            if (selected != null && step != null) {
                Surface(color=MaterialTheme.colorScheme.surface, shape=MaterialTheme.shapes.medium, modifier=Modifier.fillMaxWidth(),
                    border=androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                Column(Modifier.padding(horizontal=28.dp, vertical=24.dp), verticalArrangement=Arrangement.spacedBy(16.dp)) {
                    val phaseLabel = when(step.phase) { LessonPhase.SITUATION -> "Para empezar"; LessonPhase.INPUT -> "Lee con calma"; LessonPhase.PRACTICE -> "Ahora, practica"; LessonPhase.PRODUCTION -> "Con tus palabras"; LessonPhase.REVIEW -> "Ponlo en práctica" }
                    PhaseTag(phaseLabel, tone)
                    SelectionContainer {
                        Text(step.textEs, Modifier.focusRequester(stepFocus).reading().semantics { contentDescription = "Paso actual de la lección: ${step.textEs}" },
                            style=MaterialTheme.typography.bodyLarge, color=if(step.textEu!=null) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface)
                    }
                    step.textEu?.let { eu -> Row(verticalAlignment=androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement=Arrangement.spacedBy(14.dp)) {
                        SelectionContainer(Modifier.weight(1f)) { Text(eu, Modifier.reading(), style=MaterialTheme.typography.headlineSmall) }
                        SpeakButton(speech, eu, "el texto en euskera de este paso")
                    } }
                    exercise?.let { e ->
                        HorizontalDivider(color=MaterialTheme.colorScheme.outlineVariant)
                        // The rubric criteria are the same notice in every task (personal practice, unforeseen answers stay pending);
                        // the first-run screen and «Fuentes y alcance» already say it, so they are not repeated in each step.
                        SelectionContainer { ReadingText(e.promptEs) }
                        if (e.content.shape is ResponseShape.Ordering) {
                            FlowRow(horizontalArrangement=Arrangement.spacedBy(8.dp), verticalArrangement=Arrangement.spacedBy(8.dp)) { e.tokens.forEach { (id, label) ->
                                LessonChip(label, { tokenOrder = tokenOrder + id; attemptId = null }, Modifier.semantics { contentDescription = "Ordenar ficha: $id" },
                                    enabled = !busy && id !in tokenOrder) } }
                            Surface(color=MaterialTheme.colorScheme.surfaceVariant, shape=MaterialTheme.shapes.small, modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)) {
                                Row(Modifier.padding(horizontal=14.dp, vertical=10.dp), verticalAlignment=androidx.compose.ui.Alignment.CenterVertically) {
                                    Text(tokenOrder.joinToString(" ") { e.tokens.getValue(it) }, Modifier.weight(1f), style=MaterialTheme.typography.titleMedium)
                                    if(tokenOrder.isNotEmpty()) FocusTextButton(onClick = { tokenOrder = emptyList(); attemptId = null }, enabled = !busy) { Text("Reordenar") }
                                }
                            }
                        } else parts.forEachIndexed { index, value ->
                            OutlinedTextField(value, { new -> if (new.length <= 4096) { parts = parts.toMutableList().also { it[index] = new }; attemptId = null } },
                            Modifier.fillMaxWidth().semantics { contentDescription = "Respuesta ${index + 1} de la lección" }, enabled = !busy, label = { Text(if (parts.size == 1) "Tu respuesta" else "Hueco ${index + 1}") }, minLines=1)
                        }
                        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.SpaceBetween, verticalArrangement=Arrangement.spacedBy(8.dp),
                            itemVerticalAlignment=androidx.compose.ui.Alignment.CenterVertically) {
                        FocusButton(onClick = { work {
                                val raw = when (e.content.shape) {
                                    is ResponseShape.Ordering -> JsonArray(tokenOrder.map(::JsonPrimitive)).toString()
                                    is ResponseShape.Gap -> JsonArray(parts.map(::JsonPrimitive)).toString()
                                    ResponseShape.Translation -> parts.single()
                                }
                                val submission = pending?.takeIf { it.first == raw } ?: (raw to stamp()).also { pending = it }
                                val result = journey.submit(selected, step.id, raw, ResponseOrigin.USER, submission.second, if (independent) "b17:independent" else "b17:assisted")
                                explanation = content.correctionExplanation(selected, step.exercise!!)
                                tutorAttempt = TutorAttempt(when (e.content.shape) {
                                    is ResponseShape.Ordering -> tokenOrder.joinToString(" ") { e.tokens.getValue(it) }
                                    is ResponseShape.Gap -> parts.joinToString(" / ")
                                    ResponseShape.Translation -> parts.single()
                                }, result.outcome.wire)
                                comparing = false; reportNotice = ""; vocabularyNotice = ""
                                focusCorrection = explanation != null
                                attemptId = submission.second.entityId; pending = null; recovery = null
                                status = LessonFeedback.status(result.outcome.wire, explanation != null)
                                // Pending review is not an error: it gets no sound.
                                when (result.outcome.wire) { "accepted" -> sound(SoundCue.CORRECT); "rejected" -> sound(SoundCue.NOT_YET) }
                        } }, modifier = Modifier.heightIn(min=48.dp).semantics { contentDescription = "Enviar respuesta" }, enabled = !busy && (if(e.content.shape is ResponseShape.Ordering) tokenOrder.size==e.tokens.size else parts.all { it.isNotBlank() })) {
                            Text("Comprobar respuesta", fontWeight=FontWeight.Bold) }
                        // Declaring the attempt as done without outside help (dictionary, notes): it only changes how the evidence counts.
                        LessonChip(if (independent) "✓ Respondo sin ayudas" else "Respondo sin ayudas", { independent = !independent; attemptId = null; pending = null },
                            Modifier.semantics { contentDescription = "Cambiar uso de ayudas"; stateDescription = if(independent) "Sin ayudas externas declarado" else "Con ayudas" },
                            enabled = !busy, selected = independent)
                        }
                        val attempted = tutorAttempt
                        if(attemptId!=null) ResultBanner(attempted?.outcome ?: "needs_review") {
                            Text(status,Modifier.weight(1f).focusRequester(correctionFocus).reading().announced().semantics { contentDescription="Estado de la lección: $status" },
                                style=MaterialTheme.typography.bodyLarge, fontWeight=FontWeight.SemiBold)
                        }
                        // What changes against the nearest declared answer. Display only; the evaluation above decides.
                        if(attemptId!=null && attempted!=null && attempted.outcome!="accepted") {
                            val ignoreCase = e.content.rule.text.case == eu.euskera.prototype.evaluation.CaseMode.ASCII_INSENSITIVE
                            val comparison = remember(attempted, e) { AnswerDiff.closest(attempted.answer, declaredTexts(e), ignoreCase)
                                ?.let { AnswerDiff.compare(attempted.answer, it, ignoreCase) } }
                            if(comparison!=null) {
                                val rejected = attempted.outcome=="rejected"
                                if(!rejected) FocusOutlinedButton(onClick={ comparing=!comparing; tracker?.signal() },
                                    modifier=Modifier.semantics { contentDescription="Comparar con la respuesta contrastada"; stateDescription=if(comparing) "Abierta" else "Cerrada" }) {
                                    Text(if(comparing) "Ocultar la comparación" else "Comparar con la respuesta contrastada")
                                }
                                if(rejected || comparing) AnswerComparisonView(comparison, rejected, speech)
                                if(!rejected && comparing) FlowRow(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.SpaceBetween,
                                    verticalArrangement=Arrangement.spacedBy(8.dp), itemVerticalAlignment=androidx.compose.ui.Alignment.CenterVertically) {
                                    Text("¿Crees que tu respuesta también vale?")
                                    ReportFaultLink(store, reportPlace(selected, step, attempted.answer), onResult={ reportNotice=it },
                                        kind=ReportKind.MY_ANSWER_VALID, label="Mi respuesta también vale", outlined=true, enabled=!busy)
                                }
                            }
                        }
                        explanation?.let { correction ->
                            Surface(color=MaterialTheme.colorScheme.surfaceVariant, shape=MaterialTheme.shapes.medium, modifier=Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(18.dp), verticalArrangement=Arrangement.spacedBy(12.dp)) {
                                    StepCaption("Por qué")
                                    SelectionContainer {
                                        Text(correction.textEs, Modifier.reading().announced().semantics { contentDescription = "Explicación de la corrección: ${correction.textEs}" },
                                            style=MaterialTheme.typography.bodyLarge)
                                    }
                                    // Each source as its site, not its whole address; the address stays in the group's accessible name.
                                    if(correction.references.isNotEmpty()) FlowRow(horizontalArrangement=Arrangement.spacedBy(8.dp), verticalArrangement=Arrangement.spacedBy(8.dp),
                                        itemVerticalAlignment=androidx.compose.ui.Alignment.CenterVertically) {
                                        StepCaption("Fuentes")
                                        correction.references.forEachIndexed { index, reference ->
                                            Box(Modifier.semantics { contentDescription = "Fuente de la corrección ${index + 1}: $reference" }) {
                                                LessonChip("${sourceSite(reference)} ↗", {
                                                    sourceOpening = runCatching { uriHandler.openUri(reference); "" }
                                                        .getOrElse { "No se pudo abrir la fuente: $reference" }
                                                }, Modifier.semantics { contentDescription = "Abrir fuente de la corrección ${index + 1}" }, enabled = !busy)
                                            }
                                        }
                                    }
                                    if(sourceOpening.isNotEmpty()) SelectionContainer {
                                        Text(sourceOpening,Modifier.announced().semantics { contentDescription="Apertura de fuente: $sourceOpening" }, style=MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                        val tried = tutorAttempt
                        // «Explícame esto» only where the local tutor is running; without it there is nothing to show.
                        if (attemptId != null && tried != null && tutorAvailability == TutorAvailability.Ready) {
                            FocusOutlinedButton(onClick = {
                                val context = TutorContextBuilder.build(content, selected, step, tried)
                                tutor.select(TutorMode.EXPLAIN, TutorPrompts.explain(context), context)
                            }, enabled = !busy && tutorView.phase != TutorPhase.GENERATING,
                            modifier = Modifier.semantics { contentDescription = "Explícame esto con el tutor local" }) {
                                Text(if (tried.outcome == "accepted") "Explícame esto" else "Explícame esto · ¿por qué?")
                            }
                            TutorOutput(tutor, setOf(TutorMode.EXPLAIN))
                        }
                    }
                    if (entries.isNotEmpty()) {
                        HorizontalDivider(color=MaterialTheme.colorScheme.outlineVariant)
                        StepCaption("Vocabulario de este paso")
                        FlowRow(horizontalArrangement=Arrangement.spacedBy(8.dp), verticalArrangement=Arrangement.spacedBy(8.dp)) {
                            entries.forEach { entry -> LessonChip(entry.form, { chosen = entry; chosenSense = null; sentence = step.textEu ?: ""; vocabularyNotice = "" },
                                Modifier.semantics { contentDescription = "Seleccionar palabra: ${entry.form}" }, enabled = !busy, selected = chosen == entry) }
                        }
                        chosen?.let { entry ->
                            listOfNotNull(entry.lemma?.takeIf { it != entry.form }, entry.category).takeIf { it.isNotEmpty() }?.let {
                                Text(it.joinToString(" · "), style=MaterialTheme.typography.bodySmall, color=MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            FlowRow(horizontalArrangement=Arrangement.spacedBy(8.dp), verticalArrangement=Arrangement.spacedBy(8.dp)) {
                                entry.senses.forEach { sense -> LessonChip(sense.meaningEs, { chosenSense = sense },
                                    Modifier.semantics { contentDescription = "Elegir acepción: ${sense.meaningEs}"; this.selected = chosenSense == sense
                                        stateDescription = if(chosenSense == sense) "Seleccionada" else "Sin seleccionar" }, enabled = !busy, selected = chosenSense == sense) }
                            }
                            chosenSense?.let { sense ->
                                OutlinedTextField(sentence, { if (it.length <= 4096) sentence = it }, Modifier.fillMaxWidth().semantics { contentDescription = "Frase personal de la tarjeta" },
                                label = { Text("Tu frase para la tarjeta") })
                                FocusOutlinedButton(onClick = { work {
                                        vocabulary.add(selected, vocabularyStep, entry.id, sense.id, sentence)
                                        cards = vocabulary.cards(); vocabularyNotice = LessonFeedback.CARD_SAVED
                                        focusReview = true
                                } }, modifier = Modifier.semantics { contentDescription = "Añadir acepción al vocabulario" }, enabled = !busy) { Text("Guardar para repasar") }
                            }
                        }
                        if(vocabularyNotice.isNotEmpty()) Text(vocabularyNotice, Modifier.announced().semantics { contentDescription = "Vocabulario: $vocabularyNotice" },
                            style=MaterialTheme.typography.bodyMedium)
                    }
                    HorizontalDivider(color=MaterialTheme.colorScheme.outlineVariant)
                    FlowRow(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.SpaceBetween, verticalArrangement=Arrangement.spacedBy(8.dp),
                        itemVerticalAlignment=androidx.compose.ui.Alignment.CenterVertically) {
                        Row(horizontalArrangement=Arrangement.spacedBy(4.dp), verticalAlignment=androidx.compose.ui.Alignment.CenterVertically) {
                            ReportFaultLink(store, reportPlace(selected, step, tutorAttempt?.answer), onResult={ reportNotice=it }, enabled=!busy)
                            FocusTextButton(onClick={ onNavigate(StudyDestination.REVIEW) },modifier=Modifier.focusRequester(reviewStartFocus).semantics { contentDescription="Ver tarjetas guardadas" }) {
                                Text("Mis tarjetas", color=MaterialTheme.colorScheme.onSurfaceVariant) }
                        }
                        Button(onClick = { work { val wasSubmitted = state?.submitted == true
                            if (repeatedStep == null) journey.completeStep(selected, step.id, attemptId, stamp()); refresh(selected)
                            if (!wasSubmitted && state?.submitted == true) sound(SoundCue.UNIT_DONE) } },
                        modifier = Modifier.focusOutline().heightIn(min=52.dp).semantics { contentDescription = "Continuar lección" }, enabled = !busy && (step.exercise == null || attemptId != null),
                        colors=toneButtonColors(tone)) { Text(if(step.exercise==null) "Continuar →" else "Siguiente paso →", fontWeight=FontWeight.Bold) }
                    }
                    if(reportNotice.isNotEmpty()) Text(reportNotice, Modifier.announced().semantics { contentDescription="Estado del fallo: $reportNotice" },
                        style=MaterialTheme.typography.bodyMedium)
                }
                }
            }
            if (state?.submitted == true && selected != null && !busy) {
                val completion = LessonFeedback.DONE
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    DoneStamp(lessons.indexOf(selected) + 1, MaterialTheme.colorScheme.onBackground)
                    Text(completion, Modifier.weight(1f).semantics { contentDescription = "Recorrido de la lección: $completion" })
                }
            }
            selected?.let { l ->
                val helps = GuidedConsultation.supports(l) && content.sourcePracticeNotice(l) != null
                FlowRow(horizontalArrangement=Arrangement.spacedBy(4.dp)) {
                    FocusTextButton(onClick={ showSources=!showSources },modifier=Modifier.semantics { contentDescription="Mostrar fuentes de la lectura" }) {
                        Text(if(showSources) "Ocultar fuentes y alcance" else "Fuentes y alcance", color=MaterialTheme.colorScheme.onSurfaceVariant) }
                    if (helps) FocusTextButton(onClick={ showTools=!showTools },modifier=Modifier.semantics { contentDescription="Mostrar ayuda de la lectura" }) {
                        Text(if(showTools) "Ocultar dudas y práctica por turnos" else "Dudas y práctica por turnos", color=MaterialTheme.colorScheme.onSurfaceVariant) }
                }
                if(showSources) content.sourcePracticeNotice(l)?.let { notice ->
                    Text(notice,Modifier.semantics { contentDescription="Estado de validación de la unidad: $notice" }, style=MaterialTheme.typography.bodyMedium,
                        color=MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (helps && showTools) {
                    key(l.packageRef, l.manifestSha256) {
                        if (turnPracticeOpen) GuidedTurnPracticePanel(onClose = { turnPracticeOpen = false; returnTurn=true })
                        else {
                            FocusOutlinedButton(onClick = { onTurnPracticeOpen(); independent = false; turnPracticeOpen = true; tracker?.signal() },
                            modifier = Modifier.focusRequester(turnOpener).semantics { contentDescription = "Abrir práctica por turnos" }) { Text(GuidedTurnPractice.TITLE) }
                            GuidedConsultationPanel(onConsulted = { independent = false })
                        }
                    }
                }
                // The local tutor card only where a tutor can run; the package without models shows nothing.
                if (tutorAvailability !is TutorAvailability.Unavailable) TutorLessonCard(tutor, content, l, step, tutorAttempt)
            }
        }
        if(destination==StudyDestination.REVIEW) {
            StudyHeading("Repaso", "Intenta recordar antes de revelar.")
            LaunchedEffect(destination, planRevision) { cards = withContext(Dispatchers.IO) { vocabulary.cards() } }
            if(status.isNotEmpty()) Text(status,Modifier.announced().semantics { contentDescription="Estado de la lección: $status" })
            if(cards.isEmpty()) StudyCard {
                Text("Todavía no tienes tarjetas",style=MaterialTheme.typography.titleLarge)
                Text("En una lectura, elige una palabra y su significado y guárdala. Después aparecerá aquí para repasarla.")
                FocusButton(onClick={ onNavigate(StudyDestination.LEARN) }) { Text("Elegir una lectura") }
            }
            ReviewPanel(store, content, cards, reviewStartFocus, onSession = { left ->
                onReviewFocus(if(left>0) FocusBar("Repaso", 0, 0, 0, StudyPalette.Yellow, "${if(left==1) "Queda 1 tarjeta" else "Quedan $left tarjetas"}") else null)
            })
            Text("Tarjetas personales (${cards.size})", Modifier.focusRequester(cardsHeadingFocus).reading(), style = MaterialTheme.typography.titleLarge)
            val cardDeleteFocus = remember { mutableMapOf<String,FocusRequester>() }
            var returnToCard by remember { mutableStateOf<String?>(null) }
            LaunchedEffect(returnToCard) { returnToCard?.let { cardDeleteFocus[it]?.requestFocus() }; returnToCard=null }
            var deletingCard by remember { mutableStateOf<String?>(null) }
            cards.forEach { card -> Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp)) {
                        val admitted = rememberCardSourceAvailability(content,card,planRevision to (revealed==card.id))
                        val cardText = when(admitted) {
                            true -> "Recuerda: ${card.form}"
                            false -> "Tarjeta guardada: origen no disponible"
                            null -> "Comprobando origen de la tarjeta…"
                        }
                        Text(cardText, Modifier.semantics { contentDescription = "Forma de la tarjeta: $cardText" })
                        if (admitted == true) {
                            Text("Origen: ${card.packageId} / ${card.stepId}", style = MaterialTheme.typography.labelSmall)
                            FocusTextButton(onClick = { revealed = if (revealed == card.id) null else card.id }, modifier = Modifier.semantics { contentDescription = "Revelar u ocultar tarjeta: ${card.form}" }) { Text(if (revealed == card.id) "Ocultar" else "Revelar") }
                            if (revealed == card.id) { Text(card.meaningEs, Modifier.semantics { contentDescription = "Acepción de la tarjeta: ${card.meaningEs}" }); Text(card.context) }
                        }
                        FocusTextButton(onClick = { editing = card.id; sentence = card.sentence; personalNote = card.note }, modifier = Modifier.semantics { contentDescription = "Editar tarjeta: ${card.form}" }) { Text("Editar frase y nota") }
                        FocusTextButton(onClick = { deletingCard=card.id }, modifier=Modifier.focusRequester(cardDeleteFocus.getOrPut(card.id) { FocusRequester() }), enabled=!busy) { Text("Borrar tarjeta y sus repasos") }
                        if (editing == card.id) {
                            OutlinedTextField(sentence, { if (it.length <= 4096) sentence = it }, Modifier.fillMaxWidth().semantics { contentDescription = "Frase guardada de la tarjeta" }, label = { Text("Frase") })
                            OutlinedTextField(personalNote, { if (it.length <= 4096) personalNote = it }, Modifier.fillMaxWidth(), label = { Text("Nota personal") })
                            FocusButton(onClick = { work {
                                    vocabulary.edit(card.id, sentence, personalNote)
                                    cards = vocabulary.cards(); editing = null; status = "Texto personal actualizado."
                            } }, enabled = !busy) { Text("Guardar edición") }
                        }
            } } }
            HorizontalDivider()
            ErrorObservationPanel(store, content, planRevision) { planRevision++ }
            deletingCard?.let { id ->
                val cancel = remember { FocusRequester() }
                LaunchedEffect(id) { cancel.requestFocus() }
                fun dismiss() { deletingCard=null; returnToCard=id }
                AlertDialog(onDismissRequest=::dismiss,title={ Text("Borrar tarjeta y sus repasos") },
                text={ Text("Elimina frase, nota e historial de esta tarjeta del perfil y de los diarios/copia automática internos. Ocultar o pausar conserva esos datos. Los ZIP anteriores siguen existiendo. Se retiran los pares locales B26 para limpiar su diario.",Modifier.reading()) },
                confirmButton={ FocusTextButton(onClick={ deletingCard=null; work {
                            PrivacyData.erase(store,id); cards=vocabulary.cards(); editing=null; personalNote=""; sentence=""; chosen=null; chosenSense=null
                            status="Tarjeta y repasos borrados; los ZIP externos siguen existiendo."; focusCards=true
                    } }) { Text("Confirmar borrado de tarjeta") } },
                dismissButton={ FocusTextButton(onClick=::dismiss,Modifier.focusRequester(cancel)) { Text("Cancelar") } })
            }

        }
    }
}
