package eu.euskera.prototype

import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import java.io.File
import java.nio.file.Files
import java.util.UUID
import kotlinx.serialization.json.*
import org.junit.Test
import kotlin.test.*

class ProgressTests {
    private val root = Files.createTempDirectory("euskera-b10-").toFile()
    private val utc = "2026-12-03T10:00:00Z"
    private fun id(name: String) = UUID.nameUUIDFromBytes(name.toByteArray()).toString()
    private fun attempt(n: Int = 1, outcome: String = "needs_review", origin: String = "user", evaluation: String = "human") = LearningEvent(
        id("event$n"), id("attempt$n"), id("device1"), n.toLong(), utc, utc, "attempt_recorded",
        obj("exercise_id" to str("own.exercise"), "exercise_version" to str("1.0.0"),
            "response_original" to str("  Nin\u0303o · e\u0301\n"), "response_origin" to str(origin),
            "outcome" to str(outcome), "evaluation_origin" to str(evaluation), "evaluation_ref" to str("test-evidence-v1")))
    private fun review(n: Int = 2) = LearningEvent(id("reviewEvent$n"), id("review$n"), id("device2"), n.toLong(), utc, utc,
        "review_recorded", obj("card_id" to str(id("card1")), "attempt_id" to str(id("attempt1")),
            "grade" to JsonPrimitive(3), "grade_origin" to str("user"), "algorithm_version" to str("record-only-v1"),
            "parameters_version" to str("none-v1")))
    private fun withStore(name: String = uuid(), block: (Store, SqliteProgressRepository) -> Unit) {
        Store(File(root, name)).use { block(it, SqliteProgressRepository(it)) }
    }

    @Test fun persistenceReopenAndCompleteSqliteBackup() {
        val directory = File(root, "source")
        var expected: LearningState? = null
        Store(directory).use { store ->
            val repo = SqliteProgressRepository(store)
            listOf(attempt(1, "accepted"), attempt(3, "rejected"), attempt(4), review()).forEach { assertTrue(repo.append(it)) }
            val state = repo.state(); expected = state
            assertEquals(listOf("accepted", "rejected", "needs_review"), state.attempts.map { it.outcome })
            assertTrue(state.reviews.single().issues.isEmpty())
            assertEquals(attempt().payload.string("response_original"), state.attempts.first().original)
            assertFailsWith<IllegalArgumentException> { Backup.export(store, File(root, "incomplete.zip"), false) }
            val backup = File(root, "complete.sqlite")
            store.backupDatabase(backup)
            assertFails { store.backupDatabase(backup) }
            val restored = File(root, "restored").apply { mkdirs() }
            backup.copyTo(File(restored, "euskera.sqlite"))
            Store(restored).use { assertEquals(expected, SqliteProgressRepository(it).state()); assertEquals(4, SqliteProgressRepository(it).events().size) }
        }
        Store(directory).use { assertEquals(expected, SqliteProgressRepository(it).state()) }
    }

    @Test fun retriesCanonicalKeysAndConflictingIds() = withStore { store, repo ->
        val event = attempt()
        assertTrue(repo.append(event)); val before = repo.state()
        assertFalse(repo.append(event))
        assertFalse(repo.append(event.copy(payload = JsonObject(event.payload.entries.reversed().associate { it.toPair() }))))
        assertFailsWith<IllegalArgumentException> { repo.append(event.copy(payload = obj("response_original" to str("changed")))) }
        assertEquals(1, repo.events().size); assertEquals(before, repo.state())
        assertFails { store.exec("DELETE FROM learning_events") }
        assertFails { store.exec("UPDATE learning_events SET body='{}'") }
    }

