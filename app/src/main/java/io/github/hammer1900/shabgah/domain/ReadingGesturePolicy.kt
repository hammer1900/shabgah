package io.github.hammer1900.shabgah.domain

import kotlin.math.abs

/**
 * Pure threshold for reading-mode long-swipe rejection. Values are expressed
 * as a fraction of the scroll viewport so the rule scales with the viewport.
 * Reading mode already disables inertial fling, so only dragged distance is
 * gated; velocity is not part of the rule.
 */
object ReadingGesturePolicy {
    const val MAX_DRAG_VIEWPORT_FRACTION = 0.45f

    fun maxDragDp(viewportHeightDp: Float): Float =
        viewportHeightDp.coerceAtLeast(0f) * MAX_DRAG_VIEWPORT_FRACTION

    fun isRejected(
        dragDp: Float,
        viewportHeightDp: Float,
    ): Boolean {
        if (viewportHeightDp <= 0f) return false
        return abs(dragDp) > maxDragDp(viewportHeightDp)
    }
}
