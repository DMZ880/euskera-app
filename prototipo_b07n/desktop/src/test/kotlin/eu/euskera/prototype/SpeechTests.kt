package eu.euskera.prototype

import kotlinx.coroutines.*
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Test
import java.io.*
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.file.Files
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.*
import kotlin.test.*

/** Normalization cases: input → text sent to the voice, and whether the form is a confirmed one or the
 * digit-by-digit fallback for an uncertain case. Also written to the evidence by ttsRealCheck. */
object SpeechNormalizationCases {
    data class Case(val input: String, val expected: String, val note: String = "")
    private const val FALLBACK = "no seguro → dígito a dígito"
    val cases = listOf(
        Case("Autobusa 8:30ean ateratzen da.", "Autobusa zortzi eta erdietan ateratzen da.", "frase del ensayo"),
        Case("8:30ean", "zortzi eta erdietan"), Case("08:30", "zortzi eta erdiak"), Case("10:30ean", "hamar eta erdietan"),
        Case("1:30ean", "ordu bata eta erdietan"),
        Case("8:15", "zortziak eta laurden"), Case("8:45", "bederatziak laurden gutxi"), Case("12:45", "ordu bata laurden gutxi"),
        Case("8:00", "zortziak"), Case("8:00etan", "zortzietan"), Case("1:00", "ordu bata"), Case("1:00ean", "ordu batean"),
        Case("3:00etan", "hiruretan"), Case("11:00etan", "hamaiketan"), Case("12:00etan", "hamabietan"),
        Case("8:10", "zortziak eta hamar"), Case("8:50", "bederatziak hamar gutxi"), Case("9:20", "bederatziak eta hogei"),
        Case("9:40", "hamarrak hogei gutxi"),
        Case("Zerbitzua | 08:10 | 08:50", "Zerbitzua, zortziak eta hamar, bederatziak hamar gutxi", "fila del horario B32"),
        Case("8:15ean", "zortzi bat bost ean", FALLBACK), Case("8:45ean", "zortzi lau bost ean", FALLBACK),
        Case("14:30", "bat lau hiru zero", "$FALLBACK (24 h)"), Case("0:30", "zero hiru zero", "$FALLBACK (24 h)"),
        Case("0", "zero"), Case("7", "zazpi"), Case("11", "hamaika"), Case("17", "hamazazpi"), Case("18", "hemezortzi"),
        Case("19", "hemeretzi"), Case("20", "hogei"), Case("21", "hogeita bat"), Case("30", "hogeita hamar"), Case("35", "hogeita hamabost"),
        Case("40", "berrogei"), Case("45", "berrogeita bost"), Case("59", "berrogeita hemeretzi"), Case("60", "hirurogei"),
        Case("77", "hirurogeita hamazazpi"), Case("80", "laurogei"), Case("99", "laurogeita hemeretzi"), Case("100", "ehun"),
        Case("101", "ehun eta bat"), Case("120", "ehun eta hogei"), Case("200", "berrehun"), Case("345", "hirurehun eta berrogeita bost"),
        Case("999", "bederatziehun eta laurogeita hemeretzi"), Case("1000", "mila"), Case("1100", "mila eta ehun"),
        Case("1105", "mila ehun eta bost"), Case("1984", "mila bederatziehun eta laurogeita lau"), Case("2000", "bi mila"),
        Case("2026", "bi mila eta hogeita sei"), Case("9999", "bederatzi mila bederatziehun eta laurogeita hemeretzi"),
        Case("12345", "bat bi hiru lau bost", "$FALLBACK (> 4 cifras)"),
        Case("abenduaren 3an", "abenduaren hiruan"), Case("4an", "lauan"), Case("3-an", "hiruan"), Case("10etan", "hamarretan"),
        Case("10ean", "hamarrean"), Case("5ean", "bostean"), Case("8etan", "zortzietan"), Case("1ean", "batean"), Case("20an", "hogeian"),
        Case("1000an", "milan"), Case("2026ko", "bi mila eta hogeita seiko"), Case("1990eko", "mila bederatziehun eta laurogeita hamarreko"),
        Case("10era", "hamarrera"), Case("8tik", "zortzitik"), Case("3etik", "hiru etik", FALLBACK), Case("3garren", "hiru garren", FALLBACK),
        Case("2026-12-10", "bi mila eta hogeita seiko abenduaren hamarra"), Case("10/12/2026", "bi mila eta hogeita seiko abenduaren hamarra"),
        Case("3/5/2025", "bi mila eta hogeita bosteko maiatzaren hirua"), Case("2026ko abenduaren 10ean", "bi mila eta hogeita seiko abenduaren hamarrean"),
        Case("31/2/2026", "bi mila eta hogeita seiko otsailaren hogeita hamaika", "fecha imposible: se lee tal cual, sin validar calendario"),
        Case("B1 eta A2", "B bat eta A bi"),
    )
}

