package com.booker.data.remote.auth

import com.booker.domain.model.AuthError
import com.booker.domain.model.AuthException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Test

class AuthErrorMapperTest {

    @Test
    fun network_failures_mapToNetwork() {
        assertEquals(AuthError.NETWORK, mapToAuthError(FirebaseNetworkException("offline")))
        assertEquals(AuthError.NETWORK, mapToAuthError(IOException("offline")))
    }

    @Test
    fun wrongPassword_mapsToInvalidCredentials() {
        val error = FirebaseAuthInvalidCredentialsException("ERROR_WRONG_PASSWORD", "wrong")
        assertEquals(AuthError.INVALID_CREDENTIALS, mapToAuthError(error))
    }

    @Test
    fun invalidEmailCode_mapsToInvalidEmail() {
        val error = FirebaseAuthInvalidCredentialsException("ERROR_INVALID_EMAIL", "bad email")
        assertEquals(AuthError.INVALID_EMAIL, mapToAuthError(error))
    }

    @Test
    fun existingEmail_mapsToEmailAlreadyInUse() {
        val error = FirebaseAuthUserCollisionException("ERROR_EMAIL_ALREADY_IN_USE", "taken")
        assertEquals(AuthError.EMAIL_ALREADY_IN_USE, mapToAuthError(error))
    }

    @Test
    fun unknownUser_andDisabledUser_areDistinguished() {
        assertEquals(
            AuthError.USER_NOT_FOUND,
            mapToAuthError(FirebaseAuthInvalidUserException("ERROR_USER_NOT_FOUND", "none")),
        )
        assertEquals(
            AuthError.USER_DISABLED,
            mapToAuthError(FirebaseAuthInvalidUserException("ERROR_USER_DISABLED", "disabled")),
        )
    }

    @Test
    fun tooManyRequests_isMapped() {
        assertEquals(AuthError.TOO_MANY_REQUESTS, mapToAuthError(FirebaseTooManyRequestsException("slow down")))
    }

    @Test
    fun authException_keepsItsOwnError() {
        assertEquals(AuthError.WEAK_PASSWORD, mapToAuthError(AuthException(AuthError.WEAK_PASSWORD)))
    }

    @Test
    fun anythingElse_mapsToUnknown() {
        assertEquals(AuthError.UNKNOWN, mapToAuthError(IllegalStateException("boom")))
    }
}
