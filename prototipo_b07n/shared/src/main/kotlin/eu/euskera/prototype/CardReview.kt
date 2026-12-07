package eu.euskera.prototype

import eu.euskera.prototype.content.EventStamp
import java.time.*
import kotlinx.serialization.json.*

data class CardSchedule(val memory: MemoryState? = null, val postponedUntil: Instant? = null, val paused: Boolean = false) {
    val due: Instant? get() = listOfNotNull(memory?.due, postponedUntil).maxOrNull()
}
data class ReviewProjection(val cards: Map<String,CardSchedule>, val blockedCards: Set<String>, val issues: List<String>)
data class ReviewSession(val cards: List<VocabularyCard>, val pending: Int)

/** Additional projection of B10's append-only log. Old B10 reviews are never reinterpreted as FSRS. */
object CardReviewReplay {
    fun rebuild(events: List<LearningEvent>): ReviewProjection {
        val b10 = LearningReplay.rebuild(events) // envelope validation, duplicate conflict and entity identity
        val reviews = b10.reviews.associateBy { it.eventId }
        val logicalCards = events.filter { it.payload["replay_version"] == str("b26-1") }
            .mapNotNull { (it.payload["card_id"] as? JsonPrimitive)?.content }.toSet()
        val unique = events.distinctBy { it.id }.sortedWith(
            if (logicalCards.isEmpty())
            compareBy<LearningEvent>({ it.occurredAt?.let(Instant::parse) ?: Instant.MIN },
                { it.logicalTime }, { it.deviceId }, { it.id })
            else compareBy<LearningEvent>({ (it.payload["card_id"] as? JsonPrimitive)?.content ?: "" },
                { if ((it.payload["card_id"] as? JsonPrimitive)?.content in logicalCards) Instant.MIN else it.occurredAt?.let(Instant::parse) ?: Instant.MIN },
                { it.logicalTime }, { it.deviceId }, { it.id }))
        val cards = linkedMapOf<String,CardSchedule>(); val blocked = linkedSetOf<String>(); val issues = mutableListOf<String>()
        unique.forEach { e ->
            val isReview = e.kind == "review_recorded" &&
                (e.payload["algorithm_version"] as? JsonPrimitive)?.content?.startsWith("FSRS-") == true
            if (!isReview && e.kind != "fsrs_policy_changed") return@forEach
            val cardId = (e.payload["card_id"] as? JsonPrimitive)?.content
            try {
                require(e.schemaVersion == 1 && cardId != null && e.occurredAt != null) { "unsupported_or_incomplete" }
                require(java.util.UUID.fromString(cardId).toString() == cardId)
                val old = cards[cardId] ?: CardSchedule()
                val occurred = Instant.parse(e.occurredAt)
                // The original UTC is immutable. A backward clock cannot reverse FSRS or discard a rating.
                val at = if(cardId in logicalCards) maxOf(occurred,old.memory?.lastReview ?: occurred) else occurred
                if (isReview) {
                    // Same review entity received twice: B10's stable logical ordering chooses its first event.
                    val r = reviews[e.id] ?: return@forEach
                    require(r.issues.isEmpty() && r.algorithmVersion == ReviewConfiguration.algorithm &&
                        r.parametersVersion == ReviewConfiguration.json) { "unsupported_configuration_or_invalid_review" }
                    cards[cardId] = old.copy(memory = Fsrs5().review(old.memory, requireNotNull(r.grade), at), postponedUntil = null)
                } else {
                    val p = e.payload
                    require((p.keys == setOf("card_id","version","operation","until","zone") ||
                        p.keys == setOf("card_id","version","operation","until","zone","replay_version")) &&
                        (p["replay_version"] == null || p["replay_version"] == str("b26-1")) && p.string("version") == "1" &&
                        p.string("zone") == ReviewConfiguration.zone) { "unsupported_policy" }
                    cards[cardId] = when(p.string("operation")) {
                        "postpone" -> {
                            val until = Instant.parse(p.string("until"))
                            require(until.toString() == p.string("until") && until > occurred)
                            old.copy(postponedUntil = maxOf(old.due ?: until,until))
                        }
                        "pause" -> { require(p["until"] == JsonNull); old.copy(paused = true) }
                        "resume" -> { require(p["until"] == JsonNull); old.copy(paused = false) }
                        else -> error("unknown_policy_operation")
                    }
                }
            } catch (ex: Exception) {
                cardId?.let(blocked::add)
                issues += "${e.id}: operación no disponible"
            }
        }
        return ReviewProjection(cards,blocked,issues)
    }
}

