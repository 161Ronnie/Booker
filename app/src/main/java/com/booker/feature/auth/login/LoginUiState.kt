package com.booker.feature.auth.login

import com.booker.domain.model.AuthError
import com.booker.domain.model.ValidationError

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val emailError: ValidationError? = null,
    val passwordError: ValidationError? = null,
    val isLoading: Boolean = false,
    val authError: AuthError? = null,
)
