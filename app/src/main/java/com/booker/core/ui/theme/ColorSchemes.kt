package com.booker.core.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Mapping: Primary = Deep Indigo, Secondary = Warm Beige, Tertiary (accent) = Muted Gold.
// Text-on-colour pairs were chosen for at least WCAG AA contrast (4.5:1).

val LightColorScheme = lightColorScheme(
    primary = DeepIndigo,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDEE0FF),
    onPrimaryContainer = Color(0xFF0A1259),
    secondary = WarmBeige,
    onSecondary = Color(0xFF2B2214),
    secondaryContainer = Color(0xFFF1E6D0),
    onSecondaryContainer = Color(0xFF2B2214),
    tertiary = MutedGold,
    onTertiary = Color(0xFF2B2000),
    tertiaryContainer = Color(0xFFF4E3B5),
    onTertiaryContainer = Color(0xFF3A2A00),
    background = OffWhite,
    onBackground = Color(0xFF1D1B16),
    surface = OffWhite,
    onSurface = Color(0xFF1D1B16),
    surfaceVariant = Color(0xFFEAE6DC),
    onSurfaceVariant = Color(0xFF4A473F),
    outline = Color(0xFF7B7768),
    outlineVariant = Color(0xFFCCC7B8),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF5F2EA),
    surfaceContainer = Color(0xFFF0EDE4),
    surfaceContainerHigh = Color(0xFFEAE7DE),
    surfaceContainerHighest = Color(0xFFE4E1D8),
)

val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFB8BFFF),
    onPrimary = Color(0xFF101A6B),
    primaryContainer = DeepIndigo,
    onPrimaryContainer = Color(0xFFDEE0FF),
    secondary = WarmBeige,
    onSecondary = Color(0xFF3B2F1A),
    secondaryContainer = Color(0xFF54462E),
    onSecondaryContainer = Color(0xFFF1E6D0),
    tertiary = Color(0xFFDDB964),
    onTertiary = Color(0xFF3F2E00),
    tertiaryContainer = Color(0xFF5A4300),
    onTertiaryContainer = Color(0xFFFFDF9A),
    background = DeepCharcoal,
    onBackground = Color(0xFFE6E1E5),
    surface = DeepCharcoal,
    onSurface = Color(0xFFE6E1E5),
    surfaceVariant = Color(0xFF3A3A40),
    onSurfaceVariant = Color(0xFFC9C5CC),
    outline = Color(0xFF938F99),
    outlineVariant = Color(0xFF49454F),
    surfaceContainerLowest = Color(0xFF141417),
    surfaceContainerLow = Color(0xFF1F1F23),
    surfaceContainer = Color(0xFF232327),
    surfaceContainerHigh = Color(0xFF2D2D31),
    surfaceContainerHighest = Color(0xFF38383C),
)

/** Warm paper-like light scheme for the Sepia reading theme. */
val SepiaColorScheme = lightColorScheme(
    primary = Color(0xFF353B8A),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD9DAF2),
    onPrimaryContainer = Color(0xFF0F1550),
    secondary = Color(0xFFCDB68A),
    onSecondary = Color(0xFF2B2214),
    secondaryContainer = Color(0xFFE8D9B5),
    onSecondaryContainer = Color(0xFF3A2D18),
    tertiary = Color(0xFFB88A2E),
    onTertiary = Color(0xFF241900),
    tertiaryContainer = Color(0xFFF0DCA6),
    onTertiaryContainer = Color(0xFF3A2A00),
    background = Color(0xFFF4ECD8),
    onBackground = Color(0xFF4A3A2C),
    surface = Color(0xFFF4ECD8),
    onSurface = Color(0xFF4A3A2C),
    surfaceVariant = Color(0xFFE6DABD),
    onSurfaceVariant = Color(0xFF5B4636),
    outline = Color(0xFF8C7A63),
    outlineVariant = Color(0xFFD3C4A3),
    surfaceContainerLowest = Color(0xFFFBF6E9),
    surfaceContainerLow = Color(0xFFF0E7D0),
    surfaceContainer = Color(0xFFEBE0C6),
    surfaceContainerHigh = Color(0xFFE5D9BC),
    surfaceContainerHighest = Color(0xFFDFD2B3),
)
