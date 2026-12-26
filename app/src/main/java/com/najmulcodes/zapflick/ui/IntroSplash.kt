package com.najmulcodes.zapflick.ui

import android.media.AudioManager
import android.net.Uri
import android.widget.VideoView
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.viewinterop.AndroidView
import com.najmulcodes.zapflick.R
import kotlinx.coroutines.delay

/** Plays the brand animation once on a cold start. A tap skips it, and it can never hang the app. */
@Composable
fun IntroSplash(onFinished: () -> Unit) {
    val finish by rememberUpdatedState(onFinished)
    LaunchedEffect(Unit) {
        delay(4_000)
        finish()
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF09090B))
            .clickable(remember { MutableInteractionSource() }, indication = null) { finish() },
        contentAlignment = Alignment.Center,
    ) {
        AndroidView(
            factory = { context ->
                VideoView(context).apply {
                    // Do not pause the user's music for a silent animation.
                    setAudioFocusRequest(AudioManager.AUDIOFOCUS_NONE)
                    setOnCompletionListener { finish() }
                    setOnErrorListener { _, _, _ ->
                        finish()
                        true
                    }
                    setVideoURI(Uri.parse("android.resource://${context.packageName}/${R.raw.noirframe_intro}"))
                    start()
                }
            },
            onRelease = { it.stopPlayback() },
        )
    }
}
