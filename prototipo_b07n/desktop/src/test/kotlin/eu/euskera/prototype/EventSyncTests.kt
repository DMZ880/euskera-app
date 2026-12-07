package eu.euskera.prototype

import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import eu.euskera.prototype.content.*
import eu.euskera.prototype.evaluation.ResponseOrigin
import kotlinx.serialization.json.*
import org.junit.Test
import java.io.File
import java.nio.file.Files
import java.time.Instant
import kotlin.test.*

internal class SyncProfile(val home: File) : AutoCloseable {
    val store = Store(home)
    val sync = EventSync(store)
    val content = UiSmokeFixture.repository(home,!File(home,"fixture-source").exists())
    val lesson = content.lessons().single()
    val progress = SqliteProgressRepository(store)
    val vocabulary = SqliteVocabularyRepository(store)
    val journey = LessonJourney(content,progress)
    fun stamp(at: String = "2026-12-06T10:00:00Z"): EventStamp = EventStamp(uuid(),uuid(),sync.deviceId,
        (progress.events().maxOfOrNull { it.logicalTime } ?: 0)+1,at,at)
    fun study(at: String = "2026-12-06T10:00:00Z"): VocabularyCard {
        for(step in listOf("situation","input")) journey.completeStep(lesson,step,null,stamp(at))
        val s = stamp(at); journey.submit(lesson,"practice","kaixo",ResponseOrigin.USER,s)
        journey.completeStep(lesson,"practice",s.entityId,stamp(at))
        return VocabularyService(content,vocabulary).add(lesson,"practice","word","sense","original n\u0303")
    }
    fun rate(id: String, grade: Int, at: String = "2026-12-06T10:00:00Z") = CardReviewService(vocabulary,progress).rate(id,grade,stamp(at))
    override fun close() = store.close()
}

internal fun authorize(a: SyncProfile,b: SyncProfile) {
    a.sync.authorizeLocalPeer(b.sync.deviceId); b.sync.authorizeLocalPeer(a.sync.deviceId)
}
internal fun transfer(a: SyncProfile,b: SyncProfile): Int {
    var count = 0
    repeat(200) {
        val batch = a.sync.batch(b.sync.deviceId)
        if(strictJson(batch.toString(Charsets.UTF_8)).jsonObject.getValue("operations").jsonArray.isEmpty()) return count
        val receipt = b.sync.receive(batch); a.sync.acknowledge(batch,receipt); count++
    }
    error("SYNC_NOT_DRAINED")
}

class EventSyncTests {
    private fun profiles(block: (SyncProfile,SyncProfile) -> Unit) {
        // Windows TEMP may contain an 8.3 alias; content fixtures require canonical paths.
        val root = Files.createTempDirectory("b26-test-").toFile().canonicalFile
        try { SyncProfile(File(root,"a")).use { a -> SyncProfile(File(root,"b")).use { b -> authorize(a,b); block(a,b) } } }
        finally { root.deleteRecursively() }
    }
    private fun snapshot(p: SyncProfile) = canonicalJson(obj("learning" to p.progress.state().json(),
        "reviews" to ProductBackup.projection(p.progress.events()),
        "cards" to JsonArray(p.vocabulary.cards().sortedBy { it.id }.map { str(it.toString()) }),
        "journey" to JsonArray(p.journey.state(p.lesson).completedStepIds.map(::str))))
    private fun rewrite(bytes: ByteArray, f: (JsonObject) -> JsonObject) = canonicalJson(f(strictJson(bytes.toString(Charsets.UTF_8)).jsonObject)).toByteArray(Charsets.UTF_8)

