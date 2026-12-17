package com.booker.feature.auth.forgot

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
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
import com.booker.feature.auth.messageRes

@Composable
fun ForgotPasswordScreen(
    onBack: () -> Unit,
    viewModel: ForgotPasswordViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current

    AuthScreenScaffold(
        title = stringResource(R.string.forgot_title),
        subtitle = stringResource(R.string.forgot_subtitle),
        onBack = onBack,
    ) {
        val sentTo = state.sentTo
        if (sentTo != null) {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                ),
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = stringResource(R.string.reset_sent_title),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = stringResource(R.string.reset_sent_body, sentTo),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }
            LoadingButton(
                text = stringResource(R.string.back_to_login),
                onClick = onBack,
            )
        } else {
            BookerTextField(
                value = state.email,
                onValueChange = viewModel::onEmailChange,
                label = stringResource(R.string.email),
                leadingIcon = Icons.Outlined.Email,
                errorText = state.emailError?.let { stringResource(it.messageRes()) },
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Done,
                onDone = {
                    focusManager.clearFocus()
                    viewModel.onSendClick()
                },
                enabled = !state.isLoading,
            )

            state.authError?.let { error ->
                AuthErrorBanner(message = stringResource(error.messageRes()))
            }

            LoadingButton(
                text = stringResource(R.string.send_reset_link),
                onClick = {
                    focusManager.clearFocus()
                    viewModel.onSendClick()
                },
                isLoading = state.isLoading,
            )
        }
    }
}
