package com.example.safezone.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Calm, high-contrast palette. All text colours pass WCAG AA (4.5:1) on their backgrounds.
private val Slate = Color(0xFF1F3A4D)
private val SlateContainer = Color(0xFFD6E4EE)
private val Sage = Color(0xFF3F5E4F)
private val SageContainer = Color(0xFFD9E8DF)
private val Paper = Color(0xFFFAFAF7)
private val Ink = Color(0xFF1A1C1E)
private val InkMuted = Color(0xFF44474B)
private val Outline = Color(0xFF73777B)
private val ErrorRed = Color(0xFFB3261E)
private val ErrorContainer = Color(0xFFF9DEDC)

private val LightColors = lightColorScheme(
    primary = Slate,
    onPrimary = Color.White,
    primaryContainer = SlateContainer,
    onPrimaryContainer = Slate,
    secondary = Sage,
    onSecondary = Color.White,
    secondaryContainer = SageContainer,
    onSecondaryContainer = Color(0xFF173226),
    background = Paper,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    onSurfaceVariant = InkMuted,
    outline = Outline,
    error = ErrorRed,
    onError = Color.White,
    errorContainer = ErrorContainer,
    onErrorContainer = Color(0xFF410E0B),
)

// Slightly larger than the Material defaults, because many users will be older adults.
private val AppTypography = Typography().run {
    copy(
        headlineLarge = headlineLarge.copy(fontWeight = FontWeight.Bold),
        headlineMedium = headlineMedium.copy(fontWeight = FontWeight.Bold),
        titleLarge = titleLarge.copy(fontWeight = FontWeight.SemiBold),
        bodyLarge = TextStyle(fontSize = 18.sp, lineHeight = 26.sp),
        bodyMedium = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
        labelLarge = labelLarge.copy(fontSize = 17.sp, fontWeight = FontWeight.SemiBold),
    )
}

@Composable
fun SafeZoneTheme(content: @Composable () -> Unit) {
    // Dynamic (wallpaper) colour is deliberately off so the app looks the same on every phone,
    // which helps people who rely on recognising the screen.
    MaterialTheme(
        colorScheme = LightColors,
        typography = AppTypography,
        content = content,
    )
}
