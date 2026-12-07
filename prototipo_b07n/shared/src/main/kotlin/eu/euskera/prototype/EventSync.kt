package eu.euskera.prototype

import kotlinx.serialization.json.*
import java.time.Instant
import java.util.UUID

/** No sockets, discovery, credentials or automatic pairing. Only the local engine is available. */
object LanSync {
    const val enabled = false
    fun connect(): Nothing = error("B26_LAN_DISABLED: TLS mutual, pinning, pairing y Keystore Android no implementados/verificados")
}

internal object SyncMigrationV4 {
    fun apply(s: Store) {
        s.exec("CREATE TABLE IF NOT EXISTS sync_identity(device TEXT PRIMARY KEY, sequence INTEGER NOT NULL, clock INTEGER NOT NULL)")
        if (s.scalar("SELECT count(*) FROM sync_identity") == "0") s.exec("INSERT INTO sync_identity VALUES(?,0,0)", uuid())
        s.exec("""CREATE TABLE IF NOT EXISTS sync_operations(device TEXT NOT NULL, sequence INTEGER NOT NULL CHECK(sequence>0),
            clock INTEGER NOT NULL CHECK(clock>0), kind TEXT NOT NULL, entity TEXT NOT NULL, body TEXT NOT NULL, digest TEXT NOT NULL,
            PRIMARY KEY(device,sequence))""")
        s.exec("CREATE TABLE IF NOT EXISTS sync_peers(peer TEXT PRIMARY KEY)")
        s.exec("CREATE TABLE IF NOT EXISTS sync_cursors(peer TEXT NOT NULL REFERENCES sync_peers(peer), origin TEXT NOT NULL, position INTEGER NOT NULL, PRIMARY KEY(peer,origin))")
        s.exec("""CREATE TABLE IF NOT EXISTS sync_card_winners(entity TEXT PRIMARY KEY, clock INTEGER NOT NULL,
            device TEXT NOT NULL, sequence INTEGER NOT NULL, body TEXT NOT NULL)""")
        s.exec("CREATE TRIGGER IF NOT EXISTS sync_no_update BEFORE UPDATE ON sync_operations BEGIN SELECT RAISE(ABORT,'append_only'); END")
        s.exec("CREATE TRIGGER IF NOT EXISTS sync_no_delete BEFORE DELETE ON sync_operations BEGIN SELECT RAISE(ABORT,'append_only'); END")
    }
}

private fun syncId(value: String) { require(UUID.fromString(value).toString() == value) { "SYNC_UUID" } }
private fun hashJson(value: JsonElement) = sha(canonicalJson(value).toByteArray(Charsets.UTF_8))
private fun JsonObject.exact(vararg fields: String) { require(keys == fields.toSet()) { "SYNC_FIELDS" } }
private fun JsonObject.longValue(key: String) = getValue(key).jsonPrimitive.also { require(!it.isString) }.long

/** Terminal deletion is a portable minimal event, so B16 can preserve it without the sync journal. */
object VocabularyDeletion {
    const val kind = "vocabulary_deleted"
    fun identity(row: List<String>) = hashJson(JsonArray(listOf(row[1],row[2],row[8],row[10]).map(::str)))
    fun validate(e: LearningEvent) {
        require(e.kind == kind && e.schemaVersion == 1)
        e.payload.exact("version", "card_id", "identity")
        require(e.payload.string("version") == "b26-1")
        syncId(e.payload.string("card_id")); require(e.entityId == e.payload.string("card_id"))
        require(e.payload.string("identity").matches(Regex("[a-f0-9]{64}")))
    }
    internal fun events(s: Store) = s.rows("SELECT body FROM learning_events WHERE kind=?",kind).map {
        LearningEvent.parse(strictJson(it[0]).jsonObject).also(::validate)
    }
    internal fun deleted(s: Store, id: String, identity: String? = null) = events(s).any {
        it.entityId == id || (identity != null && it.payload.string("identity") == identity)
    }
}

