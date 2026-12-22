package io.github.hammer1900.shabgah.domain

import java.io.File
import java.net.URI
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class SupportLinksTest {
    @Test
    fun `github link is the bare canonical repository url`() {
        val uri = URI(SupportLinks.GITHUB_REPOSITORY)
        assertEquals("https", uri.scheme)
        assertEquals("github.com", uri.host)
        assertEquals("/hammer1900/shabgah", uri.path)
        assertNull(uri.query)
        assertNull(uri.fragment)
        assertNull(uri.userInfo)
        assertEquals(-1, uri.port)
        assertEquals(SupportLinks.GITHUB_REPOSITORY, uri.toString())
    }

    @Test
    fun `discord link is the bare canonical invite url`() {
        val uri = URI(SupportLinks.DISCORD_INVITE)
        assertEquals("https", uri.scheme)
        assertEquals("discord.gg", uri.host)
        assertEquals("/C4tnfaMdmk", uri.path)
        assertNull(uri.query)
        assertNull(uri.fragment)
        assertNull(uri.userInfo)
        assertEquals(-1, uri.port)
        assertEquals(SupportLinks.DISCORD_INVITE, uri.toString())
    }

    @Test
    fun `fallback notice names no url or email address`() {
        assertFalse(SupportLinks.NO_BROWSER_APP.contains("http"))
        assertFalse(SupportLinks.NO_BROWSER_APP.contains("@"))
    }

    @Test
    fun `support urls live only in the support links helper`() {
        val root = File("src/main/java/io/github/hammer1900/shabgah")
        val files = root.walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .map { it.name }
            .toList()
        val withGithubRepo = root.walkTopDown()
            .filter { it.isFile && it.extension == "kt" && it.readText().contains("github.com/hammer1900/shabgah") }
            .map { it.name }
            .toList()
        val withDiscord = root.walkTopDown()
            .filter { it.isFile && it.extension == "kt" && it.readText().contains("discord.gg") }
            .map { it.name }
            .toList()
        assertEquals(listOf("SupportLinks.kt"), withGithubRepo)
        assertEquals(listOf("SupportLinks.kt"), withDiscord)
        assertEquals(1, files.count { it == "SupportLinks.kt" })
    }

    @Test
    fun `readme community links match the helper exactly`() {
        val readme = File("../README.md").readText()
        val githubOccurrences = Regex(Regex.escape(SupportLinks.GITHUB_REPOSITORY) + "(?=[)\\s\"])")
        assertEquals(1, githubOccurrences.findAll(readme).count())
        assertEquals(1, Regex(Regex.escape(SupportLinks.DISCORD_INVITE)).findAll(readme).count())
    }
}
