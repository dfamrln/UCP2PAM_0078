package com.example.ternakku.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.ui.component.DetailRow
import com.example.ternakku.ui.component.LoadingButton
import com.example.ternakku.ui.component.MessageView
import com.example.ternakku.ui.component.StatusBadge
import com.example.ternakku.ui.component.formatRupiah
import com.example.ternakku.ui.component.formatTanggal
import com.example.ternakku.ui.component.formatWaktu
import com.example.ternakku.ui.component.hitungUmur
import com.example.ternakku.ui.viewmodel.HewanDetailUiState
import com.example.ternakku.ui.viewmodel.HewanDetailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanDetailScreen(
    viewModel: HewanDetailViewModel,
    onBack: () -> Unit,
    onEditClick: () -> Unit,
    onDeleted: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var tampilkanKonfirmasi by rememberSaveable { mutableStateOf(false) }
    val isDeleting = (uiState as? HewanDetailUiState.Success)?.isDeleting == true

    LaunchedEffect(Unit) { viewModel.load() }

    LaunchedEffect(uiState) {
        val state = uiState
        if (state is HewanDetailUiState.Deleted) onDeleted(state.message)
    }

    // Tombol Back ditahan selama menghapus agar request tidak dibatalkan di tengah jalan.
    BackHandler(enabled = isDeleting) {}

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Hewan") },
                navigationIcon = {
                    TextButton(onClick = onBack, enabled = !isDeleting) { Text("Kembali") }
                }
            )
        }
    ) { innerPadding ->
        val modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)

        when (val state = uiState) {
            is HewanDetailUiState.Success ->
                HewanDetailContent(
                    state = state,
                    onEditClick = onEditClick,
                    onDeleteClick = { tampilkanKonfirmasi = true },
                    modifier = modifier
                )

            is HewanDetailUiState.Error ->
                MessageView(
                    message = state.message,
                    buttonText = if (state.canRetry) "Coba Lagi" else "Kembali ke Daftar",
                    onClick = if (state.canRetry) viewModel::load else onBack,
                    modifier = Modifier.padding(innerPadding)
                )

            // Deleted hanya sesaat sebelum kembali ke daftar.
            HewanDetailUiState.Loading, is HewanDetailUiState.Deleted ->
                Box(modifier, contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
        }
    }

    val hewan = (uiState as? HewanDetailUiState.Success)?.hewan
    if (tampilkanKonfirmasi && hewan != null) {
        AlertDialog(
            onDismissRequest = { tampilkanKonfirmasi = false },
            title = { Text("Hapus hewan?") },
            text = { Text("Data \"${hewan.nama}\" akan dihapus permanen.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        tampilkanKonfirmasi = false
                        viewModel.delete()
                    }
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { tampilkanKonfirmasi = false }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun HewanDetailContent(
    state: HewanDetailUiState.Success,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hewan: Hewan = state.hewan

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(hewan.nama, style = MaterialTheme.typography.headlineMedium)
        StatusBadge(hewan.status)

        DetailRow("Nama", hewan.nama)
        DetailRow("Jenis", hewan.jenis)
        DetailRow("Tanggal lahir", formatTanggal(hewan.tanggalLahir))
        hitungUmur(hewan.tanggalLahir)?.let { DetailRow("Umur", it) }
        DetailRow("Harga", formatRupiah(hewan.harga))
        DetailRow("Dibuat", formatWaktu(hewan.createdAt))
        DetailRow("Diperbarui", formatWaktu(hewan.updatedAt))

        state.actionError?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        OutlinedButton(
            onClick = onEditClick,
            enabled = !state.isDeleting,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Edit")
        }
        if (state.isDeleting) {
            LoadingButton(text = "Hapus", loading = true, onClick = {})
        } else {
            Button(
                onClick = onDeleteClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Hapus")
            }
        }
    }
}
