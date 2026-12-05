package com.example.ternakku.data.remote

import com.example.ternakku.data.model.ApiResponse
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.model.LoginRequest
import com.example.ternakku.data.model.LoginResponse
import com.example.ternakku.data.model.MessageResponse
import com.example.ternakku.data.model.RegisterRequest
import com.example.ternakku.data.model.RegisterResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/**
 * Daftar endpoint REST API. Path relatif terhadap base URL.
 * Tipe Response<T> dipakai agar HTTP status code dan body error bisa dibaca.
 */
interface ApiService {

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<RegisterResponse>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @GET("hewan")
    suspend fun getAllHewan(): Response<ApiResponse<List<Hewan>>>

    @GET("hewan/{id}")
    suspend fun getHewan(@Path("id") id: Int): Response<ApiResponse<Hewan>>

    @POST("hewan")
    suspend fun createHewan(@Body request: HewanRequest): Response<ApiResponse<Hewan>>

    @PUT("hewan/{id}")
    suspend fun updateHewan(
        @Path("id") id: Int,
        @Body request: HewanRequest
    ): Response<ApiResponse<Hewan>>

    @DELETE("hewan/{id}")
    suspend fun deleteHewan(@Path("id") id: Int): Response<MessageResponse>
}
