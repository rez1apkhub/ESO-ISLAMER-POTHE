package com.esoislamerpothe.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.esoislamerpothe.app.core.content.DailyItem

/** One ayah / hadith / dua with Arabic, Bengali meaning, exact source, grading and review status. */
@Composable
fun ContentEntry(item: DailyItem, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (item.arabic.isNotEmpty()) {
            Text(
                item.arabic,
                fontSize = 24.sp,
                lineHeight = 42.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        if (item.transliteration.isNotEmpty()) {
            Text(item.transliteration, fontSize = 14.sp, color = MaterialTheme.colorScheme.secondary)
        }
        Text(
            item.translation,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            "সূত্র: " + item.source,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (item.grade.isNotEmpty()) {
            Text(
                "মান: " + item.grade,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Text(
            if (item.approved) {
                "আলেম কর্তৃক পর্যালোচিত" + (if (item.reviewer.isNotEmpty()) " (" + item.reviewer + ")" else "")
            } else {
                "উৎস থেকে হুবহু নেওয়া — আলেমের পর্যালোচনা বাকি"
            },
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
