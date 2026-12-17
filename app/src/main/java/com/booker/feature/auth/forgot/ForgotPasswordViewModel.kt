package com.booker.feature.auth.forgot

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.booker.domain.model.AuthError
import com.booker.domain.model.ValidationError
import com.booker.domain.model.toAuthError
import com.booker.domain.usecase.SendPasswordResetUseCase
import com.booker.domain.validation.AuthValidator
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ForgotPasswordUiState(
    val email: String = "",
    val emailError: ValidationError? = null,
    val isLoading: Boolean = false,
    val authError: AuthError? = null,
    /** The address the link was sent to; null until the request has succeeded. */
    val sentTo: String? = null,
)

@HiltViewModel
class ForgotPasswordViewModel @Inject constructor(
    private val sendPasswordReset: SendPasswordResetUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ForgotPasswordUiState())
    val uiState: StateFlow<ForgotPasswordUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, emailError = null, authError = null) }
    }

    fun onSendClick() {
        val current = _uiState.value
        if (current.isLoading) return

        val emailError = AuthValidator.validateEmail(current.email)
        if (emailError != null) {
            _uiState.update { it.copy(emailError = emailError) }
            return
        }

        val email = current.email.trim()
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, authError = null) }
            sendPasswordReset(email)
                .onSuccess { _uiState.update { it.copy(isLoading = false, sentTo = email) } }
                .onFailure { error ->
                    val authError = error.toAuthError()
                    _uiState.update {
                        if (authError == AuthError.USER_NOT_FOUND) {
                            // Don't reveal whether an email is registered: look the same as success.
                            it.copy(isLoading = false, sentTo = email)
                        } else {
                            it.copy(isLoading = false, authError = authError)
                        }
                    }
                }
        }
    }
}
