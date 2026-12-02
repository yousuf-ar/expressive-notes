package com.expressivenotes.app.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// ---------------------------------------------------------------------------
// Static "violet + coral" expressive palettes. These are used on devices
// below Android 12; on Android 12+ the app adopts the wallpaper-derived
// Dynamic Color scheme instead (see Theme.kt).
// ---------------------------------------------------------------------------

val LightExpressiveScheme = lightColorScheme(
    primary = Color(0xFF5B54C9),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE2E0FF),
    onPrimaryContainer = Color(0xFF150B66),
    secondary = Color(0xFF5F5875),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE5DFF8),
    onSecondaryContainer = Color(0xFF1B182B),
    tertiary = Color(0xFFB0472A),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFDBCF),
    onTertiaryContainer = Color(0xFF3B0900),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFFDF8F4),
    onBackground = Color(0xFF1A1B21),
    surface = Color(0xFFFDF8F4),
    onSurface = Color(0xFF1A1B21),
    surfaceVariant = Color(0xFFE4E1EC),
    onSurfaceVariant = Color(0xFF47464F),
    outline = Color(0xFF777680),
    outlineVariant = Color(0xFFC8C5D0),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFF2F3037),
    inverseOnSurface = Color(0xFFF1F0F7),
    inversePrimary = Color(0xFFC3C4FF),
    surfaceDim = Color(0xFFDBD9E0),
    surfaceBright = Color(0xFFFDF8F4),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF7F2FA),
    surfaceContainer = Color(0xFFF1EDF4),
    surfaceContainerHigh = Color(0xFFECE7EF),
    surfaceContainerHighest = Color(0xFFE6E1E9),
)

val DarkExpressiveScheme = darkColorScheme(
    primary = Color(0xFFC3C4FF),
    onPrimary = Color(0xFF1B1686),
    primaryContainer = Color(0xFF33319C),
    onPrimaryContainer = Color(0xFFE1E0FF),
    secondary = Color(0xFFC8C3DC),
    onSecondary = Color(0xFF2F2A42),
    secondaryContainer = Color(0xFF454059),
    onSecondaryContainer = Color(0xFFE5DFF7),
    tertiary = Color(0xFFFFB4A0),
    onTertiary = Color(0xFF5E1704),
    tertiaryContainer = Color(0xFF7C2C15),
    onTertiaryContainer = Color(0xFFFFDACE),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF131318),
    onBackground = Color(0xFFE4E1E9),
    surface = Color(0xFF131318),
    onSurface = Color(0xFFE4E1E9),
    surfaceVariant = Color(0xFF47464F),
    onSurfaceVariant = Color(0xFFC8C5D0),
    outline = Color(0xFF91909A),
    outlineVariant = Color(0xFF47464F),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFFE4E1E9),
    inverseOnSurface = Color(0xFF2F3037),
    inversePrimary = Color(0xFF5B54C9),
    surfaceDim = Color(0xFF131318),
    surfaceBright = Color(0xFF3A3A41),
    surfaceContainerLowest = Color(0xFF0E0E13),
    surfaceContainerLow = Color(0xFF1B1B21),
    surfaceContainer = Color(0xFF1F1F25),
    surfaceContainerHigh = Color(0xFF2A2A30),
    surfaceContainerHighest = Color(0xFF35353B),
)
