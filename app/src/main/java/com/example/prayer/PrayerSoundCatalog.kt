package com.example.prayer

import com.example.R

data class PrayerSoundOption(
    val id: String,
    val arabicName: String,
    val isAdhan: Boolean,
    val isFajrSpecific: Boolean,
)

object PrayerSoundCatalog {
    const val DEFAULT_FAJR_ADHAN_ID = "adhan_alafasy_fajr"
    const val DEFAULT_GENERAL_ADHAN_ID = "adhan_alafasy"
    const val DEFAULT_ALERT_ID = "alert_drop"

    val FAJR_ADHAN_OPTIONS: List<PrayerSoundOption> = listOf(
        PrayerSoundOption(
            id = "adhan_alafasy_fajr",
            arabicName = "أذان الفجر — مشاري العفاسي",
            isAdhan = true,
            isFajrSpecific = true,
        ),
        PrayerSoundOption(
            id = "adhan_abu_raheq_fajr",
            arabicName = "أذان الفجر — أبو رحيق",
            isAdhan = true,
            isFajrSpecific = true,
        ),
        PrayerSoundOption(
            id = "adhan_toubar_fajr",
            arabicName = "أذان الفجر — نصر الدين طوبار",
            isAdhan = true,
            isFajrSpecific = true,
        ),
    )

    val GENERAL_ADHAN_OPTIONS: List<PrayerSoundOption> = listOf(
        PrayerSoundOption(
            id = "adhan_alafasy",
            arabicName = "مشاري العفاسي",
            isAdhan = true,
            isFajrSpecific = false,
        ),
        PrayerSoundOption(
            id = "adhan_nafees",
            arabicName = "أحمد النفيس",
            isAdhan = true,
            isFajrSpecific = false,
        ),
        PrayerSoundOption(
            id = "adhan_qatami",
            arabicName = "ناصر القطامي",
            isAdhan = true,
            isFajrSpecific = false,
        ),
        PrayerSoundOption(
            id = "adhan_deghreri",
            arabicName = "عبد الله الدغريري",
            isAdhan = true,
            isFajrSpecific = false,
        ),
        PrayerSoundOption(
            id = "adhan_surehi",
            arabicName = "عبد المجيد السريحي",
            isAdhan = true,
            isFajrSpecific = false,
        ),
    )

    val ALL_ADHAN_OPTIONS: List<PrayerSoundOption> = FAJR_ADHAN_OPTIONS + GENERAL_ADHAN_OPTIONS

    val SHORT_ALERT_OPTIONS: List<PrayerSoundOption> = listOf(
        PrayerSoundOption("alert_drop", "قطرة", isAdhan = false, isFajrSpecific = false),
        PrayerSoundOption("alert_drop_ring", "قطرة (رنين)", isAdhan = false, isFajrSpecific = false),
        PrayerSoundOption("alert_bird", "عصفور", isAdhan = false, isFajrSpecific = false),
        PrayerSoundOption("alert_bird_ring", "عصفور (رنين)", isAdhan = false, isFajrSpecific = false),
        PrayerSoundOption("alert_brook", "جدول ماء", isAdhan = false, isFajrSpecific = false),
        PrayerSoundOption("alert_brook_ring", "جدول ماء (رنين)", isAdhan = false, isFajrSpecific = false),
        PrayerSoundOption("alert_knock", "طرق هادئ", isAdhan = false, isFajrSpecific = false),
        PrayerSoundOption("alert_knock_ring", "طرق هادئ (رنين)", isAdhan = false, isFajrSpecific = false),
        PrayerSoundOption("alert_pulse", "نبض", isAdhan = false, isFajrSpecific = false),
        PrayerSoundOption("alert_pulse_ring", "نبض (رنين)", isAdhan = false, isFajrSpecific = false),
        PrayerSoundOption("alert_quick", "نغمة سريعة", isAdhan = false, isFajrSpecific = false),
        PrayerSoundOption("alert_quick_ring", "نغمة سريعة (رنين)", isAdhan = false, isFajrSpecific = false),
        PrayerSoundOption("alert_rooster", "صياح الديك", isAdhan = false, isFajrSpecific = false),
        PrayerSoundOption("alert_rooster_ring", "صياح الديك (رنين)", isAdhan = false, isFajrSpecific = false),
    )

