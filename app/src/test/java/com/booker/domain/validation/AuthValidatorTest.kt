package com.booker.domain.validation

import com.booker.domain.model.ValidationError
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AuthValidatorTest {

    @Test
    fun email_empty_isRejected() {
        assertEquals(ValidationError.EMAIL_EMPTY, AuthValidator.validateEmail(""))
        assertEquals(ValidationError.EMAIL_EMPTY, AuthValidator.validateEmail("   "))
    }

    @Test
    fun email_withoutDomain_isRejected() {
        assertEquals(ValidationError.EMAIL_INVALID, AuthValidator.validateEmail("reader"))
        assertEquals(ValidationError.EMAIL_INVALID, AuthValidator.validateEmail("reader@"))
        assertEquals(ValidationError.EMAIL_INVALID, AuthValidator.validateEmail("reader@example"))
        assertEquals(ValidationError.EMAIL_INVALID, AuthValidator.validateEmail("@example.com"))
    }

    @Test
    fun email_valid_isAccepted_evenWithSurroundingSpaces() {
        assertNull(AuthValidator.validateEmail("reader@example.com"))
        assertNull(AuthValidator.validateEmail("  first.last+books@mail.example.org "))
    }

    @Test
    fun name_blank_isRejected() {
        assertEquals(ValidationError.NAME_EMPTY, AuthValidator.validateName("  "))
        assertNull(AuthValidator.validateName("Ada Lovelace"))
    }

    @Test
    fun name_tooLong_isRejected() {
        assertEquals(ValidationError.NAME_TOO_LONG, AuthValidator.validateName("A".repeat(101)))
        assertNull(AuthValidator.validateName("A".repeat(100)))
    }

    @Test
    fun loginPassword_onlyRequiresAValue() {
        assertEquals(ValidationError.PASSWORD_EMPTY, AuthValidator.validateLoginPassword(""))
        assertNull(AuthValidator.validateLoginPassword("a"))
    }

    @Test
    fun newPassword_rules() {
        assertEquals(ValidationError.PASSWORD_EMPTY, AuthValidator.validateNewPassword(""))
        assertEquals(ValidationError.PASSWORD_TOO_SHORT, AuthValidator.validateNewPassword("abc123"))
        assertEquals(
            ValidationError.PASSWORD_NEEDS_LETTER_AND_DIGIT,
            AuthValidator.validateNewPassword("onlyletters"),
        )
        assertEquals(
            ValidationError.PASSWORD_NEEDS_LETTER_AND_DIGIT,
            AuthValidator.validateNewPassword("12345678"),
        )
        assertNull(AuthValidator.validateNewPassword("books2read"))
    }

    @Test
    fun confirmPassword_mustMatch() {
        assertEquals(
            ValidationError.CONFIRM_MISMATCH,
            AuthValidator.validateConfirmPassword("books2read", "books2reed"),
        )
        assertNull(AuthValidator.validateConfirmPassword("books2read", "books2read"))
    }
}
