package com.esoislamerpothe.app.feature.prayer

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
fun NamazLearningScreen() {
    val labels = listOf("কিয়াম", "রুকু", "সোজা হয়ে দাঁড়ানো", "সিজদা", "বৈঠক", "সিজদা")
    // Illustrative joint coordinates, not approved religious instruction.
    val standing = listOf(.5f,.18f,.5f,.29f,.5f,.51f,.5f,.70f,.5f,.87f,.43f,.43f,.5f,.48f)
    val bow = listOf(.72f,.40f,.64f,.42f,.40f,.48f,.43f,.68f,.45f,.87f,.58f,.55f,.44f,.68f)
    val prostrate = listOf(.77f,.79f,.65f,.72f,.38f,.58f,.49f,.86f,.25f,.87f,.72f,.76f,.77f,.87f)
    val seated = listOf(.48f,.38f,.48f,.49f,.46f,.76f,.65f,.86f,.35f,.87f,.58f,.65f,.63f,.79f)
    val poses = listOf(standing,bow,standing,prostrate,seated,prostrate)
    var step by remember { mutableStateOf(0) }
    var playing by remember { mutableStateOf(false) }
    var slow by remember { mutableStateOf(false) }
    LaunchedEffect(playing, step, slow) {
        if (playing) { delay(if (slow) 3500L else 2000L); if (step == labels.lastIndex) playing = false else step++ }
    }
    val points = poses[step].mapIndexed { i, value ->
        key(i) { animateFloatAsState(value, tween(if (slow) 1100 else 650), label = "joint$i").value }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("নামাজ শিক্ষা", style = MaterialTheme.typography.headlineSmall)
        Text("অ্যানিমেশন প্রিভিউ — আলেমের পর্যালোচনা ও অনুমোদন বাকি। এটি পূর্ণাঙ্গ নামাজের নির্দেশিকা নয়।")
        Text("${step + 1}/${labels.size} • ${labels[step]}", style = MaterialTheme.typography.titleLarge)
        Canvas(Modifier.fillMaxWidth().height(270.dp)) {
            fun p(i: Int) = Offset(points[i*2]*size.width, points[i*2+1]*size.height)
            val gold = Color(0xFFE6C781)
            drawLine(Color(0xFF63C7B1), Offset(size.width*.15f,size.height*.90f),Offset(size.width*.85f,size.height*.90f), 3.dp.toPx())
            drawCircle(gold, 15.dp.toPx(), p(0))
            for ((a,b) in listOf(0 to 1,1 to 2,2 to 3,3 to 4,1 to 5,5 to 6)) drawLine(gold,p(a),p(b),9.dp.toPx(),StrokeCap.Round)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { playing=false; step-- }, enabled = step>0) { Text("আগের") }
            Button(onClick = { if (!playing && step==labels.lastIndex) step=0; playing=!playing }) { Text(if (playing) "বিরতি" else "চালু") }
            OutlinedButton(onClick = { playing=false; step++ }, enabled = step<labels.lastIndex) { Text("পরের") }
        }
        TextButton(onClick = { slow=!slow }) { Text(if (slow) "গতি: ধীর" else "গতি: স্বাভাবিক") }
        Text("নারী ও পুরুষের পৃথক বিধান, রাকাত, আরবি পাঠ, উচ্চারণ ও সূত্র অনুমোদনের পর যুক্ত হবে।")
    }
}
