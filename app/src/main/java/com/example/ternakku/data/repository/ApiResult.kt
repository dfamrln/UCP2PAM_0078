package com.example.ternakku.data.repository

/** Hasil pemanggilan API yang diterima ViewModel. */
sealed class ApiResult<out T> {

    data class Success<T>(val data: T) : ApiResult<T>()

    /** Gagal. code bernilai null jika request tidak mendapat respons (masalah jaringan). */
    data class Error(val message: String, val code: Int? = null) : ApiResult<Nothing>()

    /** Sesi habis atau token tidak valid. UI harus kembali ke layar Login. */
    data class Unauthorized(val message: String) : ApiResult<Nothing>()
}
