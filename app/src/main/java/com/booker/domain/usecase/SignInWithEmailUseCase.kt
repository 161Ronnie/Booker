package com.booker.domain.usecase

import com.booker.domain.model.AuthUser
import com.booker.domain.repository.AuthRepository
import javax.inject.Inject

class SignInWithEmailUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(email: String, password: String): Result<AuthUser> =
        repository.signIn(email.trim(), password)
}
