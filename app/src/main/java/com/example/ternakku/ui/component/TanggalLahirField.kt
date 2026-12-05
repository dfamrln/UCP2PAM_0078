package com.example.ternakku.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

/** Tanggal lahir hanya bisa diisi lewat DatePicker, sehingga formatnya pasti benar. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TanggalLahirField(
    tanggal: String?,
    onTanggalChange: (String?) -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    var showDialog by rememberSaveable { mutableStateOf(false) }

    Column(modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = if (tanggal == null) "" else formatTanggal(tanggal),
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = { Text("Tanggal lahir (opsional)") },
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
            if (tanggal != null) {
                TextButton(onClick = { onTanggalChange(null) }, enabled = enabled) {
                    Text("Kosongkan")
                }
            }
            TextButton(onClick = { showDialog = true }, enabled = enabled) {
                Text("Pilih Tanggal")
            }
        }
    }

    if (showDialog) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = tanggalKeMillis(tanggal)
                // DatePicker hanya mendukung tahun dalam rentang ini.
                ?.takeIf { millisKeTanggal(it).take(4).toInt() in 1900..2100 }
        )
        DatePickerDialog(
            onDismissRequest = { showDialog = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let {
                            onTanggalChange(millisKeTanggal(it))
                        }
                        showDialog = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Batal") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}
