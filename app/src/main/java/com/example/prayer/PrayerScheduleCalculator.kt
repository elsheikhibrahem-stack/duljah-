package com.example.prayer

import com.batoulapps.adhan.CalculationMethod
import com.batoulapps.adhan.Coordinates
import com.batoulapps.adhan.Madhab
import com.batoulapps.adhan.PrayerTimes
import com.batoulapps.adhan.data.DateComponents
import com.example.model.DuljahSettings
import com.example.notifications.ReminderSlot
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

object PrayerScheduleCalculator {

    private const val MILLIS_PER_MINUTE = 60_000L
    private const val DUE_WINDOW_MILLIS = 3 * 60 * MILLIS_PER_MINUTE

    val PRESET_CITIES: List<PresetCity> = listOf(
        PresetCity("مكة المكرمة", "السعودية", 21.4266, 39.8256, PrayerCalculationMethod.UMM_AL_QURA, "Asia/Riyadh"),
        PresetCity("المدينة المنورة", "السعودية", 24.4686, 39.6142, PrayerCalculationMethod.UMM_AL_QURA, "Asia/Riyadh"),
        PresetCity("الرياض", "السعودية", 24.6877, 46.7219, PrayerCalculationMethod.UMM_AL_QURA, "Asia/Riyadh"),
        PresetCity("جدة", "السعودية", 21.4901, 39.1862, PrayerCalculationMethod.UMM_AL_QURA, "Asia/Riyadh"),
        PresetCity("القاهرة", "مصر", 30.0626, 31.2497, PrayerCalculationMethod.EGYPTIAN, "Africa/Cairo"),
        PresetCity("الإسكندرية", "مصر", 31.2018, 29.9158, PrayerCalculationMethod.EGYPTIAN, "Africa/Cairo"),
        PresetCity("عمّان", "الأردن", 31.9552, 35.9450, PrayerCalculationMethod.MUSLIM_WORLD_LEAGUE, "Asia/Amman"),
        PresetCity("القدس", "فلسطين", 31.7683, 35.2137, PrayerCalculationMethod.MUSLIM_WORLD_LEAGUE, "Asia/Jerusalem"),
        PresetCity("دمشق", "سوريا", 33.5102, 36.2913, PrayerCalculationMethod.MUSLIM_WORLD_LEAGUE, "Asia/Damascus"),
        PresetCity("بغداد", "العراق", 33.3406, 44.4009, PrayerCalculationMethod.MUSLIM_WORLD_LEAGUE, "Asia/Baghdad"),
        PresetCity("دبي", "الإمارات", 25.0772, 55.3093, PrayerCalculationMethod.DUBAI, "Asia/Dubai"),
        PresetCity("أبو ظبي", "الإمارات", 24.4512, 54.3970, PrayerCalculationMethod.DUBAI, "Asia/Dubai"),
        PresetCity("الدوحة", "قطر", 25.2854, 51.5310, PrayerCalculationMethod.QATAR, "Asia/Qatar"),
        PresetCity("الكويت", "الكويت", 29.3759, 47.9774, PrayerCalculationMethod.KUWAIT, "Asia/Kuwait"),
        PresetCity("المنامة", "البحرين", 26.2285, 50.5860, PrayerCalculationMethod.UMM_AL_QURA, "Asia/Bahrain"),
        PresetCity("مسقط", "عُمان", 23.5880, 58.3829, PrayerCalculationMethod.UMM_AL_QURA, "Asia/Muscat"),
        PresetCity("صنعاء", "اليمن", 15.3545, 44.2065, PrayerCalculationMethod.UMM_AL_QURA, "Asia/Aden"),
        PresetCity("الخرطوم", "السودان", 15.5518, 32.5324, PrayerCalculationMethod.EGYPTIAN, "Africa/Khartoum"),
        PresetCity("الرباط", "المغرب", 34.0132, -6.8326, PrayerCalculationMethod.MUSLIM_WORLD_LEAGUE, "Africa/Casablanca"),
        PresetCity("الدار البيضاء", "المغرب", 33.5883, -7.6114, PrayerCalculationMethod.MUSLIM_WORLD_LEAGUE, "Africa/Casablanca"),
        PresetCity("الجزائر", "الجزائر", 36.7323, 3.0875, PrayerCalculationMethod.MUSLIM_WORLD_LEAGUE, "Africa/Algiers"),
        PresetCity("تونس", "تونس", 36.8065, 10.1815, PrayerCalculationMethod.MUSLIM_WORLD_LEAGUE, "Africa/Tunis"),
        PresetCity("طرابلس", "ليبيا", 32.8874, 13.1873, PrayerCalculationMethod.EGYPTIAN, "Africa/Tripoli"),
        PresetCity("إسطنبول", "تركيا", 41.0138, 28.9497, PrayerCalculationMethod.MUSLIM_WORLD_LEAGUE, "Europe/Istanbul"),
        PresetCity("كوالالمبور", "ماليزيا", 3.1412, 101.6865, PrayerCalculationMethod.SINGAPORE, "Asia/Kuala_Lumpur"),
        PresetCity("جاكرتا", "إندونيسيا", -6.2146, 106.8451, PrayerCalculationMethod.SINGAPORE, "Asia/Jakarta"),
        PresetCity("لندن", "المملكة المتحدة", 51.5085, -0.1257, PrayerCalculationMethod.MUSLIM_WORLD_LEAGUE, "Europe/London"),
    )

