package com.example.sir.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DuljahDataRepository
import com.example.sir.model.SirInteractiveBlock
import com.example.sir.model.SirPoemBayt
import com.example.ui.theme.AmiriFontFamily

@Immutable
internal data class SirMushafPalette(
    val isDark: Boolean,
    val bgOuter: Color,
    val paperTop: Color,
    val paperMid: Color,
    val paperBot: Color,
    val paperEdge: Color,
    val inkPrimary: Color,
    val inkMuted: Color,
    val goldPrimary: Color,
    val goldDark: Color,
    val goldLight: Color,
    val rubricRed: Color,
    val inlinePillBg: Color,
    val inlinePillBorder: Color,
    val inlinePillDone: Color,
    val tocBtnBg: Color,
    val introNoteBg: Color,
    val footnoteRefBg: Color,
)

internal fun sirMushafPalette(isDark: Boolean): SirMushafPalette = if (isDark) {
    SirMushafPalette(
        isDark = true,
        bgOuter = Color(0xFF0F0C0A),
        paperTop = Color(0xFF1D1813),
        paperMid = Color(0xFF1A1511),
        paperBot = Color(0xFF15110E),
        paperEdge = Color(0xFF272019),
        inkPrimary = Color(0xFFEFE4CE),
        inkMuted = Color(0xFFB8A68B),
        goldPrimary = Color(0xFFD4A853),
        goldDark = Color(0xFFD4A853),
        goldLight = Color(0x24D4A853),
        rubricRed = Color(0xFFE07A6B),
        inlinePillBg = Color(0x29D4A853),
        inlinePillBorder = Color(0xFFD4A853),
        inlinePillDone = Color(0xFF40916C),
        tocBtnBg = Color(0xD9221C16),
        introNoteBg = Color(0x1FC8A96E),
        footnoteRefBg = Color(0x38C8A96E),
    )
} else {
    SirMushafPalette(
        isDark = false,
        bgOuter = Color(0xFF2A1E17),
        paperTop = Color(0xFFF8F1E1),
        paperMid = Color(0xFFF6EEDB),
        paperBot = Color(0xFFEFE3C6),
        paperEdge = Color(0xFFE5D4B3),
        inkPrimary = Color(0xFF23180D),
        inkMuted = Color(0xFF5C462C),
        goldPrimary = Color(0xFFC8A96E),
        goldDark = Color(0xFF8C5A19),
        goldLight = Color(0x29C8A96E),
        rubricRed = Color(0xFF8B261D),
        inlinePillBg = Color(0x1C8C5A19),
        inlinePillBorder = Color(0xFF8C5A19),
        inlinePillDone = Color(0xFF2E6F40),
        tocBtnBg = Color(0xA6FFFCF5),
        introNoteBg = Color(0x1FC8A96E),
        footnoteRefBg = Color(0x38C8A96E),
    )
}

