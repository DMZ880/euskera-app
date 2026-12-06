package eu.euskera.prototype

import java.io.File
import java.time.Instant
import java.util.UUID
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlinx.serialization.json.*

/** Values, never SQL or filesystem paths from a package. SQLite schema and ZIP format are independent. */
data class ProductSnapshot(val learning: List<LearningEvent>, val cards: List<List<String>>, val projection: JsonObject)

object ProductBackup {
    internal const val CARD_COLUMNS = "id,package_id,package_version,manifest_sha256,unit_id,unit_version,step_id,entry_id,form,lemma,sense_id,meaning_es,category,context,sentence,note"
    private fun lines(bytes: ByteArray): List<JsonObject> {
        val text=Charsets.UTF_8.newDecoder().decode(java.nio.ByteBuffer.wrap(bytes)).toString()
        return text.lineSequence().filter { it.isNotEmpty() }.toList().also { require(it.size<=Backup.EVENT_LIMIT) }
            .map { require(it.toByteArray(Charsets.UTF_8).size<=64*1024); strictJson(it).jsonObject }
    }
    internal fun projection(events: List<LearningEvent>): JsonObject {
        val p=CardReviewReplay.rebuild(events)
        return obj("learning" to LearningReplay.rebuild(events).json(),
            "schedules" to JsonObject(p.cards.toSortedMap().mapValues { (_,s) ->
                obj("due" to (s.due?.toString()?.let(::str) ?: JsonNull),
                    "paused" to JsonPrimitive(s.paused),
                    "postponed_until" to (s.postponedUntil?.toString()?.let(::str) ?: JsonNull),
                    "memory" to (s.memory?.let { m -> obj("stability" to JsonPrimitive(m.stability),
                        "difficulty" to JsonPrimitive(m.difficulty), "last_review" to str(m.lastReview.toString()),
                        "due" to str(m.due.toString()), "interval_days" to JsonPrimitive(m.intervalDays),
                        "reps" to JsonPrimitive(m.reps), "lapses" to JsonPrimitive(m.lapses)) } ?: JsonNull))
            }), "blocked_cards" to JsonArray(p.blockedCards.sorted().map(::str)),
            "issues" to JsonArray(p.issues.map(::str)))
    }
    internal fun parse(files: Map<String,ByteArray>): ProductSnapshot {
        val media=strictJson(files.getValue("media.json").toString(Charsets.UTF_8)).jsonArray
        val names=mutableSetOf<String>()
        media.forEach { item ->
            val r=item.jsonObject
            require(r.keys==setOf("sha256","bytes"))
            val hash=r.string("sha256")
            require(Regex("[a-f0-9]{64}").matches(hash) && names.add("media/$hash.wav"))
            val bytes=files.getValue("media/$hash.wav")
            require(r.number("bytes")==bytes.size && sha(bytes)==hash)
        }
        require(names==files.keys.filter { it.startsWith("media/") }.toSet()) { "Referencias de medios incompletas" }
        val learning=lines(files.getValue("learning.jsonl")).map { r ->
            require(r.keys==setOf("event","digest"))
            val e=LearningEvent.parse(r.getValue("event").jsonObject)
            require(r.string("digest")==sha(canonicalJson(e.json()).toByteArray(Charsets.UTF_8))) { "Integridad del evento educativo" }
            e
        }
        val cards=lines(files.getValue("cards.jsonl")).map { row ->
            require(row.keys==CARD_COLUMNS.split(',').toSet())
            CARD_COLUMNS.split(',').map(row::string)
        }
        val result=ProductSnapshot(learning,cards,strictJson(files.getValue("review.json").toString(Charsets.UTF_8)).jsonObject)
        validate(result)
        return result
    }
    private fun validate(s: ProductSnapshot) {
        require(s.learning.size<=Backup.EVENT_LIMIT && s.cards.size<=Backup.EVENT_LIMIT)
        require(s.learning.map { it.id }.distinct().size==s.learning.size) { "Evento duplicado" }
        val ids=mutableSetOf<String>(); val identities=mutableSetOf<List<String>>()
        val deletions=s.learning.filter { it.kind == VocabularyDeletion.kind }.onEach(VocabularyDeletion::validate)
        s.learning.filter { it.kind == PrivacyData.kind }.forEach(PrivacyData::validate)
        PrivacyData.checkSnapshot(s.learning,s.learning)
        val deletedIds=deletions.map { it.entityId }.toSet()
        s.cards.forEach { r ->
            require(r.size==16 && r.all { it.length<=4096 && '\u0000' !in it }) { "Tarjeta inválida" }
            require(UUID.fromString(r[0]).toString()==r[0] && ids.add(r[0])) { "UUID de tarjeta duplicado o inválido" }
            require(Regex("[a-f0-9]{64}").matches(r[3]))
            require(listOf(1,2,4,5,6,7,8,10,11,13).all { r[it].isNotBlank() })
            require(identities.add(listOf(r[1],r[2],r[8],r[10]))) { "Identidad de tarjeta duplicada" }
            require(deletions.none { it.entityId == r[0] || it.payload.string("identity") == VocabularyDeletion.identity(r) }) { "Copia contiene tarjeta borrada" }
        }
        s.learning.forEach { e ->
            e.validateEnvelope()
            if (e.kind in AssessmentEvents.kinds) AssessmentEvents.validate(e)
            if (e.kind in ProgressPanelEvents.kinds) ProgressPanelEvents.validate(e)
            if (e.kind in ErrorObservationEvents.kinds) ErrorObservationEvents.validate(e)
            val fsrs=e.kind=="fsrs_policy_changed" || (e.kind=="review_recorded" &&
                (e.payload["algorithm_version"] as? JsonPrimitive)?.content?.startsWith("FSRS-")==true)
            if(fsrs) require((e.payload["card_id"] as? JsonPrimitive)?.content in ids + deletedIds) { "Falta tarjeta referenciada por B15" }
        }
        val observations = ErrorObservationEvents.rebuild(s.learning)
        require(observations.none { it.id in ids }) { "Identidad de error compartida con tarjeta independiente" }
        require(s.learning.filter { it.kind in ErrorObservationEvents.kinds }.all { e -> observations.any { it.id == e.entityId } }) {
            "Falta observación o intento referenciado por B24"
        }
        require(s.projection==projection(s.learning)) { "Progreso o fechas de repaso incompatibles; no se recalculan con la hora actual" }
    }
    /** Full portable PERSONAL data; curriculum files/authority and ephemeral audio are never included. */
    fun export(store: Store, target: File) {
        require(!target.exists()) { "Elige un archivo nuevo" }
        val files=linkedMapOf<String,ByteArray>()
        store.transaction {
            store.checkIntegrity()
            val learning=store.rows("SELECT body,digest FROM learning_events ORDER BY logical_time,device_id,id").map { r ->
                require(sha(r[0].toByteArray(Charsets.UTF_8))==r[1]) { "Integridad del evento educativo" }
                LearningEvent.parse(strictJson(r[0]).jsonObject)
            }
            val cards=store.rows("SELECT $CARD_COLUMNS FROM vocabulary_cards ORDER BY id")
            val snapshot=ProductSnapshot(learning,cards,projection(learning)); validate(snapshot)
            files["learning.jsonl"]=learning.joinToString("\n") { e ->
                obj("event" to e.json(),"digest" to str(sha(canonicalJson(e.json()).toByteArray(Charsets.UTF_8)))).toString()
            }.toByteArray(Charsets.UTF_8)
            files["cards.jsonl"]=cards.joinToString("\n") { r ->
                JsonObject(CARD_COLUMNS.split(',').zip(r.map(::str)).toMap()).toString()
            }.toByteArray(Charsets.UTF_8)
            files["review.json"]=snapshot.projection.toString().toByteArray(Charsets.UTF_8)
            val deleted=store.rows("SELECT entity FROM tombstones").map { it[0] }.toSet()
            files["events.jsonl"]=store.rows("SELECT id,entity,kind,original,at,exercise,digest FROM events ORDER BY id").joinToString("\n") { r ->
                val e=Event(r[0],r[1],r[2],r[3],r[4],r[5])
                obj("event" to e.json(),"digest" to str(r[6]),"redacted" to JsonPrimitive(e.kind=="attempt" && e.entity in deleted)).toString()
            }.toByteArray(Charsets.UTF_8)
            files["preferences.json"]="{\"locale\":\"es\",\"timezone\":\"Europe/Madrid\"}".toByteArray()
            files["content.json"]="{\"fixture\":\"fixture-eu-v1\",\"origin\":\"propio-tecnico\"}".toByteArray()
            store.rows("SELECT hash,bytes FROM media ORDER BY hash").forEach { (hash,size) ->
                val f=safeMediaFile(store,hash)
                require(f.isFile && f.length()==size.toLong() && f.length()<=Backup.FILE_LIMIT) { "Falta medio local; copia incompleta rechazada" }
                val bytes=f.readBytes(); require(sha(bytes)==hash); Wav.durationMs(bytes)
                files["media/$hash.wav"]=bytes
            }
        }
        files["media.json"]=JsonArray(files.filterKeys { it.startsWith("media/") }.map { (name,bytes) ->
            obj("sha256" to str(name.removePrefix("media/").removeSuffix(".wav")),"bytes" to JsonPrimitive(bytes.size))
        }).toString().toByteArray(Charsets.UTF_8)
        require(files.values.all { it.size<=Backup.FILE_LIMIT } && files.values.sumOf { it.size.toLong() }<=Backup.TOTAL_LIMIT)
        val manifest=obj("format_version" to JsonPrimitive(2),"schema_version" to JsonPrimitive(3),
            "profile_id" to str(PROFILE),"profile_epoch" to JsonPrimitive(1),"export_id" to str(uuid()),
            "created_at" to str(Instant.now().toString()),"files" to JsonArray(files.map { (name,bytes) ->
                obj("path" to str(name),"bytes" to JsonPrimitive(bytes.size),"sha256" to str(sha(bytes))) }))
        val temp=File(target.absoluteFile.parentFile,".b16-${uuid()}.zip")
        try {
            ZipOutputStream(temp.outputStream()).use { z ->
                (files + ("manifest.json" to manifest.toString().toByteArray(Charsets.UTF_8))).forEach { (name,bytes) ->
                    val entry=ZipEntry(name).apply { method=ZipEntry.STORED; size=bytes.size.toLong(); compressedSize=size
                        crc=java.util.zip.CRC32().apply { update(bytes) }.value }
                    z.putNextEntry(entry); z.write(bytes); z.closeEntry()
                }
            }
            Backup.preview(temp) // Validate our complete public output, including ZIP limits, before publication.
            publishBackup(temp,target)
        } finally { temp.delete() }
    }
    private fun checkDestination(store: Store, s: ProductSnapshot) {
        validate(s)
        PrivacyData.checkSnapshot(store.rows("SELECT body FROM learning_events").map { LearningEvent.parse(strictJson(it[0]).jsonObject) },s.learning)
        s.cards.forEach { r ->
            require(!VocabularyDeletion.deleted(store,r[0],VocabularyDeletion.identity(r))) { "B26: copia anterior al borrado; no se resucita la tarjeta" }
            val previous=store.rows("SELECT $CARD_COLUMNS FROM vocabulary_cards WHERE profile_id=? AND id=?",PROFILE,r[0])
            require(previous.isEmpty() || previous.single()==r) { "Conflicto de tarjeta: UUID con datos distintos" }
            val identity=store.rows("SELECT id FROM vocabulary_cards WHERE profile_id=? AND package_id=? AND package_version=? AND form=? AND sense_id=?",
                PROFILE,r[1],r[2],r[8],r[10])
            require(identity.isEmpty() || identity.single().single()==r[0]) { "Conflicto de identidad de tarjeta" }
        }
        s.learning.forEach { e ->
            val previous=store.rows("SELECT body FROM learning_events WHERE profile_id=? AND id=?",PROFILE,e.id)
            require(previous.isEmpty() || previous.single().single()==canonicalJson(e.json())) { "Conflicto de evento educativo" }
        }
        // A restore is not a history merge: never silently alter an existing card's schedule.
        val incoming=s.learning.filter(::isCardEvent).groupBy { it.payload.string("card_id") }
        val local=store.rows("SELECT body FROM learning_events").map { LearningEvent.parse(strictJson(it[0]).jsonObject) }
            .filter(::isCardEvent).groupBy { it.payload.string("card_id") }
        // B24 snapshots may extend or precede local history, but divergent decisions/reviews are not merged.
        // A pre-retraction copy is a subset and can never erase the local terminal withdrawal.
        val localErrors = store.rows("SELECT body FROM learning_events").map { LearningEvent.parse(strictJson(it[0]).jsonObject) }
            .filter { it.kind in ErrorObservationEvents.kinds }.groupBy { it.entityId }
        val incomingErrors = s.learning.filter { it.kind in ErrorObservationEvents.kinds }.groupBy { it.entityId }
        (localErrors.keys intersect incomingErrors.keys).forEach { id ->
            val old = localErrors.getValue(id).map { canonicalJson(it.json()) }.toSet()
            val next = incomingErrors.getValue(id).map { canonicalJson(it.json()) }.toSet()
            require(old.containsAll(next) || next.containsAll(old)) { "Historia B24 divergente; no se fusiona" }
        }
        val historyIds=s.cards.map { it[0] } + s.learning.filter { it.kind == VocabularyDeletion.kind }.map { it.entityId }
        historyIds.distinct().forEach { cardId ->
            val old=local[cardId].orEmpty(); val next=incoming[cardId].orEmpty()
            if(old.isNotEmpty()) require(old.map { canonicalJson(it.json()) }.toSet()==next.map { canonicalJson(it.json()) }.toSet()) {
                "Conflicto de historial de repaso; utiliza un perfil vacío"
            }
        }
    }
    private fun isCardEvent(e: LearningEvent) = e.kind in setOf("review_recorded","fsrs_policy_changed") &&
        (e.payload["card_id"] as? JsonPrimitive)?.isString==true
    internal fun restoreWithin(store: Store, s: ProductSnapshot) {
        checkDestination(store,s)
        s.cards.forEach { r ->
            if(store.rows("SELECT id FROM vocabulary_cards WHERE profile_id=? AND id=?",PROFILE,r[0]).isEmpty())
                store.exec("INSERT INTO vocabulary_cards VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)",PROFILE,*r.toTypedArray())
        }
        var changed=false
        s.learning.forEach { e ->
            if(store.rows("SELECT id FROM learning_events WHERE profile_id=? AND id=?",PROFILE,e.id).isEmpty()) {
                val body=canonicalJson(e.json())
                store.exec("INSERT INTO learning_events VALUES(?,?,?,?,?,?,?,?,?,?,?)",PROFILE,e.id,e.entityId,e.deviceId,
                    e.logicalTime.toString(),e.recordedAt,e.occurredAt,e.kind,e.schemaVersion.toString(),body,sha(body.toByteArray(Charsets.UTF_8)))
                changed=true
            }
            if(e.kind == VocabularyDeletion.kind) SyncJournal.applyDeletion(store,e)
        }
        if(changed) {
            val all=store.rows("SELECT body FROM learning_events").map { LearningEvent.parse(strictJson(it[0]).jsonObject) }
            store.exec("UPDATE learning_state SET body=? WHERE profile_id=?",canonicalJson(LearningReplay.rebuild(all).json()),PROFILE)
        }
    }
    /** Read-only preflight for the confirmation dialog; repeated under the transaction at commit. */
    fun incompatibility(store: Store, p: BackupPreview): String? = store.transaction { incompatibilityWithin(store,p) }
    internal fun incompatibilityWithin(store: Store, p: BackupPreview): String? = try {
        run {
            PrivacyData.checkMedia(store,p.media.keys)
            p.product?.let { incoming -> PrivacyData.checkIncomingMedia(incoming.learning,store.rows("SELECT hash FROM media").map { it[0] }.toSet()) }
            p.product?.let { checkDestination(store,it) }
            p.events.forEach { r ->
                val e=Event.parse(r.getValue("event").jsonObject)
                val old=store.rows("SELECT digest FROM events WHERE profile_id=? AND id=?",PROFILE,e.id)
                require(old.isEmpty() || old.single().single()==r.string("digest")) { "Conflicto de UUID técnico" }
            }
            p.media.forEach { (hash,bytes) ->
                val f=safeMediaFile(store,hash)
                require(!f.exists() || (f.isFile && f.length()==bytes.size.toLong() && sha(f.readBytes())==hash)) { "Conflicto de medio" }
                val old=store.rows("SELECT bytes FROM media WHERE hash=?",hash)
                require(old.isEmpty() || old.single().single()==bytes.size.toString()) { "Conflicto de medio" }
                require(old.isEmpty() || f.exists()) { "Falta medio del destino" }
            }
        }
        null
    } catch(e: Exception) { "Copia incompatible con el destino: conflicto o datos no admitidos. No se ha modificado el perfil." }
}

