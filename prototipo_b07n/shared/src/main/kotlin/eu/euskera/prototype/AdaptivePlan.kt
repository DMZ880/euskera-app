package eu.euskera.prototype

import java.time.Duration
import java.time.Instant
import kotlin.math.pow

data class PlanActivity(val id: String, val title: String, val skills: Set<String>, val prerequisites: Set<String>, val metadata: Boolean)
data class PlanEvidence(val id: String, val activityId: String, val taskId: String, val contextId: String,
    val skills: Set<String>, val at: Instant, val outcome: String, val independent: Boolean,
    val transfer: Boolean, val confirmed: Boolean, val logicalTime: Long = 0, val deviceId: String = "", val eventId: String = "",
    val mapped: Boolean = true, val retracted: Boolean = false)
data class SkillEvidence(val skill: String, val accepted: Int, val rejected: Int, val pending: Int,
    val assistedOrUnknown: Int, val occasions: Int, val weightedAccuracy: Double?, val ready: Boolean)
data class PlanChoice(val activityId: String, val title: String, val reason: String)
data class AdaptivePlan(val at: Instant, val choices: List<PlanChoice>, val evidence: Map<String, List<SkillEvidence>>,
    val diagnostics: List<String>, val dueCards: Int,
    val levelMessage: String = "Sin nivel asignado: hace falta una evaluación nueva y admisible. Mientras tanto, puedes practicar.")

/** Provisional product policy v1. Pure: the caller supplies the reference instant and all evidence.
 * One occasion spans 24h from its first observation; at most the FIRST task attempt counts.
 * Weight halves every 30 days. Readiness requires two recent >=80% occasions AND later novel transfer.
 * This is neither a CEFR assessment nor an unlocking mechanism.
 */
