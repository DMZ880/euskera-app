package eu.euskera.prototype

import java.io.File
import java.time.Instant

object Probe {
    fun run(args: List<String>) {
        val directory=File(args[0]); val command=args[1]
        Store(directory).use { s ->
            when(command) {
                "save" -> { s.save(args[2]); println(obj("attempts" to kotlinx.serialization.json.JsonArray(List(s.attempts().size) { kotlinx.serialization.json.JsonNull }))) }
                "snapshot" -> println(obj("attempts" to kotlinx.serialization.json.JsonArray(List(s.attempts().size) { kotlinx.serialization.json.JsonNull })))
                "crash" -> {
                    val point=args[2].toInt()
                    s.transaction { s.applyEvent(Event("10000000-0000-4000-8000-000000000001","10000000-0000-4000-8000-000000000002","attempt","Etenaldia ñ",Instant.now().toString())) { if(it==point) Runtime.getRuntime().halt(70+point) } }
                }
                else -> error("Unknown probe")
            }
        }
    }
}
