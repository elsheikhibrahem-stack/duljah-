package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.DailyProgress
import com.example.model.DuljahSettings
import com.example.model.ReadingBookmark
import com.example.model.TasbihState
import com.example.model.ThemeMode
import com.example.mushaf.model.MushafLastPosition
import com.example.mushaf.model.RecitationBookmark
import com.example.notifications.ReminderSlot
import com.example.prayer.AsrMadhab
import com.example.prayer.PrayerAlertConfig
import com.example.prayer.PrayerAlertMode
import com.example.prayer.PrayerCalculationMethod
import com.example.prayer.PrayerSoundCatalog
import com.example.prayer.PrayerType
import com.example.widget.DuljahWidgetRefresh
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

        val PRAYER_LATITUDE = doublePreferencesKey("prayer_latitude")
        val PRAYER_LONGITUDE = doublePreferencesKey("prayer_longitude")
        val PRAYER_CITY_NAME = stringPreferencesKey("prayer_city_name")
        val PRAYER_CITY_COUNTRY = stringPreferencesKey("prayer_city_country")
        val PRAYER_CITY_TIMEZONE = stringPreferencesKey("prayer_city_timezone")
        val PRAYER_CALC_METHOD = stringPreferencesKey("prayer_calc_method")
        val PRAYER_ASR_MADHAB = stringPreferencesKey("prayer_asr_madhab")
        val GHADWAH_OFFSET_MINUTES = intPreferencesKey("ghadwah_offset_minutes")
        val RAWHAH_OFFSET_MINUTES = intPreferencesKey("rawhah_offset_minutes")
        val LAST_SENT_GHADWAH_DATE = stringPreferencesKey("last_sent_ghadwah_date")
        val LAST_SENT_RAWHAH_DATE = stringPreferencesKey("last_sent_rawhah_date")
        val PRAYER_ALERT_CONFIGS_JSON = stringPreferencesKey("prayer_alert_configs_json")
        val LAST_SENT_PRAYER_DATES_JSON = stringPreferencesKey("last_sent_prayer_dates_json")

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

        val RECITATION_BOOKMARK_SURAH = intPreferencesKey("recitation_bookmark_surah")
        val RECITATION_BOOKMARK_AYAH = intPreferencesKey("recitation_bookmark_ayah")
        val RECITATION_BOOKMARK_PAGE = intPreferencesKey("recitation_bookmark_page")
        val RECITATION_BOOKMARK_SURAH_NAME = stringPreferencesKey("recitation_bookmark_surah_name")
        val RECITATION_BOOKMARK_X_PERCENT = floatPreferencesKey("recitation_bookmark_x_percent")
        val RECITATION_BOOKMARK_Y_PERCENT = floatPreferencesKey("recitation_bookmark_y_percent")
        val RECITATION_BOOKMARK_TIMESTAMP = longPreferencesKey("recitation_bookmark_timestamp")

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
        readSettingsFromPrefs(prefs)
    }

    private fun readSettingsFromPrefs(prefs: Preferences): DuljahSettings = DuljahSettings(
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
        latitude = (prefs[Keys.PRAYER_LATITUDE] ?: 21.4266).coerceIn(-89.9, 89.9),
        longitude = (prefs[Keys.PRAYER_LONGITUDE] ?: 39.8256).coerceIn(-180.0, 180.0),
        cityName = prefs[Keys.PRAYER_CITY_NAME]?.takeIf { it.isNotBlank() } ?: "مكة المكرمة",
        cityCountryCode = prefs[Keys.PRAYER_CITY_COUNTRY]?.takeIf { it.isNotBlank() } ?: "SA",
        cityTimeZoneId = prefs[Keys.PRAYER_CITY_TIMEZONE]?.takeIf { it.isNotBlank() } ?: "Asia/Riyadh",
        calculationMethod = PrayerCalculationMethod.fromKey(prefs[Keys.PRAYER_CALC_METHOD]),
        asrMadhab = AsrMadhab.fromKey(prefs[Keys.PRAYER_ASR_MADHAB]),
        ghadwahOffsetMinutes = (prefs[Keys.GHADWAH_OFFSET_MINUTES] ?: 20).coerceIn(0, 180),
        rawhahOffsetMinutes = (prefs[Keys.RAWHAH_OFFSET_MINUTES] ?: 20).coerceIn(0, 180),
        lastSentGhadwahDate = prefs[Keys.LAST_SENT_GHADWAH_DATE] ?: "",
        lastSentRawhahDate = prefs[Keys.LAST_SENT_RAWHAH_DATE] ?: "",
        prayerAlertConfigs = parsePrayerAlertConfigs(prefs[Keys.PRAYER_ALERT_CONFIGS_JSON]),
        lastSentPrayerDates = parseLastSentPrayerDates(prefs[Keys.LAST_SENT_PRAYER_DATES_JSON]),
    )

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

    val recitationBookmarkFlow: Flow<RecitationBookmark> = context.duljahDataStore.data.map { prefs ->
        val surah = prefs[Keys.RECITATION_BOOKMARK_SURAH] ?: 0
        val ayah = prefs[Keys.RECITATION_BOOKMARK_AYAH] ?: 0
        val page = (prefs[Keys.RECITATION_BOOKMARK_PAGE] ?: 0)
        val xPct = prefs[Keys.RECITATION_BOOKMARK_X_PERCENT]?.takeIf { it in 0f..1f }
        val yPct = prefs[Keys.RECITATION_BOOKMARK_Y_PERCENT]?.takeIf { it in 0f..1f }
        val hasImageCoords = page >= 1 && xPct != null && yPct != null
        if (hasImageCoords || (surah in 1..114 && ayah >= 1)) {
            RecitationBookmark(
                surahNumber = surah.coerceIn(1, 114),
                ayahNumber = ayah.coerceAtLeast(1),
                pageNumber = page.coerceAtLeast(1),
                surahName = prefs[Keys.RECITATION_BOOKMARK_SURAH_NAME]?.takeIf { it.isNotBlank() },
                xPercent = if (hasImageCoords) xPct else null,
                yPercent = if (hasImageCoords) yPct else null,
                updatedAt = (prefs[Keys.RECITATION_BOOKMARK_TIMESTAMP] ?: 0L).coerceAtLeast(0L),
            )
        } else {
            RecitationBookmark()
        }
    }

    val tasbihStateFlow: Flow<TasbihState> = context.duljahDataStore.data.map { prefs ->
        TasbihState(
            phrase = prefs[Keys.TASBIH_PHRASE] ?: "تسبيح حر",
            target = (prefs[Keys.TASBIH_TARGET] ?: 0).coerceAtLeast(0),
            currentCount = (prefs[Keys.TASBIH_CURRENT_COUNT] ?: 0).coerceAtLeast(0),
            rounds = (prefs[Keys.TASBIH_ROUNDS] ?: 0).coerceAtLeast(0),
        )
    }

    suspend fun updateSettings(transform: (DuljahSettings) -> DuljahSettings) {
        context.duljahDataStore.edit { prefs ->
            val current = readSettingsFromPrefs(prefs)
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
            prefs[Keys.PRAYER_LATITUDE] = updated.latitude.coerceIn(-89.9, 89.9)
            prefs[Keys.PRAYER_LONGITUDE] = updated.longitude.coerceIn(-180.0, 180.0)
            prefs[Keys.PRAYER_CITY_NAME] = updated.cityName.trim().ifBlank { "موقعي الحالي" }
            prefs[Keys.PRAYER_CITY_COUNTRY] = updated.cityCountryCode.trim().uppercase()
            prefs[Keys.PRAYER_CITY_TIMEZONE] = updated.cityTimeZoneId.trim().ifBlank { TimeZone.getDefault().id }
            prefs[Keys.PRAYER_CALC_METHOD] = updated.calculationMethod.key
            prefs[Keys.PRAYER_ASR_MADHAB] = updated.asrMadhab.key
            prefs[Keys.GHADWAH_OFFSET_MINUTES] = updated.ghadwahOffsetMinutes.coerceIn(0, 180)
            prefs[Keys.RAWHAH_OFFSET_MINUTES] = updated.rawhahOffsetMinutes.coerceIn(0, 180)
            prefs[Keys.LAST_SENT_GHADWAH_DATE] = updated.lastSentGhadwahDate
            prefs[Keys.LAST_SENT_RAWHAH_DATE] = updated.lastSentRawhahDate
            prefs[Keys.PRAYER_ALERT_CONFIGS_JSON] = encodePrayerAlertConfigs(updated.prayerAlertConfigs)
            prefs[Keys.LAST_SENT_PRAYER_DATES_JSON] = encodeLastSentPrayerDates(updated.lastSentPrayerDates)
        }
        DuljahWidgetRefresh.all(context)
    }

    /**
     * Atomically marks [slot] as sent for [dateKey] (YYYY-MM-DD).
     * Returns true if this call was the first to record it for [dateKey], or false if already sent today.
     */
    suspend fun tryMarkReminderSentForDate(
        slot: ReminderSlot,
        dateKey: String,
    ): Pair<Boolean, DuljahSettings> {
        var didMark = false
        var resultingSettings = DuljahSettings()
        context.duljahDataStore.edit { prefs ->
            val current = readSettingsFromPrefs(prefs)
            resultingSettings = when (slot) {
                ReminderSlot.MORNING -> {
                    if (current.morningEnabled && current.lastSentGhadwahDate != dateKey) {
                        didMark = true
                        prefs[Keys.LAST_SENT_GHADWAH_DATE] = dateKey
                        current.copy(lastSentGhadwahDate = dateKey)
                    } else {
                        current
                    }
                }
                ReminderSlot.EVENING -> {
                    if (current.eveningEnabled && current.lastSentRawhahDate != dateKey) {
                        didMark = true
                        prefs[Keys.LAST_SENT_RAWHAH_DATE] = dateKey
                        current.copy(lastSentRawhahDate = dateKey)
                    } else {
                        current
                    }
                }
                ReminderSlot.NIGHT -> {
                    didMark = current.nightEnabled
                    current
                }
            }
        }
        return didMark to resultingSettings
    }

    /**
     * Atomically marks obligatory [prayer] alert as sent for [dateKey] (YYYY-MM-DD in city timezone).
     * Prevents duplicate notifications/Adhans for the same prayer occurrence.
     */
    suspend fun tryMarkPrayerSentForDate(
        prayer: PrayerType,
        dateKey: String,
    ): Pair<Boolean, DuljahSettings> {
        var didMark = false
        var resultingSettings = DuljahSettings()
        context.duljahDataStore.edit { prefs ->
            val current = readSettingsFromPrefs(prefs)
            val config = current.alertConfigFor(prayer)
            val alreadySent = current.lastSentPrayerDates[prayer] == dateKey
            if (config.mode != PrayerAlertMode.SILENT && !alreadySent) {
                didMark = true
                val nextMap = current.lastSentPrayerDates.toMutableMap().apply {
                    put(prayer, dateKey)
                }
                prefs[Keys.LAST_SENT_PRAYER_DATES_JSON] = encodeLastSentPrayerDates(nextMap)
                resultingSettings = current.copy(lastSentPrayerDates = nextMap)
            } else {
                resultingSettings = current
            }
        }
        return didMark to resultingSettings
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
            val target = (prefs[Keys.TASBIH_TARGET] ?: 0).coerceAtLeast(0)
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
        DuljahWidgetRefresh.tasbih(context)
        return completedRound
    }

    suspend fun undoTasbihTap() {
        context.duljahDataStore.edit { prefs ->
            val currentCount = (prefs[Keys.TASBIH_CURRENT_COUNT] ?: 0).coerceAtLeast(0)
            if (currentCount > 0) {
                prefs[Keys.TASBIH_CURRENT_COUNT] = currentCount - 1
            }
        }
        DuljahWidgetRefresh.tasbih(context)
    }

    suspend fun resetTasbihSession(resetRounds: Boolean) {
        context.duljahDataStore.edit { prefs ->
            prefs[Keys.TASBIH_CURRENT_COUNT] = 0
            if (resetRounds) {
                prefs[Keys.TASBIH_ROUNDS] = 0
            }
        }
        DuljahWidgetRefresh.tasbih(context)
    }

    suspend fun selectTasbihPhrase(phrase: String) {
        val trimmed = phrase.trim().ifBlank { "تسبيح حر" }
        context.duljahDataStore.edit { prefs ->
            prefs[Keys.TASBIH_PHRASE] = trimmed
            prefs[Keys.TASBIH_CURRENT_COUNT] = 0
        }
        DuljahWidgetRefresh.tasbih(context)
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
        DuljahWidgetRefresh.tasbih(context)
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
        DuljahWidgetRefresh.mushaf(context)
    }

    suspend fun saveMushafLastPage(pageNumber: Int) {
        context.duljahDataStore.edit { prefs ->
            prefs[Keys.MUSHAF_LAST_PAGE] = pageNumber.coerceAtLeast(1)
        }
        DuljahWidgetRefresh.mushaf(context)
    }

    suspend fun saveRecitationBookmark(
        surahNumber: Int,
        ayahNumber: Int,
        pageNumber: Int,
        surahName: String?,
        xPercent: Float? = null,
        yPercent: Float? = null,
        timestampMillis: Long = System.currentTimeMillis(),
    ) {
        context.duljahDataStore.edit { prefs ->
            prefs[Keys.RECITATION_BOOKMARK_SURAH] = surahNumber.coerceIn(1, 114)
            prefs[Keys.RECITATION_BOOKMARK_AYAH] = ayahNumber.coerceAtLeast(1)
            prefs[Keys.RECITATION_BOOKMARK_PAGE] = pageNumber.coerceAtLeast(1)
            if (!surahName.isNullOrBlank()) {
                prefs[Keys.RECITATION_BOOKMARK_SURAH_NAME] = surahName
            } else {
                prefs.remove(Keys.RECITATION_BOOKMARK_SURAH_NAME)
            }
            if (xPercent != null && yPercent != null) {
                prefs[Keys.RECITATION_BOOKMARK_X_PERCENT] = xPercent.coerceIn(0f, 1f)
                prefs[Keys.RECITATION_BOOKMARK_Y_PERCENT] = yPercent.coerceIn(0f, 1f)
            } else {
                prefs.remove(Keys.RECITATION_BOOKMARK_X_PERCENT)
                prefs.remove(Keys.RECITATION_BOOKMARK_Y_PERCENT)
            }
            prefs[Keys.RECITATION_BOOKMARK_TIMESTAMP] = timestampMillis
        }
    }

    suspend fun clearRecitationBookmark() {
        context.duljahDataStore.edit { prefs ->
            prefs.remove(Keys.RECITATION_BOOKMARK_SURAH)
            prefs.remove(Keys.RECITATION_BOOKMARK_AYAH)
            prefs.remove(Keys.RECITATION_BOOKMARK_PAGE)
            prefs.remove(Keys.RECITATION_BOOKMARK_SURAH_NAME)
            prefs.remove(Keys.RECITATION_BOOKMARK_X_PERCENT)
            prefs.remove(Keys.RECITATION_BOOKMARK_Y_PERCENT)
            prefs.remove(Keys.RECITATION_BOOKMARK_TIMESTAMP)
        }
    }

    private fun parsePrayerAlertConfigs(jsonStr: String?): Map<PrayerType, PrayerAlertConfig> {
        val defaults = PrayerSoundCatalog.defaultConfigs().toMutableMap()
        if (jsonStr.isNullOrBlank()) return defaults
        return try {
            val root = JSONObject(jsonStr)
            for (prayer in PrayerType.entries) {
                val obj = root.optJSONObject(prayer.key) ?: continue
                val mode = PrayerAlertMode.fromKey(obj.optString("mode"))
                val adhanId = PrayerSoundCatalog.resolveAdhanIdForPrayer(
                    prayer = prayer,
                    requestedId = obj.optString("adhan"),
                )
                val alertId = PrayerSoundCatalog.resolveAlertId(obj.optString("alert"))
                defaults[prayer] = PrayerAlertConfig(
                    mode = mode,
                    adhanSoundId = adhanId,
                    alertSoundId = alertId,
                )
            }
            defaults
        } catch (_: Throwable) {
            defaults
        }
    }

    private fun encodePrayerAlertConfigs(map: Map<PrayerType, PrayerAlertConfig>): String {
        val root = JSONObject()
        for (prayer in PrayerType.entries) {
            val cfg = map[prayer] ?: PrayerSoundCatalog.defaultConfigs().getValue(prayer)
            val obj = JSONObject()
            obj.put("mode", cfg.mode.key)
            obj.put("adhan", PrayerSoundCatalog.resolveAdhanIdForPrayer(prayer, cfg.adhanSoundId))
            obj.put("alert", PrayerSoundCatalog.resolveAlertId(cfg.alertSoundId))
            root.put(prayer.key, obj)
        }
        return root.toString()
    }

    private fun parseLastSentPrayerDates(jsonStr: String?): Map<PrayerType, String> {
        if (jsonStr.isNullOrBlank()) return emptyMap()
        return try {
            val root = JSONObject(jsonStr)
            val result = LinkedHashMap<PrayerType, String>()
            for (prayer in PrayerType.entries) {
                val dateStr = root.optString(prayer.key, "")
                if (dateStr.isNotBlank()) {
                    result[prayer] = dateStr
                }
            }
            result
        } catch (_: Throwable) {
            emptyMap()
        }
    }

    private fun encodeLastSentPrayerDates(map: Map<PrayerType, String>): String {
        val root = JSONObject()
        for ((prayer, dateKey) in map) {
            if (dateKey.isNotBlank()) {
                root.put(prayer.key, dateKey)
            }
        }
        return root.toString()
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
