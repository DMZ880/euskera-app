package eu.euskera.prototype

import java.io.File
import java.io.FileOutputStream
import java.time.Instant
import java.util.UUID
import kotlinx.serialization.json.*

/** Local deletion ledger travels as an opaque B10 event in B16; no answer, note or audio. */
object PrivacyData {
    const val kind = "private_data_erased"
    private const val journal = ".b27-cleanup.json"
    private fun events(s: Store) = s.rows("SELECT body FROM learning_events").map { LearningEvent.parse(strictJson(it[0]).jsonObject) }
    private fun markers(s: Store) = s.rows("SELECT body FROM learning_events WHERE kind=?",kind).map { LearningEvent.parse(strictJson(it[0]).jsonObject) }
    fun validate(e: LearningEvent) {
        require(e.kind == kind && e.schemaVersion == 1 && e.payload.keys == setOf("version","learning_ids","media_hashes")) { "PRIVACY_MARKER" }
        require(e.payload.string("version") == "b27-1") { "PRIVACY_VERSION" }
        for (key in listOf("learning_ids","media_hashes")) {
            val values = e.payload.getValue(key).jsonArray
            require(values.size <= 200 && values.distinct().size == values.size) { "PRIVACY_LIMIT" }
            values.forEach { value ->
                require(value.jsonPrimitive.isString) { "PRIVACY_VALUE" }
                val v = value.jsonPrimitive.content
                require(if (key == "media_hashes") v.matches(Regex("[a-f0-9]{64}")) else runCatching { UUID.fromString(v).toString() == v }.getOrDefault(false)) { "PRIVACY_ID" }
            }
        }
    }
    private fun blocked(all: List<LearningEvent>, key: String) = all.filter { it.kind == kind }.onEach(::validate)
        .flatMap { it.payload.getValue(key).jsonArray.map { v -> v.jsonPrimitive.content } }.toSet()
    internal fun checkLearning(s: Store, e: LearningEvent) {
        require(e.id !in blocked(markers(s),"learning_ids")) { "PRIVACY_OLD_COPY" }
    }
    internal fun checkSnapshot(local: List<LearningEvent>, incoming: List<LearningEvent>) {
        val localIds=blocked(local,"learning_ids"); val incomingIds=blocked(incoming,"learning_ids")
        require(incoming.none { it.id in localIds } && local.none { it.id in incomingIds }) { "PRIVACY_OLD_COPY" }
    }
    internal fun checkMedia(s: Store, hashes: Set<String>) {
        require(hashes.intersect(blocked(markers(s),"media_hashes")).isEmpty()) { "PRIVACY_OLD_MEDIA" }
    }
    internal fun checkIncomingMedia(incoming: List<LearningEvent>, hashes: Set<String>) {
        require(hashes.intersect(blocked(incoming,"media_hashes")).isEmpty()) { "PRIVACY_OLD_MEDIA" }
    }
    private fun marker(s: Store, ids: List<String>, hashes: List<String>, id: String = uuid()): LearningEvent {
        val now = Instant.now().toString()
        return LearningEvent(id,id,s.scalar("SELECT device FROM sync_identity"),(events(s).maxOfOrNull { it.logicalTime } ?: 0)+1,now,now,kind,
            obj("version" to str("b27-1"),"learning_ids" to JsonArray(ids.map(::str)),"media_hashes" to JsonArray(hashes.map(::str))))
    }
    private fun safeFile(s: Store, name: String): File {
        require(name.matches(Regex("pre_migration_[a-f0-9-]{36}\\.sqlite(?:-wal|-shm|-journal)?|media/[a-f0-9]{64}\\.wav|ephemeral/[A-Za-z0-9_.-]+"))) { "PRIVACY_PATH" }
        val root = s.directory.canonicalFile
        val f = File(root,name)
        // File canonical checks work on API 23–25 too; reject redirected children/parents.
        require(f.canonicalFile == f.absoluteFile && f.parentFile.canonicalFile == f.parentFile.absoluteFile) { "PRIVACY_PATH" }
        return f
    }
    private fun prepare(s: Store, id: String, media: List<String>, ephemeral: Boolean) {
        recover(s)
        val files = s.directory.listFiles().orEmpty().filter { it.name.matches(Regex("pre_migration_[a-f0-9-]{36}\\.sqlite(?:-wal|-shm|-journal)?")) }.map { it.name } +
            media.map { "media/$it.wav" } + if (ephemeral) File(s.directory,"ephemeral").listFiles().orEmpty().map { "ephemeral/${it.name}" } else emptyList()
        files.forEach { safeFile(s,it) }
        val data = obj("id" to str(id),"files" to JsonArray(files.map(::str))).toString().toByteArray(Charsets.UTF_8)
        val temp = File(s.directory,"$journal.tmp")
        FileOutputStream(temp).use { it.write(data); it.fd.sync() }
        check(temp.renameTo(File(s.directory,journal))) { "PRIVACY_PREPARE" }
    }
    /** Replay after committed SQL; before commit no file is removed. Failure keeps the journal. */
    internal fun recover(s: Store) {
        val file = File(s.directory,journal)
        if (!file.exists()) { File(s.directory,"$journal.tmp").delete(); return }
        require(file.length() <= 1024*1024) { "PRIVACY_JOURNAL" }
        val plan = strictJson(file.readText(Charsets.UTF_8)).jsonObject
        require(plan.keys == setOf("id","files")) { "PRIVACY_JOURNAL" }
        val id = plan.string("id")
        require(UUID.fromString(id).toString() == id) { "PRIVACY_JOURNAL" }
        val committed = s.rows("SELECT id FROM learning_events WHERE id=? AND kind=?",id,kind).isNotEmpty()
        if (committed) {
            plan.getValue("files").jsonArray.map { safeFile(s,it.jsonPrimitive.content) }.forEach { f ->
                check(!f.exists() || (f.isFile && f.delete())) { "PRIVACY_FILE_PENDING" }
            }
            s.compactPrivateData()
        }
        check(file.delete()) { "PRIVACY_JOURNAL_PENDING" }
        File(s.directory,"$journal.tmp").delete()
    }
    /** Whole active profile, or one card and its B15 derivatives. Curriculum/authority are untouched. */
    fun erase(s: Store, cardId: String? = null, checkpoint: (Int) -> Unit = {}) = synchronized(s) {
        val all = events(s)
        val cards = s.rows("SELECT ${ProductBackup.CARD_COLUMNS} FROM vocabulary_cards").filter { cardId == null || it[0] == cardId }
        require(cardId == null || cards.size == 1) { "PRIVACY_CARD_MISSING" }
        val ids = cards.map { it[0] }.toSet()
        val removed = all.filter { e -> e.kind !in setOf(kind,VocabularyDeletion.kind) && (cardId == null ||
            (e.kind in setOf("review_recorded","fsrs_policy_changed") && (e.payload["card_id"] as? JsonPrimitive)?.content in ids)) }
        val hashes = if (cardId == null) s.rows("SELECT hash FROM media").map { it[0] } else emptyList()
        val operation = marker(s,emptyList(),emptyList())
        prepare(s,operation.id,hashes,cardId == null)
        try {
            s.transaction {
                checkpoint(0)
                // Explicit privacy maintenance is the only code allowed to bypass append-only guards.
                s.exec("DROP TRIGGER learning_events_no_delete")
                s.exec("DROP TRIGGER sync_no_delete")
                removed.forEach { s.exec("DELETE FROM learning_events WHERE id=?",it.id) }
                cards.forEach { r ->
                    s.exec("DELETE FROM vocabulary_cards WHERE id=?",r[0])
                    val at = Instant.now().toString()
                    val deletion = LearningEvent(uuid(),r[0],s.scalar("SELECT device FROM sync_identity"),operation.logicalTime,at,at,VocabularyDeletion.kind,
                        obj("version" to str("b26-1"),"card_id" to str(r[0]),"identity" to str(VocabularyDeletion.identity(r))))
                    SyncJournal.insertLearning(s,deletion)
                }
                if (cardId == null) {
                    // Existing technical tombstones/digests preserve v1 compatibility without retaining text.
                    s.attempts().forEach { s.applyEvent(Event(uuid(),it[0],"delete","",Instant.now().toString())) }
                    s.exec("DELETE FROM events WHERE kind='attempt'")
                    s.exec("DELETE FROM media")
                }
                SyncJournal.insertLearning(s,operation)
                val chunks = maxOf(removed.size,hashes.size)
                for (offset in 0 until chunks step 200) SyncJournal.insertLearning(s,marker(s,
                    removed.map { it.id }.drop(offset).take(200),hashes.drop(offset).take(200)))
                // Old immutable sync bodies contain personal text. Revoke local peers and retire this origin.
                s.exec("DELETE FROM sync_cursors"); s.exec("DELETE FROM sync_peers")
                s.exec("DELETE FROM sync_card_winners"); s.exec("DELETE FROM sync_operations")
                s.exec("UPDATE sync_identity SET device=?,sequence=0,clock=0",uuid())
                s.exec("CREATE TRIGGER learning_events_no_delete BEFORE DELETE ON learning_events BEGIN SELECT RAISE(ABORT,'append_only'); END")
                s.exec("CREATE TRIGGER sync_no_delete BEFORE DELETE ON sync_operations BEGIN SELECT RAISE(ABORT,'append_only'); END")
                SyncJournal.projectLearning(s)
                checkpoint(1); s.checkIntegrity()
            }
        } catch (e: Throwable) { recover(s); throw e }
        if(cardId == null) s.privacyEpoch++ // Invalidate queued writes from disposed lesson/assessment screens.
        checkpoint(2) // Simulated interruption after commit: startup must finish the cleanup.
        recover(s)
    }
    /** Existing technical deletion already redacts originals; compact it and internal migration copies. */
    fun cleanTechnicalDeletion(s: Store) = synchronized(s) {
        val operation = marker(s,emptyList(),emptyList())
        prepare(s,operation.id,emptyList(),false)
        s.transaction {
            s.exec("DELETE FROM events WHERE kind='attempt' AND entity IN (SELECT entity FROM tombstones)")
            SyncJournal.insertLearning(s,operation); SyncJournal.projectLearning(s)
        }
        recover(s)
    }
}
