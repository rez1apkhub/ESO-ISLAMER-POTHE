package com.esoislamerpothe.app.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.esoislamerpothe.app.core.calendar.HijriCalendar
import com.esoislamerpothe.app.core.common.BnFormat
import com.esoislamerpothe.app.core.content.DailyContent
import com.esoislamerpothe.app.core.content.DailyItem
import com.esoislamerpothe.app.core.content.DailyKind
import com.esoislamerpothe.app.core.prayer.PrayerSchedule
import com.esoislamerpothe.app.core.prayer.PrayerSettingsStore
import com.esoislamerpothe.app.ui.components.GlassBox
import com.esoislamerpothe.app.ui.components.GlassColors
import kotlinx.coroutines.delay
import java.util.Calendar

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onOpenPrayer: () -> Unit = {}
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
    val schedule = remember(settings, minuteKey) { PrayerSchedule.daySchedule(settings, now) }
    val next = PrayerSchedule.next(settings, now)
    val hijri = remember(now / 3_600_000, settings) {
        HijriCalendar.fromMillis(now, settings.timeZoneId, settings.hijriOffset)
    }
    val dayOfYear = remember(now / 3_600_000) {
        Calendar.getInstance(tz).apply { timeInMillis = now }.get(Calendar.DAY_OF_YEAR)
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // ---------- Header ----------
        item {
            GlassBox(modifier = Modifier.fillMaxWidth(), tint = GlassColors.Gold) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        "আসসালামু আলাইকুম ওয়া রাহমাতুল্লাহ",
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

        // ---------- Prayer times ----------
        item {
            GlassBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenPrayer() },
                tint = GlassColors.Mint
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "আজকের নামাজের সময়সূচি",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        settings.locationName,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (next != null) {
                        Text(
                            "পরবর্তী: " + next.name + " (" + BnFormat.time(next.time, tz) + ") — বাকি " +
                                BnFormat.countdown(next.time - now),
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    // Sunrise / sunset
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        SunChip("সূর্যোদয়", schedule.times.sunrise?.let { BnFormat.time(it, tz) } ?: "—")
                        SunChip("সূর্যাস্ত", schedule.times.maghrib?.let { BnFormat.time(it, tz) } ?: "—")
                    }
                    HorizontalDivider(color = Color.White.copy(alpha = 0.5f))

                    // Header row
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
                                .then(
                                    if (current) {
                                        Modifier.glassHighlight()
                                    } else {
                                        Modifier
                                    }
                                )
                                .padding(vertical = 6.dp, horizontal = if (current) 8.dp else 0.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                w.name + if (current) " ●" else "",
                                Modifier.weight(1.1f),
                                fontWeight = if (current) FontWeight.Bold else FontWeight.Medium,
                                color = if (current) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                BnFormat.time(w.start, tz),
                                Modifier.weight(1f),
                                textAlign = TextAlign.Center,
                                fontSize = 14.sp
                            )
                            Text(
                                BnFormat.time(w.end, tz),
                                Modifier.weight(1f),
                                textAlign = TextAlign.End,
                                fontSize = 14.sp
                            )
                        }
                    }
                    Text(
                        "নিষিদ্ধ ও মাকরুহ সময়, অবস্থান ও গণনা পদ্ধতি দেখতে ট্যাপ করুন",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // ---------- Daily ayah / hadith / dua: three separate boxes ----------
        item {
            DailyBox(DailyKind.AYAH, DailyContent.pick(daily.getValue(DailyKind.AYAH), dayOfYear), GlassColors.Aqua)
        }
        item {
            DailyBox(DailyKind.HADITH, DailyContent.pick(daily.getValue(DailyKind.HADITH), dayOfYear), GlassColors.Lilac)
        }
        item {
            DailyBox(DailyKind.DUA, DailyContent.pick(daily.getValue(DailyKind.DUA), dayOfYear), GlassColors.Rose)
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

@Composable
private fun DailyBox(kind: DailyKind, item: DailyItem?, tint: Color) {
    GlassBox(modifier = Modifier.fillMaxWidth(), tint = tint) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                kind.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            if (item == null) {
                Text(
                    "যাচাইকৃত ও আলেম-অনুমোদিত কনটেন্ট যুক্ত হওয়ার পর এখানে প্রতিদিনের " +
                        when (kind) {
                            DailyKind.AYAH -> "আয়াত"
                            DailyKind.HADITH -> "হাদিস"
                            DailyKind.DUA -> "দোয়া"
                        } + " দেখানো হবে। অযাচাইকৃত কিছু দেখানো হয় না।",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(
                    item.arabic,
                    fontSize = 24.sp,
                    lineHeight = 40.sp,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
                if (item.transliteration.isNotEmpty()) {
                    Text(
                        item.transliteration,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Text(item.translation, style = MaterialTheme.typography.bodyLarge)
                Text(
                    "সূত্র: " + item.source +
                        (if (item.grade.isNotEmpty()) " | মান: " + item.grade else ""),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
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
