package com.example.safezone.ui.auth

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.safezone.data.ServiceLocator
import com.example.safezone.data.auth.AuthRepository
import com.example.safezone.data.auth.AuthResult
import com.example.safezone.ui.components.AuthScaffold
import com.example.safezone.ui.components.ErrorBanner
import com.example.safezone.ui.components.LoadingButton
import com.example.safezone.ui.theme.SafeZoneTheme
import kotlinx.coroutines.launch

/*
 * Sign-in for the person being cared for.
 *
 * Instead of an email and password (hard to remember, especially with dementia), the carer's
 * app shows a short code and the person's phone is linked once. After that the phone stays
 * signed in. Text and buttons are deliberately larger than on the carer screens.
 */

data class PairUiState(
    val code: String = "",
    val codeError: String? = null,
    val formError: String? = null,
    val isLoading: Boolean = false,
    val isPaired: Boolean = false,
)

class PairDeviceViewModel(
    private val authRepository: AuthRepository = ServiceLocator.authRepository,
) : ViewModel() {

    var uiState by mutableStateOf(PairUiState())
        private set

    fun onCodeChange(v: String) {
        // Digits only, capped at the code length.
        val digits = v.filter { it.isDigit() }.take(Validation.PAIRING_CODE_LENGTH)
        uiState = uiState.copy(code = digits, codeError = null, formError = null)
    }

    fun pair() {
        if (uiState.isLoading) return
        val error = Validation.pairingCodeError(uiState.code)
        if (error != null) {
            uiState = uiState.copy(codeError = error)
            return
        }
        uiState = uiState.copy(isLoading = true, formError = null)
        viewModelScope.launch {
            uiState = when (val result = authRepository.pairWithCarer(uiState.code)) {
                AuthResult.Success -> uiState.copy(isLoading = false, isPaired = true)
                is AuthResult.Error -> uiState.copy(isLoading = false, formError = result.message)
            }
        }
    }
}

@Composable
fun PairDeviceScreen(
    onBack: () -> Unit,
    onPaired: () -> Unit,
    viewModel: PairDeviceViewModel = viewModel(),
) {
    val state = viewModel.uiState
    LaunchedEffect(state.isPaired) {
        if (state.isPaired) onPaired()
    }
    PairDeviceContent(
        state = state,
        onCodeChange = viewModel::onCodeChange,
        onConnect = viewModel::pair,
        onBack = onBack,
    )
}

@Composable
fun PairDeviceContent(
    state: PairUiState,
    onCodeChange: (String) -> Unit,
    onConnect: () -> Unit,
    onBack: () -> Unit,
) {
    AuthScaffold(onBack = onBack) {
        Text(
            "Connect to your carer",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            "Ask your carer for the 6-number code. It's shown in their SafeZone app.",
            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 20.sp, lineHeight = 30.sp),
        )

        state.formError?.let { ErrorBanner(it) }

        OutlinedTextField(
            value = state.code,
            onValueChange = onCodeChange,
            label = { Text("Code", fontSize = 18.sp) },
            isError = state.codeError != null,
            supportingText = if (state.codeError != null) { { Text(state.codeError, fontSize = 16.sp) } } else null,
            singleLine = true,
            enabled = !state.isLoading,
            textStyle = TextStyle(
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 8.sp,
                textAlign = TextAlign.Center,
            ),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onConnect() }),
            modifier = Modifier.fillMaxWidth(),
        )

        LoadingButton(text = "Connect", onClick = onConnect, isLoading = state.isLoading, minHeight = 72.dp)
        Text(
            "Your carer will be told if you leave your safe area. You'll be asked to agree to this next.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun PairDevicePreview() {
    SafeZoneTheme { PairDeviceContent(PairUiState(code = "123"), {}, {}, {}) }
}
