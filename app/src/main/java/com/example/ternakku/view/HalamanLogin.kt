package com.example.ternakku.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.R
import com.example.ternakku.modeldata.DetailLogin
import com.example.ternakku.modeldata.UIStateLogin
import com.example.ternakku.modeldata.pesanErrorEmail
import com.example.ternakku.viewmodel.LoginViewModel
import com.example.ternakku.viewmodel.PenyediaViewModel
import com.example.ternakku.viewmodel.StatusUiAuth

@Composable
fun LoginScreen(
    navigateToRegister: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    Scaffold(modifier = modifier) { innerPadding ->
        LoginBody(
            uiStateLogin = viewModel.uiStateLogin,
            statusLogin = viewModel.statusLogin,
            onLoginValueChange = viewModel::updateUiState,
            onLoginClick = viewModel::login,
            onRegisterClick = navigateToRegister,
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
fun LoginBody(
    uiStateLogin: UIStateLogin,
    statusLogin: StatusUiAuth,
    onLoginValueChange: (DetailLogin) -> Unit,
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val detail = uiStateLogin.detailLogin
    // Success tetap dianggap loading sampai PetaNavigasi pindah ke Home.
    val loading = statusLogin == StatusUiAuth.Loading || statusLogin is StatusUiAuth.Success

    Column(
        modifier = modifier.padding(dimensionResource(id = R.dimen.padding_extra_large)),
        verticalArrangement = Arrangement.spacedBy(
            dimensionResource(id = R.dimen.padding_small),
            Alignment.CenterVertically
        ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        JudulAuth(subjudul = stringResource(R.string.subjudul_login))

        OutlinedTextField(
            value = detail.email,
            onValueChange = { onLoginValueChange(detail.copy(email = it)) },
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
            onValueChange = { onLoginValueChange(detail.copy(password = it)) },
            pesanError = null,
            enabled = !loading
        )

        if (statusLogin is StatusUiAuth.Error) {
            Text(text = statusLogin.pesan, color = MaterialTheme.colorScheme.error)
        }

        TombolProses(
            teks = stringResource(R.string.btn_login),
            loading = loading,
            enabled = uiStateLogin.isEntryValid,
            onClick = onLoginClick
        )
        TextButton(onClick = onRegisterClick, enabled = !loading) {
            Text(stringResource(R.string.ke_register))
        }
    }
}

/** Judul aplikasi di atas form login & register. */
@Composable
fun JudulAuth(subjudul: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineLarge)
        Text(subjudul, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(dimensionResource(id = R.dimen.padding_large)))
    }
}

/** TextField password dengan tombol tampilkan/sembunyikan. */
@Composable
fun FieldPassword(
    value: String,
    onValueChange: (String) -> Unit,
    pesanError: String?,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    var terlihat by rememberSaveable { mutableStateOf(false) }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(stringResource(R.string.password)) },
        isError = pesanError != null,
        supportingText = pesanError?.let { { Text(it) } },
        enabled = enabled,
        singleLine = true,
        visualTransformation = if (terlihat) {
            VisualTransformation.None
        } else {
            PasswordVisualTransformation()
        },
        trailingIcon = {
            TextButton(onClick = { terlihat = !terlihat }) {
                Text(stringResource(if (terlihat) R.string.sembunyi else R.string.lihat))
            }
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done
        ),
        modifier = modifier.fillMaxWidth()
    )
}

/** Tombol yang menampilkan indikator dan tidak bisa diklik selama proses berjalan. */
@Composable
fun TombolProses(
    teks: String,
    loading: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        shape = MaterialTheme.shapes.small,
        modifier = modifier.fillMaxWidth()
    ) {
        if (loading) {
            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
        } else {
            Text(teks)
        }
    }
}
