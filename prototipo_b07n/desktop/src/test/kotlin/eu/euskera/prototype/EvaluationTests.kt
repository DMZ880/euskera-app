package eu.euskera.prototype

import eu.euskera.prototype.evaluation.*
import java.io.File
import java.nio.file.Files
import java.util.Locale
import java.util.UUID
import kotlinx.serialization.json.*
import org.junit.Test
import kotlin.test.*

class EvaluationTests {
    private val f = EvaluationFixtures
    private fun evaluate(c: EvaluationContent, raw: String?, evidence: EvaluationEvidence? = f.evidence(c),
                         origin: ResponseOrigin = ResponseOrigin.USER) = DeterministicEvaluator.evaluate(c, raw, origin, evidence)
    private fun assertOutcome(c: EvaluationContent, raw: String?, expected: EvaluationOutcome) =
        assertEquals(expected, evaluate(c, raw).outcome, "response=$raw")
    private fun policy(c: EvaluationContent, p: TextComparison) = c.copy(rule = c.rule.copy(text = p))
    private fun literal(text: String) = f.translation().copy(solutions = listOf(f.answer("solution", text)), variants = emptyList())
    private val accepted = EvaluationOutcome.ACCEPTED
    private val rejected = EvaluationOutcome.REJECTED
    private val pending = EvaluationOutcome.NEEDS_REVIEW

    @Test fun translationsMatchOnlyDeclaredSolutionsAndVariants() {
        val c = f.translation()
        assertEquals(ContentRef("technical.solution", "1.0.0"), evaluate(c, "Kaixo!").matchedAnswer)
        assertEquals(ContentRef("technical.variant", "1.0.0"), evaluate(c, "Egun on.").matchedAnswer)
        listOf("Kaixo!", "Egun on.").forEach { assertOutcome(c, it, accepted) }
        listOf("Kaixo.", "kaixo!", "Kaixoo!", "Egun ona.", "Hola!", "Kaixo! Egun on.").forEach { assertOutcome(c, it, rejected) }
    }

    @Test fun gapPositionsCardinalityAndWholeDeclaredVariantsAreRespected() {
        val c = f.gap()
        listOf("[\"naiz\",\"zara\"]", "[\"A\",\"B\"]").forEach { assertOutcome(c, it, accepted) }
        listOf("[\"zara\",\"naiz\"]", "[\"naiz\",\"B\"]", "[\"naiz\"]", "[]",
            "[\"naiz\",\"zara\",\"x\"]", "[\"n aiz\",\"zara\"]").forEach { assertOutcome(c, it, rejected) }
    }

    @Test fun orderingAcceptsExplicitPermutationsWithoutSortingOrDroppingTokens() {
        val c = f.ordering()
        listOf("[\"ni1\",\"hemen1\",\"nago1\"]", "[\"hemen1\",\"ni1\",\"nago1\"]").forEach { assertOutcome(c, it, accepted) }
        listOf("[\"nago1\",\"ni1\",\"hemen1\"]", "[\"ni1\",\"hemen1\"]", "[\"ni1\",\"ni1\",\"nago1\"]",
            "[\"ni1\",\"hemen1\",\"NAGO1\"]").forEach { assertOutcome(c, it, rejected) }
    }

    @Test fun repeatedWordsUseDistinctOccurrenceIds() {
        val c = f.ordering().copy(shape = ResponseShape.Ordering(listOf("a1", "a2")),
            solutions = listOf(f.answer("solution", "a1", "a2")), variants = emptyList())
        assertOutcome(c, "[\"a1\",\"a2\"]", accepted)
        assertOutcome(c, "[\"a2\",\"a1\"]", rejected)
        assertOutcome(c, "a a", pending)
    }

    @Test fun unicodeExactAndNfcAreSeparateExplicitRules() {
        val c = literal("niño · é · ñ · 👩🏽‍💻")
        val decomposed = "nin\u0303o · e\u0301 · n\u0303 · 👩🏽‍💻"
        assertOutcome(c, decomposed, rejected)
        val nfc = policy(c, TextComparison(unicode = UnicodeMode.NFC))
        val result = evaluate(nfc, decomposed)
        assertEquals(accepted, result.outcome); assertEquals(decomposed, result.original)
        assertOutcome(nfc, "nino · e · n · 👩🏽‍💻", rejected)
        assertOutcome(policy(literal("Ａ"), TextComparison(unicode = UnicodeMode.NFC)), "A", rejected)
    }