/** Narrow wire allowlist. Unknown/local-only events never become opaque network payloads. */
internal object SyncData {
    private val contextFields = setOf("package_id","package_version","manifest_sha256","unit_id","unit_version","step_id")
    fun context(j: JsonObject) {
        require(j.keys == contextFields)
        j.values.forEach { require(it.jsonPrimitive.isString && it.jsonPrimitive.content.length in 1..256) }
        require(j.string("manifest_sha256").matches(Regex("[a-f0-9]{64}")))
    }
    fun learning(e: LearningEvent) {
        e.validateEnvelope(); require(e.schemaVersion == 1)
        val p = e.payload
        when (e.kind) {
            "attempt_recorded" -> {
                require(p.keys.all { it in setOf("exercise_id","exercise_version","response_original","response_origin","outcome",
                    "evaluation_origin","evaluation_ref","assistance","duration_active_ms") })
                require(p.string("response_origin") in setOf("user","human_confirmed"))
                require(p.string("outcome") in setOf("accepted","rejected","needs_review"))
                require(p.string("evaluation_origin") == "rule")
                val trace = strictJson(p.string("evaluation_ref")).jsonObject
                trace.exact("trace_version","lesson_context","evaluation")
                require(trace.string("trace_version") == "b12-lesson-attempt-1.0.0")
                context(trace.getValue("lesson_context").jsonObject)
                // Only progress/evaluator metadata. No answer definition, solution, rubric or reserved result.
                val v = trace.getValue("evaluation").jsonObject
                val required = setOf("trace_version","engine_id","engine_version","exercise","definition_sha256",
                    "requested_rule_id","requested_rule_version","applied_rule_id","applied_rule_version","text_policy",
                    "closed_answer_set","outcome","reason","matched_answer","evidence")
                require(v.keys == required || v.keys == required + "source_practice")
                for (key in required - setOf("exercise","text_policy","closed_answer_set","matched_answer","evidence")) {
                    val value = v.getValue(key)
                    require(value is JsonPrimitive && (value.isString || (key in setOf("applied_rule_id","applied_rule_version") && value == JsonNull)))
                }
                require(v.string("engine_id") == "deterministic-evaluator" && v.string("trace_version") == "1.0.0")
                fun reference(j: JsonObject) { j.exact("id","version"); require(j.string("id").length in 1..256 && j.string("version").length in 1..64) }
                reference(v.getValue("exercise").jsonObject)
                require(v.getValue("exercise").jsonObject.string("id") == p.string("exercise_id"))
                require(v.getValue("exercise").jsonObject.string("version") == p.string("exercise_version"))
                v.getValue("text_policy").jsonObject.let {
                    it.exact("unicode","case","spaces","ignored_punctuation")
                    require(it.string("unicode") in setOf("EXACT","NFC") && it.string("case") in setOf("EXACT","ASCII_INSENSITIVE") && it.string("spaces") in setOf("EXACT","TRIM_ASCII_SPACE"))
                    require(it.getValue("ignored_punctuation").jsonArray.all { x -> x.jsonPrimitive.isString && x.jsonPrimitive.content.length <= 2 })
                }
                require(!v.getValue("closed_answer_set").jsonPrimitive.isString && v.getValue("closed_answer_set").jsonPrimitive.booleanOrNull != null)
                v["matched_answer"]?.takeIf { it != JsonNull }?.jsonObject?.let(::reference)
                v["evidence"]?.takeIf { it != JsonNull }?.jsonObject?.let {
                    it.exact("definition_sha256","admission_ref","reviewer_id","competence_ref","review_ref")
                    it.values.forEach { x -> require(x.jsonPrimitive.isString && x.jsonPrimitive.content.length in 1..256) }
                }
                v["source_practice"]?.jsonObject?.let {
                    it.exact("status","definition_sha256","dossier_sha256","references")
                    require(it.string("status") == "source_checked_personal")
                    for(key in listOf("definition_sha256","dossier_sha256")) require(it.string(key).matches(Regex("[a-f0-9]{64}")))
                    require(it.getValue("references").jsonArray.all { r -> r.jsonPrimitive.isString && r.jsonPrimitive.content.startsWith("https://") })
                }
                require(v.string("outcome") == p.string("outcome"))
                if (p["response_original"] != JsonNull) require(p.getValue("response_original").jsonPrimitive.isString)
                require(p["assistance"] == null || p["assistance"] == JsonNull || p["assistance"] in setOf(str("b17:independent"),str("b17:assisted")))
                p["duration_active_ms"]?.takeIf { it != JsonNull }?.let {
                    require(!it.jsonPrimitive.isString && (it.jsonPrimitive.longOrNull ?: -1) >= 0)
                }
                require(LearningReplay.rebuild(listOf(e)).attempts.size == 1)
            }
            "lesson_step_completed" -> {
                p.exact("body_version","lesson_context","attempt_id"); require(p.string("body_version") == "1.0.0")
                context(p.getValue("lesson_context").jsonObject)
                if (p["attempt_id"] != JsonNull) syncId(p.string("attempt_id"))
            }
            "review_recorded" -> {
                require(p.keys == setOf("card_id","attempt_id","grade","grade_origin","algorithm_version","parameters_version") ||
                    p.keys == setOf("card_id","attempt_id","grade","grade_origin","algorithm_version","parameters_version","replay_version"))
                syncId(p.string("card_id")); if (p["attempt_id"] != JsonNull) syncId(p.string("attempt_id"))
                require(p.number("grade") in 1..4 && p.string("grade_origin") == "user" && e.occurredAt != null)
                require(p.string("algorithm_version") == ReviewConfiguration.algorithm && p.string("parameters_version") == ReviewConfiguration.json)
                p["replay_version"]?.let { require(it == str("b26-1")) }
            }
            "fsrs_policy_changed" -> {
                require(p.keys == setOf("card_id","version","operation","until","zone") ||
                    p.keys == setOf("card_id","version","operation","until","zone","replay_version"))
                syncId(p.string("card_id")); require(p.string("version") == "1" && p.string("zone") == ReviewConfiguration.zone && e.occurredAt != null)
                require(p.string("operation") in setOf("pause","resume","postpone"))
                if (p.string("operation") == "postpone") {
                    val until = Instant.parse(p.string("until"))
                    require(until.toString() == p.string("until") && until > Instant.parse(e.occurredAt))
                }
                else require(p["until"] == JsonNull)
                p["replay_version"]?.let { require(it == str("b26-1")) }
            }
            VocabularyDeletion.kind -> VocabularyDeletion.validate(e)
            else -> error("SYNC_LOCAL_ONLY")
        }
    }
    fun card(data: JsonObject): List<String> {
        require(data.keys == ProductBackup.CARD_COLUMNS.split(',').toSet())
        val r = ProductBackup.CARD_COLUMNS.split(',').map(data::string)
        syncId(r[0]); require(r.all { it.length <= 4096 && '\u0000' !in it })
        require(listOf(1,2,4,5,6,7,8,10,11,13).all { r[it].isNotBlank() })
        require(r[3].matches(Regex("[a-f0-9]{64}")))
        require(canonicalJson(data).toByteArray(Charsets.UTF_8).size <= EventSync.ITEM_BYTES-1024)
        return r
    }
    fun cardJson(row: List<String>) = JsonObject(ProductBackup.CARD_COLUMNS.split(',').zip(row.map(::str)).toMap())
}

