package eu.euskera.prototype

import eu.euskera.prototype.content.Lesson
import eu.euskera.prototype.content.LessonPhase
import eu.euskera.prototype.content.LessonStep
import eu.euskera.prototype.content.PackageRef
import eu.euskera.prototype.evaluation.ContentRef
import java.io.File
import java.nio.file.Files
import org.junit.Test
import kotlin.test.*

/** «Señalar un fallo», «Diferencia al fallar», the first-run mark and the phrases of «Escuchar y repetir». */
class ContentReportTests {
    private fun isolated(block: (Store) -> Unit) {
        val root = Files.createTempDirectory("f4-test-").toFile().canonicalFile
        try { Store(File(root, "profile")).use(block) } finally { root.deleteRecursively() }
    }
    private val place = ReportPlace("personal.hours", "1.0.0", "¿A qué hora abre y cierra?", "write-open",
        "personal.hours.write-open", "1.0.0", null, "Zer ordutan ixten dute taberna?")

    @Test fun reportTextHasNoAnswerUnlessTickedAndNoPersonalData() = isolated { store ->
        val without = ContentReports.add(store, ReportKind.MY_ANSWER_VALID, place, "", includeAnswer = false)
        val text = without.text()
        assertNull(without.answer)
        assertFalse("Mi respuesta" in text)
        assertFalse("Comentario" in text)
        listOf(store.directory.absolutePath, System.getProperty("user.name"), System.getProperty("user.home")).forEach { assertFalse(it in text) }
        assertFalse(Regex("""\d{4}-\d{2}-\d{2}""").containsMatchIn(text), "no date in the copied text")
        assertEquals(listOf(
            "    Fallo señalado · euskera $APP_VERSION",
            "    Unidad: personal.hours 1.0.0 (¿A qué hora abre y cierra?)",
            "    Paso: write-open",
            "    Tarea: personal.hours.write-open 1.0.0",
            "    Tipo: mi respuesta también vale"), text.lines())
        val with = ContentReports.add(store, ReportKind.MY_ANSWER_VALID, place, "creo que\nvale", includeAnswer = true)
        assertTrue("    Mi respuesta: Zer ordutan ixten dute taberna?" in with.text().lines())
        assertTrue("    Comentario: creo que vale" in with.text().lines(), "line breaks cannot break the code block")
        // Stored without the answer in the place; the answer field only when ticked.
        val listed = ContentReports.list(store)
        assertEquals(listOf(without.id, with.id), listed.map { it.id })
        assertEquals(listOf(null, "Zer ordutan ixten dute taberna?"), listed.map { it.answer })
        assertTrue(listed.all { it.place.answer == null })
        assertEquals(with.text(), listed[1].text())
        assertEquals(listed.joinToString("\n\n") { it.text() }, ContentReports.allText(listed))
    }

    @Test fun reportsAreBoundedRemovableAndErasedWithTheProfile() = isolated { store ->
        val long = ContentReports.add(store, ReportKind.OTHER, place, "x".repeat(2000), includeAnswer = false)
        assertEquals(ContentReports.MAX_COMMENT, long.comment.length)
        ContentReports.remove(store, long.id)
        assertTrue(ContentReports.list(store).isEmpty())
        assertFalse(File(store.directory, ContentReports.FILE).exists(), "an empty list leaves no file")
        repeat(ContentReports.MAX_REPORTS) { ContentReports.add(store, ReportKind.AUDIO, place, "", false) }
        assertEquals("REPORTS_FULL", assertFailsWith<IllegalStateException> { ContentReports.add(store, ReportKind.AUDIO, place, "", false) }.message)
        ContentReports.erase(store)
        assertTrue(ContentReports.list(store).isEmpty())
    }

    @Test fun corruptReportFileIsRejectedNotSilentlyReplaced() = isolated { store ->
        File(store.directory, ContentReports.FILE).writeText("{\"version\":1,\"reports\":[{\"id\":1}]}")
        assertFails { ContentReports.list(store) }
        assertFails { ContentReports.add(store, ReportKind.OTHER, place, "", false) }
    }

    @Test fun reportsStayOutOfThePortableCopy() = isolated { store ->
        val secret = "fallo-" + uuid()
        ContentReports.add(store, ReportKind.CONFUSING, place, secret, false)
        val zip = File(store.directory.parentFile, "copy.zip")
        ProductBackup.export(store, zip)
        java.util.zip.ZipFile(zip).use { z -> z.entries().asSequence().forEach { e ->
            assertFalse(secret in z.getInputStream(e).readBytes().toString(Charsets.UTF_8), "REPORT_IN_BACKUP: ${e.name}")
        } }
    }

