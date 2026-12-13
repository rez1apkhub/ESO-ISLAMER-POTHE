package com.esoislamerpothe.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.esoislamerpothe.app.R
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

/** True when the app's own theme is dark (independent of the phone's system setting). */
@Composable
fun isAppDark(): Boolean = MaterialTheme.colorScheme.background.luminance() < 0.5f

/**
 * Full-screen glowing-forest backdrop: the bioluminescent forest photo, darkened so text stays
 * readable, with a soft colour wash (frosted-glass feel) and animated fireflies on top.
 */
@Composable
fun GlassBackground(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF04130B))
    ) {
        Image(
            painter = painterResource(R.drawable.bg_glow_forest),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // Darken for readability + gentle colour wash and frosted haze.
        Box(
            Modifier
                .fillMaxSize()
                .drawBehind {
                    drawRect(
                        brush = Brush.verticalGradient(
                            0f to Color(0xFF020B06).copy(alpha = 0.55f),
                            0.5f to Color(0xFF03150C).copy(alpha = 0.42f),
                            1f to Color(0xFF020B06).copy(alpha = 0.70f)
                        )
                    )
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF4DA3FF).copy(alpha = 0.16f), Color.Transparent),
                            center = Offset(size.width, size.height * 0.25f),
                            radius = size.width * 0.9f
                        )
                    )
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFB66BFF).copy(alpha = 0.14f), Color.Transparent),
                            center = Offset(0f, size.height * 0.7f),
                            radius = size.width * 0.9f
                        )
                    )
                    drawRect(Color.White.copy(alpha = 0.03f))
                }
        )
        Fireflies()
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
                Color.White.copy(alpha = 0.14f),
                tint.copy(alpha = 0.10f),
                Color.White.copy(alpha = 0.04f)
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
                Color.White.copy(alpha = if (dark) 0.70f else 0.95f),
                GlassColors.Aqua.copy(alpha = 0.7f),
                GlassColors.Lilac.copy(alpha = 0.65f),
                GlassColors.Gold.copy(alpha = 0.7f),
                Color.White.copy(alpha = if (dark) 0.30f else 0.6f)
            )
        )
    )
    return this
        .shadow(
            elevation = elevation,
            shape = shape,
            ambientColor = tint.copy(alpha = 0.5f),
            spotColor = tint.copy(alpha = 0.7f)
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
    val dark = isAppDark()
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
