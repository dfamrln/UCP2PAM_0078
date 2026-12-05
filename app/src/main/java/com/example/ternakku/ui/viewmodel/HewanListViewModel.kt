package com.example.ternakku.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.repository.ApiResult
import com.example.ternakku.data.repository.HewanRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed class HewanListUiState {
    data object Loading : HewanListUiState()

    data class Success(
        /** Semua data dari server. */
        val hewan: List<Hewan>,
        /** Data yang lolos pencarian dan filter; inilah yang ditampilkan. */
        val filteredHewan: List<Hewan> = hewan,
        val isRefreshing: Boolean = false,
        /** Terisi jika refresh gagal. Data lama tetap ditampilkan. */
        val refreshError: String? = null
    ) : HewanListUiState()

    data class Error(val message: String) : HewanListUiState()
}

/** Kriteria pencarian. status = null berarti "Semua". */
data class HewanFilter(
    val query: String = "",
    val status: String? = null
) {
    fun apply(list: List<Hewan>): List<Hewan> {
        val keyword = query.trim()
        return list.filter { hewan ->
            val cocokTeks = hewan.nama.contains(keyword, ignoreCase = true) ||
                hewan.jenis.contains(keyword, ignoreCase = true)
            val cocokStatus = status == null || hewan.status == status
            cocokTeks && cocokStatus
        }
    }
}

class HewanListViewModel(private val hewanRepository: HewanRepository) : ViewModel() {

    /** Hasil dari server, belum difilter. */
    private val _dataState = MutableStateFlow<HewanListUiState>(HewanListUiState.Loading)

    private val _filter = MutableStateFlow(HewanFilter())
    val filter: StateFlow<HewanFilter> = _filter.asStateFlow()

    // Dihitung ulang otomatis setiap data atau filter berubah, tanpa request ke server.
    val uiState: StateFlow<HewanListUiState> =
        combine(_dataState, _filter) { state, filter ->
            if (state is HewanListUiState.Success) {
                state.copy(filteredHewan = filter.apply(state.hewan))
            } else {
                state
            }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, HewanListUiState.Loading)

    private var loadJob: Job? = null

    fun onQueryChange(query: String) {
        _filter.update { it.copy(query = query) }
    }

    fun onStatusChange(status: String?) {
        _filter.update { it.copy(status = status) }
    }

    fun resetFilter() {
        _filter.value = HewanFilter()
    }

    /** Memuat data dari server. Dipakai untuk muat awal, refresh, dan coba lagi. */
    fun load() {
        // Request lama dibatalkan, agar hasil yang sudah usang (mis. sebelum hapus) tidak dipakai.
        loadJob?.cancel()

        val previous = _dataState.value
        _dataState.value = if (previous is HewanListUiState.Success) {
            previous.copy(isRefreshing = true, refreshError = null)
        } else {
            HewanListUiState.Loading
        }

        loadJob = viewModelScope.launch {
            _dataState.value = when (val result = hewanRepository.getAll()) {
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
