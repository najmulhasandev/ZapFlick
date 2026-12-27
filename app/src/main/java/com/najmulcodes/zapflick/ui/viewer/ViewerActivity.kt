package com.najmulcodes.zapflick.ui.viewer

import androidx.compose.runtime.getValue
import androidx.compose.runtime.DisposableEffect
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.najmulcodes.zapflick.domain.settings.ThemeMode
import com.najmulcodes.zapflick.domain.settings.SettingsRepository
import javax.inject.Inject
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.najmulcodes.zapflick.ui.theme.ZapFlickTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * Shows a PDF (and, later, an HTML file) handed over by another app or by Noirframe itself.
 *
 * It is a separate Activity from MainActivity on purpose: launchMode is standard, so every file
 * opens in the caller's task and Back returns to the app the file came from. A rotation recreates
 * the Activity; the document and the open PDF live in the ViewModel and survive it.
 */
@AndroidEntryPoint
class ViewerActivity : ComponentActivity() {

    @Inject lateinit var settingsRepository: SettingsRepository

    private val viewModel: ViewerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        viewModel.start(ViewerIntents.documentUri(intent), intent?.type)
        setContent {
            val settings by settingsRepository.settings.collectAsStateWithLifecycle()
            val dark = when (settings.theme) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
            }
            DisposableEffect(dark) {
                val bars = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { dark }
                enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
                onDispose { }
            }
            ZapFlickTheme(darkTheme = dark, dynamicColor = settings.dynamicColor) {
                ViewerScreen(viewModel = viewModel, onBack = ::finish)
            }
        }
    }
}
