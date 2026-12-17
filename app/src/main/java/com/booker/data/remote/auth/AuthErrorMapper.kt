package com.booker.data.remote.auth

import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.booker.domain.model.AuthError
import com.booker.domain.model.AuthException
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import java.io.IOException

/** Translates Firebase and Credential Manager exceptions into the app's own [AuthError]. */
fun mapToAuthError(throwable: Throwable): AuthError = when (throwable) {
    is AuthException -> throwable.error

    is FirebaseNetworkException -> AuthError.NETWORK
    is FirebaseTooManyRequestsException -> AuthError.TOO_MANY_REQUESTS

    // The more specific FirebaseAuthException subclasses must come before the general one.
    is FirebaseAuthWeakPasswordException -> AuthError.WEAK_PASSWORD
    is FirebaseAuthUserCollisionException -> AuthError.EMAIL_ALREADY_IN_USE
    is FirebaseAuthInvalidUserException ->
        if (throwable.errorCode == "ERROR_USER_DISABLED") AuthError.USER_DISABLED else AuthError.USER_NOT_FOUND
    is FirebaseAuthInvalidCredentialsException ->
        if (throwable.errorCode == "ERROR_INVALID_EMAIL") AuthError.INVALID_EMAIL else AuthError.INVALID_CREDENTIALS
    is FirebaseAuthException -> when (throwable.errorCode) {
        "ERROR_INVALID_EMAIL" -> AuthError.INVALID_EMAIL
        "ERROR_USER_DISABLED" -> AuthError.USER_DISABLED
        "ERROR_TOO_MANY_REQUESTS" -> AuthError.TOO_MANY_REQUESTS
        "ERROR_NETWORK_REQUEST_FAILED" -> AuthError.NETWORK
        "ERROR_INVALID_CREDENTIAL", "ERROR_WRONG_PASSWORD" -> AuthError.INVALID_CREDENTIALS
        else -> AuthError.UNKNOWN
    }

    is GoogleSignInNotConfiguredException -> AuthError.GOOGLE_NOT_CONFIGURED
    is GetCredentialCancellationException -> AuthError.GOOGLE_CANCELLED
    is NoCredentialException -> AuthError.GOOGLE_NO_ACCOUNT
    is GetCredentialException -> AuthError.GOOGLE_FAILED
    is GoogleIdTokenParsingException -> AuthError.GOOGLE_FAILED

    is IOException -> AuthError.NETWORK
    else -> AuthError.UNKNOWN
}
