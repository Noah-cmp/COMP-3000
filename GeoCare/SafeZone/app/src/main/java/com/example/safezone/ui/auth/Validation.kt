package com.example.safezone.ui.auth

/**
 * Form validation rules. Each function returns a message to show under the field,
 * or null when the value is fine. Kept free of Android classes so it can be unit tested.
 */
object Validation {

    private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    const val MIN_PASSWORD_LENGTH = 8
    const val PAIRING_CODE_LENGTH = 6

    fun nameError(name: String): String? =
        if (name.isBlank()) "Enter your name" else null

    fun emailError(email: String): String? = when {
        email.isBlank() -> "Enter your email address"
        !EMAIL_REGEX.matches(email.trim()) -> "Enter a valid email address, like name@example.com"
        else -> null
    }

    /** Only checks that something was typed. Strength rules apply when creating a password, not signing in. */
    fun signInPasswordError(password: String): String? =
        if (password.isEmpty()) "Enter your password" else null

    fun newPasswordError(password: String): String? = when {
        password.length < MIN_PASSWORD_LENGTH -> "Use at least $MIN_PASSWORD_LENGTH characters"
        password.none { it.isLetter() } || password.none { it.isDigit() } ->
            "Include at least one letter and one number"
        else -> null
    }

    fun confirmPasswordError(password: String, confirm: String): String? = when {
        confirm.isEmpty() -> "Re-enter your password"
        confirm != password -> "Passwords don't match"
        else -> null
    }

    fun pairingCodeError(code: String): String? =
        if (code.length != PAIRING_CODE_LENGTH || code.any { !it.isDigit() }) {
            "Enter the $PAIRING_CODE_LENGTH-digit code from your carer"
        } else {
            null
        }
}
