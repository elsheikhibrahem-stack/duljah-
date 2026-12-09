package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.withStyle
import com.example.data.DuljahDataRepository
import com.example.model.DailyProgress
import com.example.model.DhikrItem
import com.example.model.DhikrSection
import com.example.model.DuljahSettings
import com.example.ui.components.performGentleHaptic
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.ArefRuqaaFontFamily
import com.example.ui.theme.DuljahThemeTokens
import com.example.ui.theme.ReadingPaperBorderColor
import com.example.ui.theme.ReadingPaperColor
import com.example.ui.theme.ReadingPaperSoftColor
import com.example.ui.theme.ScheherazadeNewFontFamily
import androidx.compose.foundation.text.appendInlineContent

private val PageOuter = Color(0xFF2A1E17)
private val PagePaperTop = Color(0xFFF8F1E1)
private val PagePaperMid = Color(0xFFF6EEDB)
private val PagePaperBottom = Color(0xFFEFE3C6)
private val PagePaperEdge = Color(0xFFE5D4B3)
private val PageInk = Color(0xFF23180D)
private val PageInkMuted = Color(0xFF6B5335)
private val PageGold = Color(0xFFC8A96E)
private val PageGoldDark = Color(0xFF8C5A19)
private val PageGoldLight = Color(0x29C8A96E)
private val PageVerse = Color(0xFF8C5A19)
private val InlinePillBackground = Color(0xFFEDE0C4)
private val InlinePillComplete = Color(0xFF1E5631)
private const val InlineCounterContentId = "opening_morning_counter"
private const val InlineCounterMarker = "⟦COUNTER⟧"

@Composable
internal fun OpeningMorningNativePage(
    fontScale: Float,
    hapticsEnabled: Boolean,
    onScrollChromeVisibleChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var count by remember { mutableIntStateOf(0) }
    val haptic = LocalHapticFeedback.current
    NativeOrnateTextPage(
        title = "۞ أذكار أستفتاحية الصباح ۞",
        paragraphs = OpeningMorningParagraphs,
        fontFamily = AmiriFontFamily,
        fontScale = fontScale,
        secondaryTitle = null,
        paragraphBreakBefore = -1,
        inlineCounterValue = count,
        onInlineCounterTap = {
            if (count < 3) {
                val completed = count + 1 == 3
                count += 1
                performGentleHaptic(hapticsEnabled, it, haptic, strong = completed)
            }
        },
        onScrollChromeVisibleChange = onScrollChromeVisibleChange,
        modifier = modifier,
    )
}

@Composable
internal fun NightSupplicationsNativePage(
    fontScale: Float,
    onScrollChromeVisibleChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    NativeOrnateTextPage(
        title = "۞ أدعية قيام الليل ۞",
        paragraphs = NightSupplicationParagraphs,
        fontFamily = ScheherazadeNewFontFamily,
        fontScale = fontScale,
        secondaryTitle = "۞ أدعية مختارة ۞",
        paragraphBreakBefore = 6,
        inlineCounterValue = 0,
        onInlineCounterTap = null,
        onScrollChromeVisibleChange = onScrollChromeVisibleChange,
        modifier = modifier,
    )
}

