package com.booker.feature.auth.splash

import androidx.lifecycle.ViewModel
import com.booker.domain.model.AuthState
import com.booker.domain.usecase.ObserveAuthStateUseCase
import com.booker.domain.usecase.ObserveOnboardingCompletedUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first

enum class SplashDestination { Onboarding, Login, Home }

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val observeAuthState: ObserveAuthStateUseCase,
    private val observeOnboardingCompleted: ObserveOnboardingCompletedUseCase,
) : ViewModel() {

    /**
     * Decides where to go after the splash: a signed-in user goes straight to Home (Firebase keeps
     * the session between launches), a first-time user sees onboarding, everyone else logs in.
     * The splash stays visible for at least [MIN_DISPLAY_MS] so it doesn't just flicker.
     */
    suspend fun resolveDestination(): SplashDestination = coroutineScope {
        val minimumDisplay = async { delay(MIN_DISPLAY_MS) }
        val authState = observeAuthState().first { it !is AuthState.Loading }
        val onboardingCompleted = observeOnboardingCompleted().first()
        minimumDisplay.await()

        when {
            authState is AuthState.Authenticated -> SplashDestination.Home
            !onboardingCompleted -> SplashDestination.Onboarding
            else -> SplashDestination.Login
        }
    }

    private companion object {
        const val MIN_DISPLAY_MS = 1_200L
    }
}
