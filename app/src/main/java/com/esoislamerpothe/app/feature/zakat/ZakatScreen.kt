package com.esoislamerpothe.app.feature.zakat

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.esoislamerpothe.app.core.common.BnFormat
import com.esoislamerpothe.app.core.zakat.ZakatEstimate
import com.esoislamerpothe.app.ui.components.GlassCard
import java.math.BigDecimal

private val assetLabels = listOf(
    "নগদ, ব্যাংক ও সঞ্চয়", "যাকাতযোগ্য স্বর্ণ ও রুপার বর্তমান মূল্য",
    "আদায়যোগ্য পাওনা", "যাকাতযোগ্য ব্যবসায়িক সম্পদ", "অন্যান্য যাকাতযোগ্য সম্পদ"
)

@Composable
fun ZakatScreen() {
    val assets = remember { mutableStateListOf("", "", "", "", "") }
    var debts by remember { mutableStateOf("") }
    var nisab by remember { mutableStateOf("") }
    var confirmed by remember { mutableStateOf(false) }
    val amounts = (assets.toList() + debts + nisab).map { runCatching { ZakatEstimate.parse(it) }.getOrNull() }
    val valid = amounts.all { it != null } && (amounts.last()?.signum() ?: 0) > 0
    val total = amounts.take(5).filterNotNull().fold(BigDecimal.ZERO) { a, b -> a.add(b) }
    val net = ZakatEstimate.net(total, amounts[5] ?: BigDecimal.ZERO)
    val threshold = amounts.last() ?: BigDecimal.ZERO
    fun money(value: BigDecimal) = "৳ " + BnFormat.digits(value.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString())
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("যাকাত হিসাব", style = MaterialTheme.typography.headlineSmall)
        Text("এটি হিজরি বছরের জন্য একটি আনুমানিক ২.৫% হিসাব। কোন সম্পদ ও দায় অন্তর্ভুক্ত হবে এবং নিসাবের ভিত্তি কী হবে, তা বিশ্বস্ত আলেমের সঙ্গে নিশ্চিত করুন।")
        GlassCard(Modifier.fillMaxWidth(), accent = Color(0xFF32DC89)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("যাকাতযোগ্য সম্পদ (টাকা)", style = MaterialTheme.typography.titleMedium)
                assetLabels.forEachIndexed { i, label ->
                    AmountField(assets[i], { assets[i] = it }, label, amounts[i] == null)
                }
            }
        }
        GlassCard(Modifier.fillMaxWidth(), accent = Color(0xFFEAB15C)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AmountField(debts, { debts = it }, "বাদযোগ্য দায় (টাকা)", amounts[5] == null)
                AmountField(nisab, { nisab = it }, "আপনার নিশ্চিত বর্তমান নিসাব (টাকা)", amounts[6] == null || (nisab.isNotBlank() && threshold.signum() <= 0))
                Text("লাইভ স্বর্ণ/রুপার দাম এখানে নেই। উপযুক্ত নিসাবের বর্তমান টাকার মূল্য নিজে লিখুন।")
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = confirmed, onCheckedChange = { confirmed = it })
                    Text("হাওলসহ প্রযোজ্য শর্ত ও সম্পদ/দায়ের হিসাব নিশ্চিত করেছি।")
                }
            }
        }
        GlassCard(Modifier.fillMaxWidth(), accent = Color(0xFFB794FF)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("আনুমানিক ফল", style = MaterialTheme.typography.titleMedium)
                if (!valid) Text("সঠিক অঙ্ক এবং শূন্যের বেশি নিসাব লিখুন।")
                else {
                    Text("মোট সম্পদ: " + money(total))
                    Text("বাদযোগ্য দায়: " + money(amounts[5]!!))
                    Text("নিট মূল্য: " + money(net))
                    Text("নিসাব: " + money(threshold))
                    when {
                        net < threshold -> Text("আপনার দেওয়া নিসাবের নিচে। এটি চূড়ান্ত ফিকহি সিদ্ধান্ত নয়।")
                        !confirmed -> Text("শর্ত নিশ্চিত না করা পর্যন্ত হিসাব দেখানো হবে না।")
                        else -> Text(money(ZakatEstimate.estimate(net, threshold, true)), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.headlineMedium)
                    }
                }
                TextButton(onClick = { assets.indices.forEach { assets[it] = "" }; debts = ""; nisab = ""; confirmed = false }) { Text("রিসেট") }
            }
        }
        Text("সাধারণ অর্থসম্পদ-ভিত্তিক হিসাব; কৃষি, পশুসম্পদ বা বিশেষ পরিস্থিতির হিসাব নয়। তথ্য সংরক্ষণ বা পাঠানো হয় না।", style = MaterialTheme.typography.bodySmall)
        Text("পদ্ধতির সূত্র: Islamic Relief Worldwide — zakat-calculator ও nisab (islamic-relief.org)।", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun AmountField(value: String, change: (String) -> Unit, label: String, invalid: Boolean) {
    OutlinedTextField(
        value = value, onValueChange = { change(it.take(24)) }, label = { Text(label) },
        singleLine = true, isError = invalid, modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
    )
}
