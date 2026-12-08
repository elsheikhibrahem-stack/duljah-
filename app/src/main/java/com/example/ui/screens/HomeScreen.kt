package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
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
import com.example.mushaf.model.RecitationBookmark
import com.example.ui.components.DuljahCard
import com.example.ui.components.DuljahSectionCard
import com.example.ui.components.EmeraldTasbihIcon
import com.example.ui.components.IslamicBookmarkRibbonIcon
import com.example.ui.components.OfflinePrayerSummaryCard
import com.example.ui.components.OrnateCornerFiligree
import com.example.ui.components.OrnateFlankedLine
import com.example.ui.components.OrnateMushafIcon
import com.example.ui.components.OrnateSectionHeader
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
    recitationBookmark: RecitationBookmark = RecitationBookmark(),
    recitationBookmarkSurahName: String? = null,
    onOpenSection: (SectionId) -> Unit,
    onOpenMushaf: () -> Unit,
    onResumeRecitationBookmark: () -> Unit = onOpenMushaf,
    onOpenTasbih: () -> Unit,
    onOpenPrayerSettings: () -> Unit,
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
            .background(
                Brush.verticalGradient(
                    colors = listOf(colors.backgroundGlow, colors.background),
                )
            ),
        contentAlignment = Alignment.TopCenter,
    ) {
        // Delicate top corner arabesque ornaments
        OrnateCornerFiligree(
            color = colors.gold,
            mirrorHorizontal = false,
            modifier = Modifier.align(androidx.compose.ui.AbsoluteAlignment.TopLeft),
        )
        OrnateCornerFiligree(
            color = colors.gold,
            mirrorHorizontal = true,
            modifier = Modifier.align(androidx.compose.ui.AbsoluteAlignment.TopRight),
        )

        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 4.dp)
                        .testTag("home_uthmani_header"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    OrnateFlankedLine(lineColor = colors.gold) {
                        Text(
                            text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                            style = TextStyle(
                                fontFamily = UthmaniFontFamily,
                                fontSize = 25.sp,
                                lineHeight = 42.sp,
                                textDirection = TextDirection.Rtl,
                                textAlign = TextAlign.Center,
                            ),
                            color = colors.gold,
                        )
                    }
                    OrnateFlankedLine(lineColor = colors.emerald) {
                        Text(
                            text = "وَلَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ",
                            style = TextStyle(
                                fontFamily = UthmaniFontFamily,
                                fontSize = 22.sp,
                                lineHeight = 38.sp,
                                textDirection = TextDirection.Rtl,
                                textAlign = TextAlign.Center,
                            ),
                            color = colors.text,
                        )
                    }
                }
            }

            item {
                val outerShape = RoundedCornerShape(24.dp)
                val innerShape = RoundedCornerShape(20.dp)
                DuljahCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(outerShape)
                        .clickable(onClick = onOpenMushaf)
                        .testTag("home_mushaf_card"),
                    borderColor = colors.emerald,
                    borderWidth = 1.6.dp,
                    cornerRadius = 24.dp,
                    elevation = 5.dp,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(colors.featuredTop, colors.featuredBottom),
                                )
                            )
                            .padding(4.dp)
                            .border(
                                border = BorderStroke(0.75.dp, colors.gold.copy(alpha = 0.48f)),
                                shape = innerShape,
                            )
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                OrnateMushafIcon(modifier = Modifier.size(54.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Text(
                                        text = "المصحف الشريف",
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 23.sp,
                                        lineHeight = 30.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.gold,
                                    )
                                    val surahName = mushafLastSurahName?.let { "سورة $it" } ?: "سورة الفاتحة"
                                    Text(
                                        text = "آخر موضع: $surahName · صفحة ${toArabicIndic(mushafLastPosition.pageNumber)}",
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                                        color = colors.text.copy(alpha = 0.85f),
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Box(
                                    modifier = Modifier
                                        .heightIn(min = 42.dp)
                                        .shadow(
                                            elevation = 3.dp,
                                            shape = RoundedCornerShape(21.dp),
                                            ambientColor = colors.goldDeep.copy(alpha = 0.35f),
                                        )
                                        .clip(RoundedCornerShape(21.dp))
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(colors.goldLight, colors.gold, colors.goldDeep),
                                            )
                                        )
                                        .padding(horizontal = 20.dp, vertical = 9.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "فتح",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                        ),
                                        color = colors.onGold,
                                    )
                                }
                            }

                            if (recitationBookmark.isSet) {
                                val bmSurah = (recitationBookmarkSurahName ?: recitationBookmark.surahName)
                                    ?.let { "سورة $it" }
                                    ?: "سورة ${toArabicIndic(recitationBookmark.surahNumber)}"
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(colors.gold.copy(alpha = if (colors.isDark) 0.16f else 0.11f))
                                        .border(
                                            border = BorderStroke(1.dp, colors.gold.copy(alpha = 0.55f)),
                                            shape = RoundedCornerShape(14.dp),
                                        )
                                        .clickable(onClick = onResumeRecitationBookmark)
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                        .testTag("home_resume_recitation_button"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        IslamicBookmarkRibbonIcon(
                                            tint = colors.gold,
                                            accentTint = colors.emerald,
                                            filled = true,
                                            modifier = Modifier.size(20.dp),
                                        )
                                        Column {
                                            Text(
                                                text = "علامة وقف التلاوة والحفظ",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.gold,
                                                fontWeight = FontWeight.Bold,
                                            )
                                            val homeBmLocation = if (recitationBookmark.hasImageCoordinates) {
                                                "$bmSurah · صفحة ${toArabicIndic(recitationBookmark.pageNumber)}"
                                            } else {
                                                "$bmSurah · آية ${toArabicIndic(recitationBookmark.ayahNumber)}"
                                            }
                                            Text(
                                                text = homeBmLocation,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colors.text,
                                                fontWeight = FontWeight.Medium,
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .heightIn(min = 38.dp)
                                            .clip(RoundedCornerShape(18.dp))
                                            .background(colors.emerald)
                                            .padding(horizontal = 14.dp, vertical = 8.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = "متابعة التلاوة",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                            ),
                                            color = colors.onGold,
                                        )
                                    }
                                }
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
                    elevation = 3.dp,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .background(colors.emeraldSoft, RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            EmeraldTasbihIcon(
                                beadColor = colors.emerald,
                                accentColor = colors.gold,
                                modifier = Modifier.size(32.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = "السبحة والتسبيح",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 20.sp,
                                    lineHeight = 26.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = colors.text,
                            )
                            val targetLabel = if (tasbihState.target > 0) {
                                "${toArabicIndic(tasbihState.currentCount)} / ${toArabicIndic(tasbihState.target)}"
                            } else {
                                toArabicIndic(tasbihState.currentCount)
                            }
                            Text(
                                text = "${tasbihState.phrase} · $targetLabel",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                ),
                                color = colors.gold,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .shadow(
                                    elevation = 4.dp,
                                    shape = CircleShape,
                                    ambientColor = colors.goldDeep.copy(alpha = 0.35f),
                                )
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(colors.goldLight, colors.gold, colors.goldDeep),
                                    )
                                )
                                .clickable {
                                    performGentleHaptic(settings.haptics, view, haptic, strong = false)
                                    onQuickIncrementTasbih()
                                }
                                .testTag("home_tasbih_increment"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = "زيادة التسبيح",
                                tint = colors.onGold,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }
                }
            }

            item {
                OfflinePrayerSummaryCard(
                    settings = settings,
                    onOpenSettings = onOpenPrayerSettings,
                    onOpenGhadwah = { onOpenSection(SectionId.MORNING) },
                    onOpenRawhah = { onOpenSection(SectionId.EVENING) },
                )
            }

            item {
                OrnateSectionHeader(
                    title = "أوراد اليوم والليلة",
                    modifier = Modifier.padding(top = 4.dp, bottom = 2.dp),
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
                OrnateSectionHeader(
                    title = "الأوراد الخاصة والأدعية",
                    modifier = Modifier.padding(top = 8.dp, bottom = 2.dp),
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
                Spacer(modifier = Modifier.height(14.dp))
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
