package com.esoislamerpothe.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Holographic glass palette: soft iridescent tints (mint, aqua, lilac, gold) used on glass edges and sheen. */
object GlassColors {
    val Mint = Color(0xFF8FE3C0)
    val Aqua = Color(0xFF8CD8E8)
    val Lilac = Color(0xFFC5B3F0)
    val Gold = Color(0xFFF2D675)
    val Rose = Color(0xFFF0B8D0)
}

/** Calm full-screen backdrop that the glass sits on (soft green depth, no harsh contrast). */
@Composable
fun GlassBackground(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val colors = if (dark) {
        listOf(Color(0xFF062417), Color(0xFF0B3D2A), Color(0xFF0A3140))
    } else {
        listOf(Color(0xFFE3F5EA), Color(0xFFD3EEE0), Color(0xFFDDEFF3))
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.linearGradient(colors))
    ) {
        // Soft, blurred-looking colour blooms for depth.
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(GlassColors.Mint.copy(alpha = if (dark) 0.18f else 0.35f), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(150f, 250f),
                        radius = 700f
                    )
                )
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(GlassColors.Lilac.copy(alpha = if (dark) 0.14f else 0.28f), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(900f, 1300f),
                        radius = 800f
                    )
                )
        )
        content()
    }
}

/**
 * A holographic 3D glass surface: translucent diagonal-sheen fill, a bright top-left rim light,
 * an iridescent border, and a soft drop shadow for lift.
 */
fun Modifier.glassSurface(
    shape: Shape = RoundedCornerShape(24.dp),
    dark: Boolean,
    elevation: Dp = 12.dp,
    tint: Color = GlassColors.Mint
): Modifier {
    val fill = if (dark) {
        Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = 0.16f),
                tint.copy(alpha = 0.07f),
                Color.White.copy(alpha = 0.05f)
            )
        )
    } else {
        Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = 0.78f),
                tint.copy(alpha = 0.22f),
                Color.White.copy(alpha = 0.42f)
            )
        )
    }
    val border = BorderStroke(
        1.5.dp,
        Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = if (dark) 0.75f else 0.95f),
                GlassColors.Aqua.copy(alpha = 0.7f),
                GlassColors.Lilac.copy(alpha = 0.65f),
                GlassColors.Gold.copy(alpha = 0.7f),
                Color.White.copy(alpha = if (dark) 0.35f else 0.6f)
            )
        )
    )
    return this
        .shadow(
            elevation = elevation,
            shape = shape,
            ambientColor = tint.copy(alpha = 0.5f),
            spotColor = Color(0xFF0B3D24).copy(alpha = 0.6f)
        )
        .clip(shape)
        .background(fill)
        .border(border, shape)
}

/** Glass box with a bright specular highlight along the top edge (gives the raised, 3D look). */
@Composable
fun GlassBox(
    modifier: Modifier = Modifier,
    tint: Color = GlassColors.Mint,
    shape: Shape = RoundedCornerShape(24.dp),
    content: @Composable () -> Unit
) {
    val dark = isSystemInDarkTheme()
    Box(modifier = modifier.glassSurface(shape = shape, dark = dark, tint = tint)) {
        // Specular highlight: bright at the top, fading down.
        Box(
            Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.White.copy(alpha = if (dark) 0.14f else 0.45f),
                        0.35f to Color.Transparent,
                        1f to Color.Transparent
                    )
                )
        )
        content()
    }
}
