package com.booker.data.remote.firestore

import com.booker.domain.model.AuthUser
import com.booker.domain.model.ReadingPreferences
import com.booker.domain.model.ThemeMode
import com.booker.domain.model.UserProfile
import com.booker.domain.validation.AuthValidator
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue

/** Field names of users/{userId}. They must match firebase/firestore.rules. */
object UserProfileFields {
    const val COLLECTION = "users"
    const val USER_ID = "userId"
    const val FULL_NAME = "fullName"
    const val EMAIL = "email"
    const val PROFILE_IMAGE_URL = "profileImageUrl"

    /** Optional: only present once the user picks their own photo. */
    const val AVATAR_BASE64 = "avatarBase64"
    const val CREATED_AT = "createdAt"
    const val UPDATED_AT = "updatedAt"
    const val READING_PREFERENCES = "readingPreferences"

    const val PREF_THEME = "theme"
    const val PREF_FONT_SIZE = "fontSize"
    const val PREF_LINE_SPACING = "lineSpacing"
}

/** The document written the first time a user signs in. Timestamps are filled in by the server. */
fun newProfileData(user: AuthUser): Map<String, Any?> = mapOf(
    UserProfileFields.USER_ID to user.uid,
    UserProfileFields.FULL_NAME to user.displayName.orEmpty().trim().take(AuthValidator.MAX_NAME_LENGTH),
    UserProfileFields.EMAIL to user.email.orEmpty(),
    UserProfileFields.PROFILE_IMAGE_URL to user.photoUrl.orEmpty(),
    UserProfileFields.CREATED_AT to FieldValue.serverTimestamp(),
    UserProfileFields.UPDATED_AT to FieldValue.serverTimestamp(),
    UserProfileFields.READING_PREFERENCES to defaultReadingPreferencesData(),
)

fun defaultReadingPreferencesData(): Map<String, Any> {
    val defaults = ReadingPreferences()
    return mapOf(
        UserProfileFields.PREF_THEME to defaults.theme.name,
        UserProfileFields.PREF_FONT_SIZE to defaults.fontSizeSp,
        UserProfileFields.PREF_LINE_SPACING to defaults.lineSpacing.toDouble(),
    )
}

/** Reads a profile document defensively: missing or malformed fields fall back to defaults. */
fun parseUserProfile(userId: String, data: Map<String, Any?>): UserProfile = UserProfile(
    userId = userId,
    fullName = data[UserProfileFields.FULL_NAME] as? String ?: "",
    email = data[UserProfileFields.EMAIL] as? String ?: "",
    profileImageUrl = (data[UserProfileFields.PROFILE_IMAGE_URL] as? String)?.takeIf { it.isNotBlank() },
    avatarBase64 = (data[UserProfileFields.AVATAR_BASE64] as? String)?.takeIf { it.isNotBlank() },
    createdAtMillis = (data[UserProfileFields.CREATED_AT] as? Timestamp)?.toDate()?.time,
    readingPreferences = parseReadingPreferences(data[UserProfileFields.READING_PREFERENCES] as? Map<*, *>),
)

private fun parseReadingPreferences(data: Map<*, *>?): ReadingPreferences {
    if (data == null) return ReadingPreferences()

    val fontSize = (data[UserProfileFields.PREF_FONT_SIZE] as? Number)?.toInt()
        ?: ReadingPreferences.DEFAULT_FONT_SIZE_SP
    val lineSpacing = (data[UserProfileFields.PREF_LINE_SPACING] as? Number)?.toFloat()
        ?: ReadingPreferences.DEFAULT_LINE_SPACING

    return ReadingPreferences(
        theme = ThemeMode.fromName(data[UserProfileFields.PREF_THEME] as? String),
        fontSizeSp = fontSize.coerceIn(
            ReadingPreferences.MIN_FONT_SIZE_SP,
            ReadingPreferences.MAX_FONT_SIZE_SP,
        ),
        lineSpacing = lineSpacing.coerceIn(
            ReadingPreferences.MIN_LINE_SPACING,
            ReadingPreferences.MAX_LINE_SPACING,
        ),
    )
}
