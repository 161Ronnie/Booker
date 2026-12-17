package com.booker.core.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Page colours for the PDF/EPUB readers (Phases 5 and 6). Kept separate from the Material
 * colour scheme because reading surfaces are tuned for long sessions, not UI chrome.
 */
@Immutable
data class ReaderPalette(
    val background: Color,
    val text: Color,
    val secondaryText: Color,
) {
    companion object {
        val Light = ReaderPalette(
            background = OffWhite,
            text = Color(0xFF1D1B16),
            secondaryText = Color(0xFF5E5A50),
        )
        val Dark = ReaderPalette(
            background = Color(0xFF121214),
            text = Color(0xFFD7D3CC),
            secondaryText = Color(0xFFA8A49C),
        )
        val Sepia = ReaderPalette(
            background = Color(0xFFF4ECD8),
            text = Color(0xFF5B4636),
            secondaryText = Color(0xFF7D6752),
        )
    }
}

val LocalReaderPalette = staticCompositionLocalOf { ReaderPalette.Light }
