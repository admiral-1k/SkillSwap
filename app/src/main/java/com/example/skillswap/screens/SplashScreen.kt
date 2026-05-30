package com.example.skillswap.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.skillswap.navigation.Routes
import com.example.skillswap.state.SkillSwapAppState

@Composable
fun SplashScreen(navController: NavController, appState: SkillSwapAppState) {
    LaunchedEffect(Unit) {
        val restored = appState.restoreSession()
        val destination = if (restored) {
            if (appState.isOnboardingComplete()) Routes.DASHBOARD else Routes.ONBOARDING
        } else {
            Routes.LOGIN
        }
        navController.navigate(destination) {
            popUpTo(Routes.SPLASH) { inclusive = true }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Add your logo here later
            Text(
                text = "Skill Swap",
                style = MaterialTheme.typography.headlineLarge
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Learn, Connect, Grow",
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}
