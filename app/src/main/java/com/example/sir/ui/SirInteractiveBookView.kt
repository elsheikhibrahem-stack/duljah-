package com.example.sir.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.sir.data.SirInteractiveContentRepository
import com.example.sir.model.SirInlineSegment
import com.example.sir.model.SirInteractiveBlock
import kotlinx.coroutines.launch

@Composable
internal fun SirInteractiveBookView(
    isDark: Boolean,
    fontScale: Float,
    showTashkeel: Boolean,
    hapticsEnabled: Boolean,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
    contentPadding: PaddingValues = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
    nestedScrollConnection: NestedScrollConnection? = null,
    onToggleChrome: (() -> Unit)? = null,
) {
    val palette = remember(isDark) { sirMushafPalette(isDark) }
    val blocks = remember { SirInteractiveContentRepository.blocks }
    val anchorIndexById = remember { SirInteractiveContentRepository.anchorIndexById }
    val scope = rememberCoroutineScope()

    // In-memory counter state: resets automatically each time interactive reader is opened
    val counterCounts = remember { mutableStateMapOf<String, Int>() }
    var footnotePulseTrigger by remember { mutableIntStateOf(0) }
    var footnoteRefPulseTrigger by remember { mutableIntStateOf(0) }

    fun jumpToAnchor(anchorId: String) {
        val targetIndex = anchorIndexById[anchorId] ?: return
        scope.launch {
            listState.animateScrollToItem(targetIndex)
            if (anchorId == "fn-faqaj") {
                footnotePulseTrigger += 1
            } else if (anchorId == "ref-faqaj") {
                footnoteRefPulseTrigger += 1
            }
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        SirMushafPageFrame(
            palette = palette,
            modifier = modifier.fillMaxSize(),
        ) {
            LazyColumn(
                state = listState,
                contentPadding = contentPadding,
                modifier = Modifier
                    .fillMaxSize()
                    .let { base ->
                        if (nestedScrollConnection != null) base.nestedScroll(nestedScrollConnection) else base
                    }
                    .let { base ->
                        if (onToggleChrome != null) {
                            val interactionSource = remember { MutableInteractionSource() }
                            base.clickable(
                                interactionSource = interactionSource,
                                indication = null,
                                onClick = onToggleChrome,
                            )
                        } else {
                            base
                        }
                    }
                    .testTag("sir_interactive_lazy_list"),
            ) {
                itemsIndexed(
                    items = blocks,
                    key = { index, block ->
                        when (block) {
                            is SirInteractiveBlock.MainTitleBanner -> "main_title"
                            is SirInteractiveBlock.TocBlock -> "toc"
                            is SirInteractiveBlock.SectionHeaderBanner -> "sec_${block.sectionId}"
                            is SirInteractiveBlock.FootnoteBoxBlock -> "fn_${block.anchorId}"
                            is SirInteractiveBlock.AsmaPrayerRowBlock -> "asma_${index}_${block.name}"
                            is SirInteractiveBlock.ClosingOrnamentBlock -> "closing"
                            else -> "block_$index"
                        }
                    },
                ) { _, block ->
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        Box(modifier = Modifier.widthIn(max = 820.dp).fillMaxWidth()) {
                            when (block) {
                                is SirInteractiveBlock.MainTitleBanner -> {
                                    SirMainTitleBannerView(
                                        block = block,
                                        palette = palette,
                                        fontScale = fontScale,
                                        showTashkeel = showTashkeel,
                                    )
                                }

                                is SirInteractiveBlock.TocBlock -> {
                                    SirTocBlockView(
                                        block = block,
                                        palette = palette,
                                        fontScale = fontScale,
                                        showTashkeel = showTashkeel,
                                        onSelectSection = ::jumpToAnchor,
                                    )
                                }

                                is SirInteractiveBlock.SectionHeaderBanner -> {
                                    SirSectionHeaderBannerView(
                                        block = block,
                                        palette = palette,
                                        fontScale = fontScale,
                                        showTashkeel = showTashkeel,
                                    )
                                }

                                is SirInteractiveBlock.IntroNoteBlock -> {
                                    SirMushafNoteBox(
                                        palette = palette,
                                        modifier = Modifier
                                            .padding(
                                                top = block.topSpacingDp.dp,
                                                bottom = block.bottomSpacingDp.dp,
                                            )
                                            .let { m ->
                                                if (block.sectionId != null) {
                                                    m.testTag("sir_section_${block.sectionId}")
                                                } else {
                                                    m
                                                }
                                            },
                                    ) {
                                        SirRichInlineParagraphText(
                                            segments = block.segments,
                                            palette = palette,
                                            baseColor = palette.inkMuted,
                                            fontSizeSp = 17.5f * fontScale,
                                            lineHeightSp = 32f * fontScale,
                                            textAlign = TextAlign.Start,
                                            showTashkeel = showTashkeel,
                                            fontScale = fontScale,
                                            hapticsEnabled = hapticsEnabled,
                                            counterCounts = counterCounts,
                                            footnoteRefPulseTrigger = footnoteRefPulseTrigger,
                                            onIncrementCounter = { id, target ->
                                                val curr = counterCounts[id] ?: 0
                                                counterCounts[id] = if (curr < target) curr + 1 else 0
                                            },
                                            onJumpToFootnote = ::jumpToAnchor,
                                        )
                                    }
                                }

                                is SirInteractiveBlock.RichParagraphBlock -> {
                                    SirRichInlineParagraphText(
                                        segments = block.segments,
                                        palette = palette,
                                        baseColor = palette.inkPrimary,
                                        fontSizeSp = 22f * fontScale,
                                        lineHeightSp = 46f * fontScale,
                                        textAlign = TextAlign.Justify,
                                        showTashkeel = showTashkeel,
                                        fontScale = fontScale,
                                        hapticsEnabled = hapticsEnabled,
                                        counterCounts = counterCounts,
                                        footnoteRefPulseTrigger = footnoteRefPulseTrigger,
                                        onIncrementCounter = { id, target ->
                                            val curr = counterCounts[id] ?: 0
                                            counterCounts[id] = if (curr < target) curr + 1 else 0
                                        },
                                        onJumpToFootnote = ::jumpToAnchor,
                                        modifier = Modifier.padding(top = block.topSpacingDp.dp),
                                    )
                                }

                                is SirInteractiveBlock.PoemGridBlock -> {
                                    SirPoemGridView(
                                        bayts = block.bayts,
                                        palette = palette,
                                        fontScale = fontScale,
                                        showTashkeel = showTashkeel,
                                    )
                                }

                                is SirInteractiveBlock.AsmaPrayerRowBlock -> {
                                    val asmaSegments = remember(block.name) {
                                        listOf(
                                            SirInlineSegment.TextSpan(
                                                "اللهم صلّ وسلّم على سيدنا محمد وعلى آل سيدنا محمد، صلاةً دائمةً مستمرةً بدوامك يا ${block.name}. ",
                                            ),
                                            SirInlineSegment.AyahEndSpan("۞"),
                                        )
                                    }
                                    SirRichInlineParagraphText(
                                        segments = asmaSegments,
                                        palette = palette,
                                        baseColor = palette.inkPrimary,
                                        fontSizeSp = 22f * fontScale,
                                        lineHeightSp = 46f * fontScale,
                                        textAlign = TextAlign.Justify,
                                        showTashkeel = showTashkeel,
                                        fontScale = fontScale,
                                        hapticsEnabled = hapticsEnabled,
                                        counterCounts = counterCounts,
                                        footnoteRefPulseTrigger = footnoteRefPulseTrigger,
                                        onIncrementCounter = { _, _ -> },
                                        onJumpToFootnote = ::jumpToAnchor,
                                        modifier = Modifier.padding(top = 4.dp),
                                    )
                                }

                                is SirInteractiveBlock.FootnoteBoxBlock -> {
                                    SirFootnoteBoxView(
                                        block = block,
                                        palette = palette,
                                        fontScale = fontScale,
                                        showTashkeel = showTashkeel,
                                        pulseTrigger = footnotePulseTrigger,
                                        onReturnToRef = ::jumpToAnchor,
                                    )
                                }

                                is SirInteractiveBlock.ClosingOrnamentBlock -> {
                                    SirClosingOrnamentView(
                                        palette = palette,
                                        fontScale = fontScale,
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
