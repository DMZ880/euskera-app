package eu.euskera.prototype

import eu.euskera.prototype.content.ContentScenarios
import org.junit.Test
import java.io.File
import java.nio.file.Files

class ContentTests {
    private fun run(name: String) {
        val root = Files.createTempDirectory("euskera-b12-").toFile().canonicalFile
        val pilotDir = File("../../contenido_b12/piloto").canonicalFile
        val pilot = pilotDir.listFiles()!!.associate { it.name to it.readBytes() }
        try {
            ContentScenarios.run(name, root, pilot, File("../../contenido_b09/manifest.schema.json").readBytes(),
                File("src/test/resources/schema_v1.sql").readText(Charsets.UTF_8))
        } finally { check(root.name.startsWith("euskera-b12-")); root.deleteRecursively() }
    }
    @Test fun pilotQuarantine() = run("pilotQuarantine")
    @Test fun admissionAndSnapshot() = run("admissionAndSnapshot")
    @Test fun missingAuthority() = run("missingAuthority")
    @Test fun pendingAndDenied() = run("pendingAndDenied")
    @Test fun schemaAndVersions() = run("schemaAndVersions")
    @Test fun hashAndSize() = run("hashAndSize")
    @Test fun references() = run("references")
    @Test fun inventoryAndPaths() = run("inventoryAndPaths")
    @Test fun bodySyntax() = run("bodySyntax")
    @Test fun bodyLinksAndPhases() = run("bodyLinksAndPhases")
    @Test fun reviewBinding() = run("reviewBinding")
    @Test fun definitionReview() = run("definitionReview")
    @Test fun immutableVersions() = run("immutableVersions")
    @Test fun revocation() = run("revocation")
    @Test fun deterministicEvaluation() = run("deterministicEvaluation")
    @Test fun journeyAndReopen() = run("journeyAndReopen")
    @Test fun journeyGuards() = run("journeyGuards")
    @Test fun historyWithoutContent() = run("historyWithoutContent")
    @Test fun checkpointReplay() = run("checkpointReplay")
    @Test fun b11Unicode() = run("b11Unicode")
    @Test fun b10RollbackAndBackup() = run("b10RollbackAndBackup")
    @Test fun audioAdmission() = run("audioAdmission")
    @Test fun audioAuthority() = run("audioAuthority")
    @Test fun audioConsent() = run("audioConsent")
    @Test fun audioFormats() = run("audioFormats")
    @Test fun audioIntegrity() = run("audioIntegrity")
    @Test fun audioRevocation() = run("audioRevocation")
}
