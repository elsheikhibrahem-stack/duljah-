package com.example.prayer

import com.example.notifications.ReminderSlot
import java.util.TimeZone

enum class PrayerType(
    val key: String,
    val arabicName: String,
    val requestCode: Int,
) {
    FAJR("fajr", "الفجر", 2001),
    DHUHR("dhuhr", "الظهر", 2002),
    ASR("asr", "العصر", 2003),
    MAGHRIB("maghrib", "المغرب", 2004),
    ISHA("isha", "العشاء", 2005);

    companion object {
        fun fromKey(key: String?): PrayerType? = entries.firstOrNull { it.key == key }
    }
}

enum class PrayerAlertMode(
    val key: String,
    val arabicLabel: String,
) {
    ADHAN("adhan", "أذان"),
    SHORT_ALERT("short_alert", "تنبيه قصير"),
    VIBRATE("vibrate", "اهتزاز"),
    SILENT("silent", "صامت");

    companion object {
        fun fromKey(key: String?): PrayerAlertMode =
            entries.firstOrNull { it.key == key } ?: ADHAN
    }
}

data class PrayerAlertConfig(
    val mode: PrayerAlertMode = PrayerAlertMode.ADHAN,
    val adhanSoundId: String = PrayerSoundCatalog.DEFAULT_GENERAL_ADHAN_ID,
    val alertSoundId: String = PrayerSoundCatalog.DEFAULT_ALERT_ID,
)

enum class PrayerCalculationMethod(
    val key: String,
    val arabicName: String,
) {
    UMM_AL_QURA("umm_al_qura", "أم القرى (مكة المكرمة)"),
    MUSLIM_WORLD_LEAGUE("mwl", "رابطة العالم الإسلامي"),
    EGYPTIAN("egyptian", "الهيئة المصرية العامة للمساحة"),
    KARACHI("karachi", "جامعة العلوم الإسلامية بكراتشي"),
    NORTH_AMERICA("isna", "الجمعية الإسلامية بأمريكا الشمالية (ISNA)"),
    DUBAI("dubai", "دائرة الشؤون الإسلامية بدبي"),
    KUWAIT("kuwait", "وزارة الأوقاف الكويتية"),
    QATAR("qatar", "قطر"),
    SINGAPORE("singapore", "سنغافورة");

    companion object {
        fun fromKey(key: String?): PrayerCalculationMethod =
            entries.firstOrNull { it.key == key } ?: UMM_AL_QURA
    }
}

enum class AsrMadhab(
    val key: String,
    val arabicName: String,
) {
    SHAFI("shafi", "الجمهور (الشافعي والمالكي والحنبلي)"),
    HANAFI("hanafi", "المذهب الحنفي");

    companion object {
        fun fromKey(key: String?): AsrMadhab =
            entries.firstOrNull { it.key == key } ?: SHAFI
    }
}

data class CityRecord(
    val nameEn: String,
    val nameAr: String,
    val countryCode: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String,
    val recommendedMethod: PrayerCalculationMethod = inferCalculationMethod(countryCode, timeZoneId),
) {
    val primaryDisplayName: String
        get() = nameAr.ifBlank { nameEn }

    val secondaryDisplayLabel: String
        get() = buildString {
            if (nameAr.isNotBlank() && !nameAr.equals(nameEn, ignoreCase = true)) {
                append(nameEn)
                append(" · ")
            }
            append(countryCode)
            append(" · ")
            append(timeZoneId)
        }

    fun resolvedTimeZone(): TimeZone {
        val tz = TimeZone.getTimeZone(timeZoneId)
        return if (timeZoneId.isNotBlank() && tz.id == timeZoneId) tz else TimeZone.getDefault()
    }

    companion object {
        fun inferCalculationMethod(countryCode: String, timeZoneId: String): PrayerCalculationMethod {
            val code = countryCode.uppercase()
            return when (code) {
                "SA", "YE", "OM", "BH" -> PrayerCalculationMethod.UMM_AL_QURA
                "AE" -> PrayerCalculationMethod.DUBAI
                "KW" -> PrayerCalculationMethod.KUWAIT
                "QA" -> PrayerCalculationMethod.QATAR
                "EG", "SD", "LY" -> PrayerCalculationMethod.EGYPTIAN
                "PK", "IN", "BD", "AF" -> PrayerCalculationMethod.KARACHI
                "US", "CA" -> PrayerCalculationMethod.NORTH_AMERICA
                "SG", "MY", "ID", "BN" -> PrayerCalculationMethod.SINGAPORE
                else -> when {
                    timeZoneId.startsWith("America/") -> PrayerCalculationMethod.NORTH_AMERICA
                    timeZoneId == "Asia/Riyadh" -> PrayerCalculationMethod.UMM_AL_QURA
                    timeZoneId == "Africa/Cairo" -> PrayerCalculationMethod.EGYPTIAN
                    else -> PrayerCalculationMethod.MUSLIM_WORLD_LEAGUE
                }
            }
        }
    }
}

data class PresetCity(
    val name: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val recommendedMethod: PrayerCalculationMethod,
    val timeZoneId: String = TimeZone.getDefault().id,
)

data class DailyPrayerSchedule(
    val dateKey: String,
    val timeZoneId: String,
    val fajrMillis: Long,
    val sunriseMillis: Long,
    val dhuhrMillis: Long,
    val asrMillis: Long,
    val maghribMillis: Long,
    val ishaMillis: Long,
    val ghadwahMillis: Long,
    val rawhahMillis: Long,
) {
    fun timeFor(prayer: PrayerType): Long = when (prayer) {
        PrayerType.FAJR -> fajrMillis
        PrayerType.DHUHR -> dhuhrMillis
        PrayerType.ASR -> asrMillis
        PrayerType.MAGHRIB -> maghribMillis
        PrayerType.ISHA -> ishaMillis
    }
}

data class NextPrayerCountdown(
    val prayer: PrayerType,
    val targetMillis: Long,
    val remainingMillis: Long,
    val isTomorrow: Boolean,
)

enum class NextWirdReminderKind {
    GHADWAH,
    RAWHAH,
}

data class NextWirdCountdown(
    val kind: NextWirdReminderKind,
    val title: String,
    val targetMillis: Long,
    val remainingMillis: Long,
    val isTomorrow: Boolean,
)

data class InAppWirdAlert(
    val slot: ReminderSlot,
    val title: String,
    val body: String,
    val isTest: Boolean = false,
)