    @Test fun asciiCaseFoldingRequiresOptInAndNeverFoldsOtherScripts() {
        val c = literal("Kaixo I Ñ")
        assertOutcome(c, "kaixo i Ñ", rejected)
        val folded = policy(c, TextComparison(case = CaseMode.ASCII_INSENSITIVE))
        assertOutcome(folded, "kaixo i Ñ", accepted)
        listOf("kaixo ı Ñ", "kaixo İ Ñ", "kaixo i ñ").forEach { assertOutcome(folded, it, rejected) }
    }

    @Test fun punctuationIsOnlyIgnoredByExactAsciiWhitelist() {
        val c = literal("Kaixo!")
        assertOutcome(c, "Kaixo", rejected)
        val configured = policy(c, TextComparison(ignoredPunctuation = setOf('!', '.')))
        assertOutcome(configured, "Kaixo.", accepted)
        listOf("Kaixo?", "Kaixo！", "Ka-ixo", "Kaixo " ).forEach { assertOutcome(configured, it, rejected) }
        assertOutcome(policy(c, TextComparison(ignoredPunctuation = setOf('x'))), "Kaio!", pending)
        assertOutcome(policy(c, TextComparison(ignoredPunctuation = setOf('ñ'))), "Kaixo!", pending)
    }

    @Test fun spacesTabsNewlinesAndInvisibleCharactersArePreserved() {
        val c = literal("Kaixo mundua")
        listOf(" Kaixo mundua", "Kaixo mundua ", "Kaixo  mundua", "Kaixo\tmundua", "Kaixo\nmundua",
            "Kaixo\u00a0mundua", "Kaixo\u200b mundua").forEach { assertOutcome(c, it, rejected) }
        val trim = policy(c, TextComparison(spaces = SpaceMode.TRIM_ASCII_SPACE))
        assertOutcome(trim, "  Kaixo mundua  ", accepted)
        listOf("Kaixo  mundua", "\tKaixo mundua", "\u00a0Kaixo mundua").forEach { assertOutcome(trim, it, rejected) }
    }

    @Test fun normalizationAppliesPerGapNeverAcrossSlotBoundaries() {
        val c = f.gap().copy(solutions = listOf(f.answer("solution", "Ñ", "Kaixo!")), variants = emptyList())
        val normalized = policy(c, TextComparison(unicode = UnicodeMode.NFC, case = CaseMode.ASCII_INSENSITIVE,
            spaces = SpaceMode.TRIM_ASCII_SPACE, ignoredPunctuation = setOf('!')))
        val raw = " [ \"N\\u0303\", \" kaixo \" ] "
        assertOutcome(normalized, raw, accepted); assertEquals(raw, evaluate(normalized, raw).original)
        assertOutcome(normalized, "[\"ÑKaixo!\"]", rejected)
        assertOutcome(normalized, "[\"n\",\"kaixo\"]", rejected)
    }

    @Test fun nearMissesAreNeverAcceptedBySimilarity() {
        val c = literal("etxean nago")
        listOf("etxeak nago", "etxean dago", "etxen nago", "etxean nagoa", "etxean-nago").forEach { assertOutcome(c, it, rejected) }
    }

    @Test fun constraintsUseReviewedContextAndCannotBeInferredFromStudentText() {
        val c = literal("Kaixo!").copy(context = mapOf("register" to "formal"),
            variants = listOf(f.answer("variant", "Aupa!", context = mapOf("register" to "informal"))))
        assertOutcome(c, "Kaixo!", accepted); assertOutcome(c, "Aupa!", rejected)
        assertOutcome(c.copy(context = mapOf("register" to "informal")), "Aupa!", accepted)
        assertOutcome(c.copy(context = emptyMap()), "Aupa!", pending)
        assertOutcome(c.copy(variants = listOf(c.variants!!.single().copy(unsupportedConstraints = listOf("restricción en prosa")))), "Kaixo!", pending)
    }

    @Test fun noApplicableSolutionIsUndecidableEvenWithMatchingVariant() {
        val c = f.translation().copy(context = mapOf("focus" to "b"),
            solutions = listOf(f.answer("solution", "Kaixo!", context = mapOf("focus" to "a"))))
        assertEquals("no_applicable_solution", evaluate(c, "Egun on.").reason)
        assertOutcome(c, "Egun on.", pending)
    }

    @Test fun openTranslationListsLeaveNonMatchesPending() {
        val c = f.translation(closed = false)
        assertOutcome(c, "Kaixo!", accepted); assertOutcome(c, "Egun on.", accepted)
        assertEquals("open_set_non_match", evaluate(c, "Kaixo.").reason)
        assertOutcome(c, "Kaixo.", pending)
    }