/** Bloque 3: Basque voice. Normalization table, resampling, the persistent piper process (fake) and the controller. */
class SpeechTests {
    @Test fun normalizationTable() {
        val wrong = SpeechNormalizationCases.cases.mapNotNull { c ->
            BasqueSpeechText.normalize(c.input).takeIf { it != c.expected }?.let { "${c.input} → «$it» (esperado «${c.expected}»)" } }
        assertTrue(wrong.isEmpty(), wrong.joinToString("\n"))
    }

    @Test fun cardinalsCoverTheWholeRangeWithoutDigitsOrGaps() {
        for (n in 0..9999) {
            val words = BasqueNumbers.cardinal(n)
            assertFalse(words.any { it.isDigit() } || "  " in words || words.isBlank(), "$n → $words")
        }
        assertFailsWith<IllegalArgumentException> { BasqueNumbers.cardinal(10000) }
    }

    @Test fun chunksStayShortAndKeepEveryWord() {
        val text = "Kaixo. " + "Ni Ane naiz eta Bilbon bizi naiz ".repeat(20) + "Eta zu?"
        val chunks = BasqueSpeechText.chunks(text)
        assertTrue(chunks.all { it.length <= 220 }); assertEquals("Kaixo.", chunks.first()); assertEquals("Eta zu?", chunks.last())
        assertEquals(text.split(Regex("\\s+")).filter { it.isNotBlank() }, chunks.flatMap { it.split(' ') })
        assertEquals(emptyList(), BasqueSpeechText.chunks("  … ,  "))
    }

    // ---------- WAV conversion ----------
    private fun wav(rate: Int, samples: ShortArray): ByteArray {
        val b = ByteBuffer.allocate(44 + samples.size * 2).order(ByteOrder.LITTLE_ENDIAN)
        b.put("RIFF".toByteArray()).putInt(36 + samples.size * 2).put("WAVEfmt ".toByteArray()).putInt(16).putShort(1).putShort(1)
            .putInt(rate).putInt(rate * 2).putShort(2).putShort(16).put("data".toByteArray()).putInt(samples.size * 2)
        samples.forEach { b.putShort(it) }
        return b.array()
    }
    private fun sine(rate: Int, hz: Double, seconds: Double, amp: Double = 8000.0) =
        ShortArray((rate * seconds).toInt()) { (sin(2 * PI * hz * it / rate) * amp).roundToInt().toShort() }
    private fun pcm(bytes: ByteArray) = ShortArray((bytes.size - 44) / 2).also { ByteBuffer.wrap(bytes, 44, bytes.size - 44).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().get(it) }
    private fun power(x: ShortArray, rate: Int, hz: Double): Double {
        var re = 0.0; var im = 0.0
        for (i in x.indices) { re += x[i] * cos(2 * PI * hz * i / rate); im += x[i] * sin(2 * PI * hz * i / rate) }
        return hypot(re, im) / x.size
    }

    @Test fun piperWavIsResampledInto16kLocalProfileKeepingSpeechBandAndRemovingAliases() {
        val tone = PiperSpeech.toLocalWav(wav(22050, sine(22050, 1000.0, 2.0)))
        assertEquals(2000, LocalWav.validate(tone), "duration in the strict local WAV profile")
        val out = pcm(tone).let { it.copyOfRange(400, it.size - 400) }
        assertEquals(8000.0, power(out, 16000, 1000.0) * 2, 160.0, "1 kHz keeps its amplitude")
        // 10 kHz is above the new Nyquist (8 kHz): it must be filtered, not folded down to 6 kHz.
        val alias = pcm(PiperSpeech.toLocalWav(wav(22050, sine(22050, 10000.0, 1.0)))).let { it.copyOfRange(400, it.size - 400) }
        assertTrue(power(alias, 16000, 6000.0) * 2 < 40, "aliasing at 6 kHz")
        // piper writes full-scale audio: filter overshoot must be scaled, never clipped.
        val square = ShortArray(22050) { if ((it / 40) % 2 == 0) 32767 else -32767 }
        assertTrue(PcmSignal.peak(pcm(PiperSpeech.toLocalWav(wav(22050, square)))) <= 32000)
        assertFailsWith<SpeechFailure> { PiperSpeech.toLocalWav(wav(22050, ShortArray(0))) }
        assertFailsWith<SpeechFailure> { PiperSpeech.toLocalWav(wav(22050, sine(22050, 200.0, 31.0))) }
        assertFailsWith<SpeechFailure> { PiperSpeech.toLocalWav("RIFF....nope".toByteArray()) }
    }

