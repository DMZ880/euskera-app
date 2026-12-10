package eu.euskera.prototype

import com.sun.net.httpserver.HttpServer
import eu.euskera.prototype.content.ContentRepository
import eu.euskera.prototype.content.Lesson
import kotlinx.coroutines.*
import org.junit.Test
import java.io.File
import java.io.IOException
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.nio.file.Files
import java.time.Duration
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import kotlin.test.*

/** Bloque 2: local text tutor. Context grounding, SSE, cancellation, late turns and absent runtime. */
class TutorTests {
    // ---------- Context builder ----------
    @Test fun dossierExplanationEntersOnlyAfterTheLearnerAnswered() = personal("euskera.personal.datos") { repo, lesson ->
        val step = lesson.steps.single { it.id == "place" }
        val dossier = repo.correctionExplanation(lesson, step.exercise!!)!!
        val before = TutorContextBuilder.build(repo, lesson, step)
        assertTrue(before.fragments.none { dossier.textEs.take(60) in it.text }, "explanation leaked before answering")
        assertTrue(before.fragments.any { it.label == "Enunciado del ejercicio" })
        val after = TutorContextBuilder.build(repo, lesson, step, TutorAttempt("Gasteiz", "accepted"))
        val fragment = after.fragments.single { it.label.startsWith("Explicación del dossier") }
        assertEquals(dossier.textEs, fragment.text)
        assertEquals(dossier.references, fragment.references)
        assertContains(after.materialBlock(), "RESPUESTA DEL ALUMNO (no es material del curso): \"Gasteiz\"")
        assertTrue(after.sources.any { it.startsWith("[${fragment.id}]") && dossier.references.first() in it })
        // The lesson's own model text about Gasteizen is citable material.
        assertTrue(after.fragments.any { it.label.startsWith("Explicación y modelo") && "Gasteizen" in it.text })
    }

    @Test fun reservedBankNeverEntersTheContext() {
        val root = Files.createTempDirectory("tutor-b18-").toFile().canonicalFile
        try {
            val f = AssessmentFixture(root); f.install()
            assertTrue(f.bank.available().isNotEmpty(), "synthetic reserved bank must be installed for this test")
            val repo = PersonalPracticeCatalog.open(root)
            val lessons = repo.lessons()
            assertTrue(lessons.isNotEmpty())
            for (lesson in lessons) for (step in lesson.steps) {
                val block = TutorContextBuilder.build(repo, lesson, step, TutorAttempt("x", "needs_review"), "naiz zara").materialBlock()
                for (marker in listOf("reserved-secret", "Synthetic reserved", "reserved-context", "assessment-")) assertFalse(marker in block, marker)
            }
            // Type-level guarantee: the reserved bank is not a ContentRepository, so it cannot be passed to the builder.
            assertFalse(ContentRepository::class.java.isAssignableFrom(eu.euskera.prototype.content.ReservedAssessmentRepository::class.java))
        } finally {
            check(root.parentFile == File(System.getProperty("java.io.tmpdir")).canonicalFile && root.name.startsWith("tutor-b18-"))
            root.deleteRecursively()
        }
    }

    @Test fun relevantB22CardsAreReusedAndUnrelatedQuestionsAddNone() = personal("euskera.personal.identidad") { repo, lesson ->
        val step = lesson.steps.first()
        val withCard = TutorContextBuilder.build(repo, lesson, step, question = "¿Cuándo uso naiz?")
        val card = withCard.fragments.single { it.label.startsWith("Ficha B22") }
        assertContains(card.label, "supported"); assertContains(card.text, "naiz"); assertTrue(card.references.isNotEmpty())
        val none = TutorContextBuilder.build(repo, lesson, step, question = "subjuntivo hipotético remoto")
        assertTrue(none.fragments.none { it.label.startsWith("Ficha B22") })
    }

