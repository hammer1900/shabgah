package io.github.hammer1900.shabgah.data

import io.github.hammer1900.shabgah.domain.AyahEnd
import io.github.hammer1900.shabgah.domain.ComposedPageText
import io.github.hammer1900.shabgah.domain.composePageText
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

data class PageAsset(
    val schema: Int,
    val page: Int,
    val juz: Int,
    val lines: List<String>,
    val ayahEnds: List<AyahEnd>,
) {
    val ayahCount: Int get() = ayahEnds.size

    fun compose(): ComposedPageText = composePageText(lines, ayahEnds) { _, ayah ->
        ayahMarker(ayah)
    }

    companion object {
        private val ARABIC_DIGITS = "٠١٢٣٤٥٦٧٨٩"

        fun ayahMarker(ayah: Int): String =
            "\uFD3F" + ayah.toString().map { ARABIC_DIGITS[it.digitToInt()] }.joinToString("") + "\uFD3E"

        fun parse(raw: String): PageAsset {
            val root = Json.parseToJsonElement(raw).jsonObject
            val schema = root.getValue("schema").jsonPrimitive.int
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
            require(schema == 1) { "Unsupported page asset schema $schema" }
            require(page in 1..604) { "Page out of range: $page" }
            require(juz in 1..30) { "Juz out of range: $juz" }
            require(lines.isNotEmpty()) { "Page $page has no lines" }
            return PageAsset(schema, page, juz, lines, ends)
        }
    }
}
