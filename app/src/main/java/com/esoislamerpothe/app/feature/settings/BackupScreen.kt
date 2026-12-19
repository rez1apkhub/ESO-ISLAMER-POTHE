package com.esoislamerpothe.app.feature.settings

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.esoislamerpothe.app.core.backup.LocalBackup
import com.esoislamerpothe.app.ui.components.GlassCard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.CancellationException

@Composable
fun BackupScreen(onRestored: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var pending by remember { mutableStateOf<Map<String, Map<String, Any>>?>(null) }

    val save = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
        if (uri != null) {
            busy = true
            scope.launch {
                try {
                    withContext(Dispatchers.IO) { LocalBackup.export(context, uri) }
                    message = "ব্যাকআপ ফাইল সফলভাবে সংরক্ষিত হয়েছে।"
                } catch (e: CancellationException) { throw e }
                catch (_: Exception) { message = "ব্যাকআপ লেখা যায়নি। অন্য ফাইল বা অবস্থান নির্বাচন করুন।" }
                finally { busy = false }
            }
        }
    }
    val open = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            busy = true
            scope.launch {
                try {
                    pending = withContext(Dispatchers.IO) { LocalBackup.preview(context, uri) }
                    message = ""
                } catch (e: CancellationException) { throw e }
                catch (_: Exception) { message = "ফাইলটি বৈধ হিদায়াহ ব্যাকআপ নয়, ক্ষতিগ্রস্ত, অথবা ৪ MB-এর বেশি। কোনো তথ্য পরিবর্তন হয়নি।" }
                finally { busy = false }
            }
        }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("অফলাইন ব্যাকআপ", style = MaterialTheme.typography.headlineSmall)
        GlassCard(Modifier.fillMaxWidth(), accent = Color(0xFF7EE0B0)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("যা সংরক্ষিত হবে", style = MaterialTheme.typography.titleMedium)
                Text("প্রোফাইল, নামাজ ও আমল, কাজা, রোজা, তাসবিহ, রমজান ট্র্যাকার, কোরআনের বুকমার্ক ও পাঠের অবস্থান, দোয়া এবং হাদিসের পছন্দের তালিকা।")
                Text("PDF, অডিও, বইয়ের নোট, অবস্থান ও বিজ্ঞপ্তি সেটিংস এই ব্যাকআপে নেই।")
                Button(onClick = { save.launch("HIDAYAH-backup.hidayah") }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("ব্যাকআপ তৈরি করুন") }
            }
        }
        GlassCard(Modifier.fillMaxWidth(), accent = Color(0xFFB794FF)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("ব্যাকআপ পুনরুদ্ধার", style = MaterialTheme.typography.titleMedium)
                Text("আগের বা নতুন ফোনে নিজের ব্যাকআপ ফাইল নির্বাচন করুন। পুনরুদ্ধারের আগে বর্তমান তথ্যের আলাদা ব্যাকআপ রাখা ভালো।")
                OutlinedButton(onClick = { open.launch(arrayOf("*/*")) }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("ব্যাকআপ ফাইল নির্বাচন") }
            }
        }
        Text("গোপনীয়তা: ফাইলটি এনক্রিপ্টেড নয় এবং এতে ব্যক্তিগত ইবাদতের তথ্য থাকতে পারে। নিরাপদ ব্যক্তিগত স্থানে রাখুন। অ্যাপ নিজে কোনো সার্ভারে পাঠায় না।")
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        if (message.isNotEmpty()) Text(message, color = MaterialTheme.colorScheme.primary)
    }
    pending?.let { data ->
        AlertDialog(
            onDismissRequest = { pending = null },
            title = { Text("বর্তমান তথ্য প্রতিস্থাপন করবেন?") },
            text = { Text("এই ফাইলের তথ্য দিয়ে অন্তর্ভুক্ত বিভাগগুলোর বর্তমান তথ্য সম্পূর্ণ প্রতিস্থাপন করা হবে। এটি মার্জ নয়।") },
            confirmButton = {
                TextButton(onClick = {
                    pending = null
                    // Keep preference writes and state refresh together on the UI thread.
                    try {
                        LocalBackup.restore(context, data)
                        Toast.makeText(context, "ব্যাকআপ পুনরুদ্ধার সম্পন্ন", Toast.LENGTH_LONG).show()
                        onRestored()
                    } catch (_: Exception) {
                        message = "পুনরুদ্ধার ব্যর্থ হয়েছে। বর্তমান তথ্য যাচাই করুন।"
                    }
                }) { Text("পুনরুদ্ধার") }
            },
            dismissButton = { TextButton(onClick = { pending = null }) { Text("বাতিল") } }
        )
    }
}
