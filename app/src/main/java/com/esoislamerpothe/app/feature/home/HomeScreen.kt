package com.esoislamerpothe.app.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.esoislamerpothe.app.core.amol.AmolStore
import com.esoislamerpothe.app.core.amol.PrayerTracking
import com.esoislamerpothe.app.core.amol.SlotState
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
import com.esoislamerpothe.app.core.ramadan.RamadanTrackerStore
import com.esoislamerpothe.app.ui.components.ContentEntry
import com.esoislamerpothe.app.ui.components.GlassActionButton
import com.esoislamerpothe.app.ui.components.GlassCard
import com.esoislamerpothe.app.ui.components.GlassSectionContainer
import com.esoislamerpothe.app.ui.components.GlassTokens
import com.esoislamerpothe.app.ui.components.entrance
import kotlinx.coroutines.delay
import java.util.Calendar

private val Gold = GlassTokens.Gold
private val Ivory = GlassTokens.Ivory
private val GlowGreen = Color(0xFF4DFF9A)
private val glowStyle = androidx.compose.ui.text.TextStyle(
    shadow = androidx.compose.ui.graphics.Shadow(
        color = Color(0xFF4DFF9A),
        offset = androidx.compose.ui.geometry.Offset.Zero,
        blurRadius = 18f
    )
)

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onOpenPrayer: () -> Unit = {},
    onOpenQibla: () -> Unit = {},
    onOpenNotify: () -> Unit = {},
    onOpenTasbih: () -> Unit = {},
    onOpenAmol: () -> Unit = {},
    onOpenRamadan: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onOpenReader: (Int, Int) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val settings = remember { PrayerSettingsStore(context).load() }
    val daily = remember { DailyContent.load(context) }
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
    val fastedDays = remember(ramadan.hijriYear) {
        val bits = RamadanTrackerStore(context).load(ramadan.hijriYear)
        (0 until RamadanTrackerStore.DAYS).count { bits[it * RamadanTrackerStore.KINDS] }
    }
    val amolStore = remember { AmolStore(context) }
    val amolProfile = remember { amolStore.profile() }
    val amolCounts = if (amolProfile == null) null else remember(minuteKey) {
        val marks = amolStore.marks()
        val periods = amolStore.periods()
        val views = PrayerTracking.allViews(settings, marks, periods, amolProfile, now)
        val tzDay = com.esoislamerpothe.app.core.amol.LocalDay.of(now, tz)
        val todayV = views.filter { it.slot.day == tzDay && it.state != SlotState.EXEMPT && it.slot.start <= now }
        val confirmed = todayV.count {
            it.state == SlotState.ALONE || it.state == SlotState.JAMAAT || it.state == SlotState.MISSED || it.state == SlotState.KAZA_DONE
        }
        Triple(confirmed to todayV.size, views.count { it.state == SlotState.MISSED }, views.count { it.state == SlotState.PENDING })
    }
    val quranLast = remember { com.esoislamerpothe.app.core.quran.QuranStore(context).lastRead() }
    val quranInfo = remember(quranLast) {
        quranLast?.let { runCatching { com.esoislamerpothe.app.core.quran.QuranRepository.index(context)[it.surah - 1] }.getOrNull() }
    }
    val dayOfYear = remember(hourKey) {
        Calendar.getInstance(tz).apply { timeInMillis = now }.get(Calendar.DAY_OF_YEAR)
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(
            start = GlassTokens.ScreenPadding,
            end = GlassTokens.ScreenPadding,
            top = 12.dp,
            bottom = 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(GlassTokens.Gap)
    ) {
        // ---------- Header (compact) ----------
        item {
            GlassCard(modifier = Modifier.fillMaxWidth().entrance(0), reading = true) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            "আসসালামু আলাইকুম",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Gold
                        )
                        Text(
                            BnFormat.weekday(now, tz) + ", " + BnFormat.dayAndMonth(now, tz) +
                                " · " + hijri.format(),
                            fontSize = 11.sp,
                            color = Ivory.copy(alpha = 0.9f),
                            maxLines = 1
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.LocationOn,
                                contentDescription = null,
                                tint = Gold,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                " " + settings.locationName,
                                fontSize = 11.sp,
                                color = Ivory.copy(alpha = 0.85f),
                                maxLines = 1
                            )
                        }
                        Text(
                            BnFormat.timeSeconds(now, tz),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = GlowGreen,
                            style = glowStyle
                        )
                        Text(
                            "Developed by Md. Rezwanul Islam",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = GlowGreen,
                            style = glowStyle
                        )
                    }
                    GlassCard(
                        modifier = Modifier.size(36.dp),
                        shape = CircleShape,
                        onClick = onOpenSettings
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Filled.Settings,
                                contentDescription = "সেটিংস",
                                tint = Gold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        // ---------- Current waqt (large) then upcoming waqt ----------
        item {
            GlassCard(modifier = Modifier.fillMaxWidth().entrance(1), onClick = onOpenPrayer) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("বর্তমান ওয়াক্ত", fontSize = 13.sp, color = Ivory.copy(alpha = 0.85f))
                    if (active != null) {
                        Text(
                            active.name,
                            fontSize = 38.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Gold
                        )
                        Text(
                            BnFormat.time(active.start, tz) + " – " + BnFormat.time(active.end, tz),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = Ivory
                        )
                        Text(
                            BnFormat.clock(active.end - now),
                            fontSize = 36.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Ivory
                        )
                        Text(
                            if (active.isPrayerTime) "ওয়াক্ত শেষ হতে বাকি" else "পরবর্তী ওয়াক্ত শুরু হতে বাকি",
                            fontSize = 12.sp,
                            color = Ivory.copy(alpha = 0.75f)
                        )
                        GoldProgress(active.progress(now))
                    } else {
                        Text("এই অবস্থানের জন্য সময় নির্ণয় করা যায়নি।", color = Ivory)
                    }
                    if (currentRestricted != null) {
                        Text(
                            "এখন " + currentRestricted.title + " (" +
                                (if (currentRestricted.ruling == TimeRuling.FORBIDDEN) "নিষিদ্ধ" else "মাকরুহ") +
                                " সময়) — " + BnFormat.time(currentRestricted.end, tz) + " পর্যন্ত",
                            fontSize = 12.sp,
                            color = Color(0xFFFFC9A8)
                        )
                    }
                    HorizontalDivider(color = Gold.copy(alpha = 0.28f))
                    Text("আগামী ওয়াক্ত", fontSize = 12.sp, color = Ivory.copy(alpha = 0.8f))
                    if (next != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(next.name, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Gold)
                                Text(
                                    "শুরু " + BnFormat.time(next.time, tz),
                                    fontSize = 12.sp,
                                    color = Ivory.copy(alpha = 0.9f)
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    BnFormat.clock(next.time - now),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Ivory
                                )
                                Text("শুরু হতে বাকি", fontSize = 11.sp, color = Ivory.copy(alpha = 0.7f))
                            }
                        }
                    }
                }
            }
        }

        // ---------- Last Quran reading ----------
        if (quranLast != null && quranInfo != null) {
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth().entrance(2),
                    reading = true,
                    onClick = { onOpenReader(quranLast.surah, quranLast.ayah) }
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("সর্বশেষ কোরআন পাঠ", fontSize = 12.sp, color = Ivory.copy(alpha = 0.85f))
                        Text(
                            quranInfo.name + " · আয়াত " + BnFormat.digits(quranLast.ayah.toString()),
                            fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Gold
                        )
                    }
                }
            }
        }

        // ---------- Quick actions ----------
        item {
            Row(
                modifier = Modifier.fillMaxWidth().entrance(2),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlassActionButton("তাসবিহ", Modifier.weight(1f), onOpenTasbih) { GoldIcon(Icons.Filled.TouchApp) }
                GlassActionButton("কিবলা", Modifier.weight(1f), onOpenQibla) { GoldIcon(Icons.Filled.Explore) }
                GlassActionButton("আমল", Modifier.weight(1f), onOpenAmol) { GoldIcon(Icons.Filled.CheckCircle) }
                GlassActionButton("রমজান", Modifier.weight(1f), onOpenRamadan) { GoldIcon(Icons.Filled.NightsStay) }
            }
        }

        // ---------- Five prayers, sunrise, sunset ----------
        item {
            GlassCard(modifier = Modifier.fillMaxWidth().entrance(3), onClick = onOpenPrayer) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("আজকের নামাজের সময়সূচি", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Gold)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        SunChip("সূর্যোদয়", schedule.times.sunrise?.let { BnFormat.time(it, tz) } ?: "—")
                        SunChip("সূর্যাস্ত", schedule.times.maghrib?.let { BnFormat.time(it, tz) } ?: "—")
                    }
                    HorizontalDivider(color = Gold.copy(alpha = 0.28f))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text("ওয়াক্ত", Modifier.weight(1.1f), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Ivory.copy(alpha = 0.8f))
                        Text("শুরু", Modifier.weight(1f), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Ivory.copy(alpha = 0.8f), textAlign = TextAlign.Center)
                        Text("শেষ", Modifier.weight(1f), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Ivory.copy(alpha = 0.8f), textAlign = TextAlign.End)
                    }
                    if (schedule.windows.isEmpty()) {
                        Text("এই অবস্থানের জন্য সময় নির্ণয় করা যায়নি।", color = Ivory)
                    }
                    schedule.windows.forEach { w ->
                        val current = w.name == schedule.currentName
                        val rowShape = RoundedCornerShape(12.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(
                                    if (current) {
                                        Modifier
                                            .clip(rowShape)
                                            .background(Gold.copy(alpha = 0.16f))
                                            .border(1.dp, Gold.copy(alpha = 0.55f), rowShape)
                                    } else {
                                        Modifier
                                    }
                                )
                                .padding(vertical = 8.dp, horizontal = if (current) 10.dp else 0.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                w.name + if (current) " ●" else "",
                                Modifier.weight(1.1f),
                                fontWeight = if (current) FontWeight.ExtraBold else FontWeight.Medium,
                                color = if (current) Gold else Ivory
                            )
                            Text(BnFormat.time(w.start, tz), Modifier.weight(1f), textAlign = TextAlign.Center, fontSize = 14.sp, color = Ivory)
                            Text(BnFormat.time(w.end, tz), Modifier.weight(1f), textAlign = TextAlign.End, fontSize = 14.sp, color = Ivory)
                        }
                    }
                    Text(
                        "এশার শেষ = পরদিনের ফজরের শুরু। নিষিদ্ধ ও মাকরুহ সময় দেখতে ট্যাপ করুন।",
                        fontSize = 11.sp,
                        color = Ivory.copy(alpha = 0.7f)
                    )
                }
            }
        }

        // ---------- Daily reading ----------
        item {
            GlassSectionContainer("আজকের পাঠ", Modifier.entrance(4)) {
                Column(verticalArrangement = Arrangement.spacedBy(GlassTokens.Gap)) {
                    DailyCard(DailyKind.AYAH, daily, dayOfYear)
                    DailyCard(DailyKind.HADITH, daily, dayOfYear)
                    DailyCard(DailyKind.DUA, daily, dayOfYear)
                }
            }
        }

        // ---------- Worship dashboard: amol tracker + Ramadan / fasting ----------
        item {
            GlassSectionContainer("ইবাদত ড্যাশবোর্ড", Modifier.entrance(5)) {
              Column(verticalArrangement = Arrangement.spacedBy(GlassTokens.Gap)) {
                if (amolCounts != null) {
                    GlassCard(modifier = Modifier.fillMaxWidth(), onClick = onOpenAmol) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("আমল ট্র্যাকার", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Gold)
                            Text(
                                "আজ নামাজ নিশ্চিত: " + BnFormat.number(amolCounts.first.first) + "/" + BnFormat.number(amolCounts.first.second),
                                fontSize = 14.sp, color = Ivory
                            )
                            Text(
                                "কাজা বাকি: " + BnFormat.number(amolCounts.second) + " • নিশ্চিত করা বাকি: " + BnFormat.number(amolCounts.third),
                                fontSize = 12.sp,
                                color = if (amolCounts.second + amolCounts.third > 0) Color(0xFFFFB38A) else Ivory.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
                GlassCard(modifier = Modifier.fillMaxWidth(), onClick = onOpenRamadan) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("রমজান ও রোজা", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Gold)
                        if (ramadan.inRamadan) {
                            Text(
                                "রমজানের " + BnFormat.number(ramadan.dayOfRamadan) + " তারিখ চলছে",
                                fontSize = 14.sp,
                                color = Ivory
                            )
                            Text(
                                "রোজা চিহ্নিত: " + BnFormat.number(fastedDays) + " / " + BnFormat.number(ramadan.length),
                                fontSize = 12.sp,
                                color = Ivory.copy(alpha = 0.85f)
                            )
                            GoldProgress(fastedDays.toFloat() / ramadan.length.coerceAtLeast(1))
                        } else {
                            Text(
                                "রমজান শুরু হতে আর প্রায় " + BnFormat.number(ramadan.daysUntil) + " দিন",
                                fontSize = 14.sp,
                                color = Ivory
                            )
                        }
                        Text(
                            "সাহরি-ইফতার, আমল ও ট্র্যাকার (চাঁদ দেখা সাপেক্ষে)",
                            fontSize = 11.sp,
                            color = Ivory.copy(alpha = 0.7f)
                        )
                    }
                }
              }
            }
        }
    }
}

