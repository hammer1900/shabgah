package io.github.hammer1900.shabgah.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun SunIcon(
    tint: Color = Tokens.TextSecondary,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier.size(20.dp)) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val stroke = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
        drawCircle(color = tint, radius = size.minDimension * 0.18f, center = c, style = stroke)
        val r1 = size.minDimension * 0.32f
        val r2 = size.minDimension * 0.44f
        for (i in 0 until 8) {
            val angle = i * Math.PI / 4.0
            val dx = kotlin.math.cos(angle).toFloat()
            val dy = kotlin.math.sin(angle).toFloat()
            drawLine(
                color = tint,
                start = Offset(c.x + dx * r1, c.y + dy * r1),
                end = Offset(c.x + dx * r2, c.y + dy * r2),
                strokeWidth = 1.6.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
    }
}

@Composable
fun BackArrowIcon(
    tint: Color = Tokens.TextSecondary,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier.size(20.dp)) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val path = Path().apply {
            moveTo(w * 0.62f, h * 0.22f)
            lineTo(w * 0.34f, h * 0.5f)
            lineTo(w * 0.62f, h * 0.78f)
        }
        drawPath(path = path, color = tint, style = stroke)
        drawLine(
            color = tint,
            start = Offset(w * 0.36f, h * 0.5f),
            end = Offset(w * 0.86f, h * 0.5f),
            strokeWidth = 1.8.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
}

/**
 * Approved thin shafted right arrow: 16 x 8.7 dp ink in a 20 dp box,
 * 1.5 dp stroke, round caps and joins.
 */
@Composable
fun ThinArrowIcon(
    tint: Color = Tokens.ArrowTint,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier.size(20.dp)) {
        val w = size.width
        val h = size.height
        val strokeWidth = 1.5.dp.toPx()
        val stroke = Stroke(
            width = strokeWidth,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )
        val head = Path().apply {
            moveTo(w * (11.67f / 20f), h * (5.67f / 20f))
            lineTo(w * (18f / 20f), h * (10f / 20f))
            lineTo(w * (11.67f / 20f), h * (14.33f / 20f))
        }
        drawPath(path = head, color = tint, style = stroke)
        drawLine(
            color = tint,
            start = Offset(w * (2f / 20f), h * 0.5f),
            end = Offset(w * (18f / 20f), h * 0.5f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
fun CheckIcon(
    tint: Color = Tokens.Accent,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier.size(20.dp)) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.2f, h * 0.52f)
            lineTo(w * 0.42f, h * 0.74f)
            lineTo(w * 0.82f, h * 0.28f)
        }
        drawPath(
            path = path,
            color = tint,
            style = Stroke(
                width = 2.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            ),
        )
    }
}

/** Open book: the index of Juz sections. */
@Composable
fun OpenBookIcon(
    tint: Color = Tokens.TextSecondary,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier.size(20.dp)) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(
            width = 1.7.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )
        val book = Path().apply {
            moveTo(w * 0.1f, h * 0.28f)
            quadraticTo(w * 0.3f, h * 0.22f, w * 0.5f, h * 0.32f)
            quadraticTo(w * 0.7f, h * 0.22f, w * 0.9f, h * 0.28f)
            lineTo(w * 0.9f, h * 0.78f)
            quadraticTo(w * 0.7f, h * 0.72f, w * 0.5f, h * 0.82f)
            quadraticTo(w * 0.3f, h * 0.72f, w * 0.1f, h * 0.78f)
            close()
        }
        drawPath(book, color = tint, style = stroke)
        drawLine(
            color = tint,
            start = Offset(w * 0.5f, h * 0.32f),
            end = Offset(w * 0.5f, h * 0.82f),
            strokeWidth = 1.7.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
}

/** Bookmark: the Friday Al-Kahf track. */
@Composable
fun BookmarkIcon(
    tint: Color = Tokens.TextSecondary,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier.size(20.dp)) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.27f, h * 0.14f)
            lineTo(w * 0.73f, h * 0.14f)
            lineTo(w * 0.73f, h * 0.86f)
            lineTo(w * 0.5f, h * 0.68f)
            lineTo(w * 0.27f, h * 0.86f)
            close()
        }
        drawPath(
            path = path,
            color = tint,
            style = Stroke(
                width = 1.7.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            ),
        )
    }
}

/** Three quiet bars: progress, never a judgement. */
@Composable
fun ProgressBarsIcon(
    tint: Color = Tokens.TextSecondary,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier.size(20.dp)) {
        val w = size.width
        val h = size.height
        val stroke = 1.9.dp.toPx()
        drawLine(
            color = tint,
            start = Offset(w * 0.24f, h * 0.78f),
            end = Offset(w * 0.24f, h * 0.56f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.5f, h * 0.78f),
            end = Offset(w * 0.5f, h * 0.3f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.76f, h * 0.78f),
            end = Offset(w * 0.76f, h * 0.44f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
}

/** Info: the About Shabgah detail entry. */
@Composable
fun InfoIcon(
    tint: Color = Tokens.TextSecondary,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier.size(20.dp)) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(
            width = 1.7.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )
        drawCircle(
            color = tint,
            radius = size.minDimension * 0.39f,
            center = Offset(w * 0.5f, h * 0.5f),
            style = stroke,
        )
        drawCircle(
            color = tint,
            radius = w * 0.055f,
            center = Offset(w * 0.5f, h * 0.34f),
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.5f, h * 0.47f),
            end = Offset(w * 0.5f, h * 0.68f),
            strokeWidth = 1.7.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
}

/** Envelope outline: the Send feedback entry. */
@Composable
fun EnvelopeIcon(
    tint: Color = Tokens.TextSecondary,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier.size(20.dp)) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(
            width = 1.7.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )
        val body = Path().apply {
            moveTo(w * 0.12f, h * 0.26f)
            lineTo(w * 0.88f, h * 0.26f)
            lineTo(w * 0.88f, h * 0.74f)
            lineTo(w * 0.12f, h * 0.74f)
            close()
        }
        drawPath(body, color = tint, style = stroke)
        val flap = Path().apply {
            moveTo(w * 0.14f, h * 0.29f)
            lineTo(w * 0.5f, h * 0.54f)
            lineTo(w * 0.86f, h * 0.29f)
        }
        drawPath(flap, color = tint, style = stroke)
    }
}

