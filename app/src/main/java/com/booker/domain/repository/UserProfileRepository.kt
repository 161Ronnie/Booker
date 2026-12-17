package com.booker.domain.repository

import android.net.Uri
import com.booker.domain.model.AuthUser
import com.booker.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface UserProfileRepository {

    /** Emits the profile whenever it changes, or null if it doesn't exist yet. Fails if it can't be read. */
    fun observeProfile(userId: String): Flow<UserProfile?>

    /**
     * Creates the profile for [user] if it doesn't exist (first sign-in, or an account made before
     * profiles existed). Never overwrites an existing profile.
     */
    suspend fun ensureProfile(user: AuthUser): Result<Unit>

    suspend fun updateFullName(userId: String, fullName: String): Result<Unit>

    /** Shrinks the image to a small JPEG and saves it in the profile document (no file storage needed). */
    suspend fun updateProfileImage(userId: String, imageUri: Uri): Result<Unit>
}
