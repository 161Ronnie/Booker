package com.booker.domain.usecase

import android.content.Context
import com.booker.domain.model.AuthUser
import com.booker.domain.repository.AuthRepository
import javax.inject.Inject

class SignInWithGoogleUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(activityContext: Context): Result<AuthUser> =
        repository.signInWithGoogle(activityContext)
}