    @Test fun contextIsBoundedAndPromptsCarryTheGroundingRules() = personal("euskera.personal.datos") { repo, lesson ->
        for (step in lesson.steps) {
            val ctx = TutorContextBuilder.build(repo, lesson, step, TutorAttempt("a".repeat(5000), "rejected"), "naiz ".repeat(200))
            assertTrue(ctx.fragments.sumOf { it.label.length + it.text.length } <= TutorContextBuilder.MAX_TOTAL_CHARS)
            assertTrue(ctx.attempt!!.answer.length <= 600)
            assertEquals(ctx.fragments.indices.map { "F${it + 1}" }, ctx.fragments.map { it.id })
        }
        val ctx = TutorContextBuilder.build(repo, lesson, lesson.steps.single { it.id == "place" }, TutorAttempt("Gasteiz", "needs_review"))
        val explain = TutorPrompts.explain(ctx)
        val system = explain.messages.first().content
        assertContains(system, TutorSelector.NONE); assertContains(system, "[F1]"); assertContains(system, "NO es un error confirmado")
        assertContains(system, "NO expliques nada"); assertTrue(explain.maxTokens <= 32); assertEquals(0.0, explain.temperature)
        val ask = TutorPrompts.ask(ctx, "¿Por qué Bilbon?")
        assertEquals(ChatRole.USER, ask.messages.last().role); assertEquals("Duda: ¿Por qué Bilbon?", ask.messages.last().content)
        val converse = TutorPrompts.converse(listOf(ChatMessage(ChatRole.USER, "Kaixo, zer moduz zaude?")), reminder = true)
        assertContains(converse.messages.first().content, "erantzun beti euskaraz")
        assertTrue(converse.messages.last().content.endsWith(TutorPrompts.BASQUE_REMINDER))
        assertContains(TutorPrompts.correct("Ni Ane naiz eta Donostia bizi naiz.", ctx).messages.first().content, "sin base en el curso")
    }

    // ---------- "Solo lo comprobado" ----------
    private val twoFragments = TutorContext("L", listOf(TutorFragment("F1", "Explicación", "Gasteizen corresponde a Gasteiz; Zarautzen, a Zarautz.", listOf("Fuente A")),
        TutorFragment("F2", "Enunciado", "¿Dónde vive Iker?")), null)

    @Test fun selectorAcceptsOnlyBareListsOfKnownFragmentIds() {
        fun ids(out: String) = TutorSelector.parse(out, twoFragments).map { it.id }
        assertEquals(listOf("F1"), ids("F1")); assertEquals(listOf("F1"), ids(" [F1]. ")); assertEquals(listOf("F2", "F1"), ids("F2, F1"))
        assertEquals(listOf("F1", "F2"), ids("F1 y F2")); assertEquals(listOf("F1"), ids("f1"))
        assertEquals(emptyList(), ids(TutorSelector.NONE)); assertEquals(emptyList(), ids(""))
        assertEquals(emptyList(), ids("F3"), "unknown id"); assertEquals(emptyList(), ids("F1, F9"), "one unknown id voids the selection")
        assertEquals(emptyList(), ids("Cita: «Gasteizen corresponde a Gasteiz» [F1]"), "any prose voids the selection")
        assertEquals(emptyList(), ids("F1: la -n es el caso posesivo"))
        // The shown fragment is the repository object itself, not text rebuilt from the model.
        assertSame(twoFragments.fragments[0], TutorSelector.parse("F1", twoFragments).single())
    }

