package com.esoislamerpothe.app.feature.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.esoislamerpothe.app.core.calendar.HijriCalendar
import com.esoislamerpothe.app.core.common.BnFormat
import com.esoislamerpothe.app.core.content.DailyContent
import com.esoislamerpothe.app.core.content.DailyKind
import com.esoislamerpothe.app.core.prayer.ForbiddenTimes
import com.esoislamerpothe.app.core.prayer.PrayerSchedule
import com.esoislamerpothe.app.core.prayer.PrayerSettingsStore
import com.esoislamerpothe.app.core.prayer.TimeRuling
import com.esoislamerpothe.app.core.ramadan.RamadanCalc
import com.esoislamerpothe.app.ui.components.ContentEntry
import com.esoislamerpothe.app.ui.components.GlassColors
import com.esoislamerpothe.app.ui.components.HoloBox
import com.esoislamerpothe.app.ui.components.rememberDeviceTilt
import kotlinx.coroutines.delay
import java.util.Calendar

private val depthShadow = Shadow(color = Color(0x55000000), offset = Offset(2f, 4f), blurRadius = 8f)

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onOpenPrayer: () -> Unit = {},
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
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // ---------- 1. Header ----------
        item {
            HoloBox(tilt = tilt, modifier = Modifier.fillMaxWidth(), tint = GlassColors.Gold, depth = 1.2f) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "আসসালামু আলাইকুম ওয়া রাহমাতুল্লাহ",
                        style = TextStyle(shadow = depthShadow),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        "এসো ইসলামের পথে, এসো শান্তির ছায়াতলে",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        "আজ " + BnFormat.weekday(now, tz) + ", " + BnFormat.dayAndMonth(now, tz) +
                            ", " + BnFormat.year(now, tz),
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        hijri.format(),
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // ---------- 2. Current waqt: time remaining ring ----------
        item {
            HoloBox(tilt = tilt, modifier = Modifier.fillMaxWidth(), tint = GlassColors.Mint, depth = 1.4f) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                        .clickable { onOpenPrayer() },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "বর্তমান ওয়াক্ত",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (active != null) {
                        Box(contentAlignment = Alignment.Center) {
                            WaqtRing(progress = active.progress(now), modifier = Modifier.size(220.dp))
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    active.name,
                                    style = TextStyle(shadow = depthShadow),
                                    fontSize = if (active.isPrayerTime) 30.sp else 20.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    BnFormat.clock(active.end - now),
                                    style = TextStyle(shadow = depthShadow),
                                    fontSize = 30.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    if (active.isPrayerTime) "ওয়াক্ত শেষ হতে বাকি" else "পরবর্তী ওয়াক্ত শুরু হতে বাকি",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        Text("এই অবস্থানের জন্য সময় নির্ণয় করা যায়নি।")
                    }
                    if (next != null) {
                        HorizontalDivider(color = Color.White.copy(alpha = 0.5f))
                        Text(
                            "পরবর্তী ওয়াক্ত: " + next.name + " — " + BnFormat.time(next.time, tz),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            "শুরু হতে বাকি " + BnFormat.clock(next.time - now),
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    if (currentRestricted != null) {
                        Text(
                            "এখন " + currentRestricted.title + " (" +
                                (if (currentRestricted.ruling == TimeRuling.FORBIDDEN) "নিষিদ্ধ" else "মাকরুহ") +
                                " সময়) — " + BnFormat.time(currentRestricted.end, tz) + " পর্যন্ত",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center
                        )
                    }
                    Text(
                        settings.locationName + " • বিস্তারিত দেখতে ট্যাপ করুন",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // ---------- 3. Today's five prayers, start-end, sunrise & sunset ----------
        item {
            HoloBox(tilt = tilt, modifier = Modifier.fillMaxWidth(), tint = GlassColors.Aqua) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                        .clickable { onOpenPrayer() },
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "আজকের নামাজের সময়সূচি",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        SunChip("সূর্যোদয়", schedule.times.sunrise?.let { BnFormat.time(it, tz) } ?: "—")
                        SunChip("সূর্যাস্ত", schedule.times.maghrib?.let { BnFormat.time(it, tz) } ?: "—")
                    }
                    HorizontalDivider(color = Color.White.copy(alpha = 0.5f))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text("ওয়াক্ত", Modifier.weight(1.1f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("শুরু", Modifier.weight(1f), fontSize = 12.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                        Text("শেষ", Modifier.weight(1f), fontSize = 12.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
                    }
                    if (schedule.windows.isEmpty()) {
                        Text("এই অবস্থানের জন্য সময় নির্ণয় করা যায়নি।")
                    }
                    schedule.windows.forEach { w ->
                        val current = w.name == schedule.currentName
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(if (current) Modifier.glassHighlight() else Modifier)
                                .padding(vertical = 7.dp, horizontal = if (current) 8.dp else 0.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                w.name + if (current) " ●" else "",
                                Modifier.weight(1.1f),
                                fontWeight = if (current) FontWeight.Bold else FontWeight.Medium,
                                color = if (current) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                            Text(BnFormat.time(w.start, tz), Modifier.weight(1f), textAlign = TextAlign.Center, fontSize = 14.sp)
                            Text(BnFormat.time(w.end, tz), Modifier.weight(1f), textAlign = TextAlign.End, fontSize = 14.sp)
                        }
                    }
                    Text(
                        "এশার শেষ = পরদিনের ফজরের শুরু। নিষিদ্ধ ও মাকরুহ সময় দেখতে ট্যাপ করুন।",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // ---------- 4. Ramadan teaser ----------
        item {
            HoloBox(tilt = tilt, modifier = Modifier.fillMaxWidth(), tint = GlassColors.Gold) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                        .clickable { onOpenRamadan() },
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        "রমজান",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        if (ramadan.inRamadan) {
                            "রমজানের " + BnFormat.number(ramadan.dayOfRamadan) + " তারিখ চলছে"
                        } else {
                            "রমজান শুরু হতে আর প্রায় " + BnFormat.number(ramadan.daysUntil) + " দিন"
                        },
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        "সাহরি-ইফতার, আমল ও ট্র্যাকারের জন্য ট্যাপ করুন (চাঁদ দেখা সাপেক্ষে)",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // ---------- 5. Daily ayah, hadith, dua: three separate boxes ----------
        item { DailyBox(DailyKind.AYAH, daily, dayOfYear, GlassColors.Aqua, tilt) }
        item { DailyBox(DailyKind.HADITH, daily, dayOfYear, GlassColors.Lilac, tilt) }
        item { DailyBox(DailyKind.DUA, daily, dayOfYear, GlassColors.Rose, tilt) }
    }
}

@Composable
private fun DailyBox(
    kind: DailyKind,
    daily: Map<DailyKind, List<com.esoislamerpothe.app.core.content.DailyItem>>,
    dayOfYear: Int,
    tint: Color,
    tilt: androidx.compose.runtime.State<Offset>
) {
    val item = DailyContent.pick(daily[kind] ?: emptyList(), dayOfYear)
    HoloBox(tilt = tilt, modifier = Modifier.fillMaxWidth(), tint = tint, depth = 0.8f) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                kind.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            if (item == null) {
                Text(
                    "এই বিভাগের কনটেন্ট লোড করা যায়নি।",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                ContentEntry(item)
            }
        }
    }
}

/** Circular progress ring: how much of the current waqt has passed. */
@Composable
private fun WaqtRing(progress: Float, modifier: Modifier = Modifier) {
    val track = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
    val colors = listOf(GlassColors.Mint, GlassColors.Aqua, GlassColors.Lilac, GlassColors.Gold, GlassColors.Mint)
    Canvas(modifier = modifier) {
        val strokeW = 16.dp.toPx()
        val d = size.minDimension - strokeW
        val topLeft = Offset(strokeW / 2f, strokeW / 2f)
        val arcSize = Size(d, d)
        drawArc(
            color = track,
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeW)
        )
        rotate(degrees = -90f, pivot = Offset(size.width / 2f, size.height / 2f)) {
            drawArc(
                brush = Brush.sweepGradient(colors, Offset(size.width / 2f, size.height / 2f)),
                startAngle = 0f,
                sweepAngle = 360f * progress,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeW, cap = StrokeCap.Round)
            )
        }
    }
}

@Composable
private fun SunChip(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
    }
}

/** Soft glass highlight behind the currently running prayer row. */
private fun Modifier.glassHighlight(): Modifier =
    this
        .clip(RoundedCornerShape(12.dp))
        .background(
            Brush.horizontalGradient(
                listOf(
                    GlassColors.Mint.copy(alpha = 0.55f),
                    Color.White.copy(alpha = 0.35f)
                )
            )
        )
