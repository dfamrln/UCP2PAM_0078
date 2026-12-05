package com.example.ternakku.data.model

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterResponse(
    val message: String,
    val data: Account?
)

data class LoginResponse(
    val message: String,
    val token: String,
    val user: LoginUser
)

/** Data akun hasil registrasi. Id berupa UUID sehingga bertipe String. */
data class Account(
    val id: String,
    val username: String,
    val email: String,
    val createdAt: String?,
    val updatedAt: String?
)

/** Data user ringkas yang dikirim saat login. */
data class LoginUser(
    val id: String,
    val username: String
)
