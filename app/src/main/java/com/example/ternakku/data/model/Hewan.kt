package com.example.ternakku.data.model

import com.google.gson.annotations.SerializedName

/** Data hewan yang diterima dari server. */
data class Hewan(
    val id: Int,
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String?,
    val harga: Int,
    val status: String,
    val createdAt: String?,
    val updatedAt: String?
)

/** Body untuk tambah (POST) dan ubah (PUT) hewan. Id dan timestamp diatur server. */
data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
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
