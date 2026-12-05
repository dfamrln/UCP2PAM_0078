package com.example.ternakku.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.ternakku.data.model.StatusHewan
import com.example.ternakku.ui.viewmodel.HewanFilter

/** Search bar dan chip status. Komponen ini hanya menampilkan state dan meneruskan aksi. */
@Composable
fun HewanFilterBar(
    filter: HewanFilter,
    onQueryChange: (String) -> Unit,
    onStatusChange: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    // null mewakili pilihan "Semua".
    val pilihan = listOf(
        null to "Semua",
        StatusHewan.TERSEDIA to "Tersedia",
        StatusHewan.TERJUAL to "Terjual"
    )

    Column(modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
        OutlinedTextField(
            value = filter.query,
            onValueChange = onQueryChange,
            label = { Text("Cari nama atau jenis") },
            singleLine = true,
            trailingIcon = if (filter.query.isEmpty()) {
                null
            } else {
                { TextButton(onClick = { onQueryChange("") }) { Text("Hapus") } }
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            pilihan.forEach { (status, label) ->
                FilterChip(
                    selected = filter.status == status,
                    onClick = { onStatusChange(status) },
                    label = { Text(label) }
                )
            }
        }
    }
}
