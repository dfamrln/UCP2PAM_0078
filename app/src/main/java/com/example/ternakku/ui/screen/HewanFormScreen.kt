package com.example.ternakku.ui.screen

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ternakku.ui.component.AuthTextField
import com.example.ternakku.ui.component.LoadingButton
import com.example.ternakku.ui.component.MessageView
import com.example.ternakku.ui.component.StatusDropdown
import com.example.ternakku.ui.component.TanggalLahirField
import com.example.ternakku.ui.viewmodel.HewanForm
import com.example.ternakku.ui.viewmodel.HewanFormUiState
import com.example.ternakku.ui.viewmodel.HewanFormViewModel
import kotlinx.coroutines.Dispatchers

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanFormScreen(
    viewModel: HewanFormViewModel,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    // Main.immediate: isi TextField diperbarui seketika sehingga kursor tidak melompat.
    val uiState by viewModel.uiState.collectAsState(Dispatchers.Main.immediate)
    val context = LocalContext.current
    val isSaving = (uiState as? HewanFormUiState.Editing)?.isSaving == true

    LaunchedEffect(uiState) {
        val state = uiState
        if (state is HewanFormUiState.Saved) {
            Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
            onSaved()
        }
    }

    // Tombol Back ditahan selama menyimpan agar request tidak dibatalkan di tengah jalan.
    BackHandler(enabled = isSaving) {}

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (viewModel.isEdit) "Edit Hewan" else "Tambah Hewan") },
                navigationIcon = {
                    TextButton(onClick = onBack, enabled = !isSaving) { Text("Kembali") }
                }
            )
        }
    ) { innerPadding ->
        val modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)

        when (val state = uiState) {
            is HewanFormUiState.Editing ->
                HewanFormContent(
                    state = state,
                    onFormChange = viewModel::onFormChange,
                    onSave = viewModel::save,
                    modifier = modifier
                        .consumeWindowInsets(innerPadding)
                        .imePadding()
                )

            is HewanFormUiState.LoadError ->
                MessageView(
                    message = state.message,
                    buttonText = if (state.canRetry) "Coba Lagi" else "Kembali",
                    onClick = if (state.canRetry) viewModel::load else onBack,
                    modifier = Modifier.padding(innerPadding)
                )

            // Saved hanya sesaat sebelum kembali ke layar sebelumnya.
            HewanFormUiState.Loading, is HewanFormUiState.Saved ->
                Box(modifier, contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
        }
    }
}

@Composable
private fun HewanFormContent(
    state: HewanFormUiState.Editing,
    onFormChange: (HewanForm) -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    val form = state.form
    val enabled = !state.isSaving

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AuthTextField(
            value = form.nama,
            onValueChange = { onFormChange(form.copy(nama = it)) },
            label = "Nama",
            error = state.errors.nama,
            enabled = enabled
        )
        AuthTextField(
            value = form.jenis,
            onValueChange = { onFormChange(form.copy(jenis = it)) },
            label = "Jenis",
            error = state.errors.jenis,
            enabled = enabled
        )
        AuthTextField(
            value = form.harga,
            onValueChange = { onFormChange(form.copy(harga = it)) },
            label = "Harga (Rp)",
            error = state.errors.harga,
            enabled = enabled,
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Done
        )
        TanggalLahirField(
            tanggal = form.tanggalLahir,
            onTanggalChange = { onFormChange(form.copy(tanggalLahir = it)) },
            enabled = enabled
        )
        StatusDropdown(
            status = form.status,
            onStatusChange = { onFormChange(form.copy(status = it)) },
            enabled = enabled
        )

        state.submitError?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }
        LoadingButton(text = "Simpan", loading = state.isSaving, onClick = onSave)
    }
}
