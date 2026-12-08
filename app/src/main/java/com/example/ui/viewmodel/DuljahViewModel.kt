package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DuljahDataRepository
import com.example.data.DuljahPreferencesRepository
import com.example.model.DailyProgress
import com.example.model.DhikrItem
import com.example.model.DhikrSection
import com.example.model.DuljahSettings
import com.example.model.ReadingBookmark
import com.example.model.SectionId
import com.example.model.TasbihState
import com.example.model.ThemeMode
import com.example.notifications.ReminderScheduler
import com.example.prayer.AsrMadhab
import com.example.prayer.CityRecord
import com.example.prayer.CityRepository
import com.example.prayer.InAppWirdAlert
import com.example.prayer.OfflineLocationHelper
import com.example.prayer.OfflineLocationResult
import com.example.prayer.PrayerAlertConfig
import com.example.prayer.PrayerCalculationMethod
import com.example.prayer.PrayerScheduleCalculator
import com.example.prayer.PrayerSoundCatalog
import com.example.prayer.PrayerSoundPreviewPlayer
import com.example.prayer.PrayerType
import com.example.prayer.PresetCity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.TimeZone

sealed interface ReaderUiState {
    data object Loading : ReaderUiState
    data class Ready(
        val section: DhikrSection,
        val items: List<DhikrItem>,
    ) : ReaderUiState

    data class Error(val message: String) : ReaderUiState
}

class DuljahViewModel(application: Application) : AndroidViewModel(application) {
    private val dataRepo = DuljahDataRepository(application)
    private val prefsRepo = DuljahPreferencesRepository(application)
    private val cityRepo = CityRepository(application)
    private val soundPreviewPlayer = PrayerSoundPreviewPlayer(application)

    val sections: List<DhikrSection> = dataRepo.sections

