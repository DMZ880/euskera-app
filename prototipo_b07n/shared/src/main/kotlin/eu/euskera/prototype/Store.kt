package eu.euskera.prototype

import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.serialization.json.*
import java.io.File
import java.text.Normalizer
import java.time.Instant
import java.util.UUID
import java.security.MessageDigest

fun nfc(s: String): String = Normalizer.normalize(s, Normalizer.Form.NFC)
fun sha(bytes: ByteArray): String = MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
fun uuid(): String = UUID.randomUUID().toString()
fun obj(vararg pairs: Pair<String, JsonElement>) = JsonObject(linkedMapOf(*pairs))
fun str(s: String) = JsonPrimitive(s)
fun JsonObject.string(key: String) = getValue(key).jsonPrimitive.also { require(it.isString) { "Texto requerido: $key" } }.content
fun JsonObject.number(key: String) = getValue(key).jsonPrimitive.also { require(!it.isString) }.int
const val PROFILE = "00000000-0000-4000-8000-000000000001"
const val EXERCISE = "fixture-eu-v1"

data class Event(val id: String, val entity: String, val kind: String, val original: String, val at: String, val exercise: String = EXERCISE) {
    fun json() = obj("id" to str(id), "entity" to str(entity), "kind" to str(kind), "original" to str(original), "at" to str(at), "exercise" to str(exercise))
    companion object {
        fun parse(j: JsonObject): Event {
            require(j.keys == setOf("id", "entity", "kind", "original", "at", "exercise"))
            return Event(j.string("id"), j.string("entity"), j.string("kind"), j.string("original"), j.string("at"), j.string("exercise")).also { it.validate() }
        }
    }
    fun validate() {
        require(UUID.fromString(id).toString() == id && UUID.fromString(entity).toString() == entity)
        require(kind in setOf("attempt", "delete"))
        require(original.length <= 4096 && '\u0000' !in original)
        require(exercise == EXERCISE) { "Referencia de ejercicio desconocida" }
        require(kind != "delete" || original.isEmpty())
        Instant.parse(at)
    }
}

