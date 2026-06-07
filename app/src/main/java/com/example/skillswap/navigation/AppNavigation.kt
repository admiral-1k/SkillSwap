package com.example.skillswap.navigation

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import com.example.skillswap.state.SkillSwapAppState
import com.example.skillswap.screens.DashboardScreen
import com.example.skillswap.screens.ForgotPasswordScreen
import com.example.skillswap.screens.LoginScreen
import com.example.skillswap.screens.OnboardingScreen
import com.example.skillswap.screens.RegisterScreen
import com.example.skillswap.screens.SplashScreen

object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val FORGOT_PASSWORD = "forgot_password"
    const val ONBOARDING = "onboarding"
    const val DASHBOARD = "dashboard"
}

@Composable
fun AppNavigation(
    context: Context,
    navController: NavHostController = rememberNavController()
) {
    val appState = remember { SkillSwapAppState(context) }

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH
    ) {
        composable(Routes.SPLASH) {
            SplashScreen(navController, appState)
        }
        composable(Routes.LOGIN) {
            LoginScreen(navController, appState)
        }
        composable(Routes.REGISTER) {
            RegisterScreen(navController, appState)
        }
        composable(Routes.FORGOT_PASSWORD) {
            ForgotPasswordScreen(navController, appState)
        }
        composable(Routes.ONBOARDING) {
            OnboardingScreen(navController, appState)
        }
        composable(Routes.DASHBOARD) {
            DashboardScreen(navController, appState)
        }
    }
}
