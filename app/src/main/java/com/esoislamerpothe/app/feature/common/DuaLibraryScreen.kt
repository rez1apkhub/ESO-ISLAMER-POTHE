package com.esoislamerpothe.app.feature.common

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.esoislamerpothe.app.core.content.DailyContent
import com.esoislamerpothe.app.core.content.DailyKind
import com.esoislamerpothe.app.ui.components.ContentEntry
import com.esoislamerpothe.app.ui.components.GlassCard

@Composable
fun DuaLibraryScreen() {
    val context = LocalContext.current
    val entries = remember { DailyContent.load(context)[DailyKind.DUA].orEmpty() }
    var query by remember { mutableStateOf("") }
    val prefs = remember { context.getSharedPreferences("dua_favorites", 0) }
    var favorites by remember { mutableStateOf(prefs.getStringSet("ids", emptySet())?.toSet() ?: emptySet()) }
    var onlyFavorites by remember { mutableStateOf(false) }
    val filtered = entries.filter { (!onlyFavorites || it.id.toString() in favorites) && (query.isBlank() || listOf(it.arabic, it.translation, it.transliteration, it.source).any { text -> text.contains(query.trim(), ignoreCase = true) }) }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("দোয়া ও জিকির", style = MaterialTheme.typography.headlineSmall) }
        item { OutlinedTextField(value = query, onValueChange = { query = it }, label = { Text("দোয়া খুঁজুন") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
        item { FilterChip(selected = onlyFavorites, onClick = { onlyFavorites = !onlyFavorites }, label = { Text("সংরক্ষিত দোয়া (${favorites.size})") }) }
        if (filtered.isEmpty()) item { Text("কোনো দোয়া পাওয়া যায়নি।") }
        items(filtered) { entry -> GlassCard(Modifier.fillMaxWidth(), reading = true) { Column { ContentEntry(entry, Modifier.padding(16.dp)); TextButton(onClick = { val id = entry.id.toString(); favorites = if (id in favorites) favorites - id else favorites + id; prefs.edit().putStringSet("ids", favorites).apply() }) { Text(if (entry.id.toString() in favorites) "সংরক্ষিত — সরান" else "দোয়া সংরক্ষণ করুন") } } } }
    }
}