class Store(val directory: File, migrationCheckpoint: (Int) -> Unit = {}) : AutoCloseable {
    @Volatile internal var privacyEpoch = 0L
    private val connection: SQLiteConnection
    val media = File(directory, "media")
    init {
        directory.mkdirs(); media.mkdirs()
        connection = BundledSQLiteDriver().open(File(directory, "euskera.sqlite").absolutePath)
        try {
            exec("PRAGMA foreign_keys=ON"); exec("PRAGMA busy_timeout=5000"); exec("PRAGMA synchronous=FULL")
            exec("PRAGMA secure_delete=ON")
            val version = scalar("PRAGMA user_version").toInt()
            require(version in 0..4) { "Versión de esquema futura: $version; no se escribe" }
            // Configure durability before any schema commit; a WAL setup failure cannot
            // report initialization failure after having already upgraded the schema.
            exec("PRAGMA journal_mode=WAL")
            if (version < 4) {
                if (scalar("SELECT count(*) FROM sqlite_master WHERE type='table'") != "0") {
                    backupDatabase(File(directory, "pre_migration_${uuid()}.sqlite"))
                }
                // All pending steps and their version markers commit together.
                transaction {
                    if (version == 0) migrateV1()
                    migrationCheckpoint(0)
                    if (version < 2) ProgressMigrationV2.apply(this)
                    migrationCheckpoint(1)
                    if (version < 3) VocabularyMigrationV3.apply(this)
                    migrationCheckpoint(3)
                    SyncMigrationV4.apply(this)
                    migrationCheckpoint(4)
                    checkIntegrity()
                    exec("PRAGMA user_version=4")
                    migrationCheckpoint(2)
                }
            }
            PrivacyData.recover(this)
            BackupMediaJournal.recover(this)
        } catch (t: Throwable) {
            connection.close()
            throw t
        }
        // A crash cannot retain a recording: only explicit future save may persist it.
        File(directory, "ephemeral").listFiles()?.forEach { it.delete() }
    }
    /** Random installation identity, persisted independently of path, hardware and B16 copies. */
    fun deviceId(): String = transaction { scalar("SELECT device FROM sync_identity") }
    private fun migrateV1() {
        val old = scalar("SELECT count(*) FROM sqlite_master WHERE type='table' AND name='legacy_attempts'") == "1"
        exec("CREATE TABLE profiles(id TEXT PRIMARY KEY, epoch INTEGER NOT NULL CHECK(epoch=1))")
        exec("INSERT INTO profiles VALUES('$PROFILE',1)")
        exec("CREATE TABLE exercises(id TEXT PRIMARY KEY, prompt TEXT NOT NULL)")
        exec("INSERT INTO exercises VALUES('$EXERCISE','Texto propio para comprobar Unicode; sin evaluación lingüística')")
        exec("CREATE TABLE events(profile_id TEXT NOT NULL REFERENCES profiles(id), id TEXT NOT NULL, entity TEXT NOT NULL, kind TEXT NOT NULL CHECK(kind IN ('attempt','delete')), original TEXT NOT NULL, at TEXT NOT NULL, exercise TEXT NOT NULL REFERENCES exercises(id), digest TEXT NOT NULL, PRIMARY KEY(profile_id,id))")
        exec("CREATE TABLE attempts(profile_id TEXT NOT NULL, id TEXT NOT NULL, event_id TEXT NOT NULL, original TEXT NOT NULL, normalized TEXT NOT NULL, outcome TEXT NOT NULL CHECK(outcome='needs_review'), PRIMARY KEY(profile_id,id), FOREIGN KEY(profile_id,event_id) REFERENCES events(profile_id,id))")
        exec("CREATE TABLE feedback(profile_id TEXT NOT NULL, attempt_id TEXT NOT NULL, origin TEXT NOT NULL CHECK(origin='fixture'), review_state TEXT NOT NULL CHECK(review_state='needs_review'), PRIMARY KEY(profile_id,attempt_id), FOREIGN KEY(profile_id,attempt_id) REFERENCES attempts(profile_id,id) ON DELETE CASCADE)")
        exec("CREATE TABLE tombstones(profile_id TEXT NOT NULL REFERENCES profiles(id), entity TEXT NOT NULL, PRIMARY KEY(profile_id,entity))")
        exec("CREATE TABLE media(hash TEXT PRIMARY KEY, bytes INTEGER NOT NULL)")
        if (old) {
            val legacy = rows("SELECT id,original FROM legacy_attempts")
            legacy.forEach { r -> applyEvent(Event(r[0],r[0],"attempt",r[1],"2026-12-02T00:00:00Z")) }
            exec("DROP TABLE legacy_attempts")
        }
        exec("PRAGMA user_version=1")
    }
    /** Consistent SQLite snapshot, including WAL; target must be a new local file.
     * Contains private text, without encryption. Never copy a live DB with File.copyTo.
     */
    @Synchronized fun backupDatabase(target: File) {
        require(!target.exists()) { "La copia debe usar un archivo nuevo" }
        try {
            connection.prepare("VACUUM INTO ?").use { it.bindText(1, target.absolutePath); it.step() }
            BundledSQLiteDriver().open(target.absolutePath).use { c ->
                c.prepare("PRAGMA integrity_check").use { s -> check(s.step() && s.getText(0) == "ok") }
                c.prepare("PRAGMA foreign_key_check").use { s -> check(!s.step()) }
            }
        } catch (t: Throwable) { target.delete(); throw t }
    }
    fun exec(sql: String, vararg args: String?) { connection.prepare(sql).use { s -> args.forEachIndexed { i,v -> if (v == null) s.bindNull(i+1) else s.bindText(i+1,v) }; s.step() } }
    fun rows(sql: String, vararg args: String): List<List<String>> = connection.prepare(sql).use { s ->
        args.forEachIndexed { i,v -> s.bindText(i+1,v) }
        buildList { while(s.step()) add((0 until s.getColumnCount()).map { s.getText(it) }) }
    }
    fun scalar(sql: String) = rows(sql).first().first()
    /** Outside transactions. A busy reader prevents a claim of completed cleanup. */
    @Synchronized internal fun compactPrivateData() {
        check(rows("PRAGMA wal_checkpoint(TRUNCATE)").single()[0] == "0") { "PRIVACY_CHECKPOINT_BUSY" }
        exec("VACUUM")
        check(rows("PRAGMA wal_checkpoint(TRUNCATE)").single()[0] == "0") { "PRIVACY_CHECKPOINT_BUSY" }
        checkIntegrity()
    }
    @Synchronized fun <T> transaction(block: () -> T): T {
        exec("BEGIN IMMEDIATE")
        try { val value = block(); exec("COMMIT"); return value }
        catch(t: Throwable) { exec("ROLLBACK"); throw t }
    }
    @Synchronized fun save(text: String): Event {
        val e = Event(uuid(),uuid(),"attempt",text,Instant.now().toString())
        transaction { applyEvent(e) }; return e
    }
    @Synchronized fun delete(entity: String) { transaction { applyEvent(Event(uuid(),entity,"delete","",Instant.now().toString())) } }
    fun applyEvent(e: Event, checkpoint: (Int) -> Unit = {}) {
        e.validate()
        val digest = sha(e.json().toString().toByteArray(Charsets.UTF_8))
        val existing = rows("SELECT digest FROM events WHERE profile_id=? AND id=?",PROFILE,e.id)
        if (existing.isNotEmpty()) { require(existing[0][0] == digest) { "Conflicto: UUID con contenido diferente" }; return }
        checkpoint(0)
        val deleted = rows("SELECT entity FROM tombstones WHERE profile_id=? AND entity=?",PROFILE,e.entity).isNotEmpty()
        exec("INSERT INTO events VALUES(?,?,?,?,?,?,?,?)",PROFILE,e.id,e.entity,e.kind,if(deleted) "" else e.original,e.at,e.exercise,digest)
        checkpoint(1)
        if (e.kind == "delete") {
            exec("INSERT OR IGNORE INTO tombstones VALUES(?,?)",PROFILE,e.entity)
            exec("DELETE FROM attempts WHERE profile_id=? AND id=?",PROFILE,e.entity)
            exec("UPDATE events SET original='' WHERE profile_id=? AND entity=?",PROFILE,e.entity)
        } else if(!deleted) {
            exec("INSERT INTO attempts VALUES(?,?,?,?,?,'needs_review')",PROFILE,e.entity,e.id,e.original,nfc(e.original))
            checkpoint(2)
            exec("INSERT INTO feedback VALUES(?,?,'fixture','needs_review')",PROFILE,e.entity)
        }
        checkpoint(3)
        checkIntegrity()
        checkpoint(4)
    }
    @Synchronized fun attempts() = rows("SELECT id,original,normalized FROM attempts ORDER BY rowid")
    fun checkIntegrity() {
        check(scalar("PRAGMA integrity_check") == "ok")
        check(rows("PRAGMA foreign_key_check").isEmpty())
        check(scalar("SELECT count(*) FROM attempts a LEFT JOIN feedback f ON a.profile_id=f.profile_id AND a.id=f.attempt_id WHERE f.attempt_id IS NULL") == "0")
        check(scalar("SELECT count(*) FROM attempts a JOIN tombstones t ON a.profile_id=t.profile_id AND a.id=t.entity") == "0")
        attempts().forEach { check(nfc(it[1]) == it[2]) }
    }
    fun events(): List<Event> = rows("SELECT id,entity,kind,original,at,exercise FROM events ORDER BY id").map { Event(it[0],it[1],it[2],it[3],it[4],it[5]) }
    fun snapshot() = obj("attempts" to JsonArray(attempts().sortedBy { it[0] }.map { JsonArray(it.map(::str)) }), "tombstones" to JsonArray(rows("SELECT entity FROM tombstones ORDER BY entity").map { str(it[0]) }))
    @Synchronized override fun close() { connection.close() }
}