    val settings: StateFlow<DuljahSettings> = prefsRepo.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DuljahSettings())

    val progress: StateFlow<DailyProgress> = prefsRepo.progressFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DailyProgress())

    val sirAlAsrarBookmark: StateFlow<ReadingBookmark> = prefsRepo.sirBookmarkFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ReadingBookmark())

    val tasbihState: StateFlow<TasbihState> = prefsRepo.tasbihStateFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TasbihState())

    private val _readerState = MutableStateFlow<ReaderUiState>(ReaderUiState.Loading)
    val readerState: StateFlow<ReaderUiState> = _readerState.asStateFlow()

    private val _activeInAppAlert = MutableStateFlow<InAppWirdAlert?>(null)
    val activeInAppAlert: StateFlow<InAppWirdAlert?> = _activeInAppAlert.asStateFlow()

    private val _isFetchingLocation = MutableStateFlow(false)
    val isFetchingLocation: StateFlow<Boolean> = _isFetchingLocation.asStateFlow()

    private val _locationStatusMessage = MutableStateFlow<String?>(null)
    val locationStatusMessage: StateFlow<String?> = _locationStatusMessage.asStateFlow()

    private val _citySearchResults = MutableStateFlow<List<CityRecord>>(emptyList())
    val citySearchResults: StateFlow<List<CityRecord>> = _citySearchResults.asStateFlow()

    private val _citiesLicenseText = MutableStateFlow("")
    val citiesLicenseText: StateFlow<String> = _citiesLicenseText.asStateFlow()

    val playingPreviewSoundId: StateFlow<String?> = soundPreviewPlayer.playingSoundId

    init {
        viewModelScope.launch {
            prefsRepo.refreshSystemDate()
            prefsRepo.clearAllDhikrItemProgress()
            val initialSettings = prefsRepo.settingsFlow.first()
            ReminderScheduler.syncAll(getApplication(), initialSettings)
        }
        viewModelScope.launch {
            _citySearchResults.value = runCatching { cityRepo.searchCities("") }.getOrDefault(emptyList())
            _citiesLicenseText.value = runCatching { cityRepo.loadLicenseText() }.getOrDefault("")
        }
    }

    fun refreshSystemDate() {
        prefsRepo.refreshSystemDate()
        viewModelScope.launch {
            val current = prefsRepo.settingsFlow.first()
            ReminderScheduler.syncAll(getApplication(), current)
        }
    }

    fun searchCities(query: String) {
        viewModelScope.launch {
            _citySearchResults.value = runCatching {
                cityRepo.searchCities(query)
            }.getOrDefault(emptyList())
        }
    }

    fun selectCity(city: CityRecord) {
        val display = city.primaryDisplayName
        _locationStatusMessage.value = "تم ضبط الموقع على $display (${city.timeZoneId}) وحساب المواقيت محلياً."
        updateSettings { current ->
            current.copy(
                latitude = city.latitude,
                longitude = city.longitude,
                cityName = display,
                cityCountryCode = city.countryCode,
                cityTimeZoneId = city.timeZoneId,
                calculationMethod = city.recommendedMethod,
            )
        }
    }

    fun selectPresetCity(city: PresetCity) {
        _locationStatusMessage.value = "تم ضبط الموقع على ${city.name} وحساب المواقيت محلياً."
        updateSettings { current ->
            current.copy(
                latitude = city.latitude,
                longitude = city.longitude,
                cityName = city.name,
                cityTimeZoneId = city.timeZoneId,
                calculationMethod = city.recommendedMethod,
            )
        }
    }

    fun updateManualLocation(
        cityName: String,
        latitude: Double,
        longitude: Double,
        timeZoneId: String = TimeZone.getDefault().id,
    ) {
        val cleanName = cityName.trim().ifBlank { "موقع مخصص" }
        val cleanTz = timeZoneId.trim().ifBlank { TimeZone.getDefault().id }
        _locationStatusMessage.value = "تم حفظ إحداثيات $cleanName ($cleanTz) محلياً."
        updateSettings { current ->
            current.copy(
                cityName = cleanName,
                latitude = latitude.coerceIn(-89.9, 89.9),
                longitude = longitude.coerceIn(-180.0, 180.0),
                cityTimeZoneId = cleanTz,
            )
        }
    }

    fun refreshLocationFromDevice() {
        if (_isFetchingLocation.value) return
        viewModelScope.launch {
            _isFetchingLocation.value = true
            _locationStatusMessage.value = "جارٍ تحديد الموقع..."
            try {
                when (val result = OfflineLocationHelper.fetchLocation(getApplication(), cityRepo)) {
                    is OfflineLocationResult.Success -> {
                        updateSettings { current ->
                            current.copy(
                                latitude = result.latitude,
                                longitude = result.longitude,
                                cityName = result.cityName,
                                cityCountryCode = result.countryCode,
                                cityTimeZoneId = result.timeZoneId,
                                calculationMethod = result.suggestedMethod ?: current.calculationMethod,
                            )
                        }
                        _locationStatusMessage.value = "تم تحديث الموقع: ${result.cityName} (${result.timeZoneId})"
                    }
                    is OfflineLocationResult.Failure -> {
                        _locationStatusMessage.value = result.message
                    }
                }
            } finally {
                _isFetchingLocation.value = false
            }
        }
    }

    fun updatePrayerAlertConfig(prayer: PrayerType, config: PrayerAlertConfig) {
        val sanitized = config.copy(
            adhanSoundId = PrayerSoundCatalog.resolveAdhanIdForPrayer(prayer, config.adhanSoundId),
            alertSoundId = PrayerSoundCatalog.resolveAlertId(config.alertSoundId),
        )
        updateSettings { current ->
            val updatedMap = current.prayerAlertConfigs.toMutableMap().apply {
                put(prayer, sanitized)
            }
            current.copy(prayerAlertConfigs = updatedMap)
        }
    }

    fun toggleSoundPreview(soundId: String) {
        soundPreviewPlayer.togglePreview(soundId)
    }

    fun stopSoundPreview() {
        soundPreviewPlayer.stop()
    }

    fun openSection(sectionId: SectionId) {
        viewModelScope.launch {
            _readerState.value = ReaderUiState.Loading
            try {
                val section = dataRepo.getSection(sectionId)
                val items = dataRepo.getItems(sectionId)
                _readerState.value = ReaderUiState.Ready(section, items)
            } catch (t: Throwable) {
                _readerState.value = ReaderUiState.Error(t.message ?: "تعذّر تحميل هذا القسم")
            }
        }
    }

    fun incrementDhikr(itemId: String, amount: Int = 1) {
        viewModelScope.launch {
            prefsRepo.incrementDhikr(itemId, amount)
        }
    }

    fun resetDhikr(itemId: String) {
        viewModelScope.launch {
            prefsRepo.resetDhikr(itemId)
        }
    }

    fun resetSectionCounters(itemIds: Collection<String>) {
        if (itemIds.isEmpty()) return
        viewModelScope.launch {
            prefsRepo.resetDhikrItems(itemIds)
        }
    }

    fun resetToday() {
        viewModelScope.launch {
            prefsRepo.resetToday()
        }
    }

    fun tapTasbih(onRoundCompleted: () -> Unit = {}) {
        viewModelScope.launch {
            val completed = prefsRepo.tapTasbih(FREE_TASBIH_ID)
            if (completed) onRoundCompleted()
        }
    }

    fun undoTasbihTap() {
        viewModelScope.launch {
            prefsRepo.undoTasbihTap()
        }
    }

    fun resetTasbihSession(resetRounds: Boolean = false) {
        viewModelScope.launch {
            prefsRepo.resetTasbihSession(resetRounds)
        }
    }

    fun selectTasbihPhrase(phrase: String) {
        viewModelScope.launch {
            prefsRepo.selectTasbihPhrase(phrase)
        }
    }

    fun selectTasbihTarget(target: Int) {
        viewModelScope.launch {
            prefsRepo.selectTasbihTarget(target)
        }
    }

    fun saveSirAlAsrarBookmark(itemIndex: Int, itemOffset: Int, percent: Float) {
        viewModelScope.launch {
            prefsRepo.saveSirAlAsrarBookmark(itemIndex, itemOffset, percent)
        }
    }

    fun toggleTheme(isCurrentlyDark: Boolean) {
        updateSettings { current ->
            val next = if (isCurrentlyDark) ThemeMode.LIGHT else ThemeMode.DARK
            current.copy(themeMode = next)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        updateSettings { it.copy(themeMode = mode) }
    }

    fun toggleTashkeel() {
        updateSettings { it.copy(showTashkeel = !it.showTashkeel) }
    }

    fun toggleHaptics() {
        updateSettings { it.copy(haptics = !it.haptics) }
    }

    fun cycleFontScale() {
        updateSettings { current ->
            val nextScale = when {
                current.fontScale < 1.05f -> 1.15f
                current.fontScale < 1.25f -> 1.30f
                current.fontScale < 1.38f -> 0.90f
                else -> 1.0f
            }
            current.copy(fontScale = nextScale)
        }
    }

    fun setFontScale(scale: Float) {
        updateSettings { it.copy(fontScale = scale) }
    }

    fun updateDailyGoal(goal: Int) {
        updateSettings { it.copy(dailyGoal = goal.coerceIn(10, 5000)) }
    }

    fun setMorningReminder(enabled: Boolean? = null, time: String? = null) {
        updateSettings { current ->
            current.copy(
                morningEnabled = enabled ?: current.morningEnabled,
                morningTime = time ?: current.morningTime,
            )
        }
    }

    fun setEveningReminder(enabled: Boolean? = null, time: String? = null) {
        updateSettings { current ->
            current.copy(
                eveningEnabled = enabled ?: current.eveningEnabled,
                eveningTime = time ?: current.eveningTime,
            )
        }
    }

    fun setNightReminder(enabled: Boolean? = null, time: String? = null) {
        updateSettings { current ->
            current.copy(
                nightEnabled = enabled ?: current.nightEnabled,
                nightTime = time ?: current.nightTime,
            )
        }
    }

    fun setGhadwahOffsetMinutes(minutes: Int) {
        updateSettings { it.copy(ghadwahOffsetMinutes = minutes.coerceIn(0, 180)) }
    }

    fun setRawhahOffsetMinutes(minutes: Int) {
        updateSettings { it.copy(rawhahOffsetMinutes = minutes.coerceIn(0, 180)) }
    }

    fun setCalculationMethod(method: PrayerCalculationMethod) {
        updateSettings { it.copy(calculationMethod = method) }
    }

    fun setAsrMadhab(madhab: AsrMadhab) {
        updateSettings { it.copy(asrMadhab = madhab) }
    }

    fun checkAndTriggerDueReminder(nowMillis: Long = System.currentTimeMillis()) {
        prefsRepo.refreshSystemDate()
        val currentSettings = settings.value
        val cityTz = currentSettings.resolvedTimeZone()
        val dueSlot = PrayerScheduleCalculator.findDueReminder(nowMillis, currentSettings, cityTz) ?: return
        val todayKey = PrayerScheduleCalculator.formatDateKey(nowMillis, cityTz)
        viewModelScope.launch {
            val (didMark, updatedSettings) = prefsRepo.tryMarkReminderSentForDate(dueSlot, todayKey)
            if (didMark) {
                val appContext = getApplication<Application>()
                val body = ReminderScheduler.bodyForSlot(dueSlot, updatedSettings)
                ReminderScheduler.showSlotNotification(appContext, dueSlot, body)
                ReminderScheduler.playAlertSound(appContext)
                ReminderScheduler.syncAll(appContext, updatedSettings)
                _activeInAppAlert.value = InAppWirdAlert(
                    slot = dueSlot,
                    title = dueSlot.notificationTitle,
                    body = body,
                    isTest = false,
                )
            }
        }
    }

    fun dismissInAppAlert() {
        _activeInAppAlert.value = null
    }

    private fun updateSettings(transform: (DuljahSettings) -> DuljahSettings) {
        viewModelScope.launch {
            prefsRepo.updateSettings(transform)
            val updated = prefsRepo.settingsFlow.first()
            ReminderScheduler.syncAll(getApplication(), updated)
        }
    }

    override fun onCleared() {
        soundPreviewPlayer.stop()
        super.onCleared()
    }

    companion object {
        const val FREE_TASBIH_ID = "free-tasbih"
    }
}
