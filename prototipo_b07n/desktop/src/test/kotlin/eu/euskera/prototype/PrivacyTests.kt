package eu.euskera.prototype

import java.io.File
import java.nio.file.Files
import java.time.Instant
import kotlinx.serialization.json.*
import org.junit.Test
import kotlin.test.*

/** Canaries are generated at runtime. Assertions never include their values or file contents. */
class PrivacyTests {
    private fun isolated(block: (File) -> Unit) {
        val root=Files.createTempDirectory("b27-test-").toFile().canonicalFile
        try { block(root) } finally { root.deleteRecursively() }
    }
    private fun canary() = "personal-"+uuid()+"-ñ"
    private fun absent(root: File, value: String) {
        val encodings=listOf(value.toByteArray(Charsets.UTF_8),value.toByteArray(Charsets.UTF_16LE))
        root.walkTopDown().filter { it.isFile }.forEach { file ->
            val bytes=file.readBytes()
            assertTrue(encodings.none { needle -> (0..bytes.size-needle.size).any { i -> needle.indices.all { j -> bytes[i+j]==needle[j] } } },"PRIVACY_CANARY_RETAINED")
        }
    }
    private fun attempt(s: Store, value: String): LearningEvent {
        val at=Instant.now().toString()
        return LearningEvent(uuid(),uuid(),s.deviceId(),1,at,at,"attempt_recorded",obj("response_original" to str(value)))
            .also { SqliteProgressRepository(s).append(it) }
    }
    @Test fun wholeProfileRemovesFilesDerivativesWalAndInternalCopiesAfterReopen() = isolated { root ->
        val home=File(root,"profile"); val secret=canary(); lateinit var old: File
        SyncProfile(home).use { p ->
            val card=p.study(); p.rate(card.id,3); p.vocabulary.edit(card.id,secret,secret)
            p.store.save(secret); attempt(p.store,secret)
            val wav=Wav.tone(1); val hash=sha(wav); File(p.store.media,"$hash.wav").writeBytes(wav)
            p.store.exec("INSERT INTO media VALUES(?,?)",hash,wav.size.toString())
            File(home,"ephemeral").mkdirs(); File(home,"ephemeral/recording.wav").writeText(secret)
            p.store.backupDatabase(File(home,"pre_migration_${uuid()}.sqlite"))
            old=File(root,"external-before.zip"); ProductBackup.export(p.store,old)
            PrivacyData.erase(p.store)
            assertTrue(p.store.attempts().isEmpty()); assertTrue(p.vocabulary.cards().isEmpty())
            assertTrue(p.progress.state().attempts.isEmpty()); assertTrue(p.progress.state().reviews.isEmpty())
            assertEquals("0",p.store.scalar("SELECT count(*) FROM sync_operations"))
            assertEquals("0",p.store.scalar("SELECT count(*) FROM media"))
        }
        Store(home).use { s ->
            assertNotNull(ProductBackup.incompatibility(s,Backup.preview(old)))
            assertFails { Backup.restore(s,Backup.preview(old)) }
            val after=File(root,"after.zip"); ProductBackup.export(s,after)
            Store(File(root,"restored")).use { copy ->
                Backup.restore(copy,Backup.preview(after)); Backup.restore(copy,Backup.preview(after))
                assertFails { Backup.restore(copy,Backup.preview(old)) }
            }
        }
        absent(home,secret); absent(File(root,"restored"),secret)
        // The app cannot delete a user-selected exported ZIP.
        assertTrue(old.isFile)
    }
    @Test fun cardErasePreservesUnrelatedAttemptCardReviewAndCurriculum() = isolated { root ->
        SyncProfile(File(root,"profile")).use { p ->
            val card=p.study(); p.rate(card.id,3)
            val other=p.vocabulary.add(card.copy(id=uuid(),form="beste",senseId="other",sentence="conservar",note="conservar"))
            p.rate(other.id,4)
            val secret=canary(); p.vocabulary.edit(card.id,secret,secret)
            val before=p.progress.state().attempts
            PrivacyData.erase(p.store,card.id)
            assertEquals(listOf(other),p.vocabulary.cards()); assertEquals(before,p.progress.state().attempts)
            assertEquals(1,p.progress.state().reviews.size)
            assertTrue(File(p.home,"fixture-source").exists())
            absent(p.home,secret)
            val zip=File(root,"after.zip"); ProductBackup.export(p.store,zip); Backup.preview(zip)
        }
    }
    @Test fun failuresBeforeCommitRollbackDataFilesAndAppendOnlyGuards() = isolated { root ->
        SyncProfile(File(root,"profile")).use { p ->
            val card=p.study(); val secret=canary(); p.vocabulary.edit(card.id,secret,secret)
            val copy=File(p.home,"pre_migration_${uuid()}.sqlite"); p.store.backupDatabase(copy)
            val before=p.store.rows("SELECT body FROM learning_events"); val origin=p.store.deviceId()
            for(point in 0..1) {
                assertFails { PrivacyData.erase(p.store) { if(it==point) error("INJECTED") } }
                assertEquals(before,p.store.rows("SELECT body FROM learning_events"))
                assertTrue(p.vocabulary.cards().single().note==secret,"ROLLBACK_CARD")
                assertEquals(origin,p.store.deviceId()); assertTrue(copy.isFile)
                assertFails { p.store.exec("DELETE FROM learning_events") }
                assertFails { p.store.exec("DELETE FROM sync_operations") }
            }
        }
    }
    @Test fun committedInterruptionFinishesCleanupAtNextOpen() = isolated { root ->
        val home=File(root,"profile"); val secret=canary()
        SyncProfile(home).use { p ->
            p.study(); p.store.save(secret); attempt(p.store,secret)
            p.store.backupDatabase(File(home,"pre_migration_${uuid()}.sqlite"))
            assertFails { PrivacyData.erase(p.store) { if(it==2) error("INTERRUPTED") } }
            assertTrue(File(home,".b27-cleanup.json").isFile)
        }
        Store(home).use { assertTrue(it.attempts().isEmpty()); it.checkIntegrity() }
        assertFalse(File(home,".b27-cleanup.json").exists()); absent(home,secret)
    }
    @Test fun oldLearningAppendAndOldSyncCannotRetainDeletedText() = isolated { root ->
        SyncProfile(File(root,"a")).use { a -> SyncProfile(File(root,"b")).use { b ->
            authorize(a,b); val card=a.study(); a.vocabulary.edit(card.id,canary(),canary()); transfer(a,b)
            val old=a.progress.events().first { it.kind=="attempt_recorded" }
            PrivacyData.erase(b.store)
            assertFails { b.progress.append(old) }
            authorize(a,b)
            val batch=a.sync.batch(b.sync.deviceId)
            assertFails { b.sync.receive(batch) }
            assertEquals("0",b.store.scalar("SELECT count(*) FROM sync_operations"))
        } }
    }
    @Test fun mediaOnlyOldBackupIsRejectedAndDeletionLedgerIsPortable() = isolated { root ->
        Store(File(root,"profile")).use { s ->
            val bytes=Wav.tone(1); val hash=sha(bytes); File(s.media,"$hash.wav").writeBytes(bytes)
            s.exec("INSERT INTO media VALUES(?,?)",hash,bytes.size.toString())
            val old=File(root,"old.zip"); ProductBackup.export(s,old)
            PrivacyData.erase(s)
            assertNotNull(ProductBackup.incompatibility(s,Backup.preview(old)))
            assertFails { Backup.restore(s,Backup.preview(old)) }
            assertEquals("0",s.scalar("SELECT count(*) FROM media"))
        }
    }
    @Test fun legacyTechnicalDeleteIsCompactedWithoutDeletingOtherText() = isolated { root ->
        Store(File(root,"profile")).use { s ->
            val secret=canary(); val e=s.save(secret); s.save("conservar")
            s.backupDatabase(File(s.directory,"pre_migration_${uuid()}.sqlite"))
            s.delete(e.entity); PrivacyData.cleanTechnicalDeletion(s)
            assertEquals("conservar",s.attempts().single()[1]); absent(s.directory,secret)
        }
    }
    @Test fun cleanupFailureStaysPendingUntilTheFileCanBeRemoved() = isolated { root ->
        val home=File(root,"profile"); lateinit var blocked: File
        Store(home).use { s ->
            s.save(canary())
            blocked=File(home,"pre_migration_${uuid()}.sqlite").apply { mkdirs() }
            assertFails { PrivacyData.erase(s) }
            assertTrue(File(home,".b27-cleanup.json").isFile)
            assertTrue(s.attempts().isEmpty())
        }
        assertFails { Store(home).close() }
        check(blocked.delete()) // Only our empty fixture directory.
        Store(home).use { assertTrue(it.attempts().isEmpty()); it.checkIntegrity() }
        assertFalse(File(home,".b27-cleanup.json").exists())
    }
    @Test fun audioErrorsAndCapturedLogsDoNotRevealExceptionInput() = isolated { root ->
        val secret=canary(); val captured=java.io.ByteArrayOutputStream()
        val out=System.out; val err=System.err
        try {
            java.io.PrintStream(captured,true,"UTF-8").use { sink ->
                System.setOut(sink); System.setErr(sink)
                val audio=DesktopAudio(inputFactory={ error(secret) })
                AudioSession(audio,File(root,"ephemeral")).use { session ->
                    session.playReference { error(secret) }
                    assertFalse(session.state().message.contains(secret),"PRIVATE_ERROR_MESSAGE")
                    val done=java.util.concurrent.CountDownLatch(1)
                    var message=""
                    audio.record(File(root,"capture.wav"),{ message=it; done.countDown() })
                    assertTrue(done.await(4,java.util.concurrent.TimeUnit.SECONDS),"ERROR_CALLBACK_TIMEOUT")
                    assertFalse(message.contains(secret),"PRIVATE_CAPTURE_MESSAGE")
                }
            }
        } finally { System.setOut(out); System.setErr(err) }
        assertFalse(captured.toString("UTF-8").contains(secret),"PRIVATE_LOG_VALUE")
    }
    @Test fun deletionLedgerChunksWithoutKeepingPayloadsAndStillExportsB16() = isolated { root ->
        Store(File(root,"profile")).use { s ->
            val now=Instant.now().toString(); val device=s.deviceId(); val secret=canary()
            val old=(1..230).map { LearningEvent(uuid(),uuid(),device,it.toLong(),now,now,"local_fixture",obj("private" to str(secret))) }
            s.transaction { old.forEach { SyncJournal.insertLearning(s,it) }; SyncJournal.projectLearning(s) }
            PrivacyData.erase(s)
            val remaining=SqliteProgressRepository(s).events()
            assertTrue(remaining.all { it.kind==PrivacyData.kind })
            assertEquals(old.map { it.id }.toSet(),remaining.flatMap { it.payload.getValue("learning_ids").jsonArray.map { v -> v.jsonPrimitive.content } }.toSet())
            assertFails { SqliteProgressRepository(s).append(old.last()) }
            absent(s.directory,secret)
            val zip=File(root,"after.zip"); ProductBackup.export(s,zip); Backup.preview(zip)
        }
    }
    @Test fun uncaughtFailureHandlerKeepsPlatformLifecycleWithoutPrivateCauses() {
        val secret=canary(); val previous=Thread.getDefaultUncaughtExceptionHandler()
        var delivered: Throwable?=null
        try {
            Thread.setDefaultUncaughtExceptionHandler { _, failure -> delivered=failure }
            installPrivateFailureHandler()
            Thread.getDefaultUncaughtExceptionHandler().uncaughtException(Thread.currentThread(),IllegalStateException(secret,RuntimeException(secret)))
            assertNotNull(delivered,"PLATFORM_CRASH_HANDLER_MISSING")
            assertTrue(delivered!!.message=="EUSKERA_UNEXPECTED_FAILURE","CRASH_CODE")
            assertNull(delivered!!.cause,"PRIVATE_CRASH_CAUSE")
            assertTrue(delivered!!.stackTrace.isEmpty(),"PRIVATE_CRASH_STACK")
            assertFalse(delivered!!.stackTraceToString().contains(secret),"PRIVATE_CRASH_VALUE")
        } finally { Thread.setDefaultUncaughtExceptionHandler(previous) }
    }
    @Test fun disposedRepositoriesCannotWriteAfterProfileEraseButNewSessionCanStudy() = isolated { root ->
        SyncProfile(File(root,"profile")).use { p ->
            val card=p.study(); val late=card.copy(id=uuid(),form="late",senseId="late",sentence=canary())
            val now=Instant.now().toString()
            val event=LearningEvent(uuid(),uuid(),p.store.deviceId(),999,now,now,"local_fixture",obj("private" to str(canary())))
            PrivacyData.erase(p.store)
            assertFails { p.progress.append(event) }; assertFails { p.vocabulary.add(late) }
            assertTrue(SqliteVocabularyRepository(p.store).cards().isEmpty())
            val fresh=SqliteProgressRepository(p.store)
            assertTrue(fresh.append(event.copy(id=uuid(),entityId=uuid(),deviceId=p.store.deviceId(),payload=obj("new" to str("nueva sesión")))))
            val tracker=StudyActivityTracker(p.progress); tracker.resetAfterDeletion(fresh); tracker.start(); tracker.signal(); tracker.pause()
        }
    }
}