@Composable
private fun GoldIcon(icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Icon(icon, contentDescription = null, tint = Gold, modifier = Modifier.size(26.dp))
}

@Composable
private fun DailyCard(kind: DailyKind, daily: Map<DailyKind, List<DailyItem>>, dayOfYear: Int) {
    val item = DailyContent.pick(daily[kind] ?: emptyList(), dayOfYear)
    // Reading surface: more opaque glass so Arabic and long text stay perfectly legible.
    GlassCard(modifier = Modifier.fillMaxWidth(), reading = true) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("✦ " + kind.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Gold)
            if (item == null) {
                Text("এই বিভাগের কনটেন্ট লোড করা যায়নি।", fontSize = 13.sp, color = Ivory.copy(alpha = 0.85f))
            } else {
                ContentEntry(item)
            }
        }
    }
}

@Composable
private fun SunChip(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 12.sp, color = Ivory.copy(alpha = 0.8f))
        Text(value, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Gold)
    }
}

@Composable
private fun GoldProgress(progress: Float) {
    val p = progress.coerceIn(0f, 1f)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(Color.Black.copy(alpha = 0.30f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(p)
                .fillMaxHeight()
                .clip(RoundedCornerShape(3.dp))
                .background(Brush.horizontalGradient(listOf(GlassTokens.GoldDeep, Gold)))
        )
    }
}
