package com.example.ternakku.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.repository.ApiResult
import com.example.ternakku.data.repository.HewanRepository
import com.example.ternakku.navigation.Routes
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private const val HTTP_NOT_FOUND = 404

sealed class HewanDetailUiState {
    data object Loading : HewanDetailUiState()

    data class Success(
        val hewan: Hewan,
        val isDeleting: Boolean = false,
        /** Pesan jika hapus atau muat ulang gagal. Data tetap ditampilkan. */
        val actionError: String? = null
    ) : HewanDetailUiState()

    /** canRetry = false untuk 404, karena mencoba lagi tidak akan mengubah hasil. */
    data class Error(val message: String, val canRetry: Boolean = true) : HewanDetailUiState()

    data class Deleted(val message: String) : HewanDetailUiState()
}

class HewanDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val hewanRepository: HewanRepository
) : ViewModel() {

    // Diisi Navigation Compose dari argumen route.
    private val hewanId: Int = checkNotNull(savedStateHandle[Routes.ARG_HEWAN_ID])

    private val _uiState = MutableStateFlow<HewanDetailUiState>(HewanDetailUiState.Loading)
    val uiState: StateFlow<HewanDetailUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    fun load() {
        val previous = _uiState.value
        // Jangan menimpa proses hapus, misalnya saat layar diputar.
        if (previous is HewanDetailUiState.Deleted) return
        if (previous is HewanDetailUiState.Success && previous.isDeleting) return

        loadJob?.cancel()
        if (previous !is HewanDetailUiState.Success) _uiState.value = HewanDetailUiState.Loading

        loadJob = viewModelScope.launch {
            _uiState.value = when (val result = hewanRepository.getById(hewanId)) {
                is ApiResult.Success -> HewanDetailUiState.Success(result.data)
                is ApiResult.Error -> when {
                    result.code == HTTP_NOT_FOUND ->
                        HewanDetailUiState.Error(result.message, canRetry = false)
                    previous is HewanDetailUiState.Success ->
                        previous.copy(actionError = result.message)
                    else -> HewanDetailUiState.Error(result.message)
                }
                // 401/403: repository sudah menghapus token, NavGraph pindah ke Login.
                is ApiResult.Unauthorized -> HewanDetailUiState.Error(result.message)
            }
        }
    }

    fun delete() {
        val current = _uiState.value as? HewanDetailUiState.Success ?: return
        if (current.isDeleting) return

        loadJob?.cancel()
        _uiState.value = current.copy(isDeleting = true, actionError = null)

        viewModelScope.launch {
            _uiState.value = when (val result = hewanRepository.delete(hewanId)) {
                is ApiResult.Success -> HewanDetailUiState.Deleted(result.data)
                is ApiResult.Error -> if (result.code == HTTP_NOT_FOUND) {
                    HewanDetailUiState.Error(result.message, canRetry = false)
                } else {
                    current.copy(isDeleting = false, actionError = result.message)
                }
                is ApiResult.Unauthorized -> HewanDetailUiState.Error(result.message)
            }
        }
    }
}
