package eu.euskera.prototype

import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.*
import java.io.File
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.file.Files
import java.time.Duration
import java.time.Instant
import kotlin.system.exitProcess

/** :desktop:tutorRealCheck — the 10/12 trial questions through the app's real prompts and context
 * against the REAL llama-server. Fails if the server is absent or does not serve the Latxa GGUF.
 * Uses the shipped personal catalog in a temporary profile; never the learner's profile. Not in CI.
 */
object TutorRealCheck {
    @JvmStatic fun main(args: Array<String>) {
        val out = File(System.getProperty("tutor.real.output") ?: "build/reports/tutor-real").apply { mkdirs() }
        val config = LlamaConfig.resolve()
        val tutor = LlamaServerTutor(config)
        if (!tutor.healthy()) fail("No hay llama-server respondiendo en ${config.baseUrl}/health. Inícialo (o la app) y repite.")
        val modelId = try {
            val body = HttpClient.newHttpClient().send(HttpRequest.newBuilder(URI("${config.baseUrl}/v1/models")).timeout(Duration.ofSeconds(5)).build(),
                HttpResponse.BodyHandlers.ofString()).body()
            Json.parseToJsonElement(body).jsonObject["data"]!!.jsonArray.first().jsonObject["id"]!!.jsonPrimitive.content
        } catch (e: Exception) { fail("El servidor no expone /v1/models: no parece llama-server real.") }
        if (!modelId.contains("Latxa", ignoreCase = true) || !modelId.endsWith(".gguf")) fail("El modelo servido no es Latxa GGUF: $modelId")

        val root = Files.createTempDirectory("tutor-real-").toFile().canonicalFile
        try {
            val repo = PersonalPracticeCatalog.open(root)
            val datos = repo.lessons().single { it.packageRef.id == "euskera.personal.datos" }
            val bus = repo.lessons().single { it.packageRef.id == "euskera.personal.autobus" }
            val inputStep = datos.steps.single { it.id == "input" }
            val busStep = bus.steps.first { it.exercise != null }
            val qa = "¿Por qué se dice \"Bilbon bizi naiz\" y no \"Bilbo bizi naiz\"?"
            val qb = "Ni Ane naiz eta Donostia bizi naiz."
            val qc = "¿Cómo digo \"mi autobús sale a las ocho y media\"?"
            val qd = "Kaixo, zer moduz zaude?"
            val ctxA = TutorContextBuilder.build(repo, datos, inputStep, question = qa)
            val ctxB = TutorContextBuilder.build(repo, datos, inputStep, question = qb)
            val ctxC = TutorContextBuilder.build(repo, bus, busStep, question = qc)
            val history = listOf(ChatMessage(ChatRole.USER, qd))
            val ctxE = TutorContextBuilder.build(repo, datos, datos.steps.single { it.id == "place" }, TutorAttempt("Gasteiz", "accepted"))
            val cases = listOf(
                Case("a", "Pregúntale al tutor · lección Nombre y residencia", qa, TutorPrompts.ask(ctxA, qa), ctxA.sources, ctx = ctxA),
                Case("b", "Corrígeme · lección Nombre y residencia", qb, TutorPrompts.correct(qb, ctxB), ctxB.sources),
                Case("c", "Pregúntale al tutor · lección del autobús (A2)", qc, TutorPrompts.ask(ctxC, qc), ctxC.sources, ctx = ctxC),
                Case("d", "Practicar conversación", qd, TutorPrompts.converse(history), emptyList(), retry = TutorPrompts.converse(history, true)),
                // Control (not a trial question): «Explícame esto» after answering the place step, whose dossier explanation exists.
                Case("e", "Explícame esto · control tras responder «Gasteiz» (aceptada)", "(respuesta del alumno: Gasteiz)", TutorPrompts.explain(ctxE), ctxE.sources, ctx = ctxE))
            val results = cases.map { c ->
                var r = runBlocking { tutor.complete(c.request) {} }
                var retried = false
                if (c.retry != null && TutorPrompts.looksSpanish(r.text)) { r = runBlocking { tutor.complete(c.retry) {} }; retried = true }
                if (r.text.isBlank()) fail("Respuesta vacía en ${c.id}")
                if (r.model == null || !r.model.contains("Latxa", true) || (r.generatedTokens ?: 0) <= 0)
                    fail("La respuesta ${c.id} no trae el modelo real ni tokens generados (model=${r.model}, tokens=${r.generatedTokens})")
                println("[${c.id}] ${r.firstTokenMillis} ms primer token · ${r.totalMillis} ms total · ${r.generatedTokens} tokens")
                Triple(c, r, retried)
            }
            val json = buildJsonObject {
                put("checked_at", Instant.now().toString()); put("model", modelId); put("server", config.baseUrl)
                put("results", JsonArray(results.map { (c, r, retried) -> buildJsonObject {
                    put("id", c.id); put("use", c.use); put("question", c.question); put("answer", r.text)
                    put("first_token_ms", r.firstTokenMillis ?: -1); put("total_ms", r.totalMillis); put("tokens", r.generatedTokens ?: -1)
                    put("spanish_retry", retried); put("still_spanish", TutorPrompts.looksSpanish(r.text))
                    put("sources", JsonArray(c.sources.map(::JsonPrimitive)))
                    c.ctx?.let { ctx -> val shown = TutorSelector.choose(if (c.id == "e") TutorMode.EXPLAIN else TutorMode.ASK, r.text, ctx, c.question.takeIf { c.id != "e" })
                        put("model_output_hidden_from_ui", r.text)
                        put("shown_fragments", JsonArray(shown.map { f -> buildJsonObject { put("id", f.id); put("label", f.label); put("text", f.text)
                            put("references", JsonArray(f.references.map(::JsonPrimitive))) } }))
                        put("not_covered", shown.isEmpty()) }
                } }))
            }
            File(out, "respuestas.json").writeText(json.toString(), Charsets.UTF_8)
            File(out, "respuestas.md").writeText(buildString {
                append("# tutorRealCheck · ${Instant.now()}\n\nModelo: `$modelId` en ${config.baseUrl}\n\n")
                results.forEach { (c, r, retried) ->
                    append("## (${c.id}) ${c.use}\n\n**Entrada:** ${c.question}\n\n")
                    append("Primer token ${r.firstTokenMillis} ms · total ${r.totalMillis} ms · ${r.generatedTokens} tokens")
                    if (retried) append(" · reintento por respuesta en español")
                    append("\n\n**Material entregado:**\n\n"); (if (c.sources.isEmpty()) listOf("(ninguno: conversación libre)") else c.sources).forEach { append("- $it\n") }
                    val ctx = c.ctx
                    if (ctx == null) append("\n**Respuesta (${TutorPrompts.AI_LABEL}):**\n\n${r.text}\n\n")
                    else {
                        val shown = TutorSelector.choose(if (c.id == "e") TutorMode.EXPLAIN else TutorMode.ASK, r.text, ctx, c.question.takeIf { c.id != "e" })
                        append("\nSalida del modelo (solo ids; la app NO la muestra): `${r.text.replace("`", "'").replace("\n", " ")}`\n\n")
                        append("**Lo que ve el alumno (solo lo comprobado):**\n\n")
                        if (shown.isEmpty()) append("> ${TutorSelector.NOT_COVERED}\n\n")
                        else shown.forEach { f -> append("> **${f.label}** (${f.id})\n>\n> ${f.text.replace("\n", "\n> ")}\n" +
                            (if (f.references.isEmpty()) "" else ">\n> Fuente: ${f.references.joinToString(" · ")}\n") + "\n") }
                    }
                }
            }, Charsets.UTF_8)
            println("TUTOR_REAL_CHECK_OK ${results.size} respuestas · ${out.absolutePath}")
        } finally {
            check(root.parentFile == File(System.getProperty("java.io.tmpdir")).canonicalFile && root.name.startsWith("tutor-real-"))
            root.deleteRecursively()
        }
    }
    private class Case(val id: String, val use: String, val question: String, val request: TutorRequest, val sources: List<String>,
        val retry: TutorRequest? = null, val ctx: TutorContext? = null)
    private fun fail(message: String): Nothing { System.err.println("TUTOR_REAL_CHECK_FAILED: $message"); exitProcess(1) }
}