    /** Decision 10/12 (Juan): a fake llama-server answers with an INVENTED explanation (the trial's "posesivo" error)
     * in the ASK and EXPLAIN uses. Nothing written by the model may reach the screen state. */
    @Test fun noFreeModelOutputReachesTheScreenInAskOrExplain() = personal("euskera.personal.datos") { repo, lesson ->
        val invented = "Cita: «Bilbon es un posesivo» [F1]\nExplicación: la -n indica posesión, como en Bilboko."
        for (reply in listOf(invented, "F1 porque la -n es posesiva", "F2\nExplicación: Bilbon es una contracción")) fakeServer({ ex ->
            ex.sendResponseHeaders(200, 0)
            ex.responseBody.use { out -> reply.chunked(7).forEach { out.write(chunk(it.replace("\n", "\\n")).toByteArray()); out.flush() }
                out.write("data: [DONE]\n\n".toByteArray()) }
        }) { config, _ ->
            val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
            try {
                val c = TutorController(LlamaServerTutor(config), scope, Dispatchers.IO)
                val step = lesson.steps.single { it.id == "place" }
                val seen = java.util.Collections.synchronizedList(mutableListOf<TutorView>())
                val watcher = scope.launch { c.view.collect { seen += it } }
                for ((mode, ctx) in listOf(TutorMode.ASK to TutorContextBuilder.build(repo, lesson, step, question = "¿Por qué Bilbon?"),
                    TutorMode.EXPLAIN to TutorContextBuilder.build(repo, lesson, step, TutorAttempt("Bilbo", "rejected")))) {
                    val request = if (mode == TutorMode.ASK) TutorPrompts.ask(ctx, "¿Por qué Bilbon?") else TutorPrompts.explain(ctx)
                    val turn = c.select(mode, request, ctx, "¿Por qué Bilbon?".takeIf { mode == TutorMode.ASK })
                    eventually { c.view.value.turn == turn && c.view.value.phase == TutorPhase.DONE }
                    val v = c.view.value
                    assertEquals("", v.text)
                    if (mode == TutorMode.ASK) { assertEquals(emptyList(), v.selection); assertEquals(TutorSelector.NOT_COVERED, v.message) }
                    // «Explícame esto» still shows the exercise's dossier explanation, verbatim, whatever the model says.
                    else assertEquals(listOf(repo.correctionExplanation(lesson, step.exercise!!)!!.textEs), v.selection!!.map { it.text })
                }
                Thread.sleep(100); watcher.cancel()
                for (v in synchronized(seen) { seen.toList() }) {
                    val screen = v.toString()
                    for (marker in listOf("posesiv", "Bilboko", "contracción", "Explicación:", "Cita:")) assertFalse(marker in screen, "$marker reached the UI state: $screen")
                }
            } finally { scope.cancel() }
        }
    }

    @Test fun questionsKeepOnlyChosenFragmentsThatShareAWordWithTheDoubt() {
        assertTrue(TutorSelector.overlaps("¿Por qué Bilbon bizi naiz?", "Lugar + bizi naiz: vivo en…"))
        assertFalse(TutorSelector.overlaps("¿Cómo digo \"mi autobús sale a las ocho y media\"?", "Irteera: 08:10. ¿Qué hora de salida aparece?"))
        assertTrue(TutorSelector.overlaps("¿Qué significa Gasteizen?", "Gasteizen corresponde a Gasteiz"))
        assertEquals(emptyList(), TutorSelector.choose(TutorMode.ASK, "F2", twoFragments, "¿Cómo se dice autobús?"))
        assertEquals(listOf("F1"), TutorSelector.choose(TutorMode.ASK, "F1, F2", twoFragments, "¿Por qué Zarautzen?").map { it.id })
    }

    @Test fun validSelectionShowsFragmentsVerbatimWithTheirSources() = personal("euskera.personal.datos") { repo, lesson ->
        val step = lesson.steps.single { it.id == "place" }
        val ctx = TutorContextBuilder.build(repo, lesson, step, TutorAttempt("Gasteiz", "accepted"))
        val dossier = ctx.fragments.single { it.label.startsWith("Explicación del dossier") }
        fakeServer({ ex -> ex.sendResponseHeaders(200, 0); ex.responseBody.use { it.write((chunk(dossier.id) + "data: [DONE]\n\n").toByteArray()) } }) { config, _ ->
            val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
            try {
                val c = TutorController(LlamaServerTutor(config), scope, Dispatchers.IO)
                c.select(TutorMode.EXPLAIN, TutorPrompts.explain(ctx), ctx)
                eventually { c.view.value.phase == TutorPhase.DONE }
                val shown = c.view.value.selection!!.single()
                assertEquals(repo.correctionExplanation(lesson, step.exercise!!)!!.textEs, shown.text)
                assertEquals(dossier.references, shown.references); assertTrue(shown.references.isNotEmpty()); assertEquals("", c.view.value.text)
            } finally { scope.cancel() }
        }
        // No material at all: the model is not even asked.
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        try {
            val c = TutorController(object : TutorService by UnavailableTutor {
                override suspend fun complete(request: TutorRequest, onDelta: (String) -> Unit): TutorCompletion = error("must not be called")
            }, scope, Dispatchers.Default)
            c.select(TutorMode.ASK, TutorRequest(emptyList()), TutorContext("L", emptyList(), null))
            eventually { c.view.value.phase == TutorPhase.DONE }
            assertEquals(TutorSelector.NOT_COVERED, c.view.value.message)
            assertFailsWith<IllegalArgumentException> { c.run(TutorMode.ASK, TutorRequest(emptyList())) }
        } finally { scope.cancel() }
    }

