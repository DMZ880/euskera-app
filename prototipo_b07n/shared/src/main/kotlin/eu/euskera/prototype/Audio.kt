package eu.euskera.prototype

import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.sin

object Wav {
    const val RATE=16000
    fun wrap(pcm: ByteArray): ByteArray {
        val b=ByteBuffer.allocate(44+pcm.size).order(ByteOrder.LITTLE_ENDIAN)
        b.put("RIFF".toByteArray()).putInt(36+pcm.size).put("WAVEfmt ".toByteArray()).putInt(16).putShort(1).putShort(1)
        b.putInt(RATE).putInt(RATE*2).putShort(2).putShort(16).put("data".toByteArray()).putInt(pcm.size).put(pcm)
        return b.array()
    }
    fun tone(seconds: Int): ByteArray {
        require(seconds in 1..30)
        val b=ByteBuffer.allocate(RATE*seconds*2).order(ByteOrder.LITTLE_ENDIAN)
        repeat(RATE*seconds) { b.putShort((sin(it*2*Math.PI*440/RATE)*4000).toInt().toShort()) }
        return wrap(b.array())
    }
    fun durationMs(bytes: ByteArray): Int {
        require(bytes.size>=44)
        val b=ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        require(String(bytes,0,4)=="RIFF" && String(bytes,8,8)=="WAVEfmt " && String(bytes,36,4)=="data")
        require(b.getInt(4)==bytes.size-8 && b.getInt(16)==16 && b.getShort(20).toInt()==1 && b.getShort(22).toInt()==1 && b.getInt(24)==RATE && b.getInt(28)==RATE*2 && b.getShort(32).toInt()==2 && b.getShort(34).toInt()==16)
        require(b.getInt(40)==bytes.size-44 && (bytes.size-44)%2==0)
        return (bytes.size-44)*1000/(RATE*2)
    }
}
interface AudioPort : AutoCloseable {
    val speeds: Set<Float> get() = setOf(1f)
    fun playback(): PlaybackSnapshot
    fun pause()
    fun resume()
    fun play(file: File, speed: Float)
    fun record(file: File, finished: (String) -> Unit, progress: (CaptureProgress) -> Unit = {})
    fun stop()
    override fun close() = stop()
}

enum class PlaybackState { STOPPED, PLAYING, PAUSED, COMPLETED, ERROR }
data class PlaybackSnapshot(val state: PlaybackState = PlaybackState.STOPPED, val positionMs: Int = 0,
    val durationMs: Int = 0, val speed: Float = 1f, val error: String? = null)

/** Strict, bounded local profile. No decoder-dependent acceptance of arbitrary media. */
object LocalWav {
    const val LIMIT = 960044 // 30 seconds; capture remains bounded to 10 seconds.
    fun validate(bytes: ByteArray): Int {
        require(bytes.size in 46..LIMIT) { "WAV_SIZE" }
        return Wav.durationMs(bytes).also { require(it in 1..30000) { "WAV_DURATION" } }
    }
    fun captureSignal(bytes: ByteArray): Boolean {
        if (validate(bytes) != 10000) return false
        val samples = ByteBuffer.wrap(bytes, 44, bytes.size - 44).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer()
        val pcm = ShortArray(samples.remaining()); samples.get(pcm)
        return PcmSignal.peak(pcm) >= PcmSignal.MIN_PEAK
    }
    fun read(file: File): ByteArray {
        require(file.isFile && file.length() in 46..LIMIT.toLong()) { "WAV_FILE_SIZE" }
        return file.inputStream().use { it.readBytesLimited(LIMIT) }.also(::validate)
    }
}

data class CaptureProgress(val secondsRemaining: Int, val level: Float, val input: String)

/** Signal strength only: this does not detect speech or assess pronunciation. */
object PcmSignal {
    fun peak(samples: ShortArray, count: Int = samples.size): Int {
        require(count in 0..samples.size)
        var peak = 0
        repeat(count) { peak = maxOf(peak, kotlin.math.abs(samples[it].toInt())) }
        return peak
    }
    fun littleEndian(samples: ShortArray, count: Int = samples.size): ByteArray {
        require(count in 0..samples.size)
        val buffer = ByteBuffer.allocate(count * 2).order(ByteOrder.LITTLE_ENDIAN)
        repeat(count) { buffer.putShort(samples[it]) }
        return buffer.array()
    }
    // About -60 dBFS peak. Reject empty/nearly empty captures, not quiet speech generally.
    const val MIN_PEAK = 32
}
