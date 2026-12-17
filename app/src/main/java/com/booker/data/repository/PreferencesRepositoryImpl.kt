package com.booker.data.repository

import com.booker.data.local.datastore.UserPreferencesDataSource
import com.booker.domain.model.ReadingPreferences
import com.booker.domain.model.ThemeMode
import com.booker.domain.repository.PreferencesRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow

@Singleton
class PreferencesRepositoryImpl @Inject constructor(
    private val dataSource: UserPreferencesDataSource,
) : PreferencesRepository {

    override fun observeThemeMode(): Flow<ThemeMode> = dataSource.themeMode

    override suspend fun setThemeMode(mode: ThemeMode) = dataSource.setThemeMode(mode)

    override fun observeOnboardingCompleted(): Flow<Boolean> = dataSource.onboardingCompleted

    override suspend fun setOnboardingCompleted(completed: Boolean) =
        dataSource.setOnboardingCompleted(completed)

    override fun observeReadingPreferences(): Flow<ReadingPreferences> = dataSource.readingPreferences

    override suspend fun setReadingPreferences(preferences: ReadingPreferences) =
        dataSource.setReadingPreferences(preferences)
}
