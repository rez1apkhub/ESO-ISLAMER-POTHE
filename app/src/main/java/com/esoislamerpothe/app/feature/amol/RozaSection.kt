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
import com.esoislamerpothe.app.core.amol.AmolCodec
import com.esoislamerpothe.app.core.amol.Gender
import com.esoislamerpothe.app.core.amol.LocalDay
import com.esoislamerpothe.app.core.common.BnFormat
import com.esoislamerpothe.app.core.ramadan.RamadanCalc
import com.esoislamerpothe.app.core.ramadan.RamadanTrackerStore
import com.esoislamerpothe.app.ui.components.GlassCard
import com.esoislamerpothe.app.ui.components.GlassChip
import com.esoislamerpothe.app.ui.components.GlassTokens

private val Warn = Color(0xFFFFB38A)

/** Reason codes for a missed Ramadan fast (all of them need a later kaza). */
private val REASONS = listOf('i' to "অসুস্থতা", 't' to "সফর", 'h' to "ঋতুকাল/নিফাস", 'o' to "অন্য কারণ")

/** Optional nafl-fast labels (names only, stored as a code). */
private val NAFL_TYPES = listOf(
    'm' to "সোমবার", 't' to "বৃহস্পতিবার", 'b' to "আইয়ামে বীজ",
    'a' to "আশুরা", 'r' to "আরাফা", 's' to "শাওয়ালের ছয়", 'o' to "অন্যান্য"
)

private fun reasonName(c: Char) = REASONS.firstOrNull { it.first == c }?.second ?: "অন্য কারণ"