    @Test fun languageHeuristicCatchesTheTrialSpanishReply() {
        assertTrue(TutorPrompts.looksSpanish("Estoy bien, gracias. ¿Y tú? (Eso significa \"Estoy bien, gracias. ¿Y tú?\")"))
        assertFalse(TutorPrompts.looksSpanish("Ondo nago, eskerrik asko. Eta zu, zer moduz?"))
        assertFalse(TutorPrompts.looksSpanish("Kaixo! Ni ondo. Gaur eguraldi ona dago."))
    }

    // ---------- SSE parser ----------
    @Test fun sseParserHandlesChunksCommentsCrlfDoneAndTimings() {
        val p = ChatSseParser()
        val out = mutableListOf<String>()
        listOf(": keep-alive", "data: {\"model\":\"Latxa.gguf\",\"choices\":[{\"delta\":{\"role\":\"assistant\"}}]}", "",
            "data: {\"choices\":[{\"delta\":{\"content\":\"Kai\"}}]}\r", "\r",
            "data: {\"choices\":[{\"delta\":{\"content\":\"xo ñ\"}}]}", "",
            "data: {\"choices\":[{\"delta\":{},\"finish_reason\":\"stop\"}],\"timings\":{\"predicted_n\":7}}", "",
            "data: [DONE]", "", "data: {\"choices\":[{\"delta\":{\"content\":\"late\"}}]}", "").forEach { out += p.feed(it) }
        assertEquals(listOf("Kai", "xo ñ"), out)
        assertTrue(p.done); assertEquals("Latxa.gguf", p.model); assertEquals(7, p.generatedTokens)
    }
    @Test fun sseParserJoinsMultilineDataFinishesWithoutBlankLineAndRejectsErrors() {
        val p = ChatSseParser()
        assertTrue(p.feed("data: {\"choices\":[{\"delta\":").isEmpty())
        assertTrue(p.feed("data: {\"content\":\"bai\"}}]}").isEmpty())
        assertEquals(listOf("bai"), p.finish())
        assertFailsWith<TutorFailure> { ChatSseParser().apply { feed("data: {\"error\":{\"message\":\"x\"}}") }.feed("") }
        assertFailsWith<TutorFailure> { ChatSseParser().apply { feed("data: not json") }.feed("") }
    }

    // ---------- Client against a fake local server ----------
    @Test fun clientStreamsFromLocalServerAndReportsModel() = fakeServer({ ex ->
        ex.sendResponseHeaders(200, 0)
        ex.responseBody.use { out ->
            for (c in listOf("Kaixo", "! Ondo", " nago.")) { out.write(chunk(c).toByteArray()); out.flush() }
            out.write("data: {\"model\":\"Latxa-test.gguf\",\"choices\":[{\"delta\":{}}],\"timings\":{\"predicted_n\":3}}\n\ndata: [DONE]\n\n".toByteArray())
        }
    }) { config, _ ->
        val tutor = LlamaServerTutor(config)
        assertEquals(TutorAvailability.Ready, tutor.availability())
        val deltas = mutableListOf<String>()
        val result = runBlocking { tutor.complete(TutorRequest(listOf(ChatMessage(ChatRole.USER, "Kaixo")))) { deltas += it } }
        assertEquals("Kaixo! Ondo nago.", result.text); assertEquals(listOf("Kaixo", "! Ondo", " nago."), deltas)
        assertEquals("Latxa-test.gguf", result.model); assertEquals(3, result.generatedTokens); assertNotNull(result.firstTokenMillis)
        assertFalse(tutor.ownsServer)
    }

