package io.github.hammer1900.shabgah.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.hammer1900.shabgah.domain.TourStep

/**
 * Calm one-time coach-mark cards over the real reader. Only the cutout region
 * passes touches through to the actual control; the four scrim regions consume
 * pointers. Skip is always available; no animation, pulse or timer. Steps
 * teach Reading mode, the resume mark, the edge rail, the surah picker,
 * Display options, and the hidden system bars.
 */
@Composable
fun TourOverlay(
    step: TourStep,
    cutout: Rect?,
    onNext: () -> Unit,
    onSkip: () -> Unit,
) {
    val density = LocalDensity.current
    val scrim = Color.Black.copy(alpha = 0.62f)
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
    ) {
        val width = maxWidth
        val height = maxHeight
        if (cutout != null) {
            val left = with(density) { cutout.left.toDp() }.coerceIn(0.dp, width)
            val top = with(density) { cutout.top.toDp() }.coerceIn(0.dp, height)
            val right = with(density) { cutout.right.toDp() }.coerceIn(left, width)
            val bottom = with(density) { cutout.bottom.toDp() }.coerceIn(top, height)
            if (top > 0.dp) {
                ScrimBox(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(top),
                    color = scrim,
                )
            }
            if (bottom < height) {
                ScrimBox(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(y = bottom)
                        .height(height - bottom),
                    color = scrim,
                )
            }
            val cutHeight = bottom - top
            if (left > 0.dp && cutHeight > 0.dp) {
                ScrimBox(
                    modifier = Modifier
                        .offset(y = top)
                        .width(left)
                        .height(cutHeight),
                    color = scrim,
                )
            }
            if (right < width && cutHeight > 0.dp) {
                ScrimBox(
                    modifier = Modifier
                        .offset(x = right, y = top)
                        .width(width - right)
                        .height(cutHeight),
                    color = scrim,
                )
            }
        } else {
            ScrimBox(
                modifier = Modifier.fillMaxSize(),
                color = scrim,
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(start = 20.dp, end = 20.dp, bottom = 112.dp)
                .fillMaxWidth()
                .background(Tokens.SurfaceRaised, CardShape)
                .border(1.dp, Tokens.BorderStrong, CardShape)
                .padding(16.dp)
                .semantics { liveRegion = LiveRegionMode.Polite },
        ) {
            Text(
                text = tourMessage(step),
                color = Tokens.TextPrimary,
                fontSize = 15.sp,
                lineHeight = 22.sp,
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TourButton(
                    label = "Skip",
                    emphasized = false,
                    onClick = onSkip,
                )
                TourButton(
                    label = if (step == TourStep.FINISH) "Done" else "Next",
                    emphasized = true,
                    onClick = onNext,
                )
            }
        }
    }
}

private fun tourMessage(step: TourStep): String = when (step) {
    TourStep.MODE_ON_HINT ->
        "Reading mode is on — Continue opens this way too. No fling, and long swipes are ignored — on purpose. Try a short drag."
    TourStep.MARK_HINT ->
        "Press and hold an ayah number to mark where you'll resume."
    TourStep.MODE_OFF_HINT ->
        "Marking a verse turns Reading mode off automatically."
    TourStep.EDGE_RAIL_HINT ->
        "Your page guides frame each page: the thin line at the right edge (ticks for this Juz; Al-Kahf: its 12 pages, celadon segment = your page) and the short line at a page's end. Neither responds to touches. Turn either off anytime in Display > Page guides."
    TourStep.SURAH_PICKER_HINT ->
        "Tap the surah name at the bottom to jump to any surah. Jumping doesn't count skipped pages, and your resume mark stays put."
    TourStep.DISPLAY_HINT ->
        "Tap Display to adjust the Dimmer, text size, script (Indo-Pak or Uthmani), and Arabic font."
    TourStep.STATUS_BARS_HINT ->
        "While you're reading, the status and navigation bars hide for a quiet screen. Swipe from the top to peek; leaving the reader brings them back."
    TourStep.FINISH ->
        "Practice only — your place and mark are unchanged. Without a mark, Continue opens your last saved place, with Reading mode on. A mark pins Continue to that ayah until you replace or clear it."
}

@Composable
private fun ScrimBox(
    modifier: Modifier,
    color: Color,
) {
    Box(
        modifier = modifier
            .background(color)
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    while (true) {
                        val event = awaitPointerEvent()
                        event.changes.forEach { it.consume() }
                        if (event.changes.none { it.pressed }) break
                    }
                }
            },
    )
}

@Composable
private fun TourButton(
    label: String,
    emphasized: Boolean,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(10.dp)
    Pressable(
        onClick = onClick,
        modifier = Modifier.heightIn(min = 48.dp),
        shape = shape,
        restingColor = if (emphasized) Tokens.ActionSurface else Color.Transparent,
        pressedColor = if (emphasized) Tokens.ActionSurfacePressed else Tokens.Pressed,
        borderColor = if (emphasized) Tokens.Accent else Tokens.BorderStrong,
        borderWidth = 1.dp,
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (emphasized) Tokens.TextPrimary else Tokens.TextSecondary,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            fontWeight = if (emphasized) FontWeight.SemiBold else FontWeight.Normal,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
        )
    }
}

private fun Dp.coerceIn(min: Dp, max: Dp): Dp = coerceAtLeast(min).coerceAtMost(max)
