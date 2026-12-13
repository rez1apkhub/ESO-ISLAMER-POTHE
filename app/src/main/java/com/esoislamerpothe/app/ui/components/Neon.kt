package com.esoislamerpothe.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.sin

/** A glowing tile colour set: gradient top, gradient bottom, and the neon glow colour. */
data class NeonPalette(val top: Color, val bottom: Color, val glow: Color)

object Neon {
    val Green = NeonPalette(Color(0xFF1E9E5E), Color(0xFF0A4D2B), Color(0xFF3DFF9A))
    val Blue = NeonPalette(Color(0xFF2B6FE0), Color(0xFF0C3585), Color(0xFF4DA3FF))
    val Purple = NeonPalette(Color(0xFF8E3FD6), Color(0xFF42127A), Color(0xFFC58BFF))
    val Gold = NeonPalette(Color(0xFFE08E12), Color(0xFF7A3F04), Color(0xFFFFC857))
    val Teal = NeonPalette(Color(0xFF14A3A3), Color(0xFF0A4A55), Color(0xFF4DF0E0))
    val Rose = NeonPalette(Color(0xFFD64A8A), Color(0xFF6E1646), Color(0xFFFF8FC4))
}

/** Soft neon halo around a rounded rectangle, drawn as fading rings outside its bounds. */
fun DrawScope.drawNeonGlow(color: Color, corner: Dp, strength: Float) {
    val cr = corner.toPx()
    val step = 3.dp.toPx()
    for (i in 1..6) {
        val e = i * step
        val a = 0.20f * strength * (1f - (i - 1) / 6f)
        drawRoundRect(
            color = color.copy(alpha = a),
            topLeft = Offset(-e, -e),
            size = Size(size.width + 2f * e, size.height + 2f * e),
            cornerRadius = CornerRadius(cr + e, cr + e),
            style = Stroke(width = step)
        )
    }
}

/**
 * Glowing holographic 3D tile in the style of colourful neon cards: a rich gradient body,
 * glossy top highlight, pulsing neon halo, iridescent moving rim and sheen, and a tilt-driven
 * parallax lean (the tile tilts with the phone).
 */
@Composable
fun NeonTile(
    tilt: State<Offset>,
    modifier: Modifier = Modifier,
    palette: NeonPalette = Neon.Green,
    corner: Dp = 26.dp,
    depth: Float = 1f,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(corner)
    val transition = rememberInfiniteTransition(label = "neon")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 6000, easing = LinearEasing), RepeatMode.Restart),
        label = "phase"
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                val t = tilt.value
                rotationY = t.x * 8f * depth
                rotationX = -t.y * 8f * depth
                cameraDistance = 16f * density
            }
            .drawBehind {
                val pulse = 0.75f + 0.25f * sin(phase * 2f * PI.toFloat())
                drawNeonGlow(palette.glow, corner, pulse)
            }
            .clip(shape)
            .background(Brush.linearGradient(listOf(palette.top.copy(alpha = 0.86f), palette.bottom.copy(alpha = 0.90f))))
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .drawWithContent {
                drawContent()
                val t = tilt.value
                val w = size.width
                val h = size.height
                val shift = phase + t.x * 0.30f

                // Glossy upper highlight (the "glass bubble" look).
                drawRect(
                    brush = Brush.verticalGradient(
                        0f to Color.White.copy(alpha = 0.30f),
                        0.45f to Color.White.copy(alpha = 0.06f),
                        0.55f to Color.Transparent,
                        1f to Color.Black.copy(alpha = 0.18f)
                    )
                )

                // Moving iridescent sheen.
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.16f),
                            palette.glow.copy(alpha = 0.18f),
                            Color.Transparent
                        ),
                        start = Offset(w * (shift * 2.2f - 0.9f), 0f),
                        end = Offset(w * (shift * 2.2f - 0.1f), h)
                    )
                )

                // Light spot that follows the tilt.
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.28f), Color.Transparent),
                        center = Offset(w * (0.5f + t.x * 0.45f), h * (0.2f + t.y * 0.35f)),
                        radius = w * 0.6f
                    )
                )

                // Neon rim with a travelling highlight.
                val rim = Brush.linearGradient(
                    colors = listOf(
                        palette.glow,
                        Color.White.copy(alpha = 0.95f),
                        palette.glow,
                        palette.glow.copy(alpha = 0.55f),
                        palette.glow
                    ),
                    start = Offset(w * shift, 0f),
                    end = Offset(w * (shift + 1f), h),
                    tileMode = TileMode.Mirror
                )
                val cr = corner.toPx()
                drawRoundRect(
                    brush = rim,
                    cornerRadius = CornerRadius(cr, cr),
                    style = Stroke(width = 2.dp.toPx())
                )
            }
    ) {
        content()
    }
}

/** A glossy 3D "badge" holding an emoji icon (like the app-icon squares in neon card UIs). */
@Composable
fun IconBadge(emoji: String, modifier: Modifier = Modifier, size: Dp = 56.dp, glow: Color = Color.White) {
    val shape = RoundedCornerShape(size * 0.28f)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.34f), Color.Black.copy(alpha = 0.38f))
                )
            )
            .border(
                1.5.dp,
                Brush.linearGradient(listOf(Color.White.copy(alpha = 0.7f), glow.copy(alpha = 0.35f))),
                shape
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(emoji, fontSize = (size.value * 0.5f).sp)
    }
}
