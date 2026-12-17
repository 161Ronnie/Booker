package com.booker.domain.validation

import com.booker.domain.model.ValidationError

/** Pure validation rules for the authentication forms. Returns null when the input is valid. */
object AuthValidator {

    const val MIN_PASSWORD_LENGTH = 8

    /** Matches the limit enforced by the Firestore security rules. */
    const val MAX_NAME_LENGTH = 100

    private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}$")

    fun validateName(name: String): ValidationError? = when {
        name.isBlank() -> ValidationError.NAME_EMPTY
        name.trim().length > MAX_NAME_LENGTH -> ValidationError.NAME_TOO_LONG
        else -> null
    }

    fun validateEmail(email: String): ValidationError? {
        val trimmed = email.trim()
        return when {
            trimmed.isEmpty() -> ValidationError.EMAIL_EMPTY
            !EMAIL_REGEX.matches(trimmed) -> ValidationError.EMAIL_INVALID
            else -> null
        }
    }

    /** At login we only require a value; the strength rules apply when creating a password. */
    fun validateLoginPassword(password: String): ValidationError? =
        if (password.isEmpty()) ValidationError.PASSWORD_EMPTY else null

    fun validateNewPassword(password: String): ValidationError? = when {
        password.isEmpty() -> ValidationError.PASSWORD_EMPTY
        password.length < MIN_PASSWORD_LENGTH -> ValidationError.PASSWORD_TOO_SHORT
        !(password.any { it.isLetter() } && password.any { it.isDigit() }) ->
            ValidationError.PASSWORD_NEEDS_LETTER_AND_DIGIT
        else -> null
    }

    fun validateConfirmPassword(password: String, confirmation: String): ValidationError? =
        if (password != confirmation) ValidationError.CONFIRM_MISMATCH else null
}
