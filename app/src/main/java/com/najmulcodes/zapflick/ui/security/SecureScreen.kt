package com.najmulcodes.zapflick.ui.security

import android.view.Window
import java.util.WeakHashMap
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext

private tailrec fun Context.activity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.activity()
    else -> null
}

// Two destinations can coexist during a navigation transition. The last owner clears the flag.
private val secureOwners = WeakHashMap<Window, Int>()

/**
 * While this is on screen and [enabled], screenshots and the recents preview are blocked
 * (FLAG_SECURE). It is switched off again when the screen goes away.
 */
@Composable
fun SecureScreen(enabled: Boolean) {
    val context = LocalContext.current
    val window = context.activity()?.window ?: return
    if (!enabled) return
    DisposableEffect(window) {
        secureOwners[window] = (secureOwners[window] ?: 0) + 1
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        onDispose {
            val remaining = secureOwners.getValue(window) - 1
            if (remaining == 0) {
                secureOwners.remove(window)
                window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
            } else {
                secureOwners[window] = remaining
            }
        }
    }
}
