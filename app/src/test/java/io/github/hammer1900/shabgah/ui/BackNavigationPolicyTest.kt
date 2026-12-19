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
    fun `choose juz progress and witr return home`() {
        assertEquals(AppScreen.HOME, BackNavigationPolicy.backTarget(AppScreen.CHOOSE_JUZ))
        assertEquals(AppScreen.HOME, BackNavigationPolicy.backTarget(AppScreen.PROGRESS))
        assertEquals(AppScreen.HOME, BackNavigationPolicy.backTarget(AppScreen.WITR))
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
        assertEquals(AppScreen.ABOUT, BackNavigationPolicy.restore("ABOUT"))
        assertEquals(AppScreen.LICENCES, BackNavigationPolicy.restore("LICENCES"))
        assertEquals(AppScreen.HOME, BackNavigationPolicy.restore("NOT_A_SCREEN"))
        assertEquals(AppScreen.HOME, BackNavigationPolicy.restore(""))
        assertEquals(AppScreen.HOME, BackNavigationPolicy.restore(null))
    }
}
