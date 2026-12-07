package com.example.ui.components

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.EditLocationAlt
import androidx.compose.material.icons.outlined.LocationCity
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.DuljahSettings
import com.example.notifications.ReminderScheduler
import com.example.prayer.AsrMadhab
import com.example.prayer.OfflineLocationHelper
import com.example.prayer.PrayerCalculationMethod
import com.example.prayer.PrayerScheduleCalculator
import com.example.prayer.PresetCity
import com.example.ui.theme.DuljahThemeTokens
import java.util.Locale

@Composable
fun PrayerCalculationSettingsCard(
    settings: DuljahSettings,
    isFetchingLocation: Boolean,
    locationStatusMessage: String?,
    onRefreshLocationFromDevice: () -> Unit,
    onSelectPresetCity: (PresetCity) -> Unit,
    onUpdateManualLocation: (String, Double, Double) -> Unit,
    onSetCalculationMethod: (PrayerCalculationMethod) -> Unit,
    onSetAsrMadhab: (AsrMadhab) -> Unit,
) {
    val colors = DuljahThemeTokens.colors
    val context = LocalContext.current

    var showCityDialog by remember { mutableStateOf(false) }
    var showManualDialog by remember { mutableStateOf(false) }
    var showMethodDialog by remember { mutableStateOf(false) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_COARSE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_FINE_LOCATION] == true
        if (granted) {
            onRefreshLocationFromDevice()
        }
    }

    DuljahCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "حساب المواقيت محلياً (بدون إنترنت)",
                style = MaterialTheme.typography.titleMedium,
                color = colors.gold,
                fontWeight = FontWeight.Bold,
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colors.surfaceAlt,
                border = BorderStroke(1.dp, colors.border),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "المدينة: ${settings.cityName}",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = colors.text,
                    )
                    Text(
                        text = String.format(
                            Locale.US,
                            "خط العرض: %.4f · خط الطول: %.4f",
                            settings.latitude,
                            settings.longitude,
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.muted,
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    if (OfflineLocationHelper.hasLocationPermission(context)) {
                        onRefreshLocationFromDevice()
                    } else {
                        locationPermissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_COARSE_LOCATION,
                                Manifest.permission.ACCESS_FINE_LOCATION,
                            )
                        )
                    }
                },
                enabled = !isFetchingLocation,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, colors.emerald),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = colors.emeraldSoft,
                    contentColor = colors.emerald,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("settings_gps_location_button"),
            ) {
                if (isFetchingLocation) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = colors.emerald,
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.MyLocation,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isFetchingLocation) "جارٍ تحديث الموقع..." else "تحديث الموقع تلقائياً (GPS)",
                    fontWeight = FontWeight.SemiBold,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = { showCityDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, colors.border),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("settings_choose_city_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LocationCity,
                        contentDescription = null,
                        tint = colors.gold,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "اختيار مدينة",
                        color = colors.text,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                OutlinedButton(
                    onClick = { showManualDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, colors.border),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("settings_manual_coords_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.EditLocationAlt,
                        contentDescription = null,
                        tint = colors.gold,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "إحداثيات يدوية",
                        color = colors.text,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            locationStatusMessage?.let { msg ->
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.emerald,
                )
            }

            HorizontalDivider(color = colors.border)

            // Calculation Method row
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colors.surfaceAlt,
                border = BorderStroke(1.dp, colors.border),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { showMethodDialog = true }
                    .testTag("settings_calc_method_button"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "طريقة الحساب الفلكي",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.muted,
                        )
                        Text(
                            text = settings.calculationMethod.arabicName,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.text,
                        )
                    }
                    Icon(
                        imageVector = Icons.Outlined.Tune,
                        contentDescription = "تغيير طريقة الحساب",
                        tint = colors.gold,
                    )
                }
            }

            // Asr Madhab Selector
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "المذهب الفقهي لصلاة العصر",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AsrMadhab.entries.forEach { madhab ->
                        val selected = settings.asrMadhab == madhab
                        OutlinedButton(
                            onClick = { onSetAsrMadhab(madhab) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (selected) colors.gold.copy(alpha = 0.16f) else colors.surfaceAlt,
                            ),
                            border = BorderStroke(1.dp, if (selected) colors.gold else colors.border),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("madhab_${madhab.key}"),
                        ) {
                            Text(
                                text = if (madhab == AsrMadhab.SHAFI) "الجمهور (الشافعي)" else "الحنفي",
                                color = if (selected) colors.gold else colors.text,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCityDialog) {
        PresetCitiesDialog(
            selectedCityName = settings.cityName,
            onSelectCity = onSelectPresetCity,
            onDismiss = { showCityDialog = false },
        )
    }

    if (showManualDialog) {
        ManualLocationDialog(
            initialCityName = settings.cityName,
            initialLatitude = settings.latitude,
            initialLongitude = settings.longitude,
            onSave = onUpdateManualLocation,
            onDismiss = { showManualDialog = false },
        )
    }

    if (showMethodDialog) {
        CalculationMethodDialog(
            selectedMethod = settings.calculationMethod,
            onSelectMethod = onSetCalculationMethod,
            onDismiss = { showMethodDialog = false },
        )
    }
}

@Composable
fun WirdRemindersSettingsCard(
    settings: DuljahSettings,
    onToggleMorning: (Boolean) -> Unit,
    onToggleEvening: (Boolean) -> Unit,
    onToggleNight: (Boolean) -> Unit,
    onEditNightTime: () -> Unit,
    onSetGhadwahOffsetMinutes: (Int) -> Unit,
    onSetRawhahOffsetMinutes: (Int) -> Unit,
) {
    val colors = DuljahThemeTokens.colors
    val context = LocalContext.current
    var statusMsg by remember { mutableStateOf<String?>(null) }
    var editingOffsetSlot by remember { mutableStateOf<String?>(null) }

    val nowMillis = System.currentTimeMillis()
    val todaySchedule = remember(
        settings.latitude,
        settings.longitude,
        settings.calculationMethod,
        settings.asrMadhab,
        settings.ghadwahOffsetMinutes,
        settings.rawhahOffsetMinutes,
        nowMillis / 60_000L,
    ) {
        PrayerScheduleCalculator.calculateForTimestamp(nowMillis, settings)
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            ReminderScheduler.syncAll(context, settings)
            statusMsg = "تم منح إذن الإشعارات وجدولة تنبيهات الغدوة والروحة."
        } else {
            statusMsg = "يرجى السماح بالإشعارات من إعدادات النظام لتصلك التنبيهات في الخلفية."
        }
    }

    fun requestNotifPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !ReminderScheduler.hasNotificationPermission(context)
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    DuljahCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "تنبيهات الغدوة والروحة التلقائية",
                style = MaterialTheme.typography.titleMedium,
                color = colors.gold,
                fontWeight = FontWeight.Bold,
            )

            // Ghadwah row + offset stepper
            PrayerWirdReminderBlock(
                title = "تنبيه أذكار الغدوة (بعد صلاة الفجر)",
                prayerLabel = "الفجر اليوم: ${PrayerScheduleCalculator.formatClockTime(todaySchedule.fajrMillis)} ← الغدوة: ${PrayerScheduleCalculator.formatClockTime(todaySchedule.ghadwahMillis)}",
                offsetMinutes = settings.ghadwahOffsetMinutes,
                enabled = settings.morningEnabled,
                sentToday = settings.lastSentGhadwahDate == todaySchedule.dateKey,
                switchTag = "toggle_ghadwah_alert",
                onToggle = { enabled ->
                    if (enabled) requestNotifPermissionIfNeeded()
                    onToggleMorning(enabled)
                },
                onDecrement = { onSetGhadwahOffsetMinutes((settings.ghadwahOffsetMinutes - 5).coerceAtLeast(0)) },
                onIncrement = { onSetGhadwahOffsetMinutes((settings.ghadwahOffsetMinutes + 5).coerceAtMost(180)) },
                onEditMinutes = { editingOffsetSlot = "ghadwah" },
            )

            HorizontalDivider(color = colors.border)

            // Rawhah row + offset stepper
            PrayerWirdReminderBlock(
                title = "تنبيه أذكار الروحة (بعد صلاة العصر)",
                prayerLabel = "العصر اليوم: ${PrayerScheduleCalculator.formatClockTime(todaySchedule.asrMillis)} ← الروحة: ${PrayerScheduleCalculator.formatClockTime(todaySchedule.rawhahMillis)}",
                offsetMinutes = settings.rawhahOffsetMinutes,
                enabled = settings.eveningEnabled,
                sentToday = settings.lastSentRawhahDate == todaySchedule.dateKey,
                switchTag = "toggle_rawhah_alert",
                onToggle = { enabled ->
                    if (enabled) requestNotifPermissionIfNeeded()
                    onToggleEvening(enabled)
                },
                onDecrement = { onSetRawhahOffsetMinutes((settings.rawhahOffsetMinutes - 5).coerceAtLeast(0)) },
                onIncrement = { onSetRawhahOffsetMinutes((settings.rawhahOffsetMinutes + 5).coerceAtMost(180)) },
                onEditMinutes = { editingOffsetSlot = "rawhah" },
            )

            HorizontalDivider(color = colors.border)

            // Night reminder row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "تنبيه الدلجة (النوم وآخر الليل)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.text,
                    )
                    TextButton(onClick = onEditNightTime) {
                        Text(
                            text = "الوقت: ${settings.nightTime}",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.gold,
                        )
                    }
                }
                Switch(
                    checked = settings.nightEnabled,
                    onCheckedChange = { enabled ->
                        if (enabled) requestNotifPermissionIfNeeded()
                        onToggleNight(enabled)
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = colors.onGold,
                        checkedTrackColor = colors.gold,
                        uncheckedThumbColor = colors.muted,
                        uncheckedTrackColor = colors.surfaceAlt,
                    ),
                )
            }

            statusMsg?.let { msg ->
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.success,
                )
            }
        }
    }

    when (editingOffsetSlot) {
        "ghadwah" -> OffsetMinutesDialog(
            title = "دقائق ما بعد الفجر (الغدوة)",
            subtitle = "سيُحسب وقت الغدوة يومياً بإضافة هذه الدقائق إلى وقت صلاة الفجر.",
            initialMinutes = settings.ghadwahOffsetMinutes,
            onSave = onSetGhadwahOffsetMinutes,
            onDismiss = { editingOffsetSlot = null },
        )
        "rawhah" -> OffsetMinutesDialog(
            title = "دقائق ما بعد العصر (الروحة)",
            subtitle = "سيُحسب وقت الروحة يومياً بإضافة هذه الدقائق إلى وقت صلاة العصر.",
            initialMinutes = settings.rawhahOffsetMinutes,
            onSave = onSetRawhahOffsetMinutes,
            onDismiss = { editingOffsetSlot = null },
        )
    }
}