@Composable
fun RozaSection(m: AmolModel, now: Long) {
    val context = LocalContext.current
    val ps = m.ps
    val tz = ps.timeZone
    val status = remember(now / 3_600_000) { RamadanCalc.status(now, ps.timeZoneId, ps.hijriOffset) }
    val tracker = remember { RamadanTrackerStore(context) }
    var bits by remember(status.hijriYear) { mutableStateOf(tracker.load(status.hijriYear)) }
    var askDay by remember { mutableStateOf<Int?>(null) }
    val today = LocalDay.of(now, tz)

    fun fasted(day: Int) = bits[(day - 1) * RamadanTrackerStore.KINDS]

    fun setFasted(day: Int, v: Boolean) {
        val b = bits.toMutableList()
        b[(day - 1) * RamadanTrackerStore.KINDS] = v
        tracker.save(status.hijriYear, b)
        bits = b
    }

    fun markFasted(day: Int) {
        setFasted(day, true)
        m.saveKaza(m.kaza.filterNot { it.hijriYear == status.hijriYear && it.day == day && !it.done })
    }

    fun markMissed(day: Int, reason: Char) {
        setFasted(day, false)
        val rest = m.kaza.filterNot { it.hijriYear == status.hijriYear && it.day == day }
        m.saveKaza(rest + AmolCodec.KazaRoza(status.hijriYear, day, reason, false))
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // ---------- Ramadan fard fasts ----------
        GlassCard(modifier = Modifier.fillMaxWidth(), reading = true) {
            Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("রমজানের ফরজ রোজা", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = GlassTokens.Gold)
                if (status.inRamadan) {
                    val d = status.dayOfRamadan.coerceIn(1, RamadanTrackerStore.DAYS)
                    val kazaToday = m.kaza.any { it.hijriYear == status.hijriYear && it.day == d && !it.done }
                    Text(
                        "রমজানের " + BnFormat.number(d) + " তারিখ — " +
                            when {
                                fasted(d) -> "রোজা রেখেছি ✓"
                                kazaToday -> "রাখিনি (কাজা বাকি)"
                                else -> "এখনও নিশ্চিত করা হয়নি"
                            },
                        fontSize = 14.sp
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        GlassChip("রোজা রেখেছি", fasted(d), Modifier.weight(1f), compact = true) { markFasted(d) }
                        GlassChip("রাখিনি", kazaToday, Modifier.weight(1f), accent = Warn, compact = true) { askDay = d }
                    }
                    Text("আগের দিনের হিসাব ঠিক করতে সংখ্যায় ট্যাপ করুন:", fontSize = 11.sp, color = GlassTokens.Ivory.copy(alpha = 0.75f))
                    (1..d).chunked(6).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            row.forEach { day ->
                                val k = m.kaza.any { it.hijriYear == status.hijriYear && it.day == day && !it.done }
                                GlassChip(
                                    BnFormat.number(day),
                                    fasted(day),
                                    Modifier.weight(1f),
                                    accent = if (k) Warn else GlassTokens.Gold
                                ) { askDay = day }
                            }
                            repeat(6 - row.size) { androidx.compose.foundation.layout.Spacer(Modifier.weight(1f)) }
                        }
                    }
                } else {
                    Text(
                        "এখন রমজান চলছে না। রমজান শুরু হলে এখানে প্রতিদিনের রোজা চিহ্নিত করতে পারবেন। রমজান শুরু হতে প্রায় " +
                            BnFormat.number(status.daysUntil) + " দিন।",
                        fontSize = 13.sp
                    )
                }
                val count = (1..RamadanTrackerStore.DAYS).count { fasted(it) }
                Text(
                    "এই বছরের রমজানে রোজা চিহ্নিত: " + BnFormat.number(count) + " / " + BnFormat.number(status.length),
                    fontSize = 12.sp,
                    color = GlassTokens.Ivory.copy(alpha = 0.85f)
                )
            }
        }

        // ---------- Kaza fasts ----------
        val pending = m.kaza.filter { !it.done }
        GlassCard(modifier = Modifier.fillMaxWidth(), reading = true) {
            Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    "কাজা রোজা (বাকি: " + BnFormat.number(pending.size) + ")",
                    fontSize = 16.sp, fontWeight = FontWeight.Bold,
                    color = if (pending.isEmpty()) GlassTokens.Gold else Warn
                )
                if (pending.isEmpty()) {
                    Text("কোনো কাজা রোজা বাকি নেই।", fontSize = 12.sp)
                }
                pending.forEach { k ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "রমজান " + BnFormat.number(k.hijriYear) + " হিজরি — " + BnFormat.number(k.day) + " তারিখ (" + reasonName(k.reason) + ")",
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1f)
                        )
                        GlassChip("আদায় হয়েছে", false, compact = true) {
                            m.saveKaza(m.kaza.map { if (it === k) it.copy(done = true) else it })
                        }
                    }
                }
                val done = m.kaza.count { it.done }
                if (done > 0) Text("আদায়কৃত কাজা: " + BnFormat.number(done), fontSize = 11.sp, color = GlassTokens.Ivory.copy(alpha = 0.7f))
            }
        }

        // ---------- Nafl fasts ----------
        val todayCode = m.nafl[today]
        GlassCard(modifier = Modifier.fillMaxWidth(), reading = true) {
            Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("নফল রোজা", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = GlassTokens.Gold)
                Text(
                    if (todayCode != null) "আজ নফল রোজা রেখেছি ✓ (" + (NAFL_TYPES.firstOrNull { it.first == todayCode }?.second ?: "অন্যান্য") + ")"
                    else "আজ নফল রোজা রাখলে ধরন বেছে টিক দিন:",
                    fontSize = 13.sp
                )
                NAFL_TYPES.chunked(4).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        row.forEach { (code, name) ->
                            GlassChip(name, todayCode == code, Modifier.weight(1f), compact = true) { m.setNafl(today, code) }
                        }
                        repeat(4 - row.size) { androidx.compose.foundation.layout.Spacer(Modifier.weight(1f)) }
                    }
                }
                if (todayCode != null) GlassChip("আজকের নফল রোজা মুছুন", false, Modifier.fillMaxWidth(), compact = true) { m.setNafl(today, null) }
                val yearStart = today - 365
                val n = m.nafl.keys.count { it in yearStart..today }
                Text("গত এক বছরে নফল রোজা: " + BnFormat.number(n) + " দিন", fontSize = 12.sp, color = GlassTokens.Ivory.copy(alpha = 0.85f))
            }
        }

        if (m.profile.gender == Gender.FEMALE) {
            Text(
                "ঋতুকাল বা নিফাসের কারণে ছুটে যাওয়া রমজানের রোজা \"রাখিনি → ঋতুকাল/নিফাস\" দিয়ে কাজা তালিকায় যোগ করুন।",
                fontSize = 11.sp,
                color = GlassTokens.Ivory.copy(alpha = 0.75f),
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }

    val ask = askDay
    if (ask != null) {
        AlertDialog(
            onDismissRequest = { askDay = null },
            title = { Text("রমজানের " + BnFormat.number(ask) + " তারিখ") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassChip("রোজা রেখেছি", fasted(ask), Modifier.fillMaxWidth(), compact = true) { markFasted(ask); askDay = null }
                    Text("রাখিনি — কারণ:", fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
                    REASONS.filter { it.first != 'h' || m.profile.gender == Gender.FEMALE }.forEach { (code, name) ->
                        GlassChip(name, false, Modifier.fillMaxWidth(), accent = Warn, compact = true) { markMissed(ask, code); askDay = null }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { askDay = null }) { Text("বন্ধ") } }
        )
    }
}
