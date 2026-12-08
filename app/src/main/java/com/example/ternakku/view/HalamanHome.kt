package com.example.ternakku.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.R
import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.modeldata.StatusHewan
import com.example.ternakku.route.DestinasiHome
import com.example.ternakku.viewmodel.HomeViewModel
import com.example.ternakku.viewmodel.PenyediaViewModel
import com.example.ternakku.viewmodel.StatusUiHewan

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navigateToItemEntry: () -> Unit,
    navigateToItemDetail: (Int) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    var konfirmasiLogout by rememberSaveable { mutableStateOf(false) }

    // Dijalankan setiap halaman ini tampil lagi (setelah tambah/edit/hapus),
    // sehingga data selalu sinkron dengan server.
    LaunchedEffect(Unit) { viewModel.loadHewan() }

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TernakTopAppBar(
                title = stringResource(DestinasiHome.titleRes),
                canNavigateBack = false,
                scrollBehavior = scrollBehavior,
                actions = {
                    IconButton(onClick = viewModel::loadHewan) {
                        Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.refresh))
                    }
                    IconButton(onClick = { konfirmasiLogout = true }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = stringResource(R.string.logout)
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = navigateToItemEntry,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_large))
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.entry_hewan)
                )
            }
        },
    ) { innerPadding ->
        HomeBody(
            statusUiHewan = viewModel.listHewan,
            kataKunci = viewModel.kataKunci,
            filterStatus = viewModel.filterStatus,
            onKataKunciChange = viewModel::updateKataKunci,
            onFilterStatusChange = viewModel::updateFilterStatus,
            onResetFilter = viewModel::resetFilter,
            filterHewan = viewModel::filterHewan,
            onHewanClick = navigateToItemDetail,
            retryAction = viewModel::loadHewan,
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        )
    }

    if (konfirmasiLogout) {
        AlertDialog(
            onDismissRequest = { konfirmasiLogout = false },
            title = { Text(stringResource(R.string.logout)) },
            text = { Text(stringResource(R.string.konfirmasi_logout)) },
            dismissButton = {
                TextButton(onClick = { konfirmasiLogout = false }) {
                    Text(stringResource(R.string.no))
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        konfirmasiLogout = false
                        onLogout()
                    }
                ) {
                    Text(stringResource(R.string.yes))
                }
            }
        )
    }
}

