package com.esoislamerpothe.app.ui.components

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Device tilt as a smoothed value in [-1, 1] on both axes, relative to how the phone was held
 * when the screen opened. Drives the 3D parallax of [HoloBox]. Stays at zero without a sensor.
 */
@Composable
fun rememberDeviceTilt(): State<Offset> {
    val context = LocalContext.current
    val tilt = remember { mutableStateOf(Offset.Zero) }
    DisposableEffect(Unit) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val sensor = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        if (sensor == null) {
            onDispose { }
        } else {
            var baseX = 0f
            var baseZ = 0f
            var haveBase = false
            var curX = 0f
            var curY = 0f
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    val ax = event.values[0]
                    val az = event.values[2]
                    if (!haveBase) {
                        baseX = ax
                        baseZ = az
                        haveBase = true
                    }
                    val targetX = ((ax - baseX) / 5f).coerceIn(-1f, 1f)
                    val targetY = ((az - baseZ) / 5f).coerceIn(-1f, 1f)
                    curX += 0.10f * (targetX - curX)
                    curY += 0.10f * (targetY - curY)
                    tilt.value = Offset(curX, curY)
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
            }
            sm.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
            onDispose { sm.unregisterListener(listener) }
        }
    }
    return tilt
}

/**
 * Holographic 3D glass card: it leans with the phone's tilt, carries a moving iridescent sheen,
 * a light spot that follows the tilt, an animated rainbow rim and a deep shadow for lift.
 */
@Composable
fun HoloBox(
    tilt: State<Offset>,
    modifier: Modifier = Modifier,
    tint: Color = GlassColors.Mint,
    corner: Dp = 26.dp,
    depth: Float = 1f,
    content: @Composable () -> Unit
) {
    val dark = isAppDark()
    val shape = RoundedCornerShape(corner)
    val transition = rememberInfiniteTransition(label = "holo")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 7000, easing = LinearEasing), RepeatMode.Restart),
        label = "phase"
    )
    val sheenAlpha = if (dark) 0.20f else 0.30f
    val rimAlpha = if (dark) 0.85f else 0.95f

    Box(
        modifier = modifier
            .graphicsLayer {
                val t = tilt.value
                rotationY = t.x * 8f * depth
                rotationX = -t.y * 8f * depth
                cameraDistance = 16f * density
            }
            .drawBehind { drawNeonGlow(tint, corner, 0.9f) }
            .glassSurface(shape = shape, dark = dark, elevation = 18.dp, tint = tint)
            .drawWithContent {
                drawContent()
                val t = tilt.value
                val w = size.width
                val h = size.height
                val shift = phase + t.x * 0.30f

                // Moving iridescent sheen (a soft diagonal rainbow band that sweeps across the glass).
                val sheen = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        GlassColors.Aqua.copy(alpha = sheenAlpha),
                        GlassColors.Lilac.copy(alpha = sheenAlpha),
                        GlassColors.Gold.copy(alpha = sheenAlpha),
                        GlassColors.Rose.copy(alpha = sheenAlpha),
                        Color.Transparent
                    ),
                    start = Offset(w * (shift * 2.2f - 0.9f), 0f),
                    end = Offset(w * (shift * 2.2f - 0.1f), h)
                )
                drawRect(brush = sheen)

                // Light spot that follows the tilt (gives the feeling of a curved, glossy surface).
                val spot = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = if (dark) 0.18f else 0.40f), Color.Transparent),
                    center = Offset(w * (0.5f + t.x * 0.45f), h * (0.25f + t.y * 0.35f)),
                    radius = w * 0.65f
                )
                drawRect(brush = spot)

                // Animated rainbow rim.
                val rim = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = rimAlpha),
                        GlassColors.Aqua,
                        GlassColors.Lilac,
                        GlassColors.Gold,
                        GlassColors.Rose,
                        Color.White.copy(alpha = rimAlpha)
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
