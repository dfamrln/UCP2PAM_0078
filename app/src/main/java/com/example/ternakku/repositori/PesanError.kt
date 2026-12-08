package com.example.ternakku.repositori

import com.example.ternakku.modeldata.ResponseError
import java.io.IOException
import java.net.SocketTimeoutException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import retrofit2.HttpException

private val jsonError = Json { ignoreUnknownKeys = true }

/** Mengubah exception dari Retrofit/OkHttp menjadi pesan yang bisa ditampilkan ke user. */
fun Throwable.toPesanError(): String = when (this) {
    is HttpException -> pesanDariServer(this)
    // SocketTimeoutException turunan IOException, jadi harus dicek lebih dulu.
    is SocketTimeoutException -> "Server terlalu lama merespons. Coba lagi."
    is IOException -> "Tidak dapat terhubung ke server. Periksa koneksi dan pastikan server menyala."
    is SerializationException -> "Respons server tidak dikenali."
    else -> "Terjadi kesalahan tak terduga."
}

/** Kode HTTP dari error server, atau null jika error bukan dari server (mis. tidak ada koneksi). */
fun Throwable.kodeHttp(): Int? = (this as? HttpException)?.code()

/** Mengambil field "message" dari body error, dengan pesan cadangan berdasarkan status code. */
private fun pesanDariServer(e: HttpException): String {
    val pesan = try {
        e.response()?.errorBody()?.string()
            ?.let { jsonError.decodeFromString(ResponseError.serializer(), it).message }
    } catch (ex: IOException) {
        null
    } catch (ex: IllegalArgumentException) {
        null // body bukan JSON (SerializationException turunan IllegalArgumentException)
    }
    if (!pesan.isNullOrBlank()) return pesan

    return when (e.code()) {
        400 -> "Data yang dikirim tidak valid."
        401, 403 -> "Akses ditolak. Silakan login kembali."
        404 -> "Data tidak ditemukan."
        409 -> "Email atau username sudah dipakai."
        in 500..599 -> "Server sedang bermasalah. Coba lagi nanti."
        else -> "Permintaan gagal (kode ${e.code()})."
    }
}
