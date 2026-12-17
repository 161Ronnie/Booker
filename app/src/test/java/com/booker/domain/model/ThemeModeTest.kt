package com.booker.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class ThemeModeTest {

    @Test
    fun fromName_returnsMatchingMode() {
        assertEquals(ThemeMode.SEPIA, ThemeMode.fromName("SEPIA"))
        assertEquals(ThemeMode.DARK, ThemeMode.fromName("DARK"))
    }

    @Test
    fun fromName_fallsBackToSystemForNull() {
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromName(null))
    }

    @Test
    fun fromName_fallsBackToSystemForUnknownValue() {
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromName("NOT_A_THEME"))
    }
}