    @Test fun missingSolutionsOrVariantsNeverCreateAnAnswer() {
        val c = f.translation()
        assertEquals("missing_solutions", evaluate(c.copy(solutions = emptyList()), "Kaixo!").reason)
        assertEquals("missing_variants", evaluate(c.copy(variants = null), "Kaixo!").reason)
        assertOutcome(c.copy(variants = emptyList()), "Kaixo!", accepted)
    }

    @Test fun missingCompetenceAdmissionOrReviewEvidenceAlwaysLeavesPending() {
        val c = f.translation(); val good = f.evidence(c)
        listOf(null, good.copy(admissionEvidenceRef = ""), good.copy(reviewerId = ""),
            good.copy(competenceEvidenceRef = ""), good.copy(reviewEvidenceRef = "")).forEach { e ->
            assertEquals(pending, evaluate(c, "Kaixo!", e).outcome)
            assertEquals(pending, evaluate(c, "wrong", e).outcome)
        }
    }

    @Test fun approvalIsBoundToAllBytesContextConstraintsRulesAndVersions() {
        val c = f.translation(); val old = f.evidence(c)
        listOf(c.copy(exercise = c.exercise.copy(version = "1.0.1")), c.copy(context = mapOf("focus" to "a")),
            c.copy(rule = c.rule.copy(text = TextComparison(unicode = UnicodeMode.NFC))), c.copy(closedAnswerSet = false),
            c.copy(variants = listOf(f.answer("variant", "Changed"))),
            c.copy(solutions = listOf(c.solutions.single().copy(requiredContext = mapOf("focus" to "a"))), context = mapOf("focus" to "a"))
        ).forEach { changed -> assertEquals(pending, evaluate(changed, "Kaixo!", old).outcome) }
    }

    @Test fun unknownRuleIdOrVersionDoesNotFallBack() {
        val c = f.translation()
        listOf(c.copy(rule = c.rule.copy(id = "future")), c.copy(rule = c.rule.copy(version = "1.0.1"))).forEach {
            val r = evaluate(it, "Kaixo!")
            assertEquals(pending, r.outcome); assertEquals("unsupported_rule", r.reason)
            assertEquals(JsonNull, Json.parseToJsonElement(r.traceJson).jsonObject["applied_rule_version"])
        }
    }

    @Test fun invalidShapesReferencesAndAnswerDataNeedReview() {
        val c = f.gap()
        listOf(c.copy(shape = ResponseShape.Gap(listOf("same", "same"))),
            c.copy(shape = ResponseShape.Gap(emptyList())), c.copy(exercise = ContentRef("", "1")),
            c.copy(solutions = listOf(f.answer("solution", "one"))),
            c.copy(variants = listOf(c.solutions.single())),
            c.copy(variants = listOf(f.answer("variant", "", "x")))
        ).forEach { assertOutcome(it, "[\"naiz\",\"zara\"]", pending) }
        assertOutcome(f.ordering().copy(variants = listOf(f.answer("variant", "ni1", "ni1", "nago1"))), "[]", pending)
        assertOutcome(policy(f.ordering(), TextComparison(unicode = UnicodeMode.NFC)), "[]", pending)
    }

    @Test fun nullEmptyAndIncompleteResponsesRemainPendingWithExactOriginals() {
        listOf(null, "", " ", "\t").forEach { raw ->
            val r = evaluate(f.translation(), raw)
            assertEquals(pending, r.outcome); assertEquals(raw, r.original)
        }
        assertOutcome(f.gap(), "[\"naiz\",\"\"]", pending)
    }

    @Test fun malformedJsonWrongTypesAndDeepInputsNeverBecomeGrades() {
        listOf("naiz zara", "null", "{}", "[1,2]", "[true,null]", "[[\"x\"]]", "[\"naiz\",]",
            "[\"naiz\",\"zara\"] trailing", "[".repeat(1500) + "]".repeat(1500),
            "[" + List(129) { "\"x\"" }.joinToString(",") + "]").forEach { assertOutcome(f.gap(), it, pending) }
        assertOutcome(literal("[not JSON]"), "[not JSON]", accepted)
    }

    @Test fun escapedJsonStringsAreDecodedWithoutLosingOriginalRepresentation() {
        val c = f.gap().copy(solutions = listOf(f.answer("solution", "[a]", "a\"b\\c")), variants = emptyList())
        val raw = "[\"[a]\", \"a\\\"b\\\\c\"]"
        assertOutcome(c, raw, accepted); assertEquals(raw, evaluate(c, raw).original)
    }

