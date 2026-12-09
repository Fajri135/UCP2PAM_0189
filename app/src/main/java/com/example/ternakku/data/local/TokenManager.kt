package com.example.ternakku.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(name = "session")

/**
 * Menyimpan token JWT dan username di DataStore, sehingga user tetap login
 * walaupun aplikasi ditutup (sampai token kedaluwarsa, yaitu 1 hari).
 */
class TokenManager(private val context: Context) {

    private companion object {
        val KEY_TOKEN = stringPreferencesKey("token")
        val KEY_USERNAME = stringPreferencesKey("username")
    }

    private val preferences: Flow<Preferences> = context.sessionDataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }

    val tokenFlow: Flow<String?> = preferences.map { it[KEY_TOKEN] }

    val usernameFlow: Flow<String?> = preferences.map { it[KEY_USERNAME] }

    suspend fun getToken(): String? = tokenFlow.first()

    suspend fun saveSession(token: String, username: String) {
        context.sessionDataStore.edit { prefs ->
            prefs[KEY_TOKEN] = token
            prefs[KEY_USERNAME] = username
        }
    }

    suspend fun clearSession() {
        context.sessionDataStore.edit { prefs -> prefs.clear() }
    }
}
