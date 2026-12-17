package com.booker.domain.model

/** App-wide appearance. SYSTEM follows the device; SEPIA is a warm light theme for reading. */
enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
    SEPIA;

    companion object {
        /** Parses a stored value, falling back to SYSTEM for null or unknown names. */
        fun fromName(name: String?): ThemeMode =
            entries.firstOrNull { it.name == name } ?: SYSTEM
    }
}
