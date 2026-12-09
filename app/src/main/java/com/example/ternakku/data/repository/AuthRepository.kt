package com.example.ternakku.data.repository

import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.model.LoginRequest
import com.example.ternakku.data.model.RegisterRequest
import com.example.ternakku.data.remote.ApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AuthRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {
    /** true jika ada token tersimpan di DataStore */
    val isLoggedIn: Flow<Boolean> = tokenManager.tokenFlow.map { token -> !token.isNullOrBlank() }

    val username: Flow<String?> = tokenManager.usernameFlow

    /** Authentication: kirim email + password, simpan token JWT jika berhasil */
    suspend fun login(email: String, password: String): Result<String> {
        val result = safeApiCall { apiService.login(LoginRequest(email.trim(), password)) }
        val body = result.getOrElse { error -> return Result.failure(error) }

        val token = body.token
        if (token.isNullOrBlank()) {
            return Result.failure(Exception("Token tidak diterima dari server"))
        }
        tokenManager.saveSession(token, body.user?.username.orEmpty())
        return Result.success(body.message ?: "Login berhasil")
    }

    suspend fun register(username: String, email: String, password: String): Result<String> =
        safeApiCall { apiService.register(RegisterRequest(username.trim(), email.trim(), password)) }
            .map { response -> response.message ?: "Registrasi berhasil" }

    /** Backend tidak punya endpoint logout, jadi cukup hapus token di perangkat */
    suspend fun logout() {
        tokenManager.clearSession()
    }
}