internal data class SyncOperation(val device: String, val sequence: Long, val clock: Long, val kind: String, val entity: String, val data: JsonObject) {
    fun json() = obj("version" to JsonPrimitive(1), "device" to str(device), "sequence" to JsonPrimitive(sequence),
        "clock" to JsonPrimitive(clock), "kind" to str(kind), "entity" to str(entity), "data" to data)
    fun validate() {
        syncId(device); syncId(entity); require(sequence in 1..Long.MAX_VALUE-1 && clock in sequence..Long.MAX_VALUE-1)
        require(canonicalJson(json()).toByteArray(Charsets.UTF_8).size <= EventSync.ITEM_BYTES)
        when(kind) {
            "learning" -> { val e = LearningEvent.parse(data); SyncData.learning(e); require(e.id == entity) }
            "card" -> require(SyncData.card(data)[0] == entity)
            else -> error("SYNC_KIND")
        }
    }
    companion object {
        fun parse(j: JsonObject): SyncOperation {
            j.exact("version","device","sequence","clock","kind","entity","data"); require(j.number("version") == 1)
            return SyncOperation(j.string("device"),j.longValue("sequence"),j.longValue("clock"),j.string("kind"),j.string("entity"),j.getValue("data").jsonObject).also { it.validate() }
        }
    }
}

