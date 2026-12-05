package com.example.ternakku.ui.component

import java.text.NumberFormat
import java.util.Locale

/** Contoh: 1500000 menjadi "Rp 1.500.000" (spasi mengikuti data locale perangkat). */
fun formatRupiah(nilai: Int): String =
    NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"))
        .apply {
            minimumFractionDigits = 0
            maximumFractionDigits = 0
        }
        .format(nilai)