object AdaptivePlanner {
    private val order = compareBy<PlanEvidence>({ it.at }, { it.logicalTime }, { it.deviceId }, { it.eventId }, { it.id })
    fun calculate(activities: List<PlanActivity>, observations: List<PlanEvidence>, at: Instant,
        dueCards: Int = 0, focus: String? = null): AdaptivePlan {
        val items = activities.sortedBy { it.id }
        require(items.map { it.id }.distinct().size == items.size)
        val byId = items.associateBy { it.id }
        val diagnostics = sortedSetOf<String>()
        // Conflicting evidence is excluded, never selected according to input arrival order.
        val events = observations.groupBy { it.id }.toSortedMap().values.mapNotNull { copies ->
            if (copies.distinct().size != 1) { diagnostics.add("Evidencia en conflicto: ${copies.first().id}"); null }
            else copies.first().takeIf { it.at <= at }
        }.sortedWith(order)
        val invalid = mutableSetOf<String>()
        val graphValidity = mutableMapOf<String, Boolean>()
        fun validGraph(id: String, path: Set<String>): Boolean {
            if (id in path) return false
            graphValidity[id]?.let { return it }
            val activity = byId[id] ?: return false
            return activity.prerequisites.all { validGraph(it, path + id) }.also { graphValidity[id] = it }
        }
        items.forEach { if (!validGraph(it.id, emptySet())) { invalid.add(it.id); diagnostics.add("Grafo incompleto o cíclico: ${it.title}; evidencia insuficiente.") } }
        val reports = items.associate { activity -> activity.id to activity.skills.sorted().map { skill ->
            val all = events.filter { it.activityId == activity.id && skill in it.skills }
            val occasions = mutableListOf<MutableList<PlanEvidence>>()
            all.forEach { e ->
                if (occasions.isEmpty() || Duration.between(occasions.last().first().at, e.at).seconds >= 86400) occasions.add(mutableListOf())
                occasions.last().add(e)
            }
            fun decided(e: PlanEvidence) = e.confirmed && e.independent && e.mapped && e.outcome in setOf("accepted", "rejected")
            fun weight(e: PlanEvidence) = 0.5.pow(Duration.between(e.at, at).seconds.toDouble() / (30.0 * 86400))
            val firsts = occasions.map { occasion -> occasion.distinctBy { it.taskId } }
            val counted = firsts.flatten().filter(::decided)
            val regularOccasions = firsts.map { occasion -> occasion.filter { !it.transfer && decided(it) } }.filter { it.isNotEmpty() }
            val successful = regularOccasions.takeLast(2).mapNotNull { regular ->
                if (regular.isNotEmpty() && regular.all { weight(it) >= 0.5 } &&
                    regular.count { it.outcome == "accepted" }.toDouble() / regular.size >= 0.8) regular else null
            }.fold(mutableListOf<List<PlanEvidence>>()) { separate, occasion ->
                if (separate.isEmpty() || Duration.between(separate.last().last().at, occasion.first().at).seconds >= 86400) separate.add(occasion)
                separate
            }
            // Freshness and distinct tasks/contexts are explicit; a REVIEW phase alone proves nothing.
            val transfer = all.any { e ->
                e.transfer && decided(e) && e.outcome == "accepted" && weight(e) >= 0.5 &&
                    events.firstOrNull { it.taskId == e.taskId && it.activityId.substringBefore("/unit/") == activity.id.substringBefore("/unit/") }?.id == e.id &&
                    successful.count { occasion -> occasion.last().at < e.at && occasion.all { it.taskId != e.taskId && it.contextId != e.contextId } } >= 2
            }
            val denominator = counted.sumOf(::weight)
            SkillEvidence(skill, all.count { it.confirmed && it.outcome == "accepted" }, all.count { it.confirmed && it.outcome == "rejected" },
                all.count { !it.confirmed || it.outcome == "needs_review" }, all.count { !it.independent }, successful.size,
                if (denominator == 0.0) null else counted.filter { it.outcome == "accepted" }.sumOf(::weight) / denominator,
                activity.metadata && activity.id !in invalid && successful.size >= 2 && transfer)
        } }
        fun ready(id: String) = reports[id]?.let { it.isNotEmpty() && it.all { s -> s.ready } } == true
        val choices = items.map { item ->
            val own = events.filter { it.activityId == item.id }
            val latest = own.lastOrNull { it.confirmed && it.independent && it.mapped && it.outcome in setOf("accepted", "rejected") && Duration.between(it.at, at).seconds <= 30L * 86400 }
            val missing = item.prerequisites.filterNot(::ready).sorted()
            val reason = when {
                !item.metadata || item.id in invalid || item.skills.isEmpty() -> "Evidencia insuficiente: faltan metadatos o referencias válidas. Puedes practicar sin bloqueo."
                missing.isNotEmpty() -> "Conviene practicar antes: ${missing.joinToString { byId[it]?.title ?: it }}. Es una recomendación; puedes elegir esta actividad."
                latest?.outcome == "rejected" -> "Reforzar: hay un intento independiente rechazado y confirmado. Los pendientes no cuentan como errores."
                ready(item.id) -> "Umbral provisional alcanzado en las destrezas declaradas: dos ocasiones y transferencia confirmada. Practica o busca una evaluación nueva; no acredita nivel."
                latest?.outcome == "accepted" -> "Continuar: hay evidencia independiente aceptada. Aún falta completar dos ocasiones separadas y transferencia nueva."
                own.any { it.confirmed && it.independent && it.mapped } -> "Evidencia antigua: pierde la mitad de su peso cada 30 días. Conviene obtener una muestra nueva."
                own.any { !it.mapped } -> "Evidencia insuficiente: falta vincular la tarea a los metadatos del plan. Su resultado se conserva."
                own.any { !it.confirmed || it.outcome == "needs_review" } -> "Evidencia insuficiente: hay tareas pendientes de revisión. No suman ni restan y puedes continuar."
                own.any { !it.independent } -> "Evidencia insuficiente: práctica con ayudas o ayudas desconocidas. Prueba de forma independiente cuando puedas."
                else -> "Evidencia insuficiente: aún no hay intentos admisibles. Empieza por esta práctica."
            }
            val priority = when { focus != null && focus in item.skills -> 0; latest?.outcome == "rejected" -> 1; !ready(item.id) && missing.isEmpty() && latest == null -> 2; !ready(item.id) -> 3; else -> 4 }
            priority to PlanChoice(item.id, item.title, reason)
        }.sortedWith(compareBy({ it.first }, { it.second.activityId })).map { it.second }
        return AdaptivePlan(at, choices, reports, diagnostics.toList(), dueCards.coerceAtLeast(0))
    }
}