    @Test fun cancellationClosesTheHttpRequest() {
        val serverSawClose = CountDownLatch(1)
        fakeServer({ ex ->
            ex.sendResponseHeaders(200, 0)
            try { ex.responseBody.use { out -> repeat(2000) { out.write(chunk("ba ").toByteArray()); out.flush(); Thread.sleep(20) } } }
            catch (_: IOException) { serverSawClose.countDown() }
        }) { config, _ ->
            val tutor = LlamaServerTutor(config)
            val first = CompletableDeferred<Unit>()
            val received = java.util.concurrent.atomic.AtomicInteger()
            runBlocking {
                val job = launch(Dispatchers.IO) { tutor.complete(TutorRequest(listOf(ChatMessage(ChatRole.USER, "x")))) { received.incrementAndGet(); first.complete(Unit) } }
                withTimeout(10_000) { first.await() }
                job.cancel()
                withTimeout(5_000) { job.join() }
                assertTrue(job.isCancelled)
            }
            val atCancel = received.get()
            assertTrue(serverSawClose.await(10, TimeUnit.SECONDS), "the server must see the connection closed")
            Thread.sleep(200)
            assertTrue(received.get() <= atCancel + 1, "no deltas after cancellation")
        }
    }

    @Test fun stalledServerTimesOutAndHttpErrorsAreReported() {
        fakeServer({ ex ->
            ex.sendResponseHeaders(200, 0); ex.responseBody.write(chunk("a").toByteArray()); ex.responseBody.flush()
            Thread.sleep(6000); runCatching { ex.close() }
        }) { config, _ ->
            val tutor = LlamaServerTutor(config.copy(idleTimeout = Duration.ofMillis(800)))
            val failure = assertFailsWith<TutorFailure> { runBlocking { tutor.complete(TutorRequest(listOf(ChatMessage(ChatRole.USER, "x")))) {} } }
            assertContains(failure.userMessage, "tiempo de espera")
        }
        fakeServer({ ex -> ex.sendResponseHeaders(500, -1); ex.close() }) { config, _ ->
            val failure = assertFailsWith<TutorFailure> { runBlocking { LlamaServerTutor(config).complete(TutorRequest(emptyList())) {} } }
            assertContains(failure.userMessage, "HTTP 500")
        }
    }

    @Test fun absentRuntimeGivesClearMessagesAndNeverThrowsAtStart() = temp { root ->
        val port = freePort()
        val noHome = LlamaServerTutor(LlamaConfig(File(root, "no-existe"), port))
        val unavailable = assertIs<TutorAvailability.Unavailable>(noHome.availability())
        assertContains(unavailable.reason, "No encuentro la carpeta del tutor local"); assertContains(unavailable.reason, "funciona igual")
        assertIs<TutorAvailability.Unavailable>(runBlocking { noHome.start() })
        assertContains(assertFailsWith<TutorFailure> { runBlocking { noHome.complete(TutorRequest(emptyList())) {} } }.userMessage, "no responde")
        File(root, "ia/llama.cpp").mkdirs(); File(root, "ia/llama.cpp/llama-server.exe").writeText("")
        val noModel = LlamaServerTutor(LlamaConfig(File(root, "ia"), port))
        assertContains(assertIs<TutorAvailability.Unavailable>(noModel.availability()).reason, "Falta el modelo")
        File(root, "ia/modelos").mkdirs(); File(root, "ia/modelos/Latxa-other.Q8.gguf").writeText("")
        val stopped = LlamaServerTutor(LlamaConfig(File(root, "ia"), port))
        assertEquals(TutorAvailability.Stopped, stopped.availability())
        assertEquals("Latxa-other.Q8.gguf", LlamaConfig(File(root, "ia"), port).model!!.name)
        // The launched process dies at once: clear message, nothing left running.
        val dying = LlamaServerTutor(LlamaConfig(File(root, "ia"), port)) { _, _ -> ProcessBuilder("cmd", "/c", "exit 3").start() }
        assertContains(assertIs<TutorAvailability.Unavailable>(runBlocking { dying.start() }).reason, "se cerró")
        assertFalse(dying.ownsServer)
    }

