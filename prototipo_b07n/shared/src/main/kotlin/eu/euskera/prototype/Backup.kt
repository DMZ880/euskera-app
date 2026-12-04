package eu.euskera.prototype

import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream
import kotlinx.serialization.json.*

// Duplicate object keys are rejected before the library parser can discard them.
fun strictJson(text: String): JsonElement {
    var p = 0
    fun ws() { while(p < text.length && text[p].isWhitespace()) p++ }
    fun stringToken(): String {
        val start = p; require(text[p++] == '"')
        while(p < text.length) {
            val c = text[p++]
            if(c == '\\') { require(p < text.length); p++ }
            else if(c == '"') return Json.parseToJsonElement(text.substring(start,p)).jsonPrimitive.content
        }
        error("JSON incompleto")
    }
    fun value(depth: Int) {
        require(depth <= 12); ws(); require(p < text.length)
        when(text[p]) {
            '{' -> {
                p++; ws(); val keys = mutableSetOf<String>()
                if(p < text.length && text[p] == '}') { p++; return }
                while(true) {
                    ws(); require(p < text.length && text[p] == '"'); require(keys.add(stringToken())) { "Clave JSON duplicada" }
                    ws(); require(text[p++] == ':'); value(depth+1); ws()
                    val c=text[p++]; if(c=='}') break; require(c==',')
                }
            }
            '[' -> {
                p++; ws(); if(p < text.length && text[p]==']') { p++; return }
                var count=0
                while(true) { require(++count<=2000); value(depth+1); ws(); val c=text[p++]; if(c==']') break; require(c==',') }
            }
            '"' -> { stringToken() }
            else -> { val start=p; while(p<text.length && text[p] !in charArrayOf(',',']','}') && !text[p].isWhitespace()) p++; require(p>start) }
        }
    }
    value(0); ws(); require(p == text.length)
    return Json.parseToJsonElement(text)
}
private fun utf8(bytes: ByteArray): String = Charsets.UTF_8.newDecoder().decode(java.nio.ByteBuffer.wrap(bytes)).toString()
data class BackupPreview(val sourceHash: String, val events: List<JsonObject>, val media: Map<String,ByteArray>, val tombstones: Set<String>) {
    val description get() = "${events.size} eventos, ${tombstones.size} borrados y ${media.size} medios. Copia propia sin firma; no autentica al remitente. El historial de texto se incluye."
}
object Backup {
    const val TOTAL_LIMIT = 16 * 1024 * 1024
    const val FILE_LIMIT = 4 * 1024 * 1024
    const val EVENT_LIMIT = 1000
    fun export(store: Store, target: File, includeMedia: Boolean) {
        val files = linkedMapOf<String,ByteArray>()
        store.transaction {
            require(store.scalar("SELECT count(*) FROM learning_events") == "0") {
                "El ZIP técnico v1 no admite eventos B10. Usa Store.backupDatabase para una copia SQLite completa; formato portátil pendiente de B16."
            }
            require(store.scalar("SELECT count(*) FROM vocabulary_cards") == "0") {
                "El ZIP técnico v1 omitiría tarjetas B14. Usa Store.backupDatabase; exportación portátil pendiente de B16."
            }
            val rows = store.rows("SELECT id,entity,kind,original,at,exercise,digest FROM events ORDER BY id")
            val deleted = store.rows("SELECT entity FROM tombstones").map { it[0] }.toSet()
            files["events.jsonl"] = rows.joinToString("\n") { r ->
                val e=Event(r[0],r[1],r[2],r[3],r[4],r[5])
                obj("event" to e.json(),"digest" to str(r[6]),"redacted" to JsonPrimitive(e.kind=="attempt" && e.entity in deleted)).toString()
            }.toByteArray(Charsets.UTF_8)
            files["preferences.json"] = "{\"locale\":\"es\",\"timezone\":\"Europe/Madrid\"}".toByteArray()
            files["content.json"] = "{\"fixture\":\"fixture-eu-v1\",\"origin\":\"propio-tecnico\"}".toByteArray()
            if(includeMedia) store.rows("SELECT hash,bytes FROM media").forEach { r ->
                val bytes=File(store.media,r[0]+".wav").readBytes(); check(sha(bytes)==r[0] && bytes.size==r[1].toInt())
                files["media/${r[0]}.wav"] = bytes
            }
        }
        require(files.getValue("events.jsonl").size <= FILE_LIMIT)
        require(files.values.sumOf { it.size.toLong() } <= TOTAL_LIMIT)
        val manifest = obj("format_version" to JsonPrimitive(1),"schema_version" to JsonPrimitive(1),"profile_id" to str(PROFILE),"profile_epoch" to JsonPrimitive(1),"export_id" to str(uuid()),"created_at" to str(java.time.Instant.now().toString()),"files" to JsonArray(files.map { (path,bytes) -> obj("path" to str(path),"bytes" to JsonPrimitive(bytes.size),"sha256" to str(sha(bytes))) }))
        val temp = File(target.parentFile,target.name+".${uuid()}.tmp")
        try {
            ZipOutputStream(temp.outputStream()).use { z ->
                // STORED prevents our own long/repetitive Unicode fixtures exceeding ratio 100.
                (files + ("manifest.json" to manifest.toString().toByteArray(Charsets.UTF_8))).forEach { (name,bytes) ->
                    val e=ZipEntry(name); e.method=ZipEntry.STORED; e.size=bytes.size.toLong(); e.compressedSize=e.size; e.crc=java.util.zip.CRC32().apply { update(bytes) }.value
                    z.putNextEntry(e); z.write(bytes); z.closeEntry()
                }
            }
            preview(temp)
            java.nio.file.Files.move(temp.toPath(),target.toPath(),java.nio.file.StandardCopyOption.REPLACE_EXISTING,java.nio.file.StandardCopyOption.ATOMIC_MOVE)
        } finally { temp.delete() }
    }
    fun preview(file: File): BackupPreview {
        require(file.length() in 1..TOTAL_LIMIT.toLong()) { "Copia vacía o mayor de 16 MiB" }
        val archive=file.readBytes()
        validateCentralDirectory(archive)
        val sourceHash=sha(archive)
        val files=linkedMapOf<String,ByteArray>(); var total=0L
        ZipFile(file).use { z ->
            val entries=z.entries().toList(); require(entries.size<=100)
            val names=mutableSetOf<String>()
            entries.forEach { e ->
                // Exact allowlist; no extraction, symlink, executable or arbitrary path is acted on.
                require(e.name in setOf("manifest.json","events.jsonl","preferences.json","content.json") || Regex("media/[a-f0-9]{64}\\.wav").matches(e.name)) { "Ruta no permitida" }
                require(names.add(nfc(e.name).lowercase())) { "Ruta duplicada" }
                require(e.size in 0..FILE_LIMIT.toLong() && e.compressedSize >= 0)
                require(e.size <= maxOf(1,e.compressedSize)*100) { "Razón de compresión excesiva" }
                val bytes=z.getInputStream(e).use { it.readBytesLimited(FILE_LIMIT) }
                require(bytes.size.toLong()==e.size); total+=bytes.size; require(total<=TOTAL_LIMIT)
                files[e.name]=bytes
            }
        }
        val manifest=strictJson(utf8(files.getValue("manifest.json"))).jsonObject
        require(files.getValue("manifest.json").size<=1024*1024)
        require(manifest.keys==setOf("format_version","schema_version","profile_id","profile_epoch","export_id","created_at","files"))
        require(java.util.UUID.fromString(manifest.string("export_id")).toString()==manifest.string("export_id"))
        java.time.Instant.parse(manifest.string("created_at"))
        require(manifest.number("format_version")==1 && manifest.number("schema_version")==1) { "Versión no soportada" }
        require(manifest.string("profile_id")==PROFILE && manifest.number("profile_epoch")==1) { "Perfil o epoch ajeno: no se fusiona" }
        val refs=manifest.getValue("files").jsonArray
        require(refs.size==files.size-1)
        val listed=mutableSetOf<String>()
        refs.forEach { item ->
            val r=item.jsonObject; val path=r.string("path"); require(listed.add(path)); val bytes=files.getValue(path)
            require(path!="manifest.json" && r.number("bytes")==bytes.size && r.string("sha256")==sha(bytes)) { "Hash o tamaño incorrecto" }
        }
        require(listed==files.keys-setOf("manifest.json"))
        require(strictJson(utf8(files.getValue("preferences.json"))) == strictJson("{\"locale\":\"es\",\"timezone\":\"Europe/Madrid\"}"))
        require(strictJson(utf8(files.getValue("content.json"))) == strictJson("{\"fixture\":\"fixture-eu-v1\",\"origin\":\"propio-tecnico\"}"))
        val lines=utf8(files.getValue("events.jsonl")).lineSequence().filter { it.isNotEmpty() }.toList(); require(lines.size<=EVENT_LIMIT)
        val records=lines.map { require(it.toByteArray().size<=16*1024); strictJson(it).jsonObject }
        val ids=mutableSetOf<String>()
        val tombstones=records.map { Event.parse(it.getValue("event").jsonObject) }.filter { it.kind=="delete" }.map { it.entity }.toSet()
        records.forEach { r ->
            require(r.keys == setOf("event","digest","redacted"))
            val e=Event.parse(r.getValue("event").jsonObject); require(ids.add(e.id))
            val redacted=r.getValue("redacted").jsonPrimitive.boolean
            require(Regex("[a-f0-9]{64}").matches(r.string("digest")))
            if(redacted) require(e.kind=="attempt" && e.original.isEmpty() && e.entity in tombstones)
            else require(r.string("digest")==sha(e.json().toString().toByteArray(Charsets.UTF_8))) { "Contenido de evento alterado" }
        }
        require(records.map { Event.parse(it.getValue("event").jsonObject) }.filter { it.kind=="attempt" && it.entity !in tombstones }.groupBy { it.entity }.all { it.value.size==1 })
        val media=files.filterKeys { it.startsWith("media/") }.mapKeys { it.key.removePrefix("media/").removeSuffix(".wav") }
        media.forEach { (hash,bytes) -> require(sha(bytes)==hash); Wav.durationMs(bytes) }
        return BackupPreview(sourceHash,records,media,tombstones)
    }
    private fun validateCentralDirectory(bytes: ByteArray) {
        val b=java.nio.ByteBuffer.wrap(bytes).order(java.nio.ByteOrder.LITTLE_ENDIAN)
        fun u16(p: Int)=b.getShort(p).toInt() and 65535
        var end=bytes.size-22
        while(end>=maxOf(0,bytes.size-65557) && b.getInt(end)!=0x06054b50) end--
        require(end>=0 && b.getInt(end)==0x06054b50) { "Directorio ZIP ausente" }
        require(end+22+u16(end+20)==bytes.size && u16(end+4)==0 && u16(end+6)==0)
        val count=u16(end+10); require(count<=100 && u16(end+8)==count)
        val start=b.getInt(end+16); val length=b.getInt(end+12)
        require(start>=0 && length>=0 && start.toLong()+length==end.toLong())
        var pos=start
        repeat(count) {
            require(pos+46<=end && b.getInt(pos)==0x02014b50)
            require(u16(pos+8) and 0x41 == 0) { "ZIP cifrado no admitido" }
            val mode=(b.getInt(pos+38) ushr 16) and 0xf000
            require(mode==0 || mode==0x8000) { "Enlace o archivo especial no admitido" }
            require(b.getInt(pos+38) and 0x400 == 0) { "Reparse point no admitido" }
            pos+=46+u16(pos+28)+u16(pos+30)+u16(pos+32)
            require(pos<=end)
        }
        require(pos==end)
    }
    fun restore(store: Store, preview: BackupPreview, cancelled: () -> Boolean = { false }) {
        require(!cancelled()) { "Cancelado" }
        val created=mutableListOf<File>()
        try {
            store.transaction {
                // Deletions dominate old and concurrent attempts; never remove existing tombstones.
                preview.events.sortedBy { if(it.getValue("event").jsonObject.string("kind")=="delete") 0 else 1 }.forEach { r ->
                    require(!cancelled()) { "Cancelado" }
                    val e=Event.parse(r.getValue("event").jsonObject)
                    val previous=store.rows("SELECT digest FROM events WHERE profile_id=? AND id=?",PROFILE,e.id)
                    if(previous.isNotEmpty()) require(previous[0][0]==r.string("digest")) { "Conflicto de UUID" }
                    else if(r.getValue("redacted").jsonPrimitive.boolean) {
                        store.exec("INSERT INTO events VALUES(?,?,?,?,?,?,?,?)",PROFILE,e.id,e.entity,e.kind,"",e.at,e.exercise,r.string("digest"))
                    } else store.applyEvent(e)
                }
                preview.media.forEach { (hash,bytes) ->
                    require(!cancelled())
                    val f=File(store.media,"$hash.wav")
                    if(!f.exists()) { created.add(f); f.writeBytes(bytes) } else require(sha(f.readBytes())==hash)
                    store.exec("INSERT OR IGNORE INTO media VALUES(?,?)",hash,bytes.size.toString())
                }
                store.checkIntegrity(); require(!cancelled())
            }
        } catch(t: Throwable) { created.forEach { it.delete() }; throw t }
    }
}
fun java.io.InputStream.readBytesLimited(limit: Int): ByteArray {
    val out=java.io.ByteArrayOutputStream(); val buffer=ByteArray(8192)
    while(true) { val n=read(buffer); if(n<0) break; require(out.size()+n<=limit); out.write(buffer,0,n) }
    return out.toByteArray()
}
