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
    var female by remember { mutableStateOf(false) }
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
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = !female, onClick = { female = false; playing = false; step = 0 }, label = { Text("পুরুষ") })
            FilterChip(selected = female, onClick = { female = true; playing = false; step = 0 }, label = { Text("নারী") })
        }
        Text("${step + 1}/${labels.size} • ${labels[step]}", style = MaterialTheme.typography.titleLarge)
        Canvas(Modifier.fillMaxWidth().height(270.dp)) {
            fun p(i: Int) = Offset(size.width / 2 + (points[i*2] - .5f)*size.height, points[i*2+1]*size.height)
            val cloth = if (female) Color(0xFF75529A) else Color(0xFFE8E4D5)
            val shade = if (female) Color(0xFF39244E) else Color(0xFF858B84)
            val skin = Color(0xFFBA8968)
            val unit = size.height / 270f
            drawRoundRect(Brush.verticalGradient(listOf(Color(0xFF153D36), Color(0xFF081E1C))), cornerRadius = androidx.compose.ui.geometry.CornerRadius(18f))
            drawOval(Color.Black.copy(alpha = .35f), Offset(size.width*.18f,size.height*.87f), Size(size.width*.64f, size.height*.08f))
            drawRoundRect(Color(0xFF296E62), Offset(size.width*.16f,size.height*.88f), Size(size.width*.68f,size.height*.045f), androidx.compose.ui.geometry.CornerRadius(5f))
            fun limb(a: Int, b: Int, width: Float, color: Color = cloth) {
                drawLine(shade,p(a),p(b), (width+4)*unit,StrokeCap.Round)
                drawLine(color,p(a),p(b),width*unit,StrokeCap.Round)
            }
            // Offset the far leg slightly to show depth without changing the reference pose.
            val depth = Offset(-7f*unit, -3f*unit)
            drawLine(shade, p(2)+depth, p(3)+depth, 25f*unit, StrokeCap.Round)
            drawLine(shade, p(3)+depth, p(4)+depth, 21f*unit, StrokeCap.Round)
            limb(2,3,25f); limb(3,4,21f)
            val shoulder = p(1); val hip = p(2)
            val delta = hip - shoulder
            val length = delta.getDistance().coerceAtLeast(1f)
            val normal = Offset(-delta.y/length, delta.x/length)
            val body = Path().apply {
                val a = shoulder + normal * (19f*unit); val b = shoulder - normal * (19f*unit)
                val c = hip - normal * (if (female) 27f*unit else 19f*unit); val d = hip + normal * (if (female) 27f*unit else 19f*unit)
                moveTo(a.x,a.y); lineTo(b.x,b.y); lineTo(c.x,c.y); lineTo(d.x,d.y); close()
            }
            drawPath(body, Brush.linearGradient(listOf(shade,cloth,shade), shoulder-normal*20f*unit, shoulder+normal*20f*unit))
            limb(0,1,12f,skin)
            if (female) drawCircle(shade, 23f*unit,p(0))
            drawOval(skin, p(0)-Offset(13f*unit,17f*unit), Size(26f*unit,34f*unit))
            drawOval(if (female) cloth else Color(0xFFF4F1DF), p(0)-Offset(15f*unit,20f*unit), Size(30f*unit,17f*unit))
            drawLine(shade, p(1)+depth, p(5)+depth, 15f*unit, StrokeCap.Round)
            drawLine(shade, p(5)+depth, p(6)+depth, 12f*unit, StrokeCap.Round)
            limb(1,5,15f); limb(5,6,12f)
            drawCircle(skin,7f*unit,p(6))
            drawOval(shade,p(4)-Offset(9f*unit,4f*unit),Size(26f*unit,10f*unit))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { playing=false; step-- }, enabled = step>0) { Text("আগের") }
            Button(onClick = { if (!playing && step==labels.lastIndex) step=0; playing=!playing }) { Text(if (playing) "বিরতি" else "চালু") }
            OutlinedButton(onClick = { playing=false; step++ }, enabled = step<labels.lastIndex) { Text("পরের") }
        }
        TextButton(onClick = { playing=false; step=0 }) { Text("আবার শুরু") }
        TextButton(onClick = { slow=!slow }) { Text(if (slow) "গতি: ধীর" else "গতি: স্বাভাবিক") }
        Text("চরিত্রের পোশাক আলাদা; ভঙ্গির পৃথক ফিকহি নিয়ম এখনো যাচাই করা হয়নি। রাকাত, পাঠ ও সূত্র অনুমোদনের পর যুক্ত হবে।")
    }
}
