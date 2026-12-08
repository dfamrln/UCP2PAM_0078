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

    // Alamat backend, harus diakhiri "/".
    // - HP fisik : IP laptop di jaringan Wi-Fi yang sama (nilai di bawah).
    // - Emulator : "http://10.0.2.2:3000/api/v1/" (10.0.2.2 = localhost laptop).
    private const val BASE_URL = "http://10.109.222.214:3000/api/v1/"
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
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(ApiService::class.java)
    }
}
