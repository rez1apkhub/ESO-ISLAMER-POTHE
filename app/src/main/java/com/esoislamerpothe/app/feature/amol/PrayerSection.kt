package com.esoislamerpothe.app.feature.amol

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.esoislamerpothe.app.core.amol.Gender
import com.esoislamerpothe.app.core.amol.LocalDay
import com.esoislamerpothe.app.core.amol.Period
import com.esoislamerpothe.app.core.amol.PrayerMark
import com.esoislamerpothe.app.core.amol.PrayerTracking
import com.esoislamerpothe.app.core.amol.SlotState
import com.esoislamerpothe.app.core.amol.SlotView
import com.esoislamerpothe.app.core.common.BnFormat
import com.esoislamerpothe.app.core.notify.NotifySettingsStore
import com.esoislamerpothe.app.ui.components.GlassCard
import com.esoislamerpothe.app.ui.components.GlassChip
import com.esoislamerpothe.app.ui.components.GlassTokens
import com.esoislamerpothe.app.ui.components.StatTile

private val Warn = Color(0xFFFFB38A)

@Composable
fun PrayerSection(m: AmolModel, now: Long, onOpenNotify: () -> Unit) {
    val ps = m.ps
    val tz = ps.timeZone
    val profile = m.profile
    val views = remember(m.marks, m.periods, now / 60_000) {
        PrayerTracking.allViews(ps, m.marks, m.periods, profile, now)
    }
    val today = LocalDay.of(now, tz)
    val todayViews = views.filter { it.slot.day == today }
    val pendingOld = views.filter { it.state == SlotState.PENDING && it.slot.day != today }
    val kaza = views.filter { it.state == SlotState.MISSED }
    val required = todayViews.filter { it.state != SlotState.EXEMPT && it.slot.start <= now }
    val confirmedToday = required.count {
        it.state == SlotState.ALONE || it.state == SlotState.JAMAAT || it.state == SlotState.MISSED || it.state == SlotState.KAZA_DONE
    }
    val unconfirmed = views.count { it.state == SlotState.PENDING }
    val notifyOn = NotifySettingsStore(LocalContext.current).load().enabled

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        GlassCard(modifier = Modifier.fillMaxWidth(), reading = true) {
            Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    StatTile(BnFormat.number(confirmedToday) + "/" + BnFormat.number(required.size), "আজ নিশ্চিত")
                    StatTile(BnFormat.number(unconfirmed), "নিশ্চিত বাকি", color = if (unconfirmed > 0) Warn else GlassTokens.Gold)
                    StatTile(BnFormat.number(kaza.size), "কাজা বাকি", color = if (kaza.isNotEmpty()) Warn else GlassTokens.Gold)
                }
                Text(
                    "ওয়াক্ত শেষে নিশ্চিত করুন। \"পড়িনি\" দিলে কাজা তালিকায় যাবে; কাজা আদায় না হওয়া পর্যন্ত স্মরণ আসবে।",
                    fontSize = 10.sp,
                    color = GlassTokens.Ivory.copy(alpha = 0.75f)
                )
                if (!notifyOn) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "বিজ্ঞপ্তি বন্ধ — কাজা স্মরণ আসবে না।",
                            fontSize = 10.sp,
                            color = Warn,
                            modifier = Modifier.weight(1f)
                        )
                        GlassChip("চালু করুন", false, compact = true, onClick = onOpenNotify)
                    }
                }
            }
        }

        if (profile.gender == Gender.FEMALE) PeriodCard(m, now)

        GroupCard("আজকের নামাজ", todayViews, m, tz, "আজকের জন্য ওয়াক্ত নির্ণয় করা যায়নি।")
        if (pendingOld.isNotEmpty()) {
            GroupCard("নিশ্চিত করা বাকি (${BnFormat.number(pendingOld.size)})", pendingOld.takeLast(40).reversed(), m, tz, "")
            if (pendingOld.size > 40) Note("আরও ${BnFormat.number(pendingOld.size - 40)}টি পুরোনো ওয়াক্ত বাকি আছে।")
        }
        if (kaza.isNotEmpty()) {
            GroupCard("কাজা তালিকা (${BnFormat.number(kaza.size)})", kaza.takeLast(40).reversed(), m, tz, "")
            if (kaza.size > 40) Note("আরও ${BnFormat.number(kaza.size - 40)}টি কাজা আছে।")
        }
    }
}

