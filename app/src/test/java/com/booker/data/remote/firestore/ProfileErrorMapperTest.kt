package com.booker.data.remote.firestore

import com.booker.data.local.image.InvalidImageException
import com.booker.domain.model.ProfileError
import com.booker.domain.model.ProfileException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.firestore.FirebaseFirestoreException
import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Test

class ProfileErrorMapperTest {

    @Test
    fun firestoreUnavailable_mapsToNetwork() {
        val error = FirebaseFirestoreException("offline", FirebaseFirestoreException.Code.UNAVAILABLE)
        assertEquals(ProfileError.NETWORK, mapToProfileError(error))
    }

    @Test
    fun firestorePermissionDenied_mapsToPermissionDenied() {
        val error = FirebaseFirestoreException("denied", FirebaseFirestoreException.Code.PERMISSION_DENIED)
        assertEquals(ProfileError.PERMISSION_DENIED, mapToProfileError(error))
    }

    @Test
    fun otherFirestoreCodes_mapToUnknown() {
        val error = FirebaseFirestoreException("missing", FirebaseFirestoreException.Code.NOT_FOUND)
        assertEquals(ProfileError.UNKNOWN, mapToProfileError(error))
    }

    @Test
    fun invalidImage_mapsToInvalidImage() {
        assertEquals(ProfileError.INVALID_IMAGE, mapToProfileError(InvalidImageException("bad file")))
    }

    @Test
    fun networkFailures_mapToNetwork() {
        assertEquals(ProfileError.NETWORK, mapToProfileError(FirebaseNetworkException("offline")))
        assertEquals(ProfileError.NETWORK, mapToProfileError(IOException("offline")))
    }

    @Test
    fun profileException_keepsItsOwnError() {
        val error = ProfileException(ProfileError.PERMISSION_DENIED)
        assertEquals(ProfileError.PERMISSION_DENIED, mapToProfileError(error))
    }

    @Test
    fun anythingElse_mapsToUnknown() {
        assertEquals(ProfileError.UNKNOWN, mapToProfileError(IllegalStateException("boom")))
    }
}