/** Durable intent BEFORE publishing new media. A killed process leaves only recoverable new files.
 * SQLite is authoritative after reopen: committed hashes survive, uncommitted hashes are removed.
 * Never removes a pre-existing registered file, nor follows a redirected path. No directory extraction.
 */
internal object BackupMediaJournal {
    fun begin(store: Store, hashes: List<String>): File {
        val temp=File(store.directory,".b16-${uuid()}.tmp")
        val journal=File(store.directory,".b16-import-${uuid()}.json")
        try {
            java.io.FileOutputStream(temp).use { out ->
                out.write(JsonArray(hashes.map(::str)).toString().toByteArray(Charsets.UTF_8)); out.fd.sync()
            }
            check(temp.renameTo(journal)) { "No se pudo preparar la restauración" }
            return journal
        } finally { temp.delete() }
    }
    fun recover(store: Store) {
        val root=store.directory.canonicalFile
        val journalName=Regex("\\.b16-import-[a-f0-9-]{36}\\.json")
        val tempName=Regex("\\.b16-[a-f0-9-]{36}\\.tmp")
        store.directory.listFiles()?.filter { journalName.matches(it.name) || tempName.matches(it.name) }?.forEach { file ->
            require(file.canonicalFile==File(root,file.name) && file.isFile) { "Temporal redirigido" }
            if(journalName.matches(file.name)) {
                val hashes=strictJson(file.inputStream().use { it.readBytesLimited(16*1024) }.toString(Charsets.UTF_8)).jsonArray
                require(hashes.size<=100)
                hashes.forEach { value ->
                    val hash=value.jsonPrimitive.also { require(it.isString) }.content
                    val media=safeMediaFile(store,hash)
                    if(store.rows("SELECT hash FROM media WHERE hash=?",hash).isEmpty() && media.exists()) {
                        require(media.isFile && media.length()<=Backup.FILE_LIMIT && sha(media.readBytes())==hash) { "Medio de recuperación alterado" }
                        check(media.delete()) { "No se pudo revertir medio pendiente" }
                    }
                }
            }
            check(file.delete()) { "No se pudo limpiar restauración pendiente" }
        }
    }
}
