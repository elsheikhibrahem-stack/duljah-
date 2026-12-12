package com.example.sir.model

import androidx.compose.runtime.Immutable

@Immutable
data class SirSectionLink(
    val targetId: String,
    val label: String,
)

@Immutable
data class SirTocGroup(
    val title: String,
    val links: List<SirSectionLink>,
)

@Immutable
data class SirPoemBayt(
    val sadr: String,
    val ajuz: String,
)

@Immutable
sealed interface SirInlineSegment {
    @Immutable
    data class TextSpan(val text: String) : SirInlineSegment

    @Immutable
    data class RubricSpan(val text: String) : SirInlineSegment

    @Immutable
    data class CounterSpan(
        val id: String,
        val target: Int,
        val label: String,
    ) : SirInlineSegment

    @Immutable
    data class AyahEndSpan(val symbol: String = "۞") : SirInlineSegment

    @Immutable
    data class FootnoteRefSpan(
        val refId: String,
        val targetId: String,
        val label: String,
    ) : SirInlineSegment
}

@Immutable
sealed interface SirInteractiveBlock {
    val sectionId: String? get() = null
    val anchorId: String? get() = null

    @Immutable
    data class MainTitleBanner(
        val title: String,
        val subtitle: String,
        val author: String,
    ) : SirInteractiveBlock

    @Immutable
    data class TocBlock(
        val title: String,
        val groups: List<SirTocGroup>,
    ) : SirInteractiveBlock

    @Immutable
    data class SectionHeaderBanner(
        override val sectionId: String,
        val title: String,
        val subtitle: String? = null,
        val isRubricSubtitle: Boolean = false,
        val isMutedSubtitle: Boolean = false,
        val isMajor: Boolean = false,
        val topSpacingDp: Int = 20,
    ) : SirInteractiveBlock

    @Immutable
    data class IntroNoteBlock(
        override val sectionId: String? = null,
        val segments: List<SirInlineSegment>,
        val topSpacingDp: Int = 0,
        val bottomSpacingDp: Int = 14,
    ) : SirInteractiveBlock

    @Immutable
    data class RichParagraphBlock(
        override val anchorId: String? = null,
        val segments: List<SirInlineSegment>,
        val topSpacingDp: Int = 12,
    ) : SirInteractiveBlock

    @Immutable
    data class PoemGridBlock(
        val bayts: List<SirPoemBayt>,
    ) : SirInteractiveBlock

    @Immutable
    data class AsmaPrayerRowBlock(
        val name: String,
    ) : SirInteractiveBlock

    @Immutable
    data class FootnoteBoxBlock(
        override val anchorId: String,
        val refAnchorId: String,
        val title: String,
        val body: String,
        val returnLabel: String = "↑ عودة",
    ) : SirInteractiveBlock

    @Immutable
    data object ClosingOrnamentBlock : SirInteractiveBlock
}
