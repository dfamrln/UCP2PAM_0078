package com.example.ternakku.view

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.R
import com.example.ternakku.modeldata.DetailHewan
import com.example.ternakku.modeldata.JenisHewan
import com.example.ternakku.modeldata.StatusHewan
import com.example.ternakku.modeldata.UIStateHewan
import com.example.ternakku.modeldata.pesanErrorHarga
import com.example.ternakku.modeldata.pesanErrorJenis
import com.example.ternakku.modeldata.pesanErrorNama
import com.example.ternakku.route.DestinasiEntry
import com.example.ternakku.viewmodel.EntryViewModel
import com.example.ternakku.viewmodel.PenyediaViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryHewanScreen(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EntryViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val pesanSukses = stringResource(R.string.sukses_tambah)
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

    // Tombol Back ditahan selama menyimpan agar request tidak terputus di tengah jalan.
    BackHandler(enabled = viewModel.sedangMenyimpan) {}

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TernakTopAppBar(
                title = stringResource(DestinasiEntry.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack,
                navigateUpEnabled = !viewModel.sedangMenyimpan,
                scrollBehavior = scrollBehavior
            )
        }
    ) { innerPadding ->
        EntryHewanBody(
            uiStateHewan = viewModel.uiStateHewan,
            onHewanValueChange = viewModel::updateUiState,
            onSaveClick = {
                coroutineScope.launch {
                    // Kembali ke daftar hanya jika server berhasil menyimpan.
                    if (viewModel.addHewan()) {
                        Toast.makeText(context, pesanSukses, Toast.LENGTH_SHORT).show()
                        navigateBack()
                    }
                }
            },
            sedangMenyimpan = viewModel.sedangMenyimpan,
            pesanError = viewModel.pesanError,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .fillMaxWidth()
        )
    }
}

/** Isi halaman tambah; dipakai ulang oleh HalamanEdit. */
@Composable
fun EntryHewanBody(
    uiStateHewan: UIStateHewan,
    onHewanValueChange: (DetailHewan) -> Unit,
    onSaveClick: () -> Unit,
    sedangMenyimpan: Boolean,
    pesanError: String?,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_large)),
        modifier = modifier.padding(dimensionResource(id = R.dimen.padding_medium))
    ) {
        FormInputHewan(
            detailHewan = uiStateHewan.detailHewan,
            onValueChange = onHewanValueChange,
            enabled = !sedangMenyimpan,
            modifier = Modifier.fillMaxWidth()
        )
        if (pesanError != null) {
            Text(text = pesanError, color = MaterialTheme.colorScheme.error)
        }
        TombolProses(
            teks = stringResource(R.string.btn_submit),
            loading = sedangMenyimpan,
            enabled = uiStateHewan.isEntryValid,
            onClick = onSaveClick
        )
    }
}

@Composable
fun FormInputHewan(
    detailHewan: DetailHewan,
    modifier: Modifier = Modifier,
    onValueChange: (DetailHewan) -> Unit = {},
    enabled: Boolean = true
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_medium))
    ) {
        OutlinedTextField(
            value = detailHewan.nama,
            onValueChange = { onValueChange(detailHewan.copy(nama = it)) },
            label = { Text(stringResource(R.string.nama)) },
            isError = detailHewan.pesanErrorNama() != null,
            supportingText = detailHewan.pesanErrorNama()?.let { { Text(it) } },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )
        DropdownJenis(
            jenis = detailHewan.jenis,
            onJenisChange = { onValueChange(detailHewan.copy(jenis = it)) },
            pesanError = detailHewan.pesanErrorJenis(),
            enabled = enabled
        )
        OutlinedTextField(
            value = detailHewan.harga,
            onValueChange = { onValueChange(detailHewan.copy(harga = it)) },
            label = { Text(stringResource(R.string.harga)) },
            isError = detailHewan.pesanErrorHarga() != null,
            supportingText = detailHewan.pesanErrorHarga()?.let { { Text(it) } },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done
            ),
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )
        FieldTanggalLahir(
            tanggal = detailHewan.tanggalLahir,
            onTanggalChange = { onValueChange(detailHewan.copy(tanggalLahir = it)) },
            enabled = enabled
        )
        DropdownStatus(
            status = detailHewan.status,
            onStatusChange = { onValueChange(detailHewan.copy(status = it)) },
            enabled = enabled
        )
        if (enabled) {
            Text(
                text = stringResource(R.string.required_field),
                modifier = Modifier.padding(start = dimensionResource(id = R.dimen.padding_medium))
            )
        }
        HorizontalDivider(
            thickness = dimensionResource(R.dimen.padding_small),
            modifier = Modifier.padding(bottom = dimensionResource(R.dimen.padding_medium))
        )
    }
}

/** Tanggal lahir hanya bisa diisi lewat DatePicker, sehingga formatnya pasti YYYY-MM-DD. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FieldTanggalLahir(
    tanggal: String?,
    onTanggalChange: (String?) -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    var tampilkanDialog by rememberSaveable { mutableStateOf(false) }

    Column(modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = if (tanggal == null) "" else formatTanggal(tanggal),
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = { Text(stringResource(R.string.tanggal_lahir)) },
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
            if (tanggal != null) {
                TextButton(onClick = { onTanggalChange(null) }, enabled = enabled) {
                    Text(stringResource(R.string.kosongkan))
                }
            }
            TextButton(onClick = { tampilkanDialog = true }, enabled = enabled) {
                Text(stringResource(R.string.pilih_tanggal))
            }
        }
    }

    if (tampilkanDialog) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = tanggalKeMillis(tanggal)
                // DatePicker hanya mendukung tahun dalam rentang ini.
                ?.takeIf { millisKeTanggal(it).take(4).toInt() in 1900..2100 }
        )
        DatePickerDialog(
            onDismissRequest = { tampilkanDialog = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let {
                            onTanggalChange(millisKeTanggal(it))
                        }
                        tampilkanDialog = false
                    }
                ) {
                    Text(stringResource(R.string.ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { tampilkanDialog = false }) {
                    Text(stringResource(R.string.batal))
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

/** Dropdown jenis hewan; pilihannya dikelompokkan: ternak besar, ternak kecil, unggas. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownJenis(
    jenis: String,
    onJenisChange: (String) -> Unit,
    pesanError: String?,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { if (enabled) expanded = it },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = jenis,
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = { Text(stringResource(R.string.jenis)) },
            placeholder = { Text(stringResource(R.string.pilih_jenis)) },
            isError = pesanError != null,
            supportingText = pesanError?.let { { Text(it) } },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            JenisHewan.perKelompok.forEach { (kelompok, daftarJenis) ->
                // Judul kelompok hanya label, tidak bisa dipilih.
                Text(
                    text = kelompok,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 4.dp)
                )
                daftarJenis.forEach { pilihan ->
                    DropdownMenuItem(
                        text = { Text(pilihan) },
                        onClick = {
                            onJenisChange(pilihan)
                            expanded = false
                        },
                        contentPadding = PaddingValues(start = 28.dp, end = 16.dp)
                    )
                }
            }
        }
    }
}

/** Pilihan status, hanya berisi nilai yang diterima server. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownStatus(
    status: String,
    onStatusChange: (String) -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { if (enabled) expanded = it },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = status.replaceFirstChar { it.uppercase() },
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = { Text(stringResource(R.string.status)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            StatusHewan.semua.forEach { pilihan ->
                DropdownMenuItem(
                    text = { Text(pilihan.replaceFirstChar { it.uppercase() }) },
                    onClick = {
                        onStatusChange(pilihan)
                        expanded = false
                    }
                )
            }
        }
    }
}
