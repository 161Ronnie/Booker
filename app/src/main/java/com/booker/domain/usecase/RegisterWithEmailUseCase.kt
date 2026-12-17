package com.booker.domain.usecase

import com.booker.domain.model.AuthUser
import com.booker.domain.repository.AuthRepository
import javax.inject.Inject

class RegisterWithEmailUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(fullName: String, email: String, password: String): Result<AuthUser> =
        repository.register(fullName.trim(), email.trim(), password)
}
