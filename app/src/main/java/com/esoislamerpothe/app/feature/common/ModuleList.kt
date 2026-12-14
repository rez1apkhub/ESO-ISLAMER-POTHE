package com.esoislamerpothe.app.feature.common

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.esoislamerpothe.app.ui.components.GlassBox

/**
 * A feature module entry. [route] is non-null only when the feature really works and can be opened.
 */
data class ModuleItem(
    val title: String,
    val description: String,
    val route: String? = null
) {
    val ready: Boolean get() = route != null
}

/**
 * Honest module list: each module shows its real status. Nothing pretends to be finished,
 * and no religious content is fabricated.
 */
@Composable
fun ModuleList(
    heading: String,
    items: List<ModuleItem>,
    modifier: Modifier = Modifier,
    onOpen: (String) -> Unit = {}
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = heading,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
        items(items) { m ->
            val route = m.route
            GlassBox(
                tint = com.esoislamerpothe.app.ui.components.holographicAccent(m.title),
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (route != null) Modifier.clickable { onOpen(route) } else Modifier)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(m.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            m.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = if (m.ready) "খুলুন" else "শীঘ্রই আসছে",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (m.ready) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.secondary
                        }
                    )
                }
            }
        }
    }
}
