package com.esoislamerpothe.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private class Firefly(
    val x: Float,       // 0..1 base position
    val y: Float,
    val radius: Float,  // dp-ish size factor 0..1
    val speed: Float,   // drift speed multiplier
    val phase: Float,   // twinkle phase 0..1
    val sway: Float     // sway amplitude
)

/**
 * Floating glowing green orbs (fireflies / bokeh). Pure Canvas, no images, cheap to draw.
 * A few big soft orbs imitate out-of-focus bokeh; small bright ones imitate sharp fireflies.
 */
@Composable
fun Fireflies(modifier: Modifier = Modifier, count: Int = 26) {
    val flies = remember(count) {
        // Deterministic pseudo-random layout (same on every launch).
        var seed = 12345L
        fun rnd(): Float {
            seed = (seed * 1103515245L + 12345L) and 0x7fffffffL
            return (seed % 10000L) / 10000f
        }
        List(count) {
            Firefly(rnd(), rnd(), rnd(), 0.4f + rnd(), rnd(), 0.02f + rnd() * 0.05f)
        }
    }
    val transition = rememberInfiniteTransition(label = "fireflies")
    val t by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 20000, easing = LinearEasing), RepeatMode.Restart),
        label = "t"
    )
    val twoPi = (2.0 * PI).toFloat()

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        flies.forEach { f ->
            val a = t * twoPi
            // Slow loop drift (whole numbers of cycles so the loop is seamless).
            val dx = sin(a * f.speed.coerceAtLeast(1f).toInt() + f.phase * twoPi) * f.sway * w
            val dy = cos(a * 1 + f.phase * twoPi) * f.sway * h * 0.6f
            val cx = (f.x * w + dx).coerceIn(0f, w)
            val cy = (f.y * h + dy).coerceIn(0f, h)
            // Twinkle: smooth 0.35..1 pulse.
            val twinkle = 0.35f + 0.65f * (0.5f + 0.5f * sin(a * 2 + f.phase * twoPi))
            val big = f.radius > 0.7f
            val r = (if (big) 18.dp.toPx() + f.radius * 14.dp.toPx() else 4.dp.toPx() + f.radius * 6.dp.toPx())
            val core = if (big) 0.22f else 0.9f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFB6FFD2).copy(alpha = core * twinkle),
                        Color(0xFF3DFF7A).copy(alpha = (if (big) 0.16f else 0.45f) * twinkle),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = r * 2.2f
                ),
                radius = r * 2.2f,
                center = Offset(cx, cy)
            )
        }
    }
}
