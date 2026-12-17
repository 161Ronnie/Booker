package com.booker.domain.usecase

import com.booker.domain.repository.PreferencesRepository
import javax.inject.Inject

class SetOnboardingCompletedUseCase @Inject constructor(
    private val repository: PreferencesRepository,
) {
    suspend operator fun invoke(completed: Boolean = true) =
        repository.setOnboardingCompleted(completed)
}
