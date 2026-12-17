package com.booker.domain.usecase

import com.booker.domain.model.UserProfile
import com.booker.domain.repository.UserProfileRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveUserProfileUseCase @Inject constructor(
    private val repository: UserProfileRepository,
) {
    operator fun invoke(userId: String): Flow<UserProfile?> = repository.observeProfile(userId)
}
