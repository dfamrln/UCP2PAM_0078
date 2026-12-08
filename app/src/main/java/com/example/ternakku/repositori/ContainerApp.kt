package com.example.ternakku.repositori

import android.app.Application
import android.content.Context
import com.example.ternakku.BuildConfig
import com.example.ternakku.apiservice.AuthInterceptor
import com.example.ternakku.apiservice.ServiceApiTernak
import com.example.ternakku.local.TokenManager
import java.util.concurrent.TimeUnit
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

interface AppContainer {
    val repositoryAuth: RepositoryAuth
    val repositoryHewan: RepositoryHewan
}

class DefaultAppContainer(context: Context) : AppContainer {

    // Alamat backend, harus diakhiri "/".
    // - HP fisik : IP laptop di jaringan yang sama (cek dengan ipconfig).
    // - Emulator : "http://10.0.2.2:3000/api/v1/" (10.0.2.2 = localhost laptop).
    private val baseUrl = "http://10.109.222.214:3000/api/v1/"

    private val tokenManager = TokenManager(context)

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(AuthInterceptor(tokenManager))
        .addInterceptor(
            HttpLoggingInterceptor().apply {
                // Body berisi password dan token, jadi hanya dicatat pada build debug.
                level = if (BuildConfig.DEBUG) {
                    HttpLoggingInterceptor.Level.BODY
                } else {
                    HttpLoggingInterceptor.Level.NONE
                }
            }
        )
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    private val json = Json { ignoreUnknownKeys = true }

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(okHttpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    private val serviceApiTernak: ServiceApiTernak by lazy {
        retrofit.create(ServiceApiTernak::class.java)
    }

    override val repositoryAuth: RepositoryAuth by lazy {
        JaringanRepositoryAuth(serviceApiTernak, tokenManager)
    }

    override val repositoryHewan: RepositoryHewan by lazy {
        JaringanRepositoryHewan(serviceApiTernak, tokenManager)
    }
}

class AplikasiTernak : Application() {

    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}
