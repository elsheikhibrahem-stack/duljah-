package com.example.sir.data

import com.example.sir.model.SirInlineSegment
import com.example.sir.model.SirInteractiveBlock

object SirInteractiveContentRepository {

    val blocks: List<SirInteractiveBlock> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        SirInteractiveContentPart1.buildBlocks() + SirInteractiveContentPart2.buildBlocks()
    }

    val anchorIndexById: Map<String, Int> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        buildMap {
            blocks.forEachIndexed { index, block ->
                block.sectionId?.let { put(it, index) }
                block.anchorId?.let { put(it, index) }
            }
        }
    }

    val allCounters: List<SirInlineSegment.CounterSpan> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        blocks.flatMap { block ->
            when (block) {
                is SirInteractiveBlock.RichParagraphBlock ->
                    block.segments.filterIsInstance<SirInlineSegment.CounterSpan>()
                is SirInteractiveBlock.IntroNoteBlock ->
                    block.segments.filterIsInstance<SirInlineSegment.CounterSpan>()
                else -> emptyList()
            }
        }
    }
}
