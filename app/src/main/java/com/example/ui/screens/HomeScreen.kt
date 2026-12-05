package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.model.DailyProgress
import com.example.model.DhikrSection
import com.example.model.DuljahSettings
import com.example.model.ReadingBookmark
import com.example.model.SectionGroup
import com.example.model.SectionId
import com.example.model.TasbihState
import com.example.mushaf.model.MushafLastPosition
import com.example.ui.components.DuljahCard
import com.example.ui.components.DuljahSectionCard
import com.example.ui.components.performGentleHaptic
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.DuljahThemeTokens
import com.example.ui.theme.UthmaniFontFamily

@Composable
fun HomeScreen(
    sections: List<DhikrSection>,
    settings: DuljahSettings,
    progress: DailyProgress,
    tasbihState: TasbihState,
    sirBookmark: ReadingBookmark,
    sirLastPage: Int,
    mushafLastPosition: MushafLastPosition,
    mushafLastSurahName: String?,
    onOpenSection: (SectionId) -> Unit,
    onOpenMushaf: () -> Unit,
    onOpenTasbih: () -> Unit,
    onQuickIncrementTasbih: () -> Unit,
    onRefreshDate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = DuljahThemeTokens.colors
    val view = LocalView.current
    val haptic = LocalHapticFeedback.current
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                onRefreshDate()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val coreSections = remember(sections) {
        sections.filter { it.group == SectionGroup.CORE_TIMES }
    }
    val specialSections = remember(sections) {
        sections.filter { it.group == SectionGroup.SPECIAL_AWRAD }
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
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .testTag("home_uthmani_header"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                        style = TextStyle(
                            fontFamily = UthmaniFontFamily,
                            fontSize = 26.sp,
                            lineHeight = 46.sp,
                            textDirection = TextDirection.Rtl,
                            textAlign = TextAlign.Center,
                        ),
                        color = colors.gold,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(
                        text = "وَلَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ",
                        style = TextStyle(
                            fontFamily = UthmaniFontFamily,
                            fontSize = 23.sp,
                            lineHeight = 42.sp,
                            textDirection = TextDirection.Rtl,
                            textAlign = TextAlign.Center,
                        ),
                        color = colors.text,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            item {
                DuljahCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .clickable(onClick = onOpenMushaf)
                        .testTag("home_mushaf_card"),
                    borderColor = colors.gold.copy(alpha = 0.45f),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        colors.gold.copy(alpha = 0.14f),
                                        colors.surface,
                                    )
                                )
                            )
                            .padding(18.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .background(colors.gold.copy(alpha = 0.18f), RoundedCornerShape(16.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                    contentDescription = null,
                                    tint = colors.gold,
                                    modifier = Modifier.size(28.dp),
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Text(
                                    text = "المصحف الشريف",
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 23.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.text,
                                )
                                val surahName = mushafLastSurahName?.let { "سورة $it" } ?: "سورة الفاتحة"
                                Text(
                                    text = "متابعة التلاوة: $surahName · صفحة ${toArabicIndic(mushafLastPosition.pageNumber)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.muted,
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = colors.gold,
                            ) {
                                Text(
                                    text = "فتح",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.onGold,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                }
            }

            item {
                DuljahCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .clickable(onClick = onOpenTasbih)
                        .testTag("home_tasbih_card"),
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
                                .background(colors.success.copy(alpha = 0.16f), RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.TouchApp,
                                contentDescription = null,
                                tint = colors.success,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = "السبحة والتسبيح",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.text,
                            )
                            val targetLabel = if (tasbihState.target > 0) {
                                "${toArabicIndic(tasbihState.currentCount)} / ${toArabicIndic(tasbihState.target)}"
                            } else {
                                toArabicIndic(tasbihState.currentCount)
                            }
                            Text(
                                text = "${tasbihState.phrase} · $targetLabel",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.muted,
                            )
                        }
                        FilledTonalIconButton(
                            onClick = {
                                performGentleHaptic(settings.haptics, view, haptic, strong = false)
                                onQuickIncrementTasbih()
                            },
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = colors.gold.copy(alpha = 0.18f),
                                contentColor = colors.gold,
                            ),
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .testTag("home_tasbih_increment"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = "زيادة التسبيح",
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "أوراد اليوم والليلة",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.muted,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }

            items(coreSections, key = { it.id.key }) { section ->
                DuljahSectionCard(
                    section = section,
                    statusLabel = null,
                    onClick = { onOpenSection(section.id) },
                    modifier = Modifier.testTag("section_card_${section.id.key}"),
                )
            }

            item {
                Text(
                    text = "الأوراد الخاصة والأدعية",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.muted,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }

            items(specialSections, key = { it.id.key }) { section ->
                val badge = when (section.id) {
                    SectionId.SIR_AL_ASRAR -> when {
                        sirLastPage > 1 -> "صفحة ${toArabicIndic(sirLastPage)}"
                        sirBookmark.hasSavedBookmark -> "موضع محفوظ"
                        else -> null
                    }
                    else -> null
                }
                DuljahSectionCard(
                    section = section,
                    statusLabel = badge,
                    onClick = { onOpenSection(section.id) },
                    modifier = Modifier.testTag("section_card_${section.id.key}"),
                )
            }

            item {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

private fun toArabicIndic(number: Int): String {
    val digits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
    return number.toString().map { ch ->
        if (ch in '0'..'9') digits[ch - '0'] else ch
    }.joinToString("")
}
