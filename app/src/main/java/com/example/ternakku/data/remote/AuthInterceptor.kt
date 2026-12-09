package com.example.ternakku.data.remote

import com.example.ternakku.data.local.TokenManager
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Lapisan authorization di sisi aplikasi:
 * 1. Menyisipkan header "Authorization: Bearer <token>" ke setiap request hewan.
 * 2. Jika server membalas 401/403 (token tidak ada/kedaluwarsa), sesi dihapus
 *    sehingga aplikasi otomatis kembali ke halaman Login.
 */
class AuthInterceptor(private val tokenManager: TokenManager) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val isAuthEndpoint = original.url.encodedPath.contains("/auth/")

        val token = if (isAuthEndpoint) null else runBlocking { tokenManager.getToken() }

        val request = if (token.isNullOrBlank()) {
            original
        } else {
            original.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        }

        val response = chain.proceed(request)

        // 401 di endpoint login berarti password salah, bukan sesi habis
        if (!isAuthEndpoint && (response.code == 401 || response.code == 403)) {
            runBlocking { tokenManager.clearSession() }
        }
        return response
    }
}
