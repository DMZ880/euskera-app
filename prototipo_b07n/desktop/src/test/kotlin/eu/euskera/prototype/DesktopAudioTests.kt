package eu.euskera.prototype

import org.junit.Test
import kotlin.test.*
import java.io.File
import java.lang.reflect.Proxy
import java.nio.file.Files
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import javax.sound.sampled.*

/** Exercises the actual Windows adapter with synthetic Java Sound endpoints, no hardware. */
class DesktopAudioTests {
    private class Input(val signal: ByteArray, val entered: CountDownLatch? = null, val gate: CountDownLatch? = null, val denied: Boolean = false) {
        var position = 0
        @Volatile var released = false
        val line = Proxy.newProxyInstance(javaClass.classLoader, arrayOf(TargetDataLine::class.java)) { _, method, args ->
            when (method.name) {
                "open", "start", "stop" -> null
                "close" -> { released = true; gate?.countDown(); null }
                "read" -> {
                    entered?.countDown(); gate?.await(4, TimeUnit.SECONDS)
                    if (denied) throw SecurityException("synthetic permission revoked")
                    if (released) 0 else {
                        val count = minOf(args!![2] as Int, signal.size - position)
                        signal.copyInto(args[0] as ByteArray, args[1] as Int, position, position + count); position += count; count
                    }
                }
                else -> error("Unexpected input method ${method.name}")
            }
        } as TargetDataLine
    }
    private class Output(val failOpen: Boolean = false) {
        var position = 0
        var length = 16000
        var listener: LineListener? = null
        var released = false
        var starts = 0
        var rendered = byteArrayOf()
        var rate = 0f
        val clip = Proxy.newProxyInstance(javaClass.classLoader, arrayOf(Clip::class.java)) { _, method, args ->
            when (method.name) {
                "open" -> {
                    check(!failOpen) { "synthetic output unavailable" }
                    val stream = args!![0] as AudioInputStream
                    length = stream.frameLength.toInt(); rate = stream.format.sampleRate
                    rendered = stream.readBytes(); null
                }
                "close" -> { released = true; null }
                "start" -> { starts++; null }
                "stop" -> null
                "getFramePosition" -> position
                "getFrameLength" -> length
                "getMicrosecondPosition" -> position * 1000000L / Wav.RATE
                "addLineListener" -> { listener = args!![0] as LineListener; null }
                else -> error("Unexpected output method ${method.name}")
            }
        } as Clip
    }
    private fun temp(block: (File) -> Unit) {
        val root = Files.createTempDirectory("euskera-b13-native-").toFile().canonicalFile
        try { block(root) } finally { check(root.name.startsWith("euskera-b13-native-")); root.deleteRecursively() }
    }
    @Test fun pauseResumeCompletionAndRelease() = temp { root ->
        val output = Output(); val audio = DesktopAudio(clipFactory = { output.clip })
        val file = File(root, "tone.wav").apply { writeBytes(Wav.tone(1)) }
        try {
            audio.play(file, 1f); output.position = 8000
            audio.pause(); assertEquals(PlaybackState.PAUSED, audio.playback().state); assertEquals(500, audio.playback().positionMs)
            audio.resume(); assertEquals(PlaybackState.PLAYING, audio.playback().state); assertEquals(2, output.starts)
            output.position = output.length; output.listener!!.update(LineEvent(output.clip, LineEvent.Type.STOP, output.position.toLong()))
            assertEquals(PlaybackState.COMPLETED, audio.playback().state); assertTrue(output.released)
        } finally { audio.close() }
    }
    @Test fun unsupportedSpeedAndOutputFailure() = temp { root ->
        val output = Output(failOpen = true); val audio = DesktopAudio(clipFactory = { output.clip })
        val file = File(root, "tone.wav").apply { writeBytes(Wav.tone(1)) }
        try {
            assertFailsWith<IllegalArgumentException> { audio.play(file, .5f) }
            assertFalse(output.released)
            assertFails { audio.play(file, 1f) }; assertTrue(output.released)
            assertEquals(PlaybackState.ERROR, audio.playback().state)
        } finally { audio.close() }
    }
    @Test fun threeSpeedsRenderPcmAtOriginalRateAndReportOutputTimeline() = temp { root ->
        val file = File(root, "tone.wav").apply { writeBytes(Wav.tone(5)) }
        for (speed in listOf(.75f, 1f, 1.25f)) {
            val output = Output(); val audio = DesktopAudio(clipFactory = { output.clip })
            try {
                assertEquals(setOf(.75f, 1f, 1.25f), audio.speeds)
                audio.play(file, speed)
                val frames = kotlin.math.round(80000 / speed.toDouble()).toInt()
                assertEquals(frames, output.length); assertEquals(frames * 2, output.rendered.size)
                assertEquals(16000f, output.rate)
                assertEquals(frames * 1000 / 16000, audio.playback().durationMs)
                assertEquals(speed, audio.playback().speed)
                output.position = frames / 2; audio.pause()
                val paused = audio.playback(); assertEquals(PlaybackState.PAUSED, paused.state)
                assertEquals(output.position * 1000 / 16000, paused.positionMs)
                audio.resume(); assertEquals(paused.positionMs, audio.playback().positionMs)
                audio.stop(); assertTrue(output.released); assertEquals(PlaybackState.STOPPED, audio.playback().state)
                assertEquals(160044, file.length().toInt()) // Source untouched, no processed file written.
                assertEquals(listOf("tone.wav"), root.list()!!.toList())
            } finally { audio.close() }
        }
    }
    @Test fun malformedMediaFailsBeforeOpeningOutputAtEverySpeed() = temp { root ->
        var opened = 0
        val audio = DesktopAudio(clipFactory = { opened++; error("Must not open") })
        try {
            val file = File(root, "bad.wav").apply { writeBytes(ByteArray(100)) }
            for (speed in audio.speeds) assertFailsWith<IllegalArgumentException> { audio.play(file, speed) }
            assertEquals(0, opened)
        } finally { audio.close() }
    }
    private fun capture(signal: ByteArray, expectedFile: Boolean, denied: Boolean = false) = temp { root ->
        val input = Input(signal, denied = denied); val audio = DesktopAudio(inputFactory = { input.line })
        val file = File(root, "recording.wav"); val done = CountDownLatch(1)
        var message = ""; var releasedOnCallback = false
        try {
            audio.record(file, { message = it; releasedOnCallback = input.released; done.countDown() })
            assertTrue(done.await(4, TimeUnit.SECONDS)); assertTrue(releasedOnCallback)
            assertEquals(expectedFile, file.exists(), message)
            if (expectedFile) assertContentEquals(Wav.wrap(signal), file.readBytes())
            else assertTrue(message.contains(if (denied) "denegado" else "señal") && !message.contains("revoked"), message)
        } finally { audio.close() }
    }
    @Test fun syntheticCaptureIsExactAndReleased() = capture(Wav.tone(10).copyOfRange(44, 320044), true)
    @Test fun digitalSilenceIsRejected() = capture(ByteArray(320000), false)
    @Test fun nearSilenceIsRejected() = capture(PcmSignal.littleEndian(ShortArray(160000) { 10 }), false)
    @Test fun revokedPermissionIsReportedAndCleaned() = capture(ByteArray(320000), false, denied = true)
    @Test fun cancelReadDeletesPartialAndClosesInput() = temp { root ->
        val entered = CountDownLatch(1); val gate = CountDownLatch(1)
        val input = Input(ByteArray(320000), entered, gate)
        val audio = DesktopAudio(inputFactory = { input.line }); val file = File(root, "recording.wav")
        var callbacks = 0
        try {
            audio.record(file, { synchronized(input) { callbacks++ } })
            assertTrue(entered.await(2, TimeUnit.SECONDS)); file.writeBytes(byteArrayOf(1))
            audio.stop(); assertTrue(input.released); assertFalse(file.exists())
            audio.close(); assertEquals(1, synchronized(input) { callbacks })
            assertFails { audio.record(file, {}) }
        } finally { gate.countDown(); audio.close() }
    }
    @Test fun stalledInputTimesOutAndReleases() = temp { root ->
        val input = Input(ByteArray(320000), gate = CountDownLatch(1))
        val audio = DesktopAudio(inputFactory = { input.line }); val done = CountDownLatch(1); val file = File(root, "recording.wav")
        try {
            audio.record(file, { done.countDown() }); assertTrue(done.await(4, TimeUnit.SECONDS))
            assertTrue(input.released); assertFalse(file.exists())
        } finally { audio.close() }
    }
}
