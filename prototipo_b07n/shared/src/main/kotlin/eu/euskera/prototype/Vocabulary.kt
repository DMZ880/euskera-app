package eu.euskera.prototype

import eu.euskera.prototype.content.*
import java.util.UUID

/** An immutable source snapshot plus learner-owned text. No review schedule or competence score. */
data class VocabularyCard(
    val id: String, val packageId: String, val packageVersion: String, val manifestSha256: String,
    val unitId: String, val unitVersion: String, val stepId: String, val entryId: String,
    val form: String, val lemma: String?, val senseId: String, val meaningEs: String,
    val category: String?, val context: String, val sentence: String, val note: String
)

interface VocabularyRepository {
    fun add(card: VocabularyCard): VocabularyCard
    fun edit(id: String, sentence: String, note: String): VocabularyCard
    fun cards(): List<VocabularyCard>
}

/** Renew admission, identity and the declared sense before presenting or rating a saved card. */
internal fun hasCurrentCardSource(content: ContentRepository, card: VocabularyCard): Boolean = runCatching {
    val lesson = content.open(PackageRef(card.packageId,card.packageVersion),
        eu.euskera.prototype.evaluation.ContentRef(card.unitId,card.unitVersion))
    require(lesson.manifestSha256 == card.manifestSha256)
    require(content.vocabulary(lesson,card.stepId).any { entry ->
        entry.id == card.entryId && entry.form == card.form &&
            entry.senses.any { it.id == card.senseId && it.meaningEs == card.meaningEs }
    })
}.isSuccess

/** Domain boundary: a caller cannot supply a made-up meaning or bypass current admission. */
class VocabularyService(private val content: ContentRepository, private val repository: VocabularyRepository) {
    fun choices(lesson: Lesson, stepId: String): List<VocabularyEntry> = content.vocabulary(lesson, stepId)

    fun add(lesson: Lesson, stepId: String, entryId: String, senseId: String, sentence: String): VocabularyCard {
        val current = content.open(lesson.packageRef, lesson.unit)
        require(current.manifestSha256 == lesson.manifestSha256) { "VOCAB_SOURCE_CHANGED" }
        val step = current.steps.single { it.id == stepId }
        val entry = content.vocabulary(current, stepId).single { it.id == entryId }
        val sense = entry.senses.single { it.id == senseId }
        require(entry.form in requireNotNull(step.textEu)) { "VOCAB_CONTEXT_CHANGED" }
        validatePersonal(sentence)
        // Same saved sense on two offline installations has the same ID; existing IDs stay intact.
        val identity = canonicalJson(kotlinx.serialization.json.JsonArray(listOf(current.packageRef.id,
            current.packageRef.version,entry.form,sense.id).map(::str)))
        return repository.add(VocabularyCard(UUID.nameUUIDFromBytes(("b26-card:" + identity).toByteArray(Charsets.UTF_8)).toString(), current.packageRef.id, current.packageRef.version,
            current.manifestSha256, current.unit.id, current.unit.version, stepId, entry.id, entry.form,
            entry.lemma, sense.id, sense.meaningEs, entry.category, step.textEu, sentence, ""))
    }

    fun edit(id: String, sentence: String, note: String): VocabularyCard {
        validatePersonal(sentence); validatePersonal(note)
        return repository.edit(id, sentence, note)
    }

    fun cards(): List<VocabularyCard> = repository.cards()
}

private fun validatePersonal(value: String) {
    require(value.length <= 4096 && '\u0000' !in value) { "VOCAB_PERSONAL_TEXT" }
}

internal object VocabularyMigrationV3 {
    fun apply(store: Store) {
        store.exec("""CREATE TABLE vocabulary_cards(
            profile_id TEXT NOT NULL REFERENCES profiles(id), id TEXT NOT NULL,
            package_id TEXT NOT NULL, package_version TEXT NOT NULL, manifest_sha256 TEXT NOT NULL,
            unit_id TEXT NOT NULL, unit_version TEXT NOT NULL, step_id TEXT NOT NULL, entry_id TEXT NOT NULL,
            form TEXT NOT NULL, lemma TEXT, sense_id TEXT NOT NULL, meaning_es TEXT NOT NULL,
            category TEXT, context TEXT NOT NULL, sentence TEXT NOT NULL, note TEXT NOT NULL,
            PRIMARY KEY(profile_id,id),
            UNIQUE(profile_id,package_id,package_version,form,sense_id))""")
    }
}

/** Shares Store's transaction lock and lifecycle; writes only personal columns after insertion. */
class SqliteVocabularyRepository(private val store: Store) : VocabularyRepository {
    private val privacyEpoch = store.privacyEpoch
    private val columns = "id,package_id,package_version,manifest_sha256,unit_id,unit_version,step_id,entry_id,form,lemma,sense_id,meaning_es,category,context,sentence,note"
    private fun row(r: List<String>): VocabularyCard = VocabularyCard(r[0],r[1],r[2],r[3],r[4],r[5],r[6],r[7],r[8],
        r[9].ifEmpty { null },r[10],r[11],r[12].ifEmpty { null },r[13],r[14],r[15])
    // Nullable source metadata is encoded as empty; the admitted parser prohibits blank non-null fields.
    private fun find(id: String): VocabularyCard = store.rows("SELECT $columns FROM vocabulary_cards WHERE profile_id=? AND id=?",PROFILE,id)
        .singleOrNull()?.let(::row) ?: error("VOCAB_CARD_MISSING")
    override fun add(card: VocabularyCard): VocabularyCard = store.transaction {
        check(privacyEpoch == store.privacyEpoch) { "PRIVACY_SESSION_RETIRED" }
        require(UUID.fromString(card.id).toString() == card.id)
        val identity = sha(canonicalJson(kotlinx.serialization.json.JsonArray(listOf(card.packageId,card.packageVersion,card.form,card.senseId).map(::str))).toByteArray(Charsets.UTF_8))
        require(!VocabularyDeletion.deleted(store,card.id,identity)) { "SYNC_DELETED" }
        val previous = store.rows("""SELECT id,meaning_es,lemma,category FROM vocabulary_cards
            WHERE profile_id=? AND package_id=? AND package_version=? AND form=? AND sense_id=?""",
            PROFILE,card.packageId,card.packageVersion,card.form,card.senseId)
        if (previous.isNotEmpty()) {
            val old = previous.single()
            require(old[1] == card.meaningEs && old[2] == (card.lemma ?: "") && old[3] == (card.category ?: "")) { "VOCAB_SENSE_CONFLICT" }
            find(old[0])
        } else {
            store.exec("INSERT INTO vocabulary_cards VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)",PROFILE,card.id,card.packageId,
                card.packageVersion,card.manifestSha256,card.unitId,card.unitVersion,card.stepId,card.entryId,card.form,
                card.lemma ?: "",card.senseId,card.meaningEs,card.category ?: "",card.context,card.sentence,card.note)
            SyncJournal.card(store,card.id)
            find(card.id)
        }
    }
    override fun edit(id: String, sentence: String, note: String): VocabularyCard = store.transaction {
        check(privacyEpoch == store.privacyEpoch) { "PRIVACY_SESSION_RETIRED" }
        find(id)
        store.exec("UPDATE vocabulary_cards SET sentence=?,note=? WHERE profile_id=? AND id=?",sentence,note,PROFILE,id)
        SyncJournal.card(store,id)
        find(id)
    }
    override fun cards(): List<VocabularyCard> = store.transaction {
        store.rows("SELECT $columns FROM vocabulary_cards WHERE profile_id=? ORDER BY rowid",PROFILE).map(::row)
    }
}
