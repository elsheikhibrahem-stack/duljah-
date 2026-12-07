package com.example.model

import com.example.prayer.AsrMadhab
import com.example.prayer.PrayerCalculationMethod

enum class ThemeMode(val key: String) {
    SYSTEM("system"),
    DARK("dark"),
    LIGHT("light");

    companion object {
        fun fromKey(key: String?): ThemeMode = when (key) {
            "dark" -> DARK
            "light" -> LIGHT
            else -> SYSTEM
        }
    }
}

enum class SectionGroup {
    CORE_TIMES,
    SPECIAL_AWRAD,
}

enum class SectionId(val key: String) {
    MORNING("morning"),
    EVENING("evening"),
    NIGHT("night"),
    DAILY("daily"),
    SAMMANI_WIRD("sammaniWird"),
    SIR_AL_ASRAR("sirAlAsrar"),
    NIGHT_SUPPLICATIONS("nightSupplications"),
    OPENING_MORNING("openingMorning"),
    SUPPLICATIONS("supplications");

    val isLongReading: Boolean
        get() = this == NIGHT_SUPPLICATIONS || this == SAMMANI_WIRD || this == SIR_AL_ASRAR

    companion object {
        fun fromKey(key: String?): SectionId =
            entries.firstOrNull { it.key == key } ?: MORNING
    }
}

data class DhikrSection(
    val id: SectionId,
    val title: String,
    val subtitle: String,
    val group: SectionGroup,
    val itemCountLabel: String,
)

data class DhikrItem(
    val id: String,
    val section: SectionId,
    val title: String,
    val text: String,
    val count: Int,
    val virtue: String,
)

data class DuljahSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val showTashkeel: Boolean = true,
    val haptics: Boolean = true,
    val fontScale: Float = 1.0f,
    val dailyGoal: Int = 100,
    val morningEnabled: Boolean = true,
    val eveningEnabled: Boolean = true,
    val nightEnabled: Boolean = false,
    val morningTime: String = "06:30",
    val eveningTime: String = "17:30",
    val nightTime: String = "22:30",
    val latitude: Double = 21.3891,
    val longitude: Double = 39.8579,
    val cityName: String = "مكة المكرمة",
    val calculationMethod: PrayerCalculationMethod = PrayerCalculationMethod.UMM_AL_QURA,
    val asrMadhab: AsrMadhab = AsrMadhab.SHAFI,
    val ghadwahOffsetMinutes: Int = 20,
    val rawhahOffsetMinutes: Int = 20,
    val lastSentGhadwahDate: String = "",
    val lastSentRawhahDate: String = "",
)

data class DailyProgress(
    val date: String = "",
    val total: Int = 0,
    val itemProgress: Map<String, Int> = emptyMap(),
)

data class ReadingBookmark(
    val itemIndex: Int = 0,
    val itemOffset: Int = 0,
    val percent: Float = 0f,
    val hasSavedBookmark: Boolean = false,
)

data class PersonalNote(
    val id: Long = 0,
    val title: String,
    val body: String,
    val createdAt: Long,
)

data class TasbihState(
    val phrase: String = "تسبيح حر",
    val target: Int = 33,
    val currentCount: Int = 0,
    val rounds: Int = 0,
)
