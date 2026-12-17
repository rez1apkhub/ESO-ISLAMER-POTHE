package com.esoislamerpothe.app.feature.library

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.net.Uri
import android.provider.OpenableColumns
import org.json.JSONArray
import org.json.JSONObject

private val categories = listOf("কোরআন ও তাফসির", "হাদিস গ্রন্থ", "নবী-রাসূলদের জীবনী", "ইসলামিক ইতিহাস", "আকিদা ও তাওহিদ", "ফিকহ ও মাসআলা", "দোয়া ও জিকির", "সাহাবিদের জীবনী", "নারী ও পরিবার", "আত্মশুদ্ধি ও আখলাক", "শিশুতোষ বই", "পরকাল ও আখিরাত")
private val colors = listOf(0xFF205B46,0xFF304A73,0xFF743E36,0xFF58436F,0xFF78602C,0xFF245D64)
private data class Book(val title:String,val category:Int,val uri:String)

@Composable
fun LibraryScreen() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("library_v1",0) }
    var books by remember { mutableStateOf(runCatching { val a=JSONArray(prefs.getString("books","[]")); (0 until a.length()).map { val o=a.getJSONObject(it); Book(o.getString("title"),o.getInt("category"),o.getString("uri")) } }.getOrDefault(emptyList())) }
    var category by rememberSaveable { mutableIntStateOf(-1) }
    var query by rememberSaveable { mutableStateOf("") }
    var density by rememberSaveable { mutableIntStateOf(prefs.getInt("density",3).coerceIn(2,4)) }
    var theme by rememberSaveable { mutableIntStateOf(prefs.getInt("theme",0).coerceIn(0,2)) }
    LaunchedEffect(density, theme) { prefs.edit().putInt("density",density).putInt("theme",theme).apply() }
    var readingUri by rememberSaveable { mutableStateOf<String?>(null) }
    var allBooks by rememberSaveable { mutableStateOf(false) }
    var selected by remember { mutableStateOf<Book?>(null) }
    var removePending by remember { mutableStateOf<Book?>(null) }
    var message by remember { mutableStateOf("") }
    fun save(next:List<Book>) { books=next; val a=JSONArray(); next.forEach { a.put(JSONObject().put("title",it.title).put("category",it.category).put("uri",it.uri)) }; prefs.edit().putString("books",a.toString()).apply() }
    val picker=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if(uri!=null && category in categories.indices) {
            runCatching { context.contentResolver.takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION) }.onFailure { message="স্থায়ী ফাইল অনুমতি পাওয়া যায়নি।" }
            val title=runCatching { context.contentResolver.query(uri,null,null,null,null)?.use { c -> if(c.moveToFirst()) c.getString(c.getColumnIndexOrThrow(OpenableColumns.DISPLAY_NAME)) else null } }.getOrNull() ?: "PDF"
            if(books.none { it.uri==uri.toString() && it.category==category }) save(books+Book(title,category,uri.toString()))
        }
    }
    readingUri?.let { uri ->
        PdfBookReader(uri, books.firstOrNull { it.uri == uri }?.title ?: "PDF") { readingUri = null }
        return
    }
    BackHandler(category>=0 || allBooks) { category=-1; allBooks=false; query="" }
    val wood=if(theme==0) Color(0xFF805C3C) else if(theme==1) Color(0xFFC5A77D) else Color(0xFF263C40)
    Column(Modifier.fillMaxSize().padding(10.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment=Alignment.CenterVertically) {
            if(category>=0 || allBooks) TextButton(onClick={category=-1;allBooks=false;query=""}) { Text("‹ সকল বিভাগ") }
            Text(if(allBooks) "আমার বই" else if(category<0) "ইসলামিক লাইব্রেরি" else categories[category],Modifier.weight(1f),style=MaterialTheme.typography.titleLarge)
            TextButton(onClick={theme=(theme+1)%3}) { Text("থিম") }
        }
        if(category<0 && !allBooks) TextButton(onClick={allBooks=true;query=""}) { Text("আমার সব বই (${books.size})") }
        OutlinedTextField(query,{query=it},Modifier.fillMaxWidth(),singleLine=true,label={Text("অনুসন্ধান")})
        Row(verticalAlignment=Alignment.CenterVertically) {
            TextButton(onClick={density=if(density==4) 2 else density+1}) { Text("প্রতি সারি: $density") }
            if(category>=0) Button(onClick={picker.launch(arrayOf("application/pdf"))}) { Text("PDF যোগ করুন") }
        }
        Text(if(category<0) "নিজস্ব অনুমোদিত PDF সংগ্রহ • ${books.size}টি বই" else "${books.count{it.category==category}}টি বই",fontSize=12.sp)
        if(message.isNotEmpty()) Text(message)
        val entries=if(category<0 && !allBooks) categories.indices.filter { categories[it].contains(query,true) }.map { Triple(categories[it],"${books.count{b->b.category==it}}টি বই",it) } else books.indices.filter { (allBooks || books[it].category==category) && books[it].title.contains(query,true) }.map { Triple(books[it].title,"PDF",it) }
        LazyColumn(Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(wood)) {
            if(entries.isEmpty()) item { Text("এখনো কোনো বই নেই। অনুমোদিত PDF যোগ করুন।",Modifier.padding(20.dp),color=Color.White) }
            items(entries.chunked(density)) { row ->
                Row(Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(Color.Black.copy(alpha=.55f),wood))).padding(start=8.dp,end=8.dp,top=16.dp),horizontalArrangement=Arrangement.spacedBy(9.dp),verticalAlignment=Alignment.Bottom) {
                    row.forEach { entry ->
                        val color=Color(colors[entry.third%colors.size])
                        Column(Modifier.weight(1f).aspectRatio(.68f).shadow(7.dp,RoundedCornerShape(3.dp)).background(Brush.horizontalGradient(listOf(Color.Black,color,color,Color.Black.copy(alpha=.65f)))).border(1.dp,Color(0xFFCFB47B),RoundedCornerShape(3.dp)).clickable { if(category<0 && !allBooks){category=entry.third;query=""}else selected=books[entry.third] }.padding(7.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.SpaceBetween) {
                            Text("۞",color=Color(0xFFE8D09A),fontSize=22.sp)
                            Text(entry.first,color=Color.White,textAlign=TextAlign.Center,fontSize=12.sp,maxLines=4)
                            Text(entry.second,color=Color(0xFFE8D09A),fontSize=11.sp)
                        }
                    }
                    repeat(density-row.size){Spacer(Modifier.weight(1f))}
                }
                Box(Modifier.fillMaxWidth().height(13.dp).background(Brush.verticalGradient(listOf(Color(0xFFE0B783),wood,Color(0xFF342219)))))
            }
        }
    }
    selected?.let { book -> AlertDialog(onDismissRequest={selected=null},title={Text(book.title)},text={Text("স্থানীয় PDF • ${categories[book.category]}")},confirmButton={TextButton(onClick={readingUri=book.uri;selected=null}){Text("পড়ুন")}},dismissButton={TextButton(onClick={removePending=book;selected=null}){Text("শেলফ থেকে সরান")}}) }
    removePending?.let { book ->
        AlertDialog(onDismissRequest={removePending=null}, title={Text("শেলফ থেকে সরাবেন?")}, text={Text(book.title + " — মূল PDF ফাইল মুছে যাবে না।")}, confirmButton={TextButton(onClick={save(books.filterNot{it==book});removePending=null}){Text("সরান")}}, dismissButton={TextButton(onClick={removePending=null}){Text("বাতিল")}})
    }
}
