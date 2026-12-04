package eu.euskera.prototype

import java.time.Duration
import java.time.Instant
import kotlin.math.*
import kotlinx.serialization.json.*

/* Kotlin port of ts-fsrs 4.1.0, FSRS-5 LongTermScheduler, fuzz=false.
 * Source and unmodified reference vectors: evidencias/b15/reference.
 * MIT License
 * Copyright (c) 2024 Open Spaced Repetition
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */
data class MemoryState(val stability: Double, val difficulty: Double, val lastReview: Instant,
    val due: Instant, val intervalDays: Int, val reps: Int, val lapses: Int)

/** Fixed general parameters, never optimized per learner. Configuration is persisted in full. */
object ReviewConfiguration {
    const val algorithm = "FSRS-5.0/ts-fsrs-4.1.0-long-term/kotlin-1"
    const val zone = "Europe/Madrid"
    val weights: List<Double> = listOf(0.4072,1.1829,3.1262,15.4722,7.2102,0.5316,1.0651,0.0234,1.616,
        0.1544,1.0824,1.9813,0.0953,0.2975,2.2042,0.2407,2.9466,0.5034,0.6567)
    val json: String = canonicalJson(obj("version" to str("b15-general-1"),
        "w" to JsonArray(weights.map(::JsonPrimitive)), "retention" to JsonPrimitive(0.90),
        "maximum_interval" to JsonPrimitive(36500), "enable_short_term" to JsonPrimitive(false),
        "enable_fuzz" to JsonPrimitive(false), "rounding" to str("ts-toFixed8/Math.round"),
        "elapsed_days" to str("floor-UTC-86400s"), "day_zone" to str(zone)))
}

/** Pure model: no clock, storage, UI, calendar timezone, network or random generator. */
class Fsrs5(weights: List<Double> = ReviewConfiguration.weights) {
    private val w = weights.toList().also { require(it.size == 19 && it.all(Double::isFinite)) }
    // ts-fsrs rounds each indicated intermediate with toFixed(8).
    private fun fixed(x: Double) = java.math.BigDecimal(x).setScale(8, java.math.RoundingMode.HALF_UP).toDouble()
    private fun difficulty(x: Double) = fixed(x).coerceIn(1.0,10.0)
    private fun initialDifficulty(g: Int) = difficulty(w[4] - exp((g-1)*w[5]) + 1)
    fun review(previous: MemoryState?, grade: Int, at: Instant): MemoryState {
        require(grade in 1..4) { "FSRS_GRADE" }
        require(previous == null || at >= previous.lastReview) { "FSRS_CLOCK_REVERSED" }
        val elapsed = previous?.let { Duration.between(it.lastReview,at).seconds / 86400 } ?: 0L
        val states = (1..4).map { g ->
            if (previous == null) max(w[g-1],0.1) to initialDifficulty(g)
            else {
                val s = previous.stability; val d = previous.difficulty
                val r = fixed((1 + (19.0/81)*elapsed/s).pow(-0.5))
                val nextS = if (g == 1) fixed(w[11]*d.pow(-w[12])*((s+1).pow(w[13])-1)*exp((1-r)*w[14]))
                    else fixed(s*(1+exp(w[8])*(11-d)*s.pow(-w[9])*(exp((1-r)*w[10])-1)*
                        (if (g==2) w[15] else 1.0)*(if (g==4) w[16] else 1.0)))
                val nextD = difficulty(fixed(w[7]*initialDifficulty(4)+(1-w[7])*(d-w[6]*(g-3))))
                nextS to nextD
            }
        }
        val intervals = states.map { floor(it.first+0.5).toInt().coerceIn(1,36500) }.toMutableList()
        // Official LongTermScheduler enforces increasing intervals across the four ratings.
        intervals[0] = min(intervals[0],intervals[1])
        for (i in 1..3) intervals[i] = max(intervals[i], intervals[i-1]+1)
        val (s,d) = states[grade-1]; val days = intervals[grade-1]
        check(s.isFinite() && s > 0 && d.isFinite()) { "FSRS_INVALID_STATE" }
        return MemoryState(s,d,at,at.plusSeconds(days*86400L),days,(previous?.reps ?: 0)+1,
            (previous?.lapses ?: 0)+if (previous != null && grade==1) 1 else 0)
    }
}
