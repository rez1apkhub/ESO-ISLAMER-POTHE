package com.esoislamerpothe.app.feature.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.esoislamerpothe.app.R
import com.esoislamerpothe.app.core.calendar.HijriCalendar
import com.esoislamerpothe.app.core.common.BnFormat
import com.esoislamerpothe.app.core.content.DailyContent
import com.esoislamerpothe.app.core.content.DailyItem
import com.esoislamerpothe.app.core.content.DailyKind
import com.esoislamerpothe.app.core.prayer.ForbiddenTimes
import com.esoislamerpothe.app.core.prayer.PrayerSchedule
import com.esoislamerpothe.app.core.prayer.PrayerSettingsStore
import com.esoislamerpothe.app.core.prayer.TimeRuling
import com.esoislamerpothe.app.core.ramadan.RamadanCalc
import com.esoislamerpothe.app.ui.components.ContentEntry
import com.esoislamerpothe.app.ui.components.IconBadge
import com.esoislamerpothe.app.ui.components.Neon
import com.esoislamerpothe.app.ui.components.NeonPalette
import com.esoislamerpothe.app.ui.components.NeonTile
import com.esoislamerpothe.app.ui.components.drawNeonGlow
import com.esoislamerpothe.app.ui.components.rememberDeviceTilt
import kotlinx.coroutines.delay
import java.util.Calendar