@Composable
private fun PrayerWirdReminderBlock(
    title: String,
    prayerLabel: String,
    offsetMinutes: Int,
    enabled: Boolean,
    sentToday: Boolean,
    switchTag: String,
    onToggle: (Boolean) -> Unit,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    onEditMinutes: () -> Unit,
) {
    val colors = DuljahThemeTokens.colors
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.text,
                )
                Text(
                    text = prayerLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.gold,
                )
                if (sentToday) {
                    Text(
                        text = "تم إرسال تنبيه اليوم بنجاح (منع التكرار مفعّل)",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.success,
                    )
                }
            }
            Switch(
                checked = enabled,
                onCheckedChange = onToggle,
                modifier = Modifier.testTag(switchTag),
                colors = SwitchDefaults.colors(
                    checkedThumbColor = colors.onGold,
                    checkedTrackColor = colors.gold,
                    uncheckedThumbColor = colors.muted,
                    uncheckedTrackColor = colors.surfaceAlt,
                ),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "الإزاحة بعد الصلاة:",
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = colors.surfaceAlt,
                    border = BorderStroke(1.dp, colors.border),
                ) {
                    IconButton(
                        onClick = onDecrement,
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Remove,
                            contentDescription = "إنقاص 5 دقائق",
                            tint = colors.text,
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = colors.surfaceAlt,
                    border = BorderStroke(1.dp, colors.gold.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onEditMinutes),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${PrayerScheduleCalculator.toArabicIndic(offsetMinutes.toString())} دقيقة",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = colors.gold,
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = colors.surfaceAlt,
                    border = BorderStroke(1.dp, colors.border),
                ) {
                    IconButton(
                        onClick = onIncrement,
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = "زيادة 5 دقائق",
                            tint = colors.text,
                        )
                    }
                }
            }
        }
    }
}
