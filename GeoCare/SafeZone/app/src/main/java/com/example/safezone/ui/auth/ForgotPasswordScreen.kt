package com.example.safezone.ui.auth

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.safezone.data.ServiceLocator
import com.example.safezone.data.auth.AuthRepository
import com.example.safezone.data.auth.AuthResult
import com.example.safezone.ui.components.AuthScaffold
import com.example.safezone.ui.components.ErrorBanner
import com.example.safezone.ui.components.FormTextField
import com.example.safezone.ui.components.LoadingButton
import com.example.safezone.ui.components.SecondaryButton
import com.example.safezone.ui.theme.SafeZoneTheme
import kotlinx.coroutines.launch

data class ForgotPasswordUiState(
    val email: String = "",
    val emailError: String? = null,
    val formError: String? = null,
    val isLoading: Boolean = false,
    val sentTo: String? = null,
)

class ForgotPasswordViewModel(
    private val authRepository: AuthRepository = ServiceLocator.authRepository,
) : ViewModel() {

    var uiState by mutableStateOf(ForgotPasswordUiState())
        private set

    fun onEmailChange(v: String) {
        uiState = uiState.copy(email = v, emailError = null, formError = null)
    }

    fun sendReset() {
        if (uiState.isLoading) return
        val error = Validation.emailError(uiState.email)
        if (error != null) {
            uiState = uiState.copy(emailError = error)
            return
        }
        val email = uiState.email.trim()
        uiState = uiState.copy(isLoading = true, formError = null)
        viewModelScope.launch {
            uiState = when (val result = authRepository.sendPasswordReset(email)) {
                AuthResult.Success -> uiState.copy(isLoading = false, sentTo = email)
                is AuthResult.Error -> uiState.copy(isLoading = false, formError = result.message)
            }
        }
    }
}

@Composable
fun ForgotPasswordScreen(
    onBack: () -> Unit,
    viewModel: ForgotPasswordViewModel = viewModel(),
) {
    ForgotPasswordContent(
        state = viewModel.uiState,
        onEmailChange = viewModel::onEmailChange,
        onSend = viewModel::sendReset,
        onBack = onBack,
    )
}

@Composable
fun ForgotPasswordContent(
    state: ForgotPasswordUiState,
    onEmailChange: (String) -> Unit,
    onSend: () -> Unit,
    onBack: () -> Unit,
) {
    AuthScaffold(onBack = onBack) {
        Text(
            "Reset your password",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.semantics { heading() },
        )

        if (state.sentTo != null) {
            // Worded so it doesn't confirm whether the account exists.
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { liveRegion = LiveRegionMode.Polite },
            ) {
                Text(
                    "If there's an account for ${state.sentTo}, we've sent a link to reset the password. " +
                        "Check your inbox and spam folder.",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(16.dp),
                )
            }
            SecondaryButton(text = "Back to sign in", onClick = onBack)
        } else {
            Text(
                "Enter the email address you signed up with and we'll send you a link to set a new password.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            state.formError?.let { ErrorBanner(it) }
            FormTextField(
                value = state.email,
                onValueChange = onEmailChange,
                label = "Email address",
                error = state.emailError,
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Send,
                onImeAction = onSend,
                enabled = !state.isLoading,
            )
            LoadingButton(text = "Send reset link", onClick = onSend, isLoading = state.isLoading)
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun ForgotPasswordPreview() {
    SafeZoneTheme { ForgotPasswordContent(ForgotPasswordUiState(), {}, {}, {}) }
}

@Preview(showBackground = true, showSystemUi = true, name = "Link sent")
@Composable
private fun ForgotPasswordSentPreview() {
    SafeZoneTheme { ForgotPasswordContent(ForgotPasswordUiState(sentTo = "carer@example.com"), {}, {}, {}) }
}
