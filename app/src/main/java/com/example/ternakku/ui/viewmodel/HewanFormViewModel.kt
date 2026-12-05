package com.example.ternakku.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.model.StatusHewan
import com.example.ternakku.data.repository.ApiResult
import com.example.ternakku.data.repository.HewanRepository
import com.example.ternakku.navigation.Routes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Batas panjang mengikuti validasi backend.
private const val MAKS_NAMA = 100
private const val MAKS_JENIS = 50
private const val HTTP_NOT_FOUND = 404

/** Isi form apa adanya. harga disimpan sebagai teks karena berasal dari TextField. */
data class HewanForm(
    val nama: String = "",
    val jenis: String = "",
    val harga: String = "",
    /** Format YYYY-MM-DD, null jika dikosongkan. */
    val tanggalLahir: String? = null,
    val status: String = StatusHewan.TERSEDIA
)

/** Pesan validasi per field. null berarti field valid. */
data class HewanFormErrors(
    val nama: String? = null,
    val jenis: String? = null,
    val harga: String? = null
) {
    val isValid: Boolean
        get() = nama == null && jenis == null && harga == null
}

sealed class HewanFormUiState {
    /** Sedang mengambil data lama (mode edit). */
    data object Loading : HewanFormUiState()

    data class LoadError(val message: String, val canRetry: Boolean = true) : HewanFormUiState()

    data class Editing(
        val form: HewanForm = HewanForm(),
        val errors: HewanFormErrors = HewanFormErrors(),
        val isSaving: Boolean = false,
        val submitError: String? = null
    ) : HewanFormUiState()

    data class Saved(val message: String) : HewanFormUiState()
}

class HewanFormViewModel(
    savedStateHandle: SavedStateHandle,
    private val hewanRepository: HewanRepository
) : ViewModel() {

    // Tanpa id (atau -1) berarti mode tambah.
    private val hewanId: Int? = savedStateHandle.get<Int>(Routes.ARG_HEWAN_ID)?.takeIf { it > 0 }

    val isEdit: Boolean = hewanId != null

    private val _uiState = MutableStateFlow<HewanFormUiState>(
        if (isEdit) HewanFormUiState.Loading else HewanFormUiState.Editing()
    )
    val uiState: StateFlow<HewanFormUiState> = _uiState.asStateFlow()

    // Dimuat sekali di init agar isian user tidak tertimpa, misalnya saat layar diputar.
    init {
        load()
    }

    /** Mengambil data lama untuk mode edit. Juga dipakai tombol coba lagi. */
    fun load() {
        val id = hewanId ?: return
        _uiState.value = HewanFormUiState.Loading
        viewModelScope.launch {
            _uiState.value = when (val result = hewanRepository.getById(id)) {
                is ApiResult.Success -> HewanFormUiState.Editing(result.data.toForm())
                is ApiResult.Error -> HewanFormUiState.LoadError(
                    result.message,
                    canRetry = result.code != HTTP_NOT_FOUND
                )
                // 401/403: repository sudah menghapus token, NavGraph pindah ke Login.
                is ApiResult.Unauthorized -> HewanFormUiState.LoadError(result.message)
            }
        }
    }

    /** Dipanggil setiap user mengubah isian. Pesan error lama dihapus. */
    fun onFormChange(form: HewanForm) {
        val current = _uiState.value as? HewanFormUiState.Editing ?: return
        if (current.isSaving) return
        _uiState.value = HewanFormUiState.Editing(form)
    }

    fun save() {
        val current = _uiState.value as? HewanFormUiState.Editing ?: return
        if (current.isSaving) return // cegah terkirim dua kali

        val form = current.form
        val errors = validate(form)
        if (!errors.isValid) {
            _uiState.value = current.copy(errors = errors, submitError = null)
            return
        }

        val request = HewanRequest(
            nama = form.nama.trim(),
            jenis = form.jenis.trim(),
            tanggalLahir = form.tanggalLahir,
            harga = form.harga.trim().toInt(),
            status = form.status
        )
        _uiState.value = current.copy(errors = errors, isSaving = true, submitError = null)

        viewModelScope.launch {
            val id = hewanId
            val result = if (id == null) {
                hewanRepository.create(request)
            } else {
                hewanRepository.update(id, request)
            }
            _uiState.value = when (result) {
                is ApiResult.Success -> HewanFormUiState.Saved(
                    if (id == null) "Hewan berhasil ditambahkan" else "Hewan berhasil diperbarui"
                )
                is ApiResult.Error -> current.copy(isSaving = false, submitError = result.message)
                is ApiResult.Unauthorized ->
                    current.copy(isSaving = false, submitError = result.message)
            }
        }
    }

    private fun validate(form: HewanForm): HewanFormErrors {
        val nama = form.nama.trim()
        val jenis = form.jenis.trim()
        val harga = form.harga.trim()
        return HewanFormErrors(
            nama = when {
                nama.isEmpty() -> "Nama wajib diisi"
                nama.length > MAKS_NAMA -> "Nama maksimal $MAKS_NAMA karakter"
                else -> null
            },
            jenis = when {
                jenis.isEmpty() -> "Jenis wajib diisi"
                jenis.length > MAKS_JENIS -> "Jenis maksimal $MAKS_JENIS karakter"
                else -> null
            },
            harga = when {
                harga.isEmpty() -> "Harga wajib diisi"
                !harga.all { it in '0'..'9' } -> "Harga harus berupa angka bulat"
                harga.toIntOrNull() == null -> "Harga terlalu besar"
                harga.toInt() <= 0 -> "Harga harus lebih dari 0"
                else -> null
            }
        )
    }

    private fun Hewan.toForm() = HewanForm(
        nama = nama,
        jenis = jenis,
        harga = harga.toString(),
        tanggalLahir = tanggalLahir,
        status = status
    )
}
