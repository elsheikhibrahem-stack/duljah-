package com.example

import com.example.model.DuljahSettings
import com.example.notifications.ExactAlarmScheduleMode
import com.example.notifications.ReminderScheduler
import com.example.prayer.AsrMadhab
import com.example.prayer.CitySearchEngine
import com.example.prayer.PrayerAlertConfig
import com.example.prayer.PrayerAlertMode
import com.example.prayer.PrayerCalculationMethod
import com.example.prayer.PrayerScheduleCalculator
import com.example.prayer.PrayerSoundCatalog
import com.example.prayer.PrayerType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.util.TimeZone

class PrayerSystemUnitTest {

    private fun resolveProjectFile(relativeUnderApp: String): File {
        return listOf(
            File(relativeUnderApp),
            File("app/$relativeUnderApp"),
        ).first { it.exists() }
    }

    @Test
    fun `bundled cities json has 6000 entries license and supports bilingual arabic and english search`() {
        val citiesFile = resolveProjectFile("src/main/assets/data/cities.json")
        val licenseFile = resolveProjectFile("src/main/assets/data/CITIES_LICENSE.txt")

        val licenseText = licenseFile.readText()
        assertTrue(licenseText.contains("GeoNames"))
        assertTrue(licenseText.contains("4.0"))

        val cities = citiesFile.inputStream().use { CitySearchEngine.parseCitiesJson(it) }
        assertEquals(6000, cities.size)

        val makkahAr = CitySearchEngine.search(cities, "مكة")
        assertTrue(makkahAr.any { it.nameEn == "Makkah" && it.timeZoneId == "Asia/Riyadh" })

        val riyadhEn = CitySearchEngine.search(cities, "Riyadh")
        assertTrue(riyadhEn.any { it.nameEn == "Riyadh" && it.countryCode == "SA" })

        val londonAr = CitySearchEngine.search(cities, "لندن")
        assertTrue(londonAr.any { it.nameEn == "London" && it.timeZoneId == "Europe/London" })

        val cairoAr = CitySearchEngine.search(cities, "القاهرة")
        assertTrue(cairoAr.any { it.nameEn == "Cairo" && it.timeZoneId == "Africa/Cairo" })

        // GPS nearest-city lookup offline
        val nearestLondon = CitySearchEngine.findNearestCity(cities, 51.5074, -0.1278)
        assertNotNull(nearestLondon)
        assertEquals("London", nearestLondon!!.first.nameEn)
        assertEquals("Europe/London", nearestLondon.first.timeZoneId)

        val nearestCairo = CitySearchEngine.findNearestCity(cities, 30.05, 31.24)
        assertNotNull(nearestCairo)
        assertEquals("Africa/Cairo", nearestCairo!!.first.timeZoneId)
    }

    @Test
    fun `five prayers compute chronologically across cities timezones dst and never trigger sunrise adhan`() {
        val londonSettings = DuljahSettings(
            latitude = 51.5085,
            longitude = -0.1257,
            cityName = "لندن",
            cityCountryCode = "GB",
            cityTimeZoneId = "Europe/London",
            calculationMethod = PrayerCalculationMethod.MUSLIM_WORLD_LEAGUE,
            asrMadhab = AsrMadhab.SHAFI,
        )
        val nySettings = DuljahSettings(
            latitude = 40.7143,
            longitude = -74.0060,
            cityName = "نيويورك",
            cityCountryCode = "US",
            cityTimeZoneId = "America/New_York",
            calculationMethod = PrayerCalculationMethod.NORTH_AMERICA,
            asrMadhab = AsrMadhab.SHAFI,
        )

        val londonTz = londonSettings.resolvedTimeZone()
        val nyTz = nySettings.resolvedTimeZone()
        assertEquals("Europe/London", londonTz.id)
        assertEquals("America/New_York", nyTz.id)

        val londonBeforeDst = PrayerScheduleCalculator.calculateForDateKey("2026-03-28", londonSettings, londonTz)
        val londonAfterDst = PrayerScheduleCalculator.calculateForDateKey("2026-03-30", londonSettings, londonTz)

        listOf(londonBeforeDst, londonAfterDst).forEach { s ->
            assertTrue(s.fajrMillis < s.sunriseMillis)
            assertTrue(s.sunriseMillis < s.dhuhrMillis)
            assertTrue(s.dhuhrMillis < s.asrMillis)
            assertTrue(s.asrMillis < s.maghribMillis)
            assertTrue(s.maghribMillis < s.ishaMillis)
        }

        // DST spring-forward in Europe/London happens on 2026-03-29: Dhuhr local clock shifts by ~1 hour
        val dhuhrBefore = PrayerScheduleCalculator.formatClockTime(londonBeforeDst.dhuhrMillis, londonTz, useArabicIndic = false)
        val dhuhrAfter = PrayerScheduleCalculator.formatClockTime(londonAfterDst.dhuhrMillis, londonTz, useArabicIndic = false)
        assertTrue(dhuhrBefore.startsWith("12:"))
        assertTrue(dhuhrAfter.startsWith("01:"))

        // New York Dhuhr occurs hours after London Dhuhr
        val nyDay = PrayerScheduleCalculator.calculateForDateKey("2026-03-30", nySettings, nyTz)
        assertTrue(nyDay.dhuhrMillis > londonAfterDst.dhuhrMillis + 3 * 3600_000L)

        // Next prayer strictly skips Sunrise (even right before Sunrise)
        val rightBeforeSunrise = londonAfterDst.sunriseMillis - 60_000L
        val nextAfterFajr = PrayerScheduleCalculator.computeNextPrayer(rightBeforeSunrise, londonSettings, londonTz)
        assertEquals(PrayerType.DHUHR, nextAfterFajr.prayer)
        assertFalse(nextAfterFajr.isTomorrow)

        // After Isha rolls over to tomorrow's Fajr
        val afterIsha = londonAfterDst.ishaMillis + 120_000L
        val nextTomorrow = PrayerScheduleCalculator.computeNextPrayer(afterIsha, londonSettings, londonTz)
        assertEquals(PrayerType.FAJR, nextTomorrow.prayer)
        assertTrue(nextTomorrow.isTomorrow)
        assertTrue(nextTomorrow.targetMillis > afterIsha)

        // PrayerType enum excludes Sunrise completely
        assertEquals(5, PrayerType.entries.size)
        assertFalse(PrayerType.entries.any { it.key.equals("sunrise", ignoreCase = true) })
    }

