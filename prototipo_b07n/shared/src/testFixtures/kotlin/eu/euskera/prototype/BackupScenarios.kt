package eu.euskera.prototype

import eu.euskera.prototype.content.EventStamp
import java.io.File
import java.time.Instant
import java.util.zip.*
import kotlinx.serialization.json.*

/** Original synthetic data only. Runs unchanged in JVM and Android instrumentation. */
object BackupScenarios {
    val names=listOf("roundtrip","double-import","v1","corrupt","future","references","media",
        "rollback-files","card-conflict","event-conflict","identity-conflict","history-conflict","limits","publication","recovery","rollback-sql")
    private const val time="2026-03-28T10:00:00Z"
    private fun seed(store: Store) {
        store.save("Texto técnico propio e\u0301")
        val card=VocabularyCard(uuid(),"test.b16","1.0.0","a".repeat(64),"test.unit","1.0.0","input","word",
            "forma-test",null,"sense","Significado sintético",null,"Contexto sintético","Frase e\u0301","Nota ñ")
        val v=SqliteVocabularyRepository(store); v.add(card)
        val p=SqliteProgressRepository(store)
        p.append(LearningEvent(uuid(),uuid(),uuid(),0,time,time,"attempt_recorded",obj(
            "exercise_id" to str("test.exercise"),"exercise_version" to str("1.0.0"),
            "response_original" to str("  e\u0301 ñ  "),"response_origin" to str("user"),
            "outcome" to str("needs_review"),"evaluation_origin" to str("unknown"),"evaluation_ref" to JsonNull)))
        p.append(LearningEvent(uuid(),uuid(),uuid(),1,time,time,"lesson_step_completed",obj(
            "body_version" to str("1.0.0"),"lesson_context" to obj("package_id" to str("test.b16")),"attempt_id" to JsonNull)))
        val review=CardReviewService(v,p)
        fun stamp(n: Long)=EventStamp(uuid(),uuid(),uuid(),n,time,time)
        review.rate(card.id,3,stamp(2))
        review.policy(card.id,"postpone",Instant.parse("2026-04-15T00:00:00Z"),stamp(3))
        review.policy(card.id,"pause",null,stamp(4))
        val bytes=Wav.tone(5); val hash=sha(bytes)
        File(store.media,"$hash.wav").writeBytes(bytes)
        store.exec("INSERT INTO media VALUES(?,?)",hash,bytes.size.toString())
        File(store.directory,"ephemeral").mkdirs()
        File(store.directory,"ephemeral/private.wav").writeText("PRIVATE_SENTINEL")
        File(store.directory,"content-catalog").mkdirs()
        File(store.directory,"content-catalog/unauthorized.txt").writeText("CURRICULUM_SENTINEL")
    }
    private fun state(store: Store): String = canonicalJson(obj(
        "technical" to store.snapshot(),"learning" to JsonArray(SqliteProgressRepository(store).events().map { it.json() }),
        "projection" to ProductBackup.projection(SqliteProgressRepository(store).events()),
        "cards" to JsonArray(store.rows("SELECT ${ProductBackup.CARD_COLUMNS} FROM vocabulary_cards ORDER BY id").map { JsonArray(it.map(::str)) }),
        "media" to JsonArray(store.rows("SELECT hash,bytes FROM media ORDER BY hash").map { JsonArray(it.map(::str)) })))
    private fun mediaFiles(store: Store) = store.media.listFiles()!!.associate { it.name to sha(it.readBytes()) }
    private fun failure(action: () -> Unit) { check(runCatching(action).isFailure) { "Expected rejection" } }
    private fun mutate(source: File, target: File, change: (MutableMap<String,ByteArray>) -> Unit): File {
        val files=ZipFile(source).use { z -> z.entries().toList().associate { it.name to z.getInputStream(it).readBytes() }.toMutableMap() }
        change(files)
        val manifest=strictJson(files.getValue("manifest.json").toString(Charsets.UTF_8)).jsonObject
        files["manifest.json"]=JsonObject(manifest + ("files" to JsonArray(files.filterKeys { it!="manifest.json" }.map { (name,bytes) ->
            obj("path" to str(name),"bytes" to JsonPrimitive(bytes.size),"sha256" to str(sha(bytes))) }))).toString().toByteArray()
        ZipOutputStream(target.outputStream()).use { z -> files.forEach { (name,bytes) ->
            val e=ZipEntry(name).apply { method=ZipEntry.STORED; size=bytes.size.toLong(); compressedSize=size; crc=CRC32().apply { update(bytes) }.value }
            z.putNextEntry(e); z.write(bytes); z.closeEntry()
        } }
        return target
    }
    fun run(name: String, root: File) {
        require(name in names); check(root.mkdirs())
        Store(File(root,"source")).use { source ->
            seed(source)
            val backup=File(root,"product.zip"); ProductBackup.export(source,backup)
            val preview=Backup.preview(backup); check(preview.product!=null)
            val expected=state(source)
            Store(File(root,"destination")).use { dest ->
                fun unchanged(action: () -> Unit) {
                    val before=state(dest); val files=mediaFiles(dest)
                    failure(action); check(state(dest)==before); check(mediaFiles(dest)==files); dest.checkIntegrity()
                }
                fun bad(change: (MutableMap<String,ByteArray>) -> Unit) {
                    val f=mutate(backup,File(root,"bad-${uuid()}.zip"),change)
                    unchanged { Backup.restore(dest,Backup.preview(f)) }
                }
                when(name) {
                    "roundtrip" -> {
                        Backup.restore(dest,preview); check(state(dest)==expected)
                        check(mediaFiles(dest)==mediaFiles(source))
                        ZipFile(backup).use { z -> check(z.entries().toList().none { it.name.contains("ephemeral") || it.name.contains("catalog") }) }
                        check(!backup.readBytes().toString(Charsets.UTF_8).contains("PRIVATE_SENTINEL"))
                        check(!File(dest.directory,"content-catalog").exists())
                    }
                    "double-import" -> {
                        Backup.restore(dest,preview); val before=state(dest); val changes=dest.scalar("SELECT total_changes()")
                        Backup.restore(dest,Backup.preview(backup)); check(state(dest)==before)
                        check(dest.scalar("SELECT total_changes()")==changes) { "Second import wrote data" }
                    }
                    "v1" -> {
                        Backup.restore(dest,preview)
                        val old=File(root,"technical.zip")
                        Store(File(root,"old")).use { v1 -> v1.save("Solo v1"); Backup.export(v1,old,true) }
                        val beforeLearning=SqliteProgressRepository(dest).events(); val beforeCards=SqliteVocabularyRepository(dest).cards()
                        val v1=Backup.preview(old); check(v1.product==null && v1.description.contains("subconjunto"))
                        Backup.restore(dest,v1); Backup.restore(dest,v1)
                        check(SqliteProgressRepository(dest).events()==beforeLearning && SqliteVocabularyRepository(dest).cards()==beforeCards)
                        check(dest.attempts().size==2)
                        Store(File(root,"v1-empty")).use { empty -> Backup.restore(empty,v1)
                            check(SqliteProgressRepository(empty).events().isEmpty() && SqliteVocabularyRepository(empty).cards().isEmpty()) }
                    }
                    "corrupt" -> {
                        val broken=File(root,"truncated.zip").apply { writeBytes(backup.readBytes().take(100).toByteArray()) }
                        unchanged { Backup.restore(dest,Backup.preview(broken)) }
                        bad { it["learning.jsonl"]=it.getValue("learning.jsonl").toString(Charsets.UTF_8).replace("  e\\u0301", "tampered").toByteArray().let { bytes ->
                            if(bytes.contentEquals(it.getValue("learning.jsonl"))) "{}".toByteArray() else bytes } }
                        bad { it["review.json"]="{}".toByteArray() }
                    }
                    "future" -> bad { f ->
                        val m=strictJson(f.getValue("manifest.json").toString(Charsets.UTF_8)).jsonObject
                        f["manifest.json"]=JsonObject(m+("format_version" to JsonPrimitive(99))).toString().toByteArray()
                    }
                    "references" -> { bad { it["cards.jsonl"]=byteArrayOf() }; bad { it["../escape.txt"]=byteArrayOf(1) }
                        bad { it["media.json"]="[]".toByteArray() } }
                    "media" -> {
                        bad { it.remove(it.keys.first { key -> key.startsWith("media/") }) }
                        bad { val key=it.keys.first { key -> key.startsWith("media/") }; it[key]=byteArrayOf(1,2) }
                        File(source.media,preview.media.keys.single()+".wav").delete()
                        failure { ProductBackup.export(source,File(root,"incomplete.zip")) }
                        check(!File(root,"incomplete.zip").exists())
                    }
                    "rollback-files" -> {
                        dest.save("Datos anteriores intactos")
                        val hash=preview.media.keys.single()
                        // Failure AFTER file publication, before COMMIT: rolls back both SQLite and the file.
                        unchanged { Backup.restore(dest,preview) { File(dest.media,"$hash.wav").exists() } }
                        Backup.restore(dest,preview); check(mediaFiles(dest)==mediaFiles(source))
                    }
                    "rollback-sql" -> {
                        dest.save("Perfil anterior")
                        dest.exec("CREATE TRIGGER b16_failure BEFORE UPDATE ON learning_state BEGIN SELECT RAISE(ABORT,'test_failure'); END")
                        unchanged { Backup.restore(dest,preview) }
                        dest.exec("DROP TRIGGER b16_failure")
                        Backup.restore(dest,preview)
                    }
                    "recovery" -> {
                        val folder=File(root,"interrupted")
                        val hash=preview.media.keys.single()
                        val bytes=preview.media.getValue(hash)
                        Store(folder).use { interrupted ->
                            interrupted.save("Datos previos")
                            BackupMediaJournal.begin(interrupted,listOf(hash))
                            File(interrupted.media,"$hash.wav").writeBytes(bytes)
                            // Simulated post-publication/pre-COMMIT persistent artifacts, not a physical power cut.
                        }
                        Store(folder).use { recovered ->
                            check(recovered.attempts().single()[1]=="Datos previos" && mediaFiles(recovered).isEmpty())
                            Backup.restore(recovered,preview)
                            BackupMediaJournal.begin(recovered,listOf(hash)) // Simulated post-COMMIT/pre-cleanup.
                        }
                        Store(folder).use { committed ->
                            check(mediaFiles(committed)==mediaFiles(source))
                            check(committed.directory.listFiles()!!.none { it.name.startsWith(".b16-") })
                        }
                    }
                    "card-conflict" -> {
                        Backup.restore(dest,preview)
                        SqliteVocabularyRepository(dest).edit(preview.product.cards.single()[0],"edición local","no sobrescribir")
                        check(ProductBackup.incompatibility(dest,preview)!=null)
                        unchanged { Backup.restore(dest,preview) }
                    }
                    "event-conflict" -> {
                        val e=preview.product.learning.first()
                        SqliteProgressRepository(dest).append(e.copy(payload=obj("different" to str("private"))))
                        unchanged { Backup.restore(dest,preview) }
                    }
                    "identity-conflict" -> {
                        Backup.restore(dest,preview)
                        dest.exec("UPDATE vocabulary_cards SET id=?",uuid())
                        unchanged { Backup.restore(dest,preview) }
                    }
                    "history-conflict" -> {
                        Backup.restore(dest,preview)
                        val review=CardReviewService(SqliteVocabularyRepository(dest),SqliteProgressRepository(dest))
                        review.policy(preview.product.cards.single()[0],"resume",null,EventStamp(uuid(),uuid(),uuid(),99,time,time))
                        unchanged { Backup.restore(dest,preview) }
                    }
                    "limits" -> {
                        bad { it["cards.jsonl"]=ByteArray(Backup.FILE_LIMIT+1) }
                        bad { it["events.jsonl"]=ByteArray(Backup.FILE_LIMIT+1) }
                    }
                    "publication" -> {
                        val original=backup.readBytes()
                        failure { ProductBackup.export(source,backup) }; check(backup.readBytes().contentEquals(original))
                        Backup.restore(dest,preview)
                        val hash=preview.media.keys.single(); File(dest.media,"$hash.wav").writeText("conflicting bytes")
                        unchanged { Backup.restore(dest,preview) }
                    }
                }
            }
            if(name=="roundtrip" || name=="double-import") Store(File(root,"destination")).use { reopened ->
                check(state(reopened)==expected); check(mediaFiles(reopened)==mediaFiles(source))
                check(SqliteProgressRepository(reopened).events().any { it.kind=="lesson_step_completed" })
            }
        }
    }
}
