package io.github.hammer1900.shabgah.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PoliciesTest {
    @Test
    fun `dimmer overlay mapping only darkens and caps at 90 percent`() {
        assertEquals(0f, DimmerPolicy.overlayAlpha(1f), 0.0001f)
        assertEquals(0.9f, DimmerPolicy.overlayAlpha(0.1f), 0.0001f)
        assertEquals(0.5f, DimmerPolicy.overlayAlpha(0.5f), 0.0001f)
        assertEquals(0.9f, DimmerPolicy.overlayAlpha(0f), 0.0001f)
        assertEquals(0.9f, DimmerPolicy.overlayAlpha(-2f), 0.0001f)
        assertEquals(0f, DimmerPolicy.overlayAlpha(2f), 0.0001f)
        assertEquals(0.1f, DimmerPolicy.clamp(0f), 0.0001f)
        assertEquals(1f, DimmerPolicy.clamp(5f), 0.0001f)
        assertEquals(0.4f, DimmerPolicy.clamp(0.4f), 0.0001f)
    }

    @Test
    fun `destination transition is 200ms unless animations are off`() {
        assertEquals(200, MotionPolicy.transitionDurationMillis(1f))
        assertEquals(200, MotionPolicy.transitionDurationMillis(0.5f))
        assertEquals(0, MotionPolicy.transitionDurationMillis(0f))
        assertEquals(0, MotionPolicy.transitionDurationMillis(-1f))
    }

    @Test
    fun `witr qunoot constant preserves the supplied arabic codepoints`() {
        val text = WitrText.QUNOOT
        assertEquals(
            "اللَّهُمَّ اهْدِنِي فِيمَنْ هَدَيْتَ، وَعَافِنِي فِيمَنْ عَافَيْتَ، وَتَوَلَّنِي فِيمَنْ تَوَلَّيْتَ، وَبَارِكْ لِي فِيمَا أَعْطَيْتَ، وَقِنِي شَرَّ مَا قَضَيْتَ، إِنَّكَ تَقْضِي وَلَا يُقْضَى عَلَيْكَ، وَإِنَّهُ لَا يَذِلُّ مَنْ وَالَيْتَ، وَلَا يَعِزُّ مَنْ عَادَيْتَ، تَبَارَكْتَ رَبَّنَا وَتَعَالَيْتَ.",
            text,
        )
        assertTrue("${WitrText.QUNOOT}".trim() == text)
        assertFalse(text.contains('\u200E'))
        assertFalse(text.contains('\u200F'))
        assertFalse(text.contains('\u0640'))
        assertFalse(text.contains('\n'))
        assertEquals(8, text.count { it == '\u060C' })
        assertEquals(1, text.count { it == '.' })
        assertTrue(text.endsWith("."))
        assertTrue(text.startsWith("اللَّهُمَّ"))
    }

    @Test
    fun `al kahf end mark normalization only touches the clipped 293 isra tail`() {
        val israMark = EndMark(ReadingTrack.AL_KAHF, 293, 17, 105)
        assertEquals(
            EndMark(ReadingTrack.AL_KAHF, 293, 18, 1),
            AlKahfEngine.normalizeEndMark(israMark),
        )
        val mainMark = EndMark(ReadingTrack.MAIN, 293, 17, 105)
        assertEquals(mainMark, AlKahfEngine.normalizeEndMark(mainMark))
        val otherPage = EndMark(ReadingTrack.AL_KAHF, 294, 18, 5)
        assertEquals(otherPage, AlKahfEngine.normalizeEndMark(otherPage))
        val kahfMark = EndMark(ReadingTrack.AL_KAHF, 293, 18, 3)
        assertEquals(kahfMark, AlKahfEngine.normalizeEndMark(kahfMark))
    }
}
