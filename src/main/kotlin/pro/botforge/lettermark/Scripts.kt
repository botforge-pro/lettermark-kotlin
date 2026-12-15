package pro.botforge.lettermark

private const val TAB = 0x0009
private const val CARRIAGE_RETURN = 0x000D
private const val SPACE = 0x0020
private const val NEXT_LINE = 0x0085
private const val NO_BREAK_SPACE = 0x00A0
private const val OGHAM_SPACE_MARK = 0x1680
private const val EN_QUAD = 0x2000
private const val HAIR_SPACE = 0x200A
private const val LINE_SEPARATOR = 0x2028
private const val PARAGRAPH_SEPARATOR = 0x2029
private const val NARROW_NO_BREAK_SPACE = 0x202F
private const val MEDIUM_MATHEMATICAL_SPACE = 0x205F
private const val IDEOGRAPHIC_SPACE = 0x3000

private const val THAI_PREFIX_VOWEL_FIRST = 0x0E40
private const val THAI_PREFIX_VOWEL_LAST = 0x0E44
private const val LAO_PREFIX_VOWEL_FIRST = 0x0EC0
private const val LAO_PREFIX_VOWEL_LAST = 0x0EC4

private const val DEVANAGARI_VIRAMA = 0x094D
private const val BENGALI_VIRAMA = 0x09CD
private const val GURMUKHI_VIRAMA = 0x0A4D
private const val GUJARATI_VIRAMA = 0x0ACD
private const val ORIYA_VIRAMA = 0x0B4D
private const val TAMIL_VIRAMA = 0x0BCD
private const val TELUGU_VIRAMA = 0x0C4D
private const val KANNADA_VIRAMA = 0x0CCD
private const val MALAYALAM_VIRAMA = 0x0D4D
private const val SINHALA_VIRAMA = 0x0DCA
private const val TIBETAN_VIRAMA = 0x0F84
private const val MYANMAR_VIRAMA = 0x1039
private const val KHMER_VIRAMA = 0x17D2

private const val ARABIC_FIRST = 0x0600
private const val ARABIC_LAST = 0x06FF
private const val SYRIAC_FIRST = 0x0700
private const val SYRIAC_LAST = 0x074F
private const val ARABIC_SUPPLEMENT_FIRST = 0x0750
private const val ARABIC_SUPPLEMENT_LAST = 0x077F
private const val NKO_FIRST = 0x07C0
private const val NKO_LAST = 0x07FF
private const val SYRIAC_SUPPLEMENT_FIRST = 0x0860
private const val SYRIAC_SUPPLEMENT_LAST = 0x086F
private const val ARABIC_EXTENDED_A_FIRST = 0x08A0
private const val ARABIC_EXTENDED_A_LAST = 0x08FF
private const val ARABIC_PRESENTATION_FORMS_A_FIRST = 0xFB50
private const val ARABIC_PRESENTATION_FORMS_A_LAST = 0xFDFF
private const val ARABIC_PRESENTATION_FORMS_B_FIRST = 0xFE70
private const val ARABIC_PRESENTATION_FORMS_B_LAST = 0xFEFF
private const val ADLAM_FIRST = 0x1E900
private const val ADLAM_LAST = 0x1E95F
private const val HANGUL_JAMO_FIRST = 0x1100
private const val HANGUL_JAMO_LAST = 0x11FF
private const val HANGUL_COMPATIBILITY_JAMO_FIRST = 0x3130
private const val HANGUL_COMPATIBILITY_JAMO_LAST = 0x318F
private const val HANGUL_JAMO_EXTENDED_A_FIRST = 0xA960
private const val HANGUL_JAMO_EXTENDED_A_LAST = 0xA97F
private const val HANGUL_SYLLABLES_AND_JAMO_EXTENDED_B_FIRST = 0xAC00
private const val HANGUL_SYLLABLES_AND_JAMO_EXTENDED_B_LAST = 0xD7FF
private const val HALFWIDTH_HANGUL_FIRST = 0xFFA0
private const val HALFWIDTH_HANGUL_LAST = 0xFFDC
private const val CJK_RADICALS_SUPPLEMENT_FIRST = 0x2E80
private const val CJK_RADICALS_SUPPLEMENT_LAST = 0x2EFF
private const val CJK_EXTENSION_A_FIRST = 0x3400
private const val CJK_EXTENSION_A_LAST = 0x4DBF
private const val CJK_UNIFIED_IDEOGRAPHS_FIRST = 0x4E00
private const val CJK_UNIFIED_IDEOGRAPHS_LAST = 0x9FFF
private const val CJK_COMPATIBILITY_IDEOGRAPHS_FIRST = 0xF900
private const val CJK_COMPATIBILITY_IDEOGRAPHS_LAST = 0xFAFF
private const val CJK_EXTENSIONS_B_TO_G_FIRST = 0x20000
private const val CJK_EXTENSIONS_B_TO_G_LAST = 0x3134F
private const val HIRAGANA_AND_KATAKANA_FIRST = 0x3040
private const val HIRAGANA_AND_KATAKANA_LAST = 0x30FF
private const val KATAKANA_PHONETIC_EXTENSIONS_FIRST = 0x31F0
private const val KATAKANA_PHONETIC_EXTENSIONS_LAST = 0x31FF
private const val HALFWIDTH_KATAKANA_FIRST = 0xFF66
private const val HALFWIDTH_KATAKANA_LAST = 0xFF9F
private const val MONGOLIAN_FIRST = 0x1800
private const val MONGOLIAN_LAST = 0x18AF

