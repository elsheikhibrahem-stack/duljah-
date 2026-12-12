package com.example.midad

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.draw.drawBehind
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun MidadFeedRow(
    entry: ReflectionEntry,
    onClick: () -> Unit,
    onTogglePinned: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    val palette = MidadThemeTokens.palette
    val accent = when (entry.category) {
        ReflectionCategory.THOUGHT -> palette.oliveAccent
        ReflectionCategory.ILLUMINATION -> palette.goldAccent
        ReflectionCategory.MEDITATION -> Color(0xFF527399)
        ReflectionCategory.DHIKR_DUA -> Color(0xFFB86B64)
    }
    val preview = entry.content
        .replace("**", "")
        .replace(Regex("\\s+"), " ")
        .trim()
        .let { text -> if (text.length > 64) "${text.take(64)}…" else text }
    val date = MidadFormatting.formatArabicDate(entry.updatedAt)
        .substringBefore(" ·")
        .substringBeforeLast(" ")

    Row(
        modifier = Modifier
            .background(
                if (entry.isPinned) palette.goldAccent.copy(alpha = if (palette.isDark) 0.09f else 0.045f)
                else palette.surface,
            )
            .drawBehind {
                val stroke = 1.dp.toPx()
                val y = size.height - stroke / 2f
                drawLine(
                    color = palette.border.copy(alpha = if (palette.isDark) 0.72f else 0.9f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = stroke,
                )
            }
            .clickable(onClick = onClick)
            .testTag("reflection_card_${entry.id}"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .heightIn(min = 64.dp)
                .background(accent),
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 13.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = entry.title.ifBlank { "تدوينة بلا عنوان" },
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 18.sp,
                    lineHeight = 27.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = palette.textPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Text(
                    text = entry.category.label,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = accent,
                    maxLines = 1,
                )
                if (preview.isNotBlank()) {
                    Text("·", style = MaterialTheme.typography.labelSmall, color = palette.textMuted)
                    Text(
                        text = preview,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = palette.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        Row(
            modifier = Modifier.padding(start = 2.dp, end = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(1.dp),
        ) {
            if (entry.isPinned) {
                IconButton(
                    onClick = onTogglePinned,
                    modifier = Modifier.size(30.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PushPin,
                        contentDescription = "إلغاء التثبيت",
                        tint = palette.goldAccent,
                        modifier = Modifier.size(15.dp),
                    )
                }
            }
            if (date.isNotBlank()) {
                Text(
                    text = date,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = palette.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.size(30.dp),
            ) {
                Icon(
                    imageVector = if (entry.isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = if (entry.isFavorite) "إزالة من المفضلة" else "إضافة للمفضلة",
                    tint = if (entry.isFavorite) palette.danger else palette.textMuted.copy(alpha = 0.65f),
                    modifier = Modifier.size(17.dp),
                )
            }
        }
    }
}

@Composable
internal fun MidadFeedGridCard(entry: ReflectionEntry, onClick: () -> Unit) {
    val palette = MidadThemeTokens.palette
    val accent = when (entry.category) {
        ReflectionCategory.THOUGHT -> palette.oliveAccent
        ReflectionCategory.ILLUMINATION -> palette.goldAccent
        ReflectionCategory.MEDITATION -> Color(0xFF527399)
        ReflectionCategory.DHIKR_DUA -> Color(0xFFB86B64)
    }
    val date = MidadFormatting.formatArabicDate(entry.updatedAt)
        .substringBefore(" ·")
        .substringBeforeLast(" ")
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = palette.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, palette.border),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 112.dp)
            .testTag("reflection_card_${entry.id}"),
    ) {
        Row {
            Box(Modifier.width(4.dp).heightIn(min = 112.dp).background(accent))
            Column(
                modifier = Modifier.weight(1f).padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = entry.title.ifBlank { "تدوينة بلا عنوان" },
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 17.sp, lineHeight = 25.sp),
                    color = palette.textPrimary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(entry.category.label, style = MaterialTheme.typography.labelSmall, color = accent)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (entry.isPinned) {
                            Icon(Icons.Rounded.PushPin, contentDescription = "مثبتة", tint = palette.goldAccent, modifier = Modifier.size(13.dp))
                        }
                        if (date.isNotBlank()) {
                            Text(date, style = MaterialTheme.typography.labelSmall, color = palette.textMuted, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}
