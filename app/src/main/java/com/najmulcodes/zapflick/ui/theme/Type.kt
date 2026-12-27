package com.najmulcodes.zapflick.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import com.najmulcodes.zapflick.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val Inter = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_bold, FontWeight.Bold),
)

private val Base = Typography(
    headlineMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 36.sp),
    headlineSmall = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 24.sp, lineHeight = 32.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 28.sp),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.1.sp,
    ),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.2.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp),
)

/** Every text role uses Inter, including the ones not customised above. */
val AppTypography = Typography(
    displayLarge = Base.displayLarge.copy(fontFamily = Inter),
    displayMedium = Base.displayMedium.copy(fontFamily = Inter),
    displaySmall = Base.displaySmall.copy(fontFamily = Inter),
    headlineLarge = Base.headlineLarge.copy(fontFamily = Inter),
    headlineMedium = Base.headlineMedium.copy(fontFamily = Inter),
    headlineSmall = Base.headlineSmall.copy(fontFamily = Inter),
    titleLarge = Base.titleLarge.copy(fontFamily = Inter),
    titleMedium = Base.titleMedium.copy(fontFamily = Inter),
    titleSmall = Base.titleSmall.copy(fontFamily = Inter),
    bodyLarge = Base.bodyLarge.copy(fontFamily = Inter),
    bodyMedium = Base.bodyMedium.copy(fontFamily = Inter),
    bodySmall = Base.bodySmall.copy(fontFamily = Inter),
    labelLarge = Base.labelLarge.copy(fontFamily = Inter),
    labelMedium = Base.labelMedium.copy(fontFamily = Inter),
    labelSmall = Base.labelSmall.copy(fontFamily = Inter),
)