private const val GEORGIAN_MKHEDRULI_FIRST = 0x10D0
private const val GEORGIAN_MKHEDRULI_LAST = 0x10FF

internal fun isWordBreak(code: Int): Boolean =
    when (code) {
        SPACE, NEXT_LINE, NO_BREAK_SPACE, OGHAM_SPACE_MARK, LINE_SEPARATOR, PARAGRAPH_SEPARATOR,
        NARROW_NO_BREAK_SPACE, MEDIUM_MATHEMATICAL_SPACE, IDEOGRAPHIC_SPACE,
        in TAB..CARRIAGE_RETURN, in EN_QUAD..HAIR_SPACE,
        -> true

        else -> false
    }

internal fun isPrefixVowel(unit: String): Boolean {
    if (unit.codePointCount(0, unit.length) != 1) return false
    val code = unit.codePointAt(0)
    return code in THAI_PREFIX_VOWEL_FIRST..THAI_PREFIX_VOWEL_LAST ||
        code in LAO_PREFIX_VOWEL_FIRST..LAO_PREFIX_VOWEL_LAST
}

internal fun isVirama(code: Int): Boolean =
    when (code) {
        DEVANAGARI_VIRAMA, BENGALI_VIRAMA, GURMUKHI_VIRAMA, GUJARATI_VIRAMA, ORIYA_VIRAMA, TAMIL_VIRAMA,
        TELUGU_VIRAMA, KANNADA_VIRAMA, MALAYALAM_VIRAMA, SINHALA_VIRAMA, TIBETAN_VIRAMA, MYANMAR_VIRAMA,
        KHMER_VIRAMA,
        -> true

        else -> false
    }

internal fun opensAUnit(code: Int): Boolean =
    when (Character.getType(code).toByte()) {
        Character.UPPERCASE_LETTER, Character.LOWERCASE_LETTER, Character.TITLECASE_LETTER,
        Character.OTHER_LETTER, Character.DECIMAL_DIGIT_NUMBER,
        -> true

        else -> false
    }

internal fun writesAsOneSyllableWhole(unit: String): Boolean =
    when (unit.codePointAt(0)) {
        in ARABIC_FIRST..ARABIC_LAST, in SYRIAC_FIRST..SYRIAC_LAST,
        in ARABIC_SUPPLEMENT_FIRST..ARABIC_SUPPLEMENT_LAST, in NKO_FIRST..NKO_LAST,
        in SYRIAC_SUPPLEMENT_FIRST..SYRIAC_SUPPLEMENT_LAST, in ARABIC_EXTENDED_A_FIRST..ARABIC_EXTENDED_A_LAST,
        in ARABIC_PRESENTATION_FORMS_A_FIRST..ARABIC_PRESENTATION_FORMS_A_LAST,
        in ARABIC_PRESENTATION_FORMS_B_FIRST..ARABIC_PRESENTATION_FORMS_B_LAST,
        in ADLAM_FIRST..ADLAM_LAST,
        in HANGUL_JAMO_FIRST..HANGUL_JAMO_LAST,
        in HANGUL_COMPATIBILITY_JAMO_FIRST..HANGUL_COMPATIBILITY_JAMO_LAST,
        in HANGUL_JAMO_EXTENDED_A_FIRST..HANGUL_JAMO_EXTENDED_A_LAST,
        in HANGUL_SYLLABLES_AND_JAMO_EXTENDED_B_FIRST..HANGUL_SYLLABLES_AND_JAMO_EXTENDED_B_LAST,
        in HALFWIDTH_HANGUL_FIRST..HALFWIDTH_HANGUL_LAST,
        in CJK_RADICALS_SUPPLEMENT_FIRST..CJK_RADICALS_SUPPLEMENT_LAST,
        in CJK_EXTENSION_A_FIRST..CJK_EXTENSION_A_LAST,
        in CJK_UNIFIED_IDEOGRAPHS_FIRST..CJK_UNIFIED_IDEOGRAPHS_LAST,
        in CJK_COMPATIBILITY_IDEOGRAPHS_FIRST..CJK_COMPATIBILITY_IDEOGRAPHS_LAST,
        in CJK_EXTENSIONS_B_TO_G_FIRST..CJK_EXTENSIONS_B_TO_G_LAST,
        in HIRAGANA_AND_KATAKANA_FIRST..HIRAGANA_AND_KATAKANA_LAST,
        in KATAKANA_PHONETIC_EXTENSIONS_FIRST..KATAKANA_PHONETIC_EXTENSIONS_LAST,
        in HALFWIDTH_KATAKANA_FIRST..HALFWIDTH_KATAKANA_LAST,
        in MONGOLIAN_FIRST..MONGOLIAN_LAST,
        -> true

        else -> false
    }

internal fun isGeorgianMkhedruli(code: Int): Boolean = code in GEORGIAN_MKHEDRULI_FIRST..GEORGIAN_MKHEDRULI_LAST

internal fun isMarkOrControl(code: Int): Boolean =
    when (Character.getType(code).toByte()) {
        Character.NON_SPACING_MARK, Character.COMBINING_SPACING_MARK, Character.ENCLOSING_MARK,
        Character.CONTROL, Character.FORMAT, Character.SURROGATE, Character.PRIVATE_USE,
        Character.UNASSIGNED,
        -> true

        else -> false
    }
