package com.example.ternakku.repositori

import com.example.ternakku.apiservice.ServiceApiTernak
import com.example.ternakku.local.TokenManager
import com.example.ternakku.modeldata.RequestLogin
import com.example.ternakku.modeldata.RequestRegister
import kotlinx.coroutines.flow.Flow

interface RepositoryAuth {
    /** Token tersimpan; null berarti belum login. */
    val token: Flow<String?>
    suspend fun register(requestRegister: RequestRegister): String
    suspend fun login(requestLogin: RequestLogin)
    suspend fun logout()
}

class JaringanRepositoryAuth(
    private val serviceApiTernak: ServiceApiTernak,
    private val tokenManager: TokenManager
) : RepositoryAuth {

    override val token: Flow<String?> = tokenManager.token

    /** Mengembalikan pesan sukses dari server. */
    override suspend fun register(requestRegister: RequestRegister): String =
        serviceApiTernak.register(requestRegister).message

    /** Token dari server disimpan di DataStore agar tetap login setelah aplikasi ditutup. */
    override suspend fun login(requestLogin: RequestLogin) {
        val response = serviceApiTernak.login(requestLogin)
        tokenManager.saveSession(response.token, response.user.username)
    }

    override suspend fun logout() {
        tokenManager.clearSession()
    }
}
