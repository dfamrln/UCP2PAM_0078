package com.example.ternakku.repositori

import com.example.ternakku.apiservice.ServiceApiTernak
import com.example.ternakku.local.TokenManager
import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.modeldata.RequestHewan
import retrofit2.HttpException

interface RepositoryHewan {
    suspend fun getDataHewan(): List<DataHewan>
    suspend fun getSatuHewan(id: Int): DataHewan
    suspend fun postDataHewan(requestHewan: RequestHewan): DataHewan
    suspend fun editSatuHewan(id: Int, requestHewan: RequestHewan): DataHewan
    suspend fun hapusSatuHewan(id: Int): String
}

/**
 * Mengambil data hewan dari REST API. Semua endpoint di sini butuh token.
 * Error dilempar ke ViewModel sebagai exception, lalu diubah jadi pesan lewat toPesanError().
 */
class JaringanRepositoryHewan(
    private val serviceApiTernak: ServiceApiTernak,
    private val tokenManager: TokenManager
) : RepositoryHewan {

    override suspend fun getDataHewan(): List<DataHewan> = denganSesi {
        serviceApiTernak.getHewan().data.orEmpty()
    }

    override suspend fun getSatuHewan(id: Int): DataHewan = denganSesi {
        checkNotNull(serviceApiTernak.getSatuHewan(id).data)
    }

    override suspend fun postDataHewan(requestHewan: RequestHewan): DataHewan = denganSesi {
        checkNotNull(serviceApiTernak.postHewan(requestHewan).data)
    }

    override suspend fun editSatuHewan(id: Int, requestHewan: RequestHewan): DataHewan =
        denganSesi {
            checkNotNull(serviceApiTernak.editSatuHewan(id, requestHewan).data)
        }

    /** Mengembalikan pesan sukses dari server. */
    override suspend fun hapusSatuHewan(id: Int): String = denganSesi {
        serviceApiTernak.hapusSatuHewan(id).message
    }

    /**
     * Jika server membalas 401/403, token sudah tidak berlaku: sesi dihapus
     * sehingga aplikasi otomatis kembali ke layar Login. Error tetap diteruskan.
     */
    private suspend fun <T> denganSesi(panggil: suspend () -> T): T {
        try {
            return panggil()
        } catch (e: HttpException) {
            if (e.code() == 401 || e.code() == 403) {
                tokenManager.clearSession()
            }
            throw e
        }
    }
}
