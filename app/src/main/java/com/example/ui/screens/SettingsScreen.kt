package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BrightnessAuto
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.DuljahSettings
import com.example.model.ThemeMode
import com.example.notifications.ReminderScheduler
import com.example.prayer.AsrMadhab
import com.example.prayer.CityRecord
import com.example.prayer.PrayerAlertConfig
import com.example.prayer.PrayerCalculationMethod
import com.example.prayer.PrayerType
import com.example.ui.components.DuljahCard
import com.example.ui.components.OfflinePrayerSummaryCard
import com.example.ui.components.PrayerAlertsSettingsCard
import com.example.ui.components.PrayerCalculationSettingsCard
import com.example.ui.components.ResourceAttributionCard
import com.example.ui.components.WirdRemindersSettingsCard
import com.example.ui.theme.DuljahThemeTokens
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: DuljahSettings,
    citySearchResults: List<CityRecord>,
    citiesLicenseText: String,
    playingPreviewSoundId: String?,
    isFetchingLocation: Boolean,
    locationStatusMessage: String?,
    onSetThemeMode: (ThemeMode) -> Unit,
    onToggleTashkeel: () -> Unit,
    onToggleHaptics: () -> Unit,
    onSetFontScale: (Float) -> Unit,
    onSetMorningReminder: (Boolean?, String?) -> Unit,
    onSetEveningReminder: (Boolean?, String?) -> Unit,
    onSetNightReminder: (Boolean?, String?) -> Unit,
    onSearchCities: (String) -> Unit,
    onSelectCity: (CityRecord) -> Unit,
    onRefreshLocationFromDevice: () -> Unit,
    onUpdateManualLocation: (String, Double, Double, String) -> Unit,
    onSetCalculationMethod: (PrayerCalculationMethod) -> Unit,
    onSetAsrMadhab: (AsrMadhab) -> Unit,
    onUpdatePrayerAlertConfig: (PrayerType, PrayerAlertConfig) -> Unit,
    onToggleSoundPreview: (String) -> Unit,
    onStopSoundPreview: () -> Unit,
    onSetGhadwahOffsetMinutes: (Int) -> Unit,
    onSetRawhahOffsetMinutes: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = DuljahThemeTokens.colors
    var editingNightTime by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Text(
                    text = "الإعدادات",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.text,
                )
            }

            item {
                OfflinePrayerSummaryCard(settings = settings)
            }

            item {
                PrayerCalculationSettingsCard(
                    settings = settings,
                    citySearchResults = citySearchResults,
                    isFetchingLocation = isFetchingLocation,
                    locationStatusMessage = locationStatusMessage,
                    onSearchCities = onSearchCities,
                    onSelectCity = onSelectCity,
                    onRefreshLocationFromDevice = onRefreshLocationFromDevice,
                    onUpdateManualLocation = onUpdateManualLocation,
                    onSetCalculationMethod = onSetCalculationMethod,
                    onSetAsrMadhab = onSetAsrMadhab,
                )
            }

            item {
                PrayerAlertsSettingsCard(
                    settings = settings,
                    playingPreviewSoundId = playingPreviewSoundId,
                    onUpdatePrayerAlertConfig = onUpdatePrayerAlertConfig,
                    onToggleSoundPreview = onToggleSoundPreview,
                    onStopSoundPreview = onStopSoundPreview,
                )
            }

            item {
                WirdRemindersSettingsCard(
                    settings = settings,
                    onToggleMorning = { enabled -> onSetMorningReminder(enabled, null) },
                    onToggleEvening = { enabled -> onSetEveningReminder(enabled, null) },
                    onToggleNight = { enabled -> onSetNightReminder(enabled, null) },
                    onEditNightTime = { editingNightTime = true },
                    onSetGhadwahOffsetMinutes = onSetGhadwahOffsetMinutes,
                    onSetRawhahOffsetMinutes = onSetRawhahOffsetMinutes,
                )
            }

            item {
                DuljahCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "المظهر والقراءة",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.gold,
                            fontWeight = FontWeight.Bold,
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            ThemeModeButton(
                                label = "حسب النظام",
                                icon = Icons.Outlined.BrightnessAuto,
                                selected = settings.themeMode == ThemeMode.SYSTEM,
                                onClick = { onSetThemeMode(ThemeMode.SYSTEM) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("theme_mode_system"),
                            )
                            ThemeModeButton(
                                label = "الليلي",
                                icon = Icons.Outlined.DarkMode,
                                selected = settings.themeMode == ThemeMode.DARK,
                                onClick = { onSetThemeMode(ThemeMode.DARK) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("theme_mode_dark"),
                            )
                            ThemeModeButton(
                                label = "النهاري",
                                icon = Icons.Outlined.LightMode,
                                selected = settings.themeMode == ThemeMode.LIGHT,
                                onClick = { onSetThemeMode(ThemeMode.LIGHT) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("theme_mode_light"),
                            )
                        }

                        Text(
                            text = when (settings.themeMode) {
                                ThemeMode.SYSTEM -> {
                                    val activeModeLabel = if (colors.isDark) "الوضع الليلي" else "الوضع النهاري"
                                    "يتبع مظهر الهاتف تلقائياً (النشط الآن: $activeModeLabel)"
                                }
                                ThemeMode.DARK -> "مُثبّت على الوضع الليلي دائماً"
                                ThemeMode.LIGHT -> "مُثبّت على الوضع النهاري دائماً"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.muted,
                        )

                        HorizontalDivider(color = colors.border)

                        SettingToggleRow(
                            title = "إظهار التشكيل في النصوص",
                            subtitle = "تبديل عرض الحركات والتشكيل في الأذكار",
                            checked = settings.showTashkeel,
                            onCheckedChange = { onToggleTashkeel() },
                        )

                        SettingToggleRow(
                            title = "الاهتزاز اللطيف عند الذكر",
                            subtitle = "استجابة لمسية خفيفة أثناء التسبيح والعدّ",
                            checked = settings.haptics,
                            onCheckedChange = { onToggleHaptics() },
                        )

                        HorizontalDivider(color = colors.border)

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "حجم خط القراءة (${(settings.fontScale * 100).toInt()}%)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.text,
                            )
                            Slider(
                                value = settings.fontScale,
                                onValueChange = onSetFontScale,
                                valueRange = 0.85f..1.45f,
                                colors = SliderDefaults.colors(
                                    thumbColor = colors.gold,
                                    activeTrackColor = colors.gold,
                                    inactiveTrackColor = colors.surfaceAlt,
                                ),
                            )
                        }
                    }
                }
            }

            item {
                ResourceAttributionCard(citiesLicenseText = citiesLicenseText)
            }
        }
    }

    if (editingNightTime) {
        val (initHour, initMinute) = ReminderScheduler.parseTimeOrDefault(settings.nightTime, 22, 30)
        val timePickerState = rememberTimePickerState(
            initialHour = initHour,
            initialMinute = initMinute,
            is24Hour = true,
        )

        AlertDialog(
            onDismissRequest = { editingNightTime = false },
            containerColor = colors.surface,
            title = { Text("تحديد موعد تنبيه الدلجة", color = colors.text) },
            text = { TimePicker(state = timePickerState) },
            confirmButton = {
                Button(
                    onClick = {
                        val formatted = String.format(Locale.US, "%02d:%02d", timePickerState.hour, timePickerState.minute)
                        onSetNightReminder(null, formatted)
                        editingNightTime = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.gold,
                        contentColor = colors.onGold,
                    ),
                ) {
                    Text("حفظ")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingNightTime = false }) {
                    Text("إلغاء", color = colors.muted)
                }
            },
        )
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val colors = DuljahThemeTokens.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = colors.text)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = colors.muted)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = colors.onGold,
                checkedTrackColor = colors.gold,
                uncheckedThumbColor = colors.muted,
                uncheckedTrackColor = colors.surfaceAlt,
            ),
        )
    }
}

@Composable
private fun ThemeModeButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = DuljahThemeTokens.colors
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(14.dp),
        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (selected) colors.gold.copy(alpha = 0.16f) else colors.surfaceAlt,
        ),
        border = BorderStroke(1.dp, if (selected) colors.gold else colors.border),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) colors.gold else colors.muted,
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) colors.gold else colors.text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
