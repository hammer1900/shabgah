package io.github.hammer1900.shabgah.domain

import java.time.Instant
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressMathTest {
    private val now = Instant.parse("2026-12-15T20:00:00Z")
    private val utc = ZoneOffset.UTC

    private fun canonicalState(): AppState = AppState(
        place = Place(70, 0),
        completedPages = PageBitset.ofPages((1..69).toList()),
        textSizeSp = 30,
        nights = mapOf(
            "2026-12-15" to NightCounts(8, 62),
            "2026-12-14" to NightCounts(6, 0),
            "2026-12-13" to NightCounts(7, 0),
            "2026-12-12" to NightCounts(0, 0),
            "2026-12-11" to NightCounts(9, 0),
            "2026-12-10" to NightCounts(5, 0),
            "2026-12-09" to NightCounts(7, 0),
        ),
        plan = KhatmPlan.THIRTY_NIGHTS,
        planStartNight = "2026-12-04",
    )

    @Test
    fun `canonical sample matches locked progress figures`() {
        val summary = ProgressMath.summarize(canonicalState(), now, utc)
        assertEquals(8, summary.tonightPages)
        assertEquals(62, summary.tonightAyat)
        assertEquals("Juz 4, page 9 of 20", summary.placeText)
        assertEquals(listOf(1, 2, 3), summary.completedJuz)
        assertEquals(42, summary.lastSevenTotal)
        assertEquals(6.0, summary.lastSevenAverage, 1e-9)
        assertEquals(
            listOf(
                NightRow("Tonight", 8),
                NightRow("Last night", 6),
                NightRow("2 nights ago", 7),
                NightRow("3 nights ago", 0),
                NightRow("4 nights ago", 9),
                NightRow("5 nights ago", 5),
                NightRow("6 nights ago", 7),
            ),
            summary.lastSevenRows,
        )
        assertEquals(KhatmPlan.THIRTY_NIGHTS, summary.plan.plan)
        assertEquals(12, summary.plan.nightNumber)
        assertEquals(30, summary.plan.totalNights)
        assertEquals(18, summary.plan.nightsAfterTonight)
        assertEquals(30, summary.plan.pagesPerNight)
        assertEquals(
            "At your recent pace: around mid-March 2027",
            summary.plan.projectionText,
        )
        assertEquals("6", ProgressMath.averageText(summary.lastSevenAverage))
    }

    @Test
    fun `zero recent pace is plain and has no projected date`() {
        val state = AppState(place = Place(1, 0))
        val summary = ProgressMath.summarize(state, now, utc)
        assertEquals(0, summary.tonightPages)
        assertEquals(0, summary.tonightAyat)
        assertTrue(summary.completedJuz.isEmpty())
        assertEquals(0.0, summary.lastSevenAverage, 1e-9)
        assertEquals("No recent pace", summary.plan.projectionText)
        assertEquals(KhatmPlan.NONE, summary.plan.plan)
        assertNull(summary.plan.pagesPerNight)
    }

    @Test
    fun `select plan restarts night count on switch and no plan clears start`() {
        val start = AppState(place = Place(70, 1))
        val thirty = ProgressMath.selectPlan(start, KhatmPlan.THIRTY_NIGHTS, now, utc)
        assertEquals(KhatmPlan.THIRTY_NIGHTS, thirty.plan)
        assertEquals("2026-12-15", thirty.planStartNight)
        assertEquals(Place(70, 1), thirty.place)
        assertTrue(thirty.nights.isEmpty())
        assertSame(thirty, ProgressMath.selectPlan(thirty, KhatmPlan.THIRTY_NIGHTS, now, utc))

        val later = Instant.parse("2026-12-20T22:00:00Z")
        val sixty = ProgressMath.selectPlan(thirty, KhatmPlan.SIXTY_NIGHTS, later, utc)
        assertEquals(KhatmPlan.SIXTY_NIGHTS, sixty.plan)
        assertEquals("2026-12-20", sixty.planStartNight)

        val none = ProgressMath.selectPlan(sixty, KhatmPlan.NONE, later, utc)
        assertEquals(KhatmPlan.NONE, none.plan)
        assertNull(none.planStartNight)
    }

    @Test
    fun `completed Juz requires every page and average formats cleanly`() {
        val onlyPart = AppState(completedPages = PageBitset.ofPages((1..60).toList()))
        assertEquals(listOf(1, 2), ProgressMath.completedJuz(onlyPart))
        val firstJuz = AppState(completedPages = PageBitset.ofPages((1..21).toList()))
        assertEquals(listOf(1), ProgressMath.completedJuz(firstJuz))
        assertEquals("5.7", ProgressMath.averageText(5.7))
        assertEquals("10", ProgressMath.averageText(10.0))
        assertEquals("1", ProgressMath.averageText(1.0))
    }
}
