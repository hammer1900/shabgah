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
    fun `reading mode toggle persists independently`() {
        val state = AppState()
        assertFalse(state.readingMode)
        val on = ReadingEngine.setReadingMode(state, true)
        assertTrue(on.readingMode)
        assertSame(on, ReadingEngine.setReadingMode(on, true))
        assertFalse(ReadingEngine.setReadingMode(on, false).readingMode)
    }

    @Test
    fun `continue entry force on keeps the persistent resume mark`() {
        val mark = EndMark(ReadingTrack.MAIN, 70, 4, 13)
        val state = AppState(place = Place(70, 10), readingMode = false, endMark = mark)
        val forced = ReadingEngine.setReadingMode(state, true)
        assertTrue(forced.readingMode)
        assertEquals(mark, forced.endMark)
        assertEquals(Place(70, 10), forced.place)
        // Toggling off mid-session, then forcing on again at the next
        // Continue, still never clears or consumes the mark.
        val again = ReadingEngine.setReadingMode(forced, true)
        assertEquals(mark, again.endMark)
        assertEquals(Place(70, 10), again.place)
    }

    @Test
    fun `marking a resume ayah requires reading mode switches it off and persists across saves`() {
        val on = AppState(readingMode = true, place = Place(70, 10))
        val mark = EndMark(ReadingTrack.MAIN, 70, 4, 13)
        val marked = ReadingEngine.setEndMark(on, mark)
        assertEquals(mark, marked.endMark)
        assertFalse(marked.readingMode)
        assertEquals(Place(70, 10), marked.place)
        assertTrue(marked.completedPages.isEmpty())
        assertTrue(marked.nights.isEmpty())

        // With reading mode off, a mark cannot be created, moved or cleared.
        val off = AppState(readingMode = false)
        assertSame(off, ReadingEngine.setEndMark(off, mark))
        assertSame(off, ReadingEngine.clearEndMark(off, ReadingTrack.MAIN))
        assertSame(marked, ReadingEngine.setEndMark(marked, mark))
        assertSame(marked, ReadingEngine.clearEndMark(marked, ReadingTrack.MAIN))

        // Turning reading mode on again lets the same marker clear the mark.
        val cleared = ReadingEngine.clearEndMark(marked.copy(readingMode = true), ReadingTrack.MAIN)
        assertEquals(null, cleared.endMark)
        assertTrue(cleared.readingMode)
        assertEquals(Place(70, 10), cleared.place)

        // A mark set away from the saved place clears back to the marked page.
        val far = ReadingEngine.setEndMark(AppState(readingMode = true, place = Place(20, 5)), mark)
        val clearedFar = ReadingEngine.clearEndMark(far.copy(readingMode = true), ReadingTrack.MAIN)
        assertEquals(Place(70, 0), clearedFar.place)

        // The persistent mark survives scroll saves and script switches.
        val moved = ReadingEngine.savePosition(marked, 70, 44)
        assertEquals(mark, moved.endMark)
        assertEquals(Place(70, 44), moved.place)
        val alKahfMark = EndMark(ReadingTrack.AL_KAHF, 300, 18, 10)
        val cross = AppState(alKahfEndMark = alKahfMark)
        assertEquals(alKahfMark, ReadingEngine.savePosition(cross, 70, 50).alKahfEndMark)
        assertEquals(alKahfMark, ReadingEngine.saveAlKahfPosition(cross, 300, 99).alKahfEndMark)
        assertEquals(mark, ReadingEngine.setScript(marked, QuranScript.UTHMANI).endMark)
        assertEquals(0, ReadingEngine.setScript(marked, QuranScript.UTHMANI).place.offset)
    }

    @Test
    fun `resume at end mark keeps mark writes place once and credits nothing`() {
        val mark = EndMark(ReadingTrack.MAIN, 70, 4, 13)
        val state = AppState(
            place = Place(70, 10),
            readingMode = false,
            endMark = mark,
            nights = mapOf("2026-12-15" to NightCounts(pages = 2, ayat = 12)),
        )
        val resumed = ReadingEngine.resumeAtEndMark(state, ReadingTrack.MAIN, 321)
        assertEquals(Place(70, 321), resumed.place)
        assertEquals(mark, resumed.endMark)
        assertEquals(state.nights, resumed.nights)
        assertTrue(resumed.completedPages.isEmpty())
        assertFalse(resumed.readingMode)

        // The mark is track-scoped: an Al-Kahf mark never moves main Continue.
        val alKahfMark = EndMark(ReadingTrack.AL_KAHF, 300, 18, 10)
        val alKahfState = AppState(place = Place(20, 5), alKahfEndMark = alKahfMark)
        assertSame(alKahfState, ReadingEngine.resumeAtEndMark(alKahfState, ReadingTrack.MAIN, 50))
        val resumedKahf = ReadingEngine.resumeAtEndMark(alKahfState, ReadingTrack.AL_KAHF, 50)
        assertEquals(Place(300, 50), resumedKahf.alKahfPlace)
        assertEquals(Place(20, 5), resumedKahf.place)
        assertEquals(alKahfMark, resumedKahf.alKahfEndMark)

        val mainMark = EndMark(ReadingTrack.MAIN, 70, 4, 13)
        val mainState = AppState(endMark = mainMark)
        assertSame(mainState, ReadingEngine.resumeAtEndMark(mainState, ReadingTrack.AL_KAHF, 50))
    }

    @Test
    fun `jump preserves the mark and new cycle clears it`() {
        val mainMark = EndMark(ReadingTrack.MAIN, 70, 4, 13)
        val jumped = ReadingEngine.jumpTo(AppState(endMark = mainMark), 82)
        assertEquals(Place(82, 0), jumped.place)
        assertEquals(mainMark, jumped.endMark)
        val alKahfMark = EndMark(ReadingTrack.AL_KAHF, 300, 18, 10)
        assertEquals(alKahfMark, ReadingEngine.jumpTo(AppState(alKahfEndMark = alKahfMark), 82).alKahfEndMark)
        val cycled = ReadingEngine.startNewCycle(
            AppState(endMark = mainMark, alKahfEndMark = alKahfMark),
        )
        assertEquals(null, cycled.endMark)
        assertEquals(null, cycled.alKahfEndMark)
        // Surah-picker jumps land on a non-zero ayah-1 offset without
        // crediting skipped pages or touching the Al-Kahf place.
        val surahJump = ReadingEngine.jumpTo(
            AppState(endMark = mainMark, alKahfPlace = Place(300, 44)),
            106,
            424,
        )
        assertEquals(Place(106, 424), surahJump.place)
        assertEquals(mainMark, surahJump.endMark)
        assertEquals(Place(300, 44), surahJump.alKahfPlace)
        assertTrue(surahJump.completedPages.isEmpty())
        assertTrue(surahJump.nights.isEmpty())
        val normalized = ReadingEngine.setEndMark(
            AppState(readingMode = true),
            EndMark(ReadingTrack.AL_KAHF, 293, 17, 105),
        )
        assertEquals(EndMark(ReadingTrack.AL_KAHF, 293, 18, 1), normalized.alKahfEndMark)
        assertEquals(null, normalized.endMark)
    }

    @Test
    fun `al kahf mark never steals the main resume mark`() {
        // Regression: with one shared mark field, marking an ayah in the
        // Al-Kahf track overwrote the main mark and main Continue lost its
        // pinned resume point. Each track now keeps its own mark (schema v6).
        val mainMark = EndMark(ReadingTrack.MAIN, 70, 4, 13)
        val kahfMark = EndMark(ReadingTrack.AL_KAHF, 300, 18, 10)
        val withMain = ReadingEngine.setEndMark(
            AppState(readingMode = true, place = Place(70, 10)),
            mainMark,
        )
        // Marking in Al-Kahf (reading mode back on) leaves the main mark alone.
        val withBoth = ReadingEngine.setEndMark(
            withMain.copy(readingMode = true, alKahfPlace = Place(300, 5)),
            kahfMark,
        )
        assertEquals(mainMark, withBoth.endMark)
        assertEquals(kahfMark, withBoth.alKahfEndMark)
        assertEquals(Place(70, 10), withBoth.place)
        // Main Continue still resumes at the main mark, not the Al-Kahf one.
        val resumedMain = ReadingEngine.resumeAtEndMark(withBoth, ReadingTrack.MAIN, 321)
        assertEquals(Place(70, 321), resumedMain.place)
        assertEquals(mainMark, resumedMain.endMark)
        // Al-Kahf entry resumes at its own mark and leaves main place alone.
        val resumedKahf = ReadingEngine.resumeAtEndMark(withBoth, ReadingTrack.AL_KAHF, 77)
        assertEquals(Place(300, 77), resumedKahf.alKahfPlace)
        assertEquals(Place(70, 10), resumedKahf.place)
        // Clearing the Al-Kahf mark does not clear the main mark.
        val clearedKahf = ReadingEngine.clearEndMark(
            withBoth.copy(readingMode = true),
            ReadingTrack.AL_KAHF,
        )
        assertEquals(null, clearedKahf.alKahfEndMark)
        assertEquals(mainMark, clearedKahf.endMark)
        // And setting a new main mark does not clear the Al-Kahf mark.
        val newMain = EndMark(ReadingTrack.MAIN, 82, 5, 1)
        val remarked = ReadingEngine.setEndMark(withBoth.copy(readingMode = true), newMain)
        assertEquals(newMain, remarked.endMark)
        assertEquals(kahfMark, remarked.alKahfEndMark)
    }

    @Test
    fun `text size and font persist independently of position`() {
        val state = AppState(place = Place(70, 50))
        assertEquals(28, ReadingEngine.setTextSize(state, 28).textSizeSp)
        assertEquals(TextSize.MAX_SP, ReadingEngine.setTextSize(state, 900).textSizeSp)
        val changed = ReadingEngine.setFont(state, MushafFont.SCHEHERAZADE)
        assertEquals(MushafFont.SCHEHERAZADE, changed.font)
        assertEquals(Place(70, 50), changed.place)
        assertEquals(Place(70, 50), ReadingEngine.setFont(state, MushafFont.KFGQPC_HAFS).place)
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
    fun `page guide setters change only their own flag`() {
        val base = AppState(
            place = Place(70, 1234),
            alKahfPlace = Place(295, 42),
            readingMode = true,
            endMark = EndMark(ReadingTrack.MAIN, 70, 4, 13),
        )
        val railOff = ReadingEngine.setShowEdgeRail(base, false)
        assertFalse(railOff.showEdgeRail)
        assertTrue(railOff.showPageEndMark)
        assertEquals(base.place, railOff.place)
        assertEquals(base.alKahfPlace, railOff.alKahfPlace)
        assertEquals(base.endMark, railOff.endMark)

        val markOff = ReadingEngine.setShowPageEndMark(base, false)
        assertTrue(markOff.showEdgeRail)
        assertFalse(markOff.showPageEndMark)

        // Survival: script switch and new cycle leave the flags alone
        // (flags ride copy(); only offsets/mark/plan change in those paths).
        val switched = ReadingEngine.setScript(markOff, QuranScript.UTHMANI)
        assertFalse(switched.showPageEndMark)
        assertTrue(switched.showEdgeRail)
        assertEquals(Place(70, 0), switched.place)
        val cycled = ReadingEngine.startNewCycle(markOff)
        assertFalse(cycled.showPageEndMark)
        assertTrue(cycled.showEdgeRail)
        assertEquals(base, ReadingEngine.setShowPageEndMark(markOff, true))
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