    @Test
    fun `bundled audio files and fajr specific adhan selection rules are enforced`() {
        val rawDir = resolveProjectFile("src/main/res/raw")
        val rawNames = rawDir.listFiles()?.map { it.nameWithoutExtension }?.toSet().orEmpty()

        assertEquals(3, PrayerSoundCatalog.FAJR_ADHAN_OPTIONS.size)
        assertEquals(5, PrayerSoundCatalog.GENERAL_ADHAN_OPTIONS.size)
        assertEquals(14, PrayerSoundCatalog.SHORT_ALERT_OPTIONS.size)

        (PrayerSoundCatalog.ALL_ADHAN_OPTIONS + PrayerSoundCatalog.SHORT_ALERT_OPTIONS).forEach { opt ->
            assertTrue("Missing raw audio ${opt.id}", rawNames.contains(opt.id))
            assertNotEquals(0, PrayerSoundCatalog.resolveRawResId(opt.id))
        }

        // Fajr enforces Fajr-specific Adhan files
        val fajrOptions = PrayerSoundCatalog.adhanOptionsFor(PrayerType.FAJR)
        assertTrue(fajrOptions.all { it.isFajrSpecific })
        assertEquals(
            PrayerSoundCatalog.DEFAULT_FAJR_ADHAN_ID,
            PrayerSoundCatalog.resolveAdhanIdForPrayer(PrayerType.FAJR, "adhan_qatami"),
        )
        assertEquals(
            "adhan_toubar_fajr",
            PrayerSoundCatalog.resolveAdhanIdForPrayer(PrayerType.FAJR, "adhan_toubar_fajr"),
        )

        // Non-Fajr uses general Adhans
        assertEquals(
            "adhan_qatami",
            PrayerSoundCatalog.resolveAdhanIdForPrayer(PrayerType.MAGHRIB, "adhan_qatami"),
        )
    }

    @Test
    fun `prayer deduplication skips already sent today and exact alarm mode resolves fallback`() {
        val tz = TimeZone.getTimeZone("Asia/Riyadh")
        val settings = DuljahSettings(
            latitude = 21.4266,
            longitude = 39.8256,
            cityName = "مكة المكرمة",
            cityCountryCode = "SA",
            cityTimeZoneId = "Asia/Riyadh",
            prayerAlertConfigs = mapOf(
                PrayerType.FAJR to PrayerAlertConfig(PrayerAlertMode.ADHAN, "adhan_alafasy_fajr", "alert_drop"),
                PrayerType.DHUHR to PrayerAlertConfig(PrayerAlertMode.SHORT_ALERT, "adhan_alafasy", "alert_bird"),
                PrayerType.ASR to PrayerAlertConfig(PrayerAlertMode.VIBRATE, "adhan_alafasy", "alert_drop"),
                PrayerType.MAGHRIB to PrayerAlertConfig(PrayerAlertMode.SILENT, "adhan_alafasy", "alert_drop"),
                PrayerType.ISHA to PrayerAlertConfig(PrayerAlertMode.ADHAN, "adhan_nafees", "alert_drop"),
            ),
        )

        val day1 = PrayerScheduleCalculator.calculateForDateKey("2026-06-15", settings, tz)
        val beforeDhuhr = day1.dhuhrMillis - 10 * 60_000L

        // Not sent yet -> schedules today's Dhuhr
        val triggerToday = PrayerScheduleCalculator.nextTriggerMillisForPrayer(
            nowMillis = beforeDhuhr,
            prayer = PrayerType.DHUHR,
            settings = settings,
            timeZone = tz,
        )
        assertEquals(day1.dhuhrMillis, triggerToday)

        // Already marked sent today -> must schedule tomorrow's Dhuhr (deduplication)
        val sentTodaySettings = settings.copy(
            lastSentPrayerDates = mapOf(PrayerType.DHUHR to day1.dateKey),
        )
        val triggerAfterSent = PrayerScheduleCalculator.nextTriggerMillisForPrayer(
            nowMillis = beforeDhuhr,
            prayer = PrayerType.DHUHR,
            settings = sentTodaySettings,
            timeZone = tz,
        )
        val day2 = PrayerScheduleCalculator.calculateForDateKey("2026-06-16", settings, tz)
        assertEquals(day2.dhuhrMillis, triggerAfterSent)

        // Silent mode resolves properly in settings
        assertEquals(PrayerAlertMode.SILENT, settings.alertConfigFor(PrayerType.MAGHRIB).mode)

        // Exact alarm fallback verification
        assertEquals(ExactAlarmScheduleMode.EXACT, ReminderScheduler.resolveScheduleMode(true))
        assertEquals(ExactAlarmScheduleMode.INEXACT_FALLBACK, ReminderScheduler.resolveScheduleMode(false))
    }
}