    // ---------- PiperSpeech with a fake piper process ----------
    /** Behaves like `piper --json-input`: one JSON line in, the WAV written to output_file, its path printed.
     * [delayMs] simulates synthesis time; on line number [dieOn] it exits without answering. */
    private class FakePiper(val delayMs: Long = 0, val dieOn: Int = Int.MAX_VALUE) : Process() {
        val received = CopyOnWriteArrayList<String>()
        private val toProcess = PipedOutputStream(); private val fromParent = PipedInputStream(toProcess, 1 shl 16)
        private val fromProcess = PipedInputStream(1 shl 16); private val toParent = PipedOutputStream(fromProcess)
        @Volatile private var alive = true
        private val done = CountDownLatch(1)
        init {
            Thread {
                try {
                    val out = toParent.bufferedWriter(Charsets.UTF_8)
                    fromParent.bufferedReader(Charsets.UTF_8).forEachLine { line ->
                        if (!alive) return@forEachLine
                        val json = Json.parseToJsonElement(line).jsonObject
                        val text = json["text"]!!.jsonPrimitive.content; received += text
                        if (received.size >= dieOn) { alive = false; out.close(); return@forEachLine }
                        Thread.sleep(delayMs)
                        val file = File(json["output_file"]!!.jsonPrimitive.content)
                        val samples = ShortArray(22050 * text.length / 15) { (sin(it / 5.0) * 3000).toInt().toShort() }
                        val b = ByteBuffer.allocate(44 + samples.size * 2).order(ByteOrder.LITTLE_ENDIAN)
                        b.put("RIFF".toByteArray()).putInt(36 + samples.size * 2).put("WAVEfmt ".toByteArray()).putInt(16).putShort(1).putShort(1)
                            .putInt(22050).putInt(44100).putShort(2).putShort(16).put("data".toByteArray()).putInt(samples.size * 2)
                        samples.forEach { b.putShort(it) }
                        file.writeBytes(b.array())
                        out.write(file.path); out.newLine(); out.flush()
                    }
                } catch (_: IOException) {} finally { alive = false; runCatching { toParent.close() }; done.countDown() }
            }.apply { isDaemon = true; start() }
        }
        override fun getOutputStream(): OutputStream = toProcess
        override fun getInputStream(): InputStream = fromProcess
        override fun getErrorStream(): InputStream = InputStream.nullInputStream()
        override fun waitFor(): Int { done.await(); return 0 }
        override fun waitFor(timeout: Long, unit: TimeUnit): Boolean = done.await(timeout, unit) || !alive
        override fun exitValue(): Int { check(!alive); return 0 }
        override fun isAlive() = alive
        override fun destroy() { alive = false; runCatching { toProcess.close() }; runCatching { toParent.close() }; done.countDown() }
    }

    private fun installedPiper(root: File): PiperConfig {
        File(root, "ia/piper/piper").mkdirs(); File(root, "ia/piper/piper/piper.exe").writeText("")
        File(root, "ia/voces").mkdirs(); File(root, "ia/voces/${PiperConfig.DEFAULT_VOICE}").writeText(""); File(root, "ia/voces/${PiperConfig.DEFAULT_VOICE}.json").writeText("{}")
        return PiperConfig(File(root, "ia"))
    }

    @Test fun oneLivePiperProcessServesSeveralPhrasesAndLeavesNoFiles() = temp { root ->
        val launched = AtomicInteger(); val commands = CopyOnWriteArrayList<List<String>>()
        val fake = FakePiper()
        val work = File(root, "voz").canonicalFile
        val tts = PiperSpeech(installedPiper(root), work) { cmd, _ -> launched.incrementAndGet(); commands += cmd; fake }
        assertEquals(SpeechAvailability.Ready, tts.availability())
        val a = runBlocking { tts.synthesize("Kaixo, Ane naiz.") }
        val b = runBlocking { tts.synthesize("Autobusa zortzi eta erdietan ateratzen da.") }
        assertEquals(1, launched.get(), "the voice stays loaded between phrases")
        assertTrue(LocalWav.validate(a) > 0 && LocalWav.validate(b) > LocalWav.validate(a))
        assertEquals(listOf("Kaixo, Ane naiz.", "Autobusa zortzi eta erdietan ateratzen da."), fake.received)
        val cmd = commands.single()
        assertTrue("--json-input" in cmd && "-q" in cmd); assertTrue(cmd[cmd.indexOf("-m") + 1].endsWith(PiperConfig.DEFAULT_VOICE))
        assertEquals(work.path, cmd[cmd.indexOf("--output_dir") + 1])
        assertEquals(emptyList(), work.listFiles()!!.map { it.name }, "clips are deleted as soon as they are read")
        tts.close(); assertFalse(fake.isAlive)
    }

