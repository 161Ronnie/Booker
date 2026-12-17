package com.booker.data.repository

import android.net.Uri
import android.util.Base64
import com.booker.data.local.image.ProfileImageProcessor
import com.booker.data.remote.firestore.UserProfileFields
import com.booker.data.remote.firestore.mapToProfileError
import com.booker.data.remote.firestore.newProfileData
import com.booker.data.remote.firestore.parseUserProfile
import com.booker.domain.model.AuthUser
import com.booker.domain.model.ProfileException
import com.booker.domain.model.UserProfile
import com.booker.domain.repository.UserProfileRepository
import com.booker.domain.validation.AuthValidator
import com.google.android.gms.tasks.Task
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

@Singleton
class UserProfileRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val imageProcessor: ProfileImageProcessor,
) : UserProfileRepository {

    private fun userDocument(userId: String): DocumentReference =
        firestore.collection(UserProfileFields.COLLECTION).document(userId)

    override fun observeProfile(userId: String): Flow<UserProfile?> = callbackFlow<UserProfile?> {
        val registration = userDocument(userId).addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            // ESTIMATE shows a pending server timestamp as "now" instead of null.
            val data = snapshot?.getData(DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            trySend(if (snapshot != null && snapshot.exists() && data != null) parseUserProfile(userId, data) else null)
        }
        awaitClose { registration.remove() }
    }

    override suspend fun ensureProfile(user: AuthUser): Result<Unit> = profileCall {
        val document = userDocument(user.uid)
        val snapshot = document.get().await()

        if (!snapshot.exists()) {
            document.set(newProfileData(user)).await()
        } else {
            // Registration saves the display name a moment after the account is created, so a
            // profile created in that gap can have an empty name. Fill it in, but never replace one.
            val storedName = snapshot.getString(UserProfileFields.FULL_NAME).orEmpty()
            val accountName = user.displayName.orEmpty().trim()
            if (storedName.isBlank() && accountName.isNotBlank()) {
                document.update(
                    mapOf(
                        UserProfileFields.FULL_NAME to accountName.take(AuthValidator.MAX_NAME_LENGTH),
                        UserProfileFields.UPDATED_AT to FieldValue.serverTimestamp(),
                    ),
                ).await()
            }
        }
        Unit
    }

    override suspend fun updateFullName(userId: String, fullName: String): Result<Unit> = profileCall {
        val changes = mapOf(
            UserProfileFields.FULL_NAME to fullName.trim().take(AuthValidator.MAX_NAME_LENGTH),
            UserProfileFields.UPDATED_AT to FieldValue.serverTimestamp(),
        )
        awaitWriteOrQueue(userDocument(userId).update(changes))
        Unit
    }

    override suspend fun updateProfileImage(userId: String, imageUri: Uri): Result<Unit> = profileCall {
        val jpegBytes = imageProcessor.toJpeg(imageUri)
        val encoded = Base64.encodeToString(jpegBytes, Base64.NO_WRAP)

        awaitWriteOrQueue(
            userDocument(userId).update(
                mapOf(
                    UserProfileFields.AVATAR_BASE64 to encoded,
                    UserProfileFields.UPDATED_AT to FieldValue.serverTimestamp(),
                ),
            ),
        )
        Unit
    }

    /**
     * Firestore completes a write only once the server confirms it, which never happens while the
     * device is offline. After [WRITE_TIMEOUT_MS] the write is treated as accepted: it stays in the
     * local queue and is sent when the connection returns.
     */
    private suspend fun awaitWriteOrQueue(task: Task<Void>) {
        try {
            withTimeout(WRITE_TIMEOUT_MS) { task.await() }
        } catch (e: TimeoutCancellationException) {
            // Queued locally; nothing more to do.
        }
    }

    /** Runs [block] and converts any failure into a [ProfileException], but never swallows cancellation. */
    private suspend fun <T> profileCall(block: suspend () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(ProfileException(mapToProfileError(e), e))
    }

    private companion object {
        const val WRITE_TIMEOUT_MS = 8_000L
    }
}
