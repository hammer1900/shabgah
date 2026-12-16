package io.github.hammer1900.shabgah.domain

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.ceil

data class NightRow(
    val label: String,
    val pages: Int,
)

data class PlanSummary(
    val plan: KhatmPlan,
    val nightNumber: Int,
    val totalNights: Int,
    val nightsAfterTonight: Int,
    val pagesPerNight: Int?,
    val projectionText: String?,
)

data class ProgressSummary(
    val tonightPages: Int,
    val tonightAyat: Int,
    val placeText: String,
    val completedJuz: List<Int>,
    val lastSevenTotal: Int,
    val lastSevenAverage: Double,
    val lastSevenRows: List<NightRow>,
    val plan: PlanSummary,
)

object ProgressMath {
    private val monthYearFormatter = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH)

    fun placeText(page: Int): String {
        val range = JuzPages.forPage(page)
        val pageInJuz = page - range.firstPage + 1
        return "Juz ${range.juz}, page $pageInJuz of ${range.pageCount}"
    }

    fun completedJuz(state: AppState): List<Int> =
        JuzPages.ranges.filter { range ->
            (range.firstPage..range.lastPage).all { it in state.completedPages }
        }.map { it.juz }

    fun lastSevenRows(state: AppState, now: Instant, zone: ZoneId): List<NightRow> {
        val tonightDate = LocalDate.parse(nightKey(now, zone))
        return (0..6).map { offset ->
            val date = tonightDate.minusDays(offset.toLong())
            val pages = state.nights[date.toString()]?.pages ?: 0
            val label = when (offset) {
                0 -> "Tonight"
                1 -> "Last night"
                else -> "$offset nights ago"
            }
            NightRow(label, pages)
        }
    }

    fun averageText(average: Double): String {
        val whole = average.toLong().toDouble()
        return if (kotlin.math.abs(average - whole) < 1e-9) {
            whole.toLong().toString()
        } else {
            String.format(Locale.US, "%.1f", average).trimEnd('0').trimEnd('.')
        }
    }

    fun summarize(state: AppState, now: Instant, zone: ZoneId): ProgressSummary {
        val tonightKey = nightKey(now, zone)
        val tonight = state.nights[tonightKey] ?: NightCounts()
        val rows = lastSevenRows(state, now, zone)
        val total = rows.sumOf { it.pages }
        val average = total / 7.0
        val todayDate = LocalDate.parse(tonightKey)
        val remaining = (PageBitset.PAGE_COUNT - state.completedPages.count).coerceAtLeast(0)

        val totalNights = when (state.plan) {
            KhatmPlan.NONE -> 0
            KhatmPlan.THIRTY_NIGHTS -> 30
            KhatmPlan.SIXTY_NIGHTS -> 60
        }
        val startDate = state.planStartNight?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
            ?: todayDate
        val nightNumber = if (state.plan == KhatmPlan.NONE) 0 else {
            (ChronoUnit.DAYS.between(startDate, todayDate) + 1).toInt().coerceAtLeast(1)
        }
        val nightsAfter = if (state.plan == KhatmPlan.NONE) 0 else {
            (totalNights - nightNumber).coerceAtLeast(0)
        }
        val pagesPerNight = when {
            state.plan == KhatmPlan.NONE -> null
            remaining == 0 -> 0
            nightsAfter <= 0 -> null
            else -> ceil(remaining.toDouble() / nightsAfter.toDouble()).toInt()
        }

        val projectionText = when {
            remaining == 0 -> null
            average <= 0.0 -> "No recent pace"
            else -> {
                val nights = ceil(remaining / average).toLong()
                val finish = todayDate.plusDays(nights)
                val period = when (finish.dayOfMonth) {
                    in 1..10 -> "early"
                    in 11..20 -> "mid"
                    else -> "late"
                }
                "At your recent pace: around $period-${finish.format(monthYearFormatter)}"
            }
        }

        return ProgressSummary(
            tonightPages = tonight.pages,
            tonightAyat = tonight.ayat,
            placeText = placeText(state.place.page),
            completedJuz = completedJuz(state),
            lastSevenTotal = total,
            lastSevenAverage = average,
            lastSevenRows = rows,
            plan = PlanSummary(
                plan = state.plan,
                nightNumber = nightNumber,
                totalNights = totalNights,
                nightsAfterTonight = nightsAfter,
                pagesPerNight = pagesPerNight,
                projectionText = projectionText,
            ),
        )
    }

    fun selectPlan(state: AppState, plan: KhatmPlan, now: Instant, zone: ZoneId): AppState {
        if (state.plan == plan) return state
        return if (plan == KhatmPlan.NONE) {
            state.copy(plan = KhatmPlan.NONE, planStartNight = null)
        } else {
            state.copy(plan = plan, planStartNight = nightKey(now, zone))
        }
    }
}
