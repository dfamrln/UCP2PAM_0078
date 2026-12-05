package com.example.ternakku.data.model

/** Pembungkus respons endpoint hewan: {success, message, data}. */
data class ApiResponse<T>(
    val success: Boolean,
    val message: String,
    val data: T?
)

/** Respons tanpa field data, misalnya saat hapus hewan. */
data class MessageResponse(
    val success: Boolean,
    val message: String
)

/** Body error dari server. Field errors hanya ada pada sebagian error validasi. */
data class ErrorResponse(
    val message: String?,
    val errors: List<FieldError>?
)

data class FieldError(
    val field: String?,
    val message: String?
)
