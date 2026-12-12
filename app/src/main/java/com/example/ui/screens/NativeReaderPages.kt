package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.runtime.derivedStateOf
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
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
        paragraphLineHeightMultiplier = 2.2f,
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
        paragraphLineHeightMultiplier = 2.25f,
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
    paragraphLineHeightMultiplier: Float,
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
        canScrollBackward = { scrollState.canScrollBackward },
        onChromeVisibleChange = onScrollChromeVisibleChange,
    )
    val paperBrush = Brush.verticalGradient(
        colorStops = arrayOf(
            0f to PagePaperTop,
            0.5f to PagePaperMid,
            1f to PagePaperBottom,
        ),
    )

    Box(modifier = modifier.fillMaxSize()) {
        PageOuterTexture(
            background = PageOuter,
            glow = Color(0xFFC8A96E),
            modifier = Modifier.matchParentSize(),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(chromeConnection)
                .verticalScroll(scrollState)
                .padding(4.dp),
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val isWide = maxWidth >= 600.dp
                val paperShape = RoundedCornerShape(14.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.99f)
                        .shadow(20.dp, paperShape, ambientColor = Color(0x7320140A))
                        .clip(paperShape)
                        .background(paperBrush)
                        .drawVintagePaperEdge(PagePaperEdge)
                        .padding(3.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .mushafFrame(PageGold, PageGoldDark, 11.dp)
                            .padding(3.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, PageGold, RoundedCornerShape(7.dp)),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        horizontal = if (isWide) 24.dp else 12.dp,
                                        vertical = if (isWide) 32.dp else 20.dp,
                                    ),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                NativePageHeader(title = title, isSecondary = false, isWide = isWide)
                                Spacer(Modifier.height(24.dp))
                                paragraphs.forEachIndexed { index, paragraph ->
                                    if (secondaryTitle != null && index == paragraphBreakBefore) {
                                        NativeTextPageDivider()
                                        NativePageHeader(title = secondaryTitle, isSecondary = true, isWide = isWide)
                                        Spacer(Modifier.height(24.dp))
                                    }
                                    NativeOrnateParagraph(
                                        text = paragraph,
                                        fontFamily = fontFamily,
                                        fontScale = fontScale,
                                        lineHeightMultiplier = paragraphLineHeightMultiplier,
                                        inlineCounterValue = inlineCounterValue,
                                        onInlineCounterTap = onInlineCounterTap,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = if (index == 0 || index == paragraphBreakBefore) 0.dp else 12.dp),
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 32.dp)
                                        .drawBehind {
                                            drawLine(
                                                color = PageGold.copy(alpha = 0.40f),
                                                start = Offset(0f, 0f),
                                                end = Offset(size.width, 0f),
                                                strokeWidth = 1.dp.toPx(),
                                            )
                                        }
                                        .padding(top = 12.dp),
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
                }
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}

@Composable
private fun NativePageHeader(title: String, isSecondary: Boolean, isWide: Boolean) {
    val titleSize = when {
        isSecondary && isWide -> 30.sp
        isSecondary -> 24.sp
        isWide -> 36.sp
        else -> 30.sp
    }
    val titleLineHeight = when {
        isSecondary && isWide -> 36.sp
        isSecondary -> 32.sp
        isWide -> 40.sp
        else -> 36.sp
    }
    val shape = RoundedCornerShape(6.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(Color.Transparent, PageGoldLight, PageGoldLight, Color.Transparent),
                ),
            )
            .drawBehind {
                val stroke = 1.5.dp.toPx()
                drawLine(PageGold, Offset(0f, stroke / 2f), Offset(size.width, stroke / 2f), strokeWidth = stroke)
                drawLine(PageGold, Offset(0f, size.height - stroke / 2f), Offset(size.width, size.height - stroke / 2f), strokeWidth = stroke)
            }
            .padding(horizontal = 16.dp, vertical = if (isSecondary) 10.dp else 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = title,
            fontFamily = ArefRuqaaFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = titleSize,
            lineHeight = titleLineHeight,
            color = PageGoldDark,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun NativeOrnateParagraph(
    text: String,
    fontFamily: FontFamily,
    fontScale: Float,
    lineHeightMultiplier: Float,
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
                    width = 2.7.em,
                    height = 1.1.em,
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
                            fontSize = (15.4f * fontScale).sp,
                            lineHeight = (23f * fontScale).sp,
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
            lineHeight = (24.8f * lineHeightMultiplier * fontScale).sp,
            color = PageInk,
            textDirection = TextDirection.Rtl,
            textAlign = TextAlign.Justify,
        ),
    )
}

