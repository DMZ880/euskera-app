package eu.euskera.prototype

import kotlin.test.*
import org.junit.Test
import java.io.File
import java.nio.file.Files
import java.util.UUID
import java.util.zip.*
import java.time.Instant
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.serialization.json.*

class CoreTests {
    private val root=Files.createTempDirectory("euskera-b07n-test-").toFile()
    private fun store(name: String)=Store(File(root,name))
    private fun event(i: Int,text: String="Kaixo ñ $i")=Event(UUID.nameUUIDFromBytes("event$i".toByteArray()).toString(),UUID.nameUUIDFromBytes("entity$i".toByteArray()).toString(),"attempt",text,"2026-12-02T00:00:00Z")
    private fun evidence(name: String,data: JsonObject) {
        val d=File(System.getProperty("evidence.dir")); d.mkdirs()
        File(d,"$name.json").writeText(obj("test_id" to str(name),"at_utc" to str(Instant.now().toString()),"fixture_version" to str("N-0.1"),"result" to data).toString())
    }
    private fun process(vararg args: String): Pair<Int,String> {
        val out=File(root,"process-${uuid()}.log")
        val p=ProcessBuilder(listOf(File(System.getProperty("java.home"),"bin/java.exe").absolutePath,"-cp",System.getProperty("probe.classpath"),"eu.euskera.prototype.MainKt","--probe")+args).redirectErrorStream(true).redirectOutput(out).start()
        check(p.waitFor(30,java.util.concurrent.TimeUnit.SECONDS)) { p.destroyForcibly(); "Probe timed out" }
        return p.exitValue() to out.readText()
    }
    @Test fun N01_threeIndependentProcessCycles() {
        val dir=File(root,"cycles").absolutePath
        repeat(3) { i ->
            val saved=process(dir,"save","Zikloa $i · ñ · e\u0301"); assertEquals(0,saved.first,saved.second)
            val reopened=process(dir,"snapshot"); assertEquals(0,reopened.first,reopened.second)
            val snapshot=Json.parseToJsonElement(reopened.second.trim()).jsonObject
            assertEquals(i+1,snapshot.getValue("attempts").jsonArray.size)
        }
        evidence("N01-process",obj("status" to str("PASS"),"scope" to str("3 ciclos de procesos JVM sin UI; no sustituye aperturas del ejecutable"),"aperturas" to JsonPrimitive(6)))
    }
    @Test fun N02_eventsDuplicatesInvalidsAndCrashRecovery() {
        var engineVersion=""
        store("events").use { s ->
            engineVersion=s.scalar("SELECT sqlite_version()")
            val expected=(0 until 100).map(::event)
            s.transaction { expected.forEach { s.applyEvent(it) } }
            s.transaction { expected.take(10).forEach { s.applyEvent(it) } }
            assertEquals(100,s.events().size); assertEquals(100,s.attempts().size)
            val before=s.snapshot()
            val invalid=listOf(event(200).copy(exercise="missing"),event(201).copy(id="bad-uuid"),event(202).copy(kind="bad"),event(203).copy(original="a".repeat(4097)),event(204).copy(at="no UTC"))
            invalid.forEach { assertFails { s.transaction { s.applyEvent(it) } }; assertEquals(before,s.snapshot()) }
            assertFails { s.transaction { s.exec("INSERT INTO feedback VALUES(?,?,'fixture','needs_review')",PROFILE,uuid()) } }
            assertFails { s.transaction { s.exec("INSERT INTO events VALUES(?,?,?,?,?,?,?,?)",uuid(),uuid(),uuid(),"attempt","x","2026-12-02T00:00:00Z",EXERCISE,"x") } }
            expected.forEach { e -> assertEquals(e.original,s.attempts().single { it[0]==e.entity }[1]) }
            s.checkIntegrity()
        }
        repeat(5) { point ->
            val dir=File(root,"crash$point")
            store("crash$point").use { it.save("Estado anterior ñ") }
            val before=Store(dir).use { it.snapshot() }
            val p=process(dir.absolutePath,"crash",point.toString()); assertEquals(70+point,p.first,p.second)
            Store(dir).use { s -> s.checkIntegrity(); assertEquals(before,s.snapshot()) }
        }
        evidence("N02",obj("status" to str("PASS"),"sqlite_version" to str(engineVersion),"unique_events" to JsonPrimitive(100),"duplicate_noops" to JsonPrimitive(10),"invalid_rejected" to JsonPrimitive(5),"forced_process_interruptions" to JsonPrimitive(5),"foreign_key_negative_controls" to JsonPrimitive(2)))
    }
    @Test fun N02_migrationV0ToV1PreservesOriginals() {
        val d=File(root,"migration").apply { mkdirs() }
        val original="Nin\u0303o · ñ · euskaraz?"
        val id=uuid()
        BundledSQLiteDriver().open(File(d,"euskera.sqlite").absolutePath).use { c ->
            c.prepare("CREATE TABLE legacy_attempts(id TEXT PRIMARY KEY,original TEXT NOT NULL)").use { it.step() }
            c.prepare("INSERT INTO legacy_attempts VALUES(?,?)").use { it.bindText(1,id); it.bindText(2,original); it.step() }
        }
        Store(d).use { s -> assertEquals(original,s.attempts().single()[1]); assertEquals(nfc(original),s.attempts().single()[2]); s.checkIntegrity() }
        assertEquals(1,d.listFiles()!!.count { it.name.startsWith("pre_migration_") })
        // A failed migration leaves both legacy schema and content intact.
        val bad=File(root,"migrationBad").apply { mkdirs() }
        BundledSQLiteDriver().open(File(bad,"euskera.sqlite").absolutePath).use { c ->
            c.prepare("CREATE TABLE legacy_attempts(id TEXT PRIMARY KEY,original TEXT NOT NULL)").use { it.step() }
            c.prepare("INSERT INTO legacy_attempts VALUES('invalid','jatorrizkoa')").use { it.step() }
        }
        assertFails { Store(bad) }
        BundledSQLiteDriver().open(File(bad,"euskera.sqlite").absolutePath).use { c ->
            c.prepare("PRAGMA user_version").use { assertTrue(it.step()); assertEquals(0L,it.getLong(0)) }
            c.prepare("SELECT original FROM legacy_attempts").use { assertTrue(it.step()); assertEquals("jatorrizkoa",it.getText(0)) }
        }
        evidence("N02-migration",obj("status" to str("PASS"),"scope" to str("fixture v0 propio, copia previa integrity_check y rollback ante UUID inválido")))
    }
    private val strings=listOf("Kaixo","Euskara","ñ","n\u0303","áéíóú","a\u0301e\u0301i\u0301o\u0301u\u0301","Etxea","etxea","Zer moduz?","¡Kaixo!","bi hitz","bi  hitz"," hasiera","amaiera ","lerro\nbat","fitxa\tbat","‘apostrofoa’","\"komatxoak\"","¿Bai?","שלום","e\u0301\u0323","😀 ikurra","","a".repeat(4096))
    @Test fun N03_twentyFourUnicodeStringsRoundTrip() {
        val zip=File(root,"unicode.zip")
        store("unicode").use { source ->
            strings.forEachIndexed { i,t -> source.transaction { source.applyEvent(event(i,t)) } }
            assertEquals(strings,source.attempts().map { it[1] })
            assertEquals(nfc(strings[2]),nfc(strings[3])); assertEquals(nfc(strings[4]),nfc(strings[5]))
            listOf("ñ" to "n","Etxea" to "etxea","bi hitz" to "bi  hitz","a" to "á","bai?" to "bai!","etxea" to "etxeak","bat" to "bi","1" to "１").forEach { assertNotEquals(nfc(it.first),nfc(it.second)) }
            Backup.export(source,zip,false)
            store("unicodeRestored").use { dest -> Backup.restore(dest,Backup.preview(zip)); assertEquals(source.snapshot(),dest.snapshot()); assertEquals(strings.sorted(),dest.attempts().map { it[1] }.sorted()) }
        }
        evidence("N03",obj("status" to str("PASS"),"originals_exact" to JsonPrimitive(24),"distinct_pairs" to JsonPrimitive(8),"equivalence_pairs" to JsonPrimitive(2),"fixture_sha256" to str(sha(JsonArray(strings.map(::str)).toString().toByteArray()))))
    }
    private fun zipRead(f: File): LinkedHashMap<String,ByteArray> = ZipFile(f).use { z -> linkedMapOf<String,ByteArray>().apply { z.entries().toList().forEach { put(it.name,z.getInputStream(it).readBytes()) } } }
    private fun zipWrite(f: File,entries: Map<String,ByteArray>) { ZipOutputStream(f.outputStream()).use { z -> entries.forEach { (name,b) -> z.putNextEntry(ZipEntry(name)); z.write(b); z.closeEntry() } } }
    private fun mutate(source: File,name: String,fixHashes: Boolean=false,change: (LinkedHashMap<String,ByteArray>)->Unit): File {
        val data=zipRead(source); change(data)
        if(fixHashes) {
            val m=strictJson(data.getValue("manifest.json").toString(Charsets.UTF_8)).jsonObject.toMutableMap()
            m["files"]=JsonArray(data.filterKeys { it!="manifest.json" }.map { (k,b) -> obj("path" to str(k),"bytes" to JsonPrimitive(b.size),"sha256" to str(sha(b))) })
            data["manifest.json"]=JsonObject(m).toString().toByteArray()
        }
        return File(root,"$name.zip").also { zipWrite(it,data) }
    }
    @Test fun N05_twelveBackupScenarios() {
        val cases=mutableListOf<JsonElement>()
        fun scenario(id: Int,name: String,run: ()->Unit) { run(); cases.add(obj("case" to str("N05-W%02d".format(id)),"name" to str(name),"status" to str("PASS"))) }
        store("backupSource").use { source ->
            (0 until 100).forEach { source.transaction { source.applyEvent(event(it)) } }
            strings.forEachIndexed { i,t -> source.transaction { source.applyEvent(event(100+i,t)) } }
            val tone=Wav.tone(5); val hash=sha(tone); File(source.media,"$hash.wav").writeBytes(tone); source.exec("INSERT INTO media VALUES(?,?)",hash,tone.size.toString())
            val good=File(root,"good.zip"); Backup.export(source,good,true)
            store("backupDest").use { dest ->
                scenario(1,"Ida y vuelta con medio seleccionado") { Backup.restore(dest,Backup.preview(good)); assertEquals(source.snapshot(),dest.snapshot()); assertContentEquals(tone,File(dest.media,"$hash.wav").readBytes()) }
                scenario(2,"Importar dos veces sin duplicar") { val before=dest.snapshot(); Backup.restore(dest,Backup.preview(good)); assertEquals(before,dest.snapshot()); assertEquals(124,dest.events().size) }
                fun reject(f: File) { val before=dest.snapshot(); assertFails { Backup.restore(dest,Backup.preview(f)) }; assertEquals(before,dest.snapshot()); dest.checkIntegrity() }
                fun version(n: Int)=mutate(good,"v$n") { d -> val m=strictJson(d.getValue("manifest.json").toString(Charsets.UTF_8)).jsonObject.toMutableMap(); m["format_version"]=JsonPrimitive(n); d["manifest.json"]=JsonObject(m).toString().toByteArray() }
                scenario(3,"Formato antiguo no compatible rechazado") { reject(version(0)) }
                scenario(4,"ZIP truncado rechazado") { reject(File(root,"truncated.zip").apply { writeBytes(good.readBytes().dropLast(30).toByteArray()) }) }
                scenario(5,"Hash alterado y claves JSON repetidas rechazados") {
                    reject(mutate(good,"hash") { it["events.jsonl"]="{}".toByteArray() })
                    reject(mutate(good,"jsonDuplicate") { it["manifest.json"]="{\"format_version\":1,\"format_version\":2}".toByteArray() })
                }
                scenario(6,"Rutas hostiles y colisiones rechazadas") {
                    listOf("../escape","/absolute","C:/drive","//server/x","media/x:ads","CON","MEDIA/x.wav","manifest.json/child").forEachIndexed { i,path -> reject(mutate(good,"hostile$i") { it[path]=byteArrayOf(1) }) }
                    val link=good.readBytes(); val b=java.nio.ByteBuffer.wrap(link).order(java.nio.ByteOrder.LITTLE_ENDIAN)
                    val central=(0 until link.size-46).first { b.getInt(it)==0x02014b50 }
                    b.putInt(central+38,0xa1ff0000.toInt())
                    reject(File(root,"symlink.zip").apply { writeBytes(link) })
                }
                scenario(7,"Límites y razón de compresión rechazados") {
                    reject(mutate(good,"large") { it["events.jsonl"]=ByteArray(Backup.FILE_LIMIT+1) })
                    reject(mutate(good,"ratio") { it["events.jsonl"]=ByteArray(100000) })
                }
                scenario(8,"Versión futura y perfil ajeno rechazados") {
                    reject(version(2))
                    reject(mutate(good,"foreign") { d -> val m=strictJson(d.getValue("manifest.json").toString(Charsets.UTF_8)).jsonObject.toMutableMap(); m["profile_id"]=str(uuid()); d["manifest.json"]=JsonObject(m).toString().toByteArray() })
                }
                scenario(9,"Cancelación a mitad mantiene estado anterior") {
                    store("cancelDest").use { c -> c.save("Anterior"); val before=c.snapshot(); var n=0; assertFails { Backup.restore(c,Backup.preview(good)) { ++n>10 } }; assertEquals(before,c.snapshot()); assertEquals(1,c.events().size) }
                }
                scenario(10,"UUID igual con contenido diferente es conflicto") {
                    val altered=mutate(good,"conflict",true) { d ->
                        val lines=d.getValue("events.jsonl").toString(Charsets.UTF_8).lines().toMutableList()
                        val r=strictJson(lines[0]).jsonObject.toMutableMap(); val e=Event.parse(r.getValue("event").jsonObject).copy(original="Cuerpo distinto")
                        r["event"]=e.json(); r["digest"]=str(sha(e.json().toString().toByteArray())); lines[0]=JsonObject(r).toString(); d["events.jsonl"]=lines.joinToString("\n").toByteArray()
                    }; reject(altered)
                }
                scenario(11,"Borrado domina copia antigua y exportación no resucita texto") {
                    val entity=source.attempts().first()[0]; dest.delete(entity); val before=dest.snapshot(); Backup.restore(dest,Backup.preview(good)); assertEquals(before,dest.snapshot())
                    val deleted=File(root,"deleted.zip"); Backup.export(dest,deleted,true)
                    store("deletedRestored").use { r -> Backup.restore(r,Backup.preview(deleted)); Backup.restore(r,Backup.preview(deleted)); assertEquals(dest.snapshot(),r.snapshot()); assertEquals(dest.events().size,r.events().size) }
                }
                scenario(12,"Medios y efímeros excluidos por defecto; sin secretos") {
                    File(source.directory,"ephemeral").mkdirs(); File(source.directory,"ephemeral/private.wav").writeText("PRIVATE_VOICE_SENTINEL")
                    File(source.directory,"secret.token").writeText("SECRET_SENTINEL")
                    val f=File(root,"default.zip"); Backup.export(source,f,false); val entries=zipRead(f)
                    assertFalse(entries.keys.any { it.startsWith("media/") }); assertFalse(entries.values.any { it.toString(Charsets.UTF_8).contains("SENTINEL") })
                }
            }
        }
        evidence("N05",obj("status" to str("PASS"),"scope" to str("12 escenarios del motor Windows; flujos UI y Android se evalúan aparte"),"cases" to JsonArray(cases)))
    }
    @Test fun N04_wavFixturesAndIdleCancellationOnly() {
        val details=listOf(5,30).map { seconds -> val b=Wav.tone(seconds); assertEquals(seconds*1000,Wav.durationMs(b)); obj("seconds" to JsonPrimitive(seconds),"bytes" to JsonPrimitive(b.size),"sha256" to str(sha(b))) }
        val audio=DesktopAudio(); repeat(100) { audio.stop() }; audio.close()
        evidence("N04-fixtures",obj("status" to str("PASS"),"scope" to str("Formato/duración de tono y cancelación en reposo; sin captura ni audibilidad medidas"),"fixtures" to JsonArray(details)))
    }
}