@Composable
private fun NativeOrnateTextPage(
    title: String,
    paragraphs: List<String>,
    fontFamily: FontFamily,
    fontScale: Float,
    secondaryTitle: String?,
    paragraphBreakBefore: Int,
    inlineCounterValue: Int,
    onInlineCounterTap: ((android.view.View) -> Unit)?,
    onScrollChromeVisibleChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    val chromeConnection = rememberNativeChromeConnection(
        canScrollForward = { scrollState.canScrollForward },
        onChromeVisibleChange = onScrollChromeVisibleChange,
    )
    val paperBrush = Brush.verticalGradient(
        colorStops = arrayOf(
            0f to PagePaperTop,
            0.5f to PagePaperMid,
            1f to PagePaperBottom,
        ),
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF3A2A1D), PageOuter),
                ),
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(chromeConnection)
                .verticalScroll(scrollState)
                .padding(4.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(14.dp, RoundedCornerShape(14.dp), ambientColor = Color(0x7320140A))
                    .clip(RoundedCornerShape(14.dp))
                    .background(paperBrush)
                    .padding(3.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(3.dp, PageGold, RoundedCornerShape(11.dp))
                        .padding(4.dp)
                        .border(1.dp, PageGoldDark, RoundedCornerShape(8.dp))
                        .padding(horizontal = 11.dp, vertical = 18.dp),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        NativePageHeader(title = title, isSecondary = false)
                        Spacer(Modifier.height(4.dp))
                        paragraphs.forEachIndexed { index, paragraph ->
                            if (secondaryTitle != null && index == paragraphBreakBefore) {
                                NativeTextPageDivider()
                                NativePageHeader(title = secondaryTitle, isSecondary = true)
                                Spacer(Modifier.height(4.dp))
                            }
                            NativeOrnateParagraph(
                                text = paragraph,
                                fontFamily = fontFamily,
                                fontScale = fontScale,
                                inlineCounterValue = inlineCounterValue,
                                onInlineCounterTap = onInlineCounterTap,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = if (index == 0 || index == paragraphBreakBefore) 0.dp else 12.dp),
                            )
                        }
                        Spacer(Modifier.height(23.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(width = 0.7.dp, color = PageGold.copy(alpha = 0.45f), shape = RoundedCornerShape(1.dp))
                                .padding(top = 11.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "✦ ۞ ✦",
                                color = PageGoldDark,
                                fontFamily = AmiriFontFamily,
                                fontSize = 14.sp,
                            )
                        }
                    }
                    MushafCornerOrnament(
                        color = PageGoldDark,
                        mirrorHorizontal = false,
                        mirrorVertical = false,
                        modifier = Modifier.align(Alignment.TopStart).padding(3.dp),
                    )
                    MushafCornerOrnament(
                        color = PageGoldDark,
                        mirrorHorizontal = true,
                        mirrorVertical = false,
                        modifier = Modifier.align(Alignment.TopEnd).padding(3.dp),
                    )
                    MushafCornerOrnament(
                        color = PageGoldDark,
                        mirrorHorizontal = false,
                        mirrorVertical = true,
                        modifier = Modifier.align(Alignment.BottomStart).padding(3.dp),
                    )
                    MushafCornerOrnament(
                        color = PageGoldDark,
                        mirrorHorizontal = true,
                        mirrorVertical = true,
                        modifier = Modifier.align(Alignment.BottomEnd).padding(3.dp),
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}

@Composable
private fun NativePageHeader(title: String, isSecondary: Boolean) {
    val titleSize = if (isSecondary) 25.sp else 30.sp
    val shape = RoundedCornerShape(6.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(Color.Transparent, PageGoldLight, PageGoldLight, Color.Transparent),
                ),
            )
            .padding(horizontal = 10.dp, vertical = if (isSecondary) 9.dp else 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = title,
            fontFamily = ArefRuqaaFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = titleSize,
            lineHeight = titleSize * 1.5f,
            color = PageGoldDark,
            textAlign = TextAlign.Center,
        )
    }
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.5.dp),
    ) {
        drawLine(PageGold, Offset.Zero, Offset(size.width, 0f), strokeWidth = size.height)
    }
}

