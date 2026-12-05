package com.example.mushaf.data

object ArabicSearchNormalizer {
    private val DIACRITICS_REGEX = Regex("[\\u0610-\\u061A\\u064B-\\u065F\\u0670\\u06D6-\\u06DC\\u06DF-\\u06E8\\u06EA-\\u06ED]")
    private val TATWEEL_REGEX = Regex("\\u0640")
    private val WHITESPACE_REGEX = Regex("\\s+")

    fun normalizeForSearch(input: String, normalizeAlifAndYa: Boolean = true): String {
        if (input.isBlank()) return ""
        var text = input
            .replace('\u0671', 'ا') // Alif Wasla -> Alif
            .replace('\u06CC', 'ي') // Farsi Yeh -> Arabic Yeh
            .replace('\u0649', if (normalizeAlifAndYa) 'ي' else 'ى') // Alif Maksura -> Yeh when normalizing
        text = DIACRITICS_REGEX.replace(text, "")
        text = TATWEEL_REGEX.replace(text, "")
        if (normalizeAlifAndYa) {
            text = text
                .replace('أ', 'ا')
                .replace('إ', 'ا')
                .replace('آ', 'ا')
                .replace('ى', 'ي')
                .replace('ة', 'ه')
                .replace('ؤ', 'و')
                .replace('ئ', 'ي')
        }
        return WHITESPACE_REGEX.replace(text.trim(), " ")
    }

    fun normalizeStrict(input: String): String =
        normalizeForSearch(input, normalizeAlifAndYa = false)
}
