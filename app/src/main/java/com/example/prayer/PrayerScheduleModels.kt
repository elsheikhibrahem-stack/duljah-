package com.example.prayer

import com.example.notifications.ReminderSlot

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

data class PresetCity(
    val name: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val recommendedMethod: PrayerCalculationMethod,
)

data class DailyPrayerSchedule(
    val dateKey: String,
    val fajrMillis: Long,
    val asrMillis: Long,
    val ghadwahMillis: Long,
    val rawhahMillis: Long,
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