    @Test fun malformedUtf16AndOversizedInputsArePreservedPending() {
        listOf("\ud800", "\udc00", "a".repeat(4097)).forEach { raw ->
            val r = evaluate(f.translation(), raw)
            assertEquals(pending, r.outcome); assertEquals(raw, r.original)
        }
        assertOutcome(f.gap(), "[\"\\ud800\",\"zara\"]", pending)
        assertOutcome(literal("\ud800"), "x", pending)
    }

    @Test fun destructivePolicyCannotAcceptAnEmptyNormalizedAnswer() {
        val p = TextComparison(ignoredPunctuation = setOf('!'))
        assertOutcome(policy(literal("!"), p), "!", pending)
        assertOutcome(policy(literal("Kaixo!"), p), "!!!", pending)
    }

    @Test fun asrAiAndUnknownOriginsRequireHumanConfirmation() {
        val c = f.translation()
        listOf(ResponseOrigin.ASR, ResponseOrigin.AI, ResponseOrigin.UNKNOWN).forEach {
            assertEquals(pending, evaluate(c, "Kaixo!", origin = it).outcome)
        }
        assertEquals(accepted, evaluate(c, "Kaixo!", origin = ResponseOrigin.HUMAN_CONFIRMED).outcome)
    }

    @Test fun repetitionAndLocaleChangesKeepResultAndTraceIdentical() {
        val c = policy(literal("KAIXO I"), TextComparison(case = CaseMode.ASCII_INSENSITIVE))
        val first = evaluate(c, "kaixo i")
        repeat(50) { assertEquals(first, evaluate(c, "kaixo i")) }
        val previous = Locale.getDefault()
        try { Locale.setDefault(Locale.forLanguageTag("tr-TR")); assertEquals(first, evaluate(c, "kaixo i")) }
        finally { Locale.setDefault(previous) }
        val trace = Json.parseToJsonElement(first.traceJson).jsonObject
        assertEquals("1.0.0", trace.string("engine_version")); assertEquals("1.0.0", trace.string("applied_rule_version"))
    }

    @Test fun mapInsertionOrderDoesNotChangeFingerprintOrTrace() {
        val c = f.translation().copy(context = linkedMapOf("b" to "2", "a" to "1"))
        val reordered = c.copy(context = linkedMapOf("a" to "1", "b" to "2"))
        assertEquals(DeterministicEvaluator.fingerprint(c), DeterministicEvaluator.fingerprint(reordered))
        assertEquals(evaluate(c, "Kaixo!"), evaluate(reordered, "Kaixo!"))
    }

    @Test fun resultTraceIsAnImmutableSnapshotOfMutableCallerCollections() {
        val punctuation = mutableSetOf('!')
        val c = policy(f.translation(), TextComparison(ignoredPunctuation = punctuation))
        val r = evaluate(c, "Kaixo!"); val trace = r.traceJson
        punctuation.add('?')
        assertEquals(trace, r.traceJson)
        assertNotEquals(DeterministicEvaluator.fingerprint(c), Json.parseToJsonElement(trace).jsonObject.string("definition_sha256"))
    }

    @Test fun b10BridgePersistsOriginalOutcomeRuleVersionAndReplayWithoutReevaluation() {
        val root = Files.createTempDirectory("euskera-b11-").toFile()
        val directory = File(root, "db")
        val c = policy(literal("niño"), TextComparison(unicode = UnicodeMode.NFC))
        val results = listOf(evaluate(c, "nin\u0303o"), evaluate(c, "nino"), evaluate(c, "niño", evidence = null))
        fun id(s: String) = UUID.nameUUIDFromBytes(s.toByteArray()).toString()
        val events = results.mapIndexed { i, r -> LearningEvent(id("b11-event$i"), id("b11-attempt$i"), id("b11-device"),
            i.toLong(), "2026-12-03T10:00:00Z", "2026-12-03T10:00:00Z", "attempt_recorded", r.toAttemptPayload()) }
        try {
            Store(directory).use { store ->
                val repo = SqliteProgressRepository(store)
                events.forEach { assertTrue(repo.append(it)); assertFalse(repo.append(it)) }
                assertEquals(listOf("accepted", "rejected", "needs_review"), repo.state().attempts.map { it.outcome })
                assertEquals(results.map { it.original }, repo.state().attempts.map { it.original })
            }
            Store(directory).use { store ->
                val repo = SqliteProgressRepository(store)
                assertEquals(events, repo.events())
                assertEquals(repo.state(), repo.rebuild())
                repo.events().forEachIndexed { i, event -> assertEquals(results[i].traceJson, event.payload.string("evaluation_ref")) }
            }
        } finally { root.deleteRecursively() }
    }
}
