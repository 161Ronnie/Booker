package com.booker.data.repository

import android.content.Context
import com.booker.data.remote.auth.GoogleSignInHelper
import com.booker.data.remote.auth.mapToAuthError
import com.booker.domain.model.AuthError
import com.booker.domain.model.AuthException
import com.booker.domain.model.AuthUser
import com.booker.domain.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val googleSignInHelper: GoogleSignInHelper,
) : AuthRepository {

    /** Bumped after the display name is saved, so observers pick up the new profile data. */
    private val profileVersion = MutableStateFlow(0)

    override fun observeAuthState(): Flow<AuthUser?> {
        // Firebase calls the listener as soon as it is added, then on every sign-in / sign-out.
        val authChanges = callbackFlow<Unit> {
            val listener = FirebaseAuth.AuthStateListener { trySend(Unit) }
            firebaseAuth.addAuthStateListener(listener)
            awaitClose { firebaseAuth.removeAuthStateListener(listener) }
        }
        return combine(authChanges, profileVersion) { _, _ ->
            firebaseAuth.currentUser?.toAuthUser()
        }.distinctUntilChanged()
    }

    override suspend fun signIn(email: String, password: String): Result<AuthUser> = authCall {
        val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
        val user = result.user ?: throw AuthException(AuthError.UNKNOWN)
        user.toAuthUser()
    }

    override suspend fun register(
        fullName: String,
        email: String,
        password: String,
    ): Result<AuthUser> = authCall {
        val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
        val user = result.user ?: throw AuthException(AuthError.UNKNOWN)

        // The account already exists at this point and the UI may navigate away at once, so this
        // step must finish even if the calling screen is closed.
        withContext(NonCancellable) {
            try {
                val update = UserProfileChangeRequest.Builder().setDisplayName(fullName).build()
                user.updateProfile(update).await()
            } catch (ignored: Exception) {
                // The account is created; the name is also stored in the Firestore profile in Phase 3.
            }
            profileVersion.update { it + 1 }
        }
        (firebaseAuth.currentUser ?: user).toAuthUser()
    }

    override suspend fun signInWithGoogle(activityContext: Context): Result<AuthUser> = authCall {
        val idToken = googleSignInHelper.getIdToken(activityContext)
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        val result = firebaseAuth.signInWithCredential(credential).await()
        val user = result.user ?: throw AuthException(AuthError.UNKNOWN)
        user.toAuthUser()
    }

    override suspend fun sendPasswordReset(email: String): Result<Unit> = authCall {
        firebaseAuth.sendPasswordResetEmail(email).await()
        Unit
    }

    override suspend fun signOut() {
        googleSignInHelper.clearCredentialState()
        firebaseAuth.signOut()
    }

    /** Runs [block] and converts any failure into an [AuthException], but never swallows cancellation. */
    private suspend fun <T> authCall(block: suspend () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(AuthException(mapToAuthError(e), e))
    }

    private fun FirebaseUser.toAuthUser() = AuthUser(
        uid = uid,
        displayName = displayName,
        email = email,
        photoUrl = photoUrl?.toString(),
    )
}
