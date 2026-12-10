package eu.euskera.prototype

import java.text.Normalizer

/** Text preparation for the Basque synthetic voice. espeak-ng (inside piper) reads "8:30ean" as
 * "zortzi hogeita hamar ean", so times, cardinals 0–9999, case suffixes glued to numbers and simple dates are
 * written out in words first. Only forms we are sure of are produced; anything else is read digit by digit
 * (see [BasqueSpeechText.UNCERTAIN]) rather than guessed.
 */
object BasqueNumbers {
    private val units = listOf("zero", "bat", "bi", "hiru", "lau", "bost", "sei", "zazpi", "zortzi", "bederatzi", "hamar",
        "hamaika", "hamabi", "hamahiru", "hamalau", "hamabost", "hamasei", "hamazazpi", "hemezortzi", "hemeretzi")
    private val scores = listOf("", "hogei", "berrogei", "hirurogei", "laurogei")
    private val hundreds = listOf("", "ehun", "berrehun", "hirurehun", "laurehun", "bostehun", "seiehun", "zazpiehun", "zortziehun", "bederatziehun")

    fun digit(d: Int) = units[d]

    private fun below100(n: Int): String {
        if (n < 20) return units[n]
        val score = scores[n / 20]; val rest = n % 20
        return if (rest == 0) score else "${score}ta ${units[rest]}"
    }

    /** Vigesimal cardinal: 21 hogeita bat, 45 berrogeita bost, 1984 mila bederatziehun eta laurogeita lau. */
    fun cardinal(n: Int): String {
        require(n in 0..9999) { "NUMBER_RANGE" }
        if (n < 100) return below100(n)
        val parts = mutableListOf<String>()
        val thousands = n / 1000; val h = n % 1000 / 100; val rest = n % 100
        if (thousands > 0) parts += if (thousands == 1) "mila" else "${units[thousands]} mila"
        if (h > 0) parts += hundreds[h]
        if (rest > 0) parts += below100(rest)
        // "eta" goes before the last component: 1100 mila eta ehun, 1105 mila ehun eta bost.
        return if (parts.size == 1) parts[0] else parts.dropLast(1).joinToString(" ") + " eta " + parts.last()
    }

    /** Suffixes with an epenthetic -e- after a consonant (written "10ean" or "8an", "1990eko" or "2026ko"). */
    private val epenthetic = mapOf("an" to "an", "ean" to "an", "tan" to "tan", "ko" to "ko", "eko" to "ko",
        "tik" to "tik", "etik" to "tik", "ra" to "ra", "era" to "ra", "rako" to "rako", "erako" to "rako")
    /** Article forms: -a, -ak and the plural locative -etan (zortzietan, hamarretan, hiruretan). */
    private val article = setOf("a", "ak", "etan")
    val suffixes: Set<String> get() = epenthetic.keys + article

    /** Attaches a written case suffix to the spoken number, or null when the result is not certain. */
    fun attach(words: String, written: String): String? {
        val suffix = written.lowercase()
        val last = words.substringAfterLast(' ')
        val head = words.dropLast(last.length)
        val vowelEnd = last.last() in "aeiou"
        val joined = when {
            suffix in article -> when {
                // hirurak, laurak, hiruretan, lauretan; but the date article stays hirua, laua.
                last in setOf("hiru", "lau") -> if (suffix == "a") last + suffix else last + "r" + suffix
                last.endsWith("r") -> last + "r" + suffix
                last.endsWith("a") && suffix.startsWith("a") -> last + suffix.drop(1)
                last == "hamaika" && suffix == "etan" -> "hamaiketan"
                last.endsWith("a") && suffix == "etan" -> null
                else -> last + suffix
            }
            suffix in epenthetic -> {
                val base = epenthetic.getValue(suffix)
                when {
                    last in setOf("hiru", "lau") && base != "an" && base != "ko" -> null
                    vowelEnd -> if (last.endsWith("a") && base.startsWith("a")) last + base.drop(1) else last + base
                    last.endsWith("r") -> last + "re" + base
                    else -> last + "e" + base
                }
            }
            else -> null
        } ?: return null
        return head + joined
    }
}

object BasqueSpeechText {
    /** Documented on purpose: these are read digit by digit until a teacher confirms the form. */
    const val UNCERTAIN = "Horas con 0 o 13–23, locativo de horas que no sean en punto o y media, sufijos fuera de la lista y números de más de 4 cifras."