@Composable
private fun NativeOrnateParagraph(
    text: String,
    fontFamily: FontFamily,
    fontScale: Float,
    inlineCounterValue: Int,
    onInlineCounterTap: ((android.view.View) -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val pageText = remember(text, inlineCounterValue) {
        buildAnnotatedString {
            var cursor = 0
            val pattern = Regex("⟦COUNTER⟧|﴿[٠-٩]+﴾|[۞۩]|\\(بسم الله الرحمن الرحيم\\)")
            pattern.findAll(text).forEach { match ->
                append(text.substring(cursor, match.range.first))
                when {
                    match.value == InlineCounterMarker -> appendInlineContent(
                        InlineCounterContentId,
                        alternateText = "${toArabicIndic(inlineCounterValue)} / ٣",
                    )
                    match.value.startsWith("(بسم") -> withStyle(
                        SpanStyle(color = PageGoldDark, fontWeight = FontWeight.Bold),
                    ) { append(match.value) }
                    else -> withStyle(
                        SpanStyle(color = PageVerse, fontFamily = AmiriFontFamily, fontWeight = FontWeight.Bold),
                    ) { append(match.value) }
                }
                cursor = match.range.last + 1
            }
            if (cursor < text.length) append(text.substring(cursor))
        }
    }
    val inlineContents = if (onInlineCounterTap != null) {
        mapOf(
            InlineCounterContentId to InlineTextContent(
                Placeholder(
                    width = 3.9.em,
                    height = 1.38.em,
                    placeholderVerticalAlign = PlaceholderVerticalAlign.Center,
                ),
            ) {
                val currentView = LocalView.current
                val isComplete = inlineCounterValue >= 3
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(if (isComplete) InlinePillComplete else InlinePillBackground)
                        .border(1.2.dp, if (isComplete) InlinePillComplete else PageGold, CircleShape)
                        .clickable(role = Role.Button) { onInlineCounterTap(currentView) },
                    contentAlignment = Alignment.Center,
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = if (isComplete) "✓ ٣" else "${toArabicIndic(inlineCounterValue)} / ٣",
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isComplete) Color.White else PageGoldDark,
                        )
                    }
                }
            },
        )
    } else {
        emptyMap()
    }
    Text(
        text = pageText,
        inlineContent = inlineContents,
        modifier = modifier,
        style = TextStyle(
            fontFamily = fontFamily,
            fontSize = (24.8f * fontScale).sp,
            lineHeight = (54.5f * fontScale).sp,
            color = PageInk,
            textDirection = TextDirection.Rtl,
            textAlign = TextAlign.Justify,
        ),
    )
}

@Composable
private fun NativeTextPageDivider() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 22.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Spacer(
            Modifier
                .weight(1f)
                .widthIn(max = 130.dp)
                .height(1.dp)
                .background(PageGold),
        )
        Text(
            text = "۩",
            modifier = Modifier.padding(horizontal = 12.dp),
            color = PageGoldDark,
            fontFamily = AmiriFontFamily,
            fontSize = 23.sp,
        )
        Spacer(
            Modifier
                .weight(1f)
                .widthIn(max = 130.dp)
                .height(1.dp)
                .background(PageGold),
        )
    }
}

@Composable
private fun MushafCornerOrnament(
    color: Color,
    mirrorHorizontal: Boolean,
    mirrorVertical: Boolean,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(34.dp)) {
        scale(
            scaleX = if (mirrorHorizontal) -1f else 1f,
            scaleY = if (mirrorVertical) -1f else 1f,
            pivot = Offset(size.width / 2f, size.height / 2f),
        ) {
            val sx = size.width / 40f
            val sy = size.height / 40f
            fun point(x: Float, y: Float) = Offset(x * sx, y * sy)
            val path = Path().apply {
                moveTo(point(2f, 38f).x, point(2f, 38f).y)
                lineTo(point(2f, 14f).x, point(2f, 14f).y)
                cubicTo(
                    point(2f, 7.37f).x, point(2f, 7.37f).y,
                    point(7.37f, 2f).x, point(7.37f, 2f).y,
                    point(14f, 2f).x, point(14f, 2f).y,
                )
                lineTo(point(38f, 2f).x, point(38f, 2f).y)
                moveTo(point(2f, 24f).x, point(2f, 24f).y)
                cubicTo(
                    point(8.63f, 24f).x, point(8.63f, 24f).y,
                    point(14f, 18.63f).x, point(14f, 18.63f).y,
                    point(14f, 12f).x, point(14f, 12f).y,
                )
                lineTo(point(14f, 2f).x, point(14f, 2f).y)
                moveTo(point(2f, 12f).x, point(2f, 12f).y)
                lineTo(point(12f, 12f).x, point(12f, 12f).y)
                lineTo(point(12f, 2f).x, point(12f, 2f).y)
            }
            drawPath(path, color = color, style = Stroke(width = 1.1.dp.toPx()))
            drawCircle(color, radius = 1.7.dp.toPx(), center = point(8f, 8f))
        }
    }
}

