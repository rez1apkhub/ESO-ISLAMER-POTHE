package com.esoislamerpothe.app.feature.tasbih

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.esoislamerpothe.app.core.amol.LocalDay
import com.esoislamerpothe.app.core.common.BnFormat
import com.esoislamerpothe.app.core.content.DailyContent
import com.esoislamerpothe.app.core.content.DailyItem
import com.esoislamerpothe.app.core.content.DailyKind
import com.esoislamerpothe.app.core.tasbih.DhikrCatalog
import com.esoislamerpothe.app.core.tasbih.TasbihLogic
import com.esoislamerpothe.app.core.tasbih.TasbihState
import com.esoislamerpothe.app.core.tasbih.TasbihStatsCalc
import com.esoislamerpothe.app.core.tasbih.TasbihStore
import com.esoislamerpothe.app.ui.components.BarChart
import com.esoislamerpothe.app.ui.components.GlassCard
import com.esoislamerpothe.app.ui.components.GlassTokens
import com.esoislamerpothe.app.ui.components.LabeledBar
import com.esoislamerpothe.app.ui.components.StatTile
import com.esoislamerpothe.app.ui.util.TapFeedback
import java.util.TimeZone

/** What the counter is showing: Arabic (may be empty), a Bangla title and a short meaning/source line. */
private data class DhikrView(val arabic: String, val title: String, val sub: String)

@Composable
fun TasbihScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val store = remember { TasbihStore(context) }
    val prefs = remember { context.getSharedPreferences("tasbih_feedback", 0) }
    var sound by remember { mutableStateOf(prefs.getBoolean("sound", true)) }
    var vibration by remember { mutableStateOf(prefs.getBoolean("vibration", true)) }
    val feedback = remember { TapFeedback(context) }
    DisposableEffect(Unit) { onDispose { feedback.release() } }

    val duas = remember { DailyContent.load(context)[DailyKind.DUA] ?: emptyList() }
    var state by remember { mutableStateOf(store.load()) }
    var customs by remember { mutableStateOf(store.customs()) }
    var log by remember { mutableStateOf(store.log()) }
    var showDashboard by remember { mutableStateOf(false) }
    var showPicker by remember { mutableStateOf(false) }
    var showManual by remember { mutableStateOf(false) }
    val tz = remember { TimeZone.getDefault() }
    val gold = GlassTokens.Gold
    val ivory = GlassTokens.Ivory

    fun describe(key: String): DhikrView {
        DhikrCatalog.preset(key)?.let { return DhikrView(it.arabic, it.bangla, it.meaning) }
        if (key.startsWith("q-")) {
            duas.firstOrNull { "q-" + it.id == key }?.let { return DhikrView(it.arabic, "কোরআনের দোয়া", it.source) }
        }
        if (key.startsWith("c")) {
            key.drop(1).toIntOrNull()?.let { i -> customs.getOrNull(i)?.let { return DhikrView("", it, "আমার লেখা") } }
        }
        return DhikrView("", "জিকির", "")
    }

    fun update(s: TasbihState) {
        state = s
        store.save(s)
    }

    val view = describe(state.selected)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("ডিজিটাল তাসবিহ", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = gold, modifier = Modifier.weight(1f))
            if (!showDashboard) {
                Button(onClick = {}) { Text("গণনা", fontSize = 12.sp) }
                OutlinedButton(onClick = { log = store.log(); showDashboard = true }) { Text("ড্যাশবোর্ড", fontSize = 12.sp) }
            } else {
                OutlinedButton(onClick = { showDashboard = false }) { Text("গণনা", fontSize = 12.sp) }
                Button(onClick = {}) { Text("ড্যাশবোর্ড", fontSize = 12.sp) }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = { sound = !sound; prefs.edit().putBoolean("sound", sound).apply() }) { Text(if (sound) "শব্দ: চালু" else "শব্দ: বন্ধ") }
            TextButton(onClick = { vibration = !vibration; prefs.edit().putBoolean("vibration", vibration).apply() }) { Text(if (vibration) "কম্পন: চালু" else "কম্পন: বন্ধ") }
        }
        if (showDashboard) {
            TasbihDashboard(log = log, tz = tz, describe = { describe(it).title }, modifier = Modifier.weight(1f))
        } else {
            // Upper part: phrase, target, stats (scrolls if long, e.g. a Quranic dua).
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlassCard(modifier = Modifier.fillMaxWidth(), reading = true, onClick = { showPicker = true }) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (view.arabic.isNotBlank()) {
                            Text(
                                view.arabic,
                                fontSize = if (view.arabic.length > 60) 20.sp else 28.sp,
                                lineHeight = if (view.arabic.length > 60) 34.sp else 44.sp,
                                textAlign = TextAlign.Center,
                                color = ivory
                            )
                        }
                        Text(view.title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = gold, textAlign = TextAlign.Center)
                        if (view.sub.isNotBlank()) {
                            Text(view.sub, fontSize = 12.sp, color = ivory.copy(alpha = 0.8f), textAlign = TextAlign.Center)
                        }
                        Text("বদলাতে ট্যাপ করুন", fontSize = 11.sp, color = gold.copy(alpha = 0.8f))
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("লক্ষ্য", fontSize = 13.sp, color = ivory)
                    TasbihLogic.TARGETS.forEach { t ->
                        val label = if (t == 0) "∞" else BnFormat.number(t)
                        if (state.target == t) {
                            Button(onClick = {}, contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp)) { Text(label, fontSize = 12.sp) }
                        } else {
                            OutlinedButton(
                                onClick = { update(TasbihLogic.setTarget(state, t)) },
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp)
                            ) { Text(label, fontSize = 12.sp) }
                        }
                    }
                }
                val stats = TasbihStatsCalc.compute(log, LocalDay.of(System.currentTimeMillis(), tz))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    StatTile(BnFormat.number(state.rounds), "সম্পন্ন চক্র")
                    StatTile(BnFormat.number(stats.today), "আজকের মোট")
                    TextButton(onClick = { update(TasbihLogic.reset(state)) }) { Text("রিসেট", fontSize = 12.sp) }
                }
            }

            // Thumb zone: the big count button sits at the bottom of the screen.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                GlassCard(
                    modifier = Modifier.size(224.dp),
                    shape = CircleShape,
                    reading = true,
                    onClick = {
                        val r = TasbihLogic.tap(state)
                        update(r.state)
                        store.addTap(LocalDay.of(System.currentTimeMillis(), tz), state.selected)
                        log = store.log()
                        feedback.tap(r.strong, sound, vibration)
                    }
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(BnFormat.number(state.count), fontSize = 66.sp, fontWeight = FontWeight.ExtraBold, color = gold)
                            Text(
                                if (state.target == 0) "ট্যাপ করুন" else "/ " + BnFormat.number(state.target),
                                fontSize = 13.sp,
                                color = ivory.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showPicker) {
        PickerDialog(
            customs = customs,
            duas = duas,
            onPick = { key -> update(TasbihLogic.select(state, key)); showPicker = false },
            onManual = { showPicker = false; showManual = true },
            onDismiss = { showPicker = false }
        )
    }
    if (showManual) {
        ManualDialog(
            onSave = { text ->
                val key = store.addCustom(text)
                customs = store.customs()
                if (key != null) update(TasbihLogic.select(state, key))
                showManual = false
            },
            onDismiss = { showManual = false }
        )
    }
}

