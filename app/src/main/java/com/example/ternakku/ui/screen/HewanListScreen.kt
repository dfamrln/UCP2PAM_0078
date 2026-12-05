package com.example.ternakku.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ternakku.ui.component.HewanCard
import com.example.ternakku.ui.component.HewanFilterBar
import com.example.ternakku.ui.component.MessageView
import com.example.ternakku.ui.viewmodel.HewanFilter
import com.example.ternakku.ui.viewmodel.HewanListUiState
import com.example.ternakku.ui.viewmodel.HewanListViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanListScreen(
    viewModel: HewanListViewModel,
    infoMessage: String?,
    onInfoShown: () -> Unit,
    onHewanClick: (Int) -> Unit,
    onLogout: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    // Main.immediate: isi search bar diperbarui seketika sehingga kursor tidak melompat.
    val filter by viewModel.filter.collectAsState(Dispatchers.Main.immediate)
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Dijalankan setiap layar ini dibuka lagi, sehingga data sinkron dengan server.
    LaunchedEffect(Unit) { viewModel.load() }

    // Pesan dari layar lain, misalnya setelah hewan dihapus.
    LaunchedEffect(infoMessage) {
        if (infoMessage != null) {
            snackbarHostState.showSnackbar(infoMessage)
            onInfoShown()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("TernakKU") },
                actions = {
                    TextButton(onClick = viewModel::load) { Text("Refresh") }
                    TextButton(onClick = onLogout) { Text("Logout") }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    // Sementara, sampai layar form dibuat.
                    scope.launch {
                        snackbarHostState.showSnackbar("Form tambah hewan belum tersedia")
                    }
                }
            ) {
                Text("+ Tambah")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        val modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)

        when (val state = uiState) {
            HewanListUiState.Loading ->
                Box(modifier, contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }

            is HewanListUiState.Error ->
                MessageView(
                    message = state.message,
                    buttonText = "Coba Lagi",
                    onClick = viewModel::load,
                    modifier = Modifier.padding(innerPadding)
                )

            is HewanListUiState.Success ->
                HewanListContent(
                    state = state,
                    filter = filter,
                    onQueryChange = viewModel::onQueryChange,
                    onStatusChange = viewModel::onStatusChange,
                    onResetFilter = viewModel::resetFilter,
                    onRefresh = viewModel::load,
                    onHewanClick = onHewanClick,
                    modifier = modifier
                )
        }
    }
}

@Composable
private fun HewanListContent(
    state: HewanListUiState.Success,
    filter: HewanFilter,
    onQueryChange: (String) -> Unit,
    onStatusChange: (String?) -> Unit,
    onResetFilter: () -> Unit,
    onRefresh: () -> Unit,
    onHewanClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier) {
        if (state.isRefreshing) {
            LinearProgressIndicator(Modifier.fillMaxWidth())
        }
        state.refreshError?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        if (state.hewan.isEmpty()) {
            MessageView(
                message = "Belum ada data hewan.",
                buttonText = "Muat Ulang",
                onClick = onRefresh
            )
            return@Column
        }

        HewanFilterBar(filter, onQueryChange, onStatusChange)

        if (state.filteredHewan.isEmpty()) {
            MessageView(
                message = "Tidak ada hewan yang cocok dengan pencarian.",
                buttonText = "Reset Filter",
                onClick = onResetFilter
            )
        } else {
            LazyColumn(
                // Jarak bawah agar kartu terakhir tidak tertutup FAB.
                contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.filteredHewan, key = { it.id }) { hewan ->
                    HewanCard(hewan, onClick = { onHewanClick(hewan.id) })
                }
            }
        }
    }
}
