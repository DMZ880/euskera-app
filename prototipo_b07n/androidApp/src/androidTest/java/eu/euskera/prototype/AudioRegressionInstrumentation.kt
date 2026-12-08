package eu.euskera.prototype

import android.app.Activity
import android.app.Instrumentation
import android.content.Intent
import android.os.Bundle
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.math.sin

/** No third-party test runtime; no host microphone or voice used. */
class AudioRegressionInstrumentation : Instrumentation() {
    private var mode: String? = null
    override fun onCreate(arguments: Bundle?) { mode = arguments?.getString("mode"); super.onCreate(arguments); start() }
    private class SyntheticInput(
        private val amplitude: Int = 4000,
        private val readError: Int? = null,
        private val empty: Boolean = false,
        override val silenced: Boolean = false,
        private val waitAtRead: CountDownLatch? = null,
        private val resumeRead: CountDownLatch? = null
    ) : RecordingInput {
        private var position = 0
        @Volatile var released = false
        @Volatile var stopped = false
        override fun start() {}
        override fun read(samples: ShortArray, count: Int): Int {
            waitAtRead?.countDown()
            resumeRead?.await(3, TimeUnit.SECONDS)
            readError?.let { return it }
            if (empty) return 0
            repeat(count) { samples[it] = (sin((position++ * 2 * Math.PI * 440) / Wav.RATE) * amplitude).toInt().toShort() }
            return count
        }
        override fun stop() { stopped = true }
        override fun release() { released = true }
        override val description = "entrada sintética de prueba"
    }
    override fun onStart() {
        if (mode == "d05-ui" || mode=="d05-ui-reopen") { StudyUiRegression.run(this,mode=="d05-ui-reopen",personalData=true); return }
        if (mode == "study-ui" || mode=="study-ui-reopen") { StudyUiRegression.run(this,mode=="study-ui-reopen"); return }
        if (mode == "b27") { PrivacyRegression.run(this); return }
        if (mode == "b16") { BackupRegression.run(this); return }
        if (mode == "b13") { B13AudioRegression.run(this); return }
        if (mode == "learning") { LearningRegression.run(this); return }
        val report = StringBuilder()
        var activity: MainActivity? = null
        try {
            activity = startActivitySync(Intent(targetContext, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) as MainActivity
            val host = activity
            val file = File(targetContext.cacheDir, "audio-regression.wav")
            if (mode == "denied") {
                var requested = false
                val messages = CopyOnWriteArrayList<String>()
                val denied = AndroidAudio(host, { requested = true }, { error("Input opened without permission") })
                try {
                    denied.record(file, { messages.add(it) })
                    check(requested && messages.isEmpty())
                    denied.permissionResult(false)
                    check(messages.single().contains("denegado") && !file.exists())
                    report.appendLine("PASS denied permission: input closed, no WAV, readable status")
                    denied.record(file, { messages.add(it) })
                    denied.stop()
                    denied.permissionResult(true)
                    Thread.sleep(100)
                    check(messages.size == 2 && messages.last().contains("cancelada") && !file.exists())
                    report.appendLine("PASS cancelled permission request: late grant does not reopen input")
                } finally { denied.close(); file.delete() }
                finish(Activity.RESULT_OK, Bundle().apply { putString("stream", "\n$report") })
                return
            }
            fun scenario(name: String, input: SyntheticInput, expectReady: Boolean, expectedMessage: String) {
                val done = CountDownLatch(1)
                var result = ""
                val progress = CopyOnWriteArrayList<CaptureProgress>()
                val audio = AndroidAudio(host, { error("Permission must be granted by test command") }, { input })
                try {
                    audio.record(file, { result = it; done.countDown() }, { progress.add(it) })
                    check(done.await(6, TimeUnit.SECONDS)) { "$name timed out" }
                    check(result.contains(expectedMessage, ignoreCase = true)) { "$name: $result" }
                    check(file.exists() == expectReady) { "$name wrong file state" }
                    check(input.released) { "$name input was not released before completion" }
                    if (expectReady) {
                        val bytes = file.readBytes()
                        check(Wav.durationMs(bytes) == 10000)
                        val expected = Wav.tone(10)
                        check(bytes.contentEquals(expected)) { "Captured PCM differs from the original synthetic signal" }
                        check(progress.first().level > 0 && progress.last().secondsRemaining == 0)
                        audio.play(file, 1f) // Real Android MediaPlayer decoding/routing; no audibility claim.
                        Thread.sleep(150)
                        check(file.exists()) { "Playback deleted completed capture" }
                    }
                    report.appendLine("PASS $name: $result")
                } finally { audio.close(); file.delete() }
            }
            scenario("PCM16 signal, WAV and MediaPlayer", SyntheticInput(), true, "lista")
            scenario("digital silence", SyntheticInput(amplitude = 0), false, "silencio")
            scenario("near silence", SyntheticInput(amplitude = 10), false, "silencio")
            scenario("Android silenced input", SyntheticInput(silenced = true), false, "silenciando")
            scenario("native read error", SyntheticInput(readError = -6), false, "-6")
            scenario("no data timeout", SyntheticInput(empty = true), false, "a tiempo")

            val nativeDone = CountDownLatch(1)
            var nativeResult = ""
            val nativeAudio = AndroidAudio(host, { error("Missing permission") })
            try {
                nativeAudio.record(file, { nativeResult = it; nativeDone.countDown() })
                check(nativeDone.await(16, TimeUnit.SECONDS)) { "Native input timed out" }
                check(!file.exists() && (nativeResult.contains("silencio") || nativeResult.contains("a tiempo") || nativeResult.contains("silenciando"))) { nativeResult }
                report.appendLine("PASS real AudioRecord with emulator host input disabled: $nativeResult")
            } finally { nativeAudio.close(); file.delete() }

            val entered = CountDownLatch(1)
            val resume = CountDownLatch(1)
            val blocked = SyntheticInput(waitAtRead = entered, resumeRead = resume)
            val callbacks = CopyOnWriteArrayList<String>()
            val retryInput = SyntheticInput()
            var opened = 0
            val audio = AndroidAudio(host, {}, { if (opened++ == 0) blocked else retryInput })
            try {
                audio.record(file, { callbacks.add(it) })
                check(entered.await(3, TimeUnit.SECONDS))
                check(runCatching { audio.play(file, 1f) }.isFailure) { "Playback should not interrupt recording" }
                audio.stop()
                resume.countDown()
                val deadline = System.currentTimeMillis() + 3000
                while (!blocked.released && System.currentTimeMillis() < deadline) Thread.sleep(10)
                check(blocked.released && blocked.stopped && !file.exists())
                check(callbacks.size == 1 && callbacks.single().contains("cancelada")) { callbacks.toString() }
                report.appendLine("PASS cancel in-flight read: no stale completion, file or unreleased input")
                val retryDone = CountDownLatch(1)
                audio.record(file, { callbacks.add(it); retryDone.countDown() })
                check(retryDone.await(3, TimeUnit.SECONDS))
                check(callbacks.size == 2 && callbacks.last().contains("lista") && retryInput.released)
                check(Wav.durationMs(file.readBytes()) == 10000)
                report.appendLine("PASS record again after cancellation: new capture survives old worker cleanup")
            } finally { resume.countDown(); audio.close(); file.delete() }

            // Stale permission delivery after cancellation must never reopen the microphone.
            val oldPermission = AndroidAudio(host, {}, { error("Cancelled capture reopened input") })
            oldPermission.permissionResult(true)
            oldPermission.close()
            report.appendLine("PASS permission result without pending consent ignored")
            finish(Activity.RESULT_OK, Bundle().apply { putString("stream", "\n$report") })
        } catch (t: Throwable) {
            finish(Activity.RESULT_CANCELED, Bundle().apply { putString("stream", "\n$report\nFAIL ${t.stackTraceToString()}") })
        } finally { activity?.let { runOnMainSync { it.finish() } } }
    }
}
