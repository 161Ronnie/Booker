package com.booker.data.repository

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.booker.data.local.datastore.UserPreferencesDataSource
import com.booker.domain.model.ReadingPreferences
import com.booker.domain.model.ThemeMode
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class PreferencesRepositoryImplTest {

    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private fun TestScope.createRepository(): PreferencesRepositoryImpl {
        val dataStore = PreferenceDataStoreFactory.create(
            scope = backgroundScope,
            produceFile = { File(temporaryFolder.root, "test.preferences_pb") },
        )
        return PreferencesRepositoryImpl(UserPreferencesDataSource(dataStore))
    }

    @Test
    fun themeMode_defaultsToSystem() = runTest {
        val repository = createRepository()

        assertEquals(ThemeMode.SYSTEM, repository.observeThemeMode().first())
    }

    @Test
    fun themeMode_persistsSelectedValue() = runTest {
        val repository = createRepository()

        repository.setThemeMode(ThemeMode.SEPIA)

        assertEquals(ThemeMode.SEPIA, repository.observeThemeMode().first())
    }

    @Test
    fun themeMode_latestSelectionWins() = runTest {
        val repository = createRepository()

        repository.setThemeMode(ThemeMode.DARK)
        repository.setThemeMode(ThemeMode.LIGHT)

        assertEquals(ThemeMode.LIGHT, repository.observeThemeMode().first())
    }

    @Test
    fun onboardingCompleted_defaultsToFalse() = runTest {
        val repository = createRepository()

        assertFalse(repository.observeOnboardingCompleted().first())
    }

    @Test
    fun onboardingCompleted_persistsTrue() = runTest {
        val repository = createRepository()

        repository.setOnboardingCompleted(true)

        assertTrue(repository.observeOnboardingCompleted().first())
    }

    @Test
    fun readingPreferences_defaultToTheStandardValues() = runTest {
        val repository = createRepository()

        assertEquals(ReadingPreferences(), repository.observeReadingPreferences().first())
    }

    @Test
    fun readingPreferences_persistAllFields() = runTest {
        val repository = createRepository()
        val chosen = ReadingPreferences(theme = ThemeMode.SEPIA, fontSizeSp = 24, lineSpacing = 1.8f)

        repository.setReadingPreferences(chosen)

        assertEquals(chosen, repository.observeReadingPreferences().first())
    }
}
