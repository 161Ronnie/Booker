package com.booker.data.local.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.booker.domain.model.ReadingPreferences
import com.booker.domain.model.ThemeMode
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

/** Thin wrapper around the Preferences DataStore. Reading preferences join it in Phase 6. */
@Singleton
class UserPreferencesDataSource @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) {
    // A corrupted or unreadable file must not crash the app: fall back to defaults.
    private val safeData: Flow<Preferences> = dataStore.data.catch { error ->
        if (error is IOException) emit(emptyPreferences()) else throw error
    }

    val themeMode: Flow<ThemeMode> = safeData
        .map { preferences -> ThemeMode.fromName(preferences[Keys.THEME_MODE]) }

    val onboardingCompleted: Flow<Boolean> = safeData
        .map { preferences -> preferences[Keys.ONBOARDING_COMPLETED] ?: false }

    val readingPreferences: Flow<ReadingPreferences> = safeData.map { preferences ->
        ReadingPreferences(
            theme = ThemeMode.fromName(preferences[Keys.READER_THEME]),
            fontSizeSp = (preferences[Keys.READER_FONT_SIZE] ?: ReadingPreferences.DEFAULT_FONT_SIZE_SP)
                .coerceIn(ReadingPreferences.MIN_FONT_SIZE_SP, ReadingPreferences.MAX_FONT_SIZE_SP),
            lineSpacing = (preferences[Keys.READER_LINE_SPACING] ?: ReadingPreferences.DEFAULT_LINE_SPACING)
                .coerceIn(ReadingPreferences.MIN_LINE_SPACING, ReadingPreferences.MAX_LINE_SPACING),
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { preferences -> preferences[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.edit { preferences -> preferences[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setReadingPreferences(value: ReadingPreferences) {
        dataStore.edit { preferences ->
            preferences[Keys.READER_THEME] = value.theme.name
            preferences[Keys.READER_FONT_SIZE] = value.fontSizeSp
            preferences[Keys.READER_LINE_SPACING] = value.lineSpacing
        }
    }

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val READER_THEME = stringPreferencesKey("reader_theme")
        val READER_FONT_SIZE = intPreferencesKey("reader_font_size")
        val READER_LINE_SPACING = floatPreferencesKey("reader_line_spacing")
    }
}
