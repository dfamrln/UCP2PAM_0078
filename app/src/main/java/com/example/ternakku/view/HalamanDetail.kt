package com.example.ternakku.view

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.R
import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.modeldata.JenisHewan
import com.example.ternakku.route.DestinasiDetail
import com.example.ternakku.viewmodel.DetailViewModel
import com.example.ternakku.viewmodel.PenyediaViewModel
import com.example.ternakku.viewmodel.StatusUIDetail
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailHewanScreen(
    navigateToEditItem: (Int) -> Unit,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val pesanSukses = stringResource(R.string.sukses_hapus)
    val sedangMenghapus = viewModel.sedangMenghapus

    // Dijalankan setiap halaman ini tampil lagi, sehingga data terbaru setelah diedit.
    LaunchedEffect(Unit) { viewModel.getSatuHewan() }

    // Tombol Back ditahan selama menghapus agar request tidak terputus di tengah jalan.
    BackHandler(enabled = sedangMenghapus) {}

    Scaffold(
        topBar = {
            TernakTopAppBar(
                title = stringResource(DestinasiDetail.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack,
                navigateUpEnabled = !sedangMenghapus
            )
        },
        floatingActionButton = {
            val uiState = viewModel.statusUIDetail
            if (uiState is StatusUIDetail.Success && !sedangMenghapus) {
                FloatingActionButton(
                    onClick = { navigateToEditItem(uiState.satuHewan.id) },
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_large))
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = stringResource(R.string.update),
                    )
                }
            }
        },
        modifier = modifier
    ) { innerPadding ->
        BodyDetailDataHewan(
            statusUIDetail = viewModel.statusUIDetail,
            sedangMenghapus = sedangMenghapus,
            pesanErrorHapus = viewModel.pesanErrorHapus,
            onRetry = viewModel::getSatuHewan,
            onBack = navigateBack,
            onDelete = {
                coroutineScope.launch {
                    // Kembali ke daftar hanya jika server berhasil menghapus.
                    if (viewModel.hapusSatuHewan()) {
                        Toast.makeText(context, pesanSukses, Toast.LENGTH_SHORT).show()
                        navigateBack()
                    }
                }
            },
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Composable
private fun BodyDetailDataHewan(
    statusUIDetail: StatusUIDetail,
    sedangMenghapus: Boolean,
    pesanErrorHapus: String?,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var deleteConfirmationRequired by rememberSaveable { mutableStateOf(false) }

    when (statusUIDetail) {
        is StatusUIDetail.Loading -> LoadingScreen(modifier = modifier)

        is StatusUIDetail.Error -> ErrorScreen(
            pesan = statusUIDetail.pesan,
            // 404: data sudah tidak ada, jadi tombolnya kembali ke daftar.
            retryAction = if (statusUIDetail.bisaCobaLagi) onRetry else onBack,
            teksTombol = stringResource(
                if (statusUIDetail.bisaCobaLagi) R.string.retry else R.string.kembali_daftar
            ),
            modifier = modifier
        )

        is StatusUIDetail.Success -> Column(
            modifier = modifier
                .verticalScroll(rememberScrollState())
                .padding(dimensionResource(id = R.dimen.padding_medium)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_medium))
        ) {
            DetailDataHewan(
                hewan = statusUIDetail.satuHewan,
                modifier = Modifier.fillMaxWidth()
            )

            if (pesanErrorHapus != null) {
                Text(
                    text = pesanErrorHapus,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            OutlinedButton(
                onClick = { deleteConfirmationRequired = true },
                enabled = !sedangMenghapus,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (sedangMenghapus) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text(stringResource(R.string.delete))
                }
            }
        }
    }

    if (deleteConfirmationRequired && statusUIDetail is StatusUIDetail.Success) {
        DeleteConfirmationDialog(
            namaHewan = statusUIDetail.satuHewan.nama,
            onDeleteConfirm = {
                deleteConfirmationRequired = false
                onDelete()
            },
            onDeleteCancel = { deleteConfirmationRequired = false },
            modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_medium))
        )
    }
}

@Composable
fun DetailDataHewan(
    hewan: DataHewan,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(id = R.dimen.padding_medium)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_medium))
        ) {
            val barisModifier = Modifier.padding(
                horizontal = dimensionResource(id = R.dimen.padding_medium)
            )

            Row(modifier = barisModifier, verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.status1))
                Spacer(modifier = Modifier.weight(1f))
                StatusBadge(status = hewan.status)
            }
            BarisDetailData(R.string.nama1, hewan.nama, barisModifier)
            BarisDetailData(R.string.jenis1, hewan.jenis, barisModifier)
            JenisHewan.kelompokDari(hewan.jenis)?.let {
                BarisDetailData(R.string.kelompok, it, barisModifier)
            }
            BarisDetailData(R.string.tanggal_lahir1, formatTanggal(hewan.tanggalLahir), barisModifier)
            hitungUmur(hewan.tanggalLahir)?.let {
                BarisDetailData(R.string.umur, it, barisModifier)
            }
            BarisDetailData(R.string.harga1, formatRupiah(hewan.harga), barisModifier)
            BarisDetailData(R.string.dibuat, formatWaktu(hewan.createdAt), barisModifier)
            BarisDetailData(R.string.diperbarui, formatWaktu(hewan.updatedAt), barisModifier)
        }
    }
}

@Composable
private fun BarisDetailData(
    @StringRes labelResID: Int,
    itemDetail: String,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier) {
        Text(stringResource(labelResID))
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = itemDetail,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.End,
            modifier = Modifier.padding(start = dimensionResource(id = R.dimen.padding_small))
        )
    }
}

@Composable
private fun DeleteConfirmationDialog(
    namaHewan: String,
    onDeleteConfirm: () -> Unit,
    onDeleteCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    AlertDialog(
        onDismissRequest = { /* Do nothing */ },
        title = { Text(stringResource(R.string.attention)) },
        text = { Text("${stringResource(R.string.tanya)}\n\n$namaHewan") },
        modifier = modifier,
        dismissButton = {
            TextButton(onClick = onDeleteCancel) {
                Text(stringResource(R.string.no))
            }
        },
        confirmButton = {
            TextButton(onClick = onDeleteConfirm) {
                Text(stringResource(R.string.yes), color = MaterialTheme.colorScheme.error)
            }
        }
    )
}
