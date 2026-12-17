package com.booker.domain.usecase

import com.booker.domain.model.ReadingPreferences
import com.booker.domain.repository.PreferencesRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveReadingPreferencesUseCase @Inject constructor(private val repository: PreferencesRepository) {
    operator fun invoke(): Flow<ReadingPreferences> = repository.observeReadingPreferences()
}

class UpdateReadingPreferencesUseCase @Inject constructor(private val repository: PreferencesRepository) {
    suspend operator fun invoke(preferences: ReadingPreferences) = repository.setReadingPreferences(preferences)
}
