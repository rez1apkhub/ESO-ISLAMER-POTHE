package com.esoislamerpothe.app.feature.amol

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.esoislamerpothe.app.core.amol.AmolCatalog
import com.esoislamerpothe.app.core.amol.AmolItem
import com.esoislamerpothe.app.core.amol.ItemKind
import com.esoislamerpothe.app.core.amol.ItemUnit
import com.esoislamerpothe.app.core.amol.LocalDay
import com.esoislamerpothe.app.core.common.BnFormat
import com.esoislamerpothe.app.ui.components.GlassCard
import com.esoislamerpothe.app.ui.components.GlassChip
import com.esoislamerpothe.app.ui.components.GlassTokens

private val Warn = Color(0xFFFFB38A)

/**
 * The checklist boxes: good deeds ([ItemKind.GOOD]) or wrong deeds ([ItemKind.SIN]) for a chosen day.
 * Private to the user; nothing leaves the phone.
 */
@Composable
fun DeedsSection(m: AmolModel, now: Long, kind: ItemKind) {
    val tz = m.ps.timeZone
    val todayDay = LocalDay.of(now, tz)
    var back by remember { mutableIntStateOf(0) }       // 0 = today, up to 6 days back
    val day = todayDay - back
    var showAdd by remember { mutableStateOf(false) }
    var amountFor by remember { mutableStateOf<AmolItem?>(null) }
    val groups = if (kind == ItemKind.GOOD) AmolCatalog.goodGroups else AmolCatalog.sinGroups
    val items = m.items.filter { it.kind == kind }
    val accent = if (kind == ItemKind.GOOD) GlassTokens.Gold else Warn

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            GlassChip("◀", false, enabled = back < 6, compact = true) { back++ }
            Text(
                if (back == 0) "আজ" else BnFormat.dayAndMonth(LocalDay.midday(day, tz), tz),
                fontWeight = FontWeight.Bold,
                color = GlassTokens.Gold
            )
            GlassChip("▶", false, enabled = back > 0, compact = true) { back-- }
        }
        if (kind == ItemKind.SIN) {
            Text(
                "এই হিসাব শুধু আপনার নিজের জন্য, ফোনেই থাকে। সৎভাবে লিখে রাখুন; তাওবার তালিকা \"ভালো আমল\" অংশে আছে।",
                fontSize = 10.sp,
                color = GlassTokens.Ivory.copy(alpha = 0.8f),
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
        groups.forEachIndexed { gIndex, g ->
            val gi = items.filter { it.group == g }
            if (gi.isNotEmpty()) {
                var open by remember(kind, g) { mutableStateOf(gIndex == 0) }
                val done = gi.count { m.logOf(day, it.id) > 0 }
                GlassCard(modifier = Modifier.fillMaxWidth(), reading = true, onClick = { open = !open }) {
                    Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(g, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = accent, modifier = Modifier.weight(1f))
                            Text(
                                BnFormat.number(done) + "/" + BnFormat.number(gi.size) + (if (open) "  ▲" else "  ▼"),
                                fontSize = 11.sp, color = GlassTokens.Ivory.copy(alpha = 0.85f)
                            )
                        }
                        if (open) gi.forEach { item -> ItemRow(item, m, day, accent) { amountFor = item } }
                    }
                }
            }
        }
        GlassChip(
            if (kind == ItemKind.GOOD) "+ নিজের আমল যোগ করুন" else "+ নিজের তালিকায় যোগ করুন",
            false, Modifier.fillMaxWidth(), accent = accent, compact = true
        ) { showAdd = true }
    }

    if (showAdd) {
        var text by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text(if (kind == ItemKind.GOOD) "নতুন আমল" else "নতুন তালিকাভুক্তি") },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { if (it.length <= 60) text = it },
                    singleLine = true,
                    label = { Text("নাম") }
                )
            },
            confirmButton = {
                TextButton(onClick = { m.addCustom(text, kind); showAdd = false }, enabled = text.isNotBlank()) { Text("যোগ করুন") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("বাতিল") } }
        )
    }
    val a = amountFor
    if (a != null) {
        var amount by remember(a.id, day) { mutableStateOf(m.logOf(day, a.id).let { if (it > 0) it.toString() else "" }) }
        AlertDialog(
            onDismissRequest = { amountFor = null },
            title = { Text(a.title) },
            text = {
                OutlinedTextField(
                    value = amount,
                    onValueChange = { v -> if (v.length <= 9 && v.all { it.isDigit() }) amount = v },
                    singleLine = true,
                    label = { Text("পরিমাণ (টাকা)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            },
            confirmButton = {
                TextButton(onClick = { m.setLog(day, a.id, amount.toIntOrNull() ?: 0); amountFor = null }) { Text("সংরক্ষণ") }
            },
            dismissButton = { TextButton(onClick = { amountFor = null }) { Text("বাতিল") } }
        )
    }
}

@Composable
private fun ItemRow(item: AmolItem, m: AmolModel, day: Long, accent: Color, onAmount: () -> Unit) {
    val n = m.logOf(day, item.id)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 0.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(item.title, fontSize = 13.sp, modifier = Modifier.weight(1f))
        when (item.unit) {
            ItemUnit.TICK -> androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.material3.LocalMinimumInteractiveComponentSize provides androidx.compose.ui.unit.Dp.Unspecified
            ) {
                Checkbox(
                    checked = n > 0,
                    modifier = Modifier.padding(0.dp).size(34.dp),
                    onCheckedChange = { m.setLog(day, item.id, if (it) 1 else 0) }
                )
            }
            ItemUnit.COUNT -> {
                GlassChip("−", false, enabled = n > 0, accent = accent, compact = true) { m.setLog(day, item.id, n - 1) }
                Text(
                    BnFormat.number(n),
                    modifier = Modifier.padding(horizontal = 10.dp),
                    fontWeight = FontWeight.Bold,
                    color = if (n > 0) accent else GlassTokens.Ivory
                )
                GlassChip("+", false, accent = accent, compact = true) { m.setLog(day, item.id, n + 1) }
            }
            ItemUnit.AMOUNT -> GlassChip(
                if (n > 0) "৳ " + BnFormat.number(n) else "যোগ করুন",
                n > 0, accent = accent, compact = true, onClick = onAmount
            )
        }
    }
}
