package com.example.ternakku.data.repository

import com.example.ternakku.data.model.ErrorResponse
import com.google.gson.Gson
import com.google.gson.JsonParseException
import com.google.gson.stream.MalformedJsonException
import java.io.IOException
import java.net.SocketTimeoutException
import kotlin.coroutines.cancellation.CancellationException
import retrofit2.Response

private const val PESAN_RESPONS_TIDAK_DIKENALI = "Respons server tidak dikenali."

/** Menjalankan satu request dan mengubah semua kemungkinan kegagalan menjadi ApiResult. */
internal suspend fun <T> safeApiCall(call: suspend () -> Response<T>): ApiResult<T> {
    return try {
        val response = call()
        val body = response.body()
        when {
            !response.isSuccessful ->
                ApiResult.Error(readErrorMessage(response), response.code())
            body == null ->
                ApiResult.Error(PESAN_RESPONS_TIDAK_DIKENALI, response.code())
            else ->
                ApiResult.Success(body)
        }
    } catch (e: CancellationException) {
        throw e // pembatalan coroutine tidak boleh ditelan
    } catch (e: SocketTimeoutException) {
        ApiResult.Error("Server terlalu lama merespons. Coba lagi.")
    } catch (e: MalformedJsonException) {
        ApiResult.Error(PESAN_RESPONS_TIDAK_DIKENALI) // harus sebelum IOException
    } catch (e: IOException) {
        ApiResult.Error("Tidak dapat terhubung ke server. Periksa koneksi dan pastikan server menyala.")
    } catch (e: JsonParseException) {
        ApiResult.Error(PESAN_RESPONS_TIDAK_DIKENALI)
    } catch (e: Exception) {
        ApiResult.Error("Terjadi kesalahan tak terduga.")
    }
}

/** Mengambil field "message" dari body error, dengan pesan cadangan berdasarkan status code. */
private fun readErrorMessage(response: Response<*>): String {
    val message = try {
        Gson().fromJson(response.errorBody()?.string(), ErrorResponse::class.java)?.message
    } catch (e: IOException) {
        null
    } catch (e: JsonParseException) {
        null // body bukan JSON
    }
    if (!message.isNullOrBlank()) return message

    return when (response.code()) {
        400 -> "Data yang dikirim tidak valid."
        401, 403 -> "Akses ditolak. Silakan login kembali."
        404 -> "Data tidak ditemukan."
        409 -> "Email atau username sudah dipakai."
        in 500..599 -> "Server sedang bermasalah. Coba lagi nanti."
        else -> "Permintaan gagal (kode ${response.code()})."
    }
}
