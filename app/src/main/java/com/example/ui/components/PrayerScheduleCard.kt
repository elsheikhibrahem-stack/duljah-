package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DuljahSettings
import com.example.prayer.NextWirdReminderKind
import com.example.prayer.PrayerAlertMode
import com.example.prayer.PrayerScheduleCalculator
import com.example.prayer.PrayerType
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.DuljahThemeTokens
import kotlinx.coroutines.delay

@Composable
fun OfflinePrayerSummaryCard(
    settings: DuljahSettings,
    onOpenSettings: (() -> Unit)? = null,
    onOpenGhadwah: (() -> Unit)? = null,
    onOpenRawhah: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val colors = DuljahThemeTokens.colors
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1_000L)
        }
    }

    val cityTimeZone = remember(settings.cityTimeZoneId) {
        settings.resolvedTimeZone()
    }

    val currentDateKey = remember(nowMillis, cityTimeZone) {
        PrayerScheduleCalculator.formatDateKey(nowMillis, cityTimeZone)
    }

    val todaySchedule = remember(
        currentDateKey,
        settings.latitude,
        settings.longitude,
        settings.cityTimeZoneId,
        settings.calculationMethod,
        settings.asrMadhab,
        settings.ghadwahOffsetMinutes,
        settings.rawhahOffsetMinutes,
    ) {
        PrayerScheduleCalculator.calculateForDateKey(currentDateKey, settings, cityTimeZone)
    }

    val nextPrayer = remember(
        nowMillis,
        settings.latitude,
        settings.longitude,
        settings.cityTimeZoneId,
        settings.calculationMethod,
        settings.asrMadhab,
    ) {
        PrayerScheduleCalculator.computeNextPrayer(nowMillis, settings, cityTimeZone)
    }

    val nextWird = remember(
        nowMillis,
        settings.latitude,
        settings.longitude,
        settings.cityTimeZoneId,
        settings.calculationMethod,
        settings.asrMadhab,
        settings.ghadwahOffsetMinutes,
        settings.rawhahOffsetMinutes,
        settings.morningEnabled,
        settings.eveningEnabled,
        settings.lastSentGhadwahDate,
        settings.lastSentRawhahDate,
    ) {
        PrayerScheduleCalculator.computeNextReminder(nowMillis, settings, cityTimeZone)
    }

    var selectedPrayer by rememberSaveable { mutableStateOf(nextPrayer.prayer) }
    val selectedPrayerConfig = settings.alertConfigFor(selectedPrayer)
    val selectedPrayerTimeText = remember(todaySchedule, selectedPrayer, cityTimeZone) {
        PrayerScheduleCalculator.formatClockTime(
            millis = todaySchedule.timeFor(selectedPrayer),
            timeZone = cityTimeZone,
        )
    }

    DuljahCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("prayer_schedule_card"),
        borderColor = colors.gold.copy(alpha = 0.45f),
        elevation = 3.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Card Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = "مواقيت الصلاة",
                        fontFamily = AmiriFontFamily,
                        fontSize = 21.sp,
                        lineHeight = 27.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.gold,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = "الموقع",
                            tint = colors.emerald,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = "${settings.cityName} · ${settings.calculationMethod.arabicName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.muted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                if (onOpenSettings != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colors.surfaceAlt,
                        border = BorderStroke(1.dp, colors.border),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onOpenSettings)
                            .testTag("prayer_card_settings_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Tune,
                                contentDescription = "ضبط المواقيت",
                                tint = colors.gold,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "ضبط",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.text,
                            )
                        }
                    }
                }
            }

            // Next Prayer & Live Countdown Banner
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = colors.emeraldSoft,
                border = BorderStroke(1.dp, colors.emerald.copy(alpha = 0.25f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("live_prayer_countdown"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        DuljahNotificationBadge(
                            isActive = true,
                            badgeSize = 30.dp,
                            iconSize = 18.dp,
                        )
                        Column {
                            val daySuffix = if (nextPrayer.isTomorrow) " (غداً)" else ""
                            Text(
                                text = "الصلاة التالية: ${nextPrayer.prayer.arabicName}$daySuffix",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = colors.text,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "الوقت: ${PrayerScheduleCalculator.formatClockTime(nextPrayer.targetMillis, cityTimeZone)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.muted,
                                maxLines = 1,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = PrayerScheduleCalculator.formatCountdown(nextPrayer.remainingMillis),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp,
                        ),
                        color = colors.gold,
                    )
                }
            }

            // 5-Prayer Selector Row (displays names only; selected prayer time shown below alone)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                PrayerType.entries.forEach { prayer ->
                    val isSelected = prayer == selectedPrayer
                    val isUpcoming = !nextPrayer.isTomorrow && nextPrayer.prayer == prayer
                    val chipShape = RoundedCornerShape(11.dp)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(chipShape)
                            .background(
                                when {
                                    isSelected -> colors.gold
                                    isUpcoming -> colors.gold.copy(alpha = 0.14f)
                                    else -> colors.surfaceAlt
                                }
                            )
                            .border(
                                width = 1.dp,
                                color = when {
                                    isSelected -> colors.gold
                                    isUpcoming -> colors.gold.copy(alpha = 0.55f)
                                    else -> colors.border
                                },
                                shape = chipShape,
                            )
                            .clickable { selectedPrayer = prayer }
                            .padding(horizontal = 4.dp, vertical = 6.dp)
                            .testTag("home_prayer_tab_${prayer.key}"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = prayer.arabicName,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSelected || isUpcoming) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = when {
                                isSelected -> colors.onGold
                                isUpcoming -> colors.gold
                                else -> colors.text
                            },
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            // Single Selected Prayer Time Panel (only the selected prayer's time is shown)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = colors.surfaceAlt,
                border = BorderStroke(1.dp, colors.gold.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("selected_prayer_time_panel"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "صلاة ${selectedPrayer.arabicName}",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = AmiriFontFamily,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = colors.text,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = when (selectedPrayerConfig.mode) {
                                    PrayerAlertMode.ADHAN -> Icons.Outlined.VolumeUp
                                    PrayerAlertMode.SHORT_ALERT -> Icons.Outlined.NotificationsActive
                                    PrayerAlertMode.VIBRATE -> Icons.Outlined.Vibration
                                    PrayerAlertMode.SILENT -> Icons.Outlined.NotificationsOff
                                },
                                contentDescription = selectedPrayerConfig.mode.arabicLabel,
                                tint = if (selectedPrayerConfig.mode == PrayerAlertMode.SILENT) colors.muted else colors.emerald,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = "التنبيه: ${selectedPrayerConfig.mode.arabicLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.muted,
                            )
                        }
                    }

                    Text(
                        text = selectedPrayerTimeText,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                        ),
                        color = colors.gold,
                        modifier = Modifier.testTag("selected_prayer_time_text"),
                    )
                }
            }

            // Preserved Ghadwah & Rawhah Reminders Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                WirdReminderMiniTile(
                    label = "أذكار الغدوة (+${PrayerScheduleCalculator.toArabicIndic(settings.ghadwahOffsetMinutes.toString())}د)",
                    timeText = PrayerScheduleCalculator.formatClockTime(todaySchedule.ghadwahMillis, cityTimeZone),
                    highlighted = nextWird?.kind == NextWirdReminderKind.GHADWAH && !nextWird.isTomorrow,
                    enabled = settings.morningEnabled,
                    onClick = onOpenGhadwah,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("prayer_card_ghadwah_tile"),
                )
                WirdReminderMiniTile(
                    label = "أذكار الروحة (+${PrayerScheduleCalculator.toArabicIndic(settings.rawhahOffsetMinutes.toString())}د)",
                    timeText = PrayerScheduleCalculator.formatClockTime(todaySchedule.rawhahMillis, cityTimeZone),
                    highlighted = nextWird?.kind == NextWirdReminderKind.RAWHAH && !nextWird.isTomorrow,
                    enabled = settings.eveningEnabled,
                    onClick = onOpenRawhah,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("prayer_card_rawhah_tile"),
                )
            }
        }
    }
}

@Composable
private fun WirdReminderMiniTile(
    label: String,
    timeText: String,
    highlighted: Boolean,
    enabled: Boolean,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val colors = DuljahThemeTokens.colors
    val shape = RoundedCornerShape(12.dp)
    val bgColor = if (highlighted) colors.gold.copy(alpha = 0.14f) else colors.surfaceAlt
    val borderColor = if (highlighted) colors.gold else colors.border

    Box(
        modifier = modifier
            .heightIn(min = 54.dp)
            .clip(shape)
            .background(bgColor)
            .border(BorderStroke(1.dp, borderColor), shape)
            .let { base -> if (onClick != null) base.clickable(onClick = onClick) else base }
            .padding(horizontal = 10.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (highlighted) colors.gold else colors.muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (enabled) timeText else "متوقف",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                ),
                color = if (enabled) colors.text else colors.muted,
                maxLines = 1,
            )
        }
    }
}
