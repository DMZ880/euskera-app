package eu.euskera.prototype

import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.*

/** Bounded WSOLA for the B13 canonical WAV profile. No resampling or disk intermediates.
 * Frames keep their original sample spacing; similarity alignment avoids phase jumps.
 * This is time scaling, not phonetic analysis. Transients may still sound different.
 */
internal object PitchPreservingTempo {
    val speeds: Set<Float> = setOf(.75f, 1f, 1.25f)
    private const val WINDOW = 640 // 40 ms at 16 kHz
    private const val HOP = 160 // 10 ms synthesis hop
    private const val SEARCH = 160 // +/- 10 ms about the absolute analysis timeline
    private val window = DoubleArray(WINDOW) { .5 - .5 * cos(2 * PI * (it + .5) / WINDOW) }

    fun process(wav: ByteArray, speed: Float): ByteArray {
        require(speed in speeds) { "TEMPO_SPEED: use 0.75, 1 or 1.25" }
        LocalWav.validate(wav) // Validate BEFORE identity path or allocating output.
        if (speed == 1f) return wav.copyOf()
        val buffer = ByteBuffer.wrap(wav, 44, wav.size - 44).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer()
        val input = ShortArray(buffer.remaining()); buffer.get(input)
        val count = (input.size / speed.toDouble()).roundToInt()
        val sum = DoubleArray(count)
        val weight = DoubleArray(count)
        fun sample(index: Int): Double = if (index in input.indices) input[index].toDouble() else 0.0
        var previous = 0
        // Include a pre-roll frame so even very short files have a supported window.
        var output = -WINDOW / 2
        while (output < count) {
            val nominal = (output * speed).roundToInt()
            var chosen = nominal
            if (output > -WINDOW / 2) {
                val expected = previous + HOP
                fun score(candidate: Int): Double {
                    var dot = 0.0; var left = 0.0; var right = 0.0
                    // Coarse correlation samples, full-sample offset refinement below.
                    for (i in 0 until WINDOW - HOP step 4) {
                        val a = sample(expected + i); val b = sample(candidate + i)
                        dot += a * b; left += a * a; right += b * b
                    }
                    return if (left < 1 || right < 1) -2.0 else dot / sqrt(left * right)
                }
                var best = score(nominal)
                fun consider(candidate: Int) {
                    val value = score(candidate)
                    if (value > best + 1e-10 || (abs(value - best) <= 1e-10 && abs(candidate - nominal) < abs(chosen - nominal))) {
                        best = value; chosen = candidate
                    }
                }
                for (offset in -SEARCH..SEARCH step 8) consider(nominal + offset)
                val coarse = chosen
                for (candidate in maxOf(nominal - SEARCH, coarse - 7)..minOf(nominal + SEARCH, coarse + 7)) consider(candidate)
            }
            for (i in 0 until WINDOW) {
                val target = output + i
                if (target in sum.indices) {
                    sum[target] += sample(chosen + i) * window[i]
                    weight[target] += window[i]
                }
            }
            previous = chosen
            output += HOP
        }
        val pcm = ShortArray(count) { (sum[it] / weight[it]).roundToInt().coerceIn(-32768, 32767).toShort() }
        // Output can be 40 s at .75x; it is playback-only, never re-admitted as source media.
        return Wav.wrap(PcmSignal.littleEndian(pcm))
    }
}
