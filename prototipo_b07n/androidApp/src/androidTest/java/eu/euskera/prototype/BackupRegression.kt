package eu.euskera.prototype

import android.app.Activity
import android.app.Instrumentation
import android.os.Bundle
import java.io.File

/** Shared product scenarios on Android SQLite/files, independent of user profile and microphone. */
object BackupRegression {
    fun run(instrumentation: Instrumentation) {
        val root=File(instrumentation.targetContext.cacheDir,"b16-test-${uuid()}").canonicalFile
        val report=StringBuilder(); var failures=0
        try {
            BackupScenarios.names.forEach { name ->
                try { BackupScenarios.run(name,File(root,name)); report.appendLine("PASS $name") }
                catch(e: Throwable) { failures++; report.appendLine("FAIL $name: ${e.javaClass.simpleName}") }
            }
        } finally {
            check(root.parentFile==instrumentation.targetContext.cacheDir.canonicalFile && root.name.startsWith("b16-test-"))
            root.deleteRecursively()
        }
        report.appendLine("B16 failures=$failures; SAF picker and physical Moto acceptance are separate")
        instrumentation.finish(if(failures==0) Activity.RESULT_OK else Activity.RESULT_CANCELED,
            Bundle().apply { putString("stream","\n$report") })
    }
}
