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
    @Synchronized override fun stop() {
        generation.incrementAndGet()
        clip?.let { it.stop(); it.close() }; clip=null
        line?.let { it.stop(); it.close() }; line=null
        capture?.delete(); capture=null
    }
    @Synchronized override fun play(file: File, speed: Float) {
        require(speed==1f) { "Velocidad distinta de 1× pendiente de validación Windows" }
        stop(); val c=AudioSystem.getClip()
        try { AudioSystem.getAudioInputStream(file).use { c.open(it) }; clip=c; c.start() }
        catch(t: Throwable) { c.close(); throw t }
    }
    @Synchronized override fun record(file: File, finished: (String) -> Unit) {
        stop(); val token=generation.get(); capture=file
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
                    val n=local.read(buf,0,minOf(buf.size,320000-bytes.size())); if(n<=0) break; bytes.write(buf,0,n)
                }
                synchronized(this) {
                    if(generation.get()==token && bytes.size()==320000) {
                        file.writeBytes(Wav.wrap(bytes.toByteArray())); capture=null
                        finished("Grabación temporal de 10 s lista. Puedes escucharla o cancelarla.")
                    }
                }
            } catch(t: Throwable) { if(generation.get()==token) finished("Micrófono no disponible o denegado: ${t.javaClass.simpleName}. Puedes seguir usando texto.") }
            finally { local?.close(); synchronized(this) { if(line===local) line=null } }
        },"microphone-explicit-consent").apply { isDaemon=true; start() }
    }
}