/** All Within methods run under the caller's single Store transaction. No nested repositories. */
internal object SyncJournal {
    fun operations(s: Store) = s.rows("SELECT body,digest FROM sync_operations ORDER BY clock,device,sequence").map {
        require(sha(it[0].toByteArray(Charsets.UTF_8)) == it[1]) { "SYNC_INTEGRITY" }
        SyncOperation.parse(strictJson(it[0]).jsonObject)
    }
    fun put(s: Store, op: SyncOperation): Boolean {
        op.validate(); val body = canonicalJson(op.json()); val digest = hashJson(op.json())
        if (op.kind == "learning") PrivacyData.checkLearning(s,LearningEvent.parse(op.data))
        if (op.kind == "card" && s.rows("SELECT id FROM learning_events WHERE kind=?",PrivacyData.kind).isNotEmpty()) {
            val row = SyncData.card(op.data)
            require(!VocabularyDeletion.deleted(s,row[0],VocabularyDeletion.identity(row))) { "PRIVACY_OLD_CARD" }
        }
        val old = s.rows("SELECT body,digest FROM sync_operations WHERE device=? AND sequence=?",op.device,op.sequence.toString())
        if (old.isNotEmpty()) { require(old.single() == listOf(body,digest)) { "SYNC_ORIGIN_FORK" }; return false }
        val neighbors = s.rows("SELECT sequence,clock FROM sync_operations WHERE device=?",op.device)
        require(neighbors.all { (sequence,clock) -> if(sequence.toLong()<op.sequence) clock.toLong()<op.clock else clock.toLong()>op.clock }) { "SYNC_LOGICAL_CLOCK" }
        s.exec("INSERT INTO sync_operations VALUES(?,?,?,?,?,?,?)",op.device,op.sequence.toString(),op.clock.toString(),op.kind,op.entity,body,digest)
        // Store binds text: max(INTEGER,TEXT) would compare storage classes and could lower the clock.
        s.exec("UPDATE sync_identity SET clock=max(clock,CAST(? AS INTEGER))",op.clock.toString())
        return true
    }
    private fun local(s: Store, kind: String, entity: String, data: JsonObject): SyncOperation {
        val r = s.rows("SELECT device,sequence,clock FROM sync_identity").single()
        val op = SyncOperation(r[0],Math.addExact(r[1].toLong(),1),Math.addExact(r[2].toLong(),1),kind,entity,data)
        put(s,op); s.exec("UPDATE sync_identity SET sequence=?",op.sequence.toString())
        return op
    }
    fun learning(s: Store, e: LearningEvent) {
        if (runCatching { SyncData.learning(e) }.isFailure) return // Explicitly excluded local kinds/versions.
        if (s.rows("SELECT entity FROM sync_operations WHERE kind='learning' AND entity=?",e.id).isEmpty()) local(s,"learning",e.id,e.json())
    }
    fun card(s: Store, id: String) {
        val r = s.rows("SELECT ${ProductBackup.CARD_COLUMNS} FROM vocabulary_cards WHERE profile_id=? AND id=?",PROFILE,id).single()
        val data = SyncData.cardJson(r)
        if (runCatching { SyncData.card(data) }.isFailure) return
        require(!VocabularyDeletion.deleted(s,id,VocabularyDeletion.identity(r))) { "SYNC_DELETED" }
        val old = s.rows("SELECT body FROM sync_card_winners WHERE entity=?",id).singleOrNull()?.single()
        if (old != canonicalJson(data)) winner(s,local(s,"card",id,data))
    }
    fun capture(s: Store) {
        s.rows("SELECT id FROM vocabulary_cards ORDER BY id").forEach { card(s,it[0]) }
        s.rows("SELECT body FROM learning_events ORDER BY logical_time,device_id,id").forEach { learning(s,LearningEvent.parse(strictJson(it[0]).jsonObject)) }
    }
    fun insertLearning(s: Store, e: LearningEvent): Boolean {
        val body = canonicalJson(e.json())
        val old = s.rows("SELECT body FROM learning_events WHERE profile_id=? AND id=?",PROFILE,e.id)
        if (old.isNotEmpty()) { require(old.single().single() == body) { "SYNC_EVENT_CONFLICT" }; return false }
        s.exec("INSERT INTO learning_events VALUES(?,?,?,?,?,?,?,?,?,?,?)",PROFILE,e.id,e.entityId,e.deviceId,e.logicalTime.toString(),
            e.recordedAt,e.occurredAt,e.kind,e.schemaVersion.toString(),body,hashJson(e.json()))
        return true
    }
    fun projectLearning(s: Store) {
        val all = s.rows("SELECT body FROM learning_events").map { LearningEvent.parse(strictJson(it[0]).jsonObject) }
        s.exec("UPDATE learning_state SET body=? WHERE profile_id=?",canonicalJson(LearningReplay.rebuild(all).json()),PROFILE)
    }
    fun winner(s: Store, op: SyncOperation) {
        val r = SyncData.card(op.data)
        if (VocabularyDeletion.deleted(s,r[0],VocabularyDeletion.identity(r))) return
        val previous = s.rows("SELECT ${ProductBackup.CARD_COLUMNS} FROM vocabulary_cards WHERE profile_id=? AND id=?",PROFILE,r[0]).singleOrNull()
        require(previous == null || previous.take(14) == r.take(14)) { "SYNC_CARD_SOURCE_CONFLICT" }
        val other = s.rows("SELECT id FROM vocabulary_cards WHERE profile_id=? AND package_id=? AND package_version=? AND form=? AND sense_id=?",PROFILE,r[1],r[2],r[8],r[10])
        require(other.isEmpty() || other.single().single() == r[0]) { "SYNC_LEGACY_CARD_ID_CONFLICT" }
        val old = s.rows("SELECT clock,device,sequence FROM sync_card_winners WHERE entity=?",r[0]).singleOrNull()
        val wins = old == null || compareValuesBy(op,SyncOperation(old[1],old[2].toLong(),old[0].toLong(),"card",op.entity,op.data),
            { it.clock },{ it.device },{ it.sequence }) > 0
        if (!wins) return
        if (previous == null) s.exec("INSERT INTO vocabulary_cards VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)",PROFILE,*r.toTypedArray())
        else s.exec("UPDATE vocabulary_cards SET sentence=?,note=? WHERE profile_id=? AND id=?",r[14],r[15],PROFILE,r[0])
        s.exec("INSERT INTO sync_card_winners VALUES(?,?,?,?,?) ON CONFLICT(entity) DO UPDATE SET clock=excluded.clock,device=excluded.device,sequence=excluded.sequence,body=excluded.body",
            r[0],op.clock.toString(),op.device,op.sequence.toString(),canonicalJson(op.data))
    }
    fun applyDeletion(s: Store, e: LearningEvent) {
        VocabularyDeletion.validate(e)
        s.rows("SELECT ${ProductBackup.CARD_COLUMNS} FROM vocabulary_cards WHERE id=?",e.entityId).forEach {
            require(VocabularyDeletion.identity(it) == e.payload.string("identity")) { "SYNC_DELETE_IDENTITY" }
        }
        s.rows("SELECT ${ProductBackup.CARD_COLUMNS} FROM vocabulary_cards").filter {
            it[0] == e.entityId || VocabularyDeletion.identity(it) == e.payload.string("identity")
        }.forEach { r ->
            s.exec("DELETE FROM vocabulary_cards WHERE profile_id=? AND id=?",PROFILE,r[0])
            s.exec("DELETE FROM sync_card_winners WHERE entity=?",r[0])
        }
    }
}

