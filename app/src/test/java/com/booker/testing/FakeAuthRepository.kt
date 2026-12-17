package com.booker.testing

import android.content.Context
import com.booker.domain.model.AuthUser
import com.booker.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/** In-memory stand-in for the real repository, so ViewModels can be tested without Firebase. */
class FakeAuthRepository : AuthRepository {

    var signInResult: Result<AuthUser> = Result.success(TEST_USER)
    var registerResult: Result<AuthUser> = Result.success(TEST_USER)
    var signInCalls = 0
        private set

    override fun observeAuthState(): Flow<AuthUser?> = flowOf(null)

    override suspend fun signIn(email: String, password: String): Result<AuthUser> {
        signInCalls++
        return signInResult
    }

    override suspend fun register(fullName: String, email: String, password: String): Result<AuthUser> =
        registerResult

    override suspend fun signInWithGoogle(activityContext: Context): Result<AuthUser> =
        Result.success(TEST_USER)

    override suspend fun sendPasswordReset(email: String): Result<Unit> = Result.success(Unit)

    override suspend fun signOut() = Unit

    companion object {
        val TEST_USER = AuthUser(
            uid = "uid-1",
            displayName = "Test Reader",
            email = "reader@example.com",
            photoUrl = null,
        )
    }
}
