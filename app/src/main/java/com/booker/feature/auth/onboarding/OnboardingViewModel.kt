package com.booker.feature.auth.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.booker.domain.usecase.SetOnboardingCompletedUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val setOnboardingCompleted: SetOnboardingCompletedUseCase,
) : ViewModel() {

    private var isFinishing = false

    /** Saves the flag first, then calls [onCompleted], so the choice can't be lost when the screen closes. */
    fun completeOnboarding(onCompleted: () -> Unit) {
        if (isFinishing) return
        isFinishing = true
        viewModelScope.launch {
            setOnboardingCompleted(true)
            onCompleted()
        }
    }
}
