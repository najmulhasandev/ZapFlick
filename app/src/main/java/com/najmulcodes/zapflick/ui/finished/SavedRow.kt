package com.najmulcodes.zapflick.ui.finished

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.najmulcodes.zapflick.R
import com.najmulcodes.zapflick.domain.model.DownloadItem
import com.najmulcodes.zapflick.domain.util.formatDuration
import com.najmulcodes.zapflick.ui.util.label

@Composable
internal fun DownloadItem.mediaDetails(): String = listOfNotNull(
    saved?.displayName?.substringAfterLast('.', "")?.takeIf { it.isNotBlank() }?.uppercase(),
    durationSeconds?.takeIf { it > 0 }?.let(::formatDuration),
    selection.label(),
).joinToString("  ·  ")

@Composable
internal fun SavedRow(item: DownloadItem, onPlay: (Long) -> Unit) {
    if (item.isPrivate) return
    val context = LocalContext.current
    Surface(
        onClick = { item.saved?.let { openSaved(context, it) { onPlay(item.id) } } },
        enabled = item.saved != null,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Row(
            Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val fallback = painterResource(R.drawable.folder_twilight)
            AsyncImage(
                model = item.thumbnailUrl,
                contentDescription = null,
                error = fallback,
                fallback = fallback,
                contentScale = ContentScale.Crop,
                modifier = Modifier.width(84.dp).aspectRatio(1.6f).clip(MaterialTheme.shapes.small),
            )
            Column(Modifier.weight(1f)) {
                Text(item.title, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(item.mediaDetails(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