    @Test fun cancelledPhraseIsDroppedAndTheNextOneStillWorks() = temp { root ->
        val fake = FakePiper(delayMs = 600)
        val work = File(root, "voz").canonicalFile
        val tts = PiperSpeech(installedPiper(root), work) { _, _ -> fake }
        runBlocking {
            val slow = launch(Dispatchers.IO) { tts.synthesize("Lehenengo esaldia, bertan behera.") }
            delay(150); slow.cancel(); withTimeout(2000) { slow.join() }
            assertTrue(slow.isCancelled)
            val next = tts.synthesize("Bigarrena.")
            assertTrue(LocalWav.validate(next) > 0)
        }
        assertEquals(emptyList(), work.listFiles()!!.map { it.name }, "the late clip of the cancelled phrase is deleted")
        tts.close()
    }

    @Test fun deadProcessGivesAClearErrorAndIsRestarted() = temp { root ->
        val launched = AtomicInteger()
        val tts = PiperSpeech(installedPiper(root), File(root, "voz").canonicalFile) { _, _ -> launched.incrementAndGet(); FakePiper(dieOn = 2) }
        runBlocking { tts.synthesize("Bat.") }
        val failure = assertFailsWith<SpeechFailure> { runBlocking { tts.synthesize("Bi.") } }
        assertContains(failure.userMessage, "se cerró")
        runBlocking { tts.synthesize("Hiru.") }
        assertEquals(2, launched.get()); tts.close()
    }

    @Test fun missingRuntimeOrVoiceExplainsWhatIsMissing() = temp { root ->
        val noHome = PiperSpeech(PiperConfig(File(root, "nada")), File(root, "v1").canonicalFile) { _, _ -> error("must not launch") }
        assertContains(assertIs<SpeechAvailability.Unavailable>(noHome.availability()).reason, "No encuentro la carpeta")
        File(root, "ia").mkdirs()
        val noExe = PiperSpeech(PiperConfig(File(root, "ia")), File(root, "v2").canonicalFile) { _, _ -> error("must not launch") }
        assertContains(assertIs<SpeechAvailability.Unavailable>(noExe.availability()).reason, "Falta piper.exe")
        File(root, "ia/piper/piper").mkdirs(); File(root, "ia/piper/piper/piper.exe").writeText("")
        val noVoice = PiperSpeech(PiperConfig(File(root, "ia")), File(root, "v3").canonicalFile) { _, _ -> error("must not launch") }
        val reason = assertIs<SpeechAvailability.Unavailable>(noVoice.availability()).reason
        assertContains(reason, "Falta la voz Antton"); assertContains(reason, "funciona igual")
        assertContains(assertFailsWith<SpeechFailure> { runBlocking { noVoice.synthesize("Kaixo") } }.userMessage, "Falta la voz")
        assertIs<SpeechAvailability.Unavailable>(UnavailableSpeech.availability())
    }

    // ---------- Controller: normalization, chunks, playback through AudioSession, stop ----------
    private class FakeAudio(val clipMs: Long = 150) : AudioPort {
        val played = CopyOnWriteArrayList<Int>()
        @Volatile private var snap = PlaybackSnapshot()
        @Volatile private var generation = 0
        override fun playback() = snap
        override fun pause() {}
        override fun resume() {}
        override fun play(file: File, speed: Float) {
            val ms = LocalWav.read(file).let(LocalWav::validate); played += ms
            val g = ++generation; snap = PlaybackSnapshot(PlaybackState.PLAYING, durationMs = ms)
            Thread { Thread.sleep(clipMs); synchronized(this) { if (generation == g) snap = snap.copy(state = PlaybackState.COMPLETED) } }.start()
        }
        override fun record(file: File, finished: (String) -> Unit, progress: (CaptureProgress) -> Unit) = error("no recording")
        override fun stop() { synchronized(this) { generation++; snap = PlaybackSnapshot() } }
    }
    private class FakeSynth(val unavailable: String? = null, val delayMs: Long = 0) : SpeechSynthesizer {
        val texts = CopyOnWriteArrayList<String>()
        override fun availability() = unavailable?.let { SpeechAvailability.Unavailable(it) } ?: SpeechAvailability.Ready
        override suspend fun synthesize(text: String): ByteArray { texts += text; delay(delayMs); return Wav.wrap(ByteArray(16000)) }
    }
    private fun eventually(check: () -> Boolean) { val end = System.nanoTime() + 5_000_000_000; while (!check()) { check(System.nanoTime() < end) { "timeout" }; Thread.sleep(10) } }

