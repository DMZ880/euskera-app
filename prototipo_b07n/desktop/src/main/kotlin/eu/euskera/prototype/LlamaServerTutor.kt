package eu.euskera.prototype

import kotlinx.coroutines.*
import java.io.File
import java.io.InputStream
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong

/** Where the local runtime lives. Resolved from -Deuskera.ia, then EUSKERA_IA_HOME, then the default folder. */
data class LlamaConfig(val home: File, val port: Int = 8080, val modelName: String = DEFAULT_MODEL,
    val loadTimeout: Duration = Duration.ofSeconds(120), val headerTimeout: Duration = Duration.ofSeconds(60),
    val idleTimeout: Duration = Duration.ofSeconds(30)) {
    val baseUrl get() = "http://127.0.0.1:$port"
    val server get() = File(home, "llama.cpp/llama-server.exe")
    val model: File? get() = File(home, "modelos/$modelName").takeIf { it.isFile }
        ?: File(home, "modelos").listFiles { f -> f.isFile && f.name.endsWith(".gguf") && f.name.startsWith("Latxa") }?.minByOrNull { it.name }
    companion object {
        const val DEFAULT_MODEL = "Latxa-Llama-3.1-8B-Instruct.Q4_K_M.gguf"
        val DEFAULT_HOME = File(System.getProperty("user.home"), "Documents/Euskera/_ia")
        fun resolve(): LlamaConfig = LlamaConfig(
            (System.getProperty("euskera.ia") ?: System.getenv("EUSKERA_IA_HOME"))?.let(::File) ?: DEFAULT_HOME,
            port = System.getProperty("euskera.ia.port")?.toIntOrNull() ?: 8080)
    }
}

/** Client for llama-server on 127.0.0.1 plus optional ownership of its process.
 * The server process output is discarded so prompts never reach a log written by the app.
 */
