package com.booker.domain.repository

import android.content.Context
import com.booker.domain.model.AuthUser
import kotlinx.coroutines.flow.Flow

interface AuthRepository {

    /** Emits the signed-in user, or null when signed out. Emits once immediately on collection. */
    fun observeAuthState(): Flow<AuthUser?>

    suspend fun signIn(email: String, password: String): Result<AuthUser>

    suspend fun register(fullName: String, email: String, password: String): Result<AuthUser>

    /** [activityContext] must be an Activity: Google's account picker is shown on top of it. */
    suspend fun signInWithGoogle(activityContext: Context): Result<AuthUser>

    suspend fun sendPasswordReset(email: String): Result<Unit>

    suspend fun signOut()
}
