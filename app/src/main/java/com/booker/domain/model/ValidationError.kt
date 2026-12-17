package com.booker.domain.model

/** Problems found in form input before anything is sent to the server. */
enum class ValidationError {
    NAME_EMPTY,
    NAME_TOO_LONG,
    EMAIL_EMPTY,
    EMAIL_INVALID,
    PASSWORD_EMPTY,
    PASSWORD_TOO_SHORT,
    PASSWORD_NEEDS_LETTER_AND_DIGIT,
    CONFIRM_MISMATCH,
}
