package com.booker.domain.usecase

import com.booker.domain.model.AuthUser
import com.booker.domain.repository.UserProfileRepository
import javax.inject.Inject

class EnsureUserProfileUseCase @Inject constructor(
    private val repository: UserProfileRepository,
) {
    suspend operator fun invoke(user: AuthUser): Result<Unit> = repository.ensureProfile(user)
}
