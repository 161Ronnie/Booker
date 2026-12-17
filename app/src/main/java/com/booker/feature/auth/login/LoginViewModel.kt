package com.booker.feature.auth.login

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.booker.domain.model.AuthError
import com.booker.domain.model.toAuthError
import com.booker.domain.usecase.SignInWithEmailUseCase
import com.booker.domain.usecase.SignInWithGoogleUseCase
import com.booker.domain.validation.AuthValidator
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * On success nothing is navigated from here: the auth state changes, and the app-level
 * navigation effect (see BookerApp) moves the user to Home.
 */
@HiltViewModel
class LoginViewModel @Inject constructor(
    private val signInWithEmail: SignInWithEmailUseCase,
    private val signInWithGoogle: SignInWithGoogleUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, emailError = null, authError = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, passwordError = null, authError = null) }
    }

    fun onLoginClick() {
        val current = _uiState.value
        if (current.isLoading) return

        val emailError = AuthValidator.validateEmail(current.email)
        val passwordError = AuthValidator.validateLoginPassword(current.password)
        if (emailError != null || passwordError != null) {
            _uiState.update { it.copy(emailError = emailError, passwordError = passwordError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, authError = null) }
            signInWithEmail(current.email, current.password)
                .onSuccess { _uiState.update { it.copy(isLoading = false) } }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false, authError = error.toAuthError()) }
                }
        }
    }

    /** [activityContext] is only used to show Google's account picker; it is not stored. */
    fun onGoogleSignInClick(activityContext: Context) {
        if (_uiState.value.isLoading) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, authError = null) }
            signInWithGoogle(activityContext)
                .onSuccess { _uiState.update { it.copy(isLoading = false) } }
                .onFailure { error ->
                    val authError = error.toAuthError()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            // Closing the picker is the user's choice, not an error.
                            authError = if (authError == AuthError.GOOGLE_CANCELLED) null else authError,
                        )
                    }
                }
        }
    }
}
