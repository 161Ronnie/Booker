package com.booker.feature.auth.login

import com.booker.domain.model.AuthError
import com.booker.domain.model.AuthException
import com.booker.domain.model.ValidationError
import com.booker.domain.usecase.SignInWithEmailUseCase
import com.booker.domain.usecase.SignInWithGoogleUseCase
import com.booker.testing.FakeAuthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private lateinit var repository: FakeAuthRepository
    private lateinit var viewModel: LoginViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        repository = FakeAuthRepository()
        viewModel = LoginViewModel(
            signInWithEmail = SignInWithEmailUseCase(repository),
            signInWithGoogle = SignInWithGoogleUseCase(repository),
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun emptyFields_showValidationErrors_andDoNotCallRepository() {
        viewModel.onLoginClick()

        val state = viewModel.uiState.value
        assertEquals(ValidationError.EMAIL_EMPTY, state.emailError)
        assertEquals(ValidationError.PASSWORD_EMPTY, state.passwordError)
        assertEquals(0, repository.signInCalls)
    }

    @Test
    fun invalidEmail_showsEmailInvalidError() {
        viewModel.onEmailChange("not-an-email")
        viewModel.onPasswordChange("secret123")

        viewModel.onLoginClick()

        assertEquals(ValidationError.EMAIL_INVALID, viewModel.uiState.value.emailError)
        assertEquals(0, repository.signInCalls)
    }

    @Test
    fun wrongCredentials_exposesAuthError_andStopsLoading() {
        repository.signInResult = Result.failure(AuthException(AuthError.INVALID_CREDENTIALS))
        viewModel.onEmailChange("reader@example.com")
        viewModel.onPasswordChange("wrong-password1")

        viewModel.onLoginClick()

        val state = viewModel.uiState.value
        assertEquals(AuthError.INVALID_CREDENTIALS, state.authError)
        assertFalse(state.isLoading)
    }

    @Test
    fun validCredentials_callRepositoryOnce_andClearLoading() {
        viewModel.onEmailChange("reader@example.com")
        viewModel.onPasswordChange("secret123")

        viewModel.onLoginClick()

        val state = viewModel.uiState.value
        assertEquals(1, repository.signInCalls)
        assertFalse(state.isLoading)
        assertNull(state.authError)
    }

    @Test
    fun typing_clearsPreviousErrors() {
        viewModel.onLoginClick()
        viewModel.onEmailChange("a")
        viewModel.onPasswordChange("b")

        val state = viewModel.uiState.value
        assertNull(state.emailError)
        assertNull(state.passwordError)
    }
}
