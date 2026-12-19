package com.esoislamerpothe.app.feature.prayer

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.geometry.Size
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
    var female by rememberSaveable { mutableStateOf(false) }
    var step by rememberSaveable { mutableStateOf(0) }
    var playing by remember { mutableStateOf(false) }
    var slow by rememberSaveable { mutableStateOf(false) }
    var batterySaver by rememberSaveable { mutableStateOf(false) }
    var repeat by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(playing, step, slow, repeat) {
        if (playing) { delay(if (slow) 3500L else 2000L); if (step == labels.lastIndex) { if (repeat) step = 0 else playing = false } else step++ }
    }
    val points = poses[step].mapIndexed { i, value ->
        key(i) { animateFloatAsState(value, tween(if (slow) 1100 else 650), label = "joint$i").value }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("নামাজ শিক্ষা", style = MaterialTheme.typography.headlineSmall)
        Text("থ্রিডি মডেল প্রিভিউ — আলেমের পর্যালোচনা ও অনুমোদন বাকি। এটি পূর্ণাঙ্গ নামাজের নির্দেশিকা নয়।")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = !female, onClick = { female = false; playing = false; step = 0 }, label = { Text("পুরুষ") })
            FilterChip(selected = female, onClick = { female = true; playing = false; step = 0 }, label = { Text("নারী") })
        }
        Text("${step + 1}/${labels.size} • ${labels[step]}", style = MaterialTheme.typography.titleLarge)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            labels.forEachIndexed { i, pose ->
                FilterChip(selected = step == i, onClick = { playing = false; step = i }, label = { Text("${i + 1}. $pose") })
            }
        }
        var yaw by rememberSaveable { mutableStateOf(0f) }
        var pitch by rememberSaveable { mutableStateOf(12f) }
        var zoom by rememberSaveable { mutableStateOf(1f) }
        var fullView by remember { mutableStateOf(false) }
        val angles = listOf("সামনে", "পেছনে", "বাম", "ডান", "উপর")
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            angles.forEachIndexed { i, label ->
                FilterChip(selected = kotlin.math.abs(((yaw - listOf(0f,180f,-90f,90f,0f)[i] + 540f) % 360f) - 180f) < 1f && kotlin.math.abs(pitch - (if (i==4) 90f else 12f)) < 1f, onClick = { yaw = listOf(0f,180f,-90f,90f,0f)[i]; pitch = if (i==4) 90f else 12f }, label = { Text(label) })
            }
        }
        Canvas(Modifier.fillMaxWidth().height(if (fullView) 460.dp else 340.dp).pointerInput(Unit) {
            detectTransformGestures { _, pan, scale, _ ->
                yaw = ((yaw + pan.x * .5f + 180f) % 360f + 360f) % 360f - 180f; pitch = (pitch + pan.y * .4f).coerceIn(-20f,90f); zoom = (zoom * scale).coerceIn(.7f,2f)
            }
        }) { drawPrayerMesh(points, female, yaw, pitch, zoom, batterySaver) }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = { yaw=0f; pitch=12f; zoom=1f }) { Text("ক্যামেরা রিসেট") }
            TextButton(onClick = { fullView=!fullView }) { Text(if (fullView) "ছোট দৃশ্য" else "বড় দৃশ্য") }
        }
        Slider(value = zoom, onValueChange = { zoom=it }, valueRange = .7f..2f)
        LinearProgressIndicator(progress = { (step+1f)/labels.size }, modifier = Modifier.fillMaxWidth())
        Text("ঘোরাতে আঙুল টানুন, জুম করতে দুই আঙুল ব্যবহার করুন।")
        FilterChip(selected = batterySaver, onClick = { batterySaver = !batterySaver }, label = { Text(if (batterySaver) "গ্রাফিক্স: সহজ" else "গ্রাফিক্স: বিস্তারিত") })
        if (batterySaver) Text("কম জ্যামিতি ব্যবহার করা হচ্ছে। ভঙ্গি ও ক্যামেরা একই থাকবে।", style = MaterialTheme.typography.bodySmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { playing=false; step-- }, enabled = step>0) { Text("আগের") }
            Button(onClick = { if (!playing && step==labels.lastIndex) step=0; playing=!playing }) { Text(if (playing) "বিরতি" else "চালু") }
            OutlinedButton(onClick = { playing=false; step++ }, enabled = step<labels.lastIndex) { Text("পরের") }
        }
        TextButton(onClick = { playing=false; step=0 }) { Text("আবার শুরু") }
        FilterChip(selected = repeat, onClick = { repeat = !repeat }, label = { Text("পুনরাবৃত্তি") })
        TextButton(onClick = { slow=!slow }) { Text(if (slow) "গতি: ধীর" else "গতি: স্বাভাবিক") }
        Text("চরিত্রের পোশাক আলাদা; ভঙ্গির পৃথক ফিকহি নিয়ম এখনো যাচাই করা হয়নি। রাকাত, পাঠ ও সূত্র অনুমোদনের পর যুক্ত হবে।")
    }
}