@Composable
internal fun DhikrSectionsNativePage(
    section: DhikrSection,
    items: List<DhikrItem>,
    progress: DailyProgress,
    settings: DuljahSettings,
    onIncrementDhikr: (String) -> Unit,
    onResetDhikr: (String) -> Unit,
    onScrollChromeVisibleChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = DuljahThemeTokens.colors
    val listState = rememberLazyListState()
    val chromeConnection = rememberNativeChromeConnection(
        canScrollForward = { listState.canScrollForward },
        onChromeVisibleChange = onScrollChromeVisibleChange,
    )
    val pagePalette = remember(colors.isDark) { DhikrPagePalette.forDarkMode(colors.isDark) }
    val view = LocalView.current
    val haptic = LocalHapticFeedback.current
    val visibleItems = remember(items) { items.toList() }
    val completedCount = visibleItems.count { item ->
        (progress.itemProgress[item.id] ?: 0) >= item.count.coerceAtLeast(1)
    }
    val overallFraction = if (visibleItems.isEmpty()) 0f else completedCount.toFloat() / visibleItems.size

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(pagePalette.outerGlow, pagePalette.outer),
                    ),
                ),
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxSize()
                    .padding(5.dp)
                    .shadow(14.dp, RoundedCornerShape(14.dp), ambientColor = Color.Black.copy(alpha = 0.22f))
                    .clip(RoundedCornerShape(14.dp))
                    .background(pagePalette.paperBrush)
                    .padding(3.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .border(3.dp, pagePalette.gold, RoundedCornerShape(11.dp))
                        .padding(4.dp)
                        .border(1.dp, pagePalette.goldDark, RoundedCornerShape(8.dp)),
                ) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .nestedScroll(chromeConnection)
                            .padding(horizontal = 10.dp),
                        contentPadding = PaddingValues(top = 15.dp, bottom = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        item(key = "dhikr_header") {
                            DhikrPageHeader(section, pagePalette, settings.fontScale)
                        }
                        if (section.id.hasOpeningClosingAyahs()) {
                            item(key = "opening_ayah") {
                                DhikrAyahPanel(
                                    label = "جملة استفتاحية",
                                    text = OPENING_WIRD_AYAH,
                                    fontScale = settings.fontScale,
                                    palette = pagePalette,
                                )
                            }
                        }
                        item(key = "overall_progress") {
                            DhikrOverallProgress(
                                completed = completedCount,
                                total = visibleItems.size,
                                fraction = overallFraction,
                                palette = pagePalette,
                            )
                        }
                        if (visibleItems.isEmpty()) {
                            item(key = "empty_state") {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(15.dp),
                                    color = pagePalette.card,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, pagePalette.gold),
                                ) {
                                    Text(
                                        text = "لا توجد أذكار في هذا القسم.",
                                        modifier = Modifier.padding(26.dp),
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 18.sp,
                                        color = pagePalette.muted,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                        } else {
                            itemsIndexed(visibleItems, key = { _, item -> item.id }) { index, item ->
                                val current = progress.itemProgress[item.id] ?: 0
                                DhikrNativeCard(
                                    item = item,
                                    index = index,
                                    countDone = current,
                                    settings = settings,
                                    palette = pagePalette,
                                    onTapCount = {
                                        val willComplete = current + 1 >= item.count.coerceAtLeast(1)
                                        performGentleHaptic(settings.haptics, view, haptic, strong = willComplete)
                                        onIncrementDhikr(item.id)
                                    },
                                    onResetCount = { onResetDhikr(item.id) },
                                )
                            }
                        }
                        if (section.id.hasOpeningClosingAyahs()) {
                            item(key = "closing_ayah") {
                                DhikrAyahPanel(
                                    label = "جملة ختامية",
                                    text = CLOSING_WIRD_AYAH,
                                    fontScale = settings.fontScale,
                                    palette = pagePalette,
                                )
                            }
                        }
                        item(key = "dhikr_footer") {
                            Text(
                                text = "✦ ۞ ✦",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 5.dp),
                                color = pagePalette.goldDark,
                                fontFamily = AmiriFontFamily,
                                fontSize = 15.sp,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                    MushafCornerOrnament(
                        color = pagePalette.goldDark,
                        mirrorHorizontal = false,
                        mirrorVertical = false,
                        modifier = Modifier.align(Alignment.TopStart).padding(3.dp),
                    )
                    MushafCornerOrnament(
                        color = pagePalette.goldDark,
                        mirrorHorizontal = true,
                        mirrorVertical = false,
                        modifier = Modifier.align(Alignment.TopEnd).padding(3.dp),
                    )
                    MushafCornerOrnament(
                        color = pagePalette.goldDark,
                        mirrorHorizontal = false,
                        mirrorVertical = true,
                        modifier = Modifier.align(Alignment.BottomStart).padding(3.dp),
                    )
                    MushafCornerOrnament(
                        color = pagePalette.goldDark,
                        mirrorHorizontal = true,
                        mirrorVertical = true,
                        modifier = Modifier.align(Alignment.BottomEnd).padding(3.dp),
                    )
                }
            }
        }
    }
}

