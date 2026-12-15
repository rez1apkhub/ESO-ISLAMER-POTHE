package com.esoislamerpothe.app.feature.amol

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.esoislamerpothe.app.core.amol.DashRange
import com.esoislamerpothe.app.core.amol.DashStats
import com.esoislamerpothe.app.core.amol.Dashboard
import com.esoislamerpothe.app.core.amol.LocalDay
import com.esoislamerpothe.app.core.amol.PrayerTracking
import com.esoislamerpothe.app.core.amol.SlotState
import com.esoislamerpothe.app.core.common.BnFormat
import com.esoislamerpothe.app.core.ramadan.RamadanCalc
import com.esoislamerpothe.app.core.ramadan.RamadanTrackerStore
import com.esoislamerpothe.app.core.tasbih.TasbihStatsCalc
import com.esoislamerpothe.app.core.tasbih.TasbihStore
import com.esoislamerpothe.app.ui.components.BarChart
import com.esoislamerpothe.app.ui.components.GlassCard
import com.esoislamerpothe.app.ui.components.GlassChip
import com.esoislamerpothe.app.ui.components.GlassTokens
import com.esoislamerpothe.app.ui.components.LabeledBar
import com.esoislamerpothe.app.ui.components.StatTile

private val Warn = Color(0xFFFFB38A)

/** Splits [from]..[to] into [parts] consecutive buckets (at least one day each). */
private fun buckets(from: Long, to: Long, parts: Int): List<Pair<Long, Long>> {
    val total = (to - from + 1).toInt().coerceAtLeast(1)
    val n = parts.coerceAtMost(total)
    val out = mutableListOf<Pair<Long, Long>>()
    var start = from
    for (i in 0 until n) {
        val len = total / n + if (i < total % n) 1 else 0
        out += start to (start + len - 1)
        start += len
    }
    return out
}

private fun sumBuckets(values: List<Int>, parts: Int): List<Float> {
    if (values.size <= parts) return values.map { it.toFloat() }
    val out = mutableListOf<Float>()
    val size = values.size
    var idx = 0
    for (i in 0 until parts) {
        val len = size / parts + if (i < size % parts) 1 else 0
        out += values.subList(idx, idx + len).sum().toFloat()
        idx += len
    }
    return out
}

