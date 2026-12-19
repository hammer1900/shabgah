package io.github.hammer1900.shabgah.domain

/** Destination transition policy: calm opacity-only fade, instant when animations are off. */
object MotionPolicy {
    const val DESTINATION_TRANSITION_MS = 200

    fun transitionDurationMillis(animatorDurationScale: Float): Int =
        if (animatorDurationScale <= 0f) 0 else DESTINATION_TRANSITION_MS
}