private data class DhikrPagePalette(
    val outer: Color,
    val outerGlow: Color,
    val paperBrush: Brush,
    val ink: Color,
    val muted: Color,
    val gold: Color,
    val goldDark: Color,
    val goldLight: Color,
    val pill: Color,
    val done: Color,
    val card: Color,
    val cardSoft: Color,
    val cardBorder: Color,
    val cardShadow: Color,
) {
    companion object {
        fun forDarkMode(isDark: Boolean): DhikrPagePalette = if (isDark) {
            DhikrPagePalette(
                outer = Color(0xFF15120F),
                outerGlow = Color(0xFF30271D),
                paperBrush = Brush.verticalGradient(
                    listOf(Color(0xFF2C261E), Color(0xFF272119), Color(0xFF211C15)),
                ),
                ink = Color(0xFFF1E8D5),
                muted = Color(0xFFC8B38C),
                gold = Color(0xFFB99659),
                goldDark = Color(0xFFE1C17E),
                goldLight = Color(0x29B99659),
                pill = Color(0xFF3A3022),
                done = Color(0xFF276340),
                card = Color(0xD1352D21),
                cardSoft = Color(0xB8443827),
                cardBorder = Color(0xFFB99659),
                cardShadow = Color(0x2B000000),
            )
        } else {
            DhikrPagePalette(
                outer = PageOuter,
                outerGlow = Color(0xFF423020),
                paperBrush = Brush.verticalGradient(
                    listOf(PagePaperTop, PagePaperMid, PagePaperBottom),
                ),
                ink = PageInk,
                muted = PageInkMuted,
                gold = PageGold,
                goldDark = PageGoldDark,
                goldLight = PageGoldLight,
                pill = InlinePillBackground,
                done = InlinePillComplete,
                card = Color(0x99FFFCF4),
                cardSoft = Color(0x8CEDE0C4),
                cardBorder = Color(0xCCC8A96E),
                cardShadow = Color(0x1A67461B),
            )
        }
    }
}

