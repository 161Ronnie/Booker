package com.booker.domain.model

/** The signed-in account, independent of any Firebase type. */
data class AuthUser(
    val uid: String,
    val displayName: String?,
    val email: String?,
    val photoUrl: String?,
)
