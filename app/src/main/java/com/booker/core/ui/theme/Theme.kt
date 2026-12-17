package com.booker.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import com.booker.domain.model.ThemeMode

/** Whether this mode draws light-on-dark. SEPIA is a light theme. */
fun ThemeMode.isDark(systemInDarkTheme: Boolean): Boolean = when (this) {
    ThemeMode.SYSTEM -> systemInDarkTheme
    ThemeMode.DARK -> true
    ThemeMode.LIGHT, ThemeMode.SEPIA -> false
}

@Composable
fun BookerTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit,
) {
    val isDark = themeMode.isDark(isSystemInDarkTheme())

    // Dynamic (wallpaper) colour is intentionally not used: Booker has its own palette.
    val colorScheme = when {
        themeMode == ThemeMode.SEPIA -> SepiaColorScheme
        isDark -> DarkColorScheme
        else -> LightColorScheme
    }
    val readerPalette = when {
        themeMode == ThemeMode.SEPIA -> ReaderPalette.Sepia
        isDark -> ReaderPalette.Dark
        else -> ReaderPalette.Light
    }

    CompositionLocalProvider(LocalReaderPalette provides readerPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = BookerTypography,
            shapes = BookerShapes,
            content = content,
        )
    }
}