    @Test fun deterministicReplayAcrossArrivalOrdersTiesAndMissingLinks() {
        val events = listOf(attempt(), review().copy(logicalTime = 0), attempt(3, "accepted").copy(logicalTime = 1, deviceId = id("device0")),
            attempt(4).copy(entityId = id("attempt1"), logicalTime = 1), attempt(6).copy(kind = "future_kind"),
            attempt(7).copy(schemaVersion = 2))
        val expected = LearningReplay.rebuild(events)
        repeat(8) { n -> withStore { _, repo ->
            events.shuffled(kotlin.random.Random(n)).forEach { repo.append(it) }
            assertEquals(expected, repo.state()); assertEquals(expected, repo.rebuild())
        } }
        assertEquals(expected, LearningReplay.rebuild(events + events))
        assertEquals(3, expected.pendingEvents.size)
        assertTrue(expected.reviews.single().issues.isEmpty())
        val missing = LearningReplay.rebuild(listOf(review())).reviews.single()
        assertTrue("missing_attempt" in missing.issues)
    }

    @Test fun incompleteInvalidAndUnknownInputsRemainRecoverable() = withStore { store, repo ->
        val incomplete = attempt().copy(occurredAt = null, payload = obj("response_original" to str("")))
        assertTrue(repo.append(incomplete))
        val record = repo.state().attempts.single()
        assertEquals("", record.original); assertNull(record.exerciseId); assertEquals("needs_review", record.outcome)
        assertTrue("incomplete_response" in record.issues)
        assertTrue("unknown_occurrence_time" in record.issues)
        assertEquals("1", store.scalar("SELECT count(*) FROM learning_events WHERE occurred_at IS NULL"))
        val invalid = attempt(3).copy(payload = obj("response_original" to JsonPrimitive(42), "outcome" to str("perfect"), "duration_active_ms" to JsonPrimitive(-1)))
        repo.append(invalid)
        val unknown = attempt(5).copy(kind = "not_understood", schemaVersion = 9)
        repo.append(unknown)
        assertEquals(unknown, repo.events().single { it.id == unknown.id })
        assertEquals(invalid, repo.events().single { it.id == invalid.id })
        assertEquals(listOf(unknown.id), repo.state().pendingEvents)
        assertEquals(2, repo.state().attempts.size)
        assertTrue("unknown_outcome" in repo.state().attempts.last().issues)
        assertTrue("invalid_duration" in repo.state().attempts.last().issues)
        listOf(attempt(10).copy(id = "bad"), attempt(10).copy(logicalTime = -1),
            attempt(10).copy(recordedAt = "2026-12-03T11:00:00+01:00"), attempt(10).copy(profileId = id("other")),
            attempt(10).copy(payload = obj("response_original" to str("x".repeat(65536))))).forEach { bad ->
            assertFails { repo.append(bad) }; assertEquals(3, repo.events().size)
        }
    }

    @Test fun hypothesesNeverBecomeConfirmedGrades() = withStore { _, repo ->
        listOf(attempt(1, "accepted", "asr"), attempt(2, "rejected", "ai"), attempt(3, "accepted", evaluation = "ai"),
            attempt(4, "rejected", evaluation = "asr"), attempt(5, "accepted", "unknown"),
            attempt(6, "accepted").copy(payload = JsonObject(attempt(6, "accepted").payload - "evaluation_ref"))).forEach { repo.append(it) }
        assertTrue(repo.state().attempts.all { it.outcome == "needs_review" && "unconfirmed_evaluation" in it.issues })
        val invalidReview = review().copy(payload = JsonObject(review().payload + ("grade" to JsonPrimitive(99)) + ("grade_origin" to str("ai"))))
        repo.append(invalidReview)
        assertNull(repo.state().reviews.single().grade)
        assertTrue("unconfirmed_grade" in repo.state().reviews.single().issues)
    }

