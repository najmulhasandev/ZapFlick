package com.najmulcodes.zapflick.ui.browser

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.najmulcodes.zapflick.R
import com.najmulcodes.zapflick.ui.finished.SavedRow
import com.najmulcodes.zapflick.ui.theme.pressFeedback

@Composable
internal fun HomeCollections(
    onLibrary: () -> Unit,
    onVault: () -> Unit,
    onPlay: (Long) -> Unit,
    viewModel: BrowserViewModel = hiltViewModel(),
) {
    val recent by viewModel.recentlySaved.collectAsStateWithLifecycle()
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Shortcut(R.drawable.folder_teal, R.string.nav_finished, onLibrary)
        Shortcut(R.drawable.vault_shield, R.string.private_title, onVault)
    }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.recent_downloads), style = MaterialTheme.typography.titleMedium)
        val files = recent
        when {
            files == null -> LinearProgressIndicator(Modifier.fillMaxWidth())
            files.isEmpty() -> Text(stringResource(R.string.finished_empty), color = MaterialTheme.colorScheme.onSurfaceVariant)
            else -> files.forEach { SavedRow(it, onPlay) }
        }
    }
}

@Composable
private fun RowScope.Shortcut(art: Int, label: Int, onClick: () -> Unit) {
    val source = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        modifier = Modifier.weight(1f).pressFeedback(source),
        interactionSource = source,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Image(painterResource(art), null, Modifier.size(64.dp))
            Text(stringResource(label), style = MaterialTheme.typography.titleSmall)
        }
    }
}
