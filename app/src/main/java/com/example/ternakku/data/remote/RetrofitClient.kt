package com.example.ternakku.data.remote

import com.example.ternakku.BuildConfig
import com.google.gson.GsonBuilder
import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/** Menyusun OkHttp dan Retrofit. */
object RetrofitClient {

    // Alamat backend (BuildConfig.BASE_URL) diatur di app/build.gradle.kts.
    private const val TIMEOUT_DETIK = 15L

    fun createApiService(authInterceptor: AuthInterceptor): ApiService {
        val logging = HttpLoggingInterceptor().apply {
            // Body berisi password dan token, jadi hanya dicatat pada build debug.
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(logging)
            .connectTimeout(TIMEOUT_DETIK, TimeUnit.SECONDS)
            .readTimeout(TIMEOUT_DETIK, TimeUnit.SECONDS)
            .writeTimeout(TIMEOUT_DETIK, TimeUnit.SECONDS)
            .build()

        // serializeNulls: tanggal_lahir = null tetap dikirim, sehingga tanggal bisa dikosongkan.
        val gson = GsonBuilder().serializeNulls().create()

        return Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(ApiService::class.java)
    }
}
