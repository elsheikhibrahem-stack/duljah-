package com.example.mushaf.model

/**
 * Juz boundaries for the standard Madinah mushaf.
 * The local position format is (surah number, ayah number), so no network lookup is needed.
 * Boundary values were cross-checked against the complete 30-Juz table at
 * https://quran411.com/juz-breakdown (accessed 2026-12-09).
 */
object QuranJuzIndex {
    data class Start(val juzNumber: Int, val surahNumber: Int, val ayahNumber: Int)

    val starts: List<Start> = listOf(
        Start(1, 1, 1),
        Start(2, 2, 142),
        Start(3, 2, 253),
        Start(4, 3, 93),
        Start(5, 4, 24),
        Start(6, 4, 148),
        Start(7, 5, 82),
        Start(8, 6, 111),
        Start(9, 7, 88),
        Start(10, 8, 41),
        Start(11, 9, 93),
        Start(12, 11, 6),
        Start(13, 12, 53),
        Start(14, 15, 1),
        Start(15, 17, 1),
        Start(16, 18, 75),
        Start(17, 21, 1),
        Start(18, 23, 1),
        Start(19, 25, 21),
        Start(20, 27, 56),
        Start(21, 29, 46),
        Start(22, 33, 31),
        Start(23, 36, 28),
        Start(24, 39, 32),
        Start(25, 41, 47),
        Start(26, 46, 1),
        Start(27, 51, 31),
        Start(28, 58, 1),
        Start(29, 67, 1),
        Start(30, 78, 1),
    )

    fun forPosition(surahNumber: Int, ayahNumber: Int): Int {
        val surah = surahNumber.coerceIn(1, 114)
        val ayah = ayahNumber.coerceAtLeast(1)
        return starts.last { start ->
            surah > start.surahNumber || (surah == start.surahNumber && ayah >= start.ayahNumber)
        }.juzNumber
    }
}