@Composable
fun HomeBody(
    statusUiHewan: StatusUiHewan,
    kataKunci: String,
    filterStatus: String?,
    onKataKunciChange: (String) -> Unit,
    onFilterStatusChange: (String?) -> Unit,
    onResetFilter: () -> Unit,
    filterHewan: (List<DataHewan>) -> List<DataHewan>,
    onHewanClick: (Int) -> Unit,
    retryAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        when (statusUiHewan) {
            is StatusUiHewan.Loading -> LoadingScreen()
            is StatusUiHewan.Error -> ErrorScreen(
                pesan = statusUiHewan.pesan,
                retryAction = retryAction
            )
            is StatusUiHewan.Success -> {
                if (statusUiHewan.hewan.isEmpty()) {
                    PesanTengah(pesan = stringResource(R.string.deskripsi_no_item))
                } else {
                    FilterHewan(
                        kataKunci = kataKunci,
                        filterStatus = filterStatus,
                        onKataKunciChange = onKataKunciChange,
                        onFilterStatusChange = onFilterStatusChange
                    )
                    val hewanTampil = filterHewan(statusUiHewan.hewan)
                    if (hewanTampil.isEmpty()) {
                        PesanTengah(
                            pesan = stringResource(R.string.tidak_cocok),
                            teksTombol = stringResource(R.string.reset_filter),
                            onTombolClick = onResetFilter
                        )
                    } else {
                        DaftarHewan(
                            itemHewan = hewanTampil,
                            onHewanClick = { onHewanClick(it.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LoadingScreen(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
fun ErrorScreen(
    pesan: String,
    retryAction: () -> Unit,
    modifier: Modifier = Modifier,
    teksTombol: String = stringResource(R.string.retry)
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(dimensionResource(id = R.dimen.padding_large)),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_connection_error),
            contentDescription = ""
        )
        Text(
            text = pesan,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_medium))
        )
        Button(onClick = retryAction) {
            Text(teksTombol)
        }
    }
}

/** Pesan di tengah layar, misalnya saat data kosong, dengan tombol opsional. */
@Composable
fun PesanTengah(
    pesan: String,
    modifier: Modifier = Modifier,
    teksTombol: String? = null,
    onTombolClick: () -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(dimensionResource(id = R.dimen.padding_large)),
        verticalArrangement = Arrangement.spacedBy(
            dimensionResource(id = R.dimen.padding_medium),
            Alignment.CenterVertically
        ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(pesan, textAlign = TextAlign.Center)
        if (teksTombol != null) {
            Button(onClick = onTombolClick) { Text(teksTombol) }
        }
    }
}

/** Search bar dan chip status. Pencarian dilakukan di HomeViewModel (sisi klien). */
@Composable
fun FilterHewan(
    kataKunci: String,
    filterStatus: String?,
    onKataKunciChange: (String) -> Unit,
    onFilterStatusChange: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    // null mewakili pilihan "Semua".
    val pilihan = listOf(
        null to stringResource(R.string.semua),
        StatusHewan.TERSEDIA to stringResource(R.string.tersedia),
        StatusHewan.TERJUAL to stringResource(R.string.terjual)
    )

    Column(
        modifier = modifier.padding(
            horizontal = dimensionResource(id = R.dimen.padding_medium),
            vertical = 4.dp
        )
    ) {
        OutlinedTextField(
            value = kataKunci,
            onValueChange = onKataKunciChange,
            label = { Text(stringResource(R.string.cari)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = if (kataKunci.isEmpty()) {
                null
            } else {
                {
                    IconButton(onClick = { onKataKunciChange("") }) {
                        Icon(
                            Icons.Default.Clear,
                            contentDescription = stringResource(R.string.hapus_pencarian)
                        )
                    }
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_small))) {
            pilihan.forEach { (status, label) ->
                FilterChip(
                    selected = filterStatus == status,
                    onClick = { onFilterStatusChange(status) },
                    label = { Text(label) }
                )
            }
        }
    }
}

@Composable
fun DaftarHewan(
    itemHewan: List<DataHewan>,
    onHewanClick: (DataHewan) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        // Jarak bawah agar kartu terakhir tidak tertutup tombol tambah.
        contentPadding = PaddingValues(bottom = 96.dp)
    ) {
        items(items = itemHewan, key = { it.id }) { hewan ->
            ItemHewan(
                hewan = hewan,
                modifier = Modifier
                    .padding(dimensionResource(id = R.dimen.padding_small))
                    .clickable { onHewanClick(hewan) }
            )
        }
    }
}

@Composable
fun ItemHewan(
    hewan: DataHewan,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_large)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_small))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // weight: nama mengambil sisa lebar agar badge tidak terdorong keluar.
                Text(
                    text = hewan.nama,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f)
                )
                StatusBadge(status = hewan.status)
            }
            Text(
                text = hewan.jenis,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = formatRupiah(hewan.harga),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

private val WarnaTersedia = Color(0xFF2E7D32) // hijau
private val WarnaTerjual = Color(0xFFC62828) // merah

/** Label status hewan: hijau untuk tersedia, merah untuk terjual. */
@Composable
fun StatusBadge(status: String, modifier: Modifier = Modifier) {
    val warna = if (status == StatusHewan.TERJUAL) WarnaTerjual else WarnaTersedia

    Surface(
        color = warna,
        contentColor = Color.White,
        shape = RoundedCornerShape(50),
        modifier = modifier
    ) {
        Text(
            text = status.replaceFirstChar { it.uppercase() },
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}
