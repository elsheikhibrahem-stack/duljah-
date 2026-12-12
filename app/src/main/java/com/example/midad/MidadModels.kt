package com.example.midad

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

enum class ReflectionCategory(
    val key: String,
    val label: String,
) {
    THOUGHT("thought", "خاطرة"),
    ILLUMINATION("illumination", "إشراقة"),
    MEDITATION("meditation", "تأمل"),
    DHIKR_DUA("dhikr_dua", "ذكر ودعاء");

    companion object {
        fun fromKey(key: String?): ReflectionCategory =
            entries.firstOrNull { it.key == key } ?: THOUGHT
    }
}

/** The notebook section is intentionally separate from the user-facing category. */
enum class ReflectionSection(
    val key: String,
    val label: String,
) {
    THOUGHTS("thoughts", "الخواطر والإشراقات"),
    ADHKAR("adhkar", "الأذكار والتأمل");

    companion object {
        fun fromKey(key: String?): ReflectionSection =
            entries.firstOrNull { it.key == key } ?: THOUGHTS
    }
}

enum class ReflectionCardTone(
    val key: String,
    val label: String,
) {
    WARM_PAPER("warm_paper", "ورق دافئ"),
    SAND("sand", "رملي هادئ"),
    OLIVE_MIST("olive_mist", "زيتوني ناعم"),
    AMBER("amber", "عنبري لطيف"),
    STONE("stone", "حجري هادئ");

    companion object {
        fun fromKey(key: String?): ReflectionCardTone =
            entries.firstOrNull { it.key == key } ?: WARM_PAPER
    }
}

enum class MidadViewMode {
    LIST,
    GRID,
}

enum class MidadArchiveFilter {
    ACTIVE,
    FAVORITES,
    ARCHIVED,
}

enum class MidadSectionTab(val label: String) {
    THOUGHTS("الخواطر والإشراقات"),
    ADHKAR("الأذكار والتأمل"),
    DAILY_PRACTICE("الممارسة اليومية"),
}

data class ReflectionEntry(
    val id: Long = 0L,
    val title: String = "",
    val content: String = "",
    val section: ReflectionSection = ReflectionSection.THOUGHTS,
    val category: ReflectionCategory = ReflectionCategory.THOUGHT,
    val tags: List<String> = emptyList(),
    val cardTone: ReflectionCardTone = ReflectionCardTone.WARM_PAPER,
    val isPinned: Boolean = false,
    val isFavorite: Boolean = false,
    val isArchived: Boolean = false,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
) {
    val wordCount: Int
        get() = MidadFormatting.countWords(content)

    val estimatedReadingMinutes: Int
        get() = MidadFormatting.estimateReadingMinutes(content)
}

data class DailyPracticeTracker(
    val id: Long = 0L,
    val title: String = "",
    val targetCount: Int = 0,
    val currentCount: Int = 0,
    val dateKey: String = "",
    val isCompletedToday: Boolean = false,
) {
    val progressFraction: Float
        get() = if (targetCount <= 0) 0f else (currentCount.toFloat() / targetCount.toFloat()).coerceIn(0f, 1f)
}

object MidadFormatting {
    private const val TAG_SEPARATOR = "\u001F"

    fun countWords(text: String): Int {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return 0
        return trimmed.split(Regex("\\s+")).count { it.isNotBlank() }
    }

    fun estimateReadingMinutes(text: String): Int {
        val words = countWords(text)
        if (words == 0) return 0
        return ((words + 149) / 150).coerceAtLeast(1)
    }

    fun encodeTags(tags: List<String>): String =
        tags.map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .joinToString(TAG_SEPARATOR)

    fun decodeTags(encoded: String?): List<String> {
        if (encoded.isNullOrBlank()) return emptyList()
        return encoded.split(TAG_SEPARATOR)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
    }

    fun todayDateKey(nowMillis: Long = System.currentTimeMillis()): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getDefault()
        }
        return formatter.format(Date(nowMillis))
    }

    fun formatArabicDate(millis: Long): String {
        if (millis <= 0L) return ""
        val formatter = SimpleDateFormat("d MMMM yyyy · hh:mm a", Locale.forLanguageTag("ar")).apply {
            timeZone = TimeZone.getDefault()
        }
        return toArabicDigits(formatter.format(Date(millis)))
    }

    fun formatShareText(entry: ReflectionEntry): String = buildString {
        if (entry.title.isNotBlank()) {
            appendLine(entry.title.trim())
            appendLine()
        }
        if (entry.content.isNotBlank()) {
            appendLine(entry.content.trim())
            appendLine()
        }
        append("[")
        append(entry.category.label)
        append("]")
        if (entry.tags.isNotEmpty()) {
            append(" · ")
            append(entry.tags.joinToString(" ") { "#${it.replace(' ', '_')}" })
        }
        if (entry.createdAt > 0L) {
            appendLine()
            append(formatArabicDate(entry.createdAt))
        }
    }.trim()

    fun toArabicDigits(text: String): String {
        val digits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
        return buildString(text.length) {
            for (ch in text) {
                if (ch in '0'..'9') append(digits[ch - '0']) else append(ch)
            }
        }
    }
}
