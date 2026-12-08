package com.example.ternakku.view

import java.text.NumberFormat
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.GregorianCalendar
import java.util.Locale
import java.util.TimeZone

// java.time baru tersedia di API 26, sedangkan minSdk 24, jadi dipakai SimpleDateFormat.

private val localeIndonesia: Locale = Locale.forLanguageTag("id-ID")
private val zonaUtc: TimeZone = TimeZone.getTimeZone("UTC")

/** Contoh: 1500000 menjadi "Rp 1.500.000". */
fun formatRupiah(nilai: Int): String =
    NumberFormat.getCurrencyInstance(localeIndonesia)
        .apply {
            minimumFractionDigits = 0
            maximumFractionDigits = 0
        }
        .format(nilai)

private fun parseTanggal(teks: String, pola: String, zona: TimeZone): Date? =
    try {
        SimpleDateFormat(pola, Locale.US)
            .apply {
                timeZone = zona
                isLenient = false // tolak tanggal mustahil seperti 2024-02-31
            }
            .parse(teks)
    } catch (e: ParseException) {
        null
    }

/** "2024-03-15" menjadi "15 Maret 2024". Mengembalikan "-" jika kosong atau tidak valid. */
fun formatTanggal(tanggal: String?): String {
    val date = tanggal?.let { parseTanggal(it, "yyyy-MM-dd", TimeZone.getDefault()) }
        ?: return "-"
    return SimpleDateFormat("d MMMM yyyy", localeIndonesia).format(date)
}

/** Timestamp ISO dari server (UTC) diubah ke waktu perangkat, mis. "15 Maret 2024, 17:20". */
fun formatWaktu(iso: String?): String {
    val date = iso?.let { parseTanggal(it.take(19), "yyyy-MM-dd'T'HH:mm:ss", zonaUtc) }
        ?: return "-"
    return SimpleDateFormat("d MMMM yyyy, HH:mm", localeIndonesia).format(date)
}

/** Umur dari tanggal lahir. null jika tanggal kosong, tidak valid, atau di masa depan. */
fun hitungUmur(tanggalLahir: String?, hariIni: Calendar = Calendar.getInstance()): String? {
    val date = tanggalLahir?.let { parseTanggal(it, "yyyy-MM-dd", hariIni.timeZone) }
        ?: return null
    val lahir = GregorianCalendar(hariIni.timeZone).apply { time = date }
    if (lahir.after(hariIni)) return null

    var totalBulan =
        (hariIni.get(Calendar.YEAR) - lahir.get(Calendar.YEAR)) * 12 +
            (hariIni.get(Calendar.MONTH) - lahir.get(Calendar.MONTH))
    // Bulan berjalan belum genap jika tanggal hari ini belum mencapai tanggal lahir.
    if (hariIni.get(Calendar.DAY_OF_MONTH) < lahir.get(Calendar.DAY_OF_MONTH)) totalBulan--

    val tahun = totalBulan / 12
    val bulan = totalBulan % 12
    return when {
        totalBulan < 1 -> "Kurang dari 1 bulan"
        tahun == 0 -> "$bulan bulan"
        bulan == 0 -> "$tahun tahun"
        else -> "$tahun tahun $bulan bulan"
    }
}

// DatePicker Material 3 bekerja dengan milidetik pada tengah malam UTC.

/** "2024-03-15" menjadi milidetik UTC. null jika kosong atau tidak valid. */
fun tanggalKeMillis(tanggal: String?): Long? =
    tanggal?.let { parseTanggal(it, "yyyy-MM-dd", zonaUtc)?.time }

/** Milidetik UTC dari DatePicker menjadi format server "YYYY-MM-DD". */
fun millisKeTanggal(millis: Long): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US)
        .apply { timeZone = zonaUtc }
        .format(Date(millis))
