package eu.euskera.prototype

/** One run of text in a compared answer; [changed] marks what differs from the other side. */
data class DiffPiece(val text: String, val changed: Boolean)

/** [changes] pairs what the learner wrote with what the contrasted answer has instead ("" when one side has nothing). */
data class AnswerComparison(val learner: List<DiffPiece>, val reference: List<DiffPiece>, val changes: List<Pair<String, String>>) {
    val learnerText get() = learner.joinToString("") { it.text }
    val referenceText get() = reference.joinToString("") { it.text }
    /** Plain-language summary for screen readers and the Windows checks. */
    fun describe(): String = "Tu respuesta: $learnerText. Respuesta contrastada: $referenceText. " +
        if (changes.isEmpty()) "Solo cambian espacios o mayúsculas." else "Cambia: " + changes.joinToString("; ") { (a, b) ->
            when { a.isEmpty() -> "falta «$b»"; b.isEmpty() -> "sobra «$a»"; else -> "«$a» → «$b»" }
        } + "."
}

/**
 * Shows what changes between a learner's answer and a declared answer. Display only: it never decides whether an
 * answer is accepted (that is DeterministicEvaluator's job) and it reads no rule of its own into the language.
 * Words are compared first; a word replaced by a similar one (an accent, one letter) is marked letter by letter.
 */
object AnswerDiff {
    private val token = Regex("""\s+|[\p{L}\p{M}\p{N}'’-]+|[^\s]""")

    private fun key(s: String, ignoreAsciiCase: Boolean): String {
        val n = nfc(s)
        return if (!ignoreAsciiCase) n else n.map { if (it in 'A'..'Z') it + 32 else it }.joinToString("")
    }
    private fun tokens(s: String) = token.findAll(nfc(s)).map { it.value }.toList()
    private fun words(s: String) = tokens(s).filter { it.isNotBlank() }

    private fun <T> distance(a: List<T>, b: List<T>, same: (T, T) -> Boolean): Int {
        var prev = IntArray(b.size + 1) { it }
        for (i in 1..a.size) {
            val cur = IntArray(b.size + 1); cur[0] = i
            for (j in 1..b.size) cur[j] = minOf(prev[j] + 1, cur[j - 1] + 1, prev[j - 1] + if (same(a[i - 1], b[j - 1])) 0 else 1)
            prev = cur
        }
        return prev[b.size]
    }

    /** The declared answer nearest to [answer]: fewest different words, then fewest different letters. */
    fun closest(answer: String, references: List<String>, ignoreAsciiCase: Boolean = true): String? {
        val mine = words(answer).map { key(it, ignoreAsciiCase) }
        return references.filter { it.isNotBlank() }.minWithOrNull(compareBy<String>(
            { distance(mine, words(it).map { w -> key(w, ignoreAsciiCase) }) { x, y -> x == y } },
            { distance(key(answer, ignoreAsciiCase).toList(), key(it, ignoreAsciiCase).toList()) { x, y -> x == y } }))
    }

    private enum class Op { SAME, DEL, INS }

    /** Longest common subsequence alignment of two sequences. */
    private fun <T> align(a: List<T>, b: List<T>, same: (T, T) -> Boolean): List<Pair<Op, Int>> {
        val n = a.size; val m = b.size
        val l = Array(n + 1) { IntArray(m + 1) }
        for (i in n - 1 downTo 0) for (j in m - 1 downTo 0)
            l[i][j] = if (same(a[i], b[j])) l[i + 1][j + 1] + 1 else maxOf(l[i + 1][j], l[i][j + 1])
        val ops = mutableListOf<Pair<Op, Int>>()
        var i = 0; var j = 0
        while (i < n || j < m) when {
            i < n && j < m && same(a[i], b[j]) -> { ops += Op.SAME to i; i++; j++ }
            j < m && (i == n || l[i][j + 1] >= l[i + 1][j]) -> { ops += Op.INS to j; j++ }
            else -> { ops += Op.DEL to i; i++ }
        }
        return ops
    }

    /** Per-character marks of [a] against [b] (true = differs). */
    private fun charMarks(a: String, b: String, ignoreAsciiCase: Boolean): Pair<BooleanArray, BooleanArray> {
        val ka = key(a, ignoreAsciiCase).toList(); val kb = key(b, ignoreAsciiCase).toList()
        val ma = BooleanArray(a.length) { true }; val mb = BooleanArray(b.length) { true }
        if (ka.size != a.length || kb.size != b.length) return ma to mb
        var i = 0; var j = 0
        for ((op, _) in align(ka, kb) { x, y -> x == y }) when (op) {
            Op.SAME -> { ma[i++] = false; mb[j++] = false }
            Op.DEL -> i++
            Op.INS -> j++
        }
        return ma to mb
    }
    private fun similar(a: String, b: String, ignoreAsciiCase: Boolean): Boolean {
        val d = distance(key(a, ignoreAsciiCase).toList(), key(b, ignoreAsciiCase).toList()) { x, y -> x == y }
        return d <= maxOf(1, minOf(a.length, b.length) / 3)
    }

    fun compare(answer: String, reference: String, ignoreAsciiCase: Boolean = true): AnswerComparison {
        val ta = tokens(answer); val tb = tokens(reference)
        val wa = ta.indices.filter { ta[it].isNotBlank() }; val wb = tb.indices.filter { tb[it].isNotBlank() }
        val ops = align(wa.map { key(ta[it], ignoreAsciiCase) }, wb.map { key(tb[it], ignoreAsciiCase) }) { x, y -> x == y }
        // Marks per character of each token; spaces stay unmarked.
        val markA = ta.map { BooleanArray(it.length) }; val markB = tb.map { BooleanArray(it.length) }
        val changes = mutableListOf<Pair<String, String>>()
        var k = 0
        while (k < ops.size) {
            if (ops[k].first == Op.SAME) { k++; continue }
            val dels = mutableListOf<Int>(); val ins = mutableListOf<Int>()
            while (k < ops.size && ops[k].first != Op.SAME) {
                if (ops[k].first == Op.DEL) dels += wa[ops[k].second] else ins += wb[ops[k].second]; k++
            }
            changes += dels.joinToString(" ") { ta[it] } to ins.joinToString(" ") { tb[it] }
            for (p in 0 until maxOf(dels.size, ins.size)) {
                val x = dels.getOrNull(p); val y = ins.getOrNull(p)
                if (x != null && y != null && dels.size == ins.size && similar(ta[x], tb[y], ignoreAsciiCase)) {
                    val (ma, mb) = charMarks(ta[x], tb[y], ignoreAsciiCase)
                    ma.copyInto(markA[x]); mb.copyInto(markB[y])
                } else {
                    x?.let { markA[it].fill(true) }; y?.let { markB[it].fill(true) }
                }
            }
        }
        fun pieces(t: List<String>, marks: List<BooleanArray>): List<DiffPiece> {
            val out = mutableListOf<DiffPiece>()
            t.forEachIndexed { i, s -> s.forEachIndexed { c, ch ->
                val changed = marks[i][c]
                if (out.isNotEmpty() && out.last().changed == changed) out[out.lastIndex] = out.last().copy(text = out.last().text + ch)
                else out += DiffPiece(ch.toString(), changed)
            } }
            return out
        }
        return AnswerComparison(pieces(ta, markA), pieces(tb, markB), changes)
    }
}
