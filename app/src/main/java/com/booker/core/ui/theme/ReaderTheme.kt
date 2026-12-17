package com.booker.core.ui.theme

import com.booker.domain.model.ThemeMode

/** The three reading themes. "System" in the settings resolves to Light or Dark. */
enum class ReaderTheme { LIGHT, DARK, SEPIA }

fun ThemeMode.toReaderTheme(systemInDarkTheme: Boolean): ReaderTheme = when (this) {
    ThemeMode.SYSTEM -> if (systemInDarkTheme) ReaderTheme.DARK else ReaderTheme.LIGHT
    ThemeMode.LIGHT -> ReaderTheme.LIGHT
    ThemeMode.DARK -> ReaderTheme.DARK
    ThemeMode.SEPIA -> ReaderTheme.SEPIA
}

fun ReaderTheme.palette(): ReaderPalette = when (this) {
    ReaderTheme.LIGHT -> ReaderPalette.Light
    ReaderTheme.DARK -> ReaderPalette.Dark
    ReaderTheme.SEPIA -> ReaderPalette.Sepia
}
