package com.booker.feature.profile

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.booker.R
import com.booker.core.ui.components.BookerTextField
import com.booker.core.utils.decodeBase64Image
import com.booker.domain.model.ValidationError
import com.booker.feature.auth.components.AuthErrorBanner
import com.booker.feature.auth.messageRes
import java.text.DateFormat
import java.util.Date

/** Profile tab: shows the Firestore profile and lets you change the photo and name. */
@Composable
fun ProfileScreen(viewModel: ProfileViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showEditName by rememberSaveable { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) viewModel.onPhotoPicked(uri)
    }

    val message = state.message
    val messageText = message?.let { stringResource(it.toMessageRes()) }
    LaunchedEffect(message) {
        if (messageText != null) {
            snackbarHostState.showSnackbar(messageText)
            viewModel.onMessageShown()
        }
    }

    // Prefer the Firestore profile; fall back to the sign-in account while it is loading.
    val profile = state.profile
    val displayName = profile?.fullName?.takeIf { it.isNotBlank() }
        ?: state.user?.displayName?.takeIf { it.isNotBlank() }
    val email = profile?.email?.takeIf { it.isNotBlank() } ?: state.user?.email
    val avatarBase64 = profile?.avatarBase64
    val avatar = remember(avatarBase64) { avatarBase64?.let(::decodeBase64Image) }
    val photoUrl = profile?.profileImageUrl ?: state.user?.photoUrl
    val memberSince = profile?.createdAtMillis?.let { millis ->
        DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(millis))
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        // The bottom navigation bar of the main screen already handles the system bar insets.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = if (displayName != null) {
                    stringResource(R.string.home_greeting, displayName)
                } else {
                    stringResource(R.string.home_greeting_no_name)
                },
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )

            if (state.profileLoadFailed) {
                AuthErrorBanner(message = stringResource(R.string.profile_load_failed))
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                ),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Avatar(
                            avatar = avatar,
                            imageUrl = photoUrl,
                            initial = (displayName ?: email).orEmpty().take(1).uppercase(),
                            isLoading = state.isUpdating,
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = displayName ?: email.orEmpty(),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            if (displayName != null && email != null) {
                                Text(
                                    text = email,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (memberSince != null) {
                                Text(
                                    text = stringResource(R.string.home_member_since, memberSince),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                )
                            },
                            enabled = !state.isUpdating && state.user != null,
                            shape = MaterialTheme.shapes.medium,
                        ) {
                            Text(text = stringResource(R.string.home_change_photo))
                        }
                        OutlinedButton(
                            onClick = { showEditName = true },
                            enabled = !state.isUpdating && state.user != null,
                            shape = MaterialTheme.shapes.medium,
                        ) {
                            Text(text = stringResource(R.string.home_edit_name))
                        }
                    }
                }
            }

            Text(
                text = stringResource(R.string.home_placeholder_note),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = viewModel::onLogoutClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp),
                shape = MaterialTheme.shapes.medium,
            ) {
                Text(text = stringResource(R.string.logout), style = MaterialTheme.typography.labelLarge)
            }
        }
    }

    if (showEditName) {
        EditNameDialog(
            initialName = displayName.orEmpty(),
            onSave = viewModel::onSaveName,
            onDismiss = { showEditName = false },
        )
    }
}

@Composable
private fun Avatar(
    avatar: ImageBitmap?,
    imageUrl: String?,
    initial: String,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(80.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        if (avatar != null) {
            Image(
                bitmap = avatar,
                contentDescription = stringResource(R.string.profile_photo_description),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else if (imageUrl != null) {
            AsyncImage(
                model = imageUrl,
                contentDescription = stringResource(R.string.profile_photo_description),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Text(
                text = initial,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
        if (isLoading) {
            CircularProgressIndicator(modifier = Modifier.size(32.dp), strokeWidth = 3.dp)
        }
    }
}

@Composable
private fun EditNameDialog(
    initialName: String,
    onSave: (String) -> ValidationError?,
    onDismiss: () -> Unit,
) {
    var name by rememberSaveable { mutableStateOf(initialName) }
    var error by remember { mutableStateOf<ValidationError?>(null) }

    fun submit() {
        val result = onSave(name)
        if (result == null) onDismiss() else error = result
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.edit_name_title)) },
        text = {
            BookerTextField(
                value = name,
                onValueChange = {
                    name = it
                    error = null
                },
                label = stringResource(R.string.full_name),
                errorText = error?.let { stringResource(it.messageRes()) },
                imeAction = ImeAction.Done,
                onDone = ::submit,
            )
        },
        confirmButton = {
            TextButton(onClick = ::submit) {
                Text(text = stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.cancel))
            }
        },
    )
}