    @Test fun firstRunMarkIsWrittenOnceAndResetByErase() = isolated { store ->
        assertTrue(FirstRun.pending(store))
        FirstRun.done(store); FirstRun.done(store)
        assertFalse(FirstRun.pending(store))
        FirstRun.reset(store)
        assertTrue(FirstRun.pending(store))
    }

    @Test fun appVersionMatchesThePackage() {
        val gradle = listOf(File("build.gradle.kts"), File("desktop/build.gradle.kts")).first { it.isFile && "packageVersion" in it.readText() }
        val declared = Regex("""packageVersion = if \(publicTrial\) "[^"]+" else "([^"]+)"""").find(gradle.readText())?.groupValues?.get(1)
        assertEquals(declared, APP_VERSION)
    }

    @Test fun rejectedAnswerMarksOnlyTheChangedWords() {
        val c = AnswerDiff.compare("Zer ordutan ixten dute taberna?", "Zer ordutan irekitzen dute arratsaldean?")
        assertEquals(listOf("ixten" to "irekitzen", "taberna" to "arratsaldean"), c.changes)
        assertEquals("Zer ordutan ixten dute taberna?", c.learnerText)
        assertEquals(listOf("ixten", "taberna"), c.learner.filter { it.changed }.map { it.text })
        assertEquals(listOf("irekitzen", "arratsaldean"), c.reference.filter { it.changed }.map { it.text })
        assertEquals("Tu respuesta: Zer ordutan ixten dute taberna?. Respuesta contrastada: Zer ordutan irekitzen dute arratsaldean?. " +
            "Cambia: «ixten» → «irekitzen»; «taberna» → «arratsaldean».", c.describe())
    }

    @Test fun nearWordIsMarkedLetterByLetterAndMissingWordsAreNamed() {
        val typo = AnswerDiff.compare("Gazteizen bizi naiz", "Gasteizen bizi naiz")
        assertEquals(listOf("z"), typo.learner.filter { it.changed }.map { it.text })
        assertEquals(listOf("s"), typo.reference.filter { it.changed }.map { it.text })
        val missing = AnswerDiff.compare("bizi naiz", "Gasteizen bizi naiz")
        assertEquals(listOf("" to "Gasteizen"), missing.changes)
        assertTrue("falta «Gasteizen»" in missing.describe())
        val extra = AnswerDiff.compare("Ni Gasteizen bizi naiz", "Gasteizen bizi naiz")
        assertTrue("sobra «Ni»" in extra.describe())
        // Case and NFC follow the comparison rule; only spacing or case differences change nothing.
        assertTrue(AnswerDiff.compare("kaixo  ", "Kaixo").changes.isEmpty())
        assertEquals(listOf("kaixo" to "Kaixo"), AnswerDiff.compare("kaixo", "Kaixo", ignoreAsciiCase = false).changes)
        assertTrue(AnswerDiff.compare("Zaraútzen", "Zaraútzen").changes.isEmpty())
    }

    @Test fun closestDeclaredAnswerIsChosen() {
        val refs = listOf("Zer ordutan irekitzen dute arratsaldean?", "Zer ordutan irekitzen dute arratsaldean")
        assertEquals(refs[1], AnswerDiff.closest("zer ordutan zabaltzen dute arratsaldean", refs))
        assertNull(AnswerDiff.closest("algo", emptyList()))
    }

    @Test fun phrasesComeFromTheReadingTextsAsWritten() {
        fun step(id: String, phase: LessonPhase, basque: String?) = LessonStep(id, phase, "es", basque, null)
        val lesson = Lesson(PackageRef("test.audio", "1.0.0"), "sha", ContentRef("test.unit", "1.0.0"), "Unidad · subtítulo", listOf(
                step("in", LessonPhase.INPUT,
                    "Gobierno Vasco · Modelos, pp. 22-25\nZer ordu da?\nZerbitzua | Irteera\nA | 08:10\n\nLeire: Ni Leire naiz. Eta zu?\nZer ordu da?\nOHARRA"),
                step("practice", LessonPhase.PRACTICE, "Ez da agertzen.")))
        assertEquals(listOf("Zer ordu da?", "Ni Leire naiz. Eta zu?"), lessonPhrases(lesson))
        assertEquals("Unidad", AudioContext(lesson, lessonPhrases(lesson)).unitTitle)
    }
}
