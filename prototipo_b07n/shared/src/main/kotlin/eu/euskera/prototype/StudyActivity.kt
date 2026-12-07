package eu.euskera.prototype

import java.time.Duration
import java.time.Instant
import kotlinx.serialization.json.*

/** Local, deliberately conservative measurement. UI events carry no key, text or coordinates.
 * Only verified foreground heartbeat pairs are committed; a stalled/suspended clock never accrues.
 * No timer survives the composition. Closing/crashing loses uncommitted time, never adds time.
 */
class StudyActivityTracker(private var progress: ProgressRepository,
    private val clock: () -> Instant = Instant::now, private val monotonic: () -> Long = System::nanoTime) {
    private var enabled = false
    private var foreground = true
    private var lastSignal: Long? = null
    private var previous: Pair<Instant, Long>? = null
    private var segment: Pair<Instant, Instant>? = null
    private var pending: LearningEvent? = null
    var failure: String? = null; private set
    @Synchronized fun start() { enabled = true; lastSignal = null; previous = null }
    @Synchronized fun resetAfterDeletion(repository: ProgressRepository) {
        progress=repository; enabled=false; lastSignal=null; previous=null; segment=null; pending=null; failure=null
    }
    @Synchronized fun pause() { tick(); enabled = false; lastSignal = null; previous = null; flush() }
    @Synchronized fun foreground(value: Boolean) {
        // Never bridge the lifecycle boundary, including the time until a delayed callback.
        foreground = value; previous = null; lastSignal = null; flush()
    }
    @Synchronized fun signal() {
        if (!enabled || !foreground) return
        tick()
        lastSignal = monotonic()
        previous = clock().truncatedTo(java.time.temporal.ChronoUnit.MILLIS) to monotonic()
    }
    @Synchronized fun tick() {
        if (!enabled || !foreground) return
        val now = clock().truncatedTo(java.time.temporal.ChronoUnit.MILLIS); val nano = monotonic()
        val old = previous
        previous = now to nano
        val signal = lastSignal ?: return
        if (old == null) return
        val elapsed = (nano - old.second) / 1_000_000
        val wall = Duration.between(old.first, now).toMillis()
        if (elapsed !in 0..2500 || kotlin.math.abs(wall - elapsed) > 250) {
            flush(); lastSignal = null; previous = null; return
        }
        val remaining = 60_000 - (old.second - signal) / 1_000_000
        val duration = minOf(wall, remaining)
        if (duration > 0) {
            val end = old.first.plusMillis(duration)
            if (segment?.second != old.first) flush()
            segment = (segment?.first ?: old.first) to end
            if (Duration.between(segment!!.first, end).toMillis() >= 60_000) flush()
        }
        if (remaining <= elapsed) { flush(); lastSignal = null; previous = null }
    }
    @Synchronized fun flush() {
        try {
            pending?.let { progress.append(it); pending = null; failure = null }
            val range = segment ?: return
            val end = range.second.toString()
            val event = LearningEvent(uuid(), uuid(), DEVICE, (progress.events().maxOfOrNull { it.logicalTime } ?: -1) + 1,
                end, end, "study_active_interval", obj("version" to str("b19-1"),
                    "start" to str(range.first.toString()), "end" to str(end)))
            pending = event; segment = null
            progress.append(event); pending = null; failure = null
        } catch (_: Exception) {
            // Same UUID on retry. Fail closed: do not accumulate a second interval on failed IO.
            failure = "No se pudo guardar la medición. Pausada; puedes seguir estudiando."
            enabled = false; lastSignal = null; previous = null
        }
    }
    companion object { private const val DEVICE = "00000000-0000-4000-8000-000000000019" }
}

/** New kinds use the existing opaque B10 v1 envelope; older readers preserve them unchanged. */
object ProgressPanelEvents {
    val kinds = setOf("study_active_interval", "attempt_evaluation_retracted")
    fun validate(e: LearningEvent) {
        require(e.kind in kinds && e.schemaVersion == 1 && e.occurredAt != null)
        val p = e.payload
        require(p.string("version") == "b19-1")
        if (e.kind == "study_active_interval") {
            require(p.keys == setOf("version", "start", "end"))
            val start = Instant.parse(p.string("start")); val end = Instant.parse(p.string("end"))
            require(start.toString() == p.string("start") && end.toString() == p.string("end"))
            require(end.toString() == e.occurredAt && Duration.between(start, end).toMillis() in 1..62_500)
        } else {
            require(p.keys == setOf("version", "attempt_event_id"))
            require(java.util.UUID.fromString(p.string("attempt_event_id")).toString() == p.string("attempt_event_id"))
        }
    }
    fun retracted(events: List<LearningEvent>, at: Instant): Set<String> = events.filter {
        it.kind == "attempt_evaluation_retracted" && runCatching { validate(it); Instant.parse(it.occurredAt) <= at }.getOrDefault(false)
    }.mapNotNull { r -> events.singleOrNull { target -> target.id == r.payload.string("attempt_event_id") &&
        target.kind == "attempt_recorded" && target.occurredAt != null && Instant.parse(target.occurredAt) <= Instant.parse(r.occurredAt) }
        ?.id }.toSet() + ErrorObservationEvents.retractedAttempts(events, at)
}