@Composable
private fun NativeTextPageDivider() {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
    ) {
        val ruleWidth = maxWidth * 0.35f
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Spacer(Modifier.width(ruleWidth).height(1.dp).background(PageGold))
            Text(
                text = "۩",
                modifier = Modifier.padding(horizontal = 12.dp),
                color = PageGoldDark,
                fontFamily = AmiriFontFamily,
                fontSize = 20.sp,
            )
            Spacer(Modifier.width(ruleWidth).height(1.dp).background(PageGold))
        }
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
private fun DhikrSectionsNativePageLegacy(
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
        canScrollBackward = { listState.canScrollBackward },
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
        BoxWithConstraints(modifier = modifier.fillMaxSize()) {
            val isWide = maxWidth >= 600.dp
            PageOuterTexture(
                background = pagePalette.outer,
                glow = pagePalette.gold,
                modifier = Modifier.matchParentSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(if (isWide) 8.dp else 5.dp)
                    .shadow(
                        20.dp,
                        RoundedCornerShape(14.dp),
                        ambientColor = if (colors.isDark) Color.Black.copy(alpha = 0.48f) else Color(0x7320140A),
                    )
                    .clip(RoundedCornerShape(14.dp))
                    .background(pagePalette.paperBrush)
                    .drawVintagePaperEdge(if (colors.isDark) Color(0xFF51422E) else PagePaperEdge)
                    .padding(3.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .mushafFrame(pagePalette.gold, pagePalette.goldDark, 11.dp)
                        .padding(3.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .border(1.dp, pagePalette.gold, RoundedCornerShape(7.dp)),
                    ) {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier
                                .fillMaxSize()
                                .nestedScroll(chromeConnection),
                            contentPadding = PaddingValues(
                                start = if (isWide) 26.dp else 12.dp,
                                top = if (isWide) 30.dp else 20.dp,
                                end = if (isWide) 26.dp else 12.dp,
                                bottom = if (isWide) 24.dp else 18.dp,
                            ),
                            verticalArrangement = Arrangement.spacedBy(0.dp),
                        ) {
                            item(key = "dhikr_header") {
                                DhikrPageHeader(
                                    section = section,
                                    palette = pagePalette,
                                    isWide = isWide,
                                    modifier = Modifier.padding(top = 5.dp, bottom = 18.dp),
                                )
                            }
                            if (section.id.hasOpeningClosingAyahs()) {
                                item(key = "opening_ayah") {
                                    DhikrAyahPanel(
                                        label = "جملة استفتاحية",
                                        text = OPENING_WIRD_AYAH,
                                        fontScale = settings.fontScale,
                                        showTashkeel = settings.showTashkeel,
                                        palette = pagePalette,
                                        modifier = Modifier.padding(bottom = 14.dp),
                                    )
                                }
                            }
                            item(key = "overall_progress") {
                                DhikrOverallProgress(
                                    completed = completedCount,
                                    total = visibleItems.size,
                                    fraction = overallFraction,
                                    palette = pagePalette,
                                    modifier = Modifier.padding(bottom = 17.dp),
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
                                        isWide = isWide,
                                        modifier = Modifier.padding(bottom = if (index < visibleItems.lastIndex) {
                                            if (isWide) 15.dp else 12.dp
                                        } else 0.dp),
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
                                        showTashkeel = settings.showTashkeel,
                                        palette = pagePalette,
                                    )
                                }
                            }
                            item(key = "dhikr_footer") {
                                Text(
                                    text = "✦ ۞ ✦",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 21.dp)
                                        .drawBehind {
                                            drawLine(
                                                color = pagePalette.gold.copy(alpha = 0.55f),
                                                start = Offset(0f, 0f),
                                                end = Offset(size.width, 0f),
                                                strokeWidth = 1.dp.toPx(),
                                            )
                                        }
                                        .padding(top = 12.dp),
                                    color = pagePalette.goldDark,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 15.sp,
                                    textAlign = TextAlign.Center,
                                )
                            }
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
    val isDark: Boolean,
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
                isDark = true,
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
                isDark = false,
            )
        }
    }
}

