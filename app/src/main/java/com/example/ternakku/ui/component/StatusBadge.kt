package com.example.ternakku.ui.component

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ternakku.data.model.StatusHewan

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
