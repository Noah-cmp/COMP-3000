package com.example.safezone.ui.auth

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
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
import com.example.safezone.ui.components.SecondaryButton
import com.example.safezone.ui.theme.SafeZoneTheme
import kotlinx.coroutines.launch

// ---------- State ----------

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val formError: String? = null,
    val isLoading: Boolean = false,
    val isSignedIn: Boolean = false,
)

// ---------- ViewModel ----------

class LoginViewModel(
    private val authRepository: AuthRepository = ServiceLocator.authRepository,
) : ViewModel() {

    var uiState by mutableStateOf(LoginUiState())
        private set

    fun onEmailChange(value: String) {
        uiState = uiState.copy(email = value, emailError = null, formError = null)
    }

    fun onPasswordChange(value: String) {
        uiState = uiState.copy(password = value, passwordError = null, formError = null)
    }

    fun signIn() {
        if (uiState.isLoading) return
        val emailError = Validation.emailError(uiState.email)
        val passwordError = Validation.signInPasswordError(uiState.password)
        if (emailError != null || passwordError != null) {
            uiState = uiState.copy(emailError = emailError, passwordError = passwordError)
            return
        }
        uiState = uiState.copy(isLoading = true, formError = null)
        viewModelScope.launch {
            uiState = when (val result = authRepository.signIn(uiState.email.trim(), uiState.password)) {
                AuthResult.Success -> uiState.copy(isLoading = false, isSignedIn = true)
                is AuthResult.Error -> uiState.copy(isLoading = false, formError = result.message)
            }
        }
    }
}

// ---------- Screen ----------

@Composable
fun LoginScreen(
    onBack: () -> Unit,
    onSignedIn: () -> Unit,
    onCreateAccount: () -> Unit,
    onForgotPassword: () -> Unit,
    viewModel: LoginViewModel = viewModel(),
) {
    val state = viewModel.uiState
    LaunchedEffect(state.isSignedIn) {
        if (state.isSignedIn) onSignedIn()
    }
    LoginContent(
        state = state,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onSignIn = viewModel::signIn,
        onBack = onBack,
        onCreateAccount = onCreateAccount,
        onForgotPassword = onForgotPassword,
    )
}

/** Stateless UI, so it can be previewed and tested without a ViewModel. */
@Composable
fun LoginContent(
    state: LoginUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSignIn: () -> Unit,
    onBack: () -> Unit,
    onCreateAccount: () -> Unit,
    onForgotPassword: () -> Unit,
) {
    AuthScaffold(onBack = onBack) {
        Text(
            "Sign in",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            "Welcome back. Sign in to see the people you care for.",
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
            enabled = !state.isLoading,
        )
        PasswordField(
            value = state.password,
            onValueChange = onPasswordChange,
            label = "Password",
            error = state.passwordError,
            imeAction = ImeAction.Done,
            onImeAction = onSignIn,
            enabled = !state.isLoading,
        )
        LinkButton(text = "Forgot your password?", onClick = onForgotPassword)
        LoadingButton(text = "Sign in", onClick = onSignIn, isLoading = state.isLoading)
        Text(
            "New to SafeZone?",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        SecondaryButton(text = "Create a carer account", onClick = onCreateAccount)
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun LoginPreview() {
    SafeZoneTheme {
        LoginContent(LoginUiState(), {}, {}, {}, {}, {}, {})
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "With errors")
@Composable
private fun LoginErrorPreview() {
    SafeZoneTheme {
        LoginContent(
            LoginUiState(
                email = "carer@",
                emailError = "Enter a valid email address, like name@example.com",
                formError = "Email or password is incorrect.",
            ),
            {}, {}, {}, {}, {}, {},
        )
    }
}