@Composable
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
private fun DhikrPageHeader(
    section: DhikrSection,
    palette: DhikrPagePalette,
    isWide: Boolean,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(6.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    listOf(Color.Transparent, palette.goldLight, palette.goldLight, Color.Transparent),
                ),
            )
            .drawBehind {
                val stroke = 1.5.dp.toPx()
                drawLine(palette.gold, Offset(0f, stroke / 2f), Offset(size.width, stroke / 2f), strokeWidth = stroke)
                drawLine(palette.gold, Offset(0f, size.height - stroke / 2f), Offset(size.width, size.height - stroke / 2f), strokeWidth = stroke)
            }
            .padding(horizontal = 12.dp, vertical = 12.dp),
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
        Spacer(Modifier.height(2.dp))
        Text(
            text = section.title,
            fontFamily = ArefRuqaaFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = if (isWide) 37.6.sp else 32.sp,
            lineHeight = if (isWide) 56.4.sp else 48.sp,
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
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(7.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            DhikrMetaPill(section.itemCountLabel, palette)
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
            modifier = Modifier.heightIn(min = 27.dp).padding(horizontal = 11.dp, vertical = 3.dp),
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
    showTashkeel: Boolean,
    palette: DhikrPagePalette,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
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
                text = DuljahDataRepository.formatText(text, showTashkeel = showTashkeel),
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
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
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
            Canvas(modifier = Modifier.fillMaxWidth().height(5.dp)) {
                val corner = CornerRadius(size.height / 2f)
                drawRoundRect(
                    color = palette.goldDark.copy(alpha = 0.14f),
                    cornerRadius = corner,
                )
                val fillWidth = size.width * fraction.coerceIn(0f, 1f)
                if (fillWidth > 0f) {
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color(0xFF9A6B2D), Color(0xFFC8A96E)),
                            endX = fillWidth,
                        ),
                        size = Size(fillWidth, size.height),
                        cornerRadius = corner,
                    )
                }
            }
        }
    }
}

