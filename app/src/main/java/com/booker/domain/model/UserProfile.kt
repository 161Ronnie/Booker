package com.booker.domain.model

/** Reading preferences stored with the profile so they follow the user across devices. */
data class ReadingPreferences(
    val theme: ThemeMode = ThemeMode.SYSTEM,
    val fontSizeSp: Int = DEFAULT_FONT_SIZE_SP,
    val lineSpacing: Float = DEFAULT_LINE_SPACING,
) {
    companion object {
        const val MIN_FONT_SIZE_SP = 10
        const val MAX_FONT_SIZE_SP = 40
        const val DEFAULT_FONT_SIZE_SP = 18

        const val MIN_LINE_SPACING = 1.0f
        const val MAX_LINE_SPACING = 3.0f
        const val DEFAULT_LINE_SPACING = 1.5f
    }
}

/** The user's profile document (users/{userId} in Firestore). */
data class UserProfile(
    val userId: String,
    val fullName: String,
    val email: String,
    /** Photo URL from the sign-in provider (for example a Google account). */
    val profileImageUrl: String?,
    /** Photo the user chose in Booker: a small JPEG stored in the profile document, Base64-encoded. */
    val avatarBase64: String?,
    /** Null only while the server timestamp of a just-created profile is still pending. */
    val createdAtMillis: Long?,
    val readingPreferences: ReadingPreferences,
)
