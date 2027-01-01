package io.github.hammer1900.shabgah.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BackNavigationPolicyTest {
    @Test
    fun `about returns home and licences returns about`() {
        assertEquals(AppScreen.HOME, BackNavigationPolicy.backTarget(AppScreen.ABOUT))
        assertEquals(AppScreen.ABOUT, BackNavigationPolicy.backTarget(AppScreen.LICENCES))
    }

    @Test
    fun `choose juz progress and duas return home`() {
        assertEquals(AppScreen.HOME, BackNavigationPolicy.backTarget(AppScreen.CHOOSE_JUZ))
        assertEquals(AppScreen.HOME, BackNavigationPolicy.backTarget(AppScreen.PROGRESS))
        assertEquals(AppScreen.HOME, BackNavigationPolicy.backTarget(AppScreen.DUAS))
    }

    @Test
    fun `dua details return to the duas index`() {
        assertEquals(AppScreen.DUAS, BackNavigationPolicy.backTarget(AppScreen.WITR))
        assertEquals(AppScreen.DUAS, BackNavigationPolicy.backTarget(AppScreen.LAYLATUL_QADR))
        assertEquals(AppScreen.DUAS, BackNavigationPolicy.backTarget(AppScreen.TAHAJJUD))
        assertTrue(BackNavigationPolicy.handlesSystemBack(AppScreen.WITR))
        assertTrue(BackNavigationPolicy.handlesSystemBack(AppScreen.LAYLATUL_QADR))
        assertTrue(BackNavigationPolicy.handlesSystemBack(AppScreen.TAHAJJUD))
        assertTrue(BackNavigationPolicy.handlesSystemBack(AppScreen.DUAS))
    }

    @Test
    fun `hadith screens return to their dua detail`() {
        assertEquals(AppScreen.WITR, BackNavigationPolicy.backTarget(AppScreen.WITR_HADITH))
        assertEquals(
            AppScreen.LAYLATUL_QADR,
            BackNavigationPolicy.backTarget(AppScreen.LAYLATUL_QADR_HADITH),
        )
        assertEquals(AppScreen.TAHAJJUD, BackNavigationPolicy.backTarget(AppScreen.TAHAJJUD_HADITH))
        assertTrue(BackNavigationPolicy.handlesSystemBack(AppScreen.WITR_HADITH))
        assertTrue(BackNavigationPolicy.handlesSystemBack(AppScreen.LAYLATUL_QADR_HADITH))
        assertTrue(BackNavigationPolicy.handlesSystemBack(AppScreen.TAHAJJUD_HADITH))
    }

    @Test
    fun `home reader and al kahf have no shell back target`() {
        assertNull(BackNavigationPolicy.backTarget(AppScreen.HOME))
        assertNull(BackNavigationPolicy.backTarget(AppScreen.READER))
        assertNull(BackNavigationPolicy.backTarget(AppScreen.AL_KAHF))
        assertFalse(BackNavigationPolicy.handlesSystemBack(AppScreen.HOME))
        assertFalse(BackNavigationPolicy.handlesSystemBack(AppScreen.READER))
        assertFalse(BackNavigationPolicy.handlesSystemBack(AppScreen.AL_KAHF))
        assertTrue(BackNavigationPolicy.handlesSystemBack(AppScreen.ABOUT))
        assertTrue(BackNavigationPolicy.handlesSystemBack(AppScreen.LICENCES))
    }

    @Test
    fun `restore accepts known names and falls back home for unknown or missing`() {
        assertEquals(AppScreen.WITR, BackNavigationPolicy.restore("WITR"))
        assertEquals(AppScreen.DUAS, BackNavigationPolicy.restore("DUAS"))
        assertEquals(AppScreen.ABOUT, BackNavigationPolicy.restore("ABOUT"))
        assertEquals(AppScreen.LICENCES, BackNavigationPolicy.restore("LICENCES"))
        assertEquals(AppScreen.HOME, BackNavigationPolicy.restore("NOT_A_SCREEN"))
        assertEquals(AppScreen.HOME, BackNavigationPolicy.restore(""))
        assertEquals(AppScreen.HOME, BackNavigationPolicy.restore(null))
    }
}