    fun calculateForTimestamp(
        timestampMillis: Long,
        settings: DuljahSettings,
        timeZone: TimeZone = settings.resolvedTimeZone(),
    ): DailyPrayerSchedule {
        val cal = Calendar.getInstance(timeZone).apply {
            timeInMillis = timestampMillis
        }
        return calculateForCalendar(cal, settings)
    }

    fun calculateForDateKey(
        dateKey: String,
        settings: DuljahSettings,
        timeZone: TimeZone = settings.resolvedTimeZone(),
    ): DailyPrayerSchedule {
        val parts = dateKey.split("-")
        val cal = Calendar.getInstance(timeZone)
        if (parts.size == 3) {
            val year = parts[0].toIntOrNull()
            val month = parts[1].toIntOrNull()
            val day = parts[2].toIntOrNull()
            if (year != null && month != null && day != null) {
                cal.set(Calendar.YEAR, year)
                cal.set(Calendar.MONTH, month - 1)
                cal.set(Calendar.DAY_OF_MONTH, day)
                cal.set(Calendar.HOUR_OF_DAY, 12)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
            }
        }
        return calculateForCalendar(cal, settings)
    }

    fun calculateForCalendar(
        calendar: Calendar,
        settings: DuljahSettings,
    ): DailyPrayerSchedule {
        val lat = settings.latitude.coerceIn(-89.9, 89.9)
        val lon = settings.longitude.coerceIn(-180.0, 180.0)
        val coordinates = Coordinates(lat, lon)
        val dateComponents = DateComponents(
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH) + 1,
            calendar.get(Calendar.DAY_OF_MONTH),
        )
        val params = settings.calculationMethod.toAdhanMethod().parameters.apply {
            madhab = settings.asrMadhab.toAdhanMadhab()
        }
        val prayerTimes = PrayerTimes(coordinates, dateComponents, params)

        val fajrMillis = truncateSeconds(prayerTimes.fajr.time)
        val sunriseMillis = truncateSeconds(prayerTimes.sunrise.time)
        val dhuhrMillis = truncateSeconds(prayerTimes.dhuhr.time)
        val asrMillis = truncateSeconds(prayerTimes.asr.time)
        val maghribMillis = truncateSeconds(prayerTimes.maghrib.time)
        val ishaMillis = truncateSeconds(prayerTimes.isha.time)

        val ghadwahOffset = settings.ghadwahOffsetMinutes.coerceIn(0, 180)
        val rawhahOffset = settings.rawhahOffsetMinutes.coerceIn(0, 180)
        val ghadwahMillis = fajrMillis + ghadwahOffset * MILLIS_PER_MINUTE
        val rawhahMillis = asrMillis + rawhahOffset * MILLIS_PER_MINUTE

