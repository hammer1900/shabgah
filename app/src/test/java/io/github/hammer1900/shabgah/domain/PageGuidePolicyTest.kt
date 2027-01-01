package io.github.hammer1900.shabgah.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PageGuidePolicyTest {
    @Test
    fun `seam mark shows on every page except the track last page`() {
        assertTrue(PageGuidePolicy.shouldShowSeamMark(1, ReadingTrack.MAIN, enabled = true))
        assertTrue(PageGuidePolicy.shouldShowSeamMark(603, ReadingTrack.MAIN, enabled = true))
        assertFalse(PageGuidePolicy.shouldShowSeamMark(604, ReadingTrack.MAIN, enabled = true))
        assertTrue(PageGuidePolicy.shouldShowSeamMark(293, ReadingTrack.AL_KAHF, enabled = true))
        assertTrue(PageGuidePolicy.shouldShowSeamMark(303, ReadingTrack.AL_KAHF, enabled = true))
        assertFalse(PageGuidePolicy.shouldShowSeamMark(304, ReadingTrack.AL_KAHF, enabled = true))
    }

    @Test
    fun `seam mark never shows when toggled off`() {
        assertFalse(PageGuidePolicy.shouldShowSeamMark(1, ReadingTrack.MAIN, enabled = false))
        assertFalse(PageGuidePolicy.shouldShowSeamMark(293, ReadingTrack.AL_KAHF, enabled = false))
        assertFalse(PageGuidePolicy.shouldShowSeamMark(603, ReadingTrack.MAIN, enabled = false))
    }
}
