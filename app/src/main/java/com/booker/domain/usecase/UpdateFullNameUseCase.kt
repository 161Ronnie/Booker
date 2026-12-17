package com.booker.domain.usecase

import com.booker.domain.repository.UserProfileRepository
import javax.inject.Inject

class UpdateFullNameUseCase @Inject constructor(
    private val repository: UserProfileRepository,
) {
    suspend operator fun invoke(userId: String, fullName: String): Result<Unit> =
        repository.updateFullName(userId, fullName.trim())
}
