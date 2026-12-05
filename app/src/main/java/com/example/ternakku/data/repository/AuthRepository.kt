package com.example.ternakku.data.repository

import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.model.LoginRequest
import com.example.ternakku.data.model.RegisterRequest
import com.example.ternakku.data.remote.ApiService
import java.io.IOException
import kotlinx.coroutines.flow.Flow

/** Registrasi, login, dan logout. 401 saat login berarti kredensial salah, bukan sesi habis. */
class AuthRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {
    val token: Flow<String?> = tokenManager.token
    val username: Flow<String?> = tokenManager.username

    /** Berhasil: mengembalikan pesan dari server. */
    suspend fun register(username: String, email: String, password: String): ApiResult<String> {
        val request = RegisterRequest(username, email, password)
        return when (val result = safeApiCall { apiService.register(request) }) {
            is ApiResult.Success -> ApiResult.Success(result.data.message)
            is ApiResult.Error -> result
            is ApiResult.Unauthorized -> result
        }
    }

    /** Berhasil: token dan username disimpan. */
    suspend fun login(email: String, password: String): ApiResult<Unit> {
        val request = LoginRequest(email, password)
        return when (val result = safeApiCall { apiService.login(request) }) {
            is ApiResult.Success -> try {
                tokenManager.saveSession(result.data.token, result.data.user.username)
                ApiResult.Success(Unit)
            } catch (e: IOException) {
                ApiResult.Error("Gagal menyimpan sesi di perangkat.")
            }
            is ApiResult.Error -> result
            is ApiResult.Unauthorized -> result
        }
    }

    suspend fun logout() {
        tokenManager.clearSession()
    }
}
