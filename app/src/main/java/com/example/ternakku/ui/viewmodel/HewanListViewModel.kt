package com.example.ternakku.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.repository.ApiResult
import com.example.ternakku.data.repository.HewanRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class HewanListUiState {
    data object Loading : HewanListUiState()

    data class Success(
        val hewan: List<Hewan>,
        val isRefreshing: Boolean = false,
        /** Terisi jika refresh gagal. Data lama tetap ditampilkan. */
        val refreshError: String? = null
    ) : HewanListUiState()

    data class Error(val message: String) : HewanListUiState()
}

class HewanListViewModel(private val hewanRepository: HewanRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<HewanListUiState>(HewanListUiState.Loading)
    val uiState: StateFlow<HewanListUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    /** Memuat data dari server. Dipakai untuk muat awal, refresh, dan coba lagi. */
    fun load() {
        if (loadJob?.isActive == true) return // cegah request ganda

        val previous = _uiState.value
        _uiState.value = if (previous is HewanListUiState.Success) {
            previous.copy(isRefreshing = true, refreshError = null)
        } else {
            HewanListUiState.Loading
        }

        loadJob = viewModelScope.launch {
            _uiState.value = when (val result = hewanRepository.getAll()) {
                is ApiResult.Success -> HewanListUiState.Success(result.data)
                is ApiResult.Error -> if (previous is HewanListUiState.Success) {
                    previous.copy(isRefreshing = false, refreshError = result.message)
                } else {
                    HewanListUiState.Error(result.message)
                }
                // 401/403: repository sudah menghapus token, NavGraph pindah ke Login.
                is ApiResult.Unauthorized -> HewanListUiState.Error(result.message)
            }
        }
    }
}