    @Test fun appStartsServerOnLoopbackAndStopsOnlyWhatItLaunched() = temp { root ->
        File(root, "llama.cpp").mkdirs(); File(root, "llama.cpp/llama-server.exe").writeText("")
        File(root, "modelos").mkdirs(); File(root, "modelos/${LlamaConfig.DEFAULT_MODEL}").writeText("")
        val port = freePort()
        val command = AtomicReference<List<String>>()
        var server: HttpServer? = null
        val tutor = LlamaServerTutor(LlamaConfig(root, port)) { cmd, _ ->
            command.set(cmd)
            server = HttpServer.create(InetSocketAddress("127.0.0.1", port), 0).apply {
                createContext("/health") { ex -> ex.sendResponseHeaders(200, -1); ex.close() }; start()
            }
            ProcessBuilder("cmd", "/c", "ping -n 60 127.0.0.1 >nul").start()
        }
        try {
            assertEquals(TutorAvailability.Stopped, tutor.availability())
            assertEquals(TutorAvailability.Ready, runBlocking { tutor.start() })
            val cmd = command.get()
            assertEquals(listOf("--host", "127.0.0.1"), cmd.subList(cmd.indexOf("--host"), cmd.indexOf("--host") + 2))
            assertEquals("99", cmd[cmd.indexOf("-ngl") + 1]); assertEquals("4096", cmd[cmd.indexOf("-c") + 1])
            assertEquals(port.toString(), cmd[cmd.indexOf("--port") + 1]); assertTrue("--log-disable" in cmd)
            assertTrue(tutor.ownsServer)
            tutor.close()
            assertFalse(tutor.ownsServer)
        } finally { server?.stop(0); tutor.close() }
        // A server that was already running is used but never stopped by the app.
        fakeServer({ ex -> ex.sendResponseHeaders(200, -1); ex.close() }) { config, _ ->
            val external = LlamaServerTutor(config.copy(home = root)) { _, _ -> error("must not launch") }
            assertEquals(TutorAvailability.Ready, runBlocking { external.start() })
            assertFalse(external.ownsServer); external.close()
            assertEquals(TutorAvailability.Ready, external.availability())
        }
    }

    // ---------- Controller: cancellation and late turns ----------
    private class ScriptedTutor : TutorService {
        val replies = java.util.concurrent.LinkedBlockingQueue<Pair<CompletableDeferred<Unit>, List<String>>>()
        override fun availability() = TutorAvailability.Ready
        override suspend fun start() = TutorAvailability.Ready
        override suspend fun complete(request: TutorRequest, onDelta: (String) -> Unit): TutorCompletion {
            val (gate, deltas) = withContext(Dispatchers.IO) { replies.take() }
            // Simulates a slow server that keeps sending after the UI moved on.
            withContext(NonCancellable) { gate.await(); deltas.forEach(onDelta) }
            return TutorCompletion(deltas.joinToString(""), "fake", deltas.size, 1, 2)
        }
    }
    private fun eventually(check: () -> Boolean) { val end = System.nanoTime() + 5_000_000_000; while (!check()) { check(System.nanoTime() < end) { "timeout" }; Thread.sleep(10) } }

    @Test fun cancelKeepsLateDeltasAndResultsOutOfTheScreen() {
        val fake = ScriptedTutor(); val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        try {
            val c = TutorController(fake, scope, Dispatchers.Default)
            val late = CompletableDeferred<Unit>(); fake.replies.put(late to listOf("Bilbon ", "posesiboa"))
            var done = 0
            c.run(TutorMode.CORRECT, TutorRequest(emptyList()), listOf("[F1] x")) { done++ }
            assertEquals(TutorPhase.GENERATING, c.view.value.phase)
            c.cancel()
            assertEquals(TutorPhase.CANCELLED, c.view.value.phase)
            late.complete(Unit); Thread.sleep(300)
            assertEquals("", c.view.value.text); assertEquals(TutorPhase.CANCELLED, c.view.value.phase); assertEquals(0, done)
        } finally { scope.cancel() }
    }