@Composable
private fun PickerDialog(
    customs: List<String>,
    duas: List<DailyItem>,
    onPick: (String) -> Unit,
    onManual: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("জিকির বেছে নিন") },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.height(380.dp)) {
                item { SectionLabel("জিকির") }
                DhikrCatalog.presets.forEach { d ->
                    item(key = d.key) { PickRow(d.bangla, d.meaning) { onPick(d.key) } }
                }
                if (customs.isNotEmpty()) {
                    item { SectionLabel("আমার লেখা") }
                    customs.forEachIndexed { i, c -> item(key = "c$i") { PickRow(c, "") { onPick("c$i") } } }
                }
                if (duas.isNotEmpty()) {
                    item { SectionLabel("কোরআনের দোয়া (যাচাইকৃত উৎস)") }
                    duas.forEach { d ->
                        item(key = "q-" + d.id) { PickRow(d.source.substringBefore(" |"), d.translation.take(60)) { onPick("q-" + d.id) } }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onManual) { Text("নিজে লিখুন") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("বন্ধ") } }
    )
}

@Composable
private fun SectionLabel(t: String) {
    Text(t, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GlassTokens.Gold, modifier = Modifier.padding(top = 10.dp, bottom = 2.dp))
}

@Composable
private fun PickRow(title: String, sub: String, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp)
    ) {
        Text(title, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        if (sub.isNotBlank()) Text(sub, fontSize = 11.sp, color = GlassTokens.Ivory.copy(alpha = 0.7f), maxLines = 2)
    }
}

@Composable
private fun ManualDialog(onSave: (String) -> Unit, onDismiss: () -> Unit) {
    var text by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("নিজের জিকির লিখুন") },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { if (it.length <= 80) text = it },
                singleLine = true,
                label = { Text("জিকির/দোয়ার নাম বা শব্দ") }
            )
        },
        confirmButton = { TextButton(onClick = { onSave(text) }, enabled = text.isNotBlank()) { Text("সংরক্ষণ") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("বাতিল") } }
    )
}

@Composable
private fun TasbihDashboard(
    log: Map<String, Int>,
    tz: TimeZone,
    describe: (String) -> String,
    modifier: Modifier = Modifier
) {
    val today = LocalDay.of(System.currentTimeMillis(), tz)
    val stats = TasbihStatsCalc.compute(log, today)
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        GlassCard(modifier = Modifier.fillMaxWidth(), reading = true) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    StatTile(BnFormat.number(stats.today), "আজ")
                    StatTile(BnFormat.number(stats.last30Total), "গত ৩০ দিন")
                    StatTile(BnFormat.number(stats.lifetime), "মোট")
                    StatTile(BnFormat.number(stats.activeDaysStreak), "টানা দিন")
                }
            }
        }
        GlassCard(modifier = Modifier.fillMaxWidth(), reading = true) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("গত ৭ দিন", fontWeight = FontWeight.Bold, color = GlassTokens.Gold)
                BarChart(
                    values = stats.last7.map { it.toFloat() },
                    labels = (6 downTo 1).map { BnFormat.number(it) } + "আজ"
                )
                Text("নিচের সংখ্যা: কত দিন আগে", fontSize = 10.sp, color = GlassTokens.Ivory.copy(alpha = 0.6f))
            }
        }
        GlassCard(modifier = Modifier.fillMaxWidth(), reading = true) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("কোনটা কতবার", fontWeight = FontWeight.Bold, color = GlassTokens.Gold)
                if (stats.byKey.isEmpty()) {
                    Text("এখনও কোনো গণনা নেই।", fontSize = 13.sp)
                } else {
                    val top = stats.byKey.first().second.toFloat()
                    stats.byKey.take(8).forEach { (key, n) ->
                        LabeledBar(describe(key), BnFormat.number(n), n / top)
                    }
                }
            }
        }
    }
}
