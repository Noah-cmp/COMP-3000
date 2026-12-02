package com.example.safezone.data

import com.example.safezone.data.auth.AuthRepository
import com.example.safezone.data.auth.FakeAuthRepository

/**
 * One place that decides which implementations the app uses.
 * To switch to a real back end, change this line (e.g. to FirebaseAuthRepository()).
 */
object ServiceLocator {
    val authRepository: AuthRepository by lazy { FakeAuthRepository() }
}
