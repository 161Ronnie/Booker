package com.booker.domain.usecase

import android.net.Uri
import com.booker.domain.repository.UserProfileRepository
import javax.inject.Inject

class UpdateProfileImageUseCase @Inject constructor(
    private val repository: UserProfileRepository,
) {
    suspend operator fun invoke(userId: String, imageUri: Uri): Result<Unit> =
        repository.updateProfileImage(userId, imageUri)
}
