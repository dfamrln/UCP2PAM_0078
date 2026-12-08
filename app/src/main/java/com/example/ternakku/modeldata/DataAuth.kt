package com.example.ternakku.modeldata

import android.util.Patterns
import kotlinx.serialization.Serializable

// ===== Data yang dikirim/diterima dari endpoint /auth =====

@Serializable
data class RequestRegister(
    val username: String,
    val email: String,
    val password: String
)

@Serializable
data class RequestLogin(
    val email: String,
    val password: String
)

@Serializable
data class ResponseRegister(
    val message: String,
    val data: DataAkun? = null
)

/** Akun hasil registrasi. Id berupa UUID sehingga bertipe String. */
@Serializable
data class DataAkun(
    val id: String,
    val username: String,
    val email: String,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

@Serializable
data class ResponseLogin(
    val message: String,
    val token: String,
    val user: UserLogin
)

@Serializable
data class UserLogin(
    val id: String,
    val username: String
)

// ===== State form login & register =====

data class UIStateLogin(
    val detailLogin: DetailLogin = DetailLogin(),
    val isEntryValid: Boolean = false
)

data class DetailLogin(
    val email: String = "",
    val password: String = ""
)

data class UIStateRegister(
    val detailRegister: DetailRegister = DetailRegister(),
    val isEntryValid: Boolean = false
)

data class DetailRegister(
    val username: String = "",
    val email: String = "",
    val password: String = ""
)

fun DetailLogin.toRequestLogin(): RequestLogin = RequestLogin(
    email = email.trim(),
    password = password
)

fun DetailRegister.toRequestRegister(): RequestRegister = RequestRegister(
    username = username.trim(),
    email = email.trim(),
    password = password
)

// Pesan error per field, aturannya sama dengan validasi backend.
// Field kosong tidak diberi pesan; tombol cukup dinonaktifkan.

fun pesanErrorEmail(email: String): String? {
    val teks = email.trim()
    return if (teks.isEmpty() || Patterns.EMAIL_ADDRESS.matcher(teks).matches()) {
        null
    } else {
        "Format email tidak valid"
    }
}

fun pesanErrorUsername(username: String): String? {
    val teks = username.trim()
    return when {
        teks.isEmpty() -> null
        teks.length < 3 -> "Username minimal 3 karakter"
        teks.any { it.isWhitespace() } -> "Username tidak boleh mengandung spasi"
        else -> null
    }
}

fun pesanErrorPassword(password: String): String? =
    if (password.isNotEmpty() && password.length < 8) "Password minimal 8 karakter" else null
