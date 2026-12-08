package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.ternakku.modeldata.DetailHewan
import com.example.ternakku.modeldata.UIStateHewan
import com.example.ternakku.modeldata.pesanErrorHarga
import com.example.ternakku.modeldata.pesanErrorJenis
import com.example.ternakku.modeldata.pesanErrorNama
import com.example.ternakku.modeldata.toRequestHewan
import com.example.ternakku.repositori.RepositoryHewan
import com.example.ternakku.repositori.toPesanError
import kotlinx.coroutines.CancellationException

class EntryViewModel(private val repositoryHewan: RepositoryHewan) : ViewModel() {

    var uiStateHewan by mutableStateOf(UIStateHewan())
        private set

    /** true selama request berjalan; tombol Simpan dinonaktifkan agar tidak terkirim dua kali. */
    var sedangMenyimpan by mutableStateOf(false)
        private set

    /** Pesan dari server jika gagal menyimpan. */
    var pesanError: String? by mutableStateOf(null)
        private set

    private fun validasiInput(uiState: DetailHewan = uiStateHewan.detailHewan): Boolean {
        return with(uiState) {
            nama.isNotBlank() && pesanErrorNama() == null &&
                jenis.isNotBlank() && pesanErrorJenis() == null &&
                harga.isNotBlank() && pesanErrorHarga() == null
        }
    }

    fun updateUiState(detailHewan: DetailHewan) {
        uiStateHewan =
            UIStateHewan(detailHewan = detailHewan, isEntryValid = validasiInput(detailHewan))
        pesanError = null
    }

    /** Mengembalikan true jika berhasil, agar halaman tahu kapan kembali ke daftar. */
    suspend fun addHewan(): Boolean {
        if (!validasiInput() || sedangMenyimpan) return false

        sedangMenyimpan = true
        pesanError = null
        return try {
            repositoryHewan.postDataHewan(uiStateHewan.detailHewan.toRequestHewan())
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            pesanError = e.toPesanError()
            false
        } finally {
            sedangMenyimpan = false
        }
    }
}