/** Neutral page outline: the Witr dua entry. */
@Composable
fun PageIcon(
    tint: Color = Tokens.TextSecondary,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier.size(20.dp)) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(
            width = 1.7.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )
        val page = Path().apply {
            moveTo(w * 0.26f, h * 0.12f)
            lineTo(w * 0.60f, h * 0.12f)
            lineTo(w * 0.78f, h * 0.30f)
            lineTo(w * 0.78f, h * 0.88f)
            lineTo(w * 0.26f, h * 0.88f)
            close()
        }
        drawPath(page, color = tint, style = stroke)
        val fold = Path().apply {
            moveTo(w * 0.60f, h * 0.12f)
            lineTo(w * 0.60f, h * 0.30f)
            lineTo(w * 0.78f, h * 0.30f)
        }
        drawPath(fold, color = tint, style = stroke)
        drawLine(
            color = tint,
            start = Offset(w * 0.36f, h * 0.52f),
            end = Offset(w * 0.68f, h * 0.52f),
            strokeWidth = 1.7.dp.toPx(),
            cap = StrokeCap.Round,
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.36f, h * 0.68f),
            end = Offset(w * 0.62f, h * 0.68f),
            strokeWidth = 1.7.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
}

/** Outline star: the Star on GitHub support row. */
@Composable
fun StarIcon(
    tint: Color = Tokens.TextSecondary,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier.size(20.dp)) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.53f
        val outer = size.minDimension * 0.4f
        val inner = outer * 0.44f
        val path = Path()
        for (i in 0 until 10) {
            val radius = if (i % 2 == 0) outer else inner
            val angle = (-90.0 + i * 36.0) * Math.PI / 180.0
            val x = cx + (radius * kotlin.math.cos(angle)).toFloat()
            val y = cy + (radius * kotlin.math.sin(angle)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        drawPath(
            path = path,
            color = tint,
            style = Stroke(
                width = 1.7.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            ),
        )
    }
}

/** Outline speech bubble: the Join Discord community row. */
@Composable
fun ChatBubbleIcon(
    tint: Color = Tokens.TextSecondary,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier.size(20.dp)) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(
            width = 1.7.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )
        val bubble = Path().apply {
            moveTo(w * 0.16f, h * 0.2f)
            lineTo(w * 0.84f, h * 0.2f)
            quadraticTo(w * 0.9f, h * 0.2f, w * 0.9f, h * 0.26f)
            lineTo(w * 0.9f, h * 0.64f)
            quadraticTo(w * 0.9f, h * 0.7f, w * 0.84f, h * 0.7f)
            lineTo(w * 0.4f, h * 0.7f)
            lineTo(w * 0.22f, h * 0.84f)
            lineTo(w * 0.22f, h * 0.7f)
            lineTo(w * 0.16f, h * 0.7f)
            quadraticTo(w * 0.1f, h * 0.7f, w * 0.1f, h * 0.64f)
            lineTo(w * 0.1f, h * 0.26f)
            quadraticTo(w * 0.1f, h * 0.2f, w * 0.16f, h * 0.2f)
            close()
        }
        drawPath(bubble, color = tint, style = stroke)
    }
}

/** Small downward chevron: the reader footer surah name opens the surah picker. */
@Composable
fun ChevronDownIcon(
    tint: Color = Tokens.TextSecondary,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier.size(20.dp)) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.28f, h * 0.4f)
            lineTo(w * 0.5f, h * 0.62f)
            lineTo(w * 0.72f, h * 0.4f)
        }
        drawPath(
            path = path,
            color = tint,
            style = Stroke(
                width = 1.7.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            ),
        )
    }
}

/**
 * Quiet "opens externally" arrow in the same 20dp box as ThinArrowIcon:
 * a partial outline box with an arrow leaving its top-right corner.
 */
@Composable
fun ExternalArrowIcon(
    tint: Color = Tokens.ArrowTint,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier.size(20.dp)) {
        val w = size.width
        val h = size.height
        val strokeWidth = 1.5.dp.toPx()
        val stroke = Stroke(
            width = strokeWidth,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )
        val box = Path().apply {
            moveTo(w * 0.42f, h * 0.18f)
            lineTo(w * 0.22f, h * 0.18f)
            quadraticTo(w * 0.14f, h * 0.18f, w * 0.14f, h * 0.26f)
            lineTo(w * 0.14f, h * 0.74f)
            quadraticTo(w * 0.14f, h * 0.82f, w * 0.22f, h * 0.82f)
            lineTo(w * 0.74f, h * 0.82f)
            quadraticTo(w * 0.82f, h * 0.82f, w * 0.82f, h * 0.74f)
            lineTo(w * 0.82f, h * 0.56f)
        }
        drawPath(box, color = tint, style = stroke)
        drawLine(
            color = tint,
            start = Offset(w * 0.48f, h * 0.52f),
            end = Offset(w * 0.84f, h * 0.16f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
        val head = Path().apply {
            moveTo(w * 0.58f, h * 0.16f)
            lineTo(w * 0.84f, h * 0.16f)
            lineTo(w * 0.84f, h * 0.42f)
        }
        drawPath(head, color = tint, style = stroke)
    }
}
