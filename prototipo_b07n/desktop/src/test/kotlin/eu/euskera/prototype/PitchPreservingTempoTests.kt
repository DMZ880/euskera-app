package eu.euskera.prototype

import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.*
import kotlin.test.*
import org.junit.Test

/** Original analytical fixtures, no human voice or licensed course material. */
class PitchPreservingTempoTests {
    private fun fixture(count: Int, signal: (Int) -> Double): ByteArray =
        Wav.wrap(PcmSignal.littleEndian(ShortArray(count) { signal(it).roundToInt().coerceIn(-32768, 32767).toShort() }))
    private fun sine(hz: Double, i: Int) = sin(2 * PI * hz * i / Wav.RATE)
    private fun pcm(wav: ByteArray): ShortArray {
        val b = ByteBuffer.wrap(wav, 44, wav.size - 44).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer()
        return ShortArray(b.remaining()).also { b.get(it) }
    }
    private fun assertLength(source: ByteArray, result: ByteArray, speed: Float) {
        val expected = ((source.size - 44) / 2 / speed.toDouble()).roundToInt()
        assertEquals(44 + expected * 2, result.size) // <= .5 sample rounding; no padding silence as duration substitute.
        assertEquals(Wav.RATE, ByteBuffer.wrap(result).order(ByteOrder.LITTLE_ENDIAN).getInt(24))
        Wav.durationMs(result) // Includes RIFF/data size, PCM16 mono and rate checks, permits 40 s playback.
    }
    // Independent interpolated positive zero crossings on the rendered waveform, not API parameters.
    private fun frequency(samples: ShortArray, from: Int, until: Int): Double {
        val crossings = (from + 1 until until).mapNotNull { i ->
            if (samples[i - 1] <= 0 && samples[i] > 0)
                i - 1 + (-samples[i - 1].toDouble()) / (samples[i].toDouble() - samples[i - 1]) else null
        }
        assertTrue(crossings.size > 2)
        return (crossings.size - 1) * Wav.RATE / (crossings.last() - crossings.first())
    }
    @Test fun tonesKeepPitchAndChangeActualDuration() {
        for (hz in listOf(110.0, 220.0, 440.0, 997.0, 3300.0)) {
            val source = fixture(32017) { 8000 * sine(hz, it) }
            for (speed in PitchPreservingTempo.speeds) {
                val result = PitchPreservingTempo.process(source, speed)
                assertLength(source, result, speed)
                val samples = pcm(result)
                val measured = frequency(samples, 3200, samples.size - 3200)
                val error = abs(measured / hz - 1)
                println("TEMPO tone=$hz speed=$speed frames=${samples.size} hz=$measured relative_error=$error tolerance=0.01")
                assertTrue(error <= .01, "$hz at $speed: $measured Hz exceeds 1%")
                val rms = sqrt(samples.sliceArray(3200 until samples.size - 3200).sumOf { it.toDouble() * it } / (samples.size - 6400))
                assertTrue(rms in 4000.0..6500.0, "Tone lost or amplified: rms=$rms")
            }
        }
    }
    @Test fun harmonicFixturePreservesFundamentalAndPartials() {
        val source = fixture(48000) { 6000 * sine(200.0, it) + 3000 * sine(600.0, it) + 1500 * sine(1000.0, it) }
        for (speed in PitchPreservingTempo.speeds) {
            val result = PitchPreservingTempo.process(source, speed); assertLength(source, result, speed)
            val samples = pcm(result)
            // Independent DFT search: all partial peaks within 1% of their original frequency.
            fun energy(hz: Double): Double {
                var re = 0.0; var im = 0.0
                for (i in 0 until 8000) {
                    val v = samples[4000 + i] * (.5 - .5 * cos(2 * PI * i / 7999))
                    re += v * cos(2 * PI * hz * i / Wav.RATE)
                    im += v * sin(2 * PI * hz * i / Wav.RATE)
                }
                return re * re + im * im
            }
            for (hz in listOf(200.0, 600.0, 1000.0)) {
                val peak = (-40..40).map { hz * (1 + it / 200.0) }.maxBy(::energy)
                println("TEMPO harmonic=$hz speed=$speed peak=$peak tolerance=1%")
                assertTrue(abs(peak / hz - 1) <= .01)
                assertTrue(energy(hz) > 1e12, "Missing partial $hz")
            }
        }
    }
    @Test fun changingPitchAndSilenceFollowScaledTimeline() {
        val source = fixture(64000) { i -> when (i / 16000) {
            0 -> 8000 * sine(220.0, i); 1 -> 0.0; 2 -> 8000 * sine(440.0, i); else -> 8000 * sine(330.0, i)
        } }
        for (speed in PitchPreservingTempo.speeds) {
            val result = PitchPreservingTempo.process(source, speed); assertLength(source, result, speed)
            val samples = pcm(result)
            for ((second, hz) in listOf(0 to 220.0, 2 to 440.0, 3 to 330.0)) {
                val start = ((second + .2) * Wav.RATE / speed).toInt()
                val end = ((second + .8) * Wav.RATE / speed).toInt()
                assertTrue(abs(frequency(samples, start, end) / hz - 1) <= .01)
            }
            val silent = samples.sliceArray((1.2 * Wav.RATE / speed).toInt() until (1.8 * Wav.RATE / speed).toInt())
            assertEquals(0, PcmSignal.peak(silent))
        }
    }
    @Test fun identitySilenceShortAndMaximumInputs() {
        val source = fixture(16017) { if (it % 2 == 0) 32767.0 else -32768.0 }
        assertContentEquals(source, PitchPreservingTempo.process(source, 1f))
        for (count in listOf(16, 159, 640, 480000)) for (speed in PitchPreservingTempo.speeds) {
            val silence = fixture(count) { 0.0 }
            val result = PitchPreservingTempo.process(silence, speed)
            assertLength(silence, result, speed); assertEquals(0, PcmSignal.peak(pcm(result)))
        }
        val maximum = Wav.tone(30)
        for (speed in listOf(.75f, 1.25f)) {
            val result = PitchPreservingTempo.process(maximum, speed); assertLength(maximum, result, speed)
            val samples = pcm(result)
            assertTrue(abs(frequency(samples, 3200, samples.size - 3200) / 440 - 1) <= .01)
        }
    }
    @Test fun rejectsUnsupportedSpeedsAndMalformedOrUnsupportedFormats() {
        val good = Wav.tone(1)
        for (speed in listOf(0f, .5f, 2f, Float.NaN, Float.POSITIVE_INFINITY))
            assertFailsWith<IllegalArgumentException> { PitchPreservingTempo.process(good, speed) }
        val invalid = listOf(ByteArray(0), "ID3 synthetic MP3".toByteArray(), "OggS synthetic OGG".toByteArray(),
            good.copyOf(43), good + byteArrayOf(0, 0), Wav.wrap(ByteArray(0)), Wav.wrap(ByteArray(960002))) +
            listOf(20 to 3, 22 to 2, 24 to 44100, 28 to 64000, 32 to 4, 34 to 8, 36 to 0).map { (offset, value) ->
                good.copyOf().also { ByteBuffer.wrap(it).order(ByteOrder.LITTLE_ENDIAN).putInt(offset, value) }
            }
        for (bytes in invalid) for (speed in PitchPreservingTempo.speeds)
            assertFailsWith<IllegalArgumentException> { PitchPreservingTempo.process(bytes, speed) }
    }
}
