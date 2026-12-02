package com.example.safezone.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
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
import com.example.safezone.ui.components.LinkButton
import com.example.safezone.ui.components.LoadingButton
import com.example.safezone.ui.components.PasswordField
import com.example.safezone.ui.theme.SafeZoneTheme
import kotlinx.coroutines.launch

data class SignUpUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val acceptedPrivacy: Boolean = false,
    val nameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmError: String? = null,
    val privacyError: String? = null,
    val formError: String? = null,
    val isLoading: Boolean = false,
    val isAccountCreated: Boolean = false,
)

class SignUpViewModel(
    private val authRepository: AuthRepository = ServiceLocator.authRepository,
) : ViewModel() {

    var uiState by mutableStateOf(SignUpUiState())
        private set

    fun onNameChange(v: String) { uiState = uiState.copy(name = v, nameError = null, formError = null) }
    fun onEmailChange(v: String) { uiState = uiState.copy(email = v, emailError = null, formError = null) }
    fun onPasswordChange(v: String) { uiState = uiState.copy(password = v, passwordError = null, formError = null) }
    fun onConfirmChange(v: String) { uiState = uiState.copy(confirmPassword = v, confirmError = null, formError = null) }
    fun onPrivacyChange(v: Boolean) { uiState = uiState.copy(acceptedPrivacy = v, privacyError = null) }

    fun createAccount() {
        if (uiState.isLoading) return
        val s = uiState
        val checked = s.copy(
            nameError = Validation.nameError(s.name),
            emailError = Validation.emailError(s.email),
            passwordError = Validation.newPasswordError(s.password),
            confirmError = Validation.confirmPasswordError(s.password, s.confirmPassword),
            privacyError = if (s.acceptedPrivacy) null else "You need to agree to the privacy notice to continue",
        )
        val hasErrors = listOf(
            checked.nameError, checked.emailError, checked.passwordError,
            checked.confirmError, checked.privacyError,
        ).any { it != null }
        if (hasErrors) {
            uiState = checked
            return
        }
        uiState = s.copy(isLoading = true, formError = null)
        viewModelScope.launch {
            val result = authRepository.createAccount(s.name.trim(), s.email.trim(), s.password)
            uiState = when (result) {
                AuthResult.Success -> uiState.copy(isLoading = false, isAccountCreated = true)
                is AuthResult.Error -> uiState.copy(isLoading = false, formError = result.message)
            }
        }
    }
}

@Composable
fun SignUpScreen(
    onBack: () -> Unit,
    onAccountCreated: () -> Unit,
    onSignInInstead: () -> Unit,
    viewModel: SignUpViewModel = viewModel(),
) {
    val state = viewModel.uiState
    LaunchedEffect(state.isAccountCreated) {
        if (state.isAccountCreated) onAccountCreated()
    }
    SignUpContent(
        state = state,
        onNameChange = viewModel::onNameChange,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onConfirmChange = viewModel::onConfirmChange,
        onPrivacyChange = viewModel::onPrivacyChange,
        onCreateAccount = viewModel::createAccount,
        onBack = onBack,
        onSignInInstead = onSignInInstead,
    )
}

@Composable
fun SignUpContent(
    state: SignUpUiState,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmChange: (String) -> Unit,
    onPrivacyChange: (Boolean) -> Unit,
    onCreateAccount: () -> Unit,
    onBack: () -> Unit,
    onSignInInstead: () -> Unit,
) {
    val enabled = !state.isLoading
    AuthScaffold(onBack = onBack) {
        Text(
            "Create a carer account",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            "You'll use this account to set safe zones and receive alerts.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        state.formError?.let { ErrorBanner(it) }

        FormTextField(
            value = state.name,
            onValueChange = onNameChange,
            label = "Your name",
            error = state.nameError,
            enabled = enabled,
        )
        FormTextField(
            value = state.email,
            onValueChange = onEmailChange,
            label = "Email address",
            error = state.emailError,
            keyboardType = KeyboardType.Email,
            enabled = enabled,
        )
        PasswordField(
            value = state.password,
            onValueChange = onPasswordChange,
            label = "Password",
            error = state.passwordError,
            helperText = "At least ${Validation.MIN_PASSWORD_LENGTH} characters, with a letter and a number",
            imeAction = ImeAction.Next,
            enabled = enabled,
        )
        PasswordField(
            value = state.confirmPassword,
            onValueChange = onConfirmChange,
            label = "Confirm password",
            error = state.confirmError,
            imeAction = ImeAction.Done,
            onImeAction = onCreateAccount,
            enabled = enabled,
        )

        // Whole row is tappable, and read by TalkBack as one checkbox.
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .toggleable(
                    value = state.acceptedPrivacy,
                    onValueChange = onPrivacyChange,
                    enabled = enabled,
                    role = Role.Checkbox,
                ),
        ) {
            Checkbox(checked = state.acceptedPrivacy, onCheckedChange = null, enabled = enabled)
            Text(
                "I have read the privacy notice and agree to SafeZone storing location data for the people I care for.",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        state.privacyError?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
        }

        LoadingButton(text = "Create account", onClick = onCreateAccount, isLoading = state.isLoading)
        LinkButton(text = "Already have an account? Sign in", onClick = onSignInInstead)
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun SignUpPreview() {
    SafeZoneTheme {
        SignUpContent(SignUpUiState(), {}, {}, {}, {}, {}, {}, {}, {})
    }
}
