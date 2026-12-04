package eu.euskera.prototype

import org.junit.Test
import java.nio.file.Files

class BackupTests {
    private fun scenario(name: String) {
        val root=Files.createTempDirectory("euskera-b16-test-").toFile().canonicalFile
        try { BackupScenarios.run(name,java.io.File(root,name)) }
        finally {
            check(root.parentFile==java.io.File(System.getProperty("java.io.tmpdir")).canonicalFile && root.name.startsWith("euskera-b16-test-"))
            root.deleteRecursively()
        }
    }
    @Test fun roundtrip()=scenario("roundtrip")
    @Test fun doubleImport()=scenario("double-import")
    @Test fun legacyV1()=scenario("v1")
    @Test fun corrupt()=scenario("corrupt")
    @Test fun future()=scenario("future")
    @Test fun references()=scenario("references")
    @Test fun media()=scenario("media")
    @Test fun rollbackFiles()=scenario("rollback-files")
    @Test fun cardConflict()=scenario("card-conflict")
    @Test fun eventConflict()=scenario("event-conflict")
    @Test fun identityConflict()=scenario("identity-conflict")
    @Test fun historyConflict()=scenario("history-conflict")
    @Test fun limits()=scenario("limits")
    @Test fun publication()=scenario("publication")
    @Test fun recovery()=scenario("recovery")
    @Test fun rollbackSql()=scenario("rollback-sql")
}
