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
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DuljahSettings
import com.example.prayer.NextWirdReminderKind
import com.example.prayer.PrayerScheduleCalculator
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

    val currentDateKey = remember(nowMillis) {
        PrayerScheduleCalculator.formatDateKey(nowMillis)
    }

    val todaySchedule = remember(
        currentDateKey,
        settings.latitude,
        settings.longitude,
        settings.calculationMethod,
        settings.asrMadhab,
        settings.ghadwahOffsetMinutes,
        settings.rawhahOffsetMinutes,
    ) {
        PrayerScheduleCalculator.calculateForDateKey(currentDateKey, settings)
    }

    val nextCountdown = remember(
        nowMillis,
        settings.latitude,
        settings.longitude,
        settings.calculationMethod,
        settings.asrMadhab,
        settings.ghadwahOffsetMinutes,
        settings.rawhahOffsetMinutes,
        settings.morningEnabled,
        settings.eveningEnabled,
        settings.lastSentGhadwahDate,
        settings.lastSentRawhahDate,
    ) {
        PrayerScheduleCalculator.computeNextReminder(nowMillis, settings)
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
                        text = "مواقيت الغدوة والروحة",
                        fontFamily = AmiriFontFamily,
                        fontSize = 20.sp,
                        lineHeight = 26.sp,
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

            // Live Countdown Strip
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
                        Icon(
                            imageVector = if (nextCountdown != null) {
                                Icons.Outlined.NotificationsActive
                            } else {
                                Icons.Outlined.Schedule
                            },
                            contentDescription = "التنبيه القادم",
                            tint = colors.emerald,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = if (nextCountdown != null) {
                                val daySuffix = if (nextCountdown.isTomorrow) " (غداً)" else ""
                                "التنبيه القادم: ${nextCountdown.title}$daySuffix"
                            } else {
                                "تنبيهات الغدوة والروحة متوقفة"
                            },
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.text,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (nextCountdown != null) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = PrayerScheduleCalculator.formatCountdown(nextCountdown.remainingMillis),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp,
                            ),
                            color = colors.gold,
                        )
                    }
                }
            }

            // Today's Prayer & Wird Times Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PrayerTimeMiniTile(
                    label = "الفجر",
                    timeText = PrayerScheduleCalculator.formatClockTime(todaySchedule.fajrMillis),
                    highlighted = false,
                    enabled = true,
                    modifier = Modifier.weight(1f),
                )
                PrayerTimeMiniTile(
                    label = "الغدوة (+${PrayerScheduleCalculator.toArabicIndic(settings.ghadwahOffsetMinutes.toString())}د)",
                    timeText = PrayerScheduleCalculator.formatClockTime(todaySchedule.ghadwahMillis),
                    highlighted = nextCountdown?.kind == NextWirdReminderKind.GHADWAH && !nextCountdown.isTomorrow,
                    enabled = settings.morningEnabled,
                    onClick = onOpenGhadwah,
                    modifier = Modifier.weight(1f),
                )
                PrayerTimeMiniTile(
                    label = "العصر",
                    timeText = PrayerScheduleCalculator.formatClockTime(todaySchedule.asrMillis),
                    highlighted = false,
                    enabled = true,
                    modifier = Modifier.weight(1f),
                )
                PrayerTimeMiniTile(
                    label = "الروحة (+${PrayerScheduleCalculator.toArabicIndic(settings.rawhahOffsetMinutes.toString())}د)",
                    timeText = PrayerScheduleCalculator.formatClockTime(todaySchedule.rawhahMillis),
                    highlighted = nextCountdown?.kind == NextWirdReminderKind.RAWHAH && !nextCountdown.isTomorrow,
                    enabled = settings.eveningEnabled,
                    onClick = onOpenRawhah,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun PrayerTimeMiniTile(
    label: String,
    timeText: String,
    highlighted: Boolean,
    enabled: Boolean,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val colors = DuljahThemeTokens.colors
    val shape = RoundedCornerShape(12.dp)
    val bgColor = when {
        highlighted -> colors.gold.copy(alpha = 0.14f)
        else -> colors.surfaceAlt
    }
    val borderColor = when {
        highlighted -> colors.gold
        else -> colors.border
    }

    Box(
        modifier = modifier
            .heightIn(min = 56.dp)
            .clip(shape)
            .background(bgColor)
            .border(BorderStroke(1.dp, borderColor), shape)
            .let { base -> if (onClick != null) base.clickable(onClick = onClick) else base }
            .padding(horizontal = 6.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (highlighted) colors.gold else colors.muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = timeText,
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
