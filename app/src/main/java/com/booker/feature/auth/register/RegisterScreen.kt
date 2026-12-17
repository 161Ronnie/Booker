package com.booker.feature.auth.register

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.booker.R
import com.booker.core.ui.components.BookerTextField
import com.booker.core.ui.components.LoadingButton
import com.booker.feature.auth.components.AuthErrorBanner
import com.booker.feature.auth.components.AuthScreenScaffold
import com.booker.feature.auth.messageRes

@Composable
fun RegisterScreen(
    onBack: () -> Unit,
    viewModel: RegisterViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current

    AuthScreenScaffold(
        title = stringResource(R.string.register_title),
        subtitle = stringResource(R.string.register_subtitle),
        onBack = onBack,
    ) {
        BookerTextField(
            value = state.fullName,
            onValueChange = viewModel::onFullNameChange,
            label = stringResource(R.string.full_name),
            leadingIcon = Icons.Outlined.Person,
            errorText = state.fullNameError?.let { stringResource(it.messageRes()) },
            imeAction = ImeAction.Next,
            enabled = !state.isLoading,
        )
        BookerTextField(
            value = state.email,
            onValueChange = viewModel::onEmailChange,
            label = stringResource(R.string.email),
            leadingIcon = Icons.Outlined.Email,
            errorText = state.emailError?.let { stringResource(it.messageRes()) },
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Next,
            enabled = !state.isLoading,
        )
        BookerTextField(
            value = state.password,
            onValueChange = viewModel::onPasswordChange,
            label = stringResource(R.string.password),
            leadingIcon = Icons.Outlined.Lock,
            errorText = state.passwordError?.let { stringResource(it.messageRes()) },
            helperText = stringResource(R.string.password_hint),
            isPassword = true,
            imeAction = ImeAction.Next,
            enabled = !state.isLoading,
        )
        BookerTextField(
            value = state.confirmPassword,
            onValueChange = viewModel::onConfirmPasswordChange,
            label = stringResource(R.string.confirm_password),
            leadingIcon = Icons.Outlined.Lock,
            errorText = state.confirmPasswordError?.let { stringResource(it.messageRes()) },
            isPassword = true,
            imeAction = ImeAction.Done,
            onDone = {
                focusManager.clearFocus()
                viewModel.onRegisterClick()
            },
            enabled = !state.isLoading,
        )

        state.authError?.let { error ->
            AuthErrorBanner(message = stringResource(error.messageRes()))
        }

        LoadingButton(
            text = stringResource(R.string.register_button),
            onClick = {
                focusManager.clearFocus()
                viewModel.onRegisterClick()
            },
            isLoading = state.isLoading,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.have_account),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            TextButton(onClick = onBack, enabled = !state.isLoading) {
                Text(text = stringResource(R.string.login_action))
            }
        }
    }
}