class LlamaServerTutor(private val config: LlamaConfig,
    private val launcher: (List<String>, File) -> Process = { cmd, dir ->
        ProcessBuilder(cmd).directory(dir).redirectErrorStream(true).redirectOutput(ProcessBuilder.Redirect.DISCARD).start() }
) : TutorService {
    private val http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).version(HttpClient.Version.HTTP_1_1).build()
    @Volatile private var process: Process? = null

    /** True only when this app started the server (and therefore must stop it). */
    val ownsServer get() = process?.isAlive == true

    fun healthy(): Boolean = try {
        http.send(HttpRequest.newBuilder(URI("${config.baseUrl}/health")).timeout(Duration.ofSeconds(2)).GET().build(),
            HttpResponse.BodyHandlers.discarding()).statusCode() == 200
    } catch (_: Exception) { false }

    fun missing(): String? = when {
        !config.home.isDirectory -> "No encuentro la carpeta del tutor local (${config.home.path}). El estudio funciona igual sin tutor."
        !config.server.isFile -> "Falta llama-server.exe en ${File(config.home, "llama.cpp").path}. El estudio funciona igual sin tutor."
        config.model == null -> "Falta el modelo .gguf en ${File(config.home, "modelos").path}. El estudio funciona igual sin tutor."
        else -> null
    }

    override fun availability(): TutorAvailability = when {
        healthy() -> TutorAvailability.Ready
        process?.isAlive == true -> TutorAvailability.Loading
        else -> missing()?.let { TutorAvailability.Unavailable(it) } ?: TutorAvailability.Stopped
    }

    override suspend fun start(): TutorAvailability = withContext(Dispatchers.IO) {
        if (healthy()) return@withContext TutorAvailability.Ready
        missing()?.let { return@withContext TutorAvailability.Unavailable(it) }
        val running = process?.takeIf { it.isAlive } ?: synchronized(this@LlamaServerTutor) {
            process?.takeIf { it.isAlive } ?: launcher(listOf(config.server.absolutePath, "-m", config.model!!.absolutePath,
                "--host", "127.0.0.1", "--port", config.port.toString(), "-ngl", "99", "-c", "4096", "--no-webui", "--log-disable"),
                config.server.parentFile).also { process = it }
        }
        val deadline = System.nanoTime() + config.loadTimeout.toNanos()
        while (System.nanoTime() < deadline) {
            ensureActive()
            if (healthy()) return@withContext TutorAvailability.Ready
            if (!running.isAlive) {
                process = null
                return@withContext TutorAvailability.Unavailable("El tutor local se cerró al cargar el modelo (¿falta memoria de vídeo o el puerto ${config.port} está ocupado?). El estudio funciona igual.")
            }
            delay(250)
        }
        stop()
        TutorAvailability.Unavailable("El modelo tardó demasiado en cargar. El estudio funciona igual; puedes reintentar.")
    }

    override suspend fun complete(request: TutorRequest, onDelta: (String) -> Unit): TutorCompletion = withContext(Dispatchers.IO) {
        val started = System.nanoTime()
        val post = HttpRequest.newBuilder(URI("${config.baseUrl}/v1/chat/completions")).timeout(config.headerTimeout)
            .header("Content-Type", "application/json").header("Accept", "text/event-stream")
            .POST(HttpRequest.BodyPublishers.ofString(chatRequestJson(request), Charsets.UTF_8)).build()
        val pending = http.sendAsync(post, HttpResponse.BodyHandlers.ofInputStream())
        val response = try {
            runInterruptible { pending.get() }
        } catch (e: CancellationException) { pending.cancel(true); pending.thenAccept { it.body().close() }; throw e }
        catch (e: Exception) { throw TutorFailure("El tutor local no responde. Comprueba que está iniciado.", e) }
        val body = response.body()
        if (response.statusCode() != 200) { body.close(); throw TutorFailure("El tutor local rechazó la petición (HTTP ${response.statusCode()}).") }
        val closed = AtomicBoolean(false)
        val lastActivity = AtomicLong(System.nanoTime())
        fun close() { if (closed.compareAndSet(false, true)) runCatching { body.close() } }
        // Real cancellation: when this coroutine is cancelled the child below is cancelled too and closes the
        // body, which aborts the blocked read and the HTTP exchange, so llama-server stops generating.
        // The same child closes the stream if no byte arrives within idleTimeout.
        val watchdog = launch {
            try {
                while (isActive) { delay(250)
                    if (System.nanoTime() - lastActivity.get() > config.idleTimeout.toNanos()) { close(); break } }
                awaitCancellation()
            } finally { close() }
        }
        val parser = ChatSseParser()
        val text = StringBuilder()
        var firstToken: Long? = null
        try {
            // Interruptible too: a reader blocked waiting for the next buffer wakes up on cancellation.
            runInterruptible { readLines(body) { line ->
                lastActivity.set(System.nanoTime())
                for (delta in parser.feed(line)) {
                    if (firstToken == null) firstToken = (System.nanoTime() - started) / 1_000_000
                    text.append(delta); onDelta(delta)
                }
                !parser.done
            } }
            parser.finish().forEach { text.append(it); onDelta(it) }
        } catch (e: TutorFailure) { throw e }
        catch (e: Exception) {
            ensureActive()
            throw TutorFailure(if (closed.get()) "El tutor dejó de responder (tiempo de espera agotado)." else "Se cortó la conexión con el tutor local.", e)
        } finally { watchdog.cancel(); close() }
        ensureActive()
        if (!parser.done && closed.get()) throw TutorFailure("El tutor dejó de responder (tiempo de espera agotado).")
        TutorCompletion(text.toString().trim(), parser.model, parser.generatedTokens, firstToken, (System.nanoTime() - started) / 1_000_000)
    }

    /** UTF-8 line reader that never buffers past what the stream delivered. */
    private fun readLines(input: InputStream, onLine: (String) -> Boolean) {
        val line = java.io.ByteArrayOutputStream()
        val buffer = ByteArray(4096)
        while (true) {
            val n = input.read(buffer)
            if (n < 0) break
            for (i in 0 until n) {
                val b = buffer[i]
                if (b == '\n'.code.toByte()) { if (!onLine(line.toString(Charsets.UTF_8))) return; line.reset() } else line.write(b.toInt())
            }
        }
        if (line.size() > 0) onLine(line.toString(Charsets.UTF_8))
    }

    /** Stops the server only if this app launched it. */
    fun stop() {
        val p = process ?: return
        process = null
        p.destroy()
        if (!p.waitFor(5, java.util.concurrent.TimeUnit.SECONDS)) { p.destroyForcibly(); p.waitFor(5, java.util.concurrent.TimeUnit.SECONDS) }
    }

    override fun close() = stop()
}
