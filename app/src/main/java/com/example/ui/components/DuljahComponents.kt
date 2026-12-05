package com.example.ui.components

import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.Flare
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.WbTwilight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.DhikrSection
import com.example.model.SectionId
import com.example.ui.theme.DuljahThemeTokens
import com.example.ui.theme.sectionBadgeColors

@Composable
fun DuljahCard(
    modifier: Modifier = Modifier,
    borderColor: androidx.compose.ui.graphics.Color? = null,
    backgroundColor: androidx.compose.ui.graphics.Color? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = DuljahThemeTokens.colors
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        color = backgroundColor ?: colors.surface,
        border = BorderStroke(1.dp, borderColor ?: colors.border),
        tonalElevation = 1.dp,
    ) {
        Column(content = content)
    }
}

@Composable
fun DuljahSectionCard(
    section: DhikrSection,
    statusLabel: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = DuljahThemeTokens.colors
    val badge = sectionBadgeColors(section.id, colors.isDark)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.border),
        tonalElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(badge.iconBackground, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = sectionIcon(section.id),
                    contentDescription = null,
                    tint = badge.iconTint,
                    modifier = Modifier.size(24.dp),
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = section.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.text,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (!statusLabel.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = colors.gold.copy(alpha = 0.14f),
                        ) {
                            Text(
                                text = statusLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.gold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                Text(
                    text = section.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = section.itemCountLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.gold.copy(alpha = 0.9f),
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                contentDescription = "فتح ${section.title}",
                tint = colors.muted,
            )
        }
    }
}

fun sectionIcon(sectionId: SectionId): ImageVector = when (sectionId) {
    SectionId.MORNING -> Icons.Outlined.WbSunny
    SectionId.EVENING -> Icons.Outlined.WbTwilight
    SectionId.NIGHT -> Icons.Outlined.Bedtime
    SectionId.DAILY -> Icons.Outlined.Spa
    SectionId.SAMMANI_WIRD -> Icons.Outlined.AutoStories
    SectionId.SIR_AL_ASRAR -> Icons.AutoMirrored.Outlined.MenuBook
    SectionId.NIGHT_SUPPLICATIONS -> Icons.Outlined.NightsStay
    SectionId.OPENING_MORNING -> Icons.Outlined.Flare
    SectionId.SUPPLICATIONS -> Icons.Outlined.VolunteerActivism
}

fun performGentleHaptic(
    enabled: Boolean,
    view: View,
    hapticFeedback: HapticFeedback,
    strong: Boolean = false,
) {
    if (!enabled) return
    if (strong) {
        hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
    } else {
        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
    }
}
