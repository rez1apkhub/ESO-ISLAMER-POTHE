package com.esoislamerpothe.app.feature.amol

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.esoislamerpothe.app.core.amol.Gender
import com.esoislamerpothe.app.ui.components.GlassCard
import com.esoislamerpothe.app.ui.components.GlassChip
import com.esoislamerpothe.app.ui.components.GlassTokens

/** Shown once, before the app is used: the tracker needs to know whether to apply the menstrual-period option. */
@Composable
fun ProfileSetupScreen(onDone: (Gender) -> Unit) {
    var gender by remember { mutableStateOf<Gender?>(null) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("স্বাগতম — হিদায়াহ", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = GlassTokens.Gold)
        Text(
            "আপনার নামাজ, রোজা ও আমলের হিসাব ঠিকভাবে রাখতে একটি তথ্য দরকার। এটি শুধু আপনার ফোনেই থাকবে, কোথাও পাঠানো হবে না।",
            fontSize = 14.sp,
            color = GlassTokens.Ivory
        )
        GlassCard(modifier = Modifier.fillMaxWidth(), reading = true) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("আপনি কে?", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = GlassTokens.Gold)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    GlassChip("পুরুষ", gender == Gender.MALE, Modifier.weight(1f)) { gender = Gender.MALE }
                    GlassChip("নারী", gender == Gender.FEMALE, Modifier.weight(1f)) { gender = Gender.FEMALE }
                }
                Text(
                    when (gender) {
                        Gender.MALE -> "প্রতিটি ওয়াক্তের নামাজ নিশ্চিত করতে হবে (একা/জামাতে/পড়িনি)। কোনো ওয়াক্ত অনিশ্চিত থাকবে না।"
                        Gender.FEMALE -> "প্রতিটি ওয়াক্ত নিশ্চিত করতে হবে। ঋতুকাল/নিফাসের সময় চিহ্নিত করলে সেই সময়ের নামাজ কাজা তালিকায় যাবে না। রোজার কাজা আলাদা হিসাব হবে।"
                        null -> "একটি বেছে নিন।"
                    },
                    fontSize = 12.sp,
                    color = GlassTokens.Ivory.copy(alpha = 0.85f),
                    textAlign = TextAlign.Start
                )
            }
        }
        Text(
            "আজ থেকে হিসাব শুরু হবে। আগের দিনের নামাজ গণনায় আসবে না; এখন চলমান ওয়াক্ত থেকেই ট্র্যাকিং শুরু। কেউ কোনো ওয়াক্ত নিশ্চিত না করলে সেটি \"নিশ্চিত করা বাকি\" থাকবে এবং পরবর্তী ওয়াক্তে বিজ্ঞপ্তি দিয়ে মনে করানো হবে।",
            fontSize = 12.sp,
            color = GlassTokens.Ivory.copy(alpha = 0.8f)
        )
        Button(
            onClick = { gender?.let(onDone) },
            enabled = gender != null,
            modifier = Modifier.fillMaxWidth()
        ) { Text("শুরু করুন") }
        Text(
            "ঋতুকাল ও নিফাসসংক্রান্ত নিয়ম ও কাজার হিসাব আলেম কর্তৃক পর্যালোচনার অপেক্ষায় (docs/ISLAMIC_REVIEW_POLICY.md)।",
            fontSize = 10.sp,
            color = GlassTokens.Ivory.copy(alpha = 0.6f)
        )
    }
}
