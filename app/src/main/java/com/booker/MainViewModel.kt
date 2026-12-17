package com.booker

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.booker.domain.model.AuthState
import com.booker.domain.model.AuthUser
import com.booker.domain.model.ThemeMode
import com.booker.domain.usecase.EnsureUserProfileUseCase
import com.booker.domain.usecase.ObserveAuthStateUseCase
import com.booker.domain.usecase.ObserveThemeModeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Activity-level state: the app theme and the authentication state.
 * Both start eagerly so they are ready while the system splash screen is still showing.
 * It also makes sure every signed-in user has a Firestore profile.
 */
@HiltViewModel
class MainViewModel @Inject constructor(
    observeThemeMode: ObserveThemeModeUseCase,
    observeAuthState: ObserveAuthStateUseCase,
    private val ensureUserProfile: EnsureUserProfileUseCase,
) : ViewModel() {

    /** Null until the saved theme has been read; the system splash stays up until then. */
    val themeMode: StateFlow<ThemeMode?> = observeThemeMode().stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = null,
    )

    val authState: StateFlow<AuthState> = observeAuthState().stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = AuthState.Loading,
    )

    init {
        // Runs for registration, email login, Google login and for accounts that predate profiles.
        // collectLatest restarts when the user's data changes (for example, once the name is saved).
        viewModelScope.launch {
            authState
                .filterIsInstance<AuthState.Authenticated>()
                .map { it.user }
                .distinctUntilChanged()
                .collectLatest { user -> ensureProfileWithRetry(user) }
        }
    }

    private suspend fun ensureProfileWithRetry(user: AuthUser) {
        repeat(MAX_ATTEMPTS) { attempt ->
            val result = ensureUserProfile(user)
            if (result.isSuccess) return
            Log.w(TAG, "Creating the profile failed (attempt ${attempt + 1} of $MAX_ATTEMPTS)", result.exceptionOrNull())
            delay(RETRY_DELAY_MS * (attempt + 1))
        }
    }

    private companion object {
        const val TAG = "MainViewModel"
        const val MAX_ATTEMPTS = 3
        const val RETRY_DELAY_MS = 3_000L
    }
}
