package com.booker.data.remote.firestore

import com.booker.data.local.image.InvalidImageException
import com.booker.domain.model.ProfileError
import com.booker.domain.model.ProfileException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.firestore.FirebaseFirestoreException
import java.io.IOException

/** Translates Firestore and image-processing exceptions into the app's own [ProfileError]. */
fun mapToProfileError(throwable: Throwable): ProfileError = when (throwable) {
    is ProfileException -> throwable.error
    is InvalidImageException -> ProfileError.INVALID_IMAGE

    is FirebaseFirestoreException -> when (throwable.code) {
        FirebaseFirestoreException.Code.UNAVAILABLE,
        FirebaseFirestoreException.Code.DEADLINE_EXCEEDED -> ProfileError.NETWORK
        FirebaseFirestoreException.Code.PERMISSION_DENIED,
        FirebaseFirestoreException.Code.UNAUTHENTICATED -> ProfileError.PERMISSION_DENIED
        else -> ProfileError.UNKNOWN
    }

    is FirebaseNetworkException -> ProfileError.NETWORK
    is IOException -> ProfileError.NETWORK
    else -> ProfileError.UNKNOWN
}
