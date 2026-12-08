package com.example.ui.components

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.EditLocationAlt
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocationCity
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Stop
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.model.DuljahSettings
import com.example.notifications.ReminderScheduler
import com.example.prayer.AsrMadhab
import com.example.prayer.CityRecord
import com.example.prayer.OfflineLocationHelper
import com.example.prayer.PrayerAlertConfig
import com.example.prayer.PrayerAlertMode
import com.example.prayer.PrayerCalculationMethod
import com.example.prayer.PrayerScheduleCalculator
import com.example.prayer.PrayerSoundCatalog
import com.example.prayer.PrayerType
import com.example.ui.theme.DuljahThemeTokens
import java.util.Locale

@Composable
fun PrayerCalculationSettingsCard(
    settings: DuljahSettings,
    citySearchResults: List<CityRecord>,
    isFetchingLocation: Boolean,
    locationStatusMessage: String?,
    onSearchCities: (String) -> Unit,
    onSelectCity: (CityRecord) -> Unit,
    onRefreshLocationFromDevice: () -> Unit,
    onUpdateManualLocation: (String, Double, Double, String) -> Unit,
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
        } else {
            showCityDialog = true
        }
    }

    DuljahCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "الموقع وحساب المواقيت محلياً (بدون إنترنت)",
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
                    val countrySuffix = settings.cityCountryCode.takeIf { it.isNotBlank() }?.let { " ($it)" } ?: ""
                    Text(
                        text = "المدينة: ${settings.cityName}$countrySuffix",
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
                    Text(
                        text = "المنطقة الزمنية: ${settings.cityTimeZoneId}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.emerald,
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
                    text = if (isFetchingLocation) "جارٍ تحديث الموقع..." else "تحديد الموقع عبر GPS",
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
                        text = "بحث في ٦٬٠٠٠ مدينة",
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
        CitySearchDialog(
            selectedCityName = settings.cityName,
            citySearchResults = citySearchResults,
            onQueryChange = onSearchCities,
            onSelectCity = onSelectCity,
            onDismiss = { showCityDialog = false },
        )
    }

    if (showManualDialog) {
        ManualLocationDialog(
            initialCityName = settings.cityName,
            initialLatitude = settings.latitude,
            initialLongitude = settings.longitude,
            initialTimeZoneId = settings.cityTimeZoneId,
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
fun PrayerAlertsSettingsCard(
    settings: DuljahSettings,
    playingPreviewSoundId: String?,
    onUpdatePrayerAlertConfig: (PrayerType, PrayerAlertConfig) -> Unit,
    onToggleSoundPreview: (String) -> Unit,
    onStopSoundPreview: () -> Unit,
) {
    val colors = DuljahThemeTokens.colors
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var editingPrayer by rememberSaveable { mutableStateOf(PrayerType.FAJR) }
    var showSoundPicker by remember { mutableStateOf(false) }

    var hasNotificationPerm by remember {
        mutableStateOf(ReminderScheduler.hasNotificationPermission(context))
    }
    var canExactAlarm by remember {
        mutableStateOf(ReminderScheduler.canScheduleExactAlarms(context))
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasNotificationPerm = ReminderScheduler.hasNotificationPermission(context)
                canExactAlarm = ReminderScheduler.canScheduleExactAlarms(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasNotificationPerm = granted
        if (granted) {
            ReminderScheduler.syncAll(context, settings)
        }
    }

    val activeConfig = settings.alertConfigFor(editingPrayer)
    val activeSoundId = when (activeConfig.mode) {
        PrayerAlertMode.ADHAN -> PrayerSoundCatalog.resolveAdhanIdForPrayer(editingPrayer, activeConfig.adhanSoundId)
        PrayerAlertMode.SHORT_ALERT -> PrayerSoundCatalog.resolveAlertId(activeConfig.alertSoundId)
        else -> null
    }
    val isPreviewPlaying = activeSoundId != null && playingPreviewSoundId == activeSoundId

    DuljahCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                DuljahNotificationBadge(
                    isActive = true,
                    badgeSize = 36.dp,
                    iconSize = 20.dp,
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "تنبيهات الصلوات الخمس المستقلة",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.gold,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "إعداد مستقل لكل صلاة · لا أذان عند الشروق",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.muted,
                    )
                }
            }

            // Permissions status & exact alarm fallback notice
            if (!hasNotificationPerm || !canExactAlarm) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colors.gold.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, colors.gold.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (!hasNotificationPerm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "إذن الإشعارات مطلوب لوصول تنبيهات الصلاة.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.text,
                                    modifier = Modifier.weight(1f),
                                )
                                OutlinedButton(
                                    onClick = {
                                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.heightIn(min = 48.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.NotificationsActive,
                                        contentDescription = null,
                                        tint = colors.gold,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("السماح", color = colors.gold)
                                }
                            }
                        }

                        if (!canExactAlarm) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "المنبهات الدقيقة غير مفعّلة؛ يعمل التطبيق حالياً بجدولة مرنة قد تتأخر بضع دقائق.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.text,
                                    modifier = Modifier.weight(1f),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                OutlinedButton(
                                    onClick = {
                                        ReminderScheduler.buildExactAlarmSettingsIntent(context)?.let { intent ->
                                            runCatching { context.startActivity(intent) }
                                        }
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.heightIn(min = 48.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Alarm,
                                        contentDescription = null,
                                        tint = colors.emerald,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("ضبط الدقة", color = colors.emerald)
                                }
                            }
                        }
                    }
                }
            }

            // 5-prayer selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                PrayerType.entries.forEach { prayer ->
                    val selected = prayer == editingPrayer
                    val cfg = settings.alertConfigFor(prayer)
                    val chipShape = RoundedCornerShape(11.dp)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                            .clip(chipShape)
                            .background(if (selected) colors.gold else colors.surfaceAlt)
                            .border(
                                width = 1.dp,
                                color = if (selected) colors.gold else colors.border,
                                shape = chipShape,
                            )
                            .clickable {
                                onStopSoundPreview()
                                editingPrayer = prayer
                            }
                            .padding(horizontal = 4.dp, vertical = 6.dp)
                            .testTag("settings_prayer_tab_${prayer.key}"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = prayer.arabicName,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                ),
                                color = if (selected) colors.onGold else colors.text,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                            )
                            Text(
                                text = cfg.mode.arabicLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) colors.onGold.copy(alpha = 0.9f) else colors.muted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            // Mode selector for selected prayer
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "نوع التنبيه لصلاة ${editingPrayer.arabicName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    PrayerAlertMode.entries.forEach { mode ->
                        val isModeSelected = activeConfig.mode == mode
                        val shape = RoundedCornerShape(10.dp)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(shape)
                                .background(
                                    if (isModeSelected) colors.emeraldSoft else colors.surfaceAlt
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isModeSelected) colors.emerald else colors.border,
                                    shape = shape,
                                )
                                .clickable {
                                    onStopSoundPreview()
                                    if (mode != PrayerAlertMode.SILENT &&
                                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                        !ReminderScheduler.hasNotificationPermission(context)
                                    ) {
                                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                    onUpdatePrayerAlertConfig(
                                        editingPrayer,
                                        activeConfig.copy(mode = mode),
                                    )
                                }
                                .padding(horizontal = 4.dp, vertical = 6.dp)
                                .testTag("prayer_mode_${mode.key}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = mode.arabicLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isModeSelected) FontWeight.Bold else FontWeight.Medium,
                                ),
                                color = if (isModeSelected) colors.emerald else colors.text,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                            )
                        }
                    }
                }
            }

            // Sound chooser + preview button for ADHAN / SHORT_ALERT
            if (activeSoundId != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colors.surfaceAlt,
                    border = BorderStroke(1.dp, colors.border),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { showSoundPicker = true },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.MusicNote,
                                contentDescription = null,
                                tint = colors.gold,
                                modifier = Modifier.size(20.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                val typeLabel = when {
                                    activeConfig.mode == PrayerAlertMode.ADHAN && editingPrayer == PrayerType.FAJR ->
                                        "أذان الفجر الخاص"
                                    activeConfig.mode == PrayerAlertMode.ADHAN ->
                                        "صوت الأذان"
                                    else ->
                                        "نغمة التنبيه القصير"
                                }
                                Text(
                                    text = typeLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.muted,
                                )
                                Text(
                                    text = PrayerSoundCatalog.displayNameForSound(activeSoundId),
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.text,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        OutlinedButton(
                            onClick = { onToggleSoundPreview(activeSoundId) },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (isPreviewPlaying) colors.danger else colors.emerald),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (isPreviewPlaying) {
                                    colors.danger.copy(alpha = 0.12f)
                                } else {
                                    colors.emeraldSoft
                                },
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("test_prayer_sound_button"),
                        ) {
                            Icon(
                                imageVector = if (isPreviewPlaying) Icons.Outlined.Stop else Icons.Outlined.PlayArrow,
                                contentDescription = if (isPreviewPlaying) "إيقاف" else "تجربة الصوت",
                                tint = if (isPreviewPlaying) colors.danger else colors.emerald,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isPreviewPlaying) "إيقاف" else "تجربة الصوت",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = if (isPreviewPlaying) colors.danger else colors.emerald,
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSoundPicker) {
        val options = when (activeConfig.mode) {
            PrayerAlertMode.ADHAN -> PrayerSoundCatalog.adhanOptionsFor(editingPrayer)
            PrayerAlertMode.SHORT_ALERT -> PrayerSoundCatalog.SHORT_ALERT_OPTIONS
            else -> emptyList()
        }
        val dialogTitle = when {
            activeConfig.mode == PrayerAlertMode.ADHAN && editingPrayer == PrayerType.FAJR ->
                "اختيار أذان الفجر الخاص"
            activeConfig.mode == PrayerAlertMode.ADHAN ->
                "اختيار صوت الأذان (${editingPrayer.arabicName})"
            else ->
                "اختيار نغمة التنبيه (${editingPrayer.arabicName})"
        }
        SoundPickerDialog(
            title = dialogTitle,
            options = options,
            selectedSoundId = activeSoundId.orEmpty(),
            playingSoundId = playingPreviewSoundId,
            onSelectSound = { option ->
                val updated = if (activeConfig.mode == PrayerAlertMode.ADHAN) {
                    activeConfig.copy(adhanSoundId = option.id)
                } else {
                    activeConfig.copy(alertSoundId = option.id)
                }
                onUpdatePrayerAlertConfig(editingPrayer, updated)
            },
            onTogglePreview = onToggleSoundPreview,
            onStopPreview = onStopSoundPreview,
            onDismiss = { showSoundPicker = false },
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

    val cityTz = remember(settings.cityTimeZoneId) { settings.resolvedTimeZone() }
    val nowMillis = System.currentTimeMillis()
    val todaySchedule = remember(
        settings.latitude,
        settings.longitude,
        settings.cityTimeZoneId,
        settings.calculationMethod,
        settings.asrMadhab,
        settings.ghadwahOffsetMinutes,
        settings.rawhahOffsetMinutes,
        nowMillis / 60_000L,
    ) {
        PrayerScheduleCalculator.calculateForTimestamp(nowMillis, settings, cityTz)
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                DuljahNotificationBadge(
                    isActive = settings.morningEnabled || settings.eveningEnabled || settings.nightEnabled,
                    badgeSize = 36.dp,
                    iconSize = 20.dp,
                )
                Text(
                    text = "تنبيهات الغدوة والروحة والدلجة",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.gold,
                    fontWeight = FontWeight.Bold,
                )
            }

            // Ghadwah row + offset stepper
            PrayerWirdReminderBlock(
                title = "تنبيه أذكار الغدوة (بعد صلاة الفجر)",
                prayerLabel = "الفجر اليوم: ${PrayerScheduleCalculator.formatClockTime(todaySchedule.fajrMillis, cityTz)} ← الغدوة: ${PrayerScheduleCalculator.formatClockTime(todaySchedule.ghadwahMillis, cityTz)}",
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
                prayerLabel = "العصر اليوم: ${PrayerScheduleCalculator.formatClockTime(todaySchedule.asrMillis, cityTz)} ← الروحة: ${PrayerScheduleCalculator.formatClockTime(todaySchedule.rawhahMillis, cityTz)}",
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
fun ResourceAttributionCard(
    citiesLicenseText: String,
    modifier: Modifier = Modifier,
) {
    val colors = DuljahThemeTokens.colors
    DuljahCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    tint = colors.gold,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = "إسناد البيانات والتراخيص",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.gold,
                    fontWeight = FontWeight.Bold,
                )
            }
            Text(
                text = citiesLicenseText.ifBlank {
                    "تعتمد قاعدة بيانات المدن (٦٬٠٠٠ مدينة) على بيانات GeoNames المرخصة بموجب Creative Commons Attribution 4.0 (CC BY 4.0)."
                },
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted,
            )
            Text(
                text = "تنبيه حقوقي: تحتوي الحزمة على بيان ترخيص بيانات المدن فقط؛ لم يظهر بيان ترخيص منفصل لتسجيلات الأذان وأصوات التنبيه المرفقة، لذا يُرجى التحقق من حقوق استخدامها قبل النشر العام.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted,
            )
        }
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
