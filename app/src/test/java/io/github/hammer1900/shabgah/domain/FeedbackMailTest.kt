package io.github.hammer1900.shabgah.domain

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class FeedbackMailTest {
    @Test
    fun `feedback mailto contains only the address and fixed subject`() {
        val uri = FeedbackMail.mailtoUri()
        assertEquals("mailto:ali84908@gmail.com?subject=Shabgah%20feedback", uri)
        assertFalse(uri.contains("body="))
        assertFalse(uri.contains("&"))
        assertFalse(FeedbackMail.NO_MAIL_APP.contains("@"))
    }

    @Test
    fun `feedback address exists only in the feedback helper`() {
        val root = File("src/main/java/io/github/hammer1900/shabgah")
        val filesWithAddress = root.walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .filter { it.readText().contains("ali84908") }
            .map { it.name }
            .toList()
        assertEquals(listOf("FeedbackMail.kt"), filesWithAddress)
    }
}
