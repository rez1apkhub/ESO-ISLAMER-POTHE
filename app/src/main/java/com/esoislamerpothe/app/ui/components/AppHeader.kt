package com.esoislamerpothe.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.esoislamerpothe.app.core.calendar.HijriCalendar
import com.esoislamerpothe.app.core.common.BnFormat
import com.esoislamerpothe.app.core.prayer.PrayerSettingsStore
import kotlinx.coroutines.delay

/** A small palette of neon "glow" colours that stay readable on the dark glass. */
object GlowColors {
    val Green = Color(0xFF4DFF9A)
    val Cyan = Color(0xFF5CE1FF)
    val Amber = Color(0xFFFFD54F)
    val Pink = Color(0xFFFF7AD1)
    val Violet = Color(0xFFB794FF)
}

/** Text style that makes text glow in [color]. */
fun glowStyle(color: Color, radius: Float = 16f) = TextStyle(
    shadow = Shadow(color = color, offset = Offset.Zero, blurRadius = radius)
)

/**
 * Compact header shown on every page:
 *  1. greeting (one line, glowing), 2. running date + time, 3. "Developed by" (glowing).
 */
@Composable
fun AppHeader(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val settings = remember { PrayerSettingsStore(context).load() }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(1000)
        }
    }
    val tz = settings.timeZone
    val hijri = remember(now / 3_600_000, settings) {
        HijriCalendar.fromMillis(now, settings.timeZoneId, settings.hijriOffset)
    }
    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = GlassTokens.ScreenPadding, vertical = 6.dp),
        reading = true
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            Text(
                "আসসালামু আলাইকুম ওয়া রাহমাতুল্লাহ",
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                color = GlowColors.Amber,
                style = glowStyle(GlowColors.Amber),
                maxLines = 1,
                textAlign = TextAlign.Center
            )
            Text(
                BnFormat.weekday(now, tz) + ", " + BnFormat.dayAndMonth(now, tz) + " · " +
                    hijri.format() + " · " + BnFormat.timeSeconds(now, tz),
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = GlowColors.Cyan,
                style = glowStyle(GlowColors.Cyan, 12f),
                maxLines = 1,
                textAlign = TextAlign.Center
            )
            Text(
                "Developed by Md. Rezwanul Islam",
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = GlowColors.Green,
                style = glowStyle(GlowColors.Green, 14f),
                maxLines = 1,
                textAlign = TextAlign.Center
            )
        }
    }
}
