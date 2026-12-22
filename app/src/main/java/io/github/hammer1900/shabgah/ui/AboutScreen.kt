package io.github.hammer1900.shabgah.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.hammer1900.shabgah.domain.FeedbackMail
import io.github.hammer1900.shabgah.domain.SupportLinks

private const val SUPPORT_ASK = "Please remember us in your prayers, especially at Tahajjud."

@Composable
fun AboutScreen(
    onHome: () -> Unit,
    onHowToUse: () -> Unit,
    onLicences: () -> Unit,
) {
    val context = LocalContext.current
    val versionName = remember(context) { readVersionName(context) }
    val metaText = if (versionName != null) {
        "Offline Quran reader · version $versionName"
    } else {
        "Offline Quran reader"
    }
    val sendFeedback: () -> Unit = {
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse(FeedbackMail.mailtoUri()))
        try {
            context.startActivity(intent)
        } catch (ignored: ActivityNotFoundException) {
            Toast.makeText(context.applicationContext, FeedbackMail.NO_MAIL_APP, Toast.LENGTH_SHORT).show()
        }
    }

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
            ScreenHeader(backLabel = "Home", onBack = onHome)
            ScreenTitle("About Shabgah")
            // ScreenTitle includes 8dp bottom padding; 10dp more makes the 18dp title->meta gap.
            Spacer(Modifier.height(10.dp))
            Column(
                modifier = Modifier.padding(horizontal = 24.dp),
            ) {
                Text(
                    text = metaText,
                    color = Tokens.TextSecondary,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = SUPPORT_ASK,
                    color = Tokens.TextSecondary,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                )
                Spacer(Modifier.height(24.dp))
                AboutGroup(
                    rows = listOf(
                        AboutRow("How to use", onHowToUse) { OpenBookIcon(tint = it) },
                        AboutRow(
                            label = "Star on GitHub",
                            onClick = { openExternalLink(context, SupportLinks.GITHUB_REPOSITORY) },
                            icon = { StarIcon(tint = it) },
                            external = true,
                        ),
                        AboutRow("Send feedback", sendFeedback) { EnvelopeIcon(tint = it) },
                        AboutRow(
                            label = "Join Discord",
                            onClick = { openExternalLink(context, SupportLinks.DISCORD_INVITE) },
                            icon = { ChatBubbleIcon(tint = it) },
                            external = true,
                        ),
                        AboutRow("Licences", onLicences) { PageIcon(tint = it) },
                    ),
                )
            }
        }
    }
}

private fun readVersionName(context: Context): String? = runCatching {
    val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        context.packageManager.getPackageInfo(
            context.packageName,
            PackageManager.PackageInfoFlags.of(0),
        )
    } else {
        @Suppress("DEPRECATION")
        context.packageManager.getPackageInfo(context.packageName, 0)
    }
    info.versionName
}.getOrNull()?.trim()?.takeIf { it.isNotEmpty() }

private fun openExternalLink(context: Context, url: String) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    try {
        context.startActivity(intent)
    } catch (ignored: ActivityNotFoundException) {
        showNoBrowser(context)
    } catch (ignored: SecurityException) {
        showNoBrowser(context)
    }
}

private fun showNoBrowser(context: Context) {
    Toast.makeText(context.applicationContext, SupportLinks.NO_BROWSER_APP, Toast.LENGTH_SHORT).show()
}

private data class AboutRow(
    val label: String,
    val onClick: () -> Unit,
    val external: Boolean = false,
    val icon: @Composable (Color) -> Unit,
)

@Composable
private fun AboutGroup(
    rows: List<AboutRow>,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(Tokens.Surface)
            .border(1.dp, Tokens.BorderStrongTint, CardShape),
    ) {
        rows.forEachIndexed { index, row ->
            if (index > 0) {
                Box(
                    modifier = Modifier
                        .padding(horizontal = 24.dp)
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(Tokens.BorderSubtleTint),
                )
            }
            Pressable(
                onClick = row.onClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 64.dp),
                shape = RectangleShape,
                restingColor = Color.Transparent,
                pressedColor = Tokens.Pressed,
                borderColor = null,
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier.width(20.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        row.icon(Tokens.IconTint)
                    }
                    Spacer(Modifier.width(14.dp))
                    Text(
                        text = row.label,
                        color = Tokens.TextPrimary,
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                    )
                    if (row.external) {
                        ExternalArrowIcon(tint = Tokens.ArrowTint)
                    } else {
                        ThinArrowIcon(tint = Tokens.ArrowTint)
                    }
                }
            }
        }
    }
}
