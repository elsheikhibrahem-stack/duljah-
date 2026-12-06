package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.outlined.NotificationsActive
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.DuljahSettings
import com.example.model.ThemeMode
import com.example.notifications.ReminderScheduler
import com.example.ui.components.DuljahCard
import com.example.ui.theme.DuljahThemeTokens
import java.util.Locale

private enum class EditingReminderSlot {
    MORNING,
    EVENING,
    NIGHT,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: DuljahSettings,
    onSetThemeMode: (ThemeMode) -> Unit,
    onToggleTashkeel: () -> Unit,
    onToggleHaptics: () -> Unit,
    onSetFontScale: (Float) -> Unit,
    onSetMorningReminder: (Boolean?, String?) -> Unit,
    onSetEveningReminder: (Boolean?, String?) -> Unit,
    onSetNightReminder: (Boolean?, String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = DuljahThemeTokens.colors
    val context = LocalContext.current

    var notificationStatusMsg by remember { mutableStateOf<String?>(null) }
    var editingSlot by remember { mutableStateOf<EditingReminderSlot?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            ReminderScheduler.syncAll(context, settings)
            val shown = ReminderScheduler.showTestNotification(context)
            notificationStatusMsg = if (shown) {
                "تم منح الإذن وإرسال إشعار تجريبي الآن."
            } else {
                "تم منح الإذن وجدولة التنبيهات."
            }
        } else {
            notificationStatusMsg = "يرجى السماح بالإشعارات من إعدادات النظام لتصلك التنبيهات."
        }
    }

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
                DuljahCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "التنبيهات اليومية",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.gold,
                            fontWeight = FontWeight.Bold,
                        )

                        ReminderRow(
                            title = "تنبيه الغدوة (أذكار الصباح)",
                            time = settings.morningTime,
                            enabled = settings.morningEnabled,
                            onToggle = { enabled ->
                                if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !ReminderScheduler.hasNotificationPermission(context)) {
                                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                                onSetMorningReminder(enabled, null)
                            },
                            onPickTime = { editingSlot = EditingReminderSlot.MORNING },
                        )

                        HorizontalDivider(color = colors.border)

                        ReminderRow(
                            title = "تنبيه الروحة (أذكار المساء)",
                            time = settings.eveningTime,
                            enabled = settings.eveningEnabled,
                            onToggle = { enabled ->
                                if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !ReminderScheduler.hasNotificationPermission(context)) {
                                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                                onSetEveningReminder(enabled, null)
                            },
                            onPickTime = { editingSlot = EditingReminderSlot.EVENING },
                        )

                        HorizontalDivider(color = colors.border)

                        ReminderRow(
                            title = "تنبيه الدلجة (النوم وآخر الليل)",
                            time = settings.nightTime,
                            enabled = settings.nightEnabled,
                            onToggle = { enabled ->
                                if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !ReminderScheduler.hasNotificationPermission(context)) {
                                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                                onSetNightReminder(enabled, null)
                            },
                            onPickTime = { editingSlot = EditingReminderSlot.NIGHT },
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Button(
                            onClick = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !ReminderScheduler.hasNotificationPermission(context)) {
                                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    val shown = ReminderScheduler.showTestNotification(context)
                                    notificationStatusMsg = if (shown) {
                                        "تم إرسال إشعار تجريبي الآن — تفقد ستارة الهاتف لرؤية أيقونة دُلْجَة البيضاء."
                                    } else {
                                        "تعذّر إرسال الإشعار لعدم توفر إذن الإشعارات."
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.gold,
                                contentColor = colors.onGold,
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_test_notification_button"),
                        ) {
                            Icon(Icons.Outlined.NotificationsActive, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("تجربة الإشعار الآن")
                        }

                        notificationStatusMsg?.let { msg ->
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.success,
                            )
                        }
                    }
                }
            }
        }
    }

    val activeSlot = editingSlot
    if (activeSlot != null) {
        val currentTime = when (activeSlot) {
            EditingReminderSlot.MORNING -> settings.morningTime
            EditingReminderSlot.EVENING -> settings.eveningTime
            EditingReminderSlot.NIGHT -> settings.nightTime
        }
        val (initHour, initMinute) = ReminderScheduler.parseTimeOrDefault(currentTime, 6, 30)
        val timePickerState = rememberTimePickerState(
            initialHour = initHour,
            initialMinute = initMinute,
            is24Hour = true,
        )

        AlertDialog(
            onDismissRequest = { editingSlot = null },
            containerColor = colors.surface,
            title = { Text("تحديد موعد التنبيه", color = colors.text) },
            text = { TimePicker(state = timePickerState) },
            confirmButton = {
                Button(
                    onClick = {
                        val formatted = String.format(Locale.US, "%02d:%02d", timePickerState.hour, timePickerState.minute)
                        when (activeSlot) {
                            EditingReminderSlot.MORNING -> onSetMorningReminder(null, formatted)
                            EditingReminderSlot.EVENING -> onSetEveningReminder(null, formatted)
                            EditingReminderSlot.NIGHT -> onSetNightReminder(null, formatted)
                        }
                        editingSlot = null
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
                TextButton(onClick = { editingSlot = null }) {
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
private fun ReminderRow(
    title: String,
    time: String,
    enabled: Boolean,
    onToggle: (Boolean) -> Unit,
    onPickTime: () -> Unit,
) {
    val colors = DuljahThemeTokens.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, color = colors.text)
            TextButton(onClick = onPickTime) {
                Text("الوقت: $time", style = MaterialTheme.typography.labelLarge, color = colors.gold)
            }
        }
        Switch(
            checked = enabled,
            onCheckedChange = onToggle,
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
