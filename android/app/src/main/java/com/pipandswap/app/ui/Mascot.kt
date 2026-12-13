package com.pipandswap.app.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Pip & Swap's original characters, drawn in code (no image files).
 * ears: 0 = round (Giggi), 1 = long (Momo), 2 = pointy (Pip), 3 = antenna (Bubbles)
 * hat: "" (none), "party", "top" or "crown": prizes from the prize stall, worn by Pip
 */
@Composable
fun Mascot(
    color: Color,
    modifier: Modifier = Modifier,
    dp: Dp = 96.dp,
    ears: Int = 0,
    bounce: Boolean = true,
    hat: String = "",
) {
    val t = rememberInfiniteTransition(label = "mascot")
    val hop by t.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(520 + ears * 60, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "hop",
    )
    val blink by t.animateFloat(
        initialValue = 1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            keyframes {
                durationMillis = 3200 + ears * 400
                1f at 0
                1f at 2900
                0.1f at 3050
                1f at 3200
            },
        ),
        label = "blink",
    )
    Canvas(
        modifier
            .size(dp)
            .graphicsLayer { translationY = if (bounce) -hop * dp.toPx() * 0.08f else 0f },
    ) {
        val w = size.width
        val ink = Color(0xFF2B2B4A)
        when (ears) {
            0 -> {
                drawCircle(color, w * 0.13f, Offset(w * 0.22f, w * 0.24f))
                drawCircle(color, w * 0.13f, Offset(w * 0.78f, w * 0.24f))
            }
            1 -> {
                drawOval(color, Offset(w * 0.24f, 0f), Size(w * 0.16f, w * 0.42f))
                drawOval(color, Offset(w * 0.60f, 0f), Size(w * 0.16f, w * 0.42f))
            }
            2 -> {
                val left = Path().apply {
                    moveTo(w * 0.16f, w * 0.40f); lineTo(w * 0.24f, w * 0.06f); lineTo(w * 0.44f, w * 0.26f); close()
                }
                val right = Path().apply {
                    moveTo(w * 0.84f, w * 0.40f); lineTo(w * 0.76f, w * 0.06f); lineTo(w * 0.56f, w * 0.26f); close()
                }
                drawPath(left, color)
                drawPath(right, color)
            }
            else -> {
                drawLine(ink, Offset(w * 0.5f, w * 0.22f), Offset(w * 0.5f, w * 0.07f), strokeWidth = w * 0.03f)
                drawCircle(color, w * 0.07f, Offset(w * 0.5f, w * 0.07f))
            }
        }
        // body + tummy
        drawCircle(color, w * 0.40f, Offset(w * 0.5f, w * 0.58f))
        drawOval(Color.White.copy(alpha = 0.35f), Offset(w * 0.30f, w * 0.64f), Size(w * 0.40f, w * 0.28f))
        // eyes (blink squashes them)
        for (cx in listOf(0.36f, 0.64f)) {
            val eh = w * 0.17f * blink
            drawOval(Color.White, Offset(w * cx - w * 0.085f, w * 0.50f - eh / 2f), Size(w * 0.17f, eh))
            if (blink > 0.5f) drawCircle(ink, w * 0.045f, Offset(w * cx, w * 0.51f))
        }
        // cheeks + smile
        drawCircle(Color(0x99FF8FA3), w * 0.05f, Offset(w * 0.24f, w * 0.63f))
        drawCircle(Color(0x99FF8FA3), w * 0.05f, Offset(w * 0.76f, w * 0.63f))
        drawArc(
            color = ink,
            startAngle = 20f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(w * 0.40f, w * 0.56f),
            size = Size(w * 0.20f, w * 0.14f),
            style = Stroke(width = w * 0.03f, cap = StrokeCap.Round),
        )
        when (hat) {
            "party" -> {
                val cone = Path().apply {
                    moveTo(w * 0.39f, w * 0.23f); lineTo(w * 0.50f, w * 0.03f); lineTo(w * 0.61f, w * 0.23f); close()
                }
                drawPath(cone, Color(0xFFFF6B8B))
                drawLine(Color.White, Offset(w * 0.435f, w * 0.15f), Offset(w * 0.565f, w * 0.15f), strokeWidth = w * 0.025f)
                drawCircle(Color(0xFFFFC53D), w * 0.035f, Offset(w * 0.50f, w * 0.035f))
            }
            "top" -> {
                drawRect(ink, Offset(w * 0.38f, w * 0.01f), Size(w * 0.24f, w * 0.19f))
                drawRect(Color(0xFFFF6B8B), Offset(w * 0.38f, w * 0.13f), Size(w * 0.24f, w * 0.05f))
                drawRect(ink, Offset(w * 0.31f, w * 0.19f), Size(w * 0.38f, w * 0.05f))
            }
            "crown" -> {
                val crown = Path().apply {
                    moveTo(w * 0.35f, w * 0.23f); lineTo(w * 0.35f, w * 0.05f); lineTo(w * 0.43f, w * 0.13f)
                    lineTo(w * 0.50f, w * 0.02f); lineTo(w * 0.57f, w * 0.13f); lineTo(w * 0.65f, w * 0.05f)
                    lineTo(w * 0.65f, w * 0.23f); close()
                }
                drawPath(crown, Color(0xFFFFC53D))
                drawCircle(Color(0xFFFF6B8B), w * 0.025f, Offset(w * 0.50f, w * 0.16f))
            }
        }
    }
}
