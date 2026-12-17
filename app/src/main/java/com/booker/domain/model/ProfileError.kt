package com.booker.domain.model

/** Reasons a profile action can fail. The UI maps each one to a message. */
enum class ProfileError {
    NETWORK,
    PERMISSION_DENIED,
    INVALID_IMAGE,
    UNKNOWN,
}

class ProfileException(
    val error: ProfileError,
    cause: Throwable? = null,
) : Exception(error.name, cause)

fun Throwable.toProfileError(): ProfileError = (this as? ProfileException)?.error ?: ProfileError.UNKNOWN
