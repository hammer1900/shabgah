package io.github.hammer1900.shabgah.domain

/**
 * Reader dimmer mapping. The reader dims by drawing a pure-black overlay over
 * its content; 100% leaves content untouched and the 10% minimum caps the
 * overlay at ~90% black. Window/system brightness is never changed, so the
 * overlay can only darken the current adaptive/system brightness.
 */
object DimmerPolicy {
    const val MIN_FRACTION = 0.1f
    const val MAX_OVERLAY_ALPHA = 0.9f

    fun clamp(value: Float): Float = value.coerceIn(MIN_FRACTION, 1f)

    fun overlayAlpha(dimmer: Float): Float =
        (1f - dimmer.coerceIn(0f, 1f)).coerceIn(0f, MAX_OVERLAY_ALPHA)
}
