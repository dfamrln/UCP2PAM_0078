package com.example.ternakku.apiservice

import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.modeldata.RequestHewan
import com.example.ternakku.modeldata.RequestLogin
import com.example.ternakku.modeldata.RequestRegister
import com.example.ternakku.modeldata.ResponseData
import com.example.ternakku.modeldata.ResponseLogin
import com.example.ternakku.modeldata.ResponsePesan
import com.example.ternakku.modeldata.ResponseRegister
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/**
 * Daftar endpoint REST API (path relatif terhadap baseUrl di ContainerApp).
 * Jika server membalas status selain 2xx, Retrofit melempar HttpException.
 */
interface ServiceApiTernak {

    @POST("auth/register")
    suspend fun register(@Body requestRegister: RequestRegister): ResponseRegister

    @POST("auth/login")
    suspend fun login(@Body requestLogin: RequestLogin): ResponseLogin

    @GET("hewan")
    suspend fun getHewan(): ResponseData<List<DataHewan>>

    @GET("hewan/{id}")
    suspend fun getSatuHewan(@Path("id") id: Int): ResponseData<DataHewan>

    @POST("hewan")
    suspend fun postHewan(@Body requestHewan: RequestHewan): ResponseData<DataHewan>

    @PUT("hewan/{id}")
    suspend fun editSatuHewan(
        @Path("id") id: Int,
        @Body requestHewan: RequestHewan
    ): ResponseData<DataHewan>

    @DELETE("hewan/{id}")
    suspend fun hapusSatuHewan(@Path("id") id: Int): ResponsePesan
}
