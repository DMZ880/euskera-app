package eu.euskera.prototype

import eu.euskera.prototype.evaluation.*

/** Own technical strings, not a lesson or an assertion of linguistic correctness.
 * Evidence below is hypothetical, ephemeral and must never become a content registry.
 */
internal object EvaluationFixtures {
    fun answer(id: String, vararg parts: String, context: Map<String, String> = emptyMap()) =
        DeclaredAnswer(ContentRef("technical.$id", "1.0.0"), parts.toList(), context)

    fun translation(closed: Boolean = true) = EvaluationContent(
        ContentRef("technical.translation", "1.0.0"), ResponseShape.Translation,
        listOf(answer("solution", "Kaixo!")), listOf(answer("variant", "Egun on.")), closedAnswerSet = closed
    )
    fun gap() = EvaluationContent(
        ContentRef("technical.gap", "1.0.0"), ResponseShape.Gap(listOf("slot1", "slot2")),
        listOf(answer("solution", "naiz", "zara")), listOf(answer("variant", "A", "B")), closedAnswerSet = true
    )
    fun ordering() = EvaluationContent(
        ContentRef("technical.ordering", "1.0.0"), ResponseShape.Ordering(listOf("ni1", "hemen1", "nago1")),
        listOf(answer("solution", "ni1", "hemen1", "nago1")),
        listOf(answer("variant", "hemen1", "ni1", "nago1")), closedAnswerSet = true
    )
    fun evidence(c: EvaluationContent) = EvaluationEvidence(DeterministicEvaluator.fingerprint(c),
        "hypothetical-test-only-admission", "hypothetical-reviewer", "hypothetical-test-only-competence", "hypothetical-test-only-review")
}
