package com.booker.domain.usecase

import com.booker.domain.model.ThemeMode
import com.booker.domain.repository.PreferencesRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveThemeModeUseCase @Inject constructor(
    private val repository: PreferencesRepository,
) {
    operator fun invoke(): Flow<ThemeMode> = repository.observeThemeMode()
}
