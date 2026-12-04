package pro.botforge.lettermark

import java.text.Normalizer

/**
 * The letters drawn in the square for [name], as a reader of that writing system expects them.
 *
 * The result is empty when the name holds nothing drawable; the caller then paints the square and
 * leaves it blank rather than inventing a placeholder character.
 */
public fun initials(name: String): String {
    val normalized = Normalizer.normalize(name, Normalizer.Form.NFC)

    val units = mutableListOf<String>()
    val syllables = wordsOf(normalized).asSequence().mapNotNull(::firstSyllableOf).iterator()
    while (syllables.hasNext() && units.size < 2) {
        val unit = syllables.next()
        units.add(upperKeepingLength(unit))
        if (writesAsOneSyllableWhole(unit)) break
    }
    if (units.isEmpty()) {
        return Normalizer.normalize(firstDrawableCluster(normalized), Normalizer.Form.NFC)
    }
    return Normalizer.normalize(units.joinToString(""), Normalizer.Form.NFC)
}

/**
 * How many colours the caller paints, and which of them a thing is drawn on.
 *
 * The colours themselves live with the rest of the design — a theme, a colour resource file, a
 * stylesheet — and this type only says which of them to reach for.
 *
 * A count below 1 means the code and the theme disagree, which is a broken invariant rather than a
 * value with an answer, so building one stops the program instead of handing out a slot no colour
 * is painted for.
 */
public class Palette(
    public val slots: Int,
) {
    init {
        require(slots >= 1) { "lettermark: a palette of $slots colours has no slot to hand out" }
    }

    /**
     * Which colour [id] is drawn on, from `0` to `slots - 1`.
     *
     * The same id always answers the same slot, so a thing keeps its colour between screens and
     * between runs — for as long as the palette holds the same number of colours. Painting one
     * more or one fewer moves almost everything to a different colour, which readers notice.
     */
    public fun slot(id: Long): Int {
        val slots = slots.toLong()
        return (((id % slots) + slots) % slots).toInt()
    }
}

private fun wordsOf(name: String): List<String> {
    val out = mutableListOf<String>()
    val current = StringBuilder()
    var index = 0
    while (index < name.length) {
        val code = name.codePointAt(index)
        if (isWordBreak(code)) {
            if (current.isNotEmpty()) {
                out.add(current.toString())
                current.setLength(0)
            }
        } else {
            current.appendCodePoint(code)
        }
        index += Character.charCount(code)
    }
    if (current.isNotEmpty()) out.add(current.toString())
    return out
}

private fun firstSyllableOf(word: String): String? {
    val clusters = clustersOf(word)
    for ((index, cluster) in clusters.withIndex()) {
        if (!opensAUnit(cluster.codePointAt(0))) continue
        return grownIntoASyllable(cluster, clusters.subList(index + 1, clusters.size))
    }
    return null
}

private fun grownIntoASyllable(
    start: String,
    rest: List<String>,
): String {
    var unit = start
    var index = 0
    while (index < rest.size) {
        if (!isVirama(lastCodePoint(unit)) && !isPrefixVowel(unit)) return unit
        unit += rest[index]
        index++
    }
    return unit
}

private fun upperKeepingLength(unit: String): String {
    val uppercased = unit.uppercase()
    val keepsLength = uppercased.codePointCount(0, uppercased.length) <= unit.codePointCount(0, unit.length)
    return if (isGeorgianMkhedruli(unit.codePointAt(0)) || !keepsLength) unit else uppercased
}

private fun firstDrawableCluster(name: String): String {
    for (cluster in clustersOf(name)) {
        val code = cluster.codePointAt(0)
        if (isWordBreak(code) || isMarkOrControl(code)) continue
        return cluster
    }
    return ""
}

private fun clustersOf(text: String): List<String> = Graphemes.clusters(text)

private fun lastCodePoint(unit: String): Int = unit.codePointBefore(unit.length)
