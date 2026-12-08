package com.example.ternakku.view

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.R
import com.example.ternakku.modeldata.DetailRegister
import com.example.ternakku.modeldata.UIStateRegister
import com.example.ternakku.modeldata.pesanErrorEmail
import com.example.ternakku.modeldata.pesanErrorPassword
import com.example.ternakku.modeldata.pesanErrorUsername
import com.example.ternakku.viewmodel.PenyediaViewModel
import com.example.ternakku.viewmodel.RegisterViewModel
import com.example.ternakku.viewmodel.StatusUiAuth

@Composable
fun RegisterScreen(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RegisterViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val context = LocalContext.current
    val silakanLogin = stringResource(R.string.silakan_login)
    val status = viewModel.statusRegister

    // Navigasi adalah efek samping, jadi dijalankan di LaunchedEffect, bukan saat komposisi.
    LaunchedEffect(status) {
        if (status is StatusUiAuth.Success) {
            Toast.makeText(context, "${status.pesan}. $silakanLogin", Toast.LENGTH_LONG).show()
            viewModel.resetStatus()
            navigateBack()
        }
    }

    Scaffold(modifier = modifier) { innerPadding ->
        RegisterBody(
            uiStateRegister = viewModel.uiStateRegister,
            statusRegister = status,
            onRegisterValueChange = viewModel::updateUiState,
            onRegisterClick = viewModel::register,
            onLoginClick = navigateBack,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
        )
    }
}

@Composable
fun RegisterBody(
    uiStateRegister: UIStateRegister,
    statusRegister: StatusUiAuth,
    onRegisterValueChange: (DetailRegister) -> Unit,
    onRegisterClick: () -> Unit,
    onLoginClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val detail = uiStateRegister.detailRegister
    val loading = statusRegister == StatusUiAuth.Loading

    Column(
        modifier = modifier.padding(dimensionResource(id = R.dimen.padding_extra_large)),
        verticalArrangement = Arrangement.spacedBy(
            dimensionResource(id = R.dimen.padding_small),
            Alignment.CenterVertically
        ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        JudulAuth(subjudul = stringResource(R.string.subjudul_register))

        OutlinedTextField(
            value = detail.username,
            onValueChange = { onRegisterValueChange(detail.copy(username = it)) },
            label = { Text(stringResource(R.string.username)) },
            isError = pesanErrorUsername(detail.username) != null,
            supportingText = pesanErrorUsername(detail.username)?.let { { Text(it) } },
            enabled = !loading,
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = detail.email,
            onValueChange = { onRegisterValueChange(detail.copy(email = it)) },
            label = { Text(stringResource(R.string.email)) },
            isError = pesanErrorEmail(detail.email) != null,
            supportingText = pesanErrorEmail(detail.email)?.let { { Text(it) } },
            enabled = !loading,
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier.fillMaxWidth()
        )
        FieldPassword(
            value = detail.password,
            onValueChange = { onRegisterValueChange(detail.copy(password = it)) },
            pesanError = pesanErrorPassword(detail.password),
            enabled = !loading
        )

        if (statusRegister is StatusUiAuth.Error) {
            Text(text = statusRegister.pesan, color = MaterialTheme.colorScheme.error)
        }

        TombolProses(
            teks = stringResource(R.string.btn_daftar),
            loading = loading,
            enabled = uiStateRegister.isEntryValid,
            onClick = onRegisterClick
        )
        TextButton(onClick = onLoginClick, enabled = !loading) {
            Text(stringResource(R.string.ke_login))
        }
    }
}