    @Test fun projectionWriteFailureRollsBackEventAndCacheCanBeRebuilt() = withStore { store, repo ->
        repo.append(attempt())
        val before = repo.state()
        store.exec("CREATE TRIGGER fail_projection BEFORE UPDATE ON learning_state BEGIN SELECT RAISE(ABORT,'test_failure'); END")
        assertFails { repo.append(review()) }
        assertEquals(1, repo.events().size); assertEquals(before, repo.state())
        store.exec("DROP TRIGGER fail_projection")
        store.exec("UPDATE learning_state SET body='{}'")
        assertFails { repo.state() }
        assertEquals(before, repo.rebuild()); assertEquals(before, repo.state())
        store.exec("DELETE FROM learning_state")
        assertEquals(before, repo.rebuild()); assertEquals(before, repo.state())
    }

    // Frozen schema from Store.kt in 47a3578; no current migration builds this fixture.
    private fun previousSchema(directory: File) {
        directory.mkdirs()
        val fixture = File("src/test/resources/schema_v1.sql").readText()
        BundledSQLiteDriver().open(File(directory, "euskera.sqlite").absolutePath).use { c ->
            fixture.lineSequence().map { it.trim().removeSuffix(";") }.filter { it.isNotEmpty() }.forEach { sql -> c.prepare(sql).use { it.step() } }
        }
    }
    private fun rawSnapshot(directory: File): List<List<String>> = BundledSQLiteDriver().open(File(directory, "euskera.sqlite").absolutePath).use { c ->
        listOf("PRAGMA user_version", "SELECT name,sql FROM sqlite_master WHERE type IN ('table','index','trigger') ORDER BY name",
            "SELECT * FROM events ORDER BY id", "SELECT * FROM attempts ORDER BY id", "SELECT * FROM feedback ORDER BY attempt_id",
            "SELECT * FROM tombstones ORDER BY entity", "SELECT * FROM media ORDER BY hash").map { sql ->
            c.prepare(sql).use { s -> buildList { while (s.step()) add((0 until s.getColumnCount()).joinToString("|") { s.getText(it) }) } }
        }
    }

    @Test fun migrationFromFrozenV1PreservesHistoryAndVerifiedBackup() {
        val directory = File(root, "v1"); previousSchema(directory)
        val before = rawSnapshot(directory)
        Store(directory).use { store ->
            assertEquals("3", store.scalar("PRAGMA user_version"))
            assertEquals("  Jatorrizko n\u0303 · ñ  ", store.attempts().single()[1])
            assertTrue(SqliteProgressRepository(store).events().isEmpty())
            assertTrue(SqliteProgressRepository(store).state().attempts.isEmpty())
            store.checkIntegrity()
        }
        val backup = directory.listFiles()!!.single { it.name.startsWith("pre_migration_") }
        val restored = File(root, "v1Backup").apply { mkdirs() }; backup.copyTo(File(restored, "euskera.sqlite"))
        assertEquals(before, rawSnapshot(restored))
        val after = rawSnapshot(directory)
        assertEquals(before.drop(2), after.drop(2))
        Store(directory).close()
        assertEquals(1, directory.listFiles()!!.count { it.name.startsWith("pre_migration_") })
    }

    @Test fun migrationFailuresPreservePreviousVersionSchemaAndData() {
        (0..3).forEach { checkpoint ->
            val directory = File(root, "rollback$checkpoint"); previousSchema(directory)
            val before = rawSnapshot(directory)
            assertFails { Store(directory) { if (it == checkpoint) error("Injected migration failure") } }
            assertEquals(before, rawSnapshot(directory))
            Store(directory).use { assertEquals("3", it.scalar("PRAGMA user_version")) }
        }
    }

    @Test fun futureDatabaseVersionIsRejectedWithoutMutation() {
        val directory = File(root, "future"); previousSchema(directory)
        BundledSQLiteDriver().open(File(directory, "euskera.sqlite").absolutePath).use { c -> c.prepare("PRAGMA user_version=4").use { it.step() } }
        val before = rawSnapshot(directory)
        assertFails { Store(directory) }; assertEquals(before, rawSnapshot(directory))
        assertFalse(directory.listFiles()!!.any { it.name.startsWith("pre_migration_") })
    }
}
