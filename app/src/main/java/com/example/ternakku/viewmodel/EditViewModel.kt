package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.DetailHewan
import com.example.ternakku.modeldata.UIStateHewan
import com.example.ternakku.modeldata.pesanErrorHarga
import com.example.ternakku.modeldata.pesanErrorJenis
import com.example.ternakku.modeldata.pesanErrorNama
import com.example.ternakku.modeldata.toRequestHewan
import com.example.ternakku.modeldata.toUiStateHewan
import com.example.ternakku.repositori.RepositoryHewan
import com.example.ternakku.repositori.kodeHttp
import com.example.ternakku.repositori.toPesanError
import com.example.ternakku.route.DestinasiEdit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/** Status saat mengambil data lama yang akan diedit. */
sealed interface StatusUiEdit {
    object Loading : StatusUiEdit
    object Success : StatusUiEdit
    data class Error(val pesan: String, val bisaCobaLagi: Boolean = true) : StatusUiEdit
}

class EditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryHewan: RepositoryHewan
) : ViewModel() {

    private val idHewan: Int = checkNotNull(savedStateHandle[DestinasiEdit.itemIdArg])

    var uiStateHewan by mutableStateOf(UIStateHewan())
        private set

    var statusMuat: StatusUiEdit by mutableStateOf(StatusUiEdit.Loading)
        private set

    var sedangMenyimpan by mutableStateOf(false)
        private set

    var pesanError: String? by mutableStateOf(null)
        private set

    // Dimuat sekali di init agar isian user tidak tertimpa, misalnya saat layar diputar.
    init {
        muatHewan()
    }

    /** Mengambil data lama untuk mengisi form. Juga dipakai tombol Coba Lagi. */
    fun muatHewan() {
        viewModelScope.launch {
            statusMuat = StatusUiEdit.Loading
            statusMuat = try {
                uiStateHewan = repositoryHewan.getSatuHewan(idHewan).toUiStateHewan(true)
                StatusUiEdit.Success
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                StatusUiEdit.Error(e.toPesanError(), bisaCobaLagi = e.kodeHttp() != 404)
            }
        }
    }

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

    /** Mengembalikan true jika berhasil, agar halaman tahu kapan kembali. */
    suspend fun editSatuHewan(): Boolean {
        if (!validasiInput() || sedangMenyimpan) return false

        sedangMenyimpan = true
        pesanError = null
        return try {
            repositoryHewan.editSatuHewan(idHewan, uiStateHewan.detailHewan.toRequestHewan())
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
