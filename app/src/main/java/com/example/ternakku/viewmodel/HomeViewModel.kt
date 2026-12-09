package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.modeldata.JenisHewan
import com.example.ternakku.repositori.RepositoryHewan
import com.example.ternakku.repositori.toPesanError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

sealed interface StatusUiHewan {
    data class Success(val hewan: List<DataHewan> = listOf()) : StatusUiHewan
    data class Error(val pesan: String) : StatusUiHewan
    object Loading : StatusUiHewan
}

class HomeViewModel(private val repositoryHewan: RepositoryHewan) : ViewModel() {

    var listHewan: StatusUiHewan by mutableStateOf(StatusUiHewan.Loading)
        private set

    // ===== Search & filter (dilakukan di sisi klien, backend tidak punya endpoint search) =====

    var kataKunci by mutableStateOf("")
        private set

    /** null berarti "Semua". */
    var filterStatus: String? by mutableStateOf(null)
        private set

    /** Ternak Besar / Ternak Kecil / Unggas; null berarti "Semua". */
    var filterKelompok: String? by mutableStateOf(null)
        private set

    private var jobMuat: Job? = null

    /**
     * Mengambil data dari server. Tidak dipanggil di init, melainkan dari HalamanHome
     * setiap kali halaman tampil, agar data selalu sinkron setelah tambah/edit/hapus.
     */
    fun loadHewan() {
        // Request lama dibatalkan agar hasil yang sudah usang tidak menimpa yang baru.
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch {
            listHewan = StatusUiHewan.Loading
            listHewan = try {
                StatusUiHewan.Success(repositoryHewan.getDataHewan())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // 401/403: repository sudah menghapus token, PetaNavigasi pindah ke Login.
                StatusUiHewan.Error(e.toPesanError())
            }
        }
    }

    fun updateKataKunci(kata: String) {
        kataKunci = kata
    }

    fun updateFilterStatus(status: String?) {
        filterStatus = status
    }

    fun updateFilterKelompok(kelompok: String?) {
        filterKelompok = kelompok
    }

    fun resetFilter() {
        kataKunci = ""
        filterStatus = null
        filterKelompok = null
    }

    /** Hewan yang cocok dengan kata kunci (nama/jenis/kelompok), status, dan kelompok yang dipilih. */
    fun filterHewan(daftar: List<DataHewan>): List<DataHewan> {
        val kata = kataKunci.trim()
        return daftar.filter { hewan ->
            val kelompok = JenisHewan.kelompokDari(hewan.jenis)
            val cocokTeks = hewan.nama.contains(kata, ignoreCase = true) ||
                hewan.jenis.contains(kata, ignoreCase = true) ||
                (kelompok?.contains(kata, ignoreCase = true) == true)
            val cocokStatus = filterStatus == null || hewan.status == filterStatus
            val cocokKelompok = filterKelompok == null || kelompok == filterKelompok
            cocokTeks && cocokStatus && cocokKelompok
        }
    }
}
