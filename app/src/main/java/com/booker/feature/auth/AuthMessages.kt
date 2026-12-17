package com.booker.feature.auth

import androidx.annotation.StringRes
import com.booker.R
import com.booker.domain.model.AuthError
import com.booker.domain.model.ValidationError

@StringRes
fun ValidationError.messageRes(): Int = when (this) {
    ValidationError.NAME_EMPTY -> R.string.error_name_empty
    ValidationError.NAME_TOO_LONG -> R.string.error_name_too_long
    ValidationError.EMAIL_EMPTY -> R.string.error_email_empty
    ValidationError.EMAIL_INVALID -> R.string.error_email_invalid
    ValidationError.PASSWORD_EMPTY -> R.string.error_password_empty
    ValidationError.PASSWORD_TOO_SHORT -> R.string.error_password_too_short
    ValidationError.PASSWORD_NEEDS_LETTER_AND_DIGIT -> R.string.error_password_needs_letter_digit
    ValidationError.CONFIRM_MISMATCH -> R.string.error_confirm_mismatch
}

@StringRes
fun AuthError.messageRes(): Int = when (this) {
    AuthError.INVALID_CREDENTIALS -> R.string.auth_error_invalid_credentials
    AuthError.USER_NOT_FOUND -> R.string.auth_error_user_not_found
    AuthError.USER_DISABLED -> R.string.auth_error_user_disabled
    AuthError.EMAIL_ALREADY_IN_USE -> R.string.auth_error_email_in_use
    AuthError.WEAK_PASSWORD -> R.string.auth_error_weak_password
    AuthError.INVALID_EMAIL -> R.string.auth_error_invalid_email
    AuthError.NETWORK -> R.string.auth_error_network
    AuthError.TOO_MANY_REQUESTS -> R.string.auth_error_too_many_requests
    AuthError.GOOGLE_NO_ACCOUNT -> R.string.auth_error_google_no_account
    AuthError.GOOGLE_NOT_CONFIGURED -> R.string.auth_error_google_not_configured
    // A cancelled Google sign-in is not shown as an error; the fallback covers it defensively.
    AuthError.GOOGLE_CANCELLED,
    AuthError.GOOGLE_FAILED -> R.string.auth_error_google_failed
    AuthError.UNKNOWN -> R.string.auth_error_unknown
}
