package com.example.ternakku.data.repository

import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.model.ApiResponse
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.remote.ApiService
import java.io.IOException
import retrofit2.Response

/** CRUD hewan. Semua endpoint di sini butuh token; 401/403 menghapus sesi. */
class HewanRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {
    suspend fun getAll(): ApiResult<List<Hewan>> =
        requestData { apiService.getAllHewan() }

    suspend fun getById(id: Int): ApiResult<Hewan> =
        requestData { apiService.getHewan(id) }

    suspend fun create(request: HewanRequest): ApiResult<Hewan> =
        requestData { apiService.createHewan(request) }

    suspend fun update(id: Int, request: HewanRequest): ApiResult<Hewan> =
        requestData { apiService.updateHewan(id, request) }

    /** Berhasil: mengembalikan pesan dari server. */
    suspend fun delete(id: Int): ApiResult<String> =
        when (val result = authorizedCall { apiService.deleteHewan(id) }) {
            is ApiResult.Success -> ApiResult.Success(result.data.message)
            is ApiResult.Error -> result
            is ApiResult.Unauthorized -> result
        }

    /** Membuka pembungkus {success, message, data} dan mengembalikan data saja. */
    private suspend fun <T> requestData(
        call: suspend () -> Response<ApiResponse<T>>
    ): ApiResult<T> =
        when (val result = authorizedCall(call)) {
            is ApiResult.Success -> result.data.data
                ?.let { ApiResult.Success(it) }
                ?: ApiResult.Error(result.data.message)
            is ApiResult.Error -> result
            is ApiResult.Unauthorized -> result
        }

    private suspend fun <T> authorizedCall(call: suspend () -> Response<T>): ApiResult<T> {
        val result = safeApiCall(call)
        if (result is ApiResult.Error && (result.code == 401 || result.code == 403)) {
            try {
                tokenManager.clearSession()
            } catch (e: IOException) {
                // UI tetap diarahkan ke Login lewat hasil Unauthorized.
            }
            return ApiResult.Unauthorized(result.message)
        }
        return result
    }
}
