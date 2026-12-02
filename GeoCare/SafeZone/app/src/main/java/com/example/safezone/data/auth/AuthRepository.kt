package com.example.safezone.data.auth

/** Result of any authentication call. Error messages are written to be shown to the user. */
sealed interface AuthResult {
    data object Success : AuthResult
    data class Error(val message: String) : AuthResult
}

/**
 * Everything the login screens need from the back end.
 *
 * The screens only depend on this interface, so the fake implementation can be swapped
 * for a real one (e.g. Firebase Authentication) without changing any UI code.
 */
interface AuthRepository {
    /** Carer signs in with email and password. */
    suspend fun signIn(email: String, password: String): AuthResult

    /** Carer creates a new account. */
    suspend fun createAccount(name: String, email: String, password: String): AuthResult

    /** Sends a password-reset email. Succeeds whether or not the account exists (see FakeAuthRepository). */
    suspend fun sendPasswordReset(email: String): AuthResult

    /** Links the cared-for person's phone to a carer using the 6-digit code shown in the carer's app. */
    suspend fun pairWithCarer(code: String): AuthResult

    fun signOut()
}