        return DailyPrayerSchedule(
            dateKey = formatDateKey(calendar.timeInMillis, calendar.timeZone),
            timeZoneId = calendar.timeZone.id,
            fajrMillis = fajrMillis,
            sunriseMillis = sunriseMillis,
            dhuhrMillis = dhuhrMillis,
            asrMillis = asrMillis,
            maghribMillis = maghribMillis,
            ishaMillis = ishaMillis,
            ghadwahMillis = ghadwahMillis,
            rawhahMillis = rawhahMillis,
        )
    }

    /**
     * Computes the next obligatory prayer strictly after [nowMillis] across the 5 prayers only
     * (Fajr, Dhuhr, Asr, Maghrib, Isha). Sunrise is intentionally excluded.
     */
    fun computeNextPrayer(
        nowMillis: Long,
        settings: DuljahSettings,
        timeZone: TimeZone = settings.resolvedTimeZone(),
    ): NextPrayerCountdown {
        val todayCal = Calendar.getInstance(timeZone).apply {
            timeInMillis = nowMillis
        }
        val todaySchedule = calculateForCalendar(todayCal, settings)

        val upcomingToday = PrayerType.entries
            .map { prayer -> prayer to todaySchedule.timeFor(prayer) }
            .firstOrNull { (_, targetMillis) -> targetMillis > nowMillis }

        if (upcomingToday != null) {
            val (prayer, target) = upcomingToday
            return NextPrayerCountdown(
                prayer = prayer,
                targetMillis = target,
                remainingMillis = (target - nowMillis).coerceAtLeast(0L),
                isTomorrow = false,
            )
        }

        val tomorrowCal = Calendar.getInstance(timeZone).apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, 1)
        }
        val tomorrowSchedule = calculateForCalendar(tomorrowCal, settings)
        val tomorrowFajr = tomorrowSchedule.fajrMillis
        return NextPrayerCountdown(
            prayer = PrayerType.FAJR,
            targetMillis = tomorrowFajr,
            remainingMillis = (tomorrowFajr - nowMillis).coerceAtLeast(0L),
            isTomorrow = true,
        )
    }

    fun nextTriggerMillisForPrayer(
        nowMillis: Long,
        prayer: PrayerType,
        settings: DuljahSettings,
        timeZone: TimeZone = settings.resolvedTimeZone(),
    ): Long {
        val todayCal = Calendar.getInstance(timeZone).apply {
            timeInMillis = nowMillis
        }
        val todaySchedule = calculateForCalendar(todayCal, settings)
        val todayKey = todaySchedule.dateKey
        val todayTarget = todaySchedule.timeFor(prayer)
        val alreadySentToday = settings.lastSentPrayerDates[prayer] == todayKey

        if (!alreadySentToday && todayTarget > nowMillis) {
            return todayTarget
        }

        val tomorrowCal = Calendar.getInstance(timeZone).apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, 1)
        }
        val tomorrowSchedule = calculateForCalendar(tomorrowCal, settings)
        return tomorrowSchedule.timeFor(prayer)
    }

    fun computeNextReminder(
        nowMillis: Long,
        settings: DuljahSettings,
        timeZone: TimeZone = settings.resolvedTimeZone(),
    ): NextWirdCountdown? {
        if (!settings.morningEnabled && !settings.eveningEnabled) return null

        val todayCal = Calendar.getInstance(timeZone).apply {
            timeInMillis = nowMillis
        }
        val todaySchedule = calculateForCalendar(todayCal, settings)
        val todayKey = todaySchedule.dateKey

        val candidates = mutableListOf<NextWirdCountdown>()

        if (settings.morningEnabled &&
            todaySchedule.ghadwahMillis > nowMillis &&
            settings.lastSentGhadwahDate != todayKey
        ) {
            candidates.add(
                NextWirdCountdown(
                    kind = NextWirdReminderKind.GHADWAH,
                    title = "أذكار الغدوة",
                    targetMillis = todaySchedule.ghadwahMillis,
                    remainingMillis = (todaySchedule.ghadwahMillis - nowMillis).coerceAtLeast(0L),
                    isTomorrow = false,
                )
            )
        }

        if (settings.eveningEnabled &&
            todaySchedule.rawhahMillis > nowMillis &&
            settings.lastSentRawhahDate != todayKey
        ) {
            candidates.add(
                NextWirdCountdown(
                    kind = NextWirdReminderKind.RAWHAH,
                    title = "أذكار الروحة",
                    targetMillis = todaySchedule.rawhahMillis,
                    remainingMillis = (todaySchedule.rawhahMillis - nowMillis).coerceAtLeast(0L),
                    isTomorrow = false,
                )
            )
        }

        if (candidates.isEmpty()) {
            val tomorrowCal = Calendar.getInstance(timeZone).apply {
                timeInMillis = nowMillis
                add(Calendar.DAY_OF_YEAR, 1)
            }
            val tomorrowSchedule = calculateForCalendar(tomorrowCal, settings)
            if (settings.morningEnabled) {
                candidates.add(
                    NextWirdCountdown(
                        kind = NextWirdReminderKind.GHADWAH,
                        title = "أذكار الغدوة",
                        targetMillis = tomorrowSchedule.ghadwahMillis,
                        remainingMillis = (tomorrowSchedule.ghadwahMillis - nowMillis).coerceAtLeast(0L),
                        isTomorrow = true,
                    )
                )
            }
            if (settings.eveningEnabled) {
                candidates.add(
                    NextWirdCountdown(
                        kind = NextWirdReminderKind.RAWHAH,
                        title = "أذكار الروحة",
                        targetMillis = tomorrowSchedule.rawhahMillis,
                        remainingMillis = (tomorrowSchedule.rawhahMillis - nowMillis).coerceAtLeast(0L),
                        isTomorrow = true,
                    )
                )
            }
        }

        return candidates.minByOrNull { it.targetMillis }
    }

    /**
     * Checks if Ghadwah or Rawhah is currently due and has not yet been sent for today's date.
     */
    fun findDueReminder(
        nowMillis: Long,
        settings: DuljahSettings,
        timeZone: TimeZone = settings.resolvedTimeZone(),
    ): ReminderSlot? {
        val schedule = calculateForTimestamp(nowMillis, settings, timeZone)
        val todayKey = schedule.dateKey

        if (settings.morningEnabled && settings.lastSentGhadwahDate != todayKey) {
            val diff = nowMillis - schedule.ghadwahMillis
            if (diff in 0L..DUE_WINDOW_MILLIS) {
                return ReminderSlot.MORNING
            }
        }

        if (settings.eveningEnabled && settings.lastSentRawhahDate != todayKey) {
            val diff = nowMillis - schedule.rawhahMillis
            if (diff in 0L..DUE_WINDOW_MILLIS) {
                return ReminderSlot.EVENING
            }
        }

        return null
    }

    fun nextTriggerMillisForSlot(
        nowMillis: Long,
        slot: ReminderSlot,
        settings: DuljahSettings,
        timeZone: TimeZone = settings.resolvedTimeZone(),
    ): Long {
        val todayCal = Calendar.getInstance(timeZone).apply {
            timeInMillis = nowMillis
        }
        val todaySchedule = calculateForCalendar(todayCal, settings)
        val todayKey = todaySchedule.dateKey

        val todayTarget = when (slot) {
            ReminderSlot.MORNING -> todaySchedule.ghadwahMillis
            ReminderSlot.EVENING -> todaySchedule.rawhahMillis
            ReminderSlot.NIGHT -> return nowMillis
        }

        val alreadySentToday = when (slot) {
            ReminderSlot.MORNING -> settings.lastSentGhadwahDate == todayKey
            ReminderSlot.EVENING -> settings.lastSentRawhahDate == todayKey
            ReminderSlot.NIGHT -> false
        }

        if (!alreadySentToday && todayTarget > nowMillis) {
            return todayTarget
        }

        val tomorrowCal = Calendar.getInstance(timeZone).apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, 1)
        }
        val tomorrowSchedule = calculateForCalendar(tomorrowCal, settings)
        return when (slot) {
            ReminderSlot.MORNING -> tomorrowSchedule.ghadwahMillis
            ReminderSlot.EVENING -> tomorrowSchedule.rawhahMillis
            ReminderSlot.NIGHT -> nowMillis
        }
    }

    fun formatDateKey(
        millis: Long,
        timeZone: TimeZone = TimeZone.getDefault(),
    ): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            this.timeZone = timeZone
        }
        return formatter.format(Date(millis))
    }

    fun formatClockTime(
        millis: Long,
        timeZone: TimeZone = TimeZone.getDefault(),
        useArabicIndic: Boolean = true,
    ): String {
        val cal = Calendar.getInstance(timeZone).apply {
            timeInMillis = millis
        }
        val hour24 = cal.get(Calendar.HOUR_OF_DAY)
        val minute = cal.get(Calendar.MINUTE)
        val isPm = hour24 >= 12
        val hour12 = when (val h = hour24 % 12) {
            0 -> 12
            else -> h
        }
        val period = if (isPm) "م" else "ص"
        val formatted = String.format(Locale.US, "%02d:%02d %s", hour12, minute, period)
        return if (useArabicIndic) toArabicIndic(formatted) else formatted
    }

    fun formatCountdown(
        remainingMillis: Long,
        useArabicIndic: Boolean = true,
    ): String {
        val totalSeconds = (remainingMillis / 1000L).coerceAtLeast(0L)
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        val formatted = String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
        return if (useArabicIndic) toArabicIndic(formatted) else formatted
    }

    fun toArabicIndic(text: String): String {
        val digits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
        return buildString(text.length) {
            for (ch in text) {
                if (ch in '0'..'9') {
                    append(digits[ch - '0'])
                } else {
                    append(ch)
                }
            }
        }
    }

    fun findNearestPresetCity(
        latitude: Double,
        longitude: Double,
        maxDistanceKm: Double = 60.0,
    ): PresetCity? {
        var bestCity: PresetCity? = null
        var bestDistance = Double.MAX_VALUE
        for (city in PRESET_CITIES) {
            val distance = haversineKm(latitude, longitude, city.latitude, city.longitude)
            if (distance < bestDistance) {
                bestDistance = distance
                bestCity = city
            }
        }
        return if (bestCity != null && bestDistance <= maxDistanceKm) bestCity else null
    }

    private fun truncateSeconds(millis: Long): Long = (millis / 1000L) * 1000L

    private fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2.0) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2.0)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }

    private fun PrayerCalculationMethod.toAdhanMethod(): CalculationMethod = when (this) {
        PrayerCalculationMethod.UMM_AL_QURA -> CalculationMethod.UMM_AL_QURA
        PrayerCalculationMethod.MUSLIM_WORLD_LEAGUE -> CalculationMethod.MUSLIM_WORLD_LEAGUE
        PrayerCalculationMethod.EGYPTIAN -> CalculationMethod.EGYPTIAN
        PrayerCalculationMethod.KARACHI -> CalculationMethod.KARACHI
        PrayerCalculationMethod.NORTH_AMERICA -> CalculationMethod.NORTH_AMERICA
        PrayerCalculationMethod.DUBAI -> CalculationMethod.DUBAI
        PrayerCalculationMethod.KUWAIT -> CalculationMethod.KUWAIT
        PrayerCalculationMethod.QATAR -> CalculationMethod.QATAR
        PrayerCalculationMethod.SINGAPORE -> CalculationMethod.SINGAPORE
    }

    private fun AsrMadhab.toAdhanMadhab(): Madhab = when (this) {
        AsrMadhab.SHAFI -> Madhab.SHAFI
        AsrMadhab.HANAFI -> Madhab.HANAFI
    }
}
