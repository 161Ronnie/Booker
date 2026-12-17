package com.booker.feature.profile

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.booker.domain.model.AuthState
import com.booker.domain.model.AuthUser
import com.booker.domain.model.UserProfile
import com.booker.domain.model.ValidationError
import com.booker.domain.model.toProfileError
import com.booker.domain.usecase.ObserveAuthStateUseCase
import com.booker.domain.usecase.ObserveUserProfileUseCase
import com.booker.domain.usecase.SignOutUseCase
import com.booker.domain.usecase.UpdateFullNameUseCase
import com.booker.domain.usecase.UpdateProfileImageUseCase
import com.booker.domain.validation.AuthValidator
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Profile tab: shows and edits the Firestore profile. */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ProfileViewModel @Inject constructor(
    observeAuthState: ObserveAuthStateUseCase,
    observeUserProfile: ObserveUserProfileUseCase,
    private val updateFullName: UpdateFullNameUseCase,
    private val updateProfileImage: UpdateProfileImageUseCase,
    private val signOut: SignOutUseCase,
) : ViewModel() {

    private data class LocalState(
        val profileLoadFailed: Boolean = false,
        val isUpdating: Boolean = false,
        val message: ProfileMessage? = null,
    )

    private val local = MutableStateFlow(LocalState())

    private val user: StateFlow<AuthUser?> = observeAuthState()
        .map { state -> (state as? AuthState.Authenticated)?.user }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val profile: Flow<UserProfile?> = user
        .map { it?.uid }
        .distinctUntilChanged()
        .flatMapLatest { uid ->
            if (uid == null) {
                flowOf(null)
            } else {
                observeUserProfile(uid)
                    .onStart { local.update { it.copy(profileLoadFailed = false) } }
                    .catch {
                        local.update { it.copy(profileLoadFailed = true) }
                        emit(null)
                    }
            }
        }

    val uiState: StateFlow<ProfileUiState> = combine(user, profile, local) { user, profile, local ->
        ProfileUiState(
            user = user,
            profile = profile,
            profileLoadFailed = local.profileLoadFailed,
            isUpdating = local.isUpdating,
            message = local.message,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileUiState())

    fun onPhotoPicked(uri: Uri) {
        val userId = user.value?.uid ?: return
        if (local.value.isUpdating) return

        viewModelScope.launch {
            local.update { it.copy(isUpdating = true) }
            updateProfileImage(userId, uri)
                .onSuccess { local.update { s -> s.copy(isUpdating = false, message = ProfileMessage.PhotoUpdated) } }
                .onFailure { error ->
                    local.update { s ->
                        s.copy(isUpdating = false, message = ProfileMessage.Failure(error.toProfileError()))
                    }
                }
        }
    }

    /** Returns the validation problem to show in the dialog, or null when the change was accepted. */
    fun onSaveName(name: String): ValidationError? {
        val validationError = AuthValidator.validateName(name)
        if (validationError != null) return validationError

        val userId = user.value?.uid ?: return null
        viewModelScope.launch {
            local.update { it.copy(isUpdating = true) }
            updateFullName(userId, name)
                .onSuccess { local.update { s -> s.copy(isUpdating = false, message = ProfileMessage.NameUpdated) } }
                .onFailure { error ->
                    local.update { s ->
                        s.copy(isUpdating = false, message = ProfileMessage.Failure(error.toProfileError()))
                    }
                }
        }
        return null
    }

    fun onMessageShown() {
        local.update { it.copy(message = null) }
    }

    /** After sign-out the app-level navigation effect returns the user to the Login screen. */
    fun onLogoutClick() {
        viewModelScope.launch { signOut() }
    }
}
