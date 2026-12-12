package com.example.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class DhikrCounterProgressTest {
    @Test
    fun `progress reflects zero partial and completed counts`() {
        assertEquals(0f, dhikrCounterProgress(0, 5), 0f)
        assertEquals(0.4f, dhikrCounterProgress(2, 5), 0.0001f)
        assertEquals(1f, dhikrCounterProgress(5, 5), 0f)
    }

    @Test
    fun `progress is clamped for invalid or over-completed values`() {
        assertEquals(0f, dhikrCounterProgress(3, 0), 0f)
        assertEquals(0f, dhikrCounterProgress(-1, 5), 0f)
        assertEquals(1f, dhikrCounterProgress(8, 5), 0f)
    }

    @Test
    fun `native dhikr reader animates circle and allows cards to grow`() {
        val source = listOf(
            File("src/main/java/com/example/ui/screens/NativeReaderPages.kt"),
            File("app/src/main/java/com/example/ui/screens/NativeReaderPages.kt"),
        ).first { it.exists() }.readText()

        assertTrue(source.contains("animateFloatAsState("))
        assertTrue(source.contains("sweepAngle = 360f * completionFraction"))
        val reader = source.substringAfter("internal fun DhikrSectionsNativePage(")
        val card = reader.substringAfter("itemsIndexed(visibleItems")
            .substringBefore("if (section.id.hasOpeningClosingAyahs())")
        assertTrue(reader.contains("LazyColumn("))
        assertTrue(card.contains(".heightIn(min = 480.dp)"))
        assertTrue(!card.contains(".fillParentMaxHeight()"))
        assertTrue(source.contains("enabled = remaining > 0"))
        assertTrue(source.contains("stateDescription = \"أُنجز"))
    }
}
