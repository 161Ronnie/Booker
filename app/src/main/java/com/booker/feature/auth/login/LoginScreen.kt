package com.booker.feature.auth.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.booker.R
import com.booker.core.ui.components.BookerTextField
import com.booker.core.ui.components.LoadingButton
import com.booker.feature.auth.components.AuthErrorBanner
import com.booker.feature.auth.components.AuthScreenScaffold
import com.booker.feature.auth.components.GoogleSignInButton
import com.booker.feature.auth.messageRes

@Composable
fun LoginScreen(
    onRegisterClick: () -> Unit,
    onForgotPasswordClick: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current

    AuthScreenScaffold(
        title = stringResource(R.string.login_title),
        subtitle = stringResource(R.string.login_subtitle),
    ) {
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
            isPassword = true,
            imeAction = ImeAction.Done,
            onDone = {
                focusManager.clearFocus()
                viewModel.onLoginClick()
            },
            enabled = !state.isLoading,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
        ) {
            TextButton(onClick = onForgotPasswordClick, enabled = !state.isLoading) {
                Text(text = stringResource(R.string.forgot_password_action))
            }
        }

        state.authError?.let { error ->
            AuthErrorBanner(message = stringResource(error.messageRes()))
        }

        LoadingButton(
            text = stringResource(R.string.login_button),
            onClick = {
                focusManager.clearFocus()
                viewModel.onLoginClick()
            },
            isLoading = state.isLoading,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            HorizontalDivider(modifier = Modifier.weight(1f))
            Text(
                text = stringResource(R.string.or_divider),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            HorizontalDivider(modifier = Modifier.weight(1f))
        }

        GoogleSignInButton(
            onClick = { viewModel.onGoogleSignInClick(context) },
            enabled = !state.isLoading,
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.no_account),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            TextButton(onClick = onRegisterClick, enabled = !state.isLoading) {
                Text(text = stringResource(R.string.register_action))
            }
        }
    }
}
