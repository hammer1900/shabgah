package io.github.hammer1900.shabgah.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.hammer1900.shabgah.domain.AppState
import io.github.hammer1900.shabgah.domain.KhatmPlan
import io.github.hammer1900.shabgah.domain.ProgressMath
import java.time.Instant
import java.time.ZoneId

@Composable
fun ProgressScreen(
    state: AppState,
    onHome: () -> Unit,
    onPersist: (AppState) -> Unit,
    onOpenCredits: () -> Unit,
) {
    val now = Instant.now()
    val zone = ZoneId.systemDefault()
    val summary = ProgressMath.summarize(state, now, zone)
    val avgText = ProgressMath.averageText(summary.lastSevenAverage)
    val avgUnit = if (kotlin.math.abs(summary.lastSevenAverage - 1.0) < 1e-9) "page" else "pages"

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
            ScreenHeader(title = "Progress", backLabel = "Home", onBack = onHome)
            ScreenTitle("Progress")
            Column(
                modifier = Modifier.padding(horizontal = 24.dp),
            ) {
                SectionLabel("Tonight")
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "${summary.tonightPages} pages",
                    color = Tokens.TextPrimary,
                    fontSize = 40.sp,
                    lineHeight = 46.sp,
                    fontFamily = SerifFontFamily,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${summary.tonightAyat} ayat",
                    color = Tokens.TextSecondary,
                    fontSize = 17.sp,
                    lineHeight = 24.sp,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = summary.placeText,
                    color = Tokens.TextSecondary,
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                )

                Spacer(Modifier.height(24.dp))
                DividerLine()
                Spacer(Modifier.height(20.dp))

                SectionLabel("Completed Juz")
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (summary.completedJuz.isEmpty()) "None yet" else summary.completedJuz.joinToString(", ") { "Juz $it" },
                    color = Tokens.TextPrimary,
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                )

                Spacer(Modifier.height(24.dp))
                DividerLine()
                Spacer(Modifier.height(20.dp))

                SectionLabel("Khatm plan")
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PlanOption(
                        label = "30 nights",
                        selected = state.plan == KhatmPlan.THIRTY_NIGHTS,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onPersist(
                                ProgressMath.selectPlan(state, KhatmPlan.THIRTY_NIGHTS, Instant.now(), zone)
                            )
                        },
                    )
                    PlanOption(
                        label = "60 nights",
                        selected = state.plan == KhatmPlan.SIXTY_NIGHTS,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onPersist(
                                ProgressMath.selectPlan(state, KhatmPlan.SIXTY_NIGHTS, Instant.now(), zone)
                            )
                        },
                    )
                    PlanOption(
                        label = "No plan",
                        selected = state.plan == KhatmPlan.NONE,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onPersist(
                                ProgressMath.selectPlan(state, KhatmPlan.NONE, Instant.now(), zone)
                            )
                        },
                    )
                }
                Spacer(Modifier.height(14.dp))
                val plan = summary.plan
                if (plan.plan != KhatmPlan.NONE) {
                    Text(
                        text = "Night ${plan.nightNumber} of ${plan.totalNights}",
                        color = Tokens.TextPrimary,
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    if (plan.pagesPerNight != null) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "About ${plan.pagesPerNight} pages a night to finish on plan",
                            color = Tokens.TextSecondary,
                            fontSize = 15.sp,
                            lineHeight = 22.sp,
                        )
                    } else if (plan.nightsAfterTonight <= 0) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Plan nights complete",
                            color = Tokens.TextSecondary,
                            fontSize = 15.sp,
                            lineHeight = 22.sp,
                        )
                    }
                }
                if (plan.projectionText != null) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = plan.projectionText,
                        color = Tokens.TextSecondary,
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                    )
                }

                Spacer(Modifier.height(24.dp))
                DividerLine()
                Spacer(Modifier.height(20.dp))

                SectionLabel("Last 7 nights")
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "$avgText $avgUnit a night",
                    color = Tokens.TextSecondary,
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                )
                Spacer(Modifier.height(8.dp))
                summary.lastSevenRows.forEach { row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 40.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = row.label,
                            color = Tokens.TextPrimary,
                            fontSize = 16.sp,
                            lineHeight = 22.sp,
                        )
                        Text(
                            text = row.pages.toString(),
                            color = Tokens.TextPrimary,
                            fontSize = 16.sp,
                            lineHeight = 22.sp,
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))
                DividerLine()
                Spacer(Modifier.height(8.dp))

                RowAction(
                    label = "Sources & credits",
                    onClick = onOpenCredits,
                )
            }
        }
    }
}

@Composable
private fun PlanOption(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .heightIn(min = 56.dp)
            .background(if (selected) Tokens.AccentSoft else Tokens.Surface, CardShape)
            .border(1.dp, if (selected) Tokens.Accent else Tokens.BorderStrong, CardShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (selected) Tokens.TextPrimary else Tokens.TextSecondary,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
        )
    }
}