@Composable
internal fun SirMushafPageFrame(
    palette: SirMushafPalette,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .background(palette.bgOuter)
            .drawBehind {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0x1FC8A96E),
                            Color.Transparent,
                        ),
                        center = Offset(size.width * 0.5f, 0f),
                        radius = size.maxDimension * 0.7f,
                    ),
                )
            }
            .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
            .padding(start = 4.dp, end = 4.dp, bottom = 4.dp),
    ) {
        // .mushaf-page
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(12.dp))
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(palette.paperTop, palette.paperMid, palette.paperBot),
                    ),
                )
                .drawBehind {
                    drawRoundRect(
                        color = palette.paperEdge.copy(alpha = 0.45f),
                        cornerRadius = CornerRadius(12.dp.toPx()),
                        style = Stroke(width = 16.dp.toPx()),
                    )
                }
                .padding(3.dp),
        ) {
            // .mushaf-outer-frame
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(8.dp))
                    .border(3.dp, palette.goldPrimary, RoundedCornerShape(8.dp))
                    .drawBehind {
                        val inset = 5.dp.toPx()
                        drawRoundRect(
                            color = palette.goldDark,
                            topLeft = Offset(inset, inset),
                            size = Size(
                                width = (size.width - inset * 2f).coerceAtLeast(1f),
                                height = (size.height - inset * 2f).coerceAtLeast(1f),
                            ),
                            cornerRadius = CornerRadius(6.dp.toPx()),
                            style = Stroke(width = 1.dp.toPx()),
                        )
                    }
                    .padding(7.dp),
            ) {
                // .mushaf-inner-frame
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(6.dp))
                        .border(1.dp, palette.goldPrimary, RoundedCornerShape(6.dp)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 8.dp, vertical = 20.dp)
                            .clipToBounds(),
                    ) {
                        content()
                    }

                    // 4 Decorative Corner Ornaments pinned physically to the 4 corners (immune to RTL flipping and scrolling)
                    SirCornerOrnament(
                        color = palette.goldDark,
                        flipX = false,
                        flipY = false,
                        modifier = Modifier
                            .align(AbsoluteAlignment.TopLeft)
                            .padding(4.dp),
                    )
                    SirCornerOrnament(
                        color = palette.goldDark,
                        flipX = true,
                        flipY = false,
                        modifier = Modifier
                            .align(AbsoluteAlignment.TopRight)
                            .padding(4.dp),
                    )
                    SirCornerOrnament(
                        color = palette.goldDark,
                        flipX = false,
                        flipY = true,
                        modifier = Modifier
                            .align(AbsoluteAlignment.BottomLeft)
                            .padding(4.dp),
                    )
                    SirCornerOrnament(
                        color = palette.goldDark,
                        flipX = true,
                        flipY = true,
                        modifier = Modifier
                            .align(AbsoluteAlignment.BottomRight)
                            .padding(4.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SirCornerOrnament(
    color: Color,
    flipX: Boolean,
    flipY: Boolean,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(34.dp)) {
        val sx = size.width / 40f
        val sy = size.height / 40f
        fun px(x: Float): Float = if (flipX) (40f - x) * sx else x * sx
        fun py(y: Float): Float = if (flipY) (40f - y) * sy else y * sy

        val stroke = Stroke(
            width = 1.5f * ((sx + sy) / 2f),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )

        val outerCurve = Path().apply {
            moveTo(px(2f), py(38f))
            lineTo(px(2f), py(14f))
            cubicTo(px(2f), py(7.37258f), px(7.37258f), py(2f), px(14f), py(2f))
            lineTo(px(38f), py(2f))
        }
        drawPath(outerCurve, color = color, style = stroke)

        val midCurve = Path().apply {
            moveTo(px(2f), py(24f))
            cubicTo(px(8.62742f), py(24f), px(14f), py(18.6274f), px(14f), py(12f))
            lineTo(px(14f), py(2f))
        }
        drawPath(midCurve, color = color, style = stroke)

        val innerSquare = Path().apply {
            moveTo(px(2f), py(12f))
            lineTo(px(12f), py(12f))
            lineTo(px(12f), py(2f))
        }
        drawPath(innerSquare, color = color, style = stroke)

        drawCircle(
            color = color,
            radius = 2f * ((sx + sy) / 2f),
            center = Offset(px(8f), py(8f)),
        )
    }
}

@Composable
internal fun SirMainTitleBannerView(
    block: SirInteractiveBlock.MainTitleBanner,
    palette: SirMushafPalette,
    fontScale: Float,
    showTashkeel: Boolean,
) {
    val titleText = remember(block.title, showTashkeel) {
        DuljahDataRepository.formatText(block.title, showTashkeel)
    }
    val subtitleText = remember(block.subtitle, showTashkeel) {
        DuljahDataRepository.formatText(block.subtitle, showTashkeel)
    }
    val authorText = remember(block.author, showTashkeel) {
        DuljahDataRepository.formatText(block.author, showTashkeel)
    }

    SirSurahHeaderBannerSurface(
        palette = palette,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 18.dp),
        verticalPaddingDp = 16,
    ) {
        Text(
            text = titleText,
            style = TextStyle(
                fontFamily = AmiriFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = (25f * fontScale).sp,
                lineHeight = (38f * fontScale).sp,
                textAlign = TextAlign.Center,
                textDirection = TextDirection.Rtl,
            ),
            color = palette.goldDark,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = subtitleText,
            style = TextStyle(
                fontFamily = AmiriFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = (18f * fontScale).sp,
                lineHeight = (28f * fontScale).sp,
                textAlign = TextAlign.Center,
                textDirection = TextDirection.Rtl,
            ),
            color = palette.rubricRed,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = authorText,
            style = TextStyle(
                fontFamily = AmiriFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = (16f * fontScale).sp,
                lineHeight = (26f * fontScale).sp,
                textAlign = TextAlign.Center,
                textDirection = TextDirection.Rtl,
            ),
            color = palette.inkMuted,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
internal fun SirSectionHeaderBannerView(
    block: SirInteractiveBlock.SectionHeaderBanner,
    palette: SirMushafPalette,
    fontScale: Float,
    showTashkeel: Boolean,
) {
    val titleText = remember(block.title, showTashkeel) {
        DuljahDataRepository.formatText(block.title, showTashkeel)
    }
    val subtitleText = remember(block.subtitle, showTashkeel) {
        block.subtitle?.let { DuljahDataRepository.formatText(it, showTashkeel) }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = block.topSpacingDp.dp, bottom = 16.dp)
            .testTag("sir_section_${block.sectionId}"),
    ) {
        SirSurahHeaderBannerSurface(
            palette = palette,
            modifier = Modifier.fillMaxWidth(),
            verticalPaddingDp = if (block.isMajor) 12 else 10,
        ) {
            Text(
                text = titleText,
                style = TextStyle(
                    fontFamily = AmiriFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = ((if (block.isMajor) 22f else 21f) * fontScale).sp,
                    lineHeight = ((if (block.isMajor) 34f else 32f) * fontScale).sp,
                    textAlign = TextAlign.Center,
                    textDirection = TextDirection.Rtl,
                ),
                color = palette.goldDark,
                modifier = Modifier.fillMaxWidth(),
            )
            if (subtitleText != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitleText,
                    style = TextStyle(
                        fontFamily = AmiriFontFamily,
                        fontWeight = if (block.isRubricSubtitle) FontWeight.Bold else FontWeight.Normal,
                        fontSize = (16.5f * fontScale).sp,
                        lineHeight = (26f * fontScale).sp,
                        textAlign = TextAlign.Center,
                        textDirection = TextDirection.Rtl,
                    ),
                    color = when {
                        block.isRubricSubtitle -> palette.rubricRed
                        block.isMutedSubtitle -> palette.inkMuted
                        else -> palette.inkPrimary
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
internal fun SirSurahHeaderBannerSurface(
    palette: SirMushafPalette,
    modifier: Modifier = Modifier,
    verticalPaddingDp: Int = 12,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(
                brush = Brush.horizontalGradient(
                    0f to Color.Transparent,
                    0.15f to palette.goldLight,
                    0.85f to palette.goldLight,
                    1f to Color.Transparent,
                ),
            )
            .drawBehind {
                val strokePx = 1.5.dp.toPx()
                drawLine(
                    color = palette.goldPrimary,
                    start = Offset(0f, strokePx / 2f),
                    end = Offset(size.width, strokePx / 2f),
                    strokeWidth = strokePx,
                )
                drawLine(
                    color = palette.goldPrimary,
                    start = Offset(0f, size.height - strokePx / 2f),
                    end = Offset(size.width, size.height - strokePx / 2f),
                    strokeWidth = strokePx,
                )
            }
            .padding(horizontal = 14.dp, vertical = verticalPaddingDp.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        content()
    }
}

@Composable
internal fun SirMushafNoteBox(
    palette: SirMushafPalette,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(palette.introNoteBg)
            .drawBehind {
                val borderW = 3.dp.toPx()
                drawRect(
                    color = palette.goldDark,
                    topLeft = Offset.Zero,
                    size = Size(borderW, size.height),
                )
                drawRect(
                    color = palette.goldDark,
                    topLeft = Offset(size.width - borderW, 0f),
                    size = Size(borderW, size.height),
                )
            }
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        content()
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SirTocBlockView(
    block: SirInteractiveBlock.TocBlock,
    palette: SirMushafPalette,
    fontScale: Float,
    showTashkeel: Boolean,
    onSelectSection: (String) -> Unit,
) {
    val headingText = remember(block.title, showTashkeel) {
        DuljahDataRepository.formatText(block.title, showTashkeel)
    }

    SirMushafNoteBox(
        palette = palette,
        modifier = Modifier
            .padding(bottom = 22.dp)
            .testTag("sir_interactive_toc"),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = headingText,
                style = TextStyle(
                    fontFamily = AmiriFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = (21f * fontScale).sp,
                    lineHeight = (30f * fontScale).sp,
                    textAlign = TextAlign.Center,
                    textDirection = TextDirection.Rtl,
                ),
                color = palette.goldDark,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
            )

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val twoColumns = maxWidth >= 600.dp
                if (twoColumns) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        block.groups.forEach { group ->
                            SirTocGroupColumn(
                                groupTitle = DuljahDataRepository.formatText(group.title, showTashkeel),
                                links = group.links,
                                palette = palette,
                                onSelectSection = onSelectSection,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        block.groups.forEach { group ->
                            SirTocGroupColumn(
                                groupTitle = DuljahDataRepository.formatText(group.title, showTashkeel),
                                links = group.links,
                                palette = palette,
                                onSelectSection = onSelectSection,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SirTocGroupColumn(
    groupTitle: String,
    links: List<com.example.sir.model.SirSectionLink>,
    palette: SirMushafPalette,
    onSelectSection: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = groupTitle,
            style = TextStyle(
                fontFamily = AmiriFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                lineHeight = 24.sp,
                textDirection = TextDirection.Rtl,
            ),
            color = palette.rubricRed,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 2.dp),
        )
        HorizontalDivider(
            thickness = 1.dp,
            color = palette.goldPrimary.copy(alpha = 0.5f),
        )
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            links.forEach { link ->
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = palette.tocBtnBg,
                    border = BorderStroke(1.dp, palette.goldPrimary),
                    modifier = Modifier
                        .heightIn(min = 40.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { onSelectSection(link.targetId) }
                        .testTag("sir_toc_btn_${link.targetId}"),
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = link.label,
                            style = TextStyle(
                                fontFamily = AmiriFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                                textDirection = TextDirection.Rtl,
                            ),
                            color = palette.inkPrimary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun SirPoemGridView(
    bayts: List<SirPoemBayt>,
    palette: SirMushafPalette,
    fontScale: Float,
    showTashkeel: Boolean,
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 8.dp),
    ) {
        val wideLayout = maxWidth >= 600.dp
        val baytStyle = TextStyle(
            fontFamily = AmiriFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (20.5f * fontScale).sp,
            lineHeight = (38f * fontScale).sp,
            textDirection = TextDirection.Rtl,
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            bayts.forEach { bayt ->
                val sadr = remember(bayt.sadr, showTashkeel) {
                    DuljahDataRepository.formatText(bayt.sadr, showTashkeel)
                }
                val ajuz = remember(bayt.ajuz, showTashkeel) {
                    DuljahDataRepository.formatText(bayt.ajuz, showTashkeel)
                }
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (wideLayout) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Text(
                                text = sadr,
                                style = baytStyle.copy(textAlign = TextAlign.End),
                                color = palette.inkPrimary,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = "❖",
                                style = TextStyle(
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 14.sp,
                                ),
                                color = palette.goldDark,
                            )
                            Text(
                                text = ajuz,
                                style = baytStyle.copy(textAlign = TextAlign.Start),
                                color = palette.inkPrimary,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = sadr,
                                style = baytStyle,
                                color = palette.inkPrimary,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Text(
                                text = ajuz,
                                style = baytStyle,
                                color = palette.inkPrimary,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                    HorizontalDivider(
                        thickness = 1.dp,
                        color = palette.goldPrimary.copy(alpha = 0.25f),
                    )
                }
            }
        }
    }
}

@Composable
internal fun SirFootnoteBoxView(
    block: SirInteractiveBlock.FootnoteBoxBlock,
    palette: SirMushafPalette,
    fontScale: Float,
    showTashkeel: Boolean,
    pulseTrigger: Int,
    onReturnToRef: (String) -> Unit,
) {
    val scaleAnim = remember { Animatable(1f) }
    LaunchedEffect(pulseTrigger) {
        if (pulseTrigger > 0) {
            scaleAnim.snapTo(1f)
            scaleAnim.animateTo(1.035f, animationSpec = tween(140))
            scaleAnim.animateTo(1f, animationSpec = tween(160))
        }
    }

    val titleFormatted = remember(block.title, showTashkeel) {
        DuljahDataRepository.formatText(block.title, showTashkeel)
    }
    val bodyFormatted = remember(block.body, showTashkeel) {
        DuljahDataRepository.formatText(block.body, showTashkeel)
    }
    val combined: AnnotatedString = remember(titleFormatted, bodyFormatted, palette) {
        buildAnnotatedString {
            withStyle(SpanStyle(color = palette.rubricRed, fontWeight = FontWeight.Bold)) {
                append(titleFormatted)
            }
            append(" ")
            withStyle(SpanStyle(color = palette.inkMuted)) {
                append(bodyFormatted)
            }
        }
    }

    SirMushafNoteBox(
        palette = palette,
        modifier = Modifier
            .padding(top = 14.dp)
            .graphicsLayer {
                scaleX = scaleAnim.value
                scaleY = scaleAnim.value
            }
            .testTag("sir_footnote_${block.anchorId}"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Text(
                text = combined,
                style = TextStyle(
                    fontFamily = AmiriFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = (16f * fontScale).sp,
                    lineHeight = (28f * fontScale).sp,
                    textDirection = TextDirection.Rtl,
                ),
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp),
            )

            Surface(
                shape = RoundedCornerShape(4.dp),
                color = Color.Transparent,
                border = BorderStroke(1.dp, palette.goldDark),
                modifier = Modifier
                    .heightIn(min = 36.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .clickable { onReturnToRef(block.refAnchorId) }
                    .testTag("sir_footnote_return_${block.anchorId}"),
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = block.returnLabel,
                        style = TextStyle(
                            fontFamily = AmiriFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            textDirection = TextDirection.Rtl,
                        ),
                        color = palette.goldDark,
                    )
                }
            }
        }
    }
}

@Composable
internal fun SirClosingOrnamentView(
    palette: SirMushafPalette,
    fontScale: Float,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 28.dp, bottom = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        HorizontalDivider(
            thickness = 1.dp,
            color = palette.goldPrimary.copy(alpha = 0.4f),
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "✦ ۞ ✦",
            style = TextStyle(
                fontFamily = AmiriFontFamily,
                fontSize = (16f * fontScale).sp,
            ),
            color = palette.goldDark,
            textAlign = TextAlign.Center,
        )
    }
}

internal fun toArabicIndicMushaf(number: Int): String {
    val digits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
    return number.toString().map { ch ->
        if (ch in '0'..'9') digits[ch - '0'] else ch
    }.joinToString("")
}

@Composable
internal fun SirRichInlineParagraphText(
    segments: List<com.example.sir.model.SirInlineSegment>,
    palette: SirMushafPalette,
    baseColor: Color,
    fontSizeSp: Float,
    lineHeightSp: Float,
    textAlign: TextAlign,
    showTashkeel: Boolean,
    fontScale: Float,
    hapticsEnabled: Boolean,
    counterCounts: Map<String, Int>,
    footnoteRefPulseTrigger: Int,
    onIncrementCounter: (String, Int) -> Unit,
    onJumpToFootnote: (String) -> Unit,
    modifier: Modifier = Modifier,
    arabicIndicCounters: Boolean = false,
    counterTestTagPrefix: String = "sir_counter_",
) {
    val density = androidx.compose.ui.platform.LocalDensity.current
    val textMeasurer = androidx.compose.ui.text.rememberTextMeasurer()
    val view = androidx.compose.ui.platform.LocalView.current
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current

    val pillFontSizeSp = (16.5f * fontScale).coerceIn(13f, 26f)
    val pillTextStyle = remember(pillFontSizeSp) {
        TextStyle(
            fontFamily = AmiriFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = pillFontSizeSp.sp,
            lineHeight = (pillFontSizeSp * 1.35f).sp,
            textDirection = TextDirection.Rtl,
        )
    }

    val footnoteFontSizeSp = (17.5f * fontScale).coerceIn(14f, 28f)
    val footnoteTextStyle = remember(footnoteFontSizeSp) {
        TextStyle(
            fontFamily = AmiriFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = footnoteFontSizeSp.sp,
            lineHeight = (footnoteFontSizeSp * 1.4f).sp,
            textDirection = TextDirection.Rtl,
        )
    }

    val annotatedText: AnnotatedString = remember(segments, showTashkeel, palette) {
        buildAnnotatedString {
            segments.forEach { segment ->
                when (segment) {
                    is com.example.sir.model.SirInlineSegment.TextSpan -> {
                        append(DuljahDataRepository.formatText(segment.text, showTashkeel))
                    }

                    is com.example.sir.model.SirInlineSegment.RubricSpan -> {
                        withStyle(
                            SpanStyle(
                                color = palette.rubricRed,
                                fontWeight = FontWeight.Bold,
                            ),
                        ) {
                            append(DuljahDataRepository.formatText(segment.text, showTashkeel))
                        }
                    }

                    is com.example.sir.model.SirInlineSegment.AyahEndSpan -> {
                        withStyle(
                            SpanStyle(
                                color = palette.goldDark,
                                fontWeight = FontWeight.Bold,
                            ),
                        ) {
                            append(segment.symbol)
                        }
                    }

                    is com.example.sir.model.SirInlineSegment.CounterSpan -> {
                        appendInlineContent(
                            id = "counter_${segment.id}",
                            alternateText = segment.label.ifBlank { "${segment.target}" },
                        )
                    }

                    is com.example.sir.model.SirInlineSegment.FootnoteRefSpan -> {
                        appendInlineContent(
                            id = "fnref_${segment.refId}",
                            alternateText = segment.label,
                        )
                    }
                }
            }
        }
    }

    val inlineContent: Map<String, androidx.compose.foundation.text.InlineTextContent> = remember(
        segments,
        palette,
        fontScale,
        density,
        pillTextStyle,
        footnoteTextStyle,
        footnoteRefPulseTrigger,
        arabicIndicCounters,
        counterTestTagPrefix,
    ) {
        buildMap {
            segments.forEach { segment ->
                when (segment) {
                    is com.example.sir.model.SirInlineSegment.CounterSpan -> {
                        val inlineKey = "counter_${segment.id}"
                        val targetLabel = if (arabicIndicCounters) {
                            toArabicIndicMushaf(segment.target)
                        } else {
                            segment.target.toString()
                        }
                        val countMeasureSample = "$targetLabel / $targetLabel"
                        val maxText = if (segment.label.isNotBlank()) {
                            "${segment.label}  $countMeasureSample"
                        } else {
                            countMeasureSample
                        }
                        val measured = textMeasurer.measure(
                            text = AnnotatedString(maxText),
                            style = pillTextStyle,
                            maxLines = 1,
                        )
                        val widthSp = with(density) {
                            (measured.size.width + 28.dp.toPx()).toSp()
                        }
                        val heightSp = with(density) {
                            maxOf(measured.size.height + 10.dp.toPx(), 30.dp.toPx()).toSp()
                        }

                        put(
                            inlineKey,
                            androidx.compose.foundation.text.InlineTextContent(
                                placeholder = androidx.compose.ui.text.Placeholder(
                                    width = widthSp,
                                    height = heightSp,
                                    placeholderVerticalAlign = androidx.compose.ui.text.PlaceholderVerticalAlign.TextCenter,
                                ),
                            ) {
                                val current = counterCounts[segment.id] ?: 0
                                val isDone = current >= segment.target
                                val pulseAnim = remember(segment.id) { Animatable(1f) }
                                LaunchedEffect(current) {
                                    if (current > 0) {
                                        pulseAnim.snapTo(1f)
                                        pulseAnim.animateTo(1.06f, animationSpec = tween(110))
                                        pulseAnim.animateTo(1f, animationSpec = tween(140))
                                    }
                                }

                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (isDone) palette.inlinePillDone else palette.inlinePillBg,
                                        border = BorderStroke(
                                            width = 1.5.dp,
                                            color = if (isDone) palette.inlinePillDone else palette.inlinePillBorder,
                                        ),
                                        modifier = Modifier
                                            .graphicsLayer {
                                                scaleX = pulseAnim.value
                                                scaleY = pulseAnim.value
                                            }
                                            .clip(RoundedCornerShape(50))
                                            .clickable {
                                                val nextIsDone = current < segment.target && current + 1 >= segment.target
                                                com.example.ui.components.performGentleHaptic(
                                                    enabled = hapticsEnabled,
                                                    view = view,
                                                    hapticFeedback = haptic,
                                                    strong = nextIsDone,
                                                )
                                                onIncrementCounter(segment.id, segment.target)
                                            }
                                            .testTag("${counterTestTagPrefix}${segment.id}"),
                                    ) {
                                        val countText = if (arabicIndicCounters) {
                                            if (isDone && segment.label.isBlank()) {
                                                "✓ ${toArabicIndicMushaf(segment.target)}"
                                            } else {
                                                "${toArabicIndicMushaf(current)} / ${toArabicIndicMushaf(segment.target)}"
                                            }
                                        } else {
                                            "$current / ${segment.target}"
                                        }
                                        Row(
                                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 2.dp),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            if (segment.label.isNotBlank()) {
                                                Text(
                                                    text = segment.label,
                                                    style = pillTextStyle,
                                                    color = if (isDone) Color.White else palette.goldDark,
                                                    maxLines = 1,
                                                )
                                            }
                                            Text(
                                                text = countText,
                                                style = pillTextStyle,
                                                color = if (isDone) Color.White else palette.goldDark,
                                                maxLines = 1,
                                            )
                                        }
                                    }
                                }
                            },
                        )
                    }

                    is com.example.sir.model.SirInlineSegment.FootnoteRefSpan -> {
                        val inlineKey = "fnref_${segment.refId}"
                        val measured = textMeasurer.measure(
                            text = AnnotatedString(segment.label),
                            style = footnoteTextStyle,
                            maxLines = 1,
                        )
                        val widthSp = with(density) {
                            (measured.size.width + 24.dp.toPx()).toSp()
                        }
                        val heightSp = with(density) {
                            maxOf(measured.size.height + 10.dp.toPx(), 30.dp.toPx()).toSp()
                        }

                        put(
                            inlineKey,
                            androidx.compose.foundation.text.InlineTextContent(
                                placeholder = androidx.compose.ui.text.Placeholder(
                                    width = widthSp,
                                    height = heightSp,
                                    placeholderVerticalAlign = androidx.compose.ui.text.PlaceholderVerticalAlign.TextCenter,
                                ),
                            ) {
                                val pulseAnim = remember(segment.refId) { Animatable(1f) }
                                LaunchedEffect(footnoteRefPulseTrigger) {
                                    if (footnoteRefPulseTrigger > 0) {
                                        pulseAnim.snapTo(1f)
                                        pulseAnim.animateTo(1.06f, animationSpec = tween(140))
                                        pulseAnim.animateTo(1f, animationSpec = tween(160))
                                    }
                                }

                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = palette.footnoteRefBg,
                                        modifier = Modifier
                                            .graphicsLayer {
                                                scaleX = pulseAnim.value
                                                scaleY = pulseAnim.value
                                            }
                                            .clip(RoundedCornerShape(6.dp))
                                            .drawBehind {
                                                drawRoundRect(
                                                    color = palette.goldDark,
                                                    cornerRadius = CornerRadius(6.dp.toPx()),
                                                    style = Stroke(
                                                        width = 1.dp.toPx(),
                                                        pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(
                                                            floatArrayOf(8f, 5f),
                                                            0f,
                                                        ),
                                                    ),
                                                )
                                            }
                                            .clickable {
                                                onJumpToFootnote(segment.targetId)
                                            }
                                            .testTag("sir_footnote_ref_${segment.refId}"),
                                    ) {
                                        Text(
                                            text = segment.label,
                                            style = footnoteTextStyle,
                                            color = palette.goldDark,
                                            maxLines = 1,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 1.dp),
                                        )
                                    }
                                }
                            },
                        )
                    }

                    else -> Unit
                }
            }
        }
    }

    Text(
        text = annotatedText,
        inlineContent = inlineContent,
        style = TextStyle(
            fontFamily = AmiriFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = fontSizeSp.sp,
            lineHeight = lineHeightSp.sp,
            textAlign = textAlign,
            textDirection = TextDirection.Rtl,
        ),
        color = baseColor,
        modifier = modifier.fillMaxWidth(),
    )
}