@Composable
private fun DhikrNativeCard(
    item: DhikrItem,
    index: Int,
    countDone: Int,
    settings: DuljahSettings,
    palette: DhikrPagePalette,
    isWide: Boolean,
    modifier: Modifier = Modifier,
    onTapCount: () -> Unit,
    onResetCount: () -> Unit,
) {
    val target = item.count.coerceAtLeast(1)
    val completed = countDone >= target
    val displayText = remember(item.text, settings.showTashkeel) {
        DuljahDataRepository.formatText(item.text, settings.showTashkeel)
    }
    val shape = RoundedCornerShape(if (isWide) 20.dp else 18.dp)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(role = Role.Button, onClick = onTapCount),
        shape = shape,
        color = Color.Transparent,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (completed) palette.done.copy(alpha = 0.66f) else palette.cardBorder.copy(alpha = 0.8f),
        ),
        shadowElevation = 4.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(palette.card, Color.White.copy(alpha = 0.20f)),
                    ),
                    shape,
                )
                .border(1.dp, Color.White.copy(alpha = 0.20f), shape)
                .padding(
                    start = if (isWide) 20.dp else 15.dp,
                    top = if (isWide) 19.dp else 15.dp,
                    end = if (isWide) 20.dp else 15.dp,
                    bottom = if (isWide) 17.dp else 14.dp,
                ),
            verticalArrangement = Arrangement.spacedBy(0.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Text(
                    text = item.title.ifBlank { "الذكر ${toArabicIndic(index + 1)}" },
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                    fontFamily = AmiriFontFamily,
                    fontSize = 19.sp,
                    lineHeight = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.goldDark,
                )
                Surface(
                    modifier = Modifier.widthIn(min = 64.dp).heightIn(min = 31.dp),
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
                lineHeight = (22.72f * (if (isWide) 2.05f else 1.95f) * settings.fontScale).sp,
                color = palette.ink,
                textAlign = TextAlign.Right,
            )
            if (item.virtue.isNotBlank()) {
                Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
                    .clip(RoundedCornerShape(9.dp))
                        .background(palette.cardSoft)
                        .drawBehind {
                            val accentWidth = 2.dp.toPx()
                            drawRect(
                                color = palette.gold,
                                topLeft = Offset(size.width - accentWidth, 0f),
                                size = Size(accentWidth, size.height),
                            )
                        },
                ) {
                    Text(
                        text = DuljahDataRepository.formatText(item.virtue, settings.showTashkeel),
                        modifier = Modifier.padding(start = 13.dp, top = 8.dp, end = 11.dp, bottom = 8.dp),
                        fontSize = 12.6.sp,
                        lineHeight = 20.sp,
                        color = palette.muted,
                    )
                }
            }
            if (target > 1) {
                Column(
                    modifier = Modifier.padding(top = 13.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp),
                ) {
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
                    Canvas(modifier = Modifier.fillMaxWidth().height(4.dp)) {
                        val corner = CornerRadius(size.height / 2f)
                        drawRoundRect(color = palette.goldDark.copy(alpha = 0.14f), cornerRadius = corner)
                        val fillWidth = size.width * (countDone.toFloat() / target).coerceIn(0f, 1f)
                        if (fillWidth > 0f) {
                            drawRoundRect(
                                brush = if (completed) {
                                    Brush.horizontalGradient(listOf(palette.done, palette.done), endX = fillWidth)
                                } else {
                                    Brush.horizontalGradient(listOf(Color(0xFF9A6B2D), Color(0xFFC8A96E)), endX = fillWidth)
                                },
                                size = Size(fillWidth, size.height),
                                cornerRadius = corner,
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 43.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.linearGradient(
                                        colors = when {
                                            completed -> listOf(palette.done.copy(alpha = 0.12f), palette.done.copy(alpha = 0.12f))
                                            palette.isDark -> listOf(Color(0xFFE1C17E), Color(0xFFC29A53))
                                            else -> listOf(Color(0xFF9B6A2A), Color(0xFF805117))
                                        },
                                    ),
                                )
                                .border(
                                    1.dp,
                                    if (completed) palette.done.copy(alpha = 0.55f) else palette.goldDark,
                                    RoundedCornerShape(12.dp),
                                )
                                .clickable(role = Role.Button, onClick = onTapCount)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = if (completed) "اكتمل العدد (${toArabicIndic(countDone)}) · إضافة +" else "عدّاد الذكر · المتبقي ${toArabicIndic((target - countDone).coerceAtLeast(0))}",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                color = when {
                                    completed -> palette.done
                                    palette.isDark -> Color(0xFF21190F)
                                    else -> Color.White
                                },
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
                    modifier = Modifier.fillMaxWidth().padding(top = 9.dp),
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
    canScrollBackward: () -> Boolean,
    onChromeVisibleChange: (Boolean) -> Unit,
): NestedScrollConnection {
    val callback by rememberUpdatedState(onChromeVisibleChange)
    val canScroll by rememberUpdatedState(canScrollForward)
    val canScrollBack by rememberUpdatedState(canScrollBackward)
    val density = LocalDensity.current
    val hideThreshold = with(density) { 44.dp.toPx() }
    val showThreshold = with(density) { 36.dp.toPx() }
    var accumulatedDelta by remember { mutableFloatStateOf(0f) }
    return remember(hideThreshold, showThreshold) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source != NestedScrollSource.UserInput) return Offset.Zero
                val dy = available.y
                if (dy == 0f) return Offset.Zero
                if (dy > 0f && !canScrollBack()) {
                    accumulatedDelta = 0f
                    callback(true)
                    return Offset.Zero
                }
                if ((dy < 0f && accumulatedDelta > 0f) || (dy > 0f && accumulatedDelta < 0f)) {
                    accumulatedDelta = 0f
                }
                accumulatedDelta += dy
                if (accumulatedDelta < -hideThreshold && canScroll()) {
                    callback(false)
                    accumulatedDelta = 0f
                } else if (accumulatedDelta > showThreshold) {
                    callback(true)
                    accumulatedDelta = 0f
                }
                return Offset.Zero
            }
        }
    }
}

