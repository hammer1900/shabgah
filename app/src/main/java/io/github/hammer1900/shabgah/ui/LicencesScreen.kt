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

/** Minimal licence notice required for the bundled text and fonts. */
@Composable
fun LicencesScreen(
    backLabel: String = "About Shabgah",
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
            ScreenHeader(backLabel = backLabel, onBack = onBack)
            ScreenTitle("Licences")
            Spacer(Modifier.height(8.dp))
            Column(
                modifier = Modifier.padding(horizontal = 24.dp),
            ) {
                LicenceSection(
                    title = "QPC Hafs Quran Script (Uthmani)",
                    lines = listOf(
                        "Copyright (c) 2010 King Fahd Glorious Quran Printing Complex. KFGQPC font licence.",
                        "Used verbatim; Shabgah adds only its basmalah prefix and own ayah markers.",
                    ),
                )
                Spacer(Modifier.height(4.dp))
                LinkText("https://qul.tarteel.ai/resources/quran-script/qpc-hafs-script-ayah-by-ayah") {
                    uriHandler.openUri("https://qul.tarteel.ai/resources/quran-script/qpc-hafs-script-ayah-by-ayah")
                }

                Spacer(Modifier.height(18.dp))
                LicenceSection(
                    title = "Quranpedia — Hafs Nastaliq",
                    lines = listOf(
                        "Indo-Pak Quran text, dump version 2026-12-16. Used verbatim; Shabgah adds only the documented basmalah prefix and its own ayah markers.",
                    ),
                )
                Spacer(Modifier.height(4.dp))
                LinkText("https://quranpedia.net/") { uriHandler.openUri("https://quranpedia.net/") }

                Spacer(Modifier.height(18.dp))
                LicenceSection(
                    title = "quran-meta",
                    lines = listOf(
                        "Page and Juz boundaries for the 604-page Madani mushaf. MIT License.",
                    ),
                )
                Spacer(Modifier.height(4.dp))
                LinkText("https://github.com/quran-center/quran-meta") {
                    uriHandler.openUri("https://github.com/quran-center/quran-meta")
                }

                Spacer(Modifier.height(18.dp))
                LicenceSection(
                    title = "Arabic fonts",
                    lines = listOf(
                        "KFGQPC Nastaleeq — Copyright (c) 2010 King Fahd Glorious Quran Printing Complex. Embedded EULA included with this app.",
                        "KFGQPC Hafs (Uthmani) — Copyright (c) 2010 King Fahd Glorious Quran Printing Complex. Embedded EULA included with this app.",
                        "Scheherazade New — SIL Open Font License 1.1.",
                        "Literata, Source Sans 3 — SIL Open Font License 1.1.",
                    ),
                )
                Spacer(Modifier.height(4.dp))
                LinkText("http://fonts.qurancomplex.gov.sa/") {
                    uriHandler.openUri("http://fonts.qurancomplex.gov.sa/")
                }

                Spacer(Modifier.height(18.dp))
                LicenceSection(
                    title = "Page layout",
                    lines = listOf(
                        "Page, Juz and ayah boundaries follow the standard 604-page Madani mushaf. Text flows naturally on your device.",
                        "Full licence texts are included with this app and in the repository.",
                    ),
                )
            }
        }
    }
}

@Composable
private fun LicenceSection(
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
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
    )
}
