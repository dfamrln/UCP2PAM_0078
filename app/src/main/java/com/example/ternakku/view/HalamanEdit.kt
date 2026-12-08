package com.example.ternakku.view

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.R
import com.example.ternakku.route.DestinasiEdit
import com.example.ternakku.viewmodel.EditViewModel
import com.example.ternakku.viewmodel.PenyediaViewModel
import com.example.ternakku.viewmodel.StatusUiEdit
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditHewanScreen(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EditViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val pesanSukses = stringResource(R.string.sukses_edit)

    BackHandler(enabled = viewModel.sedangMenyimpan) {}

    Scaffold(
        topBar = {
            TernakTopAppBar(
                title = stringResource(DestinasiEdit.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack,
                navigateUpEnabled = !viewModel.sedangMenyimpan
            )
        },
        modifier = modifier
    ) { innerPadding ->
        val modifierIsi = Modifier.padding(innerPadding)

        when (val status = viewModel.statusMuat) {
            is StatusUiEdit.Loading -> LoadingScreen(modifier = modifierIsi)

            is StatusUiEdit.Error -> ErrorScreen(
                pesan = status.pesan,
                // 404: data sudah dihapus, tidak ada gunanya mencoba lagi.
                retryAction = if (status.bisaCobaLagi) viewModel::muatHewan else navigateBack,
                teksTombol = stringResource(if (status.bisaCobaLagi) R.string.retry else R.string.back),
                modifier = modifierIsi
            )

            is StatusUiEdit.Success -> EntryHewanBody(
                uiStateHewan = viewModel.uiStateHewan,
                onHewanValueChange = viewModel::updateUiState,
                onSaveClick = {
                    coroutineScope.launch {
                        if (viewModel.editSatuHewan()) {
                            Toast.makeText(context, pesanSukses, Toast.LENGTH_SHORT).show()
                            navigateBack()
                        }
                    }
                },
                sedangMenyimpan = viewModel.sedangMenyimpan,
                pesanError = viewModel.pesanError,
                modifier = modifierIsi
                    .consumeWindowInsets(innerPadding)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .fillMaxWidth()
            )
        }
    }
}
