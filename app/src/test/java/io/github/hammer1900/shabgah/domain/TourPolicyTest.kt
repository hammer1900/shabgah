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
    fun `tour has four ordered steps with an exit after finish`() {
        assertEquals(4, TourPolicy.STEP_COUNT)
        assertEquals(TourStep.MARK_HINT, TourPolicy.next(TourStep.MODE_ON_HINT))
        assertEquals(TourStep.MODE_OFF_HINT, TourPolicy.next(TourStep.MARK_HINT))
        assertEquals(TourStep.FINISH, TourPolicy.next(TourStep.MODE_OFF_HINT))
        assertNull(TourPolicy.next(TourStep.FINISH))
        assertTrue(TourPolicy.isLast(TourStep.FINISH))
        assertFalse(TourPolicy.isLast(TourStep.MODE_OFF_HINT))
    }
}
