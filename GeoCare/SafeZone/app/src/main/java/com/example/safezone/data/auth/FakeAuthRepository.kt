package com.example.safezone.data.auth

import kotlinx.coroutines.delay

/**
 * In-memory stand-in for a real authentication service, so the screens can be built and
 * demonstrated before the back end exists. Data is lost when the app closes.
 *
 * Demo details:
 *  - Carer account:  carer@example.com / Password1
 *  - Pairing code:   123456
 */
class FakeAuthRepository : AuthRepository {

    private data class Account(val name: String, val password: String)

    private val accounts = mutableMapOf(
        "carer@example.com" to Account(name = "Demo Carer", password = "Password1"),
    )
    private val validPairingCodes = setOf("123456")

    override suspend fun signIn(email: String, password: String): AuthResult {
        simulateNetwork()
        val account = accounts[email.lowercase()]
        // Same message for "no such account" and "wrong password", so the screen
        // doesn't reveal which email addresses are registered.
        return if (account != null && account.password == password) {
            AuthResult.Success
        } else {
            AuthResult.Error("Email or password is incorrect.")
        }
    }

    override suspend fun createAccount(name: String, email: String, password: String): AuthResult {
        simulateNetwork()
        val key = email.lowercase()
        if (key in accounts) {
            return AuthResult.Error("An account with this email already exists. Try signing in instead.")
        }
        accounts[key] = Account(name = name, password = password)
        return AuthResult.Success
    }

    override suspend fun sendPasswordReset(email: String): AuthResult {
        simulateNetwork()
        // Always "succeeds" so the screen can't be used to check whether an email is registered.
        return AuthResult.Success
    }

    override suspend fun pairWithCarer(code: String): AuthResult {
        simulateNetwork()
        return if (code in validPairingCodes) {
            AuthResult.Success
        } else {
            AuthResult.Error("That code didn't work. Check it with your carer and try again.")
        }
    }

    override fun signOut() = Unit

    private suspend fun simulateNetwork() = delay(800)
}
