package eu.euskera.prototype

import eu.euskera.prototype.content.*
import eu.euskera.prototype.evaluation.*
import org.junit.Test
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.serialization.json.JsonObject
import java.nio.file.Files
import kotlin.test.*

/** Local, original test vocabulary. No B09/B12 pilot files or production approvals. */
class VocabularyTests {
    private val source = object : ContentRepository {
        val lesson = Lesson(PackageRef("fixture.b14", "1.0.0"), "fixture-manifest", ContentRef("fixture.unit", "1.0.0"),
            "Prueba local", listOf(LessonStep("input", LessonPhase.INPUT, "Texto de prueba", "etxea eta etxeá", null)))
        val entries = listOf(
            VocabularyEntry("house", "input", "etxea", "lema-fixture", "categoría-fixture", listOf(VocabularySense("building", "Acepción de prueba A"), VocabularySense("home", "Acepción de prueba B"))),
            VocabularyEntry("accent", "input", "etxeá", "lema-fixture", null, listOf(VocabularySense("building", "Acepción de prueba C"))),
            VocabularyEntry("house-again", "input", "etxea", "lema-fixture", "categoría-fixture", listOf(VocabularySense("building", "Acepción de prueba A"))))
        override fun importPackage(directory: java.io.File) = error("fixture has no importer")
        override fun inspect(directory: java.io.File) = error("fixture has no importer")
        override fun lessons() = listOf(lesson)
        override fun open(packageRef: PackageRef, unit: ContentRef): Lesson = lesson.also {
            require(packageRef == it.packageRef && unit == it.unit)
        }
        override fun exercise(lesson: Lesson, exercise: ContentRef): LessonExercise = error("no exercise")
        override fun vocabulary(lesson: Lesson, stepId: String): List<VocabularyEntry> = entries.also {
            require(lesson == this.lesson && stepId == "input")
        }
        override fun evaluate(lesson: Lesson, exercise: ContentRef, original: String?, origin: ResponseOrigin): EvaluationResult = error("no evaluation")
    }
    private fun directory() = Files.createTempDirectory("b14-own-fixture-").toFile()

    @Test fun duplicatesEditsSensesFormsAndUnicodeSurviveReopenOffline() {
        val dir = directory()
        try {
            var firstId: String
            Store(dir).use { store ->
                val service = VocabularyService(source, SqliteVocabularyRepository(store))
                assertEquals(3, service.choices(source.lesson, "input").size)
                val first = service.add(source.lesson, "input", "house", "building", "Etxeá da; ñ 👋")
                firstId = first.id
                service.edit(first.id, "Nire etxea: ñ 👋", "azentu próba")
                val duplicate = service.add(source.lesson, "input", "house", "building", "repeated add must not replace")
                assertEquals(first.id, duplicate.id)
                assertEquals("Nire etxea: ñ 👋", duplicate.sentence)
                assertEquals("azentu próba", duplicate.note)
                assertEquals(first.id, service.add(source.lesson, "input", "house-again", "building", "another entry").id)
                assertEquals("Nire etxea: ñ 👋", service.cards().single().sentence)
                service.add(source.lesson, "input", "house", "home", "Etxea")
                service.add(source.lesson, "input", "accent", "building", "Etxeá")
                assertEquals(3, service.cards().size)
                assertEquals("Acepción de prueba A", service.cards().first().meaningEs)
                assertEquals("etxea eta etxeá", service.cards().first().context)
                assertEquals("Acepción de prueba A", source.entries.first().senses.first().meaningEs)
                assertEquals("etxeá", service.cards().last().form)
                assertEquals("4", store.scalar("PRAGMA user_version"))
            }
            // Same private SQLite directory, no network dependency or fixture catalog.
            Store(dir).use { reopened ->
                val service = VocabularyService(source, SqliteVocabularyRepository(reopened))
                assertEquals(3, service.cards().size)
                assertEquals("Nire etxea: ñ 👋", service.cards().single { it.id == firstId }.sentence)
                assertEquals(firstId, service.add(source.lesson, "input", "house", "building", "again").id)
                assertEquals("Nire etxea: ñ 👋", service.cards().single { it.id == firstId }.sentence)
            }
        } finally { dir.deleteRecursively() }
    }

    @Test fun v2MigrationPreservesOldDataAndRollsBackOnFailure() {
        val dir = directory()
        try {
            val eventId = uuid()
            Store(dir).use { store ->
                store.save("original ñ")
                SqliteProgressRepository(store).append(LearningEvent(eventId, uuid(), uuid(), 0,
                    "2026-12-04T12:00:00Z", null, "fixture_v2", JsonObject(emptyMap())))
                store.exec("DROP TABLE vocabulary_cards")
                store.exec("PRAGMA user_version=2")
            }
            assertFails { Store(dir) { if (it == 3) error("controlled failure") }.close() }
            BundledSQLiteDriver().open(java.io.File(dir, "euskera.sqlite").absolutePath).use { db ->
                db.prepare("PRAGMA user_version").use { s -> assertTrue(s.step()); assertEquals(2L, s.getLong(0)) }
                db.prepare("SELECT count(*) FROM sqlite_master WHERE name='vocabulary_cards'").use { s ->
                    assertTrue(s.step()); assertEquals(0L, s.getLong(0))
                }
                db.prepare("SELECT count(*) FROM attempts").use { s -> assertTrue(s.step()); assertEquals(1L, s.getLong(0)) }
                db.prepare("SELECT count(*) FROM learning_events").use { s -> assertTrue(s.step()); assertEquals(1L, s.getLong(0)) }
            }
            Store(dir).use { store ->
                // This open migrates after rollback. Pre-migration v2 evidence remains in local copies.
                assertEquals("4", store.scalar("PRAGMA user_version"))
                assertEquals("original ñ", store.attempts().single()[1])
                assertEquals(eventId, SqliteProgressRepository(store).events().single().id)
                assertEquals("0", store.scalar("SELECT count(*) FROM vocabulary_cards"))
                val card = VocabularyService(source, SqliteVocabularyRepository(store)).add(source.lesson,"input","house","home","texto")
                assertEquals("Acepción de prueba B", card.meaningEs)
            }
        } finally { dir.deleteRecursively() }
    }

    @Test fun invalidSelectionDoesNotWrite() {
        val dir = directory()
        try { Store(dir).use { store ->
            val service = VocabularyService(source, SqliteVocabularyRepository(store))
            assertFails { service.add(source.lesson, "input", "absent", "building", "") }
            assertFails { service.add(source.lesson, "input", "house", "absent", "") }
            assertFails { service.add(source.lesson, "input", "house", "home", "\u0000") }
            assertTrue(service.cards().isEmpty())
        } } finally { dir.deleteRecursively() }
    }

    @Test fun sqliteSnapshotIncludesCardsAndLegacyZipRefusesOmission() {
        val dir = directory()
        val restored = directory()
        try {
            Store(dir).use { store ->
                VocabularyService(source, SqliteVocabularyRepository(store)).add(source.lesson,"input","house","home","Gogoratu ñ")
                assertFails { Backup.export(store, java.io.File(dir, "incomplete.zip"), false) }
                store.backupDatabase(java.io.File(restored, "euskera.sqlite"))
            }
            Store(restored).use { copy ->
                assertEquals("Gogoratu ñ", SqliteVocabularyRepository(copy).cards().single().sentence)
            }
        } finally { dir.deleteRecursively(); restored.deleteRecursively() }
    }
}
