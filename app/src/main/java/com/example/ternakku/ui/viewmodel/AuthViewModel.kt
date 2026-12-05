package com.example.ternakku.ui.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.repository.ApiResult
import com.example.ternakku.data.repository.AuthRepository
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Status login berdasarkan ada tidaknya token. */
enum class SessionState { Checking, LoggedIn, LoggedOut }

/** Status proses kirim form login/register. */
sealed class AuthUiState {
    data object Idle : AuthUiState()
    data object Loading : AuthUiState()
    data class Success(val message: String) : AuthUiState()
    data class Error(val message: String) : AuthUiState()
}

/** Pesan validasi per field. null berarti field valid. */
data class AuthFieldErrors(
    val username: String? = null,
    val email: String? = null,
    val password: String? = null
) {
    val isValid: Boolean
        get() = username == null && email == null && password == null
}

class AuthViewModel(private val authRepository: AuthRepository) : ViewModel() {

    val sessionState: StateFlow<SessionState> = authRepository.token
        .map { if (it.isNullOrBlank()) SessionState.LoggedOut else SessionState.LoggedIn }
        .stateIn(viewModelScope, SharingStarted.Eagerly, SessionState.Checking)

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _fieldErrors = MutableStateFlow(AuthFieldErrors())
    val fieldErrors: StateFlow<AuthFieldErrors> = _fieldErrors.asStateFlow()

    fun login(email: String, password: String) {
        if (_uiState.value == AuthUiState.Loading) return // cegah klik ganda

        val errors = AuthFieldErrors(
            email = validateEmail(email.trim()),
            password = if (password.isEmpty()) "Password wajib diisi" else null
        )
        _fieldErrors.value = errors
        if (!errors.isValid) return

        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            _uiState.value = when (val result = authRepository.login(email.trim(), password)) {
                // Tetap Loading: NavGraph berpindah layar begitu token tersimpan.
                is ApiResult.Success -> AuthUiState.Loading
                is ApiResult.Error -> AuthUiState.Error(result.message)
                is ApiResult.Unauthorized -> AuthUiState.Error(result.message)
            }
        }
    }

    fun register(username: String, email: String, password: String) {
        if (_uiState.value == AuthUiState.Loading) return

        val errors = AuthFieldErrors(
            username = validateUsername(username.trim()),
            email = validateEmail(email.trim()),
            password = if (password.length < 8) "Password minimal 8 karakter" else null
        )
        _fieldErrors.value = errors
        if (!errors.isValid) return

        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            val result = authRepository.register(username.trim(), email.trim(), password)
            _uiState.value = when (result) {
                is ApiResult.Success -> AuthUiState.Success(result.data)
                is ApiResult.Error -> AuthUiState.Error(result.message)
                is ApiResult.Unauthorized -> AuthUiState.Error(result.message)
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            try {
                authRepository.logout()
            } catch (e: IOException) {
                _uiState.value = AuthUiState.Error("Gagal menghapus sesi. Coba lagi.")
            }
        }
    }

    /** Menghapus pesan error saat user mengubah isian. */
    fun clearErrors() {
        _fieldErrors.value = AuthFieldErrors()
        _uiState.update { if (it is AuthUiState.Error) AuthUiState.Idle else it }
    }

    fun resetState() {
        _uiState.value = AuthUiState.Idle
    }

    private fun validateEmail(email: String): String? = when {
        email.isEmpty() -> "Email wajib diisi"
        !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "Format email tidak valid"
        else -> null
    }

    private fun validateUsername(username: String): String? = when {
        username.length < 3 -> "Username minimal 3 karakter"
        username.any { it.isWhitespace() } -> "Username tidak boleh mengandung spasi"
        else -> null
    }
}
