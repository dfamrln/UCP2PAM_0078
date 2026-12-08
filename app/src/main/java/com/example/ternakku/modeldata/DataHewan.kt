package com.example.ternakku.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Data hewan yang diterima dari server (tabel Hewans di backend). */
@Serializable
data class DataHewan(
    val id: Int = 0,
    val nama: String,
    val jenis: String,
    @SerialName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Int,
    val status: String = StatusHewan.TERSEDIA,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

/**
 * Body untuk tambah (POST) dan ubah (PUT) hewan. Id dan waktu diatur server.
 * Sengaja tanpa nilai default: kotlinx.serialization tidak mengirim field yang
 * nilainya sama dengan default, padahal tanggal_lahir = null harus tetap terkirim
 * agar tanggal lahir bisa dikosongkan saat edit.
 */
@Serializable
data class RequestHewan(
    val nama: String,
    val jenis: String,
    @SerialName("tanggal_lahir")
    val tanggalLahir: String?,
    val harga: Int,
    val status: String
)

/** Nilai status yang diterima server. */
object StatusHewan {
    const val TERSEDIA = "tersedia"
    const val TERJUAL = "terjual"
    val semua = listOf(TERSEDIA, TERJUAL)
}

// Batas panjang mengikuti validasi backend.
const val MAKS_NAMA = 100
const val MAKS_JENIS = 50

/** State form tambah/edit hewan. */
data class UIStateHewan(
    val detailHewan: DetailHewan = DetailHewan(),
    val isEntryValid: Boolean = false
)

/** Isi form apa adanya. Harga berupa teks karena berasal dari TextField. */
data class DetailHewan(
    val id: Int = 0,
    val nama: String = "",
    val jenis: String = "",
    val harga: String = "",
    /** Format YYYY-MM-DD, null jika dikosongkan. */
    val tanggalLahir: String? = null,
    val status: String = StatusHewan.TERSEDIA
)

fun DetailHewan.toRequestHewan(): RequestHewan = RequestHewan(
    nama = nama.trim(),
    jenis = jenis.trim(),
    tanggalLahir = tanggalLahir,
    harga = harga.trim().toIntOrNull() ?: 0,
    status = status
)

fun DataHewan.toUiStateHewan(isEntryValid: Boolean = false): UIStateHewan = UIStateHewan(
    detailHewan = this.toDetailHewan(),
    isEntryValid = isEntryValid
)

fun DataHewan.toDetailHewan(): DetailHewan = DetailHewan(
    id = id,
    nama = nama,
    jenis = jenis,
    harga = harga.toString(),
    tanggalLahir = tanggalLahir,
    status = status
)

// Pesan error per field untuk ditampilkan di bawah TextField. null berarti tidak ada error.
// Field kosong tidak diberi pesan; tombol Simpan cukup dinonaktifkan.

fun DetailHewan.pesanErrorNama(): String? =
    if (nama.trim().length > MAKS_NAMA) "Nama maksimal $MAKS_NAMA karakter" else null

fun DetailHewan.pesanErrorJenis(): String? =
    if (jenis.trim().length > MAKS_JENIS) "Jenis maksimal $MAKS_JENIS karakter" else null

fun DetailHewan.pesanErrorHarga(): String? {
    val teks = harga.trim()
    return when {
        teks.isEmpty() -> null
        !teks.all { it in '0'..'9' } -> "Harga harus berupa angka bulat"
        teks.toIntOrNull() == null -> "Harga terlalu besar"
        teks.toInt() <= 0 -> "Harga harus lebih dari 0"
        else -> null
    }
}
