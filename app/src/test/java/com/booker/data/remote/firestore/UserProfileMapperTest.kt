package com.booker.data.remote.firestore

import com.booker.domain.model.AuthUser
import com.booker.domain.model.ReadingPreferences
import com.booker.domain.model.ThemeMode
import com.google.firebase.Timestamp
import java.util.Date
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UserProfileMapperTest {

    @Test
    fun parse_readsAllFields() {
        val data = mapOf<String, Any?>(
            "fullName" to "Ada Lovelace",
            "email" to "ada@example.com",
            "profileImageUrl" to "https://example.com/ada.jpg",
            "avatarBase64" to "QUJD",
            "createdAt" to Timestamp(Date(1_700_000_000_000L)),
            "readingPreferences" to mapOf(
                "theme" to "SEPIA",
                "fontSize" to 22L, // Firestore returns whole numbers as Long
                "lineSpacing" to 1.8,
            ),
        )

        val profile = parseUserProfile("uid-1", data)

        assertEquals("uid-1", profile.userId)
        assertEquals("Ada Lovelace", profile.fullName)
        assertEquals("ada@example.com", profile.email)
        assertEquals("https://example.com/ada.jpg", profile.profileImageUrl)
        assertEquals("QUJD", profile.avatarBase64)
        assertEquals(1_700_000_000_000L, profile.createdAtMillis)
        assertEquals(ThemeMode.SEPIA, profile.readingPreferences.theme)
        assertEquals(22, profile.readingPreferences.fontSizeSp)
        assertEquals(1.8f, profile.readingPreferences.lineSpacing, 0.001f)
    }

    @Test
    fun parse_missingFields_fallBackToDefaults() {
        val profile = parseUserProfile("uid-2", emptyMap())

        assertEquals("", profile.fullName)
        assertEquals("", profile.email)
        assertNull(profile.profileImageUrl)
        assertNull(profile.avatarBase64)
        assertNull(profile.createdAtMillis)
        assertEquals(ReadingPreferences(), profile.readingPreferences)
    }

    @Test
    fun parse_blankImageUrl_becomesNull() {
        val profile = parseUserProfile("uid-3", mapOf("profileImageUrl" to "", "avatarBase64" to ""))

        assertNull(profile.profileImageUrl)
        assertNull(profile.avatarBase64)
    }

    @Test
    fun parse_outOfRangePreferences_areClamped() {
        val data = mapOf<String, Any?>(
            "readingPreferences" to mapOf(
                "theme" to "NOT_A_THEME",
                "fontSize" to 99L,
                "lineSpacing" to 0.2,
            ),
        )

        val prefs = parseUserProfile("uid-4", data).readingPreferences

        assertEquals(ThemeMode.SYSTEM, prefs.theme)
        assertEquals(ReadingPreferences.MAX_FONT_SIZE_SP, prefs.fontSizeSp)
        assertEquals(ReadingPreferences.MIN_LINE_SPACING, prefs.lineSpacing, 0.001f)
    }

    @Test
    fun newProfileData_containsExactlyTheRequiredFieldsTheRulesExpect() {
        val user = AuthUser(uid = "uid-5", displayName = "  Grace Hopper  ", email = "grace@example.com", photoUrl = null)

        val data = newProfileData(user)

        assertEquals(
            setOf("userId", "fullName", "email", "profileImageUrl", "createdAt", "updatedAt", "readingPreferences"),
            data.keys,
        )
        assertEquals("uid-5", data["userId"])
        assertEquals("Grace Hopper", data["fullName"])
        assertEquals("grace@example.com", data["email"])
        assertEquals("", data["profileImageUrl"])
    }

    @Test
    fun newProfileData_longNameIsTruncatedToTheRulesLimit() {
        val user = AuthUser(uid = "uid-6", displayName = "A".repeat(300), email = null, photoUrl = null)

        val data = newProfileData(user)

        assertEquals(100, (data["fullName"] as String).length)
        assertEquals("", data["email"])
    }

    @Test
    fun defaultReadingPreferencesData_matchesTheRulesRanges() {
        val data = defaultReadingPreferencesData()

        assertEquals(setOf("theme", "fontSize", "lineSpacing"), data.keys)
        assertEquals("SYSTEM", data["theme"])
        assertEquals(18, data["fontSize"])
        assertEquals(1.5, data["lineSpacing"] as Double, 0.001)
    }
}
