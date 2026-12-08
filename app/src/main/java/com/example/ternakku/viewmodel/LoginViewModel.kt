package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.DetailLogin
import com.example.ternakku.modeldata.UIStateLogin
import com.example.ternakku.modeldata.pesanErrorEmail
import com.example.ternakku.modeldata.toRequestLogin
import com.example.ternakku.repositori.RepositoryAuth
import com.example.ternakku.repositori.toPesanError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/** Status proses kirim form login/register. */
sealed interface StatusUiAuth {
    object Idle : StatusUiAuth
    object Loading : StatusUiAuth
    data class Success(val pesan: String) : StatusUiAuth
    data class Error(val pesan: String) : StatusUiAuth
}

class LoginViewModel(private val repositoryAuth: RepositoryAuth) : ViewModel() {

    var uiStateLogin by mutableStateOf(UIStateLogin())
        private set

    var statusLogin: StatusUiAuth by mutableStateOf(StatusUiAuth.Idle)
        private set

    private fun validasiInput(uiState: DetailLogin = uiStateLogin.detailLogin): Boolean {
        return with(uiState) {
            email.isNotBlank() && pesanErrorEmail(email) == null && password.isNotEmpty()
        }
    }

    fun updateUiState(detailLogin: DetailLogin) {
        uiStateLogin =
            UIStateLogin(detailLogin = detailLogin, isEntryValid = validasiInput(detailLogin))
        // Pesan error lama dihapus begitu user mengubah isian.
        if (statusLogin is StatusUiAuth.Error) statusLogin = StatusUiAuth.Idle
    }

    fun login() {
        // Cegah klik ganda dan kirim data yang belum valid.
        if (!validasiInput() || statusLogin == StatusUiAuth.Loading) return

        statusLogin = StatusUiAuth.Loading
        viewModelScope.launch {
            statusLogin = try {
                repositoryAuth.login(uiStateLogin.detailLogin.toRequestLogin())
                // Token tersimpan -> SesiViewModel berubah -> PetaNavigasi pindah ke Home.
                StatusUiAuth.Success("Login berhasil")
            } catch (e: CancellationException) {
                throw e // pembatalan coroutine tidak boleh ditelan
            } catch (e: Exception) {
                StatusUiAuth.Error(e.toPesanError())
            }
        }
    }
}
