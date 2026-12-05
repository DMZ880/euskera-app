package eu.euskera.prototype

import java.time.*
import kotlinx.serialization.json.*

data class ObservedRate(val successes: Int, val samples: Int) {
    // Product display floor, not a confidence interval or a calibrated mastery threshold.
    val fraction: Double? get() = if (samples >= 5) successes.toDouble() / samples else null
}
data class ProgressSkill(val skill: String, val availableTasks: Int, val practicedTasks: Int,
    val attempts: Int, val recentIndependent: Int, val assistedOrUnknown: Int, val pending: Int,
    val rejected: Int, val retracted: Int, val repeated: Int, val transfer: ObservedRate, val lastAt: Instant?)
data class ProgressDashboard(val from: Instant, val at: Instant, val zone: String,
    val activeByDate: Map<LocalDate, Long>, val measuredIntervals: Int, val observedRecall: ObservedRate,
    val predictionSamples: Int, val meanPrediction: Double?, val skills: List<ProgressSkill>,
    val assessment: AssessmentReport?, val unmappedAttempts: Int)

/** Deterministic local projection. Never uses the distance between attempts as study time.
 * Period [at-30*86400s, at]; civil dates only split measured intervals (DST aware).
 */
object ProgressDashboardProjection {
    fun calculate(events: List<LearningEvent>, observations: List<PlanEvidence>, activities: Map<String, Set<String>>,
        at: Instant, zone: ZoneId, assessment: AssessmentReport? = null): ProgressDashboard {
        val state = LearningReplay.rebuild(events)
        val unique = events.distinctBy { it.id }
        val from = at.minusSeconds(30L * 86400)
        val intervals = unique.filter { it.kind == "study_active_interval" && runCatching { ProgressPanelEvents.validate(it) }.isSuccess }
            .map { maxOf(from, Instant.parse(it.payload.string("start"))) to minOf(at, Instant.parse(it.payload.string("end"))) }
            .filter { it.first < it.second }.sortedBy { it.first }
        val merged = mutableListOf<Pair<Instant, Instant>>()
        intervals.forEach { r ->
            val last = merged.lastOrNull()
            if (last != null && r.first <= last.second) merged[merged.lastIndex] = last.first to maxOf(last.second, r.second)
            else merged.add(r)
        }
        val days = sortedMapOf<LocalDate, Long>()
        merged.forEach { r ->
            var start = r.first
            while (start < r.second) {
                val date = start.atZone(zone).toLocalDate()
                val end = minOf(r.second, date.plusDays(1).atStartOfDay(zone).toInstant())
                days[date] = (days[date] ?: 0) + Duration.between(start, end).toMillis()
                start = end
            }
        }
        val reviews = state.reviews.associateBy { it.eventId }
        val previous = mutableMapOf<String, Instant>()
        var recalled = 0; var samples = 0
        val currentEvents = unique.filter { it.occurredAt?.let(Instant::parse)?.let { time -> time <= at } != false }
        val projection = CardReviewReplay.rebuild(currentEvents)
        currentEvents.sortedWith(compareBy({ it.occurredAt?.let(Instant::parse) }, { it.logicalTime }, { it.deviceId }, { it.id })).forEach { e ->
            val r = reviews[e.id] ?: return@forEach
            if (r.issues.isNotEmpty() || r.algorithmVersion != ReviewConfiguration.algorithm || r.parametersVersion != ReviewConfiguration.json ||
                r.cardId in projection.blockedCards) return@forEach
            val time = Instant.parse(e.occurredAt)
            val prior = previous.put(requireNotNull(r.cardId), time)
            if (prior != null && Duration.between(prior, time).seconds >= 86400 && time >= from) {
                samples++; if (requireNotNull(r.grade) > 1) recalled++
            }
        }
        val predictions = projection.cards.filterKeys { it !in projection.blockedCards }.values.mapNotNull { it.memory }.map { m ->
            val elapsed = Duration.between(m.lastReview, at).seconds / 86400
            kotlin.math.exp(-0.5 * kotlin.math.ln(1.0 + (19.0 / 81) * elapsed / m.stability))
        }
        val effective = observations.groupBy { it.id }.values.filter { it.distinct().size == 1 }.map { it.first() }
            .filter { it.at <= at }.sortedWith(compareBy({ it.at }, { it.logicalTime }, { it.deviceId }, { it.eventId }))
        val linked = effective.map { it.eventId }.toSet()
        val byId = unique.associateBy { it.id }
        val unlinked = state.attempts.filter { it.eventId !in linked &&
            byId.getValue(it.eventId).occurredAt?.let(Instant::parse)?.let { time -> time <= at } != false }
        fun identity(e: PlanEvidence) = e.activityId.substringBefore("@") + "/" + e.taskId
        val firsts = effective.distinctBy(::identity).map { it.id }.toSet()
        val skills = AssessmentService.SKILLS.map { skill ->
            val all = effective.filter { skill in it.skills }
            val recent = all.filter { it.at >= from }
            fun decided(e: PlanEvidence) = e.confirmed && !e.retracted && e.independent && e.mapped && e.outcome in setOf("accepted", "rejected")
            val transfer = recent.filter { e -> e.transfer && e.id in firsts && decided(e) &&
                effective.none { prior -> prior.at < e.at && prior.activityId.substringBefore("@") == e.activityId.substringBefore("@") && prior.contextId == e.contextId } && unlinked.none { a ->
                val time = unique.single { it.id == a.eventId }.occurredAt?.let(Instant::parse)
                time == null || time <= e.at
            } }
            val tasks = activities.filterValues { skill in it }.keys
            ProgressSkill(skill, tasks.size, all.filter { it.mapped }.map(::identity).distinct().size,
                recent.size, recent.count(::decided), recent.count { !it.independent },
                recent.count { !it.confirmed || it.outcome == "needs_review" || it.retracted },
                recent.count { it.confirmed && !it.retracted && it.outcome == "rejected" }, recent.count { it.retracted },
                recent.count { it.id !in firsts }, ObservedRate(transfer.count { it.outcome == "accepted" }, transfer.size), all.maxOfOrNull { it.at })
        }
        return ProgressDashboard(from, at, zone.id, days, intervals.size, ObservedRate(recalled, samples), predictions.size,
            predictions.takeIf { it.isNotEmpty() }?.average(), skills, assessment, unlinked.size)
    }
}