/** One card holding many compact prayer rows. */
@Composable
private fun GroupCard(title: String, views: List<SlotView>, m: AmolModel, tz: java.util.TimeZone, emptyText: String) {
    GlassCard(modifier = Modifier.fillMaxWidth(), reading = true) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = GlassTokens.Gold)
            if (views.isEmpty() && emptyText.isNotEmpty()) Note(emptyText)
            views.forEachIndexed { i, v ->
                if (i > 0) androidx.compose.material3.HorizontalDivider(color = GlassTokens.Gold.copy(alpha = 0.18f))
                SlotRow(v, m, tz)
            }
        }
    }
}

@Composable
internal fun Heading(t: String) {
    Text(t, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = GlassTokens.Gold, modifier = Modifier.padding(start = 4.dp, top = 4.dp))
}

@Composable
internal fun Note(t: String) {
    Text(t, fontSize = 11.sp, color = GlassTokens.Ivory.copy(alpha = 0.7f), modifier = Modifier.padding(horizontal = 4.dp))
}

private fun stateLabel(s: SlotState): String = when (s) {
    SlotState.UPCOMING -> "আসেনি"
    SlotState.OPEN -> "চলছে"
    SlotState.PENDING -> "নিশ্চিত করা বাকি"
    SlotState.ALONE -> "একা পড়েছি ✓"
    SlotState.JAMAAT -> "জামাতে পড়েছি ✓"
    SlotState.MISSED -> "কাজা বাকি"
    SlotState.KAZA_DONE -> "কাজা আদায় ✓"
    SlotState.EXEMPT -> "ঋতুকালীন ছাড়"
}

@Composable
private fun SlotRow(v: SlotView, m: AmolModel, tz: java.util.TimeZone) {
    val slot = v.slot
    val s = v.state
    val warn = s == SlotState.PENDING || s == SlotState.MISSED
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                PrayerTracking.NAMES[slot.index], fontSize = 15.sp, fontWeight = FontWeight.Bold,
                color = GlassTokens.Gold, modifier = Modifier.padding(end = 8.dp)
            )
            Text(
                BnFormat.dayAndMonth(slot.start, tz) + " · " + BnFormat.time(slot.start, tz) + "–" + BnFormat.time(slot.end, tz),
                fontSize = 10.sp, color = GlassTokens.Ivory.copy(alpha = 0.75f), modifier = Modifier.weight(1f)
            )
            Text(
                stateLabel(s), fontSize = 11.sp, fontWeight = FontWeight.Bold,
                color = if (warn) Warn else GlassTokens.Ivory
            )
        }
        when (s) {
            SlotState.UPCOMING, SlotState.EXEMPT -> {}
            SlotState.KAZA_DONE -> GlassChip("কাজা ফিরিয়ে নিন", false, compact = true) { m.mark(slot.key, PrayerMark.MISSED) }
            else -> Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                GlassChip("একা", s == SlotState.ALONE, Modifier.weight(1f), compact = true) { m.mark(slot.key, PrayerMark.ALONE) }
                GlassChip("জামাতে", s == SlotState.JAMAAT, Modifier.weight(1f), compact = true) { m.mark(slot.key, PrayerMark.JAMAAT) }
                if (s != SlotState.OPEN) {
                    GlassChip("পড়িনি", s == SlotState.MISSED, Modifier.weight(1f), accent = Warn, compact = true) { m.mark(slot.key, PrayerMark.MISSED) }
                }
                if (s == SlotState.MISSED) {
                    GlassChip("কাজা হয়েছে", false, Modifier.weight(1f), compact = true) { m.mark(slot.key, PrayerMark.KAZA_DONE) }
                }
            }
        }
    }
}