    private val months = listOf("urtarrilaren", "otsailaren", "martxoaren", "apirilaren", "maiatzaren", "ekainaren",
        "uztailaren", "abuztuaren", "irailaren", "urriaren", "azaroaren", "abenduaren")
    private val suffixAlt = BasqueNumbers.suffixes.sortedByDescending { it.length }.joinToString("|")
    private val isoDate = Regex("(?<![\\d\\p{L}])(\\d{4})-(\\d{2})-(\\d{2})(?![\\d\\p{L}])")
    private val slashDate = Regex("(?<![\\d\\p{L}/])(\\d{1,2})/(\\d{1,2})/(\\d{4})(?![\\d\\p{L}/])")
    private val time = Regex("(?<![\\d\\p{L}:])(\\d{1,2}):(\\d{2})(?:-?(\\p{L}+))?(?![\\d:])")
    private val number = Regex("(?<![\\d\\p{L}.,:/])(\\d+)(?:-?(\\p{L}+))?(?![\\d]|[.,:/]\\d)")
    private val anyDigits = Regex("\\d+")

    fun normalize(input: String): String {
        var s = Normalizer.normalize(input, Normalizer.Form.NFC)
        s = isoDate.replace(s) { m -> date(m.groupValues[1].toInt(), m.groupValues[2].toInt(), m.groupValues[3].toInt()) ?: spell(m.value) }
        s = slashDate.replace(s) { m -> date(m.groupValues[3].toInt(), m.groupValues[2].toInt(), m.groupValues[1].toInt()) ?: spell(m.value) }
        s = time.replace(s) { m -> clock(m.groupValues[1].toInt(), m.groupValues[2].toInt(), m.groupValues[3].lowercase()) ?: spell(m.value) }
        s = number.replace(s) { m ->
            val digits = m.groupValues[1]; val suffix = m.groupValues[2]
            val n = digits.toIntOrNull()?.takeIf { digits.length <= 4 }
            val words = n?.let(BasqueNumbers::cardinal)
            when {
                words == null -> spell(m.value)
                suffix.isEmpty() -> words
                else -> BasqueNumbers.attach(words, suffix) ?: spell(m.value)
            }
        }
        s = anyDigits.replace(s) { " " + spell(it.value) + " " }
        // Table separators and markup are not read aloud.
        return s.replace('|', ',').replace(Regex("[*_#`>]"), " ").replace(Regex("[ \\t]+"), " ").replace(Regex(" +([,.;:!?])"), "$1").trim()
    }

    /** Digit by digit, keeping any letters as a separate word: the safe reading for uncertain cases. */
    fun spell(raw: String): String = raw.map { c -> when {
        c.isDigit() -> " " + BasqueNumbers.digit(c - '0') + " "
        c.isLetter() -> c.toString()
        else -> " "
    } }.joinToString("").replace(Regex("\\s+"), " ").trim()

    private fun date(year: Int, month: Int, day: Int): String? {
        if (month !in 1..12 || day !in 1..31 || year !in 1..9999) return null
        val y = BasqueNumbers.attach(BasqueNumbers.cardinal(year), "ko") ?: return null
        val d = BasqueNumbers.attach(BasqueNumbers.cardinal(day), "a") ?: return null
        return "$y ${months[month - 1]} $d"
    }

    private fun hourName(h: Int) = if (h == 1) "ordu bata" else BasqueNumbers.attach(BasqueNumbers.cardinal(h), "ak")!!

    /** Times on a 12-hour clock. Nominative for every minute; locative only on the hour and at half past. */
    fun clock(h: Int, m: Int, suffix: String = ""): String? {
        if (h !in 1..12 || m !in 0..59) return null
        val next = h % 12 + 1
        val locative = suffix in setOf("ean", "an", "etan")
        if (suffix.isNotEmpty() && !locative) return null
        return when {
            m == 0 -> if (!locative) hourName(h) else if (h == 1) "ordu batean" else BasqueNumbers.attach(BasqueNumbers.cardinal(h), "etan")
            m == 30 -> (if (h == 1) "ordu bata" else BasqueNumbers.cardinal(h)) + if (locative) " eta erdietan" else " eta erdiak"
            locative -> null
            m == 15 -> "${hourName(h)} eta laurden"
            m == 45 -> "${hourName(next)} laurden gutxi"
            m < 30 -> "${hourName(h)} eta ${BasqueNumbers.cardinal(m)}"
            else -> "${hourName(next)} ${BasqueNumbers.cardinal(60 - m)} gutxi"
        }
    }

    /** Sentence-sized pieces so each synthesized clip stays well under the 30 s local WAV limit. */
    fun chunks(text: String, max: Int = 220): List<String> {
        val sentences = text.split(Regex("(?<=[.!?…])\\s+|\\n+")).map { it.trim() }.filter { it.any(Char::isLetterOrDigit) }
        return sentences.flatMap { sentence ->
            if (sentence.length <= max) listOf(sentence) else {
                val out = mutableListOf<String>(); val current = StringBuilder()
                for (word in sentence.split(' ')) {
                    if (current.isNotEmpty() && current.length + 1 + word.length > max) { out += current.toString(); current.clear() }
                    if (current.isNotEmpty()) current.append(' ')
                    current.append(word)
                }
                if (current.isNotEmpty()) out += current.toString()
                out
            }
        }
    }
}
