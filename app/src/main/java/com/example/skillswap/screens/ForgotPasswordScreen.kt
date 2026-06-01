package com.example.skillswap.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.skillswap.state.SkillSwapAppState
import kotlinx.coroutines.launch

@Composable
fun ForgotPasswordScreen(navController: NavController, appState: SkillSwapAppState) {
    var email by remember { mutableStateOf("") }
    var token by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmVisible by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current
    val devResetToken = appState.message.substringAfter("Reset token:", "").trim().takeIf { it.isNotBlank() }

    Column(modifier = Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(modifier = Modifier.height(48.dp))
        Text("Reset password", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("Request a token, then set a new password", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(24.dp))
        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = {
                scope.launch {
                    val normalizedEmail = email.trim().lowercase()
                    if (appState.forgotPassword(normalizedEmail)) {
                        appState.message.substringAfter("Reset token:", "").trim().takeIf { it.isNotBlank() }?.let {
                            token = it
                        }
                    }
                }
            },
            enabled = email.isNotBlank() && !appState.loading,
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) { Text(if (appState.loading) "Sending..." else "Send reset token") }
        Spacer(modifier = Modifier.height(18.dp))
        OutlinedTextField(value = token, onValueChange = { token = it }, label = { Text("Reset token") }, modifier = Modifier.fillMaxWidth())
        if (devResetToken != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = {
                    clipboardManager.setText(AnnotatedString(devResetToken))
                    token = devResetToken
                    localError = ""
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Copy reset token")
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("New password") },
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility, contentDescription = null)
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = { Text("Confirm new password") },
            isError = confirmPassword.isNotBlank() && password != confirmPassword,
            visualTransformation = if (confirmVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { confirmVisible = !confirmVisible }) {
                    Icon(if (confirmVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility, contentDescription = null)
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(18.dp))
        Button(
            onClick = {
                val normalizedToken = token.trim()
                localError = when {
                    normalizedToken.isBlank() -> "Reset token is required"
                    password.length < 8 -> "Password must be at least 8 characters long"
                    password != confirmPassword -> "Passwords do not match"
                    else -> ""
                }
                if (localError.isNotBlank()) return@Button
                scope.launch {
                    if (appState.resetPassword(normalizedToken, password)) navController.popBackStack()
                }
            },
            enabled = !appState.loading,
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) { Text(if (appState.loading) "Saving..." else "Reset password") }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            localError.ifBlank { appState.message },
            color = if (localError.isNotBlank()) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
        )
        TextButton(onClick = { navController.popBackStack() }) { Text("Back to Login") }
    }
}
