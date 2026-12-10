package eu.euskera.prototype

import kotlinx.serialization.json.*

/** Port for the optional local text tutor. Shared code stays free of HTTP/process APIs so it also
 * compiles for Android, where [UnavailableTutor] is used. Nothing here persists or logs learner text.
 */
enum class ChatRole(val wire: String) { SYSTEM("system"), USER("user"), ASSISTANT("assistant") }
data class ChatMessage(val role: ChatRole, val content: String)
data class TutorRequest(val messages: List<ChatMessage>, val maxTokens: Int = 400, val temperature: Double = 0.2)

sealed interface TutorAvailability {
    /** Server answers /health. */
    data object Ready : TutorAvailability
    /** Runtime files present; the app may start the server. */
    data object Stopped : TutorAvailability
    /** Server process started, model still loading. */
    data object Loading : TutorAvailability
    /** Runtime or model missing, or platform without tutor. [reason] is a learner-facing message. */
    data class Unavailable(val reason: String) : TutorAvailability
}

data class TutorCompletion(val text: String, val model: String?, val generatedTokens: Int?,
    val firstTokenMillis: Long?, val totalMillis: Long)

class TutorFailure(val userMessage: String, cause: Throwable? = null) : Exception(userMessage, cause)

interface TutorService {
    /** Quick check; may do a short local network call, so call it off the UI thread. */
    fun availability(): TutorAvailability
    /** Starts the local runtime if this platform can; returns when ready or failed. */
    suspend fun start(): TutorAvailability
    /** Streams a reply. Coroutine cancellation must abort the underlying request. */
    suspend fun complete(request: TutorRequest, onDelta: (String) -> Unit): TutorCompletion
    fun close() {}
}

object UnavailableTutor : TutorService {
    const val REASON = "El tutor local solo está disponible en la aplicación de Windows. El estudio funciona igual sin él."
    override fun availability(): TutorAvailability = TutorAvailability.Unavailable(REASON)
    override suspend fun start(): TutorAvailability = availability()
    override suspend fun complete(request: TutorRequest, onDelta: (String) -> Unit): TutorCompletion = throw TutorFailure(REASON)
}

/** Monotonic turn identifiers: a reply belongs to the screen only while its turn is current. */
class TurnGate {
    private var current = 0L
    @Synchronized fun next(): Long = ++current
    @Synchronized fun invalidate() { current++ }
    @Synchronized fun isCurrent(turn: Long) = turn == current
}

/** OpenAI-compatible SSE stream as served by llama-server (/v1/chat/completions, stream=true). */
class ChatSseParser {
    var done = false; private set
    var model: String? = null; private set
    var generatedTokens: Int? = null; private set
    private val data = StringBuilder()

    /** Feed one line without its terminator. Returns the content deltas completed by this line. */
    fun feed(line: String): List<String> {
        if (done) return emptyList()
        val clean = line.removeSuffix("\r")
        if (clean.isEmpty()) return flush()
        if (clean.startsWith(":")) return emptyList()
        val field = clean.substringBefore(':')
        if (field != "data") return emptyList()
        if (data.isNotEmpty()) data.append('\n')
        data.append(clean.substringAfter(':').removePrefix(" "))
        return emptyList()
    }
    /** Call at end of stream to process a last event without a trailing blank line. */
    fun finish(): List<String> = flush()

    private fun flush(): List<String> {
        if (data.isEmpty()) return emptyList()
        val payload = data.toString(); data.clear()
        if (payload.trim() == "[DONE]") { done = true; return emptyList() }
        val json = try { Json.parseToJsonElement(payload).jsonObject } catch (_: Exception) {
            throw TutorFailure("Respuesta del tutor ilegible.")
        }
        json["error"]?.let { throw TutorFailure("El servidor del tutor devolvió un error.") }
        (json["model"] as? JsonPrimitive)?.contentOrNull?.let { model = it }
        (json["timings"] as? JsonObject)?.get("predicted_n")?.jsonPrimitive?.intOrNull?.let { generatedTokens = it }
        (json["usage"] as? JsonObject)?.get("completion_tokens")?.jsonPrimitive?.intOrNull?.let { generatedTokens = generatedTokens ?: it }
        val choice = (json["choices"] as? JsonArray)?.firstOrNull() as? JsonObject ?: return emptyList()
        val delta = (choice["delta"] as? JsonObject)?.get("content")
        return listOfNotNull((delta as? JsonPrimitive)?.contentOrNull?.takeIf { it.isNotEmpty() })
    }
}

fun chatRequestJson(request: TutorRequest): String = buildJsonObject {
    put("messages", JsonArray(request.messages.map { buildJsonObject { put("role", it.role.wire); put("content", it.content) } }))
    put("stream", true); put("temperature", request.temperature); put("max_tokens", request.maxTokens)
    put("cache_prompt", true)
}.toString()
