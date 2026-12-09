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

class AppContainer(context: Context) {

    companion object {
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