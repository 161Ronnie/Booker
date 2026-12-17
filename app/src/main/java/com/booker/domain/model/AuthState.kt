package com.booker.domain.model

sealed interface AuthState {
    /** Not known yet (app is starting). */
    data object Loading : AuthState
    data object Unauthenticated : AuthState
    data class Authenticated(val user: AuthUser) : AuthState
}
