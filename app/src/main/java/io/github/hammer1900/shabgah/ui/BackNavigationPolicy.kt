package io.github.hammer1900.shabgah.ui

/** Destinations in the single-activity shell. */
enum class AppScreen {
    HOME,
    READER,
    AL_KAHF,
    CHOOSE_JUZ,
    PROGRESS,
    LICENCES,
    WITR,
    ABOUT,
}

/**
 * Pure routing rules for restoring a saved screen name and handling system back.
 * Unknown restored names fall back to Home; About and Licences form a small
 * detail chain from Home with no persisted origin.
 */
object BackNavigationPolicy {
    fun restore(savedName: String?): AppScreen =
        AppScreen.entries.firstOrNull { it.name == savedName } ?: AppScreen.HOME

    /** The screen system back should reveal, or null when the screen has no system-back target. */
    fun backTarget(screen: AppScreen): AppScreen? = when (screen) {
        AppScreen.HOME, AppScreen.READER, AppScreen.AL_KAHF -> null
        AppScreen.ABOUT -> AppScreen.HOME
        AppScreen.LICENCES -> AppScreen.ABOUT
        AppScreen.CHOOSE_JUZ, AppScreen.PROGRESS, AppScreen.WITR -> AppScreen.HOME
    }

    fun handlesSystemBack(screen: AppScreen): Boolean = backTarget(screen) != null
}
