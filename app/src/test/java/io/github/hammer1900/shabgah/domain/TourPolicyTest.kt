package io.github.hammer1900.shabgah.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TourPolicyTest {
    @Test
    fun `tour starts on Continue only for a fresh unseen install`() {
        assertTrue(TourPolicy.shouldStartOnContinue(false))
        assertFalse(TourPolicy.shouldStartOnContinue(true))
        assertFalse(TourPolicy.shouldStartOnContinue(null))
    }

    @Test
    fun `regular Continue opens Reading mode on only once the tour has been seen`() {
        assertEquals(ContinueEntryDecision.WAIT, TourPolicy.continueEntryDecision(null))
        assertEquals(ContinueEntryDecision.START_TOUR, TourPolicy.continueEntryDecision(false))
        assertEquals(
            ContinueEntryDecision.OPEN_READING_MODE_ON,
            TourPolicy.continueEntryDecision(true),
        )
    }

    @Test
    fun `tour has eight ordered steps with an exit after finish`() {
        assertEquals(8, TourPolicy.STEP_COUNT)
        assertEquals(TourStep.entries.size, TourPolicy.STEP_COUNT)
        assertEquals(TourStep.MARK_HINT, TourPolicy.next(TourStep.MODE_ON_HINT))
        assertEquals(TourStep.MODE_OFF_HINT, TourPolicy.next(TourStep.MARK_HINT))
        assertEquals(TourStep.EDGE_RAIL_HINT, TourPolicy.next(TourStep.MODE_OFF_HINT))
        assertEquals(TourStep.SURAH_PICKER_HINT, TourPolicy.next(TourStep.EDGE_RAIL_HINT))
        assertEquals(TourStep.DISPLAY_HINT, TourPolicy.next(TourStep.SURAH_PICKER_HINT))
        assertEquals(TourStep.STATUS_BARS_HINT, TourPolicy.next(TourStep.DISPLAY_HINT))
        assertEquals(TourStep.FINISH, TourPolicy.next(TourStep.STATUS_BARS_HINT))
        assertNull(TourPolicy.next(TourStep.FINISH))
        assertTrue(TourPolicy.isLast(TourStep.FINISH))
        assertFalse(TourPolicy.isLast(TourStep.MODE_OFF_HINT))
        assertFalse(TourPolicy.isLast(TourStep.STATUS_BARS_HINT))
    }
}
