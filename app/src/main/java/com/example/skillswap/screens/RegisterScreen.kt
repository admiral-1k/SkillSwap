package com.example.skillswap.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
fun RegisterScreen(navController: NavController, appState: SkillSwapAppState) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val passwordMismatch = confirmPassword.isNotBlank() && password != confirmPassword

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(32.dp))
        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
            Icon(
                imageVector = Icons.Outlined.PersonAdd,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(14.dp).size(30.dp)
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text("Create Account", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("Build your learning circle in minutes", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(28.dp))

        OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Full Name") }, singleLine = true, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(14.dp))
        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, singleLine = true, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(14.dp))
        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                if (localError.isNotBlank()) localError = ""
            },
            label = { Text("Password") },
            supportingText = { Text("Use at least 8 characters") },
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
        Spacer(modifier = Modifier.height(14.dp))
        OutlinedTextField(
            value = confirmPassword,
            onValueChange = {
                confirmPassword = it
                if (localError.isNotBlank()) localError = ""
            },
            label = { Text("Confirm Password") },
            isError = passwordMismatch,
            supportingText = {
                if (passwordMismatch) Text("Passwords do not match")
            },
            visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                    Icon(
                        imageVector = if (confirmPasswordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        contentDescription = if (confirmPasswordVisible) "Hide confirm password" else "Show confirm password"
                    )
                }
            },
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(22.dp))

        Button(
            onClick = {
                val normalizedEmail = email.trim().lowercase()
                localError = when {
                    fullName.isBlank() -> "Full name is required"
                    normalizedEmail.isBlank() -> "Email is required"
                    password.length < 8 -> "Password must be at least 8 characters long"
                    password != confirmPassword -> "Passwords do not match"
                    else -> ""
                }
                if (localError.isNotBlank()) return@Button
                scope.launch {
                    if (appState.register(fullName.trim(), normalizedEmail, password)) {
                        navController.navigate(Routes.ONBOARDING) { popUpTo(Routes.REGISTER) { inclusive = true } }
                    }
                }
            },
            enabled = !appState.loading,
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) { Text(if (appState.loading) "Creating..." else "Create Account") }

        Spacer(modifier = Modifier.height(18.dp))
        Row {
            Text("Already have an account? ")
            Text("Login", color = MaterialTheme.colorScheme.primary, modifier = Modifier.clickable { navController.popBackStack() })
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            localError.ifBlank { appState.message },
            color = if (
                localError.isNotBlank() ||
                appState.message.contains("failed", ignoreCase = true) ||
                appState.message.contains("already", ignoreCase = true) ||
                appState.message.contains("match", ignoreCase = true)
            ) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
