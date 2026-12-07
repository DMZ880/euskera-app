package eu.euskera.prototype

import kotlinx.serialization.json.*

/** Additive v1 -> v2. B07.N fixtures stay intact; they are not graded product attempts. */
internal object ProgressMigrationV2 {
    fun apply(store: Store) {
        store.exec("""CREATE TABLE learning_events(
            profile_id TEXT NOT NULL REFERENCES profiles(id), id TEXT NOT NULL, entity_id TEXT NOT NULL,
            device_id TEXT NOT NULL, logical_time INTEGER NOT NULL CHECK(logical_time>=0),
            recorded_at TEXT NOT NULL, occurred_at TEXT, kind TEXT NOT NULL,
            schema_version INTEGER NOT NULL CHECK(schema_version>0), body TEXT NOT NULL, digest TEXT NOT NULL,
            PRIMARY KEY(profile_id,id))""")
        store.exec("CREATE INDEX learning_event_order ON learning_events(profile_id,logical_time,device_id,id)")
        store.exec("""CREATE TABLE learning_state(
            profile_id TEXT PRIMARY KEY REFERENCES profiles(id), projection_version INTEGER NOT NULL CHECK(projection_version=1), body TEXT NOT NULL)""")
        store.exec("INSERT INTO learning_state VALUES(?,1,?)", PROFILE, canonicalJson(LearningReplay.rebuild(emptyList()).json()))
        store.exec("CREATE TRIGGER learning_events_no_update BEFORE UPDATE ON learning_events BEGIN SELECT RAISE(ABORT,'append_only'); END")
        store.exec("CREATE TRIGGER learning_events_no_delete BEFORE DELETE ON learning_events BEGIN SELECT RAISE(ABORT,'append_only'); END")
    }
}

/** Shares Store's transaction lock. Owns neither the connection nor its lifecycle. */
class SqliteProgressRepository(private val store: Store) : ProgressRepository {
    private val privacyEpoch = store.privacyEpoch
    override fun append(event: LearningEvent): Boolean = store.transaction {
        check(privacyEpoch == store.privacyEpoch) { "PRIVACY_SESSION_RETIRED" }
        event.validateEnvelope()
        PrivacyData.checkLearning(store,event)
        if (event.kind == PrivacyData.kind) PrivacyData.validate(event)
        if (event.kind in AssessmentEvents.kinds) AssessmentEvents.validate(event)
        if (event.kind in ProgressPanelEvents.kinds) ProgressPanelEvents.validate(event)
        if (event.kind in ErrorObservationEvents.kinds) ErrorObservationEvents.validate(event)
        if (event.kind == VocabularyDeletion.kind) VocabularyDeletion.validate(event)
        val body = canonicalJson(event.json()); val digest = sha(body.toByteArray(Charsets.UTF_8))
        val previous = store.rows("SELECT body,digest FROM learning_events WHERE profile_id=? AND id=?", PROFILE, event.id)
        if (previous.isNotEmpty()) {
            require(previous.single() == listOf(body, digest)) { "Conflicto: UUID con contenido diferente" }
            false
        } else {
            store.exec("INSERT INTO learning_events VALUES(?,?,?,?,?,?,?,?,?,?,?)", PROFILE, event.id, event.entityId,
                event.deviceId, event.logicalTime.toString(), event.recordedAt, event.occurredAt, event.kind,
                event.schemaVersion.toString(), body, digest)
            writeState(readState())
            SyncJournal.learning(store,event)
            if (event.kind == VocabularyDeletion.kind) SyncJournal.applyDeletion(store,event)
            true
        }
    }

    private fun readEvents(): List<LearningEvent> = store.rows(
        "SELECT body,digest FROM learning_events WHERE profile_id=? ORDER BY logical_time,device_id,id", PROFILE
    ).map { row ->
        check(sha(row[0].toByteArray(Charsets.UTF_8)) == row[1]) { "Integridad del evento" }
        LearningEvent.parse(strictJson(row[0]).jsonObject)
    }
    private fun readState() = LearningReplay.rebuild(readEvents())
    private fun writeState(state: LearningState) {
        store.exec("INSERT INTO learning_state VALUES(?,1,?) ON CONFLICT(profile_id) DO UPDATE SET body=excluded.body", PROFILE, canonicalJson(state.json()))
    }
    override fun events(): List<LearningEvent> = store.transaction { readEvents() }
    override fun state(): LearningState = store.transaction {
        // Verify the disposable projection rather than trusting stale or modified cached grades.
        val state = readState()
        check(store.rows("SELECT body FROM learning_state WHERE profile_id=?", PROFILE).single()[0] == canonicalJson(state.json())) { "Proyección dañada; ejecutar rebuild" }
        state
    }
    override fun rebuild(): LearningState = store.transaction { readState().also(::writeState) }
}
