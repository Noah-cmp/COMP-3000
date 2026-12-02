package com.example.safezone.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.safezone.data.ServiceLocator
import com.example.safezone.ui.auth.ForgotPasswordScreen
import com.example.safezone.ui.auth.LoginScreen
import com.example.safezone.ui.auth.PairDeviceScreen
import com.example.safezone.ui.auth.SignUpScreen
import com.example.safezone.ui.auth.WelcomeScreen
import com.example.safezone.ui.home.PlaceholderHomeScreen

object Routes {
    const val WELCOME = "welcome"
    const val LOGIN = "login"
    const val SIGN_UP = "sign_up"
    const val FORGOT_PASSWORD = "forgot_password"
    const val PAIR = "pair"
    const val CARER_HOME = "carer_home"
    const val PATIENT_HOME = "patient_home"
}

@Composable
fun AppNavHost(navController: NavHostController = rememberNavController()) {

    // After signing in, clear the auth screens so Back doesn't return to them.
    fun goHome(route: String) = navController.navigate(route) {
        popUpTo(Routes.WELCOME) { inclusive = true }
    }

    fun signOut() {
        ServiceLocator.authRepository.signOut()
        navController.navigate(Routes.WELCOME) {
            popUpTo(navController.graph.id) { inclusive = true }
        }
    }

    NavHost(navController = navController, startDestination = Routes.WELCOME) {
        composable(Routes.WELCOME) {
            WelcomeScreen(
                onCarerSelected = { navController.navigate(Routes.LOGIN) },
                onCaredForSelected = { navController.navigate(Routes.PAIR) },
            )
        }
        composable(Routes.LOGIN) {
            LoginScreen(
                onBack = { navController.popBackStack() },
                onSignedIn = { goHome(Routes.CARER_HOME) },
                onCreateAccount = { navController.navigate(Routes.SIGN_UP) },
                onForgotPassword = { navController.navigate(Routes.FORGOT_PASSWORD) },
            )
        }
        composable(Routes.SIGN_UP) {
            SignUpScreen(
                onBack = { navController.popBackStack() },
                onAccountCreated = { goHome(Routes.CARER_HOME) },
                onSignInInstead = { navController.popBackStack() },
            )
        }
        composable(Routes.FORGOT_PASSWORD) {
            ForgotPasswordScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.PAIR) {
            PairDeviceScreen(
                onBack = { navController.popBackStack() },
                onPaired = { goHome(Routes.PATIENT_HOME) },
            )
        }
        composable(Routes.CARER_HOME) {
            PlaceholderHomeScreen(
                title = "Signed in",
                message = "The carer home screen (map, safe-zone status and activity) goes here next.",
                onSignOut = ::signOut,
            )
        }
        composable(Routes.PATIENT_HOME) {
            PlaceholderHomeScreen(
                title = "Connected",
                message = "The consent screen and the home screen for the person being cared for go here next.",
                onSignOut = ::signOut,
            )
        }
    }
}
