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
    DUAS,
    LAYLATUL_QADR,
    TAHAJJUD,
    WITR_HADITH,
    LAYLATUL_QADR_HADITH,
    TAHAJJUD_HADITH,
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
        AppScreen.CHOOSE_JUZ, AppScreen.PROGRESS, AppScreen.DUAS -> AppScreen.HOME
        // WITR keeps its pre-Duas-index name so a saved 0.3.1 "WITR" still
        // restores; its back target is now the Duas index (owner 2027-01-01).
        AppScreen.WITR, AppScreen.LAYLATUL_QADR, AppScreen.TAHAJJUD -> AppScreen.DUAS
        AppScreen.WITR_HADITH -> AppScreen.WITR
        AppScreen.LAYLATUL_QADR_HADITH -> AppScreen.LAYLATUL_QADR
        AppScreen.TAHAJJUD_HADITH -> AppScreen.TAHAJJUD
    }

    fun handlesSystemBack(screen: AppScreen): Boolean = backTarget(screen) != null
}
