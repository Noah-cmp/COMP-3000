package com.example.safezone.ui.home

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.safezone.ui.components.AuthScaffold
import com.example.safezone.ui.components.SecondaryButton

/** Temporary destination after sign-in, until the real home screens are built. */
@Composable
fun PlaceholderHomeScreen(
    title: String,
    message: String,
    onSignOut: () -> Unit,
) {
    AuthScaffold(onBack = null) {
        Spacer(Modifier.height(48.dp))
        Text(title, style = MaterialTheme.typography.headlineMedium)
        Text(message, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        SecondaryButton(text = "Sign out", onClick = onSignOut)
    }
}