    @Test fun controllerNormalizesSpeaksEveryChunkAndShowsTheNoticeOnce() = temp { root ->
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        val audio = FakeAudio(); val synth = FakeSynth()
        val session = AudioSession(audio, File(root, "voz").canonicalFile)
        try {
            val c = SpeechController(synth, session, scope, Dispatchers.IO, pollMillis = 10)
            c.speak("Autobusa 8:30ean ateratzen da. Eta zu?")
            assertTrue(c.view.value.notice); assertEquals(SpeechPhase.PREPARING, c.view.value.phase)
            eventually { c.view.value.phase == SpeechPhase.PLAYING }
            eventually { c.view.value.phase == SpeechPhase.IDLE }
            assertEquals(listOf("Autobusa zortzi eta erdietan ateratzen da.", "Eta zu?"), synth.texts)
            assertEquals(2, audio.played.size); assertNotNull(c.view.value.firstClipMillis); assertContains(c.view.value.message, "terminada")
            c.speak("Kaixo."); assertFalse(c.view.value.notice, "the synthetic-voice notice is shown only the first time")
            eventually { c.view.value.phase == SpeechPhase.IDLE }
            // Nothing stays on disk after the session is closed.
            c.close(); assertEquals(emptyList(), File(root, "voz").listFiles()!!.filter { it.name.endsWith(".wav") }.map { it.name })
        } finally { scope.cancel() }
    }

    @Test fun toggleStopsSynthesisAndAudioAndAMissingVoiceNeverThrows() = temp { root ->
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        try {
            val audio = FakeAudio(clipMs = 5000)
            val c = SpeechController(FakeSynth(), AudioSession(audio, File(root, "a").canonicalFile), scope, Dispatchers.IO, 10)
            c.toggle("Kaixo."); eventually { c.view.value.phase == SpeechPhase.PLAYING }
            c.toggle("Kaixo.")
            assertEquals(SpeechPhase.IDLE, c.view.value.phase); Thread.sleep(100)
            assertEquals(PlaybackState.STOPPED, audio.playback().state, "audio stopped at once")
            // Stop while still synthesizing: no audio starts afterwards.
            val slow = FakeAudio()
            val c2 = SpeechController(FakeSynth(delayMs = 400), AudioSession(slow, File(root, "b").canonicalFile), scope, Dispatchers.IO, 10)
            c2.speak("Kaixo."); Thread.sleep(100); c2.stop(); Thread.sleep(600)
            assertEquals(0, slow.played.size); assertEquals(SpeechPhase.IDLE, c2.view.value.phase)
            // Missing piper or voice: an error message, nothing thrown, nothing played.
            val none = FakeAudio()
            val c3 = SpeechController(FakeSynth(unavailable = "Falta la voz Antton"), AudioSession(none, File(root, "c").canonicalFile), scope, Dispatchers.IO, 10)
            c3.speak("Kaixo."); eventually { c3.view.value.phase == SpeechPhase.ERROR }
            assertEquals("Falta la voz Antton", c3.view.value.message); assertEquals(0, none.played.size)
        } finally { scope.cancel() }
    }

    @Test fun correctedSentenceIsExtractedForTheSpeaker() {
        assertEquals("Ni Ane naiz eta Donostian bizi naiz.", correctedSentence("Frase corregida: Ni Ane naiz eta Donostian bizi naiz.\n\nCambio: …"))
        assertNull(correctedSentence("Frase corregida: ya es correcta\nCambio: ninguno"))
        assertNull(correctedSentence("Sin formato"))
    }

    private fun temp(block: (File) -> Unit) {
        val root = Files.createTempDirectory("speech-test-").toFile().canonicalFile
        try { block(root) } finally {
            check(root.parentFile == File(System.getProperty("java.io.tmpdir")).canonicalFile && root.name.startsWith("speech-test-"))
            root.deleteRecursively()
        }
    }
}
