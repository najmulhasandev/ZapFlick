package com.najmulcodes.zapflick.ui.browser

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import android.os.Environment
import android.os.StatFs
import android.text.format.Formatter
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.najmulcodes.zapflick.R

/** Real usage of the phone's data partition. Shows nothing if it cannot be read. */
@Composable
fun StorageCard(modifier: Modifier = Modifier) {
    var storage by remember { mutableStateOf<Pair<Long, Long>?>(null) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        storage = runCatching {
            val stat = StatFs(Environment.getDataDirectory().path)
            stat.totalBytes to stat.availableBytes
        }.getOrNull()
    }
    val (total, free) = storage ?: return
    if (total <= 0) return

    val context = LocalContext.current
    val used = total - free
    var target by remember { mutableStateOf(0f) }
    LaunchedEffect(used, total) { target = used.toFloat() / total }
    val fraction = animateFloatAsState(target, androidx.compose.animation.core.tween(650), label = "storage")
    val accent = MaterialTheme.colorScheme.primary
    val track = MaterialTheme.colorScheme.surfaceContainerHighest
    fun size(bytes: Long) = Formatter.formatShortFileSize(context, bytes)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.size(72.dp)) {
                    val stroke = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Butt)
                    val filled = fraction.value * 40
                    repeat(40) { index ->
                        val start = -90f + 9f * index
                        drawArc(track, start, 7f, false, style = stroke)
                        val part = (filled - index).coerceIn(0f, 1f)
                        if (part > 0) drawArc(accent, start, 7f * part, false, style = stroke)
                    }
                }
                Text("${(used * 100 / total)}%", style = MaterialTheme.typography.titleSmall)
            }
            Column {
                Text(stringResource(R.string.storage_title), style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.storage_used_of, size(used), size(total)))
                Text(stringResource(R.string.storage_free, size(free)), color = MaterialTheme.colorScheme.tertiary)
            }
        }
    }
}