private val NeonGreenText = Color(0xFF5CFFAE)
private val textShadow = Shadow(color = Color(0xAA000000), offset = Offset(2f, 3f), blurRadius = 8f)
private val glowShadow = Shadow(color = Color(0xFF3DFF9A), offset = Offset(0f, 0f), blurRadius = 22f)

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onOpenPrayer: () -> Unit = {},
    onOpenQibla: () -> Unit = {},
    onOpenRamadan: () -> Unit = {}
) {
    val context = LocalContext.current
    val settings = remember { PrayerSettingsStore(context).load() }
    val daily = remember { DailyContent.load(context) }
    val tilt = rememberDeviceTilt()
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(1000)
        }
    }
    val tz = settings.timeZone
    val minuteKey = now / 60_000
    val hourKey = now / 3_600_000
    val schedule = remember(settings, minuteKey) { PrayerSchedule.daySchedule(settings, now) }
    val active = remember(settings, minuteKey) { PrayerSchedule.activeWindow(settings, now) }
    val next = PrayerSchedule.next(settings, now)
    val restricted = remember(schedule) { ForbiddenTimes.forDay(schedule.times) }
    val currentRestricted = restricted.firstOrNull { now >= it.start && now < it.end }
    val hijri = remember(hourKey, settings) {
        HijriCalendar.fromMillis(now, settings.timeZoneId, settings.hijriOffset)
    }
    val ramadan = remember(hourKey, settings) {
        RamadanCalc.status(now, settings.timeZoneId, settings.hijriOffset)
    }
    val dayOfYear = remember(hourKey) {
        Calendar.getInstance(tz).apply { timeInMillis = now }.get(Calendar.DAY_OF_YEAR)
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // ---------- 1. Header: logo, greeting, live clock + date ----------
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.app_logo),
                    contentDescription = "অ্যাপ লোগো",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(58.dp)
                        .drawBehind { drawNeonGlow(Color(0xFF3DFF9A), 16.dp, 0.8f) }
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.5.dp, Color(0xFF3DFF9A), RoundedCornerShape(16.dp))
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        "আসসালামু আলাইকুম ওয়া রাহমাতুল্লাহ",
                        style = TextStyle(shadow = glowShadow),
                        fontSize = 17.sp,
                        lineHeight = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = NeonGreenText
                    )
                    Text(
                        "এসো ইসলামের পথে, এসো শান্তির ছায়াতলে",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        BnFormat.timeSeconds(now, tz),
                        style = TextStyle(shadow = glowShadow),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = NeonGreenText
                    )
                    Text(
                        BnFormat.dayAndMonth(now, tz),
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        BnFormat.year(now, tz),
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // ---------- 2. Date banner (weekday, Gregorian, Hijri) ----------
        item {
            NeonFrame(modifier = Modifier.fillMaxWidth(), color = Color(0xFF3DFF9A)) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        "আজ " + BnFormat.weekday(now, tz) + ", " + BnFormat.dayAndMonth(now, tz) +
                            ", " + BnFormat.year(now, tz),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        hijri.format(),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.secondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // ---------- 3. Quick access container ----------
        item {
            NeonFrame(modifier = Modifier.fillMaxWidth(), color = Color(0xFF4DA3FF)) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "দ্রুত যান",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        QuickTile("🕌", "নামাজ", Neon.Green, tilt, Modifier.weight(1f), onOpenPrayer)
                        QuickTile("🧭", "কিবলা", Neon.Blue, tilt, Modifier.weight(1f), onOpenQibla)
                        QuickTile("🌙", "রমজান", Neon.Purple, tilt, Modifier.weight(1f), onOpenRamadan)
                    }
                }
            }
        }

        // ---------- 4. Big glowing grid: current waqt / next / sunrise / sunset ----------
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                NeonTile(
                    tilt = tilt,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    palette = Neon.Green,
                    onClick = onOpenPrayer
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IconBadge("⏳", size = 46.dp, glow = Neon.Green.glow)
                        Text("বর্তমান ওয়াক্ত", fontSize = 12.sp, color = Color.White.copy(alpha = 0.85f))
                        if (active != null) {
                            Text(
                                active.name,
                                style = TextStyle(shadow = textShadow),
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Text(
                                BnFormat.clock(active.end - now),
                                style = TextStyle(shadow = textShadow),
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFFFFE08A)
                            )
                            Text(
                                if (active.isPrayerTime) "ওয়াক্ত শেষ হতে বাকি" else "পরবর্তী ওয়াক্ত শুরু হতে বাকি",
                                fontSize = 10.sp,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            ProgressBar(active.progress(now))
                        } else {
                            Text("সময় নির্ণয় করা যায়নি", fontSize = 12.sp, color = Color.White)
                        }
                    }
                }
                NeonTile(
                    tilt = tilt,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    palette = Neon.Blue,
                    onClick = onOpenPrayer
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IconBadge("🕌", size = 46.dp, glow = Neon.Blue.glow)
                        Text("পরবর্তী ওয়াক্ত", fontSize = 12.sp, color = Color.White.copy(alpha = 0.85f))
                        if (next != null) {
                            Text(
                                next.name,
                                style = TextStyle(shadow = textShadow),
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Text(
                                BnFormat.time(next.time, tz),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFBFE0FF)
                            )
                            Text(
                                "শুরু হতে " + BnFormat.clock(next.time - now),
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        } else {
                            Text("—", fontSize = 18.sp, color = Color.White)
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SunTile(
                    "🌅", "সূর্যোদয়", schedule.times.sunrise?.let { BnFormat.time(it, tz) } ?: "—",
                    Neon.Gold, tilt, Modifier.weight(1f).fillMaxHeight()
                )
                SunTile(
                    "🌇", "সূর্যাস্ত", schedule.times.maghrib?.let { BnFormat.time(it, tz) } ?: "—",
                    Neon.Purple, tilt, Modifier.weight(1f).fillMaxHeight()
                )
            }
        }

        // Forbidden-time warning (only while it applies)
        if (currentRestricted != null) {
            item {
                NeonFrame(modifier = Modifier.fillMaxWidth(), color = Color(0xFFFF6B6B)) {
                    Text(
                        "এখন " + currentRestricted.title + " (" +
                            (if (currentRestricted.ruling == TimeRuling.FORBIDDEN) "নিষিদ্ধ" else "মাকরুহ") +
                            " সময়) — " + BnFormat.time(currentRestricted.end, tz) + " পর্যন্ত",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFFFB3B3),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // ---------- 5. Five prayers: start - end ----------
        item {
            NeonTile(tilt = tilt, modifier = Modifier.fillMaxWidth(), palette = Neon.Teal, onClick = onOpenPrayer) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        IconBadge("🕋", size = 44.dp, glow = Neon.Teal.glow)
                        Column {
                            Text(
                                "আজকের নামাজের সময়সূচি",
                                style = TextStyle(shadow = textShadow),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Text(settings.locationName, fontSize = 11.sp, color = Color.White.copy(alpha = 0.85f))
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
                        Text("ওয়াক্ত", Modifier.weight(1.1f), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("শুরু", Modifier.weight(1f), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.Center)
                        Text("শেষ", Modifier.weight(1f), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.End)
                    }
                    if (schedule.windows.isEmpty()) {
                        Text("এই অবস্থানের জন্য সময় নির্ণয় করা যায়নি।", color = Color.White)
                    }
                    schedule.windows.forEach { w ->
                        val current = w.name == schedule.currentName
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(
                                    if (current) {
                                        Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color.White.copy(alpha = 0.22f))
                                            .border(1.dp, Color.White.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                                    } else {
                                        Modifier
                                    }
                                )
                                .padding(vertical = 7.dp, horizontal = if (current) 8.dp else 0.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                w.name + if (current) " ●" else "",
                                Modifier.weight(1.1f),
                                fontWeight = if (current) FontWeight.ExtraBold else FontWeight.Medium,
                                color = if (current) Color(0xFFFFE08A) else Color.White
                            )
                            Text(BnFormat.time(w.start, tz), Modifier.weight(1f), textAlign = TextAlign.Center, fontSize = 14.sp, color = Color.White)
                            Text(BnFormat.time(w.end, tz), Modifier.weight(1f), textAlign = TextAlign.End, fontSize = 14.sp, color = Color.White)
                        }
                    }
                    Text(
                        "এশার শেষ = পরদিনের ফজরের শুরু। নিষিদ্ধ ও মাকরুহ সময় দেখতে ট্যাপ করুন।",
                        fontSize = 10.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }
        }

        // ---------- 6. Ramadan ----------
        item {
            NeonTile(tilt = tilt, modifier = Modifier.fillMaxWidth(), palette = Neon.Gold, onClick = onOpenRamadan) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IconBadge("🌙", size = 52.dp, glow = Neon.Gold.glow)
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            "রমজান",
                            style = TextStyle(shadow = textShadow),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            if (ramadan.inRamadan) {
                                "রমজানের " + BnFormat.number(ramadan.dayOfRamadan) + " তারিখ চলছে"
                            } else {
                                "রমজান শুরু হতে আর প্রায় " + BnFormat.number(ramadan.daysUntil) + " দিন"
                            },
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFFF0B3)
                        )
                        Text(
                            "সাহরি-ইফতার, আমল ও ট্র্যাকার (চাঁদ দেখা সাপেক্ষে)",
                            fontSize = 10.sp,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }

        // ---------- 7. Daily ayah, hadith, dua ----------
        item { DailyTile(DailyKind.AYAH, "📖", Neon.Blue, daily, dayOfYear, tilt) }
        item { DailyTile(DailyKind.HADITH, "📜", Neon.Purple, daily, dayOfYear, tilt) }
        item { DailyTile(DailyKind.DUA, "🤲", Neon.Green, daily, dayOfYear, tilt) }
    }
}

/** Dark translucent container with a thin glowing coloured border (like the "Pinned" box). */
@Composable
private fun NeonFrame(modifier: Modifier = Modifier, color: Color, content: @Composable () -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = modifier
            .drawBehind { drawNeonGlow(color, 20.dp, 0.45f) }
            .clip(shape)
            .background(Color.Black.copy(alpha = 0.38f))
            .border(1.5.dp, color.copy(alpha = 0.9f), shape)
    ) {
        content()
    }
}

@Composable
private fun QuickTile(
    emoji: String,
    label: String,
    palette: NeonPalette,
    tilt: State<Offset>,
    modifier: Modifier,
    onClick: () -> Unit
) {
    NeonTile(tilt = tilt, modifier = modifier, palette = palette, corner = 18.dp, depth = 1.3f, onClick = onClick) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            IconBadge(emoji, size = 38.dp, glow = palette.glow)
            Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

@Composable
private fun SunTile(
    emoji: String,
    label: String,
    value: String,
    palette: NeonPalette,
    tilt: State<Offset>,
    modifier: Modifier
) {
    NeonTile(tilt = tilt, modifier = modifier, palette = palette) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            IconBadge(emoji, size = 44.dp, glow = palette.glow)
            Column {
                Text(label, fontSize = 12.sp, color = Color.White.copy(alpha = 0.85f))
                Text(
                    value,
                    style = TextStyle(shadow = textShadow),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun ProgressBar(progress: Float) {
    val p = progress.coerceIn(0f, 1f)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(Color.Black.copy(alpha = 0.35f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(p)
                .fillMaxHeight()
                .clip(RoundedCornerShape(3.dp))
                .background(Brush.horizontalGradient(listOf(Color(0xFF3DFF9A), Color(0xFFFFE08A))))
        )
    }
}

@Composable
private fun DailyTile(
    kind: DailyKind,
    emoji: String,
    palette: NeonPalette,
    daily: Map<DailyKind, List<DailyItem>>,
    dayOfYear: Int,
    tilt: State<Offset>
) {
    val item = DailyContent.pick(daily[kind] ?: emptyList(), dayOfYear)
    NeonTile(tilt = tilt, modifier = Modifier.fillMaxWidth(), palette = palette, depth = 0.7f) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                IconBadge(emoji, size = 44.dp, glow = palette.glow)
                Text(
                    kind.title,
                    style = TextStyle(shadow = textShadow),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }
            if (item == null) {
                Text("এই বিভাগের কনটেন্ট লোড করা যায়নি।", fontSize = 13.sp, color = Color.White.copy(alpha = 0.85f))
            } else {
                ContentEntry(item)
            }
        }
    }
}
