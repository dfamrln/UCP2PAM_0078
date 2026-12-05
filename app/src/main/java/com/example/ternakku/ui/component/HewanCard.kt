package com.example.ternakku.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ternakku.data.model.Hewan

@Composable
fun HewanCard(hewan: Hewan, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // weight: teks mengambil sisa lebar agar badge tidak terdorong keluar.
            Column(modifier = Modifier.weight(1f)) {
                Text(hewan.nama, style = MaterialTheme.typography.titleMedium)
                Text(hewan.jenis, style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = formatRupiah(hewan.harga),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            StatusBadge(hewan.status)
        }
    }
}
