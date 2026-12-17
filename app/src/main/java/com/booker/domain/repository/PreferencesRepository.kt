package com.booker.domain.repository

import com.booker.domain.model.ReadingPreferences
import com.booker.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow

interface PreferencesRepository {
    fun observeThemeMode(): Flow<ThemeMode>
    suspend fun setThemeMode(mode: ThemeMode)

    fun observeOnboardingCompleted(): Flow<Boolean>
    suspend fun setOnboardingCompleted(completed: Boolean)

    /** Theme, font size and line spacing used by the readers. */
    fun observeReadingPreferences(): Flow<ReadingPreferences>
    suspend fun setReadingPreferences(preferences: ReadingPreferences)
}