@Composable
private fun DhikrPageHeader(
    section: DhikrSection,
    palette: DhikrPagePalette,
    fontScale: Float,
) {
    val shape = RoundedCornerShape(6.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    listOf(Color.Transparent, palette.goldLight, palette.goldLight, Color.Transparent),
                ),
            )
            .border(1.dp, palette.gold.copy(alpha = 0.75f), shape)
            .padding(horizontal = 8.dp, vertical = 9.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Spacer(Modifier.width(18.dp).height(1.dp).background(palette.gold))
            Text(
                text = "وِرد اليوم",
                color = palette.muted,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.width(18.dp).height(1.dp).background(palette.gold))
        }
        Text(
            text = section.title,
            fontFamily = ArefRuqaaFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 32.sp,
            lineHeight = 48.sp,
            color = palette.goldDark,
            textAlign = TextAlign.Center,
        )
        Text(
            text = section.subtitle,
            fontFamily = AmiriFontFamily,
            fontSize = 16.sp,
            lineHeight = 25.sp,
            color = palette.muted,
            textAlign = TextAlign.Center,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 9.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DhikrMetaPill(section.itemCountLabel, palette)
            Spacer(Modifier.width(7.dp))
            DhikrMetaPill("اقرأ بتأنٍّ واذكر الله", palette)
        }
    }
}

