package com.booker.feature.profile

import androidx.annotation.StringRes
import com.booker.R
import com.booker.domain.model.ProfileError

@StringRes
fun ProfileError.toMessageRes(): Int = when (this) {
    ProfileError.NETWORK -> R.string.profile_error_network
    ProfileError.PERMISSION_DENIED -> R.string.profile_error_permission
    ProfileError.INVALID_IMAGE -> R.string.profile_error_invalid_image
    ProfileError.UNKNOWN -> R.string.profile_error_unknown
}

@StringRes
fun ProfileMessage.toMessageRes(): Int = when (this) {
    ProfileMessage.PhotoUpdated -> R.string.message_photo_updated
    ProfileMessage.NameUpdated -> R.string.message_name_updated
    is ProfileMessage.Failure -> error.toMessageRes()
}
