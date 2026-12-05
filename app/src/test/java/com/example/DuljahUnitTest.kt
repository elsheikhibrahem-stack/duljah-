package com.example

import com.example.data.DuljahDataRepository
import com.example.model.SectionId
import com.example.model.ThemeMode
import com.example.mushaf.data.ArabicSearchNormalizer
import com.example.notifications.ReminderScheduler
import com.example.sir.data.SirAlAsrarBookRepository
import com.example.ui.screens.CLOSING_WIRD_AYAH
import com.example.ui.screens.OPENING_WIRD_AYAH
import com.example.ui.screens.hasOpeningClosingAyahs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DuljahUnitTest {

    @Test
    fun `arabic search normalizer strips diacritics and normalizes alif variants`() {
        val input = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"
        assertEquals("بسم الله الرحمن الرحيم", ArabicSearchNormalizer.normalizeForSearch(input))
        assertEquals("انسان امن اخره", ArabicSearchNormalizer.normalizeForSearch("إنسان آمن آخرة"))
    }

    @Test
    fun `tashkeel formatter strips diacritics when disabled`() {
        val withTashkeel = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ"
        assertEquals(withTashkeel, DuljahDataRepository.formatText(withTashkeel, showTashkeel = true))
        assertEquals("سبحان الله وبحمده", DuljahDataRepository.formatText(withTashkeel, showTashkeel = false))
    }

    @Test
    fun `opening and closing ayahs apply to specified awrad sections`() {
        assertTrue(SectionId.MORNING.hasOpeningClosingAyahs())
        assertTrue(SectionId.EVENING.hasOpeningClosingAyahs())
        assertTrue(SectionId.NIGHT.hasOpeningClosingAyahs())
        assertTrue(SectionId.OPENING_MORNING.hasOpeningClosingAyahs())
        assertTrue(SectionId.SUPPLICATIONS.hasOpeningClosingAyahs())
        assertFalse(SectionId.DAILY.hasOpeningClosingAyahs())
        assertFalse(SectionId.SAMMANI_WIRD.hasOpeningClosingAyahs())
        assertFalse(SectionId.SIR_AL_ASRAR.hasOpeningClosingAyahs())
        assertTrue(OPENING_WIRD_AYAH.contains("وَمَا تَوْفِيقِي"))
        assertTrue(CLOSING_WIRD_AYAH.contains("الْحَمْدُ"))
    }

    @Test
    fun `sir al asrar chapters cover 143 pages`() {
        val chapters = SirAlAsrarBookRepository.DEFAULT_CHAPTERS
        assertEquals(19, chapters.size)
        assertEquals(1, chapters.first().startPage)
        assertEquals(143, chapters.last().startPage)
    }

    @Test
    fun `reminder time parser and section keys handle valid and fallback inputs`() {
        assertEquals(6 to 30, ReminderScheduler.parseTimeOrDefault("06:30", 7, 0))
        assertEquals(17 to 45, ReminderScheduler.parseTimeOrDefault("17:45", 17, 30))
        assertEquals(22 to 30, ReminderScheduler.parseTimeOrDefault("invalid", 22, 30))
        assertEquals(SectionId.SIR_AL_ASRAR, SectionId.fromKey("sirAlAsrar"))
        assertEquals(ThemeMode.LIGHT, ThemeMode.fromKey("light"))
        assertEquals(ThemeMode.DARK, ThemeMode.fromKey(null))
    }

    @Test
    fun `night section contains wird al sahar and all repeated dhikr counters`() {
        val rawFile = listOf(
            java.io.File("src/main/res/raw/adhkar_data.json"),
            java.io.File("app/src/main/res/raw/adhkar_data.json"),
        ).first { it.exists() }.readText()

        val nightMatches = Regex("\"id\":\\s*\"night-\\d+\"").findAll(rawFile).toList()
        assertEquals(20, nightMatches.size)
        assertTrue(rawFile.contains("سيدي القطب الشيخ مصطفى البكري الصديقي"))
        assertTrue(rawFile.contains("\"count\": 66"))
        assertTrue(rawFile.contains("\"count\": 14"))
        assertTrue(rawFile.contains("\"count\": 129"))
        assertTrue(rawFile.contains("\"count\": 100"))
        assertFalse(rawFile.contains("بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا"))
    }
}
