package com.example.ternakku.data.remote

import com.example.ternakku.data.local.TokenManager
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

/** Menambahkan header "Authorization: Bearer <token>" ke setiap request jika sudah login. */
class AuthInterceptor(private val tokenManager: TokenManager) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        // runBlocking aman di sini karena interceptor berjalan di thread OkHttp, bukan main thread.
        // Gagal membaca token akan menjadi IOException/null, sehingga server membalas 401.
        val token = runBlocking { tokenManager.getToken() }

        val request = if (token.isNullOrBlank()) {
            chain.request()
        } else {
            chain.request().newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        }
        return chain.proceed(request)
    }
}