    @Test fun twoOfflineProfilesPreserveAttemptsConcurrentRatingsAndContinuation() = profiles { a,b ->
        val ca = a.study(); val cb = b.study(); assertEquals(ca.id,cb.id)
        a.rate(ca.id,3); b.rate(cb.id,1)
        assertEquals(1,a.progress.state().attempts.size); assertEquals(1,b.progress.state().attempts.size)
        transfer(a,b); transfer(b,a); transfer(a,b)
        assertEquals(snapshot(a),snapshot(b)); assertEquals(2,a.progress.state().attempts.size)
        assertEquals(2,a.progress.state().reviews.size)
        assertEquals(2,CardReviewReplay.rebuild(a.progress.events()).cards.getValue(ca.id).memory!!.reps)
        assertEquals("production",b.journey.state(b.lesson).nextStep!!.id)
        val s=b.stamp(); b.journey.submit(b.lesson,"production","mi respuesta ñ",ResponseOrigin.USER,s)
        b.journey.completeStep(b.lesson,"production",s.entityId,b.stamp()); transfer(b,a)
        assertEquals(snapshot(a),snapshot(b)); assertEquals("review",a.journey.state(a.lesson).nextStep!!.id)
    }
    @Test fun duplicateLostReceiptAndReopenAreIdempotent() {
        val root=Files.createTempDirectory("b26-reopen-").toFile().canonicalFile
        try {
            lateinit var batch: ByteArray; lateinit var aId: String; lateinit var bId: String; lateinit var expected: String
            SyncProfile(File(root,"a")).use { a -> SyncProfile(File(root,"b")).use { b ->
                authorize(a,b); aId=a.sync.deviceId; bId=b.sync.deviceId; a.rate(a.study().id,4)
                batch=a.sync.batch(bId); b.sync.receive(batch) // Lose receipt; close both processes' stores.
                expected=snapshot(b)
            } }
            SyncProfile(File(root,"a")).use { a -> SyncProfile(File(root,"b")).use { b ->
                assertEquals(aId,a.sync.deviceId); assertEquals(bId,b.sync.deviceId)
                assertContentEquals(batch,a.sync.batch(bId))
                val changes=b.store.scalar("SELECT total_changes()")
                repeat(3) { a.sync.acknowledge(batch,b.sync.receive(batch)) }
                assertEquals(changes,b.store.scalar("SELECT total_changes()"))
                assertEquals(expected,snapshot(b)); assertEquals(0,transfer(a,b))
            } }
        } finally { root.deleteRecursively() }
    }
    @Test fun reverseDeliveryGapsAndRepeatedBatchesKeepContiguousCursors() = profiles { a,b ->
        a.study(); val all = a.sync.batch(b.sync.deviceId)
        val j=strictJson(all.toString(Charsets.UTF_8)).jsonObject
        val ops=j.getValue("operations").jsonArray
        val tail=rewrite(all) { JsonObject(it + ("operations" to JsonArray(ops.drop(1).reversed()))) }
        val receipt=b.sync.receive(tail); assertEquals(0L,receipt.cursors[a.sync.deviceId])
        a.sync.acknowledge(tail,receipt); assertTrue(a.sync.batch(b.sync.deviceId).isNotEmpty())
        b.sync.receive(all); b.sync.receive(tail)
        assertEquals(ops.size.toLong(),b.sync.cursors()[a.sync.deviceId]); assertEquals(snapshot(a),snapshot(b))
        val maxClock=SyncJournal.operations(b.store).maxOf { it.clock }
        assertTrue(b.store.scalar("SELECT clock FROM sync_identity").toLong() >= maxClock)
        // An edit after receiving an older prefix still observes the highest Lamport value.
        b.vocabulary.edit(b.vocabulary.cards().single().id,"edición después del hueco","")
        transfer(b,a); assertEquals("edición después del hueco",a.vocabulary.cards().single().sentence)
    }
    @Test fun concurrentEditsUseLogicalOrderAndPreserveBothVersionsInJournal() = profiles { a,b ->
        val card=a.study(); transfer(a,b); transfer(b,a)
        a.vocabulary.edit(card.id,"frase A","nota A"); b.vocabulary.edit(card.id,"frase B","nota B")
        val expected = if(a.sync.deviceId > b.sync.deviceId) "frase A" else "frase B"
        transfer(b,a); transfer(a,b); transfer(b,a)
        assertEquals(expected,a.vocabulary.cards().single().sentence); assertEquals(snapshot(a),snapshot(b))
        val history=SyncJournal.operations(a.store).filter { it.kind=="card" }.map { it.data.string("sentence") }
        assertContains(history,"frase A"); assertContains(history,"frase B")
        a.vocabulary.edit(card.id,"edición causal posterior",""); transfer(a,b)
        assertEquals("edición causal posterior",b.vocabulary.cards().single().sentence)
    }
    @Test fun skewedClocksDoNotChooseEditWinnerOrLoseRatings() = profiles { a,b ->
        val card=a.study("2046-01-01T00:00:00Z"); transfer(a,b)
        a.rate(card.id,4,"2046-01-01T00:00:00Z"); b.rate(card.id,1,"2001-01-01T00:00:00Z")
        transfer(b,a); transfer(a,b)
        assertEquals(snapshot(a),snapshot(b)); val replay=CardReviewReplay.rebuild(a.progress.events())
        assertTrue(replay.blockedCards.isEmpty()); assertEquals(2,replay.cards.getValue(card.id).memory!!.reps)
        assertTrue(a.progress.events().any { it.occurredAt=="2001-01-01T00:00:00Z" })
    }
    @Test fun halfBatchFailureRollsBackJournalProjectionAndCursorBeforeRetry() = profiles { a,b ->
        a.study(); val batch=a.sync.batch(b.sync.deviceId); val before=snapshot(b); val cursors=b.sync.cursors()
        for(fail in listOf(0,2,EventSync.ITEMS)) {
            assertFails { b.sync.receive(batch) { if(it==fail) error("controlled_disconnect") } }
            assertEquals(before,snapshot(b)); assertEquals(cursors,b.sync.cursors())
            assertEquals("0",b.store.scalar("SELECT count(*) FROM sync_operations"))
        }
        a.sync.acknowledge(batch,b.sync.receive(batch)); assertEquals(snapshot(a),snapshot(b))
    }
    @Test fun databaseFailureDoesNotAcknowledgeAndRetryWorks() = profiles { a,b ->
        a.study(); val bytes=a.sync.batch(b.sync.deviceId)
        b.store.exec("CREATE TRIGGER b26_fail BEFORE UPDATE ON learning_state BEGIN SELECT RAISE(ABORT,'controlled_io'); END")
        assertFails { b.sync.receive(bytes) }; assertTrue(b.sync.cursors().isEmpty()); assertTrue(b.vocabulary.cards().isEmpty())
        b.store.exec("DROP TRIGGER b26_fail"); a.sync.acknowledge(bytes,b.sync.receive(bytes)); assertEquals(snapshot(a),snapshot(b))
    }
    @Test fun deleteDominatesConcurrentEditAndDelayedOldBatch() = profiles { a,b ->
        val card=a.study(); transfer(a,b); val old=b.sync.batch(a.sync.deviceId)
        a.sync.deleteCard(card.id); b.vocabulary.edit(card.id,"copia atrasada","")
        transfer(b,a); transfer(a,b); transfer(b,a); a.sync.receive(old)
        assertTrue(a.vocabulary.cards().isEmpty()); assertTrue(b.vocabulary.cards().isEmpty())
        assertEquals(snapshot(a),snapshot(b)); assertFails { VocabularyService(b.content,b.vocabulary).add(b.lesson,"practice","word","sense","") }
    }
    @Test fun oldB16CopyCannotResurrectAndDeletionSurvivesFreshManualRestore() = profiles { a,b ->
        val card=a.study(); a.rate(card.id,3)
        val old=File(a.home,"old.zip"); ProductBackup.export(a.store,old)
        a.sync.deleteCard(card.id)
        val before=snapshot(a); assertFails { Backup.restore(a.store,Backup.preview(old)) }; assertEquals(before,snapshot(a))
        val after=File(a.home,"deleted.zip"); ProductBackup.export(a.store,after)
        Backup.restore(b.store,Backup.preview(after)); Backup.restore(b.store,Backup.preview(after))
        assertTrue(b.vocabulary.cards().isEmpty()); assertEquals(1,VocabularyDeletion.events(b.store).size)
        assertFails { Backup.restore(b.store,Backup.preview(old)) }; assertTrue(b.vocabulary.cards().isEmpty())
        // Even a post-delete B16 copy must not become a merge for divergent review history.
        SyncProfile(File(a.home.parentFile,"manual-divergent")).use { d ->
            Backup.restore(d.store,Backup.preview(old)); d.rate(card.id,1)
            val state=snapshot(d); assertFails { Backup.restore(d.store,Backup.preview(after)) }; assertEquals(state,snapshot(d))
        }
        // A reset/new installation with an old manual copy learns the tombstone from its up-to-date peer.
        val cHome=File(a.home.parentFile,"restored-old")
        SyncProfile(cHome).use { c ->
            Backup.restore(c.store,Backup.preview(old)); authorize(a,c); transfer(c,a); transfer(a,c)
            assertTrue(c.vocabulary.cards().isEmpty()); assertTrue(a.vocabulary.cards().isEmpty())
        }
    }
    @Test fun malformedFutureOversizedAndForbiddenPayloadsAreRejectedBeforeAnyWrite() = profiles { a,b ->
        a.study(); val bytes=a.sync.batch(b.sync.deviceId); val before=b.store.scalar("SELECT total_changes()")
        val bad = listOf(
            rewrite(bytes) { JsonObject(it + ("version" to JsonPrimitive(2))) },
            rewrite(bytes) { JsonObject(it + ("credentials" to str("must-not-cross"))) },
            rewrite(bytes) { j -> JsonObject(j + ("operations" to JsonArray(List(65) { j.getValue("operations").jsonArray.first() }))) },
            ByteArray(EventSync.BATCH_BYTES+1), "{\"version\":1,\"version\":1}".toByteArray(),
            rewrite(bytes) { j -> JsonObject(j + ("operations" to JsonArray(j.getValue("operations").jsonArray.map { op ->
                val o=op.jsonObject; if(o.string("kind")!="card") op else JsonObject(o + ("data" to JsonObject(o.getValue("data").jsonObject + ("audio" to str("private")))))
            }))) }
        )
        bad.forEach { assertFails { b.sync.receive(it) } }
        val nested=rewrite(bytes) { j -> JsonObject(j + ("operations" to JsonArray(j.getValue("operations").jsonArray.map { op ->
            val o=op.jsonObject; val data=o.getValue("data").jsonObject
            if(o.string("kind")!="learning" || data.string("kind")!="attempt_recorded") op
            else JsonObject(o + ("data" to JsonObject(data + ("payload" to JsonObject(data.getValue("payload").jsonObject +
                ("duration_active_ms" to obj("private_audio" to str("must-not-cross"))))))))
        }))) }
        assertFails { b.sync.receive(nested) }
        assertEquals(before,b.store.scalar("SELECT total_changes()")); assertTrue(b.sync.cursors().isEmpty())
    }
    @Test fun unsupportedLocalKindsPrivateDraftsAudioAndReservedDataDoNotEnterBatch() = profiles { a,b ->
        a.study()
        for(kind in listOf("private_draft","unknown_future")) {
            val s=a.stamp(); a.progress.append(LearningEvent(s.eventId,s.entityId,s.deviceId,s.logicalTime,s.recordedAt,s.occurredAt,kind,obj("secret" to str("PRIVATE_SENTINEL"))))
        }
        a.store.save("LOCAL_TECHNICAL_SENTINEL"); File(a.store.media,"not-registered.wav").writeText("AUDIO_SENTINEL")
        val batch=a.sync.batch(b.sync.deviceId).toString(Charsets.UTF_8)
        assertFalse(batch.contains("PRIVATE_SENTINEL")); assertFalse(batch.contains("LOCAL_TECHNICAL_SENTINEL")); assertFalse(batch.contains("AUDIO_SENTINEL"))
        assertFalse(batch.contains("assessment_result")); assertFalse(LanSync.enabled); assertFails { LanSync.connect() }
        // A forged wire operation cannot use an excluded kind even with an otherwise valid envelope.
        val forged=rewrite(a.sync.batch(b.sync.deviceId)) { j ->
            val op=j.getValue("operations").jsonArray.first().jsonObject
            val e=a.progress.events().first { it.kind=="private_draft" }
            JsonObject(j + ("operations" to JsonArray(listOf(JsonObject(op + mapOf("kind" to str("learning"),"entity" to str(e.id),"data" to e.json()))))))
        }
        assertFails { b.sync.receive(forged) }; assertTrue(b.progress.events().isEmpty())
    }
    @Test fun wrongLocalPeerRecipientReceiptAndRevocationFailClosed() = profiles { a,b ->
        a.study(); val bytes=a.sync.batch(b.sync.deviceId)
        assertFails { b.sync.receive(rewrite(bytes) { JsonObject(it + ("receiver" to str(uuid()))) }) }
        assertFails { b.sync.receive(rewrite(bytes) { JsonObject(it + ("sender" to str(uuid()))) }) }
        val receipt=b.sync.receive(bytes)
        assertFails { a.sync.acknowledge(bytes,receipt.copy(receiver=uuid())) }
        assertFails { a.sync.acknowledge(bytes,receipt.copy(batchDigest="incorrect")) }
        b.sync.revokeLocalPeer(a.sync.deviceId); assertFails { b.sync.receive(bytes) }
    }
    @Test fun eventOrOriginForkRejectsWholeBatchWithoutOverwriting() = profiles { a,b ->
        a.study(); val bytes=a.sync.batch(b.sync.deviceId); b.sync.receive(bytes); val before=snapshot(b)
        val fork=rewrite(bytes) { j -> JsonObject(j + ("operations" to JsonArray(j.getValue("operations").jsonArray.map { op ->
            val o=op.jsonObject; if(o.string("kind")!="card") op else JsonObject(o + ("data" to JsonObject(o.getValue("data").jsonObject + ("note" to str("fork")))))
        }))) }
        assertFails { b.sync.receive(fork) }; assertEquals(before,snapshot(b))
    }
    @Test fun batchesAreBoundedAndDrainOverMultipleRoundTrips() = profiles { a,b ->
        a.study()
        repeat(150) { a.vocabulary.edit(a.vocabulary.cards().single().id,"versión $it", "ñ".repeat(2000)) }
        val bytes=a.sync.batch(b.sync.deviceId); assertTrue(bytes.size<=EventSync.BATCH_BYTES)
        assertTrue(strictJson(bytes.toString(Charsets.UTF_8)).jsonObject.getValue("operations").jsonArray.size<=64)
        assertTrue(transfer(a,b)>=3); assertEquals(snapshot(a),snapshot(b))
    }
    @Test fun staleDatabaseCloneCannotResurrectDeletedSenseOrOverwriteOrigin() = profiles { a,b ->
        val card=a.study(); transfer(a,b)
        val copy=File(a.home.parentFile,"before-delete.sqlite"); a.store.backupDatabase(copy)
        a.sync.deleteCard(card.id); transfer(a,b)
        val cloneHome=File(a.home.parentFile,"stale-clone").apply { mkdirs() }
        copy.copyTo(File(cloneHome,"euskera.sqlite"))
        Store(cloneHome).use { cloned ->
            val c=EventSync(cloned)
            assertEquals(a.sync.deviceId,c.deviceId)
            assertFails { c.authorizeLocalPeer(a.sync.deviceId) }
            // Same old installation with new writes forks a sequence already used for the deletion.
            SqliteVocabularyRepository(cloned).edit(card.id,"edición de clon atrasado","")
            val before=snapshot(b)
            assertFails { b.sync.receive(c.batch(b.sync.deviceId)) }
            assertEquals(before,snapshot(b)); assertTrue(b.vocabulary.cards().isEmpty())
        }
    }
    @Test fun legacyDifferentIdsForSameSenseRejectAtomicallyInsteadOfLosingReviews() = profiles { a,b ->
        val card=a.study(); b.vocabulary.add(card.copy(id=uuid())); b.rate(b.vocabulary.cards().single().id,2)
        val before=snapshot(b); val bytes=a.sync.batch(b.sync.deviceId)
        assertFails { b.sync.receive(bytes) }; assertEquals(before,snapshot(b))
        assertTrue(b.sync.cursors()[a.sync.deviceId] == null)
    }
    @Test fun migrationV3PreservesDataAndRollbackAtEveryNewBoundary() {
        val root=Files.createTempDirectory("b26-migration-").toFile().canonicalFile
        try {
            fun raw(dir: File): List<List<String>> = BundledSQLiteDriver().open(File(dir,"euskera.sqlite").absolutePath).use { c ->
                listOf("PRAGMA user_version","SELECT name,sql FROM sqlite_master ORDER BY name","SELECT * FROM learning_events","SELECT * FROM vocabulary_cards","SELECT * FROM events").map { q ->
                    c.prepare(q).use { s -> buildList { while(s.step()) add((0 until s.getColumnCount()).joinToString("|") { s.getText(it) }) } }
                }
            }
            for(fail in listOf(3,4,2)) {
                val dir=File(root,"p$fail")
                SyncProfile(dir).use { p -> p.study(); p.rate(p.vocabulary.cards().single().id,3)
                    p.store.exec("DROP TABLE sync_cursors"); p.store.exec("DROP TABLE sync_peers"); p.store.exec("DROP TABLE sync_card_winners")
                    p.store.exec("DROP TABLE sync_operations"); p.store.exec("DROP TABLE sync_identity"); p.store.exec("PRAGMA user_version=3") }
                val before=raw(dir)
                assertFails { Store(dir) { if(it==fail) error("migration rollback") } }
                assertEquals(before,raw(dir))
                Store(dir).use { s -> assertEquals("4",s.scalar("PRAGMA user_version")); assertEquals(1,SqliteProgressRepository(s).state().attempts.size)
                    assertEquals(1,SqliteVocabularyRepository(s).cards().size); assertEquals(1,SqliteProgressRepository(s).state().reviews.size) }
                val backup=dir.listFiles()!!.first { it.name.startsWith("pre_migration_") }
                val restored=File(root,"rollback-$fail").apply { mkdirs() }; backup.copyTo(File(restored,"euskera.sqlite"))
                assertEquals(before,raw(restored))
            }
        } finally { root.deleteRecursively() }
    }
    @Test fun realB20B25LessonEventsTransferWithoutCatalogOrAuthorityInWire() {
        profiles { a,b ->
            val repo=PersonalPracticeCatalog.open(File(a.home,"b20")); val lesson=repo.lessons().single { it.packageRef.id == "euskera.personal.identidad" }
            val journey=LessonJourney(repo,a.progress)
            while(journey.state(lesson).nextStep!!.exercise==null) journey.completeStep(lesson,journey.state(lesson).nextStep!!.id,null,a.stamp())
            val s=a.stamp(); journey.submit(lesson,journey.state(lesson).nextStep!!.id,"Nahia",ResponseOrigin.USER,s)
            journey.completeStep(lesson,journey.state(lesson).nextStep!!.id,s.entityId,a.stamp())
            val bytes=a.sync.batch(b.sync.deviceId); assertFalse(bytes.toString(Charsets.UTF_8).contains("solutions"))
            b.sync.receive(bytes); assertEquals(a.progress.events().toSet(),b.progress.events().toSet())
            val destination=PersonalPracticeCatalog.open(File(b.home,"b20"))
            assertEquals(journey.state(lesson).nextStep!!.id,LessonJourney(destination,b.progress).state(destination.lessons().single { it.packageRef.id == "euskera.personal.identidad" }).nextStep!!.id)
        }
    }
}

/** Reproducible local walkthrough with isolated synthetic profiles; no server or LAN claim. */
object SyncProfilesDemo {
    @JvmStatic fun main(args: Array<String>) {
        val root=File("build/b26-demo/${uuid()}").canonicalFile
        SyncProfile(File(root,"a")).use { a -> SyncProfile(File(root,"b")).use { b ->
            val cardA=a.study(); val cardB=b.study(); a.rate(cardA.id,3); b.rate(cardB.id,1)
            println("B26 motor LOCAL. LAN=${LanSync.enabled}. Perfiles: $root")
            println("Sin intercambio: intentos A=${a.progress.state().attempts.size}, B=${b.progress.state().attempts.size}")
            authorize(a,b); transfer(a,b); transfer(b,a); transfer(a,b)
            check(a.progress.events().toSet()==b.progress.events().toSet())
            println("Tras intercambio: intentos=${b.progress.state().attempts.size}, repasos=${b.progress.state().reviews.size}, siguiente=${b.journey.state(b.lesson).nextStep!!.id}")
            a.sync.deleteCard(cardA.id); transfer(a,b); check(b.vocabulary.cards().isEmpty())
            println("Borrado terminal propagado. Sin sockets, cuenta, nube, audio o credenciales.")
        } }
    }
}
