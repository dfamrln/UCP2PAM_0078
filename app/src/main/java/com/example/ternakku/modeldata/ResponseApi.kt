package com.example.ternakku.modeldata

import kotlinx.serialization.Serializable

/** Pembungkus respons endpoint hewan: {success, message, data}. */
@Serializable
data class ResponseData<T>(
    val success: Boolean = true,
    val message: String = "",
    val data: T? = null
)

/** Respons tanpa field data, misalnya saat hapus hewan. */
@Serializable
data class ResponsePesan(
    val success: Boolean = true,
    val message: String = ""
)

/** Body error dari server. Hanya field message yang dipakai. */
@Serializable
data class ResponseError(
    val message: String? = null
)
