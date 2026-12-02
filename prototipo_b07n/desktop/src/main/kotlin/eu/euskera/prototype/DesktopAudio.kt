package eu.euskera.prototype

import java.io.File
import java.io.ByteArrayOutputStream
import javax.sound.sampled.*
import java.util.concurrent.atomic.AtomicLong

class DesktopAudio : AudioPort {
    private val generation=AtomicLong()
    @Volatile private var clip: Clip?=null
    @Volatile private var line: TargetDataLine?=null
    @Volatile private var capture: File?=null
    private var completion: ((String) -> Unit)?=null
    @Synchronized override fun stop() {
        generation.incrementAndGet()
        clip?.let { it.stop(); it.close() }; clip=null
        line?.let { it.stop(); it.close() }; line=null
        capture?.delete(); capture=null
        val cancelled=completion; completion=null
        cancelled?.invoke("Grabación cancelada; audio temporal borrado.")
    }
    @Synchronized override fun play(file: File, speed: Float) {
        require(speed==1f) { "Velocidad distinta de 1× pendiente de validación Windows" }
        stop(); val c=AudioSystem.getClip()
        try { AudioSystem.getAudioInputStream(file).use { c.open(it) }; clip=c; c.start() }
        catch(t: Throwable) { c.close(); throw t }
    }
    @Synchronized override fun record(file: File, finished: (String) -> Unit, progress: (CaptureProgress) -> Unit) {
        stop(); val token=generation.get(); capture=file; completion=finished
        Thread({
            var local: TargetDataLine?=null
            try {
                val format=AudioFormat(16000f,16,1,true,false)
                local=AudioSystem.getTargetDataLine(format)
                synchronized(this) {
                    if(generation.get()!=token) return@Thread
                    local.open(format); line=local; local.start()
                }
                val bytes=ByteArrayOutputStream(); val buf=ByteArray(3200)
                while(bytes.size()<320000 && generation.get()==token) {
                    val n=local.read(buf,0,minOf(buf.size,320000-bytes.size())); check(n>0) { "El micrófono no entrega audio" }; bytes.write(buf,0,n)
                    val samples=java.nio.ByteBuffer.wrap(buf,0,n).order(java.nio.ByteOrder.LITTLE_ENDIAN).asShortBuffer()
                    val block=ShortArray(n/2); samples.get(block)
                    synchronized(this) { if(generation.get()==token) progress(CaptureProgress(10-bytes.size()/32000,(PcmSignal.peak(block)/8192f).coerceIn(0f,1f),"micrófono de Windows")) }
                }
                synchronized(this) {
                    if(generation.get()==token && bytes.size()==320000) {
                        file.writeBytes(Wav.wrap(bytes.toByteArray())); capture=null; completion=null
                        finished("Grabación temporal de 10 s lista. Puedes escucharla o cancelarla.")
                    }
                }
            } catch(t: Throwable) { synchronized(this) { if(generation.get()==token) { capture?.delete(); capture=null; completion=null; finished("Micrófono no disponible o denegado: ${t.javaClass.simpleName}. Puedes seguir usando texto.") } } }
            finally { local?.close(); synchronized(this) { if(line===local) line=null } }
        },"microphone-explicit-consent").apply { isDaemon=true; start() }
    }
}