@Composable
private fun PeriodCard(m: AmolModel, now: Long) {
    val tz = m.ps.timeZone
    val ongoing = m.periods.lastOrNull { it.end == 0L }
    var askStart by remember { mutableStateOf<Boolean?>(null) } // null = closed, value = nifas?
    GlassCard(modifier = Modifier.fillMaxWidth(), reading = true) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("ঋতুকাল / নিফাস", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = GlassTokens.Gold)
            if (ongoing != null) {
                Text(
                    (if (ongoing.nifas) "নিফাস" else "ঋতুকাল") + " চলছে — শুরু: " +
                        BnFormat.dayAndMonth(ongoing.start, tz) + ", " + BnFormat.time(ongoing.start, tz),
                    fontSize = 13.sp
                )
                Text(
                    "এই সময়ের নামাজ কাজা তালিকায় যাবে না। পবিত্র হওয়ার পর নিচের বোতাম চাপুন।",
                    fontSize = 11.sp,
                    color = GlassTokens.Ivory.copy(alpha = 0.8f)
                )
                GlassChip("শেষ হয়েছে (এখন থেকে নামাজ শুরু)", false, Modifier.fillMaxWidth()) {
                    m.savePeriods(m.periods.map { if (it === ongoing) it.copy(end = now) else it })
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    GlassChip("ঋতুকাল শুরু", false, Modifier.weight(1f), compact = true) { askStart = false }
                    GlassChip("নিফাস শুরু", false, Modifier.weight(1f), compact = true) { askStart = true }
                }
            }
            val recent = m.periods.filter { it.end != 0L }.takeLast(3).reversed()
            recent.forEach { p ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        (if (p.nifas) "নিফাস: " else "ঋতুকাল: ") + BnFormat.dayAndMonth(p.start, tz) + " – " + BnFormat.dayAndMonth(p.end, tz),
                        fontSize = 12.sp,
                        modifier = Modifier.weight(1f)
                    )
                    GlassChip("মুছুন", false) { m.savePeriods(m.periods.filter { it !== p }) }
                }
            }
            Text(
                "ঋতুকালে নামাজ মাফ (কাজা নেই); ছুটে যাওয়া রমজানের রোজা পরে কাজা করতে হয়। সময়ের কিছু অংশ ওয়াক্তের বাইরে পড়লে সেই ওয়াক্ত আপনাকে নিজে নিশ্চিত করতে হবে।",
                fontSize = 10.sp,
                color = GlassTokens.Ivory.copy(alpha = 0.65f)
            )
        }
    }
    val nifas = askStart
    if (nifas != null) {
        val todayDay = LocalDay.of(now, tz)
        val fajrToday = PrayerTracking.slotsForDay(m.ps, todayDay).firstOrNull()?.start
        val fajrYesterday = PrayerTracking.slotsForDay(m.ps, todayDay - 1).firstOrNull()?.start
        fun begin(t: Long) {
            val start = maxOf(t, m.profile.startMillis)
            m.savePeriods(m.periods + Period(start, 0L, nifas))
            askStart = null
        }
        AlertDialog(
            onDismissRequest = { askStart = null },
            title = { Text("কখন শুরু হয়েছে?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassChip("এখন", false, Modifier.fillMaxWidth()) { begin(now) }
                    if (fajrToday != null && fajrToday < now) {
                        GlassChip("আজ ফজরের শুরু থেকে", false, Modifier.fillMaxWidth()) { begin(fajrToday) }
                    }
                    if (fajrYesterday != null) {
                        GlassChip("গতকাল ফজরের শুরু থেকে", false, Modifier.fillMaxWidth()) { begin(fajrYesterday) }
                    }
                    Text(
                        "যতটা আগে থেকে শুরু বেছে নেবেন, সেই সময়ের ওয়াক্তগুলো ছাড় হিসেবে গণ্য হবে। ট্র্যাকিং শুরুর আগের সময় ধরা হবে না।",
                        fontSize = 11.sp
                    )
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { askStart = null }) { Text("বাতিল") } }
        )
    }
}
