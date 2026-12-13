package com.esoislamerpothe.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class DockItem(val route: String, val label: String, val icon: ImageVector)

private val NeonGreen = Color(0xFF3DFF9A)

/** Floating neon dock: dark glass pill buttons; the selected one glows green with a lit rim. */
@Composable
fun GlassDock(
    items: List<DockItem>,
    selectedRoute: String?,
    onSelect: (DockItem) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .navigationBarsPadding()
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEach { item ->
            val selected = item.route == selectedRoute
            val interaction = remember { MutableInteractionSource() }
            val shape = RoundedCornerShape(20.dp)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .then(
                        if (selected) {
                            Modifier.drawBehind { drawNeonGlow(NeonGreen, 20.dp, 0.9f) }
                        } else {
                            Modifier
                        }
                    )
                    .clip(shape)
                    .background(
                        Brush.verticalGradient(
                            if (selected) {
                                listOf(Color(0xFF0E3D26), Color(0xFF04140C))
                            } else {
                                listOf(Color(0xFF14181A), Color(0xFF050707))
                            }
                        )
                    )
                    .border(
                        width = if (selected) 1.8.dp else 1.dp,
                        brush = if (selected) {
                            Brush.linearGradient(listOf(NeonGreen, Color.White.copy(alpha = 0.9f), NeonGreen))
                        } else {
                            Brush.linearGradient(listOf(Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.08f)))
                        },
                        shape = shape
                    )
                    .clickable(interactionSource = interaction, indication = null) { onSelect(item) }
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    item.icon,
                    contentDescription = item.label,
                    modifier = Modifier.size(if (selected) 26.dp else 22.dp),
                    tint = if (selected) NeonGreen else Color(0xFFB9C4BE)
                )
                Text(
                    item.label,
                    fontSize = 10.sp,
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                    color = if (selected) NeonGreen else Color(0xFFB9C4BE)
                )
            }
        }
    }
}
