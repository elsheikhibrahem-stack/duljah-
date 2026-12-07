package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.DailyProgress
import com.example.model.DuljahSettings
import com.example.model.ReadingBookmark
import com.example.model.TasbihState
import com.example.model.ThemeMode
import com.example.mushaf.model.MushafLastPosition
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val Context.duljahDataStore: DataStore<Preferences> by preferencesDataStore(name = "duljah_prefs_v1")

class DuljahPreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode_v2")
        val SHOW_TASHKEEL = booleanPreferencesKey("show_tashkeel")
        val HAPTICS = booleanPreferencesKey("haptics")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val DAILY_GOAL = intPreferencesKey("daily_goal")
        val MORNING_ENABLED = booleanPreferencesKey("morning_enabled")
        val EVENING_ENABLED = booleanPreferencesKey("evening_enabled")
        val NIGHT_ENABLED = booleanPreferencesKey("night_enabled")
        val MORNING_TIME = stringPreferencesKey("morning_time")
        val EVENING_TIME = stringPreferencesKey("evening_time")
        val NIGHT_TIME = stringPreferencesKey("night_time")

        val PROGRESS_DATE = stringPreferencesKey("progress_date")
        val PROGRESS_TOTAL = intPreferencesKey("progress_total")
        val PROGRESS_ITEMS_JSON = stringPreferencesKey("progress_items_json")

        val SIR_BOOKMARK_INDEX = intPreferencesKey("sir_bookmark_index")
        val SIR_BOOKMARK_OFFSET = intPreferencesKey("sir_bookmark_offset")
        val SIR_BOOKMARK_PERCENT = floatPreferencesKey("sir_bookmark_percent")
        val SIR_HAS_BOOKMARK = booleanPreferencesKey("sir_has_bookmark")
        val SIR_LAST_PAGE = intPreferencesKey("sir_last_page")

        val MUSHAF_LAST_PAGE = intPreferencesKey("mushaf_last_page")
        val MUSHAF_LAST_SURAH = intPreferencesKey("mushaf_last_surah")
        val MUSHAF_LAST_AYAH = intPreferencesKey("mushaf_last_ayah")

        val TASBIH_PHRASE = stringPreferencesKey("tasbih_phrase")
        val TASBIH_TARGET = intPreferencesKey("tasbih_target")
        val TASBIH_CURRENT_COUNT = intPreferencesKey("tasbih_current_count")
        val TASBIH_ROUNDS = intPreferencesKey("tasbih_rounds")
    }

    private val systemDateTicker = MutableStateFlow(todayKey())

    fun refreshSystemDate() {
        val latest = todayKey()
        if (systemDateTicker.value != latest) {
            systemDateTicker.value = latest
        }
    }

    val settingsFlow: Flow<DuljahSettings> = context.duljahDataStore.data.map { prefs ->
        DuljahSettings(
            themeMode = ThemeMode.fromKey(prefs[Keys.THEME_MODE]),
            showTashkeel = prefs[Keys.SHOW_TASHKEEL] ?: true,
            haptics = prefs[Keys.HAPTICS] ?: true,
            fontScale = (prefs[Keys.FONT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.45f),
            dailyGoal = (prefs[Keys.DAILY_GOAL] ?: 100).coerceAtLeast(10),
            morningEnabled = prefs[Keys.MORNING_ENABLED] ?: true,
            eveningEnabled = prefs[Keys.EVENING_ENABLED] ?: true,
            nightEnabled = prefs[Keys.NIGHT_ENABLED] ?: false,
            morningTime = prefs[Keys.MORNING_TIME] ?: "06:30",
            eveningTime = prefs[Keys.EVENING_TIME] ?: "17:30",
            nightTime = prefs[Keys.NIGHT_TIME] ?: "22:30",
        )
    }

    val progressFlow: Flow<DailyProgress> = combine(
        context.duljahDataStore.data,
        systemDateTicker,
    ) { prefs, today ->
        val savedDate = prefs[Keys.PROGRESS_DATE] ?: today
        if (savedDate != today) {
            DailyProgress(date = today, total = 0, itemProgress = emptyMap())
        } else {
            val total = prefs[Keys.PROGRESS_TOTAL] ?: 0
            val map = parseItemProgress(prefs[Keys.PROGRESS_ITEMS_JSON])
            DailyProgress(date = today, total = total, itemProgress = map)
        }
    }

    val sirBookmarkFlow: Flow<ReadingBookmark> = context.duljahDataStore.data.map { prefs ->
        ReadingBookmark(
            itemIndex = prefs[Keys.SIR_BOOKMARK_INDEX] ?: 0,
            itemOffset = prefs[Keys.SIR_BOOKMARK_OFFSET] ?: 0,
            percent = prefs[Keys.SIR_BOOKMARK_PERCENT] ?: 0f,
            hasSavedBookmark = prefs[Keys.SIR_HAS_BOOKMARK] ?: false,
        )
    }

    val sirLastPageFlow: Flow<Int> = context.duljahDataStore.data.map { prefs ->
        (prefs[Keys.SIR_LAST_PAGE] ?: 1).coerceAtLeast(1)
    }

    val mushafLastPositionFlow: Flow<MushafLastPosition> = context.duljahDataStore.data.map { prefs ->
        MushafLastPosition(
            pageNumber = (prefs[Keys.MUSHAF_LAST_PAGE] ?: 1).coerceAtLeast(1),
            surahNumber = (prefs[Keys.MUSHAF_LAST_SURAH] ?: 1).coerceIn(1, 114),
            ayahNumber = (prefs[Keys.MUSHAF_LAST_AYAH] ?: 1).coerceAtLeast(1),
        )
    }

    val tasbihStateFlow: Flow<TasbihState> = context.duljahDataStore.data.map { prefs ->
        TasbihState(
            phrase = prefs[Keys.TASBIH_PHRASE] ?: "تسبيح حر",
            target = (prefs[Keys.TASBIH_TARGET] ?: 33).coerceAtLeast(0),
            currentCount = (prefs[Keys.TASBIH_CURRENT_COUNT] ?: 0).coerceAtLeast(0),
            rounds = (prefs[Keys.TASBIH_ROUNDS] ?: 0).coerceAtLeast(0),
        )
    }

    suspend fun updateSettings(transform: (DuljahSettings) -> DuljahSettings) {
        context.duljahDataStore.edit { prefs ->
            val current = DuljahSettings(
                themeMode = ThemeMode.fromKey(prefs[Keys.THEME_MODE]),
                showTashkeel = prefs[Keys.SHOW_TASHKEEL] ?: true,
                haptics = prefs[Keys.HAPTICS] ?: true,
                fontScale = (prefs[Keys.FONT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.45f),
                dailyGoal = (prefs[Keys.DAILY_GOAL] ?: 100).coerceAtLeast(10),
                morningEnabled = prefs[Keys.MORNING_ENABLED] ?: true,
                eveningEnabled = prefs[Keys.EVENING_ENABLED] ?: true,
                nightEnabled = prefs[Keys.NIGHT_ENABLED] ?: false,
                morningTime = prefs[Keys.MORNING_TIME] ?: "06:30",
                eveningTime = prefs[Keys.EVENING_TIME] ?: "17:30",
                nightTime = prefs[Keys.NIGHT_TIME] ?: "22:30",
            )
            val updated = transform(current)
            prefs[Keys.THEME_MODE] = updated.themeMode.key
            prefs[Keys.SHOW_TASHKEEL] = updated.showTashkeel
            prefs[Keys.HAPTICS] = updated.haptics
            prefs[Keys.FONT_SCALE] = updated.fontScale.coerceIn(0.85f, 1.45f)
            prefs[Keys.DAILY_GOAL] = updated.dailyGoal.coerceIn(10, 5000)
            prefs[Keys.MORNING_ENABLED] = updated.morningEnabled
            prefs[Keys.EVENING_ENABLED] = updated.eveningEnabled
            prefs[Keys.NIGHT_ENABLED] = updated.nightEnabled
            prefs[Keys.MORNING_TIME] = updated.morningTime
            prefs[Keys.EVENING_TIME] = updated.eveningTime
            prefs[Keys.NIGHT_TIME] = updated.nightTime
        }
    }

    suspend fun incrementDhikr(itemId: String, amount: Int = 1) {
        val today = todayKey()
        systemDateTicker.value = today
        context.duljahDataStore.edit { prefs ->
            val savedDate = prefs[Keys.PROGRESS_DATE] ?: today
            val currentTotal = if (savedDate == today) (prefs[Keys.PROGRESS_TOTAL] ?: 0) else 0
            val currentMap = if (savedDate == today) {
                parseItemProgress(prefs[Keys.PROGRESS_ITEMS_JSON]).toMutableMap()
            } else {
                mutableMapOf()
            }
            currentMap[itemId] = (currentMap[itemId] ?: 0) + amount
            prefs[Keys.PROGRESS_DATE] = today
            prefs[Keys.PROGRESS_TOTAL] = currentTotal + amount
            prefs[Keys.PROGRESS_ITEMS_JSON] = encodeItemProgress(currentMap)
        }
    }

    suspend fun resetDhikr(itemId: String) {
        val today = todayKey()
        systemDateTicker.value = today
        context.duljahDataStore.edit { prefs ->
            val savedDate = prefs[Keys.PROGRESS_DATE] ?: today
            if (savedDate != today) {
                prefs[Keys.PROGRESS_DATE] = today
                prefs[Keys.PROGRESS_TOTAL] = 0
                prefs[Keys.PROGRESS_ITEMS_JSON] = "{}"
                return@edit
            }
            val currentMap = parseItemProgress(prefs[Keys.PROGRESS_ITEMS_JSON]).toMutableMap()
            val removed = currentMap.remove(itemId) ?: 0
            val currentTotal = prefs[Keys.PROGRESS_TOTAL] ?: 0
            prefs[Keys.PROGRESS_TOTAL] = (currentTotal - removed).coerceAtLeast(0)
            prefs[Keys.PROGRESS_ITEMS_JSON] = encodeItemProgress(currentMap)
        }
    }

    suspend fun resetDhikrItems(itemIds: Collection<String>) {
        if (itemIds.isEmpty()) return
        val today = todayKey()
        systemDateTicker.value = today
        context.duljahDataStore.edit { prefs ->
            val savedDate = prefs[Keys.PROGRESS_DATE] ?: today
            if (savedDate != today) {
                prefs[Keys.PROGRESS_DATE] = today
                prefs[Keys.PROGRESS_TOTAL] = 0
                prefs[Keys.PROGRESS_ITEMS_JSON] = "{}"
                return@edit
            }
            val currentMap = parseItemProgress(prefs[Keys.PROGRESS_ITEMS_JSON]).toMutableMap()
            var changed = false
            itemIds.forEach { id ->
                if (currentMap.remove(id) != null) {
                    changed = true
                }
            }
            if (changed) {
                prefs[Keys.PROGRESS_ITEMS_JSON] = encodeItemProgress(currentMap)
            }
        }
    }

    suspend fun clearAllDhikrItemProgress() {
        context.duljahDataStore.edit { prefs ->
            prefs[Keys.PROGRESS_ITEMS_JSON] = "{}"
        }
    }

    suspend fun resetToday() {
        val today = todayKey()
        systemDateTicker.value = today
        context.duljahDataStore.edit { prefs ->
            prefs[Keys.PROGRESS_DATE] = today
            prefs[Keys.PROGRESS_TOTAL] = 0
            prefs[Keys.PROGRESS_ITEMS_JSON] = "{}"
        }
    }

    suspend fun tapTasbih(freeTasbihItemId: String): Boolean {
        val today = todayKey()
        systemDateTicker.value = today
        var completedRound = false
        context.duljahDataStore.edit { prefs ->
            val target = (prefs[Keys.TASBIH_TARGET] ?: 33).coerceAtLeast(0)
            val currentCount = (prefs[Keys.TASBIH_CURRENT_COUNT] ?: 0).coerceAtLeast(0)
            val rounds = (prefs[Keys.TASBIH_ROUNDS] ?: 0).coerceAtLeast(0)

            val nextRaw = currentCount + 1
            if (target > 0 && nextRaw >= target) {
                completedRound = true
                prefs[Keys.TASBIH_CURRENT_COUNT] = 0
                prefs[Keys.TASBIH_ROUNDS] = rounds + 1
            } else {
                prefs[Keys.TASBIH_CURRENT_COUNT] = nextRaw
            }

            val savedDate = prefs[Keys.PROGRESS_DATE] ?: today
            val currentTotal = if (savedDate == today) (prefs[Keys.PROGRESS_TOTAL] ?: 0) else 0
            val currentMap = if (savedDate == today) {
                parseItemProgress(prefs[Keys.PROGRESS_ITEMS_JSON]).toMutableMap()
            } else {
                mutableMapOf()
            }
            currentMap[freeTasbihItemId] = (currentMap[freeTasbihItemId] ?: 0) + 1
            prefs[Keys.PROGRESS_DATE] = today
            prefs[Keys.PROGRESS_TOTAL] = currentTotal + 1
            prefs[Keys.PROGRESS_ITEMS_JSON] = encodeItemProgress(currentMap)
        }
        return completedRound
    }

    suspend fun undoTasbihTap() {
        context.duljahDataStore.edit { prefs ->
            val currentCount = (prefs[Keys.TASBIH_CURRENT_COUNT] ?: 0).coerceAtLeast(0)
            if (currentCount > 0) {
                prefs[Keys.TASBIH_CURRENT_COUNT] = currentCount - 1
            }
        }
    }

    suspend fun resetTasbihSession(resetRounds: Boolean) {
        context.duljahDataStore.edit { prefs ->
            prefs[Keys.TASBIH_CURRENT_COUNT] = 0
            if (resetRounds) {
                prefs[Keys.TASBIH_ROUNDS] = 0
            }
        }
    }

    suspend fun selectTasbihPhrase(phrase: String) {
        val trimmed = phrase.trim().ifBlank { "تسبيح حر" }
        context.duljahDataStore.edit { prefs ->
            prefs[Keys.TASBIH_PHRASE] = trimmed
            prefs[Keys.TASBIH_CURRENT_COUNT] = 0
        }
    }

    suspend fun selectTasbihTarget(target: Int) {
        val safeTarget = target.coerceAtLeast(0)
        context.duljahDataStore.edit { prefs ->
            prefs[Keys.TASBIH_TARGET] = safeTarget
            val current = (prefs[Keys.TASBIH_CURRENT_COUNT] ?: 0).coerceAtLeast(0)
            if (safeTarget > 0 && current >= safeTarget) {
                prefs[Keys.TASBIH_CURRENT_COUNT] = 0
            }
        }
    }

    suspend fun saveSirAlAsrarBookmark(itemIndex: Int, itemOffset: Int, percent: Float) {
        context.duljahDataStore.edit { prefs ->
            prefs[Keys.SIR_BOOKMARK_INDEX] = itemIndex.coerceAtLeast(0)
            prefs[Keys.SIR_BOOKMARK_OFFSET] = itemOffset.coerceAtLeast(0)
            prefs[Keys.SIR_BOOKMARK_PERCENT] = percent.coerceIn(0f, 100f)
            prefs[Keys.SIR_HAS_BOOKMARK] = true
        }
    }

    suspend fun saveSirLastPage(pageNumber: Int) {
        context.duljahDataStore.edit { prefs ->
            prefs[Keys.SIR_LAST_PAGE] = pageNumber.coerceAtLeast(1)
        }
    }

    suspend fun saveMushafLastPosition(pageNumber: Int, surahNumber: Int, ayahNumber: Int) {
        context.duljahDataStore.edit { prefs ->
            prefs[Keys.MUSHAF_LAST_PAGE] = pageNumber.coerceAtLeast(1)
            prefs[Keys.MUSHAF_LAST_SURAH] = surahNumber.coerceIn(1, 114)
            prefs[Keys.MUSHAF_LAST_AYAH] = ayahNumber.coerceAtLeast(1)
        }
    }

    suspend fun saveMushafLastPage(pageNumber: Int) {
        context.duljahDataStore.edit { prefs ->
            prefs[Keys.MUSHAF_LAST_PAGE] = pageNumber.coerceAtLeast(1)
        }
    }

    private fun parseItemProgress(jsonStr: String?): Map<String, Int> {
        if (jsonStr.isNullOrBlank()) return emptyMap()
        return try {
            val obj = JSONObject(jsonStr)
            val result = LinkedHashMap<String, Int>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                result[key] = obj.optInt(key, 0)
            }
            result
        } catch (_: Throwable) {
            emptyMap()
        }
    }

    private fun encodeItemProgress(map: Map<String, Int>): String {
        val obj = JSONObject()
        for ((k, v) in map) {
            obj.put(k, v)
        }
        return obj.toString()
    }

    private fun todayKey(): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getDefault()
        }
        return formatter.format(Date())
    }
}
