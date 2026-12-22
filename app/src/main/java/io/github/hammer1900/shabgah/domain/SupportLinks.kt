package io.github.hammer1900.shabgah.domain

/**
 * Canonical outbound links for the quiet Support rows on About Shabgah.
 * Bare HTTPS URLs only: no query strings, fragments, refs or tracking params.
 * The app opens them externally via ACTION_VIEW and never renders them in UI.
 */
object SupportLinks {
    const val GITHUB_REPOSITORY = "https://github.com/hammer1900/shabgah"
    const val DISCORD_INVITE = "https://discord.gg/C4tnfaMdmk"
    const val NO_BROWSER_APP = "No browser found"
}
