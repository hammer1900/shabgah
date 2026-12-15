package io.github.hammer1900.shabgah.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class JuzPagesTest {

    @Test
    fun `page table covers every page exactly once`() {
        assertEquals(JuzPages.PAGE_COUNT, JuzPages.ranges.sumOf { it.pageCount })

        var expectedFirstPage = 1
        JuzPages.ranges.forEach { range ->
            assertEquals(expectedFirstPage, range.firstPage)
            expectedFirstPage = range.lastPage + 1
        }
        assertEquals(JuzPages.PAGE_COUNT + 1, expectedFirstPage)
    }

    @Test
    fun `page counts match the corrected Madani table`() {
        assertEquals(21, JuzPages.range(1).pageCount)
        assertEquals(20, JuzPages.range(5).pageCount)
        assertEquals(19, JuzPages.range(6).pageCount)
        assertEquals(21, JuzPages.range(7).pageCount)
        assertEquals(19, JuzPages.range(10).pageCount)
        assertEquals(21, JuzPages.range(11).pageCount)
        assertEquals(20, JuzPages.range(25).pageCount)
        assertEquals(20, JuzPages.range(26).pageCount)
        assertEquals(23, JuzPages.range(30).pageCount)
    }

    @Test
    fun `shared pages belong to the later Juz`() {
        assertEquals(4, JuzPages.forPage(62).juz)
        assertEquals(7, JuzPages.forPage(121).juz)
        assertEquals(11, JuzPages.forPage(201).juz)
        assertEquals(26, JuzPages.forPage(502).juz)
    }

    @Test
    fun `canonical place is Juz four page nine of twenty`() {
        val range = JuzPages.forPage(70)
        assertEquals(4, range.juz)
        assertEquals(8, JuzPages.indexInJuz(70))
        assertEquals(11, JuzPages.pagesLeftInJuz(70))
    }
}