/** Version 1 receipts contain contiguous per-origin cursors, never a wall-clock watermark. */
data class SyncReceipt(val receiver: String, val batchDigest: String, val cursors: Map<String,Long>)

class EventSync(private val store: Store) {
    companion object { const val ITEMS = 64; const val ITEM_BYTES = 96*1024; const val BATCH_BYTES = 256*1024 }
    val deviceId: String get() = store.deviceId()
    /** Test/local engine authorization only. This is NOT a network identity or TLS pairing API. */
    fun authorizeLocalPeer(peer: String) = store.transaction {
        syncId(peer); require(peer != deviceIdWithin()); store.exec("INSERT OR IGNORE INTO sync_peers VALUES(?)",peer)
    }
    fun revokeLocalPeer(peer: String) = store.transaction {
        store.exec("DELETE FROM sync_cursors WHERE peer=?",peer); store.exec("DELETE FROM sync_peers WHERE peer=?",peer)
    }
    private fun deviceIdWithin() = store.scalar("SELECT device FROM sync_identity")
    private fun authorized(peer: String) { syncId(peer); require(peer != deviceIdWithin() && store.rows("SELECT peer FROM sync_peers WHERE peer=?",peer).isNotEmpty()) { "SYNC_PEER_UNAUTHORIZED" } }
    private fun cursorsWithin(): Map<String,Long> = SyncJournal.operations(store).groupBy { it.device }.mapValues { (_,ops) ->
        var cursor = 0L; for (op in ops.sortedBy { it.sequence }) { if(op.sequence != cursor+1) break; cursor++ }; cursor
    }
    fun cursors(): Map<String,Long> = store.transaction { cursorsWithin() }
    fun batch(peer: String): ByteArray = store.transaction {
        authorized(peer); SyncJournal.capture(store)
        val cursor = store.rows("SELECT origin,position FROM sync_cursors WHERE peer=?",peer).associate { it[0] to it[1].toLong() }
        val selected = mutableListOf<JsonElement>()
        fun bytes() = canonicalJson(obj("version" to JsonPrimitive(1),"sender" to str(deviceIdWithin()),"receiver" to str(peer),"operations" to JsonArray(selected))).toByteArray(Charsets.UTF_8)
        for (op in SyncJournal.operations(store).filter { it.sequence > (cursor[it.device] ?: 0) }) {
            if (selected.size == ITEMS) break
            selected.add(op.json())
            if (bytes().size > BATCH_BYTES) { selected.removeAt(selected.lastIndex); break }
        }
        bytes()
    }
    private fun parse(bytes: ByteArray): JsonObject {
        require(bytes.size <= BATCH_BYTES) { "SYNC_BATCH_SIZE" }
        val text = Charsets.UTF_8.newDecoder().decode(java.nio.ByteBuffer.wrap(bytes)).toString()
        val j = strictJson(text).jsonObject; j.exact("version","sender","receiver","operations")
        require(j.number("version") == 1); syncId(j.string("sender")); syncId(j.string("receiver"))
        require(j.getValue("operations").jsonArray.size <= ITEMS)
        return j
    }
    /** Checkpoints simulate cancellation/IO failure; receipt is constructed only AFTER COMMIT returns. */
    fun receive(bytes: ByteArray, checkpoint: (Int) -> Unit = {}): SyncReceipt {
        val j = parse(bytes)
        val ops = j.getValue("operations").jsonArray.map { SyncOperation.parse(it.jsonObject) }
        require(ops.map { it.device to it.sequence }.distinct().size == ops.size)
        val cursor = store.transaction {
            require(j.string("receiver") == deviceIdWithin()) { "SYNC_WRONG_RECEIVER" }; authorized(j.string("sender"))
            SyncJournal.capture(store)
            var changed = false
            ops.forEachIndexed { index,op ->
                // A clone of our installation must not be allowed to invent our own history.
                if (op.device == deviceIdWithin()) require(store.rows("SELECT body FROM sync_operations WHERE device=? AND sequence=?",op.device,op.sequence.toString()).isNotEmpty()) { "SYNC_CLONED_IDENTITY" }
                if (SyncJournal.put(store,op)) {
                    changed = true
                    when(op.kind) {
                    "card" -> SyncJournal.winner(store,op)
                    "learning" -> {
                        val e = LearningEvent.parse(op.data); SyncJournal.insertLearning(store,e)
                        if(e.kind == VocabularyDeletion.kind) SyncJournal.applyDeletion(store,e)
                    }
                    }
                }
                checkpoint(index)
            }
            if(changed) SyncJournal.projectLearning(store)
            store.checkIntegrity(); checkpoint(ITEMS)
            cursorsWithin()
        }
        return SyncReceipt(deviceId,sha(bytes),cursor)
    }
    fun acknowledge(bytes: ByteArray, receipt: SyncReceipt) = store.transaction {
        val j = parse(bytes); require(j.string("sender") == deviceIdWithin())
        val peer = j.string("receiver"); authorized(peer)
        require(receipt.receiver == peer && receipt.batchDigest == sha(bytes)) { "SYNC_RECEIPT" }
        val known = cursorsWithin()
        receipt.cursors.forEach { (origin,position) ->
            syncId(origin); require(position >= 0)
            // A peer may know more history than this sender. Only acknowledge locally known prefixes.
            val safe = minOf(position,known[origin] ?: 0)
            store.exec("INSERT INTO sync_cursors VALUES(?,?,?) ON CONFLICT(peer,origin) DO UPDATE SET position=max(position,excluded.position)",peer,origin,safe.toString())
        }
    }
    fun deleteCard(id: String) = store.transaction {
        val r = store.rows("SELECT ${ProductBackup.CARD_COLUMNS} FROM vocabulary_cards WHERE profile_id=? AND id=?",PROFILE,id).single()
        SyncJournal.capture(store)
        val at = Instant.now().toString()
        val logical = store.rows("SELECT logical_time FROM learning_events").maxOfOrNull { it[0].toLong() } ?: 0
        val e = LearningEvent(uuid(),id,deviceIdWithin(),Math.addExact(logical,1),at,at,VocabularyDeletion.kind,
            obj("version" to str("b26-1"),"card_id" to str(id),"identity" to str(VocabularyDeletion.identity(r))))
        SyncJournal.insertLearning(store,e); SyncJournal.learning(store,e); SyncJournal.applyDeletion(store,e); SyncJournal.projectLearning(store)
    }
}
