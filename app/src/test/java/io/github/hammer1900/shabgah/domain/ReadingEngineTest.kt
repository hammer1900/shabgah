package io.github.hammer1900.shabgah.domain

import java.time.Instant
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class ReadingEngineTest {
    private val now = Instant.parse("2026-12-15T20:00:00Z")
    private val utc = ZoneOffset.UTC

    @Test
    fun `save position and jump are separate from counting`() {
        val start = AppState()
        val moved = ReadingEngine.savePosition(start, 70, 1234)
        assertEquals(Place(70, 1234), moved.place)
        assertTrue(moved.completedPages.isEmpty())
        assertTrue(moved.nights.isEmpty())

        val jumped = ReadingEngine.jumpTo(start, 82)
        assertEquals(Place(82, 0), jumped.place)
        assertTrue(jumped.completedPages.isEmpty())
        assertTrue(jumped.nights.isEmpty())
    }

    @Test
    fun `advance reading completes passed pages atomically with ayat`() {
        val start = AppState(place = Place(62, 0))
        val next = ReadingEngine.advanceReading(
            app = start,
            completed = listOf(62 to 9, 63 to 7),
            newPage = 64,
            newOffset = 500,
            now = now,
            zone = utc,
        )
        assertEquals(Place(64, 500), next.place)
        assertEquals(2, next.completedPages.count)
        assertTrue(62 in next.completedPages)
        assertTrue(63 in next.completedPages)
        assertFalse(61 in next.completedPages)
        assertEquals(NightCounts(pages = 2, ayat = 16), next.nights["2026-12-15"])
        assertFalse(next.khatmLatched)
    }

    @Test
    fun `re-read counts toward tonight but not duplicate unique pages`() {
        val start = AppState(
            completedPages = PageBitset.ofPages(listOf(62)),
            nights = mapOf("2026-12-15" to NightCounts(pages = 1, ayat = 9)),
        )
        val next = ReadingEngine.advanceReading(
            app = start,
            completed = listOf(62 to 9),
            newPage = 63,
            newOffset = 0,
            now = now,
            zone = utc,
        )
        assertEquals(1, next.completedPages.count)
        assertEquals(NightCounts(pages = 2, ayat = 18), next.nights["2026-12-15"])
    }

    @Test
    fun `completing all unique pages latches khatm once and new cycle resets`() {
        val almost = AppState(
            place = Place(604, 0),
            completedPages = PageBitset.ofPages((1..603).toList()),
            nights = mapOf("2026-12-14" to NightCounts(pages = 5, ayat = 40)),
            plan = KhatmPlan.THIRTY_NIGHTS,
            planStartNight = "2026-12-04",
        )
        val done = ReadingEngine.advanceReading(
            app = almost,
            completed = listOf(604 to 4),
            newPage = 604,
            newOffset = 0,
            now = now,
            zone = utc,
        )
        assertTrue(done.khatmLatched)
        assertEquals(604, done.completedPages.count)
        assertEquals(NightCounts(pages = 1, ayat = 4), done.nights["2026-12-15"])

        val fresh = ReadingEngine.startNewCycle(done)
        assertEquals(Place(1, 0), fresh.place)
        assertTrue(fresh.completedPages.isEmpty())
        assertFalse(fresh.khatmLatched)
        assertEquals(KhatmPlan.NONE, fresh.plan)
        assertEquals(null, fresh.planStartNight)
        assertEquals(done.nights, fresh.nights)
    }

    @Test
    fun `text size and font persist independently of position`() {
        val state = AppState(place = Place(70, 50))
        assertEquals(28, ReadingEngine.setTextSize(state, 28).textSizeSp)
        assertEquals(TextSize.MAX_SP, ReadingEngine.setTextSize(state, 900).textSizeSp)
        assertEquals(MushafFont.SCHEHERAZADE, ReadingEngine.setFont(state, MushafFont.SCHEHERAZADE).font)
        assertEquals(Place(70, 50), ReadingEngine.setFont(state, MushafFont.AMIRI_QURAN).place)
        assertSame(state, ReadingEngine.setFont(state, MushafFont.DEFAULT))
    }

    @Test
    fun `al kahf position save never touches main place or totals`() {
        val start = AppState(place = Place(70, 10))
        val next = ReadingEngine.saveAlKahfPosition(start, 295, 77)
        assertEquals(Place(70, 10), next.place)
        assertEquals(Place(295, 77), next.alKahfPlace)
        assertTrue(next.completedPages.isEmpty())
        assertTrue(next.nights.isEmpty())
        assertEquals(304, ReadingEngine.saveAlKahfPosition(start, 999, 0).alKahfPlace.page)
    }

    @Test
    fun `set script keeps both pages, resets offsets and preserves history`() {
        val state = AppState(
            place = Place(70, 1234),
            alKahfPlace = Place(295, 42),
            completedPages = PageBitset.ofPages(listOf(1, 62, 70)),
            khatmLatched = false,
            textSizeSp = 28,
            font = MushafFont.SCHEHERAZADE,
            script = QuranScript.UTHMANI,
            nights = mapOf("2026-12-15" to NightCounts(pages = 8, ayat = 62)),
            plan = KhatmPlan.THIRTY_NIGHTS,
            planStartNight = "2026-12-04",
        )
        val switched = ReadingEngine.setScript(state, QuranScript.INDOPAK)
        assertEquals(QuranScript.INDOPAK, switched.script)
        assertEquals(Place(70, 0), switched.place)
        assertEquals(Place(295, 0), switched.alKahfPlace)
        assertEquals(state.completedPages, switched.completedPages)
        assertEquals(state.nights, switched.nights)
        assertEquals(state.plan, switched.plan)
        assertEquals(state.planStartNight, switched.planStartNight)
        assertEquals(state.textSizeSp, switched.textSizeSp)
        assertEquals(state.font, switched.font)
        assertEquals(state.khatmLatched, switched.khatmLatched)
        assertSame(state, ReadingEngine.setScript(state, QuranScript.UTHMANI))
    }

    @Test
    fun `set script while khatm complete and al kahf active keeps latch and counts`() {
        val state = AppState(
            place = Place(604, 88),
            alKahfPlace = Place(300, 15),
            completedPages = PageBitset.ofPages((1..604).toList()),
            khatmLatched = true,
            script = QuranScript.UTHMANI,
        )
        val switched = ReadingEngine.setScript(state, QuranScript.INDOPAK)
        assertTrue(switched.khatmLatched)
        assertEquals(604, switched.completedPages.count)
        assertEquals(Place(604, 0), switched.place)
        assertEquals(Place(300, 0), switched.alKahfPlace)
    }
}