@Composable
private fun PageOuterTexture(
    background: Color,
    glow: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        drawRect(background)
        drawRect(
            brush = Brush.radialGradient(
                colorStops = arrayOf(
                    0f to glow.copy(alpha = 0.12f),
                    1f to Color.Transparent,
                ),
                center = Offset(size.width / 2f, 0f),
                radius = maxOf(size.width, size.height) * 0.95f,
            ),
        )
        val spacing = 8.dp.toPx()
        val stroke = 2.dp.toPx()
        var startX = -size.height
        while (startX < size.width) {
            drawLine(
                color = Color.Black.copy(alpha = 0.04f),
                start = Offset(startX, 0f),
                end = Offset(startX + size.height, size.height),
                strokeWidth = stroke,
            )
            startX += spacing
        }
    }
}

private fun Modifier.drawVintagePaperEdge(edge: Color): Modifier = drawBehind {
    val radius = maxOf(size.width, size.height) * 0.72f
    drawRect(
        brush = Brush.radialGradient(
            colorStops = arrayOf(
                0f to Color.Transparent,
                0.58f to Color.Transparent,
                1f to edge,
            ),
            center = Offset(size.width / 2f, size.height / 2f),
            radius = radius,
        ),
    )
    val speckleRadius = 0.45.dp.toPx()
    repeat(220) { index ->
        val x = ((index * 73 + 19) % 997) / 997f * size.width
        val y = ((index * 179 + 67) % 991) / 991f * size.height
        drawCircle(
            color = Color.Black.copy(alpha = 0.035f),
            radius = speckleRadius,
            center = Offset(x, y),
        )
    }
}

private fun Modifier.mushafFrame(
    primary: Color,
    secondary: Color,
    radius: androidx.compose.ui.unit.Dp,
): Modifier = drawBehind {
    val stroke = 1.dp.toPx()
    fun drawInsetStroke(inset: Float, color: Color, cornerRadius: Float) {
        val halfStroke = stroke / 2f
        drawRoundRect(
            color = color,
            topLeft = Offset(inset + halfStroke, inset + halfStroke),
            size = Size(
                (size.width - (2f * inset) - stroke).coerceAtLeast(0f),
                (size.height - (2f * inset) - stroke).coerceAtLeast(0f),
            ),
            cornerRadius = CornerRadius((cornerRadius - inset).coerceAtLeast(0f)),
            style = Stroke(width = stroke),
        )
    }
    drawInsetStroke(0f, primary, radius.toPx())
    drawInsetStroke(2.dp.toPx(), primary, radius.toPx())
    drawInsetStroke(7.dp.toPx(), secondary, radius.toPx())
}

