package eu.euskera.prototype

import eu.euskera.prototype.content.*
import eu.euskera.prototype.evaluation.ContentRef
import kotlinx.serialization.json.*
import org.junit.Test
import java.io.File
import java.nio.file.Files
import java.time.Instant
import java.util.zip.ZipFile
import kotlin.test.*

class AssessmentTests {
    private val now = Instant.parse("2026-12-05T12:00:00Z")
    private fun fixture(action: (AssessmentFixture) -> Unit) {
        val root = Files.createTempDirectory("b18-").toFile().canonicalFile
        try { action(AssessmentFixture(root)) } finally {
            check(root.parentFile == File(System.getProperty("java.io.tmpdir")).canonicalFile && root.name.startsWith("b18-"))
            root.deleteRecursively()
        }
    }
    private fun complete(s: AssessmentService, independent: Boolean = true, at: Instant = now) {
        var q: AssessmentQuestion? = s.start(s.available().single().id, independent, at)
        while (q != null) { q = s.submit(q.sessionId, "reserved-secret-${q.position}", at.plusSeconds(q.position.toLong())) }
    }
    @Test fun reservedCapabilityNeverOffersKeysToPracticeOrLearner() = fixture { f ->
        f.install()
        val practice = DirectoryContentRepository(f.catalog, ContentAuthority { f.trust })
        assertTrue(practice.lessons().isEmpty())
        assertFalse(ContentRepository::class.java.isAssignableFrom(f.bank.javaClass))
        assertFails { practice.open(PackageRef("test.b18", "1.0.0"), ContentRef("test.b18.unit", "1.0.0")) }
        val forgedLesson=Lesson(PackageRef("test.b18","1.0.0"),digest(File(f.source,"manifest.json").readBytes()),
            ContentRef("test.b18.unit","1.0.0"),"",emptyList())
        assertFails { practice.exercise(forgedLesson,ContentRef("test.b18.practice","1.0.0")) }
        assertFails { practice.vocabulary(forgedLesson,"item-0") }
        assertFails { practice.audio(forgedLesson) }
        assertFails { practice.audioBytes(forgedLesson,ContentRef("test.media","1.0.0")) }
        assertFails { practice.evaluate(forgedLesson,ContentRef("test.b18.practice","1.0.0"),"",eu.euskera.prototype.evaluation.ResponseOrigin.USER) }
        assertEquals(AdmissionStatus.QUARANTINED, DirectoryContentRepository(f.practiceCatalog, ContentAuthority { f.trust }).importPackage(f.source).status)
        Store(File(f.root, "profile")).use { store ->
            val s = AssessmentService(f.bank, SqliteProgressRepository(store))
            val q = s.start(s.available().single().id, true, now)
            assertFalse(q.toString().contains("reserved-secret"))
            assertEquals(1, SqliteProgressRepository(store).events().size)
            assertTrue(DirectoryContentRepository(f.practiceCatalog).lessons().isEmpty())
        }
    }
    @Test fun defaultBankHasNoAuthorityAndNoProductEvaluation() = fixture { f ->
        assertEquals(AdmissionStatus.QUARANTINED, ReservedAssessmentRepository(f.catalog, f.practiceCatalog).importPackage(f.source).status)
        assertTrue(f.bank.available().isEmpty())
        assertFalse(f.catalog.exists())
    }
    @Test fun tamperingAndRevocationPreserveInstalledCatalog() = fixture { f ->
        f.install(); val offers = f.bank.available()
        File(f.source, "practice.json").appendText("altered")
        assertEquals(AdmissionStatus.REJECTED, f.bank.importPackage(f.source).status)
        assertEquals(offers, f.bank.available())
        f.trust = f.trust.copy(revokedPackages = setOf(PackageRef("test.b18", "1.0.0")))
        assertTrue(f.bank.available().isEmpty())
    }
    @Test fun invalidDefinitionAndRightsCannotSelfApprove() = fixture { f ->
        val trust = f.trust
        f.trust = trust.copy(definitions = emptyList())
        assertEquals(AdmissionStatus.QUARANTINED, f.bank.importPackage(f.source).status)
        f.trust = trust.copy(rights = emptyList())
        assertEquals(AdmissionStatus.QUARANTINED, f.bank.importPackage(f.source).status)
        f.trust = trust.copy(reviews = emptyList())
        assertEquals(AdmissionStatus.QUARANTINED, f.bank.importPackage(f.source).status)
        assertFalse(f.catalog.exists())
    }
    @Test fun mixedPracticeUnitAndIncoherentReferencesRejectWholePackage() = fixture { f ->
        f.editBody("unit.json") { JsonObject(it + ("steps" to JsonArray(emptyList()))) }; f.authorize(false)
        assertEquals(AdmissionStatus.REJECTED, f.bank.importPackage(f.source).status)
        assertTrue(f.bank.available().isEmpty())
    }
    @Test fun proposedLevelCannotPassEditorialGate() = fixture { f ->
        f.manifest = JsonObject(f.manifest + ("level_status" to str("proposed")))
        assertEquals(AdmissionStatus.QUARANTINED, f.bank.importPackage(f.source).status)
    }
    @Test fun normalizedPromptsDetectPracticeOverlapBeforeCatalogCommit() = fixture { f ->
        // Supply the scaffold's actual synthetic review snapshot via its admitted repo.
        val b = File(f.root, "practice-fixture").apply { mkdir() }
        UiSmokeFixture.repository(b, true)
        // Reserved importer compares all installed historical bytes, independent of revocation.
        File(b, "fixture-catalog").copyRecursively(f.practiceCatalog)
        f.editBody("practice.json") { JsonObject(it + ("prompt_es" to str("  PRUEBA MECÁNICA: escribe kaixo.  "))) }
        f.authorize()
        assertEquals(AdmissionStatus.REJECTED, f.bank.importPackage(f.source).status)
        assertTrue(f.bank.available().isEmpty())
    }
    @Test fun reversePartitionImportIsRejectedEvenWithReviewedPracticePackage() = fixture { f ->
        // Same raw exercise prompt in a reserved and a practice package, different IDs.
        f.editBody("practice.json") { JsonObject(it + ("prompt_es" to str("Prueba mecánica: escribe kaixo."))) }; f.authorize(); f.install()
        val b = File(f.root, "reverse").apply { mkdir() }
        UiSmokeFixture.repository(b, true)
        // Recreate fixture authority from exact reviewed scaffold records.
        val source = File(b, "fixture-source"); val m = contentJson(File(source,"manifest.json").readBytes())
        val artifacts = m.list("artifacts").map { it.jsonObject }; val bytes = artifacts.associate { it.text("path") to File(source,it.text("path")).readBytes() }
        val definitions = parseBodies(m,bytes).exercises.filterValues { !it.humanReview }.map { (r,e) ->
            DefinitionReview(PackageRef("test.ui.smoke","1.0.0"),r,eu.euskera.prototype.evaluation.DeterministicEvaluator.fingerprint(e.content),"test.reviewer","test.competence","test.review") }
        val authority = ContentAuthority { EvidenceSnapshot(artifacts.map { rightsRecord(m,it) },artifacts.map { reviewRecord(m,it) },definitions) }
        assertEquals(AdmissionStatus.REJECTED, DirectoryContentRepository(f.practiceCatalog,authority,f.catalog).importPackage(source).status)
        assertTrue(DirectoryContentRepository(f.practiceCatalog,authority,f.catalog).lessons().isEmpty())
    }
    @Test fun closedAndOpenEvidenceIsSeparateAndNoMissingSkillIsInvented() = fixture { f ->
        f.install(); Store(File(f.root,"profile")).use { store ->
            val s = AssessmentService(f.bank,SqliteProgressRepository(store)); complete(s)
            val r = s.report(now.plusSeconds(10))
            assertEquals(2,r.skills.single { it.skill=="reading" }.freshIndependent)
            val writing = r.skills.single { it.skill=="writing" }
            assertEquals(1,writing.pending); assertEquals(0,writing.accepted); assertEquals(0,writing.rejected)
            assertTrue(r.skills.filter { it.skill in setOf("listening","speaking","interaction") }.all { it.samples==0 && it.lastAt==null })
        }
    }
    @Test fun repeatedKnownItemsAndAbandonedExposureNeverRegainNovelty() = fixture { f ->
        f.install(); Store(File(f.root,"profile")).use { store ->
            val s=AssessmentService(f.bank,SqliteProgressRepository(store))
            val q=s.start(s.available().single().id,true,now); s.abandon(q.sessionId)
            complete(s,at=now.plusSeconds(10)); complete(s,at=now.plusSeconds(20))
            assertEquals(1,s.report(now.plusSeconds(30)).skills.single { it.skill=="reading" }.freshIndependent)
        }
    }
    @Test fun assistedStaleAndFutureResultsNeverReachPlanEvidence() = fixture { f ->
        f.install(); Store(File(f.root,"profile")).use { store ->
            val s=AssessmentService(f.bank,SqliteProgressRepository(store)); complete(s,false)
            assertEquals(0,s.report(now.plusSeconds(10)).skills.sumOf { it.freshIndependent })
            assertEquals(0,s.report(now.minusSeconds(1)).skills.sumOf { it.samples })
            assertEquals(0,s.report(now.plusSeconds(31L*86400)).skills.sumOf { it.freshIndependent })
        }
    }
    @Test fun b16RestoresOnlyPersonalSummariesAndKnownItemHistoryOffline() = fixture { f ->
        f.install(); val home=File(f.root,"profile"); val zip=File(f.root,"portable.zip")
        Store(home).use { store -> complete(AssessmentService(f.bank,SqliteProgressRepository(store))); ProductBackup.export(store,zip) }
        ZipFile(zip).use { z -> z.entries().asSequence().forEach { entry ->
            val data=z.getInputStream(entry).readBytes().toString(Charsets.UTF_8)
            assertFalse(data.contains("reserved-secret")); assertFalse(data.contains("Synthetic reserved task")); assertFalse(data.contains("prompt_es"))
        } }
        val preview=Backup.preview(zip)
        Store(File(f.root,"restored")).use { store ->
            Backup.restore(store,preview); val before=SqliteProgressRepository(store).events(); Backup.restore(store,preview)
            assertEquals(before,SqliteProgressRepository(store).events())
            val noBank=ReservedAssessmentRepository(File(f.root,"absent"),File(f.root,"other"))
            val r=AssessmentService(noBank,SqliteProgressRepository(store)).report(now.plusSeconds(10))
            assertEquals(2,r.skills.sumOf { it.accepted }); assertEquals(0,r.skills.sumOf { it.freshIndependent })
        }
        Store(File(f.root,"restored")).use { store ->
            val s=AssessmentService(f.bank,SqliteProgressRepository(store)); assertEquals(2,s.report(now.plusSeconds(10)).skills.sumOf { it.freshIndependent })
            complete(s,at=now.plusSeconds(20)); assertEquals(2,s.report(now.plusSeconds(30)).skills.sumOf { it.freshIndependent })
        }
    }
    @Test fun resultAllowlistRejectsQuestionLeakAndTransactionDoesNotChangeHistory() = fixture { f ->
        Store(File(f.root,"profile")).use { store ->
            val p=SqliteProgressRepository(store)
            val e=LearningEvent(uuid(),uuid(),uuid(),0,now.toString(),now.toString(),"assessment_result",obj("version" to str("b18-1"),"prompt" to str("secret")))
            assertFails { p.append(e) }; assertTrue(p.events().isEmpty())
            assertEquals("4",store.scalar("PRAGMA user_version"))
        }
    }
    @Test fun bankAbsenceAndPendingDoNotChangeB17PracticeChoicesOrInferLevel() = fixture { f ->
        val practice=UiSmokeFixture.repository(File(f.root,"b17").apply { mkdir() },true)
        f.install(); Store(File(f.root,"profile")).use { store ->
            val p=SqliteProgressRepository(store); val s=AssessmentService(f.bank,p)
            val before=AdaptivePlanService(practice,p).calculate(now.plusSeconds(10)).plan
            complete(s)
            val after=AdaptivePlanService(practice,p,s).calculate(now.plusSeconds(10)).plan
            assertEquals(before.choices,after.choices); assertEquals(before.evidence,after.evidence)
            assertTrue(after.levelMessage.contains("2 muestras nuevas")); assertTrue(after.levelMessage.contains("sin nivel asignado"))
        }
    }
    @Test fun sameItemInNewPackageVersionCannotBeNewAgain() = fixture { f ->
        f.install(); Store(File(f.root,"profile")).use { store ->
            val s=AssessmentService(f.bank,SqliteProgressRepository(store)); complete(s)
            f.manifest=JsonObject(f.manifest + ("package_version" to str("1.0.1"))); f.authorize(); f.install()
            val next=AssessmentService(f.bank,SqliteProgressRepository(store)); complete(next,at=now.plusSeconds(10))
            assertEquals(0,next.report(now.plusSeconds(20)).skills.sumOf { it.freshIndependent })
            assertEquals(4,next.report(now.plusSeconds(20)).skills.sumOf { it.pending })
        }
    }
    @Test fun renamedIdenticalItemAcrossVersionsIsRejected() = fixture { f ->
        f.install()
        f.source.listFiles()!!.filter { it.extension=="json" }.forEach { file ->
            file.writeText(file.readText(Charsets.UTF_8).replace("test.b18.practice", "test.b18.renamed"),Charsets.UTF_8)
        }
        f.manifest=JsonObject(f.manifest + ("package_version" to str("1.0.1"))); f.authorize()
        assertEquals(AdmissionStatus.REJECTED,f.bank.importPackage(f.source).status)
        assertEquals(1,f.catalog.listFiles()!!.count { !it.name.startsWith(".") })
    }
    @Test fun duplicateItemsIncoherentReferencesAndUnsupportedOralSkillsReject() = fixture { f ->
        val original=File(f.source,"unit.json").readText(Charsets.UTF_8)
        f.editBody("unit.json") { b -> JsonObject(b + ("items" to JsonArray(b.getValue("items").jsonArray + b.getValue("items").jsonArray.first()))) }
        f.authorize(false); assertEquals(AdmissionStatus.REJECTED,f.bank.importPackage(f.source).status)
        File(f.source,"unit.json").writeText(original.replace("test.b18.practice", "test.b18.missing"),Charsets.UTF_8)
        f.authorize(false); assertEquals(AdmissionStatus.REJECTED,f.bank.importPackage(f.source).status)
        File(f.source,"unit.json").writeText(original,Charsets.UTF_8)
        f.manifest=Json.parseToJsonElement(f.manifest.toString().replace("\"reading\"", "\"listening\"")).jsonObject
        f.authorize(); assertEquals(AdmissionStatus.REJECTED,f.bank.importPackage(f.source).status)
    }
    @Test fun authorityRemovedAfterExposurePreventsNewEvaluationAndKeepsExposure() = fixture { f ->
        f.install(); Store(File(f.root,"profile")).use { store ->
            val p=SqliteProgressRepository(store); val s=AssessmentService(f.bank,p)
            val q=s.start(s.available().single().id,true,now)
            f.trust=EvidenceSnapshot()
            assertFails { s.submit(q.sessionId,"reserved-secret-1",now.plusSeconds(1)) }
            assertEquals(1,p.events().size); assertEquals(1,s.report(now.plusSeconds(2)).skills.sumOf { it.pending })
        }
    }
    @Test fun wrongClosedResponseIsRejectedWhileOpenMatchStaysPending() = fixture { f ->
        f.install(); Store(File(f.root,"profile")).use { store ->
            val s=AssessmentService(f.bank,SqliteProgressRepository(store)); var q=s.start(s.available().single().id,true,now)
            q=s.submit(q.sessionId,"incorrect-marker",now.plusSeconds(1))!!
            q=s.submit(q.sessionId,"reserved-secret-2",now.plusSeconds(2))!!
            s.submit(q.sessionId,"reserved-secret-3",now.plusSeconds(3))
            val r=s.report(now.plusSeconds(4)); assertEquals(1,r.skills.sumOf { it.rejected }); assertEquals(1,r.skills.sumOf { it.pending })
        }
    }
    @Test fun b16ReaderRejectsInjectedBankFieldsEvenWhenHashesAreUpdated() = fixture { f ->
        f.install(); Store(File(f.root,"profile")).use { store ->
            complete(AssessmentService(f.bank,SqliteProgressRepository(store)))
            val zip=File(f.root,"portable.zip"); ProductBackup.export(store,zip)
            val files=ZipFile(zip).use { z -> z.entries().asSequence().filter { it.name!="manifest.json" }.associate { it.name to z.getInputStream(it).readBytes() }.toMutableMap() }
            val events=SqliteProgressRepository(store).events().mapIndexed { i,e -> if(i==0) e.copy(payload=JsonObject(e.payload + ("prompt_es" to str("should-not-travel")))) else e }
            files["learning.jsonl"]=events.joinToString("\n") { e -> obj("event" to e.json(),"digest" to str(sha(canonicalJson(e.json()).toByteArray(Charsets.UTF_8)))).toString() }.toByteArray(Charsets.UTF_8)
            assertFails { ProductBackup.parse(files) }
        }
    }
    @Test fun unsubmittedExposureHasDateAndPendingButIsNotAResponseSample() = fixture { f ->
        f.install(); Store(File(f.root,"profile")).use { store ->
            val s=AssessmentService(f.bank,SqliteProgressRepository(store))
            s.start(s.available().single().id,true,now)
            val r=s.report(now.plusSeconds(1)).skills.single { it.skill=="reading" }
            assertEquals(0,r.samples); assertEquals(1,r.pending); assertEquals(now,r.lastAt)
            assertEquals(0,r.freshIndependent)
        }
    }
    @Test fun multipleReviewedObjectivesForOneSkillDoNotDuplicateEvidence() = fixture { f ->
        val m=f.manifest
        val objectives=m.getValue("objectives").jsonArray + obj("id" to str("test.reading-two"),"description" to str("Second synthetic objective"),"skills" to JsonArray(listOf(str("reading"))))
        val artifacts=m.getValue("artifacts").jsonArray.map { it.jsonObject }.map { a ->
            if (a.strings("objective_ids")==listOf("test.reading")) JsonObject(a + ("objective_ids" to JsonArray(listOf(str("test.reading"),str("test.reading-two"))))) else a }
        f.manifest=JsonObject(m + mapOf("objectives" to JsonArray(objectives),"artifacts" to JsonArray(artifacts)))
        f.authorize(); f.install()
        Store(File(f.root,"profile")).use { store ->
            val s=AssessmentService(f.bank,SqliteProgressRepository(store)); complete(s)
            assertEquals(2,s.report(now.plusSeconds(10)).skills.single { it.skill=="reading" }.samples)
        }
    }
}