    @Test fun newTurnSupersedesALateOne() {
        val fake = ScriptedTutor(); val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        try {
            val c = TutorController(fake, scope, Dispatchers.Default)
            val first = CompletableDeferred<Unit>(); val second = CompletableDeferred<Unit>()
            fake.replies.put(first to listOf("vieja")); fake.replies.put(second to listOf("Ondo ", "nago."))
            val done = mutableListOf<String>()
            val t1 = c.run(TutorMode.CONVERSE, TutorRequest(emptyList())) { synchronized(done) { done += "1:$it" } }
            eventually { fake.replies.size == 1 }
            val t2 = c.run(TutorMode.CONVERSE, TutorRequest(emptyList())) { synchronized(done) { done += "2:$it" } }
            assertTrue(t2 > t1)
            first.complete(Unit); Thread.sleep(200)
            assertEquals("", c.view.value.text)
            second.complete(Unit); eventually { c.view.value.phase == TutorPhase.DONE }
            assertEquals("Ondo nago.", c.view.value.text); assertEquals(t2, c.view.value.turn)
            Thread.sleep(100); assertEquals(listOf("2:Ondo nago."), synchronized(done) { done.toList() })
            assertNotNull(c.view.value.latency)
        } finally { scope.cancel() }
    }

    @Test fun spanishConversationReplyIsRetriedOnceThenFlagged() {
        val fake = ScriptedTutor(); val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        try {
            val c = TutorController(fake, scope, Dispatchers.Default)
            val ready = CompletableDeferred(Unit)
            fake.replies.put(ready to listOf("Estoy bien, gracias. ¿Y tú?")); fake.replies.put(ready to listOf("Ondo nago. Eta zu?"))
            val retried = mutableListOf<Boolean>()
            c.run(TutorMode.CONVERSE, TutorRequest(emptyList()), retryIfSpanish = { retried += it; TutorRequest(emptyList()) })
            eventually { c.view.value.phase == TutorPhase.DONE }
            assertEquals("Ondo nago. Eta zu?", c.view.value.text); assertNull(c.view.value.warning); assertEquals(listOf(true), retried)
            fake.replies.put(ready to listOf("Estoy bien, gracias. ¿Y tú?")); fake.replies.put(ready to listOf("Bien, gracias. ¿Y tú?"))
            c.run(TutorMode.CONVERSE, TutorRequest(emptyList()), retryIfSpanish = { TutorRequest(emptyList()) })
            eventually { c.view.value.phase == TutorPhase.DONE }
            assertNotNull(c.view.value.warning)
        } finally { scope.cancel() }
    }

    @Test fun failuresAndAbsentRuntimeLeaveAClearStateAndUnavailableTutorOnOtherPlatforms() {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        try {
            val c = TutorController(UnavailableTutor, scope, Dispatchers.Default)
            runBlocking { c.refresh().join() }
            assertIs<TutorAvailability.Unavailable>(c.availability.value)
            c.run(TutorMode.CORRECT, TutorRequest(emptyList()))
            eventually { c.view.value.phase == TutorPhase.ERROR }
            assertEquals(UnavailableTutor.REASON, c.view.value.message)
            runBlocking { c.startRuntime().join() }
            assertEquals(TutorPhase.ERROR, c.view.value.phase)
        } finally { scope.cancel() }
    }

    // ---------- helpers ----------
    private fun chunk(text: String) = "data: {\"choices\":[{\"delta\":{\"content\":\"$text\"}}]}\n\n"
    private fun freePort() = ServerSocket(0, 0, java.net.InetAddress.getLoopbackAddress()).use { it.localPort }
    private fun fakeServer(chat: (com.sun.net.httpserver.HttpExchange) -> Unit, block: (LlamaConfig, HttpServer) -> Unit) {
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.executor = java.util.concurrent.Executors.newCachedThreadPool()
        server.createContext("/health") { ex -> ex.sendResponseHeaders(200, -1); ex.close() }
        server.createContext("/v1/chat/completions") { ex -> ex.requestBody.readAllBytes(); chat(ex) }
        server.start()
        try { block(LlamaConfig(File("unused"), server.address.port), server) } finally { server.stop(0) }
    }
    private fun temp(block: (File) -> Unit) {
        val root = Files.createTempDirectory("tutor-test-").toFile().canonicalFile
        try { block(root) } finally {
            check(root.parentFile == File(System.getProperty("java.io.tmpdir")).canonicalFile && root.name.startsWith("tutor-test-"))
            root.deleteRecursively()
        }
    }
    private fun personal(packageId: String, block: (ContentRepository, Lesson) -> Unit) = temp { root ->
        val repo = PersonalPracticeCatalog.open(root)
        block(repo, repo.lessons().single { it.packageRef.id == packageId })
    }
}
