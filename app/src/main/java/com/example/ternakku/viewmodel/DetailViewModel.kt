package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.repositori.RepositoryHewan
import com.example.ternakku.repositori.kodeHttp
import com.example.ternakku.repositori.toPesanError
import com.example.ternakku.route.DestinasiDetail
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

sealed interface StatusUIDetail {
    data class Success(val satuHewan: DataHewan) : StatusUIDetail

    /** bisaCobaLagi = false untuk 404, karena mencoba lagi tidak akan mengubah hasil. */
    data class Error(val pesan: String, val bisaCobaLagi: Boolean = true) : StatusUIDetail
    object Loading : StatusUIDetail
}

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryHewan: RepositoryHewan
) : ViewModel() {

    // Diisi Navigation Compose dari argumen route detail_hewan/{idHewan}.
    private val idHewan: Int = checkNotNull(savedStateHandle[DestinasiDetail.itemIdArg])

    var statusUIDetail: StatusUIDetail by mutableStateOf(StatusUIDetail.Loading)
        private set

    var sedangMenghapus by mutableStateOf(false)
        private set

    var pesanErrorHapus: String? by mutableStateOf(null)
        private set

    private var jobMuat: Job? = null

    /** Dipanggil HalamanDetail setiap kali tampil, sehingga data terbaru setelah edit. */
    fun getSatuHewan() {
        if (sedangMenghapus) return
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch {
            statusUIDetail = StatusUIDetail.Loading
            statusUIDetail = try {
                StatusUIDetail.Success(satuHewan = repositoryHewan.getSatuHewan(idHewan))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                StatusUIDetail.Error(e.toPesanError(), bisaCobaLagi = e.kodeHttp() != 404)
            }
        }
    }

    /** Mengembalikan true jika berhasil, agar halaman tahu kapan kembali ke daftar. */
    suspend fun hapusSatuHewan(): Boolean {
        if (sedangMenghapus) return false

        jobMuat?.cancel()
        sedangMenghapus = true
        pesanErrorHapus = null
        return try {
            repositoryHewan.hapusSatuHewan(idHewan)
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            pesanErrorHapus = e.toPesanError()
            false
        } finally {
            sedangMenghapus = false
        }
    }
}
