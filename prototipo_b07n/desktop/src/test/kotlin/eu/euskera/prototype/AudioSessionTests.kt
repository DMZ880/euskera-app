package eu.euskera.prototype

import org.junit.Test
import java.nio.file.Files

class AudioSessionTests {
    private fun run(name: String) {
        val directory = Files.createTempDirectory("euskera-b13-").toFile().canonicalFile
        try { AudioScenarios.run(name, directory) }
        finally { check(directory.name.startsWith("euskera-b13-")); directory.deleteRecursively() }
    }
    @Test fun statesAndComparison() = run("statesAndComparison")
    @Test fun cancelPending() = run("cancelPending")
    @Test fun cancelCapturing() = run("cancelCapturing")
    @Test fun lateCallbacks() = run("lateCallbacks")
    @Test fun errorsAndSilence() = run("errorsAndSilence")
    @Test fun suspendAndResume() = run("suspendAndResume")
    @Test fun close() = run("close")
    @Test fun startupCleanup() = run("startupCleanup")
    @Test fun speedSelection() = run("speedSelection")
    @Test fun referenceRevocation() = run("referenceRevocation")
    @Test fun invalidWav() = run("invalidWav")
    @Test fun playbackErrors() = run("playbackErrors")
    @Test fun backupExcludesCapture() = run("backupExcludesCapture")
}
