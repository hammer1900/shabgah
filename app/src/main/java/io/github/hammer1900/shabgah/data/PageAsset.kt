package io.github.hammer1900.shabgah.data

import io.github.hammer1900.shabgah.domain.AyahEnd
import io.github.hammer1900.shabgah.domain.ComposedPageText
import io.github.hammer1900.shabgah.domain.QuranScript
import io.github.hammer1900.shabgah.domain.composePageText
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

data class PageAsset(
    val schema: Int,
    val script: QuranScript,
    val page: Int,
    val juz: Int,
    val lines: List<String>,
    val ayahEnds: List<AyahEnd>,
) {
    val ayahCount: Int get() = ayahEnds.size

    /**
     * Verified basmalah (1:1) as rendered by page 1 of this script, taken
     * verbatim from the page asset's first ayah prefix. Null unless this is
     * page 1 with a valid first ayah end.
     */
    fun basmalah(): String? {
        if (page != 1) return null
        val end = ayahEnds.firstOrNull { it.surah == 1 && it.ayah == 1 } ?: return null
        val line = lines.getOrNull(end.line) ?: return null
        if (end.offset !in 1..line.length) return null
        return line.substring(0, end.offset).trim().ifEmpty { null }
    }

    fun compose(): ComposedPageText = composePageText(lines, ayahEnds) { _, ayah ->
        when (script) {
            QuranScript.UTHMANI -> ayahMarker(ayah)
            QuranScript.INDOPAK -> indopakAyahMarker(ayah)
        }
    }

    companion object {
        const val SCHEMA_VERSION = 2
        private val ARABIC_DIGITS = "٠١٢٣٤٥٦٧٨٩"

        fun ayahMarker(ayah: Int): String =
            "\uFD3F" + ayah.toString().map { ARABIC_DIGITS[it.digitToInt()] }.joinToString("") + "\uFD3E"

        /** KFGQPC Nastaleeq renders Arabic-Indic digits as its ayah medallion. */
        fun indopakAyahMarker(ayah: Int): String =
            ayah.toString().map { ARABIC_DIGITS[it.digitToInt()] }.joinToString("")

        fun parse(raw: String, expectedScript: QuranScript): PageAsset {
            val root = Json.parseToJsonElement(raw).jsonObject
            val schema = root.getValue("schema").jsonPrimitive.int
            require(schema == SCHEMA_VERSION) { "Unsupported page asset schema $schema" }
            val scriptName = root.getValue("script").jsonPrimitive.content
            val script = QuranScript.entries.firstOrNull { it.assetDir == scriptName }
                ?: throw IllegalArgumentException("Unknown page script")
            require(script == expectedScript) { "Page asset script $script does not match $expectedScript" }
            val page = root.getValue("page").jsonPrimitive.int
            val juz = root.getValue("juz").jsonPrimitive.int
            val lines = root.getValue("lines").jsonArray.map { it.jsonPrimitive.content }
            val ends = root.getValue("ayahEnds").jsonArray.map { element ->
                val obj = element.jsonObject
                AyahEnd(
                    surah = obj.getValue("surah").jsonPrimitive.int,
                    ayah = obj.getValue("ayah").jsonPrimitive.int,
                    line = obj.getValue("line").jsonPrimitive.int,
                    offset = obj.getValue("offset").jsonPrimitive.int,
                )
            }
            require(page in 1..604) { "Page out of range: $page" }
            require(juz in 1..30) { "Juz out of range: $juz" }
            require(lines.isNotEmpty()) { "Page $page has no lines" }
            return PageAsset(schema, script, page, juz, lines, ends)
        }
    }
}
