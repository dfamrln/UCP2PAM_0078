package com.example.ternakku.ui.screen

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ternakku.ui.component.AuthLayout
import com.example.ternakku.ui.component.AuthTextField
import com.example.ternakku.ui.component.LoadingButton
import com.example.ternakku.ui.component.PasswordTextField
import com.example.ternakku.ui.viewmodel.AuthUiState
import com.example.ternakku.ui.viewmodel.AuthViewModel

@Composable
fun RegisterScreen(
    viewModel: AuthViewModel,
    onRegistered: (String) -> Unit,
    onLoginClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val errors by viewModel.fieldErrors.collectAsState()
    var username by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    val loading = uiState == AuthUiState.Loading

    // Navigasi adalah efek samping, jadi dijalankan di LaunchedEffect, bukan saat komposisi.
    LaunchedEffect(uiState) {
        val state = uiState
        if (state is AuthUiState.Success) {
            viewModel.resetState()
            onRegistered(state.message)
        }
    }

    AuthLayout(title = "Buat akun baru") {
        AuthTextField(
            value = username,
            onValueChange = { username = it; viewModel.clearErrors() },
            label = "Username",
            error = errors.username,
            enabled = !loading
        )
        AuthTextField(
            value = email,
            onValueChange = { email = it; viewModel.clearErrors() },
            label = "Email",
            error = errors.email,
            enabled = !loading,
            keyboardType = KeyboardType.Email
        )
        PasswordTextField(
            value = password,
            onValueChange = { password = it; viewModel.clearErrors() },
            error = errors.password,
            enabled = !loading
        )

        (uiState as? AuthUiState.Error)?.let {
            Text(text = it.message, color = MaterialTheme.colorScheme.error)
        }
        Spacer(Modifier.height(16.dp))

        LoadingButton(
            text = "Daftar",
            loading = loading,
            onClick = { viewModel.register(username, email, password) }
        )
        TextButton(onClick = onLoginClick, enabled = !loading) {
            Text("Sudah punya akun? Login")
        }
    }
}