@Composable
fun DashboardSection(m: AmolModel, now: Long) {
    val context = LocalContext.current
    val ps = m.ps
    val tz = ps.timeZone
    var range by remember { mutableStateOf(DashRange.WEEK) }
    val today = LocalDay.of(now, tz)
    val from = today - (range.days - 1)
    val prevTo = from - 1
    val prevFrom = prevTo - (range.days - 1)

    val stats = remember(range, m.version, now / 60_000) {
        Dashboard.compute(ps, m.profile, m.marks, m.periods, m.log, m.items, from, today, now)
    }
    val prev = remember(range, m.version, now / 60_000) {
        Dashboard.compute(ps, m.profile, m.marks, m.periods, m.log, m.items, prevFrom, prevTo, now)
    }
    val hasPrev = prevTo >= LocalDay.of(m.profile.startMillis, tz)
    val trend = remember(range, m.version, now / 60_000) {
        val parts = when (range) {
            DashRange.DAY -> 1
            DashRange.WEEK -> 7
            DashRange.MONTH -> 4
            DashRange.YEAR -> 12
        }
        val start = maxOf(from, LocalDay.of(m.profile.startMillis, tz))
        buckets(start, today, parts).map { (a, b) ->
            Dashboard.compute(ps, m.profile, m.marks, m.periods, m.log, m.items, a, b, now).index.toFloat()
        }
    }
    val streak = remember(m.version, now / 60_000) {
        Dashboard.compute(ps, m.profile, m.marks, m.periods, m.log, m.items, today - 364, today, now).streak
    }
    val kazaNow = remember(m.version, now / 60_000) {
        PrayerTracking.allViews(ps, m.marks, m.periods, m.profile, now).count { it.state == SlotState.MISSED }
    }
    val ramadan = remember(now / 3_600_000) { RamadanCalc.status(now, ps.timeZoneId, ps.hijriOffset) }
    val fard = remember(ramadan.hijriYear, m.version) {
        val b = RamadanTrackerStore(context).load(ramadan.hijriYear)
        (0 until RamadanTrackerStore.DAYS).count { b[it * RamadanTrackerStore.KINDS] }
    }
    val naflInRange = m.nafl.keys.count { it in from..today }
    val kazaRozaPending = m.kaza.count { !it.done }
    val tasbih = remember(now / 60_000) {
        TasbihStatsCalc.compute(TasbihStore(context).log(), today)
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            DashRange.entries.forEach { r ->
                GlassChip(r.label, range == r, Modifier.weight(1f), compact = true) { range = r }
            }
        }

        GlassCard(modifier = Modifier.fillMaxWidth(), reading = true) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("ব্যক্তিগত ইবাদত রিপোর্ট", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = GlassTokens.Gold)
                Text(range.label + " · আপনার সংরক্ষিত রেকর্ড", fontSize = 13.sp)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    StatTile(BnFormat.number(stats.done), "নামাজ")
                    StatTile(BnFormat.number(stats.goodTicks), "ভালো আমল")
                    StatTile(BnFormat.number(naflInRange), "নফল রোজা")
                }
            }
        }
        // ---------- Consistency index ----------
        GlassCard(modifier = Modifier.fillMaxWidth(), reading = true) {
            Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("ধারাবাহিকতা সূচক", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = GlassTokens.Gold)
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(BnFormat.number(stats.index), fontSize = 48.sp, fontWeight = FontWeight.ExtraBold, color = GlassTokens.Gold)
                    Column {
                        Text("/ ১০০", fontSize = 13.sp)
                        if (hasPrev) {
                            val d = stats.index - prev.index
                            Text(
                                (if (d > 0) "▲ +" else if (d < 0) "▼ −" else "• ") + BnFormat.number(Math.abs(d)) + " আগের সময়ের তুলনায়",
                                fontSize = 12.sp,
                                color = if (d < 0) Warn else GlassTokens.Gold
                            )
                        } else {
                            Text("তুলনার মতো আগের তথ্য নেই", fontSize = 12.sp)
                        }
                    }
                }
                if (trend.size > 1) {
                    BarChart(values = trend, labels = emptyList(), fixedMax = 100f, height = 70)
                    Text("সূচকের ধারা (পুরোনো → নতুন)", fontSize = 10.sp, color = GlassTokens.Ivory.copy(alpha = 0.6f))
                }
                Text(
                    "সূচক = ৬০% নামাজ + ২৫% (দিনে অন্তত ৩টি ভালো আমলের দিন) + ১৫% (গুনাহমুক্ত দিন)। এটি শুধু আপনার নিজের রেকর্ডের ধারাবাহিকতা মাপে; ঈমানের মাপকাঠি নয়।",
                    fontSize = 10.sp,
                    color = GlassTokens.Ivory.copy(alpha = 0.65f)
                )
            }
        }

        // ---------- Prayers ----------
        GlassCard(modifier = Modifier.fillMaxWidth(), reading = true) {
            Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("নামাজ", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = GlassTokens.Gold)
                if (stats.expected == 0) {
                    Text("এই সময়ে হিসাবযোগ্য নামাজ এখনও নেই।", fontSize = 12.sp)
                } else {
                    LabeledBar("আদায়", BnFormat.number(stats.done) + "/" + BnFormat.number(stats.expected), stats.prayerRate)
                    LabeledBar("জামাতে", BnFormat.number(stats.jamaat) + "/" + BnFormat.number(stats.done), stats.jamaatRate)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    StatTile(BnFormat.number(stats.missed), "ছুটে গেছে")
                    StatTile(BnFormat.number(stats.kazaMadeUp), "কাজা আদায়")
                    StatTile(BnFormat.number(kazaNow), "কাজা বাকি", color = if (kazaNow > 0) Warn else GlassTokens.Gold)
                    StatTile(BnFormat.number(stats.unconfirmed), "অনিশ্চিত", color = if (stats.unconfirmed > 0) Warn else GlassTokens.Gold)
                }
                if (stats.exempt > 0) Text("ঋতুকালীন ছাড়: " + BnFormat.number(stats.exempt) + " ওয়াক্ত", fontSize = 11.sp)
                if (stats.perDayPrayers.size > 1) {
                    val parts = if (range == DashRange.YEAR) 12 else stats.perDayPrayers.size
                    BarChart(values = sumBuckets(stats.perDayPrayers, parts), labels = emptyList(), height = 80)
                    Text(
                        if (range == DashRange.YEAR) "মাস অনুযায়ী আদায়কৃত ওয়াক্ত" else "দিন অনুযায়ী আদায়কৃত ওয়াক্ত (সর্বোচ্চ ৫)",
                        fontSize = 10.sp, color = GlassTokens.Ivory.copy(alpha = 0.6f)
                    )
                }
                Text("টানা পূর্ণ-নামাজের দিন: " + BnFormat.number(streak), fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }
        }

        // ---------- Good deeds & sins ----------
        GlassCard(modifier = Modifier.fillMaxWidth(), reading = true) {
            Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("ভালো আমল", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = GlassTokens.Gold)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    StatTile(BnFormat.number(stats.goodTicks), "মোট আমল")
                    StatTile(BnFormat.number(stats.goodDays), "৩+ আমলের দিন")
                }
                if (stats.perDayGood.size > 1) {
                    val parts = if (range == DashRange.YEAR) 12 else stats.perDayGood.size
                    BarChart(values = sumBuckets(stats.perDayGood, parts), labels = emptyList(), height = 70)
                }
            }
        }
        GlassCard(modifier = Modifier.fillMaxWidth(), reading = true) {
            Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("ভুল ও গুনাহ", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Warn)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    StatTile(BnFormat.number(stats.sinEntries), "মোট লিপিবদ্ধ", color = Warn)
                    StatTile(BnFormat.number(stats.days - stats.sinDays), "গুনাহমুক্ত দিন")
                }
                if (hasPrev) {
                    val d = stats.sinEntries - prev.sinEntries
                    Text(
                        if (d < 0) "আগের সময়ের চেয়ে " + BnFormat.number(-d) + "টি কম — আলহামদুলিল্লাহ।"
                        else if (d > 0) "আগের সময়ের চেয়ে " + BnFormat.number(d) + "টি বেশি। তাওবা ও সংযমের চেষ্টা চালিয়ে যান।"
                        else "আগের সময়ের সমান।",
                        fontSize = 12.sp
                    )
                }
                if (stats.perDaySin.size > 1) {
                    val parts = if (range == DashRange.YEAR) 12 else stats.perDaySin.size
                    BarChart(values = sumBuckets(stats.perDaySin, parts), labels = emptyList(), barColor = Warn, height = 70)
                }
            }
        }

        // ---------- Roza & tasbih ----------
        GlassCard(modifier = Modifier.fillMaxWidth(), reading = true) {
            Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("রোজা ও তাসবিহ", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = GlassTokens.Gold)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    StatTile(BnFormat.number(fard) + "/" + BnFormat.number(ramadan.length), "রমজানের রোজা")
                    StatTile(BnFormat.number(naflInRange), "নফল রোজা")
                    StatTile(BnFormat.number(kazaRozaPending), "কাজা রোজা বাকি", color = if (kazaRozaPending > 0) Warn else GlassTokens.Gold)
                }
                Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                    StatTile(BnFormat.number(tasbih.today), "আজ তাসবিহ")
                    StatTile(BnFormat.number(tasbih.last30Total), "গত ৩০ দিন")
                    StatTile(BnFormat.number(tasbih.lifetime), "মোট")
                }
            }
        }
    }
}
