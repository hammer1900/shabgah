package io.github.hammer1900.shabgah.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CreditsScreen(
    onBack: () -> Unit,
) {
    val uriHandler = LocalUriHandler.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Tokens.Ground)
            .safeDrawingPadding(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 32.dp),
        ) {
            ScreenHeader(title = "Sources & credits", backLabel = "Progress", onBack = onBack)
            ScreenTitle("Sources & credits")
            Spacer(Modifier.height(8.dp))
            Column(
                modifier = Modifier.padding(horizontal = 24.dp),
            ) {
                CreditSection(
                    title = "Tanzil Quran Text",
                    lines = listOf(
                        "Copyright (C) 2007-2026 Tanzil Project",
                        "License: Creative Commons Attribution 3.0. The Uthmani Arabic text is used verbatim; Shabgah adds only typographic ayah markers.",
                    ),
                )
                Spacer(Modifier.height(6.dp))
                LinkText("https://tanzil.net/") { uriHandler.openUri("https://tanzil.net/") }

                Spacer(Modifier.height(22.dp))
                CreditSection(
                    title = "Quranpedia — Hafs Nastaliq text",
                    lines = listOf(
                        "Indo-Pak Quran text (KFGQPC Hafs Nastaliq), 114 surahs, 6,236 ayat. Dump version 2026-12-16.",
                        "Used verbatim. Shabgah adds only the documented basmalah prefix at surah openings and its own ayah markers.",
                        "Licence: free to use in apps; Quranpedia.net is credited with its link and dump version. Data is provided as-is and is continuously corrected upstream.",
                    ),
                )
                Spacer(Modifier.height(6.dp))
                LinkText("https://quranpedia.net/") { uriHandler.openUri("https://quranpedia.net/") }

                Spacer(Modifier.height(22.dp))
                CreditSection(
                    title = "quran-meta",
                    lines = listOf(
                        "Page and Juz boundaries for the 604-page Madani mushaf.",
                        "License: MIT License. Pinned commit a7b9fd09792aa290b8c706c1310ff5a02c528842.",
                    ),
                )
                Spacer(Modifier.height(6.dp))
                LinkText("https://github.com/quran-center/quran-meta") {
                    uriHandler.openUri("https://github.com/quran-center/quran-meta")
                }

                Spacer(Modifier.height(22.dp))
                CreditSection(
                    title = "Arabic fonts",
                    lines = listOf(
                        "KFGQPC Nastaleeq (Indo-Pak default) — Copyright (c) 2010 King Fahd Glorious Quran Printing Complex (KFGQPC). Embedded EULA permits free use, copying and distribution of the unmodified font; shipped unmodified and unsubsetted.",
                        "Noto Naskh Arabic (Uthmani) — Copyright 2019-2020 Google LLC. License: SIL Open Font License 1.1.",
                        "Amiri Quran (Uthmani) — Copyright 2010-2022 The Amiri Project Authors. License: SIL Open Font License 1.1.",
                        "Scheherazade New (Uthmani) — Copyright 1994-2026 SIL Global. License: SIL Open Font License 1.1.",
                    ),
                )
                Spacer(Modifier.height(6.dp))
                LinkText("http://fonts.qurancomplex.gov.sa/") {
                    uriHandler.openUri("http://fonts.qurancomplex.gov.sa/")
                }
                Spacer(Modifier.height(4.dp))
                LinkText("https://www.amirifont.org/") {
                    uriHandler.openUri("https://www.amirifont.org/")
                }

                Spacer(Modifier.height(22.dp))
                CreditSection(
                    title = "Page layout",
                    lines = listOf(
                        "Page, Juz and ayah boundaries follow the standard 604-page Madani mushaf for both Indo-Pak and Uthmani scripts. Text is flowed naturally on your device; stored line breaks are layout metadata only and are not a claim of exact printed KFGQPC line positions.",
                        "Full licence texts are included with this app.",
                    ),
                )
            }
        }
    }
}

@Composable
private fun CreditSection(
    title: String,
    lines: List<String>,
) {
    Text(
        text = title,
        color = Tokens.TextPrimary,
        fontSize = 17.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.SemiBold,
    )
    Spacer(Modifier.height(4.dp))
    lines.forEach { line ->
        Text(
            text = line,
            color = Tokens.TextSecondary,
            fontSize = 14.sp,
            lineHeight = 21.sp,
        )
        Spacer(Modifier.height(4.dp))
    }
}

@Composable
private fun LinkText(
    text: String,
    onClick: () -> Unit,
) {
    Text(
        text = text,
        color = Tokens.Accent,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        textDecoration = TextDecoration.Underline,
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
    )
}
