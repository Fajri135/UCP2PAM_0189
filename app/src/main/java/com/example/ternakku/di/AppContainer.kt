package com.example.ternakku.di

import android.content.Context
import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.remote.ApiService
import com.example.ternakku.data.remote.AuthInterceptor
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.data.repository.HewanRepository
import com.google.gson.GsonBuilder
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Dependency injection manual: semua objek dibuat sekali di sini,
 * lalu dibagikan ke ViewModel lewat AppViewModelProvider.
 */
class AppContainer(context: Context) {

    companion object {
        // Emulator: 10.0.2.2 = localhost milik laptop.
        // HP fisik: ganti dengan IP laptop, misalnya "http://192.168.1.5:3000/api/v1/"
        const val BASE_URL = "http://10.0.2.2:3000/api/v1/"
    }

    val tokenManager = TokenManager(context.applicationContext)

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(AuthInterceptor(tokenManager))
        .addInterceptor(loggingInterceptor)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    // serializeNulls: tanggal_lahir yang dikosongkan tetap terkirim sebagai null
    private val gson = GsonBuilder().serializeNulls().create()

    private val apiService: ApiService = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()
        .create(ApiService::class.java)

    val authRepository = AuthRepository(apiService, tokenManager)

    val hewanRepository = HewanRepository(apiService)
}
