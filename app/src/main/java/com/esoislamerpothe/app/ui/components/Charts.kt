package com.esoislamerpothe.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Simple bar chart drawn with Canvas (no chart library). [labels] may be shorter or empty. */
@Composable
fun BarChart(
    values: List<Float>,
    labels: List<String>,
    modifier: Modifier = Modifier,
    barColor: Color = GlassTokens.Gold,
    height: Int = 110,
    fixedMax: Float? = null
) {
    val max = (fixedMax ?: values.maxOrNull() ?: 1f).coerceAtLeast(1f)
    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(height.dp)
        ) {
            val n = values.size.coerceAtLeast(1)
            val slot = size.width / n
            val barW = (slot * 0.62f).coerceAtMost(28.dp.toPx())
            // faint baseline
            drawLine(
                color = Color.White.copy(alpha = 0.18f),
                start = Offset(0f, size.height - 1f),
                end = Offset(size.width, size.height - 1f),
                strokeWidth = 1.5f
            )
            values.forEachIndexed { i, v ->
                val h = (v / max).coerceIn(0f, 1f) * (size.height - 6f)
                val x = i * slot + (slot - barW) / 2f
                if (h > 0f) {
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            listOf(barColor, barColor.copy(alpha = 0.45f)),
                            startY = size.height - h,
                            endY = size.height
                        ),
                        topLeft = Offset(x, size.height - h - 1f),
                        size = Size(barW, h),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                } else {
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.12f),
                        topLeft = Offset(x, size.height - 4f),
                        size = Size(barW, 3f),
                        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                    )
                }
            }
        }
        if (labels.isNotEmpty()) {
            Row(modifier = Modifier.fillMaxWidth()) {
                labels.forEach { l ->
                    Text(
                        l,
                        modifier = Modifier.weight(1f),
                        fontSize = 9.sp,
                        maxLines = 1,
                        textAlign = TextAlign.Center,
                        color = GlassTokens.Ivory.copy(alpha = 0.75f)
                    )
                }
            }
        }
    }
}

/** A labelled horizontal progress bar: [fraction] 0..1. */
@Composable
fun LabeledBar(
    label: String,
    valueText: String,
    fraction: Float,
    modifier: Modifier = Modifier,
    color: Color = GlassTokens.Gold
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, fontSize = 12.sp, color = GlassTokens.Ivory, modifier = Modifier.weight(1f))
            Text(valueText, fontSize = 12.sp, color = color)
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color.Black.copy(alpha = 0.30f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction.coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(4.dp))
                    .background(Brush.horizontalGradient(listOf(color.copy(alpha = 0.6f), color)))
            )
        }
    }
}

/** Big number with a caption, used in dashboards. */
@Composable
fun StatTile(value: String, caption: String, modifier: Modifier = Modifier, color: Color = GlassTokens.Gold) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 22.sp, color = color, fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold)
        Text(caption, fontSize = 11.sp, textAlign = TextAlign.Center, color = GlassTokens.Ivory.copy(alpha = 0.8f))
    }
}
