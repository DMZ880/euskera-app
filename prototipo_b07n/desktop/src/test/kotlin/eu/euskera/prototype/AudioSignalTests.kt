package eu.euskera.prototype

import kotlin.test.*
import org.junit.Test

class AudioSignalTests {
    @Test fun signedPcmAndWavRoundTrip() {
        val samples = shortArrayOf(0, 1, -1, 32767, -32768)
        assertEquals(32768, PcmSignal.peak(samples))
        assertContentEquals(byteArrayOf(0,0,1,0,-1,-1,-1,127,0,-128), PcmSignal.littleEndian(samples))
        val wav = Wav.wrap(PcmSignal.littleEndian(ShortArray(160000) { samples[it % samples.size] }))
        assertEquals(320044, wav.size)
        assertEquals(10000, Wav.durationMs(wav))
        assertContentEquals(PcmSignal.littleEndian(samples), wav.copyOfRange(44, 54))
    }
    @Test fun silenceLowLevelAndPartialBuffers() {
        assertEquals(0, PcmSignal.peak(ShortArray(1600)))
        assertTrue(PcmSignal.peak(shortArrayOf(-31, 31)) < PcmSignal.MIN_PEAK)
        assertTrue(PcmSignal.peak(shortArrayOf(-32)) >= PcmSignal.MIN_PEAK)
        assertEquals(12, PcmSignal.peak(shortArrayOf(-12, 32767), 1))
        assertContentEquals(byteArrayOf(-12, -1), PcmSignal.littleEndian(shortArrayOf(-12, 32767), 1))
    }
}
