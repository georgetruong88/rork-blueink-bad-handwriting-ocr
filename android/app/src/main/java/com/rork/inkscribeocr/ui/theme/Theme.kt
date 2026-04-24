package com.rork.inkscribeocr.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val InkBlue = Color(0xFF1C3FAA)
val InkBlueDeep = Color(0xFF0E2478)
val InkBlueSoft = Color(0xFF5A77D6)
val InkBlueSurface = Color(0xFFE4EBFB)
val PaperIvory = Color(0xFFFBF8F1)
val PaperIvoryDim = Color(0xFFF1ECDF)
val PaperRule = Color(0xFFD9E0F1)
val InkOnPaper = Color(0xFF17204A)
val InkMuted = Color(0xFF6A7391)

private val LightColors = lightColorScheme(
    primary = InkBlue,
    onPrimary = Color.White,
    primaryContainer = InkBlueSurface,
    onPrimaryContainer = InkBlueDeep,
    secondary = InkBlueDeep,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD4DEF6),
    onSecondaryContainer = InkBlueDeep,
    tertiary = Color(0xFF7D5A3C),
    onTertiary = Color.White,
    background = PaperIvory,
    onBackground = InkOnPaper,
    surface = PaperIvory,
    onSurface = InkOnPaper,
    surfaceVariant = PaperIvoryDim,
    onSurfaceVariant = InkMuted,
    surfaceContainer = Color(0xFFF5EFDE),
    surfaceContainerHigh = Color(0xFFEFE8D3),
    surfaceContainerHighest = Color(0xFFE9E1C9),
    surfaceContainerLow = Color(0xFFFAF5E7),
    surfaceContainerLowest = Color.White,
    outline = Color(0xFFBFC4D8),
    outlineVariant = PaperRule,
    error = Color(0xFFB3261E),
    onError = Color.White,
)

private val DarkColors = darkColorScheme(
    primary = InkBlueSoft,
    onPrimary = Color(0xFF001352),
    primaryContainer = InkBlueDeep,
    onPrimaryContainer = Color(0xFFDCE3FF),
    secondary = Color(0xFFB8C3E8),
    onSecondary = Color(0xFF202D5C),
    secondaryContainer = Color(0xFF324178),
    onSecondaryContainer = Color(0xFFD6DFFF),
    background = Color(0xFF10132A),
    onBackground = Color(0xFFE1E4F4),
    surface = Color(0xFF10132A),
    onSurface = Color(0xFFE1E4F4),
    surfaceVariant = Color(0xFF1A1F40),
    onSurfaceVariant = Color(0xFFB7BDD6),
    surfaceContainer = Color(0xFF181C38),
    surfaceContainerHigh = Color(0xFF1F2445),
    surfaceContainerHighest = Color(0xFF272D52),
    outline = Color(0xFF565D7A),
    outlineVariant = Color(0xFF2B3254),
)

private val AppTypography = Typography(
    displayLarge = TextStyle(fontSize = 57.sp, fontWeight = FontWeight.Black, letterSpacing = (-1.5).sp),
    displayMedium = TextStyle(fontSize = 44.sp, fontWeight = FontWeight.Black, letterSpacing = (-1).sp),
    displaySmall = TextStyle(fontSize = 34.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.5).sp),
    headlineLarge = TextStyle(fontSize = 30.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.3).sp),
    headlineMedium = TextStyle(fontSize = 26.sp, fontWeight = FontWeight.Bold),
    headlineSmall = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.SemiBold),
    titleLarge = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.1.sp),
    titleSmall = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.4.sp),
    labelMedium = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.5.sp),
    labelSmall = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.5.sp),
)

@Composable
fun AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        content = content
    )
}
