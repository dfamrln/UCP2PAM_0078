package com.example.ternakku

import android.content.Context
import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.remote.AuthInterceptor
import com.example.ternakku.data.remote.RetrofitClient
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.data.repository.HewanRepository

/** Dependency injection manual: membuat satu instance tiap objek dan menghubungkannya. */
class AppContainer(context: Context) {

    private val tokenManager = TokenManager(context)

    private val apiService by lazy {
        RetrofitClient.createApiService(AuthInterceptor(tokenManager))
    }

    val authRepository by lazy { AuthRepository(apiService, tokenManager) }

    val hewanRepository by lazy { HewanRepository(apiService, tokenManager) }
}