/** Explicit civil-day zone; FSRS elapsed/scheduled days remain 86400 seconds, even across DST. */
object ReviewCalendar {
    val zone: ZoneId = ZoneId.of(ReviewConfiguration.zone)
    fun dayStart(at: Instant): Instant = at.atZone(zone).toLocalDate().atStartOfDay(zone).toInstant()
    fun nextDayStart(at: Instant): Instant = at.atZone(zone).toLocalDate().plusDays(1).atStartOfDay(zone).toInstant()
}

class CardReviewService(private val vocabulary: VocabularyRepository, private val progress: ProgressRepository) {
    fun projection(): ReviewProjection = CardReviewReplay.rebuild(progress.events())
    fun session(at: Instant, limit: Int, eligible: (VocabularyCard) -> Boolean = { true }): ReviewSession {
        require(limit in 1..100)
        val p = projection()
        val due = vocabulary.cards().filter { card ->
            val s = p.cards[card.id] ?: CardSchedule()
            card.id !in p.blockedCards && !s.paused && (s.due == null || s.due!! <= at)
        }.sortedWith(compareBy<VocabularyCard>({ p.cards[it.id]?.due ?: Instant.MIN }, { it.id }))
        return ReviewSession(due.filter(eligible).take(limit),due.size)
    }
    private fun event(stamp: EventStamp, kind: String, payload: JsonObject) = LearningEvent(stamp.eventId,stamp.entityId,
        stamp.deviceId,stamp.logicalTime,stamp.recordedAt,stamp.occurredAt,kind,payload)
    private fun append(cardId: String, e: LearningEvent): Boolean {
        require(vocabulary.cards().any { it.id == cardId }) { "REVIEW_CARD_MISSING" }
        e.validateEnvelope()
        val previous = progress.events()
        // A retry must reuse IDs and timestamps. B10 rejects conflicting UUID content atomically.
        if (previous.any { it.id == e.id }) return progress.append(e)
        val candidate = CardReviewReplay.rebuild(previous + e)
        require(cardId !in candidate.blockedCards) { "REVIEW_HISTORY_UNSUPPORTED: ${candidate.issues}" }
        require(previous.none { it.entityId == e.entityId && it.kind == "review_recorded" }) { "REVIEW_ENTITY_DUPLICATE" }
        return progress.append(e)
    }
    fun rate(cardId: String, grade: Int, stamp: EventStamp): Boolean {
        require(grade in 1..4 && stamp.occurredAt != null)
        val p = obj("card_id" to str(cardId), "attempt_id" to JsonNull, "grade" to JsonPrimitive(grade),
            "grade_origin" to str("user"), "algorithm_version" to str(ReviewConfiguration.algorithm),
            "parameters_version" to str(ReviewConfiguration.json), "replay_version" to str("b26-1"))
        return append(cardId,event(stamp,"review_recorded",p))
    }
    fun policy(cardId: String, operation: String, until: Instant?, stamp: EventStamp): Boolean = append(cardId,
        event(stamp,"fsrs_policy_changed",obj("card_id" to str(cardId),"version" to str("1"),
            "operation" to str(operation),"until" to (until?.toString()?.let(::str) ?: JsonNull),"zone" to str(ReviewConfiguration.zone),
            "replay_version" to str("b26-1"))))
}
