package com.booker.domain.model

/** Reasons an authentication action can fail. The UI maps each one to a message. */
enum class AuthError {
    INVALID_CREDENTIALS,
    USER_NOT_FOUND,
    USER_DISABLED,
    EMAIL_ALREADY_IN_USE,
    WEAK_PASSWORD,
    INVALID_EMAIL,
    NETWORK,
    TOO_MANY_REQUESTS,
    GOOGLE_CANCELLED,
    GOOGLE_NO_ACCOUNT,
    GOOGLE_FAILED,
    GOOGLE_NOT_CONFIGURED,
    UNKNOWN,
}

class AuthException(
    val error: AuthError,
    cause: Throwable? = null,
) : Exception(error.name, cause)

fun Throwable.toAuthError(): AuthError = (this as? AuthException)?.error ?: AuthError.UNKNOWN
