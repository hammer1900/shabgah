package io.github.hammer1900.shabgah.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PageTextTest {
    @Test
    fun `composePageText flows lines with spaces and inserts markers`() {
        val composed = composePageText(
            lines = listOf("abc def", "ghi"),
            ayahEnds = listOf(
                AyahEnd(1, 1, 0, 3),
                AyahEnd(1, 2, 0, 7),
                AyahEnd(1, 3, 1, 3),
            ),
            marker = { s, a -> "<$s:$a>" },
        )
        assertEquals("abc <1:1> def <1:2> ghi <1:3>", composed.text)
        assertFalse(composed.text.contains("\n"))
        assertEquals(3, composed.markers.size)
        val first = composed.markers[0]
        assertEquals(1, first.surah)
        assertEquals(1, first.ayah)
        assertEquals("<1:1>", composed.text.substring(first.start, first.end))
        assertEquals(0, first.textStart)
        val second = composed.markers[1]
        assertEquals("<1:2>", composed.text.substring(second.start, second.end))
        assertEquals(10, second.textStart)
        assertEquals("ghi <1:3>", composed.text.substring(second.end).trim())
    }

    @Test
    fun `reading gesture policy rejects drags beyond 45 percent of viewport`() {
        assertEquals(351f, ReadingGesturePolicy.maxDragDp(780f), 0.001f)
        // Short/medium controlled drags pass, including landscape-sized viewports.
        assertFalse(ReadingGesturePolicy.isRejected(60f, 780f))
        assertFalse(ReadingGesturePolicy.isRejected(60f, 360f))
        assertFalse(ReadingGesturePolicy.isRejected(150f, 360f))
        // Exact 45% boundary is accepted; beyond it, either direction, is rejected.
        assertFalse(ReadingGesturePolicy.isRejected(351f, 780f))
        assertTrue(ReadingGesturePolicy.isRejected(351.1f, 780f))
        assertTrue(ReadingGesturePolicy.isRejected(-352f, 780f))
        assertFalse(ReadingGesturePolicy.isRejected(0f, 0f))
        assertFalse(ReadingGesturePolicy.isRejected(100f, 0f))
    }

    @Test
    fun `page bitset hex roundtrip and all pages`() {
        val bits = PageBitset.ofPages(listOf(1, 2, 62, 293, 304, 604))
        assertEquals(6, bits.count)
        assertTrue(1 in bits)
        assertTrue(604 in bits)
        assertFalse(3 in bits)
        val hex = bits.toHex()
        assertEquals(160, hex.length)
        assertEquals(bits, PageBitset.fromHex(hex))
        assertTrue(PageBitset.ofPages((1..604).toList()).allCompleted())
        assertEquals(604, PageBitset.ofPages((1..604).toList()).count)
        assertEquals(PageBitset.empty(), PageBitset.empty())
    }

    @Test
    fun `text size clamps and snaps to step`() {
        assertEquals(TextSize.MIN_SP, TextSize.clamp(1))
        assertEquals(TextSize.MAX_SP, TextSize.clamp(999))
        assertEquals(32, TextSize.clamp(31))
        assertEquals(30, TextSize.clamp(30))
        assertEquals(MushafFont.DEFAULT, MushafFont.fromName("unknown"))
        assertEquals(MushafFont.KFGQPC_HAFS, MushafFont.fromName("NOTO_NASKH"))
        assertEquals(MushafFont.KFGQPC_HAFS, MushafFont.fromName("KFGQPC_HAFS"))
        assertEquals(MushafFont.SCHEHERAZADE, MushafFont.fromName("SCHEHERAZADE"))
        MushafFont.entries.forEach { assertEquals(it, MushafFont.fromName(it.name)) }
        assertEquals(MushafFont.DEFAULT, MushafFont.fromName("AMIRI_QURAN"))
        assertEquals(MushafFont.KFGQPC_HAFS, MushafFont.DEFAULT)
    }

    @Test
    fun `al kahf page helpers and clamps`() {
        assertEquals(1, AlKahfEngine.pageIndex(293))
        assertEquals(12, AlKahfEngine.pageIndex(304))
        assertEquals(9, AlKahfEngine.pagesLeft(295))
        assertEquals(293, AlKahfEngine.clampPage(1))
        assertEquals(304, AlKahfEngine.clampPage(999))
        assertEquals(QuranScript.INDOPAK, QuranScript.DEFAULT)
        assertEquals(QuranScript.UTHMANI, QuranScript.fromName("UTHMANI"))
        assertEquals(null, QuranScript.fromName("unknown"))
        assertEquals("indopak", QuranScript.INDOPAK.assetDir)
    }
}
