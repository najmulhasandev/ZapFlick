package com.najmulcodes.zapflick.ui.theme

import androidx.compose.material3.Shapes
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val MidnightShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFC6B9FF),
    onPrimary = Color(0xFF30235C),
    primaryContainer = Color(0xFF473674),
    onPrimaryContainer = Color(0xFFE9E1FF),
    secondary = Color(0xFFC8C6D0),
    onSecondary = Color(0xFF302E37),
    secondaryContainer = Color(0xFF41404A),
    onSecondaryContainer = Color(0xFFE5E3EE),
    tertiary = Color(0xFF93D9C1),
    onTertiary = Color(0xFF06382B),
    tertiaryContainer = Color(0xFF154E3E),
    onTertiaryContainer = Color(0xFFB2F0D9),
    background = Color(0xFF09090B),
    onBackground = Color(0xFFF1F0F5),
    surface = Color(0xFF101014),
    onSurface = Color(0xFFF1F0F5),
    surfaceVariant = Color(0xFF27272F),
    onSurfaceVariant = Color(0xFFB6B5C0),
    outline = Color(0xFF888894),
    outlineVariant = Color(0xFF36363F),
    surfaceContainerLowest = Color(0xFF09090B),
    surfaceContainerLow = Color(0xFF141419),
    surfaceContainer = Color(0xFF1B1B21),
    surfaceContainerHigh = Color(0xFF24242D),
    surfaceContainerHighest = Color(0xFF2E2E38),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    scrim = Color(0xFF000000),
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF54419D),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE9E1FF),
    onPrimaryContainer = Color(0xFF211047),
    secondary = Color(0xFF5E5B69),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE5E2EE),
    onSecondaryContainer = Color(0xFF211F29),
    tertiary = Color(0xFF206A55),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFB2F0D9),
    onTertiaryContainer = Color(0xFF062D22),
    background = Color(0xFFF7F6FA),
    onBackground = Color(0xFF19191F),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF19191F),
    surfaceVariant = Color(0xFFE7E5EC),
    onSurfaceVariant = Color(0xFF54535F),
    outline = Color(0xFF73727F),
    outlineVariant = Color(0xFFD1CFD8),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF3F2F7),
    surfaceContainer = Color(0xFFEDECF3),
    surfaceContainerHigh = Color(0xFFE6E5ED),
    surfaceContainerHighest = Color(0xFFDEDEE7),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    scrim = Color(0xFF000000),
)

/** Dark-first with the brand palette. Dynamic color is opt-in so the brand colors win by default. */
@Composable
fun ZapFlickTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        darkTheme -> DarkColors
        else -> LightColors
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = MidnightShapes,
        content = content,
    )
}
