package eu.euskera.prototype

import android.app.Activity
import android.app.Instrumentation
import android.os.Bundle
import eu.euskera.prototype.content.ContentScenarios
import java.io.File

/** Technical instrumented scenarios, no UI/audio/Moto physical acceptance claims. */
object LearningRegression {
    fun run(instrumentation: Instrumentation) {
        val report = StringBuilder()
        var failures = 0
        val root = File(instrumentation.targetContext.cacheDir, "b12-regression-${uuid()}").canonicalFile
        try {
            val assets = instrumentation.context.assets
            val pilot = assets.list("piloto")!!.associateWith { assets.open("piloto/$it").use { stream -> stream.readBytes() } }
            val frozenV1 = assets.open("schema_v1.sql").bufferedReader(Charsets.UTF_8).use { it.readText() }
            ContentScenarios.names.forEach { name ->
                try {
                    ContentScenarios.run(name, File(root, name), pilot, frozenV1 = frozenV1)
                    report.appendLine("PASS $name")
                } catch (e: Throwable) { failures++; report.appendLine("FAIL $name: ${e.stackTraceToString()}") }
            }
        } catch (e: Throwable) { failures++; report.appendLine("FAIL setup: ${e.stackTraceToString()}") }
        finally {
            check(root.parentFile == instrumentation.targetContext.cacheDir.canonicalFile && root.name.startsWith("b12-regression-"))
            root.deleteRecursively()
        }
        report.appendLine("learning regression failures=$failures; technical tests only")
        instrumentation.finish(if (failures == 0) Activity.RESULT_OK else Activity.RESULT_CANCELED,
            Bundle().apply { putString("stream", "\n$report") })
    }
}
