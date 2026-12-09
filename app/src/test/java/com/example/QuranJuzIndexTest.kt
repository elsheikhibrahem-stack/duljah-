package com.example

import com.example.mushaf.model.QuranJuzIndex
import org.junit.Assert.assertEquals
import org.junit.Test

class QuranJuzIndexTest {
    @Test
    fun positionBeforeAndAtJuzBoundaryIsClassifiedCorrectly() {
        assertEquals(1, QuranJuzIndex.forPosition(2, 141))
        assertEquals(2, QuranJuzIndex.forPosition(2, 142))
        assertEquals(3, QuranJuzIndex.forPosition(2, 253))
        assertEquals(4, QuranJuzIndex.forPosition(3, 93))
        assertEquals(30, QuranJuzIndex.forPosition(78, 1))
        assertEquals(30, QuranJuzIndex.forPosition(114, 6))
    }

    @Test
    fun invalidPositionIsSafelyClampedToQuranRange() {
        assertEquals(1, QuranJuzIndex.forPosition(0, 0))
        assertEquals(30, QuranJuzIndex.forPosition(200, 1))
    }

    @Test
    fun allThirtyBoundariesAreOrderedAndUnique() {
        assertEquals((1..30).toList(), QuranJuzIndex.starts.map { it.juzNumber })
        assertEquals(30, QuranJuzIndex.starts.size)
    }
}
