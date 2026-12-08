package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.DetailRegister
import com.example.ternakku.modeldata.UIStateRegister
import com.example.ternakku.modeldata.pesanErrorEmail
import com.example.ternakku.modeldata.pesanErrorPassword
import com.example.ternakku.modeldata.pesanErrorUsername
import com.example.ternakku.modeldata.toRequestRegister
import com.example.ternakku.repositori.RepositoryAuth
import com.example.ternakku.repositori.toPesanError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class RegisterViewModel(private val repositoryAuth: RepositoryAuth) : ViewModel() {

    var uiStateRegister by mutableStateOf(UIStateRegister())
        private set

    var statusRegister: StatusUiAuth by mutableStateOf(StatusUiAuth.Idle)
        private set

    private fun validasiInput(uiState: DetailRegister = uiStateRegister.detailRegister): Boolean {
        return with(uiState) {
            username.isNotBlank() && pesanErrorUsername(username) == null &&
                email.isNotBlank() && pesanErrorEmail(email) == null &&
                password.isNotEmpty() && pesanErrorPassword(password) == null
        }
    }

    fun updateUiState(detailRegister: DetailRegister) {
        uiStateRegister = UIStateRegister(
            detailRegister = detailRegister,
            isEntryValid = validasiInput(detailRegister)
        )
        if (statusRegister is StatusUiAuth.Error) statusRegister = StatusUiAuth.Idle
    }

    fun register() {
        if (!validasiInput() || statusRegister == StatusUiAuth.Loading) return

        statusRegister = StatusUiAuth.Loading
        viewModelScope.launch {
            statusRegister = try {
                val pesan = repositoryAuth.register(uiStateRegister.detailRegister.toRequestRegister())
                StatusUiAuth.Success(pesan)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                StatusUiAuth.Error(e.toPesanError())
            }
        }
    }

    /** Dipanggil layar setelah pesan sukses ditampilkan. */
    fun resetStatus() {
        statusRegister = StatusUiAuth.Idle
    }
}
