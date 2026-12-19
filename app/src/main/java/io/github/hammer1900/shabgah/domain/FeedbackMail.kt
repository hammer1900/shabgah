package io.github.hammer1900.shabgah.domain

import java.net.URLEncoder

/**
 * User-initiated feedback handoff to the phone's mail app.
 * The address lives only here so it can never leak into visible UI text,
 * accessibility labels, dialogs, notices or logs.
 */
object FeedbackMail {
    private const val ADDRESS = "ali84908@gmail.com"
    const val SUBJECT = "Shabgah feedback"
    const val NO_MAIL_APP = "No email app found"

    fun mailtoUri(): String =
        "mailto:$ADDRESS?subject=" + URLEncoder.encode(SUBJECT, "UTF-8").replace("+", "%20")
}
