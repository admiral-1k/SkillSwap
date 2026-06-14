package com.example.skillswap.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.skillswap.navigation.Routes
import com.example.skillswap.state.SkillSwapAppState
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(navController: NavController, appState: SkillSwapAppState) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Icon(
                imageVector = Icons.Outlined.School,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(16.dp).size(32.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text("SkillSwap", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.ExtraBold)
        Text("Learn something new. Share what you know.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(value = email, onValueChange = {
            email = it
            if (localError.isNotBlank()) localError = ""
        }, label = { Text("Email") }, singleLine = true, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(14.dp))
        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                if (localError.isNotBlank()) localError = ""
            },
            label = { Text("Password") },
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        contentDescription = if (passwordVisible) "Hide password" else "Show password"
                    )
                }
            },
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth()
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = { navController.navigate(Routes.FORGOT_PASSWORD) }) { Text("Forgot Password?") }
        }

        Button(
            onClick = {
                val normalizedEmail = email.trim().lowercase()
                localError = when {
                    normalizedEmail.isBlank() -> "Email is required"
                    password.isBlank() -> "Password is required"
                    else -> ""
                }
                if (localError.isNotBlank()) return@Button
                scope.launch {
                    if (appState.login(normalizedEmail, password)) {
                        val destination = if (appState.isOnboardingComplete()) Routes.DASHBOARD else Routes.ONBOARDING
                        navController.navigate(destination) { popUpTo(Routes.LOGIN) { inclusive = true } }
                    }
                }
            },
            enabled = !appState.loading,
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Text(if (appState.loading) "Signing in..." else "Login")
        }

        Spacer(modifier = Modifier.height(18.dp))
        Row {
            Text("Do not have an account? ")
            Text("Register", color = MaterialTheme.colorScheme.primary, modifier = Modifier.clickable { navController.navigate(Routes.REGISTER) })
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            localError.ifBlank { appState.message },
            color = if (localError.isNotBlank() || appState.message.contains("invalid", ignoreCase = true) || appState.message.contains("failed", ignoreCase = true)) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
        )
    }
}