private fun toArabicIndic(number: Int): String {
    val digits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
    return number.toString().map { char ->
        if (char in '0'..'9') digits[char - '0'] else char
    }.joinToString("")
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
        canScrollBackward = { listState.canScrollBackward },
        onChromeVisibleChange = onScrollChromeVisibleChange,
    )
    val palette = remember(colors.isDark) { DhikrPagePalette.forDarkMode(colors.isDark) }
    val view = LocalView.current
    val haptic = LocalHapticFeedback.current
    val visibleItems = remember(items) { items.toList() }
    val currentIndex by remember(listState, visibleItems.size) {
        derivedStateOf {
            if (visibleItems.isEmpty()) 0
            else listState.firstVisibleItemIndex.coerceIn(0, visibleItems.lastIndex)
        }
    }
    var openingAyahExpanded by remember(section.id) { mutableStateOf(false) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        BoxWithConstraints(
            modifier = modifier
                .fillMaxSize()
                .background(if (colors.isDark) Color(0xFF171511) else Color(0xFFF8F6F1)),
        ) {
            val isWide = maxWidth >= 600.dp
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = if (isWide) 34.dp else 16.dp),
            ) {
                DhikrFocusHeader(
                    section = section,
                    palette = palette,
                    isWide = isWide,
                    modifier = Modifier.padding(top = if (isWide) 30.dp else 23.dp),
                )
                DhikrFocusPositionProgress(
                    currentIndex = currentIndex,
                    total = visibleItems.size,
                    palette = palette,
                    modifier = Modifier.padding(top = if (isWide) 38.dp else 30.dp, bottom = 11.dp),
                )
                if (section.id.hasOpeningClosingAyahs()) {
                    Text(
                        text = if (openingAyahExpanded) "إخفاء الجملة الاستفتاحية" else "عرض الجملة الاستفتاحية",
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(role = Role.Button) { openingAyahExpanded = !openingAyahExpanded }
                            .padding(vertical = 7.dp),
                        color = palette.muted,
                        fontFamily = AmiriFontFamily,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                    )
                    if (openingAyahExpanded) {
                        DhikrAyahPanel(
                            label = "جملة استفتاحية",
                            text = OPENING_WIRD_AYAH,
                            fontScale = settings.fontScale,
                            showTashkeel = settings.showTashkeel,
                            palette = palette,
                            modifier = Modifier.padding(bottom = 8.dp),
                        )
                    }
                }
                if (visibleItems.isEmpty()) {
                    Box(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "لا توجد أذكار في هذا القسم.",
                            color = palette.muted,
                            fontFamily = AmiriFontFamily,
                            fontSize = 18.sp,
                            textAlign = TextAlign.Center,
                        )
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .nestedScroll(chromeConnection),
                        contentPadding = PaddingValues(bottom = if (isWide) 28.dp else 20.dp),
                    ) {
                        itemsIndexed(visibleItems, key = { _, item -> item.id }) { index, item ->
                            val countDone = progress.itemProgress[item.id] ?: 0
                            Box(
                                modifier = Modifier
                                    .heightIn(min = 480.dp)
                                    .fillMaxWidth(),
                            ) {
                                DhikrFocusCounterCard(
                                    item = item,
                                    countDone = countDone,
                                    settings = settings,
                                    palette = palette,
                                    isWide = isWide,
                                    modifier = Modifier.fillMaxWidth(),
                                    onTapCount = {
                                        val willComplete = countDone + 1 >= item.count.coerceAtLeast(1)
                                        performGentleHaptic(settings.haptics, view, haptic, strong = willComplete)
                                        onIncrementDhikr(item.id)
                                    },
                                    onResetCount = { onResetDhikr(item.id) },
                                )
                            }
                        }
                        if (section.id.hasOpeningClosingAyahs()) {
                            item(key = "closing_ayah") {
                                Box(
                                    modifier = Modifier
                                        .fillParentMaxHeight()
                                        .fillMaxWidth()
                                        .padding(vertical = 18.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    DhikrAyahPanel(
                                        label = "جملة ختامية",
                                        text = CLOSING_WIRD_AYAH,
                                        fontScale = settings.fontScale,
                                        showTashkeel = settings.showTashkeel,
                                        palette = palette,
                                        modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DhikrFocusHeader(
    section: DhikrSection,
    palette: DhikrPagePalette,
    isWide: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(1.dp),
    ) {
        Text(
            text = section.title,
            fontFamily = ArefRuqaaFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = if (isWide) 34.sp else 29.sp,
            lineHeight = if (isWide) 44.sp else 38.sp,
            color = if (palette.isDark) Color(0xFFD1D2A9) else Color(0xFF777C59),
            textAlign = TextAlign.Center,
        )
        Text(
            text = section.subtitle,
            fontFamily = AmiriFontFamily,
            fontSize = if (isWide) 18.sp else 16.sp,
            lineHeight = 24.sp,
            color = if (palette.isDark) Color(0xFFBBB7AC) else Color(0xFF918D84),
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun DhikrFocusPositionProgress(
    currentIndex: Int,
    total: Int,
    palette: DhikrPagePalette,
    modifier: Modifier = Modifier,
) {
    if (total <= 0) return
    val position = (currentIndex + 1).coerceIn(1, total)
    val fraction = position.toFloat() / total.toFloat()
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(
            modifier = modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "الذكر $position من $total",
                modifier = Modifier.widthIn(min = 98.dp),
                color = if (palette.isDark) Color(0xFFC8C1B5) else Color(0xFF969188),
                fontFamily = AmiriFontFamily,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Start,
            )
            Spacer(Modifier.width(12.dp))
            Canvas(modifier = Modifier.weight(1f).height(5.dp)) {
                val corner = CornerRadius(size.height / 2f)
                drawRoundRect(
                    color = if (palette.isDark) Color(0xFF4B443A) else Color(0xFFE9E5DC),
                    cornerRadius = corner,
                )
                val fillWidth = size.width * fraction
                drawRoundRect(
                    color = if (palette.isDark) Color(0xFFC5A36F) else Color(0xFF947047),
                    topLeft = Offset(size.width - fillWidth, 0f),
                    size = Size(fillWidth, size.height),
                    cornerRadius = corner,
                )
            }
        }
    }
}

internal fun dhikrCounterProgress(countDone: Int, target: Int): Float {
    if (target <= 0) return 0f
    return (countDone.toFloat() / target.toFloat()).coerceIn(0f, 1f)
}

@Composable
private fun DhikrFocusCounterCard(
    item: DhikrItem,
    countDone: Int,
    settings: DuljahSettings,
    palette: DhikrPagePalette,
    isWide: Boolean,
    modifier: Modifier = Modifier,
    onTapCount: () -> Unit,
    onResetCount: () -> Unit,
) {
    val target = item.count.coerceAtLeast(1)
    val remaining = (target - countDone).coerceAtLeast(0)
    val completionFraction by animateFloatAsState(
        targetValue = dhikrCounterProgress(countDone, target),
        animationSpec = tween(durationMillis = 280),
        label = "dhikr_counter_progress",
    )
    val displayText = remember(item.text, settings.showTashkeel) {
        DuljahDataRepository.formatText(item.text, settings.showTashkeel)
    }
    var virtueExpanded by remember(item.id) { mutableStateOf(false) }
    val circleSize = if (isWide) 220.dp else 190.dp
    val circleTrack = if (palette.isDark) Color(0xFF4B443A) else Color(0xFFE9E5DC)
    val circleProgress = if (countDone >= target) palette.done else palette.goldDark

    Column(
        modifier = modifier.padding(horizontal = if (isWide) 22.dp else 8.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = item.title.ifBlank { "الذكر ${toArabicIndic(item.id.filter { ch -> ch.isDigit() }.toIntOrNull() ?: 1)}" },
            modifier = Modifier.fillMaxWidth(),
            fontFamily = AmiriFontFamily,
            fontSize = 20.sp,
            lineHeight = 30.sp,
            fontWeight = FontWeight.Bold,
            color = if (palette.isDark) Color(0xFFD6D9C0) else Color(0xFF344036),
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(if (isWide) 18.dp else 13.dp))
        Text(
            text = displayText,
            modifier = Modifier.fillMaxWidth(),
            fontFamily = AmiriFontFamily,
            fontSize = (30f * settings.fontScale).sp,
            lineHeight = (48f * settings.fontScale).sp,
            color = palette.ink,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(if (isWide) 42.dp else 34.dp))
        Box(
            modifier = Modifier.size(circleSize).testTag("dhikr_counter_${item.id}"),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 5.dp.toPx()
                val diameter = size.minDimension - strokeWidth
                val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
                val arcSize = Size(diameter, diameter)
                drawArc(
                    color = circleTrack,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth),
                )
                if (completionFraction > 0f) {
                    drawArc(
                        color = circleProgress,
                        startAngle = -90f,
                        sweepAngle = 360f * completionFraction,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth),
                    )
                }
            }
            Surface(
                modifier = Modifier
                    .size(circleSize - 14.dp)
                    .clip(CircleShape)
                    .clickable(
                        enabled = remaining > 0,
                        role = Role.Button,
                        onClick = onTapCount,
                    )
                    .semantics(mergeDescendants = true) {
                        contentDescription = "عداد ${item.title}"
                        stateDescription = "أُنجز ${toArabicIndic(countDone)} من ${toArabicIndic(target)}"
                    },
                shape = CircleShape,
                color = if (palette.isDark) Color(0xFF2A261F) else Color(0xFFFFFEFC),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (palette.isDark) Color(0xFF514A3E) else Color(0xFFE8E3DA),
                ),
                shadowElevation = 5.dp,
                tonalElevation = 0.dp,
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = toArabicIndic(remaining),
                        color = if (palette.isDark) Color(0xFFD2B277) else Color(0xFF8F6A3D),
                        fontSize = if (isWide) 68.sp else 60.sp,
                        lineHeight = if (isWide) 74.sp else 66.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = if (remaining == 0) "اكتمل الذكر" else "اضغط للذكر",
                        color = if (palette.isDark) Color(0xFFC6BDAE) else Color(0xFF99948A),
                        fontFamily = AmiriFontFamily,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                    )
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        shape = CircleShape,
                        color = if (palette.isDark) Color(0xFF3A3328) else Color(0xFFF2EEE7),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (palette.isDark) Color(0xFF62543C) else Color(0xFFE9E2D6),
                        ),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Fingerprint,
                                contentDescription = null,
                                tint = if (palette.isDark) Color(0xFFD1B77F) else Color(0xFF9A7A4C),
                                modifier = Modifier.size(17.dp),
                            )
                            Text(
                                text = "على مهل",
                                color = if (palette.isDark) Color(0xFFD1C8B6) else Color(0xFF8D887F),
                                fontFamily = AmiriFontFamily,
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = "كل نقرة خطوة... لا تستعجل",
            color = if (palette.isDark) Color(0xFFB7B0A3) else Color(0xFF9A958B),
            fontFamily = AmiriFontFamily,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
        )
        if (countDone > 0) {
            Row(
                modifier = Modifier
                    .padding(top = 5.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onResetCount)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = null,
                    tint = palette.muted,
                    modifier = Modifier.size(15.dp),
                )
                Text(
                    text = "تصفير العداد",
                    color = palette.muted,
                    fontFamily = AmiriFontFamily,
                    fontSize = 12.sp,
                )
            }
        }
        if (item.virtue.isNotBlank()) {
            Text(
                text = if (virtueExpanded) "إخفاء فضيلة الذكر" else "فضيلة الذكر",
                modifier = Modifier
                    .padding(top = 5.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(role = Role.Button) { virtueExpanded = !virtueExpanded }
                    .padding(horizontal = 9.dp, vertical = 4.dp),
                color = palette.muted,
                fontFamily = AmiriFontFamily,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
            )
            if (virtueExpanded) {
                Text(
                    text = DuljahDataRepository.formatText(item.virtue, settings.showTashkeel),
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp, start = 10.dp, end = 10.dp),
                    color = palette.muted,
                    fontFamily = AmiriFontFamily,
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
