package eu.euskera.prototype

import androidx.compose.runtime.staticCompositionLocalOf
import java.util.concurrent.Executors
import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * The app's own sounds, synthesised here from a few plucked notes: no recordings or third-party files.
 * They are short and quiet, never the only feedback (the text and its live region always say the same) and can be
 * silenced from the gear in the header.
 */
enum class SoundCue {
    /** Accepted answer: two rising notes. */
    CORRECT,
    /** Not accepted yet: one low, soft note that glides down a little. Not a buzzer. */
    NOT_YET,
    /** A unit finished: a short rising arpeggio. */
    UNIT_DONE
}

object StudySounds {
    const val SAMPLE_RATE = 44_100
    /** Loudest sample as a fraction of full scale: kept low so the cues sit under the reading voice. */
    const val PEAK = 0.22

    private data class Note(val startMs: Int, val hz: Double, val lengthMs: Int, val gain: Double = 1.0, val glideTo: Double = hz)

    private fun notes(cue: SoundCue) = when (cue) {
        SoundCue.CORRECT -> listOf(Note(0, 659.26, 170), Note(85, 987.77, 240))
        SoundCue.NOT_YET -> listOf(Note(0, 329.63, 260, 0.8, glideTo = 293.66))
        SoundCue.UNIT_DONE -> listOf(Note(0, 523.25, 220), Note(90, 659.26, 220), Note(180, 783.99, 240), Note(270, 1046.5, 480))
    }

    /** Mono 16-bit samples for [cue]. Pure and deterministic, so it can be checked without a sound card. */
    fun synthesize(cue: SoundCue, sampleRate: Int = SAMPLE_RATE): ShortArray {
        val notes = notes(cue)
        val total = notes.maxOf { it.startMs + it.lengthMs } * sampleRate / 1000
        val mix = DoubleArray(total)
        notes.forEach { note ->
            val start = note.startMs * sampleRate / 1000
            val length = note.lengthMs * sampleRate / 1000
            var phase = 0.0
            for (i in 0 until length) {
                val t = i.toDouble() / length
                val hz = note.hz + (note.glideTo - note.hz) * t
                phase += 2 * PI * hz / sampleRate
                // Plucked timbre: fundamental with two soft harmonics, 4 ms attack, exponential decay.
                val tone = sin(phase) + 0.28 * sin(2 * phase) + 0.08 * sin(3 * phase)
                val attack = minOf(1.0, i / (0.004 * sampleRate))
                val decay = exp(-4.2 * t)
                mix[start + i] += tone * attack * decay * note.gain
            }
        }
        // Fade the last 12 ms to silence so the cue never ends on a click, then scale to the fixed peak.
        val fade = (0.012 * sampleRate).toInt()
        for (i in 0 until fade) mix[total - 1 - i] *= i.toDouble() / fade
        val loudest = mix.maxOf { kotlin.math.abs(it) }.takeIf { it > 0 } ?: 1.0
        return ShortArray(total) { (mix[it] / loudest * PEAK * Short.MAX_VALUE).roundToInt().toShort() }
    }

    private val player = Executors.newSingleThreadExecutor { Thread(it, "study-sounds").apply { isDaemon = true } }
    private val cache = java.util.concurrent.ConcurrentHashMap<SoundCue, ByteArray>()

    /** Plays [cue] on its own thread; a missing or busy sound device is ignored. */
    fun play(cue: SoundCue) {
        player.execute {
            runCatching {
                val bytes = cache.getOrPut(cue) {
                    val samples = synthesize(cue)
                    ByteArray(samples.size * 2).also { out -> samples.forEachIndexed { i, s ->
                        out[2 * i] = (s.toInt() and 0xFF).toByte(); out[2 * i + 1] = (s.toInt() shr 8).toByte() } }
                }
                val format = AudioFormat(SAMPLE_RATE.toFloat(), 16, 1, true, false)
                AudioSystem.getSourceDataLine(format).use { line ->
                    line.open(format); line.start(); line.write(bytes, 0, bytes.size); line.drain()
                }
            }
        }
    }
}

/** What the screens call to sound a cue; it does nothing when sounds are off or outside the app. */
val LocalStudySounds = staticCompositionLocalOf<(SoundCue) -> Unit> { {} }
