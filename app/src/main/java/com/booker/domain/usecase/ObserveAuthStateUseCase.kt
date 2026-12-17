package com.booker.domain.usecase

import com.booker.domain.model.AuthState
import com.booker.domain.repository.AuthRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ObserveAuthStateUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    operator fun invoke(): Flow<AuthState> = repository.observeAuthState().map { user ->
        if (user == null) AuthState.Unauthenticated else AuthState.Authenticated(user)
    }
}
