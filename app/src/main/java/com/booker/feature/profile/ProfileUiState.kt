package com.booker.feature.profile

import com.booker.domain.model.AuthUser
import com.booker.domain.model.ProfileError
import com.booker.domain.model.UserProfile

/** One-time messages shown in a snackbar. */
sealed interface ProfileMessage {
    data object PhotoUpdated : ProfileMessage
    data object NameUpdated : ProfileMessage
    data class Failure(val error: ProfileError) : ProfileMessage
}

data class ProfileUiState(
    val user: AuthUser? = null,
    val profile: UserProfile? = null,
    /** True when reading users/{uid} failed, usually because the rules aren't published yet. */
    val profileLoadFailed: Boolean = false,
    val isUpdating: Boolean = false,
    val message: ProfileMessage? = null,
)