class ProgressDashboardService(private val progress: ProgressRepository, private val plan: AdaptivePlanService,
    private val assessment: AssessmentService? = null) {
    fun calculate(at: Instant, zone: ZoneId = ReviewCalendar.zone): Pair<ProgressDashboard, AvailablePlan> {
        val events = progress.events()
        val available = plan.calculate(at, history = events)
        val tasks = available.lessons.flatMap { (id, l) -> l.planning?.tasks.orEmpty().map { task ->
            (id.substringBefore("@") + "/" + task.taskId) to l.skillsByStep[task.stepId].orEmpty()
        } }.groupBy({ it.first }, { it.second }).mapValues { it.value.flatten().toSet() }
        return ProgressDashboardProjection.calculate(events, available.observations, tasks, at, zone, assessment?.report(at, events)) to available
    }
    /** A personal dispute withdraws evidence only; it cannot confirm errors or change B11's result. */
    fun retract(eventId: String, at: Instant) {
        val previous = progress.events()
        require(previous.any { it.id == eventId && it.kind == "attempt_recorded" && it.occurredAt != null && Instant.parse(it.occurredAt) <= at })
        if (eventId in ProgressPanelEvents.retracted(previous, at)) return
        val time = at.toString()
        progress.append(LearningEvent(uuid(), uuid(), "00000000-0000-4000-8000-000000000019",
            (previous.maxOfOrNull { it.logicalTime } ?: -1) + 1, time, time, "attempt_evaluation_retracted",
            obj("version" to str("b19-1"), "attempt_event_id" to str(eventId))))
    }
}
