package com.esoislamerpothe.app.ui.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Kept for source compatibility. The design is now calm and performance-friendly, so there is no
 * motion sensor and no continuous animation: the value is always zero.
 */
@Composable
fun rememberDeviceTilt(): State<Offset> = remember { mutableStateOf(Offset.Zero) }

/** Former holographic card; now a standard emerald glass card (tilt/depth are ignored). */
@Composable
fun HoloBox(
    tilt: State<Offset>,
    modifier: Modifier = Modifier,
    tint: Color = GlassColors.Gold,
    corner: Dp = 22.dp,
    depth: Float = 1f,
    content: @Composable () -> Unit
) {
    GlassCard(modifier = modifier, shape = RoundedCornerShape(corner), accent = tint, content = content)
}
