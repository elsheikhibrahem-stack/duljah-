package com.example

import com.example.sir.data.SirInteractiveContentRepository
import com.example.sir.model.SirInlineSegment
import com.example.sir.model.SirInteractiveBlock
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class SirInteractiveContentTest {

    private val blocks: List<SirInteractiveBlock>
        get() = SirInteractiveContentRepository.blocks

    private fun resolveProjectFile(relativeUnderApp: String): File {
        return listOf(
            File(relativeUnderApp),
            File("app/$relativeUnderApp"),
        ).first { it.exists() }
    }

    private fun inlineSegments(block: SirInteractiveBlock): List<SirInlineSegment> = when (block) {
        is SirInteractiveBlock.IntroNoteBlock -> block.segments
        is SirInteractiveBlock.RichParagraphBlock -> block.segments
        else -> emptyList()
    }

    private fun allText(block: SirInteractiveBlock): String = buildString {
        inlineSegments(block).forEach { segment ->
            when (segment) {
                is SirInlineSegment.TextSpan -> append(segment.text)
                is SirInlineSegment.RubricSpan -> append(segment.text)
                is SirInlineSegment.CounterSpan -> append(segment.label)
                is SirInlineSegment.AyahEndSpan -> append(segment.symbol)
                is SirInlineSegment.FootnoteRefSpan -> append(segment.label)
            }
        }
        when (block) {
            is SirInteractiveBlock.MainTitleBanner -> append(block.title).append(block.subtitle).append(block.author)
            is SirInteractiveBlock.TocBlock -> {
                append(block.title)
                block.groups.forEach { group ->
                    append(group.title)
                    group.links.forEach { append(it.targetId).append(it.label) }
                }
            }
            is SirInteractiveBlock.SectionHeaderBanner -> append(block.title).append(block.subtitle.orEmpty())
            is SirInteractiveBlock.PoemGridBlock -> block.bayts.forEach { append(it.sadr).append(it.ajuz) }
            is SirInteractiveBlock.AsmaPrayerRowBlock -> append(block.name)
            is SirInteractiveBlock.FootnoteBoxBlock -> append(block.title).append(block.body).append(block.returnLabel)
            else -> Unit
        }
    }

    @Test
    fun `extracted JSON shape and interactive repository stay aligned`() {
        val json = resolveProjectFile("src/main/assets/sir_al_asrar_interactive_content.json").readText()
        assertTrue(json.contains(Regex("\\\"schemaVersion\\\"\\s*:\\s*1")))
        assertTrue(json.contains(Regex("\\\"counterCount\\\"\\s*:\\s*38")))
        assertTrue(json.contains(Regex("\\\"blocks\\\"\\s*:\\s*\\[")))

        // The saved extraction reports 197 blocks; the migrated Kotlin source currently builds 202.
        // Keep both facts explicit so an accidental content loss in the Kotlin source is caught.
        assertEquals("Current migrated interactive content block count", 202, blocks.size)
        assertEquals(38, SirInteractiveContentRepository.allCounters.size)
        assertEquals(
            22,
            blocks.mapNotNull { it.sectionId ?: it.anchorId }.distinct().size,
        )
    }

    @Test
    fun `toc contains every saved chapter link and every target resolves in anchor index`() {
        val toc = blocks.filterIsInstance<SirInteractiveBlock.TocBlock>().single()
        val links = toc.groups.flatMap { it.links }
        val expectedChapterSizes = listOf(9, 11)

        assertEquals(2, toc.groups.size)
        assertEquals(expectedChapterSizes, toc.groups.map { it.links.size })
        assertEquals(expectedChapterSizes.sum(), links.size)
        assertEquals(links.size, links.map { it.targetId }.distinct().size)

        links.forEach { link ->
            val index = SirInteractiveContentRepository.anchorIndexById[link.targetId]
            assertNotNull("TOC target has no block: ${link.targetId}", index)
            assertEquals(link.targetId, blocks[index!!].sectionId)
            assertTrue("TOC label must come from extracted content", link.label.isNotBlank())
        }
    }

    @Test
    fun `all section and anchor ids are unique and index lookup is stable`() {
        val ids = blocks.flatMap { block ->
            listOfNotNull(block.sectionId, block.anchorId)
        }
        assertEquals(ids.size, ids.distinct().size)
        assertEquals(ids.toSet(), SirInteractiveContentRepository.anchorIndexById.keys)

        blocks.forEachIndexed { index, block ->
            block.sectionId?.let { assertEquals(index, SirInteractiveContentRepository.anchorIndexById[it]) }
            block.anchorId?.let { assertEquals(index, SirInteractiveContentRepository.anchorIndexById[it]) }
        }
    }

    @Test
    fun `all counters are positive unique and embedded in real text blocks`() {
        val counters = SirInteractiveContentRepository.allCounters
        assertEquals(counters.size, counters.map { it.id }.distinct().size)
        assertTrue(counters.all { it.id.isNotBlank() && it.target > 0 && it.label.isNotBlank() })
        assertTrue(counters.any { it.target == 7 })
        assertTrue(counters.any { it.id == "salat3_nur" && it.target == 100 })
        assertTrue(counters.any { it.id == "salat1_tahiyya" && it.target == 3 })
        assertTrue(counters.any { it.id == "third3_hair" && it.target == 3 })

        val counterIdsInBlocks = blocks.flatMap(::inlineSegments)
            .filterIsInstance<SirInlineSegment.CounterSpan>()
            .map { it.id }
        assertEquals(counters.map { it.id }, counterIdsInBlocks)
    }

    @Test
    fun `footnote references return to their source and every content block is nonempty`() {
        val references = blocks.flatMap(::inlineSegments)
            .filterIsInstance<SirInlineSegment.FootnoteRefSpan>()
        val footnotes = blocks.filterIsInstance<SirInteractiveBlock.FootnoteBoxBlock>()

        assertEquals(1, references.size)
        assertEquals(1, footnotes.size)
        references.forEach { reference ->
            val target = blocks[SirexpectIndex(reference.targetId)] as SirInteractiveBlock.FootnoteBoxBlock
            assertEquals(reference.refId, target.refAnchorId)
            assertEquals(reference.targetId, target.anchorId)
            assertTrue(reference.label.isNotBlank())
        }
        assertFalse(footnotes.any { it.body.isBlank() || it.title.isBlank() || it.returnLabel.isBlank() })

        blocks.forEachIndexed { index, block ->
            if (block !is SirInteractiveBlock.ClosingOrnamentBlock) {
                assertTrue("Empty extracted block at index $index: ${block::class.simpleName}", allText(block).isNotBlank())
            }
            inlineSegments(block).forEach { segment ->
                when (segment) {
                    is SirInlineSegment.CounterSpan -> assertTrue(segment.target > 0)
                    is SirInlineSegment.FootnoteRefSpan -> assertTrue(segment.targetId in SirInteractiveContentRepository.anchorIndexById)
                    else -> Unit
                }
            }
        }
    }

    private fun SirexpectIndex(id: String): Int =
        SirInteractiveContentRepository.anchorIndexById[id]
            ?: error("Missing extracted anchor: $id")
}
