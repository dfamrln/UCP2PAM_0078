package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.repositori.RepositoryAuth
import java.io.IOException
import kotlinx.coroutines.launch

/** Status login berdasarkan ada tidaknya token yang tersimpan. */
enum class StatusSesi { Memeriksa, Masuk, Keluar }

/**
 * Memantau token di DataStore. Dipakai PetaNavigasi untuk menentukan halaman awal
 * dan untuk pindah ke Login saat logout atau saat token ditolak server (401/403).
 */
class SesiViewModel(private val repositoryAuth: RepositoryAuth) : ViewModel() {

    var statusSesi: StatusSesi by mutableStateOf(StatusSesi.Memeriksa)
        private set

    init {
        viewModelScope.launch {
            repositoryAuth.token.collect { token ->
                statusSesi = if (token.isNullOrBlank()) StatusSesi.Keluar else StatusSesi.Masuk
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            try {
                repositoryAuth.logout()
            } catch (e: IOException) {
                // Gagal menghapus file sesi: status tetap Masuk, user bisa mencoba lagi.
            }
        }
    }
}
