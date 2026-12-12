package com.example

import com.example.data.DuljahDataRepository
import com.example.midad.DailyPracticeTracker
import com.example.midad.MidadArchiveFilter
import com.example.midad.MidadFilterEngine
import com.example.midad.MidadFormatting
import com.example.midad.ReflectionCategory
import com.example.midad.ReflectionEntry
import com.example.midad.ReflectionSection
import com.example.model.DuljahSettings
import com.example.model.SectionId
import com.example.model.TasbihState
import com.example.model.ThemeMode
import com.example.mushaf.data.ArabicSearchNormalizer
import com.example.mushaf.model.RecitationBookmark
import com.example.mushaf.ui.MushafNightColorMatrixValues
import com.example.mushaf.ui.ScrollToAyahRequest
import com.example.mushaf.ui.ScrollToPageRequest
import com.example.mushaf.ui.resolveImageBookmarkActionMessage
import com.example.mushaf.ui.resolveRecitationBookmarkActionMessage
import com.example.notifications.ReminderScheduler
import com.example.notifications.ReminderSlot
import com.example.prayer.AsrMadhab
import com.example.prayer.NextWirdReminderKind
import com.example.prayer.PrayerCalculationMethod
import com.example.prayer.PrayerScheduleCalculator
import com.example.sir.data.SirAlAsrarBookRepository
import com.example.sir.model.SirReadingMode
import com.example.ui.screens.CLOSING_WIRD_AYAH
import com.example.ui.screens.OPENING_WIRD_AYAH
import com.example.ui.screens.TASBIH_TARGETS
import com.example.ui.screens.hasOpeningClosingAyahs
import com.example.ui.theme.resolveUseDarkTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.TimeZone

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
    fun `sir al asrar supports three reading modes and a native offline interactive reader`() {
        val modes = SirReadingMode.entries
        assertEquals(3, modes.size)
        assertEquals(listOf("مصوّر", "تفاعلي", "نص"), modes.map { it.label })

        val htmlFile = listOf(
            java.io.File("src/main/assets/wird_sir_al_asrar.html"),
            java.io.File("app/src/main/assets/wird_sir_al_asrar.html"),
        ).first { it.exists() }.readText()

        assertTrue(htmlFile.contains("ورد سر الأسرار التفاعلي"))
        val contentFile = listOf(
            java.io.File("src/main/assets/sir_al_asrar_interactive_content.json"),
            java.io.File("app/src/main/assets/sir_al_asrar_interactive_content.json"),
        ).first { it.exists() }.readText()
        assertTrue(contentFile.contains("\"counterCount\":38"))
        val counterIds = Regex("""\"type\":\"counter\",\"id\":\"([^\"]+)\"""")
            .findAll(contentFile)
            .map { it.groupValues[1] }
            .toList()
        assertEquals(38, counterIds.size)
        assertEquals(38, counterIds.toSet().size)
        assertTrue(contentFile.contains("\"anchor\":\"sec-intro\""))

        val screenFile = listOf(
            java.io.File("src/main/java/com/example/sir/ui/SirAlAsrarScreen.kt"),
            java.io.File("app/src/main/java/com/example/sir/ui/SirAlAsrarScreen.kt"),
        ).first { it.exists() }.readText()
        val nativeReaderFile = listOf(
            java.io.File("src/main/java/com/example/sir/ui/SirInteractiveBookView.kt"),
            java.io.File("app/src/main/java/com/example/sir/ui/SirInteractiveBookView.kt"),
        ).first { it.exists() }.readText()
        val interactiveComponents = listOf(
            java.io.File("src/main/java/com/example/sir/ui/SirInteractiveComponents.kt"),
            java.io.File("app/src/main/java/com/example/sir/ui/SirInteractiveComponents.kt"),
        ).first { it.exists() }.readText()
        assertTrue(screenFile.contains("SirInteractiveBookView("))
        assertFalse(screenFile.contains("LocalAssetHtmlWebView"))
        assertTrue(nativeReaderFile.contains("SirInteractiveContentRepository.blocks"))
        assertTrue(nativeReaderFile.contains("remember { mutableStateMapOf<String, Int>() }"))
        assertTrue(interactiveComponents.contains("AmiriFontFamily"))
    }

    @Test
    fun `reminder time parser and section keys handle valid and fallback inputs`() {
        assertEquals(6 to 30, ReminderScheduler.parseTimeOrDefault("06:30", 7, 0))
        assertEquals(17 to 45, ReminderScheduler.parseTimeOrDefault("17:45", 17, 30))
        assertEquals(22 to 30, ReminderScheduler.parseTimeOrDefault("invalid", 22, 30))
        assertEquals(SectionId.SIR_AL_ASRAR, SectionId.fromKey("sirAlAsrar"))
        assertEquals(ThemeMode.LIGHT, ThemeMode.fromKey("light"))
        assertEquals(ThemeMode.DARK, ThemeMode.fromKey("dark"))
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromKey("system"))
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromKey(null))
    }

    @Test
    fun `night section uses native Kotlin screen instead of old html content`() {
        val rawFile = listOf(
            java.io.File("src/main/res/raw/adhkar_data.json"),
            java.io.File("app/src/main/res/raw/adhkar_data.json"),
        ).first { it.exists() }.readText()

        val nightMatches = Regex("\"id\":\\s*\"night-\\d+\"").findAll(rawFile).toList()
        assertEquals(0, nightMatches.size)
        assertFalse(rawFile.contains("\"section\": \"night\""))
        assertTrue(rawFile.contains("\"id\": \"daily-1\""))

        val kotlinFile = listOf(
            java.io.File("src/main/java/com/example/ui/screens/WirdAlSaharScreen.kt"),
            java.io.File("app/src/main/java/com/example/ui/screens/WirdAlSaharScreen.kt"),
        ).first { it.exists() }.readText()
        assertTrue(kotlinFile.contains("fun WirdAlSaharScreen("))
        assertTrue(kotlinFile.contains("DuljahThemeTokens.colors"))
        assertTrue(kotlinFile.contains("settings.showTashkeel"))
        assertTrue(kotlinFile.contains("fontScale = settings.fontScale"))
        assertTrue(kotlinFile.contains("showChrome = false"))
        assertEquals(17, Regex("WirdSegment\\.Counter\\(").findAll(kotlinFile).count())

        val appFile = listOf(
            java.io.File("src/main/java/com/example/ui/DuljahApp.kt"),
            java.io.File("app/src/main/java/com/example/ui/DuljahApp.kt"),
        ).first { it.exists() }.readText()
        assertTrue(appFile.contains("onToggleTashkeel = duljahViewModel::toggleTashkeel"))
        assertTrue(appFile.contains("onCycleFontScale = duljahViewModel::cycleFontScale"))

        val oldHtmlFiles = listOf(
            java.io.File("src/main/assets/wird_al_sahar.html"),
            java.io.File("app/src/main/assets/wird_al_sahar.html"),
        )
        assertTrue(oldHtmlFiles.none { it.exists() })
    }

    @Test
    fun `supplications section uses interactive html attachment instead of old json items`() {
        val rawFile = listOf(
            java.io.File("src/main/res/raw/adhkar_data.json"),
            java.io.File("app/src/main/res/raw/adhkar_data.json"),
        ).first { it.exists() }.readText()

        val oldMatches = Regex("\"id\":\\s*\"supplication-\\d+\"").findAll(rawFile).toList()
        assertEquals(0, oldMatches.size)
        assertFalse(rawFile.contains("\"section\": \"supplications\""))
        assertTrue(rawFile.contains("\"id\": \"opening-morning-1\""))

        val htmlFile = listOf(
            java.io.File("src/main/assets/dua_sunrise_sunset.html"),
            java.io.File("app/src/main/assets/dua_sunrise_sunset.html"),
        ).first { it.exists() }.readText()

        assertTrue(htmlFile.contains("أدعية تقال قبل طلوع الشمس وقبل غروبها"))
        for (idx in 1..4) {
            assertTrue(htmlFile.contains("id=\"pill-$idx\""))
            assertTrue(htmlFile.contains("id=\"badge-$idx\""))
        }
        assertTrue(htmlFile.contains("const targets = {"))
        assertTrue(htmlFile.contains("وَمَنْ يَتَّقِ اللَّهَ"))
        assertTrue(htmlFile.contains("أعوذ بوجه الله العظيم"))
    }

    @Test
    fun `morning evening daily and opening pages use native Compose readers`() {
        val nativePagesFile = listOf(
            java.io.File("src/main/java/com/example/ui/screens/NativeReaderPages.kt"),
            java.io.File("app/src/main/java/com/example/ui/screens/NativeReaderPages.kt"),
        ).first { it.exists() }.readText()
        val nativeTextFile = listOf(
            java.io.File("src/main/java/com/example/ui/screens/NativeReaderPageText.kt"),
            java.io.File("app/src/main/java/com/example/ui/screens/NativeReaderPageText.kt"),
        ).first { it.exists() }.readText()

        assertTrue(nativePagesFile.contains("fun OpeningMorningNativePage"))
        assertTrue(nativePagesFile.contains("fun NightSupplicationsNativePage"))
        assertTrue(nativePagesFile.contains("fun DhikrSectionsNativePage"))
        assertTrue(nativePagesFile.contains("LazyColumn("))
        assertTrue(nativePagesFile.contains("onIncrementDhikr(item.id)"))
        assertTrue(nativePagesFile.contains("onResetDhikr(item.id)"))
        assertTrue(nativePagesFile.contains("DhikrOverallProgress"))
        assertTrue(nativeTextFile.contains("⟦COUNTER⟧"))
        assertEquals(50, Regex("\"\"\"").findAll(nativeTextFile).count())

        val readerFile = listOf(
            java.io.File("src/main/java/com/example/ui/screens/ReaderScreen.kt"),
            java.io.File("app/src/main/java/com/example/ui/screens/ReaderScreen.kt"),
        ).first { it.exists() }.readText()
        assertTrue(readerFile.contains("SectionId.MORNING, SectionId.EVENING, SectionId.DAILY"))
        assertTrue(readerFile.contains("DhikrSectionsNativePage("))
        assertTrue(readerFile.contains("OpeningMorningNativePage("))
        assertTrue(readerFile.contains("NightSupplicationsNativePage("))
        assertTrue(readerFile.contains("OPENING_WIRD_AYAH"))
        assertTrue(readerFile.contains("CLOSING_WIRD_AYAH"))
        assertFalse(readerFile.contains("assetName = \"dhikr_sections.html\""))
        assertFalse(readerFile.contains("assetName = \"opening_morning_adhkar.html\""))
        assertFalse(readerFile.contains("assetName = \"night_supplications.html\""))
    }

    @Test
    fun `mushaf night color matrix produces crisp white ink black paper and cool slate medallions`() {
        val m = MushafNightColorMatrixValues
        fun transformChannel(value: Int, rowIndex: Int): Int {
            val out = m[rowIndex * 5 + rowIndex] * value + m[rowIndex * 5 + 4]
            return out.toInt().coerceIn(0, 255)
        }

        // Charcoal ink (36, 32, 28) -> bright crisp white (>= 240)
        assertTrue(transformChannel(36, 0) >= 240)
        assertTrue(transformChannel(32, 1) >= 240)
        assertTrue(transformChannel(28, 2) >= 240)

        // Pure paper (255, 255, 255) -> pure black (0)
        assertEquals(0, transformChannel(255, 0))
        assertEquals(0, transformChannel(255, 1))
        assertEquals(0, transformChannel(255, 2))

        // Warm tan medallion (198, 165, 137) -> cool slate-blue (b > g > r)
        val r = transformChannel(198, 0)
        val g = transformChannel(165, 1)
        val b = transformChannel(137, 2)
        assertTrue(b > g && g > r)
    }

    @Test
    fun `offline prayer calculator computes fajr asr ghadwah rawhah offsets and madhab difference`() {
        val tz = TimeZone.getTimeZone("Asia/Riyadh")
        val shafiSettings = DuljahSettings(
            latitude = 21.3891,
            longitude = 39.8579,
            cityName = "مكة المكرمة",
            calculationMethod = PrayerCalculationMethod.UMM_AL_QURA,
            asrMadhab = AsrMadhab.SHAFI,
            ghadwahOffsetMinutes = 20,
            rawhahOffsetMinutes = 25,
        )
        val hanafiSettings = shafiSettings.copy(asrMadhab = AsrMadhab.HANAFI)

        val shafiSchedule = PrayerScheduleCalculator.calculateForDateKey("2026-06-15", shafiSettings, tz)
        val hanafiSchedule = PrayerScheduleCalculator.calculateForDateKey("2026-06-15", hanafiSettings, tz)

        assertEquals("2026-06-15", shafiSchedule.dateKey)
        assertTrue(shafiSchedule.asrMillis > shafiSchedule.fajrMillis)
        assertEquals(20 * 60_000L, shafiSchedule.ghadwahMillis - shafiSchedule.fajrMillis)
        assertEquals(25 * 60_000L, shafiSchedule.rawhahMillis - shafiSchedule.asrMillis)
        assertEquals(shafiSchedule.fajrMillis, hanafiSchedule.fajrMillis)
        assertTrue(hanafiSchedule.asrMillis > shafiSchedule.asrMillis)
    }

    @Test
    fun `next reminder countdown and same-day deduplication behave accurately across dates`() {
        val tz = TimeZone.getTimeZone("Africa/Cairo")
        val baseSettings = DuljahSettings(
            latitude = 30.0444,
            longitude = 31.2357,
            cityName = "القاهرة",
            calculationMethod = PrayerCalculationMethod.EGYPTIAN,
            asrMadhab = AsrMadhab.SHAFI,
            ghadwahOffsetMinutes = 20,
            rawhahOffsetMinutes = 20,
            morningEnabled = true,
            eveningEnabled = true,
        )

        val day1 = PrayerScheduleCalculator.calculateForDateKey("2026-06-15", baseSettings, tz)

        // 10 minutes before Ghadwah -> next is today's Ghadwah
        val beforeGhadwah = PrayerScheduleCalculator.computeNextReminder(
            nowMillis = day1.ghadwahMillis - 10 * 60_000L,
            settings = baseSettings,
            timeZone = tz,
        )
        assertNotNull(beforeGhadwah)
        assertEquals(NextWirdReminderKind.GHADWAH, beforeGhadwah!!.kind)
        assertFalse(beforeGhadwah.isTomorrow)

        // 5 minutes after Ghadwah -> due reminder is MORNING when not yet sent today
        val dueBeforeMark = PrayerScheduleCalculator.findDueReminder(
            nowMillis = day1.ghadwahMillis + 5 * 60_000L,
            settings = baseSettings,
            timeZone = tz,
        )
        assertEquals(ReminderSlot.MORNING, dueBeforeMark)

        // Once recorded for day1, findDueReminder must return null (prevents duplicate) and next countdown moves to Rawhah
        val afterMarkSettings = baseSettings.copy(lastSentGhadwahDate = day1.dateKey)
        assertNull(
            PrayerScheduleCalculator.findDueReminder(
                nowMillis = day1.ghadwahMillis + 6 * 60_000L,
                settings = afterMarkSettings,
                timeZone = tz,
            )
        )
        val nextAfterGhadwah = PrayerScheduleCalculator.computeNextReminder(
            nowMillis = day1.ghadwahMillis + 6 * 60_000L,
            settings = afterMarkSettings,
            timeZone = tz,
        )
        assertNotNull(nextAfterGhadwah)
        assertEquals(NextWirdReminderKind.RAWHAH, nextAfterGhadwah!!.kind)
        assertFalse(nextAfterGhadwah.isTomorrow)

        // After both today's alerts were sent, countdown points to tomorrow's Ghadwah
        val bothSentSettings = afterMarkSettings.copy(lastSentRawhahDate = day1.dateKey)
        val nextTomorrow = PrayerScheduleCalculator.computeNextReminder(
            nowMillis = day1.rawhahMillis + 5 * 60_000L,
            settings = bothSentSettings,
            timeZone = tz,
        )
        assertNotNull(nextTomorrow)
        assertEquals(NextWirdReminderKind.GHADWAH, nextTomorrow!!.kind)
        assertTrue(nextTomorrow.isTomorrow)

        // Nearest preset city offline detection
        assertEquals("القاهرة", PrayerScheduleCalculator.findNearestPresetCity(30.05, 31.24)?.name)
        assertEquals("مكة المكرمة", PrayerScheduleCalculator.findNearestPresetCity(21.40, 39.85)?.name)
    }

    @Test
    fun `midad models start empty and filtering formatting and practice math behave accurately`() {
        val emptyReflection = ReflectionEntry()
        assertEquals("", emptyReflection.title)
        assertEquals("", emptyReflection.content)
        assertTrue(emptyReflection.tags.isEmpty())
        assertEquals(0, emptyReflection.wordCount)
        assertEquals(0, emptyReflection.estimatedReadingMinutes)

        val emptyTracker = DailyPracticeTracker()
        assertEquals("", emptyTracker.title)
        assertEquals(0, emptyTracker.targetCount)
        assertEquals(0, emptyTracker.currentCount)
        assertEquals(0f, emptyTracker.progressFraction, 0.0001f)
        assertFalse(emptyTracker.isCompletedToday)

        val first = ReflectionEntry(
            id = 1L,
            title = "أ",
            content = "سكون القلب عند الفجر",
            category = ReflectionCategory.ILLUMINATION,
            tags = listOf("فجر", "خشوع"),
            isFavorite = true,
        )
        val second = ReflectionEntry(
            id = 2L,
            title = "ب",
            content = "تلاوة متدبرة",
            category = ReflectionCategory.MEDITATION,
            tags = listOf("قرآن"),
            isArchived = true,
        )

        val activeFiltered = MidadFilterEngine.filterReflections(
            entries = listOf(first, second),
            archiveFilter = MidadArchiveFilter.ACTIVE,
            category = ReflectionCategory.ILLUMINATION,
            tag = "فجر",
            query = "الفجر",
        )
        assertEquals(listOf(first), activeFiltered)

        val archivedOnly = MidadFilterEngine.filterReflections(
            entries = listOf(first, second),
            archiveFilter = MidadArchiveFilter.ARCHIVED,
            category = null,
            tag = null,
            query = "",
        )
        assertEquals(listOf(second), archivedOnly)

        val encodedTags = MidadFormatting.encodeTags(listOf(" وسم١ ", "وسم٢", "وسم١", ""))
        assertEquals(listOf("وسم١", "وسم٢"), MidadFormatting.decodeTags(encodedTags))

        assertEquals(4, MidadFormatting.countWords("بسم الله الرحمن الرحيم"))
        assertEquals(1, MidadFormatting.estimateReadingMinutes("بسم الله الرحمن الرحيم"))
        assertTrue(MidadFormatting.formatShareText(first).contains("[إشراقة]"))

        val tracker = DailyPracticeTracker(
            id = 10L,
            title = "بند اختبار",
            targetCount = 100,
            currentCount = 25,
        )
        assertEquals(0.25f, tracker.progressFraction, 0.0001f)
    }

    @Test
    fun `midad keeps section separate from category when filtering thoughts and adhkar`() {
        val meditationThought = ReflectionEntry(
            id = 11L,
            title = "تأمل في السكينة",
            section = ReflectionSection.THOUGHTS,
            category = ReflectionCategory.MEDITATION,
        )
        val meditationDhikr = ReflectionEntry(
            id = 12L,
            title = "تأمل بعد الذكر",
            section = ReflectionSection.ADHKAR,
            category = ReflectionCategory.MEDITATION,
        )
        val adhkar = ReflectionEntry(
            id = 13L,
            title = "ورد الاستغفار",
            section = ReflectionSection.ADHKAR,
            category = ReflectionCategory.DHIKR_DUA,
        )

        val adhkarMeditations = MidadFilterEngine.filterReflections(
            entries = listOf(meditationThought, meditationDhikr, adhkar),
            section = ReflectionSection.ADHKAR,
            archiveFilter = MidadArchiveFilter.ACTIVE,
            category = ReflectionCategory.MEDITATION,
            tag = null,
            query = "تأمل",
        )
        assertEquals(listOf(meditationDhikr), adhkarMeditations)
        assertEquals(
            listOf(adhkar),
            MidadFilterEngine.filterReflections(
                entries = listOf(meditationThought, meditationDhikr, adhkar),
                section = ReflectionSection.ADHKAR,
                archiveFilter = MidadArchiveFilter.ACTIVE,
                category = ReflectionCategory.DHIKR_DUA,
                tag = null,
                query = "",
            ),
        )
    }

    @Test
    fun `opening midad does not trigger practice rollover while tracker is hidden`() {
        val viewModelFile = listOf(
            java.io.File("src/main/java/com/example/midad/MidadViewModel.kt"),
            java.io.File("app/src/main/java/com/example/midad/MidadViewModel.kt"),
        ).first { it.exists() }.readText()
        val screenFile = listOf(
            java.io.File("src/main/java/com/example/midad/MidadScreen.kt"),
            java.io.File("app/src/main/java/com/example/midad/MidadScreen.kt"),
        ).first { it.exists() }.readText()

        assertFalse(viewModelFile.contains("repository.ensureDailyRollover()"))
        assertFalse(viewModelFile.contains("fun refreshPracticeDay"))
        assertFalse(screenFile.contains("refreshPracticeDay()"))
        assertFalse(screenFile.contains("LaunchedEffect(uiState.activeTab)"))
    }

    @Test
    fun `theme mode defaults to system and resolves dark and light settings across all modes`() {
        assertEquals(ThemeMode.SYSTEM, DuljahSettings().themeMode)
        assertTrue(resolveUseDarkTheme(ThemeMode.SYSTEM, isSystemDark = true))
        assertFalse(resolveUseDarkTheme(ThemeMode.SYSTEM, isSystemDark = false))
        assertTrue(resolveUseDarkTheme(ThemeMode.DARK, isSystemDark = false))
        assertTrue(resolveUseDarkTheme(ThemeMode.DARK, isSystemDark = true))
        assertFalse(resolveUseDarkTheme(ThemeMode.LIGHT, isSystemDark = true))
        assertFalse(resolveUseDarkTheme(ThemeMode.LIGHT, isSystemDark = false))
    }

    @Test
    fun `recitation bookmark enforces single moveable active marker and smooth scroll request`() {
        val empty = RecitationBookmark()
        assertFalse(empty.isSet)
        assertFalse(RecitationBookmark(surahNumber = 0, ayahNumber = 1).isSet)
        assertFalse(RecitationBookmark(surahNumber = 115, ayahNumber = 1).isSet)
        assertFalse(RecitationBookmark(surahNumber = 2, ayahNumber = 0).isSet)

        val baqarah255 = RecitationBookmark(
            surahNumber = 2,
            ayahNumber = 255,
            pageNumber = 42,
            surahName = "البقرة",
            updatedAt = 1_700_000_000_000L,
        )
        assertTrue(baqarah255.isSet)
        assertEquals(1_700_000_000_000L, baqarah255.updatedAt)

        assertEquals(
            "تم وضع علامة التلاوة على هذه الآية",
            resolveRecitationBookmarkActionMessage(empty, targetSurahNumber = 2, targetAyahNumber = 255),
        )
        assertEquals(
            "علامة التلاوة محفوظة على هذه الآية",
            resolveRecitationBookmarkActionMessage(baqarah255, targetSurahNumber = 2, targetAyahNumber = 255),
        )
        assertEquals(
            "تم نقل علامة التلاوة إلى هذه الآية",
            resolveRecitationBookmarkActionMessage(baqarah255, targetSurahNumber = 18, targetAyahNumber = 10),
        )

        val smoothReq = ScrollToAyahRequest(surahNumber = 18, ayahNumber = 10, smooth = true)
        assertTrue(smoothReq.smooth)
        assertEquals(18, smoothReq.surahNumber)
        assertEquals(10, smoothReq.ayahNumber)

        val imageBm = RecitationBookmark(
            surahNumber = 2,
            ayahNumber = 1,
            pageNumber = 42,
            surahName = "البقرة",
            xPercent = 0.64f,
            yPercent = 0.37f,
            updatedAt = 1_700_000_000_001L,
        )
        assertTrue(imageBm.hasImageCoordinates)
        assertTrue(imageBm.isSet)
        assertFalse(imageBm.copy(xPercent = -0.1f).hasImageCoordinates)
        assertFalse(imageBm.copy(yPercent = 1.2f).hasImageCoordinates)
        assertFalse(imageBm.copy(xPercent = null).hasImageCoordinates)

        assertEquals("تم وضع علامة التلاوة", resolveImageBookmarkActionMessage(empty))
        assertEquals("تم نقل علامة التلاوة", resolveImageBookmarkActionMessage(imageBm))

        val pageReq = ScrollToPageRequest(pageNumber = 42, pulseBookmark = true, seq = 1L)
        assertEquals(42, pageReq.pageNumber)
        assertTrue(pageReq.pulseBookmark)

        val defaultTasbih = TasbihState()
        assertEquals(0, defaultTasbih.target)
        assertEquals(0, defaultTasbih.currentCount)
        assertTrue(TASBIH_TARGETS.contains(0))
        assertTrue(TASBIH_TARGETS.contains(33))
    }
}
