package eu.euskera.prototype

import android.app.Activity
import android.app.Instrumentation
import android.content.Intent
import android.os.Bundle
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/** Synthetic-only mode. Does not grant OS permissions or open a real microphone. */
object B13AudioRegression {
    private class Input(private val silence: Boolean = false, private val revoke: (() -> Unit)? = null) : RecordingInput {
        var released = false
        override val silenced = false
        override val description = "synthetic B13"
        override fun start() {}
        override fun stop() {}
        override fun release() { released = true }
        override fun read(samples: ShortArray, count: Int): Int {
            repeat(count) { samples[it] = if (silence) 0 else (if (it % 2 == 0) 4000 else -4000).toShort() }
            revoke?.invoke(); return count
        }
    }
    fun run(i: Instrumentation) {
        val report = StringBuilder(); var failures = 0
        val root = File(i.targetContext.cacheDir, "b13-regression-${uuid()}").canonicalFile
        var activity: MainActivity? = null
        fun test(name: String, block: () -> Unit) {
            try { block(); report.appendLine("PASS $name") }
            catch (e: Throwable) { failures++; report.appendLine("FAIL $name: ${e.stackTraceToString()}") }
        }
        try {
            root.mkdirs()
            AudioScenarios.names.forEach { name -> test("logic:$name") { AudioScenarios.run(name, File(root, name)) } }
            activity = i.startActivitySync(Intent(i.targetContext, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) as MainActivity
            val host = activity
            val file = File(root, "native.wav")
            for (scenario in listOf("signal", "silence", "revoked")) test("android:$scenario") {
                var allowed = true
                val input = Input(scenario == "silence", if (scenario == "revoked") ({ allowed = false }) else null)
                val audio = AndroidAudio(host, { error("No system dialog expected") }, { input }, { allowed })
                val done = CountDownLatch(1); var message = ""
                try {
                    audio.record(file, { message = it; done.countDown() })
                    check(done.await(6, TimeUnit.SECONDS))
                    check(input.released && file.exists() == (scenario == "signal")) { message }
                    if (scenario == "signal") check(Wav.durationMs(file.readBytes()) == 10000)
                    if (scenario == "silence") check(message.contains("silencio"))
                    if (scenario == "revoked") check(message.contains("revocado"))
                } finally { audio.close(); file.delete() }
            }
            test("android:permission-denied-and-late-result") {
                var requested = 0; var messages = 0
                val audio = AndroidAudio(host, { requested++ }, { error("Microphone must remain closed") }, { false })
                try {
                    audio.record(file, { messages++ }); check(requested == 1)
                    audio.permissionResult(false); check(messages == 1 && !file.exists())
                    audio.record(file, { messages++ }); audio.stop(); audio.permissionResult(true)
                    check(messages == 2 && !file.exists())
                } finally { audio.close() }
            }
            test("android:MediaPlayer-speeds-pause-resume-stop") {
                file.writeBytes(Wav.tone(5))
                val audio = AndroidAudio(host, {}, { error("No microphone expected") }, { false })
                try {
                    // MediaPlayer stays on the main looper so completion/error callbacks are delivered.
                    for (speed in listOf(.75f, 1f, 1.25f)) {
                        i.runOnMainSync { audio.play(file, speed); check(audio.playback().speed == speed); audio.pause(); check(audio.playback().state == PlaybackState.PAUSED); audio.resume() }
                        Thread.sleep(100)
                        i.runOnMainSync { check(audio.playback().state == PlaybackState.PLAYING); check(audio.playback().positionMs > 0); audio.stop() }
                    }
                } finally { i.runOnMainSync { audio.close() }; file.delete() }
            }
        } catch (e: Throwable) { failures++; report.appendLine("FAIL setup: ${e.stackTraceToString()}") }
        finally {
            activity?.let { host -> i.runOnMainSync { host.finish() } }
            check(root.parentFile == i.targetContext.cacheDir.canonicalFile && root.name.startsWith("b13-regression-"))
            root.deleteRecursively()
        }
        report.appendLine("B13 failures=$failures; no physical capture, audibility or tonal acceptance")
        i.finish(if (failures == 0) Activity.RESULT_OK else Activity.RESULT_CANCELED, Bundle().apply { putString("stream", "\n$report") })
    }
}
