package io.github.hammer1900.shabgah.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.hammer1900.shabgah.domain.HadithText

/**
 * English hadith page behind a dua's reference line (owner 2027-01-01):
 * why this dua was chosen (the occasion), then its translation as a
 * readable block, an optional narrator note, and a button out to the
 * complete hadith on Sunnah.com (external browser/app; the app itself
 * has no INTERNET permission). No Arabic here by design - the full
 * source is one tap away. Back returns to the dua.
 */
@Composable
fun HadithScreen(
    entry: HadithText.Entry,
    backLabel: String,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    LaunchedEffect(Unit) {
        scrollState.scrollTo(0)
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Tokens.Ground)
            .safeDrawingPadding(),
    ) {
        Column(Modifier.fillMaxSize()) {
            ScreenHeader(backLabel = backLabel, onBack = onBack)
            ScreenTitle(entry.referenceLabel)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 24.dp)
                    .padding(top = 12.dp, bottom = 40.dp),
            ) {
                // The occasion: why these words were taught.
                Text(
                    text = entry.context,
                    color = Tokens.TextSecondary,
                    fontSize = 16.sp,
                    lineHeight = 25.sp,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(16.dp))
                // The dua itself, as its own readable block.
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Tokens.SurfaceRaised, CardShape)
                        .border(1.dp, Tokens.BorderSubtle, CardShape)
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    entry.duaEnglish.split("\n\n").forEach { paragraph ->
                        Text(
                            text = paragraph,
                            color = Tokens.TextPrimary,
                            fontSize = 18.sp,
                            lineHeight = 28.sp,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
                if (entry.note != null) {
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = entry.note,
                        color = Tokens.TextMuted,
                        fontSize = 14.sp,
                        lineHeight = 21.sp,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Spacer(Modifier.height(28.dp))
                Pressable(
                    onClick = { openHadithSource(context, entry.sunnahUrl) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .semantics {
                            contentDescription = "Read on Sunnah.com"
                        },
                    restingColor = Tokens.Surface,
                    borderColor = Tokens.BorderStrong,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = 16.dp),
                    ) {
                        Text(
                            text = "Read on Sunnah.com",
                            color = Tokens.TextPrimary,
                            fontSize = 16.sp,
                            lineHeight = 24.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        ExternalArrowIcon(tint = Tokens.ArrowTint)
                    }
                }
            }
        }
    }
}

private fun openHadithSource(context: Context, url: String) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    try {
        context.startActivity(intent)
    } catch (ignored: ActivityNotFoundException) {
        Toast.makeText(context, "No browser found", Toast.LENGTH_SHORT).show()
    } catch (ignored: SecurityException) {
        Toast.makeText(context, "No browser found", Toast.LENGTH_SHORT).show()
    }
}
