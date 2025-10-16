package com.example.pocketlibrary.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import com.example.pocketlibrary.auth.AuthManager
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers

@Composable
fun AuthScreen(onAuthSuccess: () -> Unit) {
    var isLogin by remember { mutableStateOf(true) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(if (isLogin) "Welcome back" else "Create account", style = MaterialTheme.typography.h5)
            Spacer(Modifier.height(12.dp))

            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
            if (!isLogin) {
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = displayName, onValueChange = { displayName = it }, label = { Text("Display name (optional)") }, modifier = Modifier.fillMaxWidth())
            }
            Spacer(Modifier.height(12.dp))
            if (error != null) {
                Text(text = error!!, color = MaterialTheme.colors.error)
                Spacer(Modifier.height(8.dp))
            }
            Button(onClick = {
                loading = true
                error = null
                scope.launch {
                    try {
                        if (isLogin) {
                            val res = AuthManager.loginEmail(email.trim(), password.trim())
                            if (res.isSuccess) {
                                onAuthSuccess()
                            } else {
                                error = res.exceptionOrNull()?.localizedMessage ?: "Login failed"
                            }
                        } else {
                            val res = AuthManager.registerEmail(email.trim(), password.trim(), displayName.ifBlank { null })
                            if (res.isSuccess) {
                                onAuthSuccess()
                            } else {
                                error = res.exceptionOrNull()?.localizedMessage ?: "Register failed"
                            }
                        }
                    } catch (e: Exception) {
                        error = e.localizedMessage ?: "Auth error"
                    } finally {
                        loading = false
                    }
                }
            }, enabled = !loading && email.isNotBlank() && password.length >= 6, modifier = Modifier.fillMaxWidth()) {
                Text(if (isLogin) "Login" else "Register")
            }
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = { isLogin = !isLogin }) {
                Text(if (isLogin) "Don't have an account? Sign up" else "Already have an account? Sign in")
            }

            Spacer(Modifier.height(12.dp))
            OutlinedButton(onClick = {
                // fallback anonymous
                loading = true
                scope.launch {
                    try {
                        AuthManager.signInAnonymouslyIfNeeded()
                        onAuthSuccess()
                    } catch (e: Exception) {
                        error = e.localizedMessage
                    } finally {
                        loading = false
                    }
                }
            }) {
                Text("Continue as guest")
            }
        }
    }
}