@Composable
private fun DhikrMetaPill(text: String, palette: DhikrPagePalette) {
    Surface(
        shape = CircleShape,
        color = palette.pill.copy(alpha = 0.82f),
        border = androidx.compose.foundation.BorderStroke(1.dp, palette.gold.copy(alpha = 0.78f)),
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            fontSize = 12.sp,
            lineHeight = 17.sp,
            fontWeight = FontWeight.Bold,
            color = palette.goldDark,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun DhikrAyahPanel(
    label: String,
    text: String,
    fontScale: Float,
    palette: DhikrPagePalette,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = palette.card,
        border = androidx.compose.foundation.BorderStroke(1.dp, palette.gold.copy(alpha = 0.68f)),
        shadowElevation = 3.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Text(
                text = label,
                color = palette.goldDark,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = DuljahDataRepository.formatText(text, showTashkeel = true),
                fontFamily = AmiriFontFamily,
                fontSize = (21f * fontScale).sp,
                lineHeight = (36f * fontScale).sp,
                color = palette.ink,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun DhikrOverallProgress(
    completed: Int,
    total: Int,
    fraction: Float,
    palette: DhikrPagePalette,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 440.dp)
            .padding(horizontal = 4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("إنجاز الورد", color = palette.muted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Text(
                "${toArabicIndic(completed)} / ${toArabicIndic(total)} أذكار",
                color = palette.muted,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
        LinearProgressIndicator(
            progress = { fraction.coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape),
            color = palette.gold,
            trackColor = palette.goldDark.copy(alpha = 0.14f),
        )
    }
}

@Composable
private fun DhikrNativeCard(
    item: DhikrItem,
    index: Int,
    countDone: Int,
    settings: DuljahSettings,
    palette: DhikrPagePalette,
    onTapCount: () -> Unit,
    onResetCount: () -> Unit,
) {
    val target = item.count.coerceAtLeast(1)
    val completed = countDone >= target
    val displayText = remember(item.text, settings.showTashkeel) {
        DuljahDataRepository.formatText(item.text, settings.showTashkeel)
    }
    val shape = RoundedCornerShape(18.dp)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(role = Role.Button, onClick = onTapCount),
        shape = shape,
        color = palette.card,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (completed) palette.done.copy(alpha = 0.66f) else palette.cardBorder.copy(alpha = 0.8f),
        ),
        shadowElevation = 4.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 15.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Text(
                    text = item.title.ifBlank { "الذكر ${toArabicIndic(index + 1)}" },
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                    fontFamily = AmiriFontFamily,
                    fontSize = 19.sp,
                    lineHeight = 29.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.goldDark,
                )
                Surface(
                    shape = CircleShape,
                    color = if (completed) palette.done else palette.pill,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (completed) palette.done else palette.gold,
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (completed) {
                            Icon(
                                imageVector = Icons.Outlined.CheckCircle,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(15.dp),
                            )
                        }
                        Text(
                            text = if (completed) "✓ ${toArabicIndic(countDone)}" else "${toArabicIndic(countDone)} / ${toArabicIndic(target)}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (completed) Color.White else palette.goldDark,
                        )
                    }
                }
            }
            Text(
                text = displayText,
                modifier = Modifier.fillMaxWidth(),
                fontFamily = AmiriFontFamily,
                fontSize = (22.72f * settings.fontScale).sp,
                lineHeight = (44.3f * settings.fontScale).sp,
                color = palette.ink,
                textAlign = TextAlign.Start,
            )
            if (item.virtue.isNotBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(9.dp))
                        .background(palette.cardSoft),
                ) {
                    Spacer(Modifier.width(2.dp).height(1.dp).background(palette.gold))
                    Text(
                        text = DuljahDataRepository.formatText(item.virtue, settings.showTashkeel),
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                        fontSize = 12.6.sp,
                        lineHeight = 20.sp,
                        color = palette.muted,
                    )
                }
            }
            if (target > 1) {
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("تقدم الذكر", color = palette.muted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            "${toArabicIndic(countDone)} / ${toArabicIndic(target)}",
                            color = palette.muted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (countDone.toFloat() / target).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),
                        color = if (completed) palette.done else palette.gold,
                        trackColor = palette.goldDark.copy(alpha = 0.14f),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Button(
                            onClick = onTapCount,
                            modifier = Modifier.weight(1f).heightIn(min = 43.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (completed) palette.done.copy(alpha = 0.14f) else palette.goldDark,
                                contentColor = if (completed) palette.done else Color.White,
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        ) {
                            Text(
                                text = if (completed) "اكتمل العدد (${toArabicIndic(countDone)}) · إضافة +" else "عدّاد الذكر · المتبقي ${toArabicIndic((target - countDone).coerceAtLeast(0))}",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                            )
                        }
                        if (countDone > 0) {
                            IconButton(
                                onClick = onResetCount,
                                modifier = Modifier
                                    .size(43.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(palette.cardSoft)
                                    .border(1.dp, palette.cardBorder.copy(alpha = 0.55f), RoundedCornerShape(12.dp)),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Refresh,
                                    contentDescription = "تصفير عداد ${item.title}",
                                    tint = palette.muted,
                                )
                            }
                        }
                    }
                }
            } else {
                Text(
                    text = "اضغط على الذكر لإتمامه",
                    modifier = Modifier.fillMaxWidth(),
                    color = palette.muted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun rememberNativeChromeConnection(
    canScrollForward: () -> Boolean,
    onChromeVisibleChange: (Boolean) -> Unit,
): NestedScrollConnection {
    val callback by rememberUpdatedState(onChromeVisibleChange)
    val canScroll by rememberUpdatedState(canScrollForward)
    var accumulatedDelta by remember { mutableFloatStateOf(0f) }
    return remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source != NestedScrollSource.UserInput) return Offset.Zero
                val dy = available.y
                if (dy == 0f) return Offset.Zero
                if ((dy < 0f && accumulatedDelta > 0f) || (dy > 0f && accumulatedDelta < 0f)) {
                    accumulatedDelta = 0f
                }
                accumulatedDelta += dy
                if (accumulatedDelta < -36f && canScroll()) {
                    callback(false)
                    accumulatedDelta = 0f
                } else if (accumulatedDelta > 32f) {
                    callback(true)
                    accumulatedDelta = 0f
                }
                return Offset.Zero
            }
        }
    }
}

private fun toArabicIndic(number: Int): String {
    val digits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
    return number.toString().map { char ->
        if (char in '0'..'9') digits[char - '0'] else char
    }.joinToString("")
}