    fun defaultConfigs(): Map<PrayerType, PrayerAlertConfig> = mapOf(
        PrayerType.FAJR to PrayerAlertConfig(
            mode = PrayerAlertMode.ADHAN,
            adhanSoundId = DEFAULT_FAJR_ADHAN_ID,
            alertSoundId = DEFAULT_ALERT_ID,
        ),
        PrayerType.DHUHR to PrayerAlertConfig(
            mode = PrayerAlertMode.ADHAN,
            adhanSoundId = DEFAULT_GENERAL_ADHAN_ID,
            alertSoundId = DEFAULT_ALERT_ID,
        ),
        PrayerType.ASR to PrayerAlertConfig(
            mode = PrayerAlertMode.ADHAN,
            adhanSoundId = DEFAULT_GENERAL_ADHAN_ID,
            alertSoundId = DEFAULT_ALERT_ID,
        ),
        PrayerType.MAGHRIB to PrayerAlertConfig(
            mode = PrayerAlertMode.ADHAN,
            adhanSoundId = DEFAULT_GENERAL_ADHAN_ID,
            alertSoundId = DEFAULT_ALERT_ID,
        ),
        PrayerType.ISHA to PrayerAlertConfig(
            mode = PrayerAlertMode.ADHAN,
            adhanSoundId = DEFAULT_GENERAL_ADHAN_ID,
            alertSoundId = DEFAULT_ALERT_ID,
        ),
    )

    fun adhanOptionsFor(prayer: PrayerType): List<PrayerSoundOption> =
        if (prayer == PrayerType.FAJR) FAJR_ADHAN_OPTIONS else GENERAL_ADHAN_OPTIONS

    fun resolveAdhanIdForPrayer(prayer: PrayerType, requestedId: String?): String {
        val allowed = adhanOptionsFor(prayer)
        return allowed.firstOrNull { it.id == requestedId }?.id
            ?: if (prayer == PrayerType.FAJR) DEFAULT_FAJR_ADHAN_ID else DEFAULT_GENERAL_ADHAN_ID
    }

    fun resolveAlertId(requestedId: String?): String =
        SHORT_ALERT_OPTIONS.firstOrNull { it.id == requestedId }?.id ?: DEFAULT_ALERT_ID

    fun displayNameForSound(soundId: String): String =
        (ALL_ADHAN_OPTIONS + SHORT_ALERT_OPTIONS).firstOrNull { it.id == soundId }?.arabicName
            ?: soundId

    fun resolveRawResId(soundId: String): Int = when (soundId) {
        "adhan_abu_raheq_fajr" -> R.raw.adhan_abu_raheq_fajr
        "adhan_alafasy_fajr" -> R.raw.adhan_alafasy_fajr
        "adhan_toubar_fajr" -> R.raw.adhan_toubar_fajr
        "adhan_alafasy" -> R.raw.adhan_alafasy
        "adhan_deghreri" -> R.raw.adhan_deghreri
        "adhan_nafees" -> R.raw.adhan_nafees
        "adhan_qatami" -> R.raw.adhan_qatami
        "adhan_surehi" -> R.raw.adhan_surehi
        "alert_bird" -> R.raw.alert_bird
        "alert_bird_ring" -> R.raw.alert_bird_ring
        "alert_brook" -> R.raw.alert_brook
        "alert_brook_ring" -> R.raw.alert_brook_ring
        "alert_drop" -> R.raw.alert_drop
        "alert_drop_ring" -> R.raw.alert_drop_ring
        "alert_knock" -> R.raw.alert_knock
        "alert_knock_ring" -> R.raw.alert_knock_ring
        "alert_pulse" -> R.raw.alert_pulse
        "alert_pulse_ring" -> R.raw.alert_pulse_ring
        "alert_quick" -> R.raw.alert_quick
        "alert_quick_ring" -> R.raw.alert_quick_ring
        "alert_rooster" -> R.raw.alert_rooster
        "alert_rooster_ring" -> R.raw.alert_rooster_ring
        else -> R.raw.alert_drop
    }
}
