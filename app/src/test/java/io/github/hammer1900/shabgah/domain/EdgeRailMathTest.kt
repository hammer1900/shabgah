package io.github.hammer1900.shabgah.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EdgeRailMathTest {
    @Test
    fun `every main page maps to its owning Juz interval`() {
        for (page in 1..JuzPages.PAGE_COUNT) {
            val range = JuzPages.forPage(page)
            val model = EdgeRailMath.forMainPage(page)
            assertEquals("p$page total", range.pageCount, model.totalPages)
            assertEquals("p$page index", page - range.firstPage, model.currentIndex)
            assertEquals("p$page ticks", range.pageCount - 1, model.tickFractions().size)
            assertTrue(model.segmentStartFraction >= 0f && model.segmentEndFraction <= 1f)
        }
    }

    @Test
    fun `shared boundary pages belong to the later Juz as page one`() {
        assertEquals(0, EdgeRailMath.forMainPage(62).currentIndex)
        assertEquals(4, JuzPages.forPage(62).juz)
        assertEquals(0, EdgeRailMath.forMainPage(121).currentIndex)
        assertEquals(7, JuzPages.forPage(121).juz)
        assertEquals(0, EdgeRailMath.forMainPage(201).currentIndex)
        assertEquals(11, JuzPages.forPage(201).juz)
        assertEquals(0, EdgeRailMath.forMainPage(502).currentIndex)
        assertEquals(26, JuzPages.forPage(502).juz)
        // The preceding pages are the last page of the previous Juz.
        assertEquals(JuzPages.forPage(61).pageCount - 1, EdgeRailMath.forMainPage(61).currentIndex)
        assertEquals(JuzPages.forPage(120).pageCount - 1, EdgeRailMath.forMainPage(120).currentIndex)
        assertEquals(JuzPages.forPage(200).pageCount - 1, EdgeRailMath.forMainPage(200).currentIndex)
        assertEquals(JuzPages.forPage(501).pageCount - 1, EdgeRailMath.forMainPage(501).currentIndex)
    }

    @Test
    fun `ticks and segment tile the rail without gaps or overlap`() {
        listOf(19, 20, 21, 23).forEach { total ->
            for (index in 0 until total) {
                val model = EdgeRailModel(totalPages = total, currentIndex = index)
                val ticks = model.tickFractions()
                assertEquals(total - 1, ticks.size)
                assertTrue(ticks.zipWithNext().all { (a, b) -> b > a })
                assertTrue(ticks.all { it > 0f && it < 1f })
                assertEquals(index.toFloat() / total, model.segmentStartFraction, 1e-6f)
                assertEquals(1f / total, model.segmentEndFraction - model.segmentStartFraction, 1e-6f)
                if (index + 1 < total) {
                    val next = EdgeRailModel(totalPages = total, currentIndex = index + 1)
                    assertEquals(model.segmentEndFraction, next.segmentStartFraction, 1e-6f)
                }
            }
            assertEquals(0f, EdgeRailModel(total, 0).segmentStartFraction, 1e-6f)
            assertEquals(1f, EdgeRailModel(total, total - 1).segmentEndFraction, 1e-6f)
        }
    }

    @Test
    fun `out of range pages clamp and Al-Kahf is a twelve page track`() {
        assertEquals(EdgeRailMath.forMainPage(1), EdgeRailMath.forMainPage(0))
        assertEquals(EdgeRailMath.forMainPage(604), EdgeRailMath.forMainPage(999))
        assertEquals(EdgeRailMath.forMainPage(604), EdgeRailMath.forTrack(ReadingTrack.MAIN, 604))

        for (page in AlKahfEngine.FIRST_PAGE..AlKahfEngine.LAST_PAGE) {
            val model = EdgeRailMath.forAlKahfPage(page)
            assertEquals(12, model.totalPages)
            assertEquals(page - AlKahfEngine.FIRST_PAGE, model.currentIndex)
            assertEquals(11, model.tickFractions().size)
        }
        assertEquals(0, EdgeRailMath.forAlKahfPage(292).currentIndex)
        assertEquals(11, EdgeRailMath.forAlKahfPage(305).currentIndex)
        assertEquals(
            EdgeRailMath.forAlKahfPage(300),
            EdgeRailMath.forTrack(ReadingTrack.AL_KAHF, 300),
        )
    }
}
