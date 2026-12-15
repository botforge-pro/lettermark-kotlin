package pro.botforge.lettermark

internal object Graphemes {
    const val OTHER = 0
    const val CR = 1
    const val LF = 2
    const val CONTROL = 3
    const val EXTEND = 4
    const val ZWJ = 5
    const val REGIONAL_INDICATOR = 6
    const val PREPEND = 7
    const val SPACING_MARK = 8
    const val HANGUL_L = 9
    const val HANGUL_V = 10
    const val HANGUL_T = 11
    const val HANGUL_LV = 12
    const val HANGUL_LVT = 13

    const val EXT_PICT = 0x10
    const val INCB_LINKER = 0x20
    const val INCB_CONSONANT = 0x40
    const val INCB_EXTEND = 0x80

    private const val CLASS_MASK = 0x0F
    private const val EXPECTED_RANGES = 2048

    private val starts: IntArray
    private val ends: IntArray
    private val values: IntArray

    /** The Unicode version whose segmentation this port answers by. */
    val unicodeVersion: String

    init {
        val bytes =
            requireNotNull(Graphemes::class.java.getResourceAsStream("/graphemes.bin")) {
                "the grapheme table is not on the classpath; run `make unicode-sync`"
            }.use { it.readBytes() }

        val reader = TableReader(bytes)
        unicodeVersion = reader.headerLine()

        val startList = ArrayList<Int>(EXPECTED_RANGES)
        val endList = ArrayList<Int>(EXPECTED_RANGES)
        val valueList = ArrayList<Int>(EXPECTED_RANGES)
        var previousEnd = -1
        while (reader.hasMore()) {
            val start = previousEnd + 1 + reader.varint()
            val end = start + reader.varint()
            startList.add(start)
            endList.add(end)
            valueList.add(reader.byte())
            previousEnd = end
        }
        starts = startList.toIntArray()
        ends = endList.toIntArray()
        values = valueList.toIntArray()
    }

    fun propertiesOf(code: Int): Int {
        var low = 0
        var high = starts.size - 1
        while (low <= high) {
            val middle = (low + high) ushr 1
            when {
                code < starts[middle] -> high = middle - 1
                code > ends[middle] -> low = middle + 1
                else -> return values[middle]
            }
        }
        return OTHER
    }

    /** The text split into extended grapheme clusters, by the rules of [unicodeVersion]. */
    fun clusters(text: String): List<String> {
        if (text.isEmpty()) return emptyList()

        val out = ArrayList<String>(text.length)
        val state = Scan()
        var clusterStart = 0
        var index = 0
        while (index < text.length) {
            val code = text.codePointAt(index)
            val width = Character.charCount(code)
            if (index > 0 && state.breaksBefore(code)) {
                out.add(text.substring(clusterStart, index))
                clusterStart = index
            }
            state.accept(code)
            index += width
        }
        out.add(text.substring(clusterStart))
        return out
    }

    private class Scan {
        private var previous = -1
        private var regionalIndicators = 0
        private var pictographic = 0
        private var consonant = false
        private var linker = false

        fun breaksBefore(code: Int): Boolean {
            val now = propertiesOf(code)
            val beforeClass = previous and CLASS_MASK
            val nowClass = now and CLASS_MASK
            return when {
                beforeClass == CR && nowClass == LF -> false
                isControl(beforeClass) || isControl(nowClass) -> true
                joinsHangul(beforeClass, nowClass) -> false
                nowClass in EXTENDING || beforeClass == PREPEND -> false
                else -> !continuesSequence(now, nowClass)
            }
        }

        private fun continuesSequence(
            now: Int,
            nowClass: Int,
        ): Boolean {
            val linksConsonant = consonant && linker && now and INCB_CONSONANT != 0
            val joinsPictograph = pictographic == AFTER_ZWJ && now and EXT_PICT != 0
            val pairsRegionalIndicator = nowClass == REGIONAL_INDICATOR && regionalIndicators % 2 == 1
            return linksConsonant || joinsPictograph || pairsRegionalIndicator
        }

        private fun isControl(breakClass: Int): Boolean = breakClass == CR || breakClass == LF || breakClass == CONTROL

        private fun joinsHangul(
            beforeClass: Int,
            nowClass: Int,
        ): Boolean =
            when (beforeClass) {
                HANGUL_L -> nowClass in AFTER_HANGUL_L
                HANGUL_LV, HANGUL_V -> nowClass == HANGUL_V || nowClass == HANGUL_T
                HANGUL_LVT, HANGUL_T -> nowClass == HANGUL_T
                else -> false
            }

        fun accept(code: Int) {
            val now = propertiesOf(code)
            val nowClass = now and CLASS_MASK

            regionalIndicators = if (nowClass == REGIONAL_INDICATOR) regionalIndicators + 1 else 0

            pictographic =
                when {
                    pictographic == AFTER_PICTOGRAPH && nowClass == EXTEND -> AFTER_PICTOGRAPH
                    pictographic == AFTER_PICTOGRAPH && nowClass == ZWJ -> AFTER_ZWJ
                    now and EXT_PICT != 0 -> AFTER_PICTOGRAPH
                    else -> NONE
                }

            when {
                now and INCB_CONSONANT != 0 -> {
                    consonant = true
                    linker = false
                }

                consonant && now and INCB_LINKER != 0 -> {
                    linker = true
                }

                consonant && now and INCB_EXTEND != 0 -> {
                    Unit
                }

                else -> {
                    consonant = false
                    linker = false
                }
            }

            previous = now
        }

        private companion object {
            const val NONE = 0
            const val AFTER_PICTOGRAPH = 1
            const val AFTER_ZWJ = 2
            val AFTER_HANGUL_L = intArrayOf(HANGUL_L, HANGUL_V, HANGUL_LV, HANGUL_LVT)
            val EXTENDING = intArrayOf(EXTEND, ZWJ, SPACING_MARK)
        }
    }
}

private class TableReader(
    private val bytes: ByteArray,
) {
    private var cursor = 0

    fun headerLine(): String {
        val end = bytes.indexOf('\n'.code.toByte())
        cursor = end + 1
        return String(bytes, 0, end, Charsets.US_ASCII)
    }

    fun hasMore(): Boolean = cursor < bytes.size

    fun byte(): Int = bytes[cursor++].toInt() and BYTE_MASK

    fun varint(): Int {
        var value = 0
        var shift = 0
        do {
            val byte = byte()
            value = value or ((byte and VARINT_PAYLOAD) shl shift)
            shift += VARINT_PAYLOAD_BITS
        } while (byte and VARINT_CONTINUES != 0)
        return value
    }

    private companion object {
        const val BYTE_MASK = 0xFF
        const val VARINT_PAYLOAD = 0x7F
        const val VARINT_CONTINUES = 0x80
        const val VARINT_PAYLOAD_BITS = 7
    }
}
