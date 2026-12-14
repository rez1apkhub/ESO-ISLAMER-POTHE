package com.esoislamerpothe.app.feature.tasbih

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.esoislamerpothe.app.core.common.BnFormat
import com.esoislamerpothe.app.core.tasbih.TasbihLogic
import com.esoislamerpothe.app.core.tasbih.TasbihState
import com.esoislamerpothe.app.core.tasbih.TasbihStore
import com.esoislamerpothe.app.ui.components.GlassCard
import com.esoislamerpothe.app.ui.components.GlassTokens
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TasbihScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val store = remember { TasbihStore(context) }
    var state by remember { mutableStateOf(store.load()) }
    val haptic = LocalHapticFeedback.current
    val gold = GlassTokens.Gold
    val ivory = GlassTokens.Ivory

    fun update(s: TasbihState) {
        state = s
        store.save(s)
    }

    fun today(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("ডিজিটাল তাসবিহ", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = gold)
        }
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), reading = true) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        if (state.target == 0) "লক্ষ্য: সীমাহীন" else "লক্ষ্য: " + BnFormat.number(state.target),
                        fontSize = 14.sp,
                        color = ivory.copy(alpha = 0.85f)
                    )
                    GlassCard(
                        modifier = Modifier.size(210.dp),
                        shape = CircleShape,
                        reading = true,
                        onClick = {
                            val r = TasbihLogic.tap(state, today())
                            update(r.state)
                            haptic.performHapticFeedback(
                                if (r.roundCompleted) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
                            )
                        }
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    BnFormat.number(state.count),
                                    fontSize = 64.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = gold
                                )
                                Text("ট্যাপ করুন", fontSize = 12.sp, color = ivory.copy(alpha = 0.75f))
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Stat("সম্পন্ন চক্র", BnFormat.number(state.rounds))
                        Stat("আজকের মোট", BnFormat.number(state.todayTotal))
                    }
                }
            }
        }
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("লক্ষ্য বেছে নিন", fontWeight = FontWeight.Bold, color = gold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TasbihLogic.TARGETS.forEach { t ->
                            val label = if (t == 0) "সীমাহীন" else BnFormat.number(t)
                            if (state.target == t) {
                                Button(onClick = { update(TasbihLogic.setTarget(state, t)) }) { Text(label, fontSize = 12.sp) }
                            } else {
                                OutlinedButton(onClick = { update(TasbihLogic.setTarget(state, t)) }) { Text(label, fontSize = 12.sp) }
                            }
                        }
                    }
                    OutlinedButton(onClick = { update(TasbihLogic.reset(state)) }) { Text("রিসেট") }
                    Text(
                        "গণনা ফোনেই সংরক্ষিত থাকে। এই গণনাকারী কোনো জিকিরের শব্দ নির্ধারণ করে না; আপনি যে জিকির করছেন তার হিসাব রাখতে এটি ব্যবহার করুন।",
                        fontSize = 11.sp,
                        textAlign = TextAlign.Start,
                        color = ivory.copy(alpha = 0.7f)
                    )
                }
            }
        }
    }
}

@Composable
private fun Stat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 12.sp, color = GlassTokens.Ivory.copy(alpha = 0.8f))
        Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = GlassTokens.Gold)
    }
}
