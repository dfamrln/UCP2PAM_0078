package com.example.ternakku.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// Dibuat di level file agar hanya ada satu instance DataStore untuk file "session".
private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(name = "session")

/** Menyimpan sesi login (token JWT dan username) secara permanen di perangkat. */
class TokenManager(context: Context) {

    private val dataStore = context.applicationContext.sessionDataStore

    private val preferences: Flow<Preferences> = dataStore.data.catch { e ->
        // Jika file gagal dibaca, anggap belum login daripada membuat aplikasi crash.
        if (e is IOException) emit(emptyPreferences()) else throw e
    }

    val token: Flow<String?> = preferences.map { it[KEY_TOKEN] }.distinctUntilChanged()

    val username: Flow<String?> = preferences.map { it[KEY_USERNAME] }.distinctUntilChanged()

    suspend fun getToken(): String? = token.first()

    suspend fun saveSession(token: String, username: String) {
        dataStore.edit {
            it[KEY_TOKEN] = token
            it[KEY_USERNAME] = username
        }
    }

    suspend fun clearSession() {
        dataStore.edit { it.clear() }
    }

    private companion object {
        val KEY_TOKEN = stringPreferencesKey("token")
        val KEY_USERNAME = stringPreferencesKey("username")
    }
}
