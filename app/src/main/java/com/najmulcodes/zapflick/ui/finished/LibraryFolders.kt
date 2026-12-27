package com.najmulcodes.zapflick.ui.finished

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.najmulcodes.zapflick.R
import com.najmulcodes.zapflick.domain.model.DownloadItem

enum class LibraryFolder(@StringRes val label: Int, @DrawableRes val art: Int) {
    ALL(R.string.library_all, R.drawable.folder_twilight),
    VIDEOS(R.string.library_videos, R.drawable.folder_teal),
    AUDIO(R.string.library_audio, R.drawable.folder_gold);

    fun contains(item: DownloadItem): Boolean = when (this) {
        ALL -> true
        VIDEOS -> !item.isAudio()
        AUDIO -> item.isAudio()
    }
}

private val AUDIO_EXTENSIONS = setOf("mp3", "m4a", "aac", "opus", "ogg", "flac", "wav")

private fun DownloadItem.isAudio(): Boolean =
    saved?.displayName?.substringAfterLast('.')?.lowercase() in AUDIO_EXTENSIONS

/** Raised folder cards that filter the list. Counts come from the real items. */
@Composable
fun FolderRow(
    items: List<DownloadItem>,
    current: LibraryFolder,
    onSelect: (LibraryFolder) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        LibraryFolder.values().forEach { folder ->
            val interaction = remember { MutableInteractionSource() }
            val pressed by interaction.collectIsPressedAsState()
            val scale by animateFloatAsState(if (pressed) 0.96f else 1f, androidx.compose.animation.core.tween(100), label = "press")
            val isCurrent = folder == current
            Surface(
                onClick = { onSelect(folder) },
                interactionSource = interaction,
                modifier = Modifier
                    .weight(1f)
                    .graphicsLayer { scaleX = scale; scaleY = scale }
                    .semantics { selected = isCurrent },
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shadowElevation = if (isCurrent) 3.dp else 0.dp,
                border = BorderStroke(
                    1.dp,
                    if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                ),
            ) {
                Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(painterResource(folder.art), contentDescription = null, modifier = Modifier.size(72.dp))
                    Text(stringResource(folder.label), style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = items.count(folder::contains).toString(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
