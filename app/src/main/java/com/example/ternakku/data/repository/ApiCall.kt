package com.example.ternakku.data.repository

import android.util.Log
import kotlinx.coroutines.CancellationException
import org.json.JSONObject
import retrofit2.Response
import java.io.IOException

suspend fun <T> safeApiCall(call: suspend () -> Response<T>): Result<T> {
    return try {
        val response = call()
        val body = response.body()
        if (response.isSuccessful && body != null) {
            Result.success(body)
        } else {
            val message = parseErrorMessage(response.code(), response.errorBody()?.string())
            Result.failure(Exception(message))
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: IOException) {
        Log.e("ApiCall", "Gagal terhubung ke server", e)
        Result.failure(
            Exception("Tidak dapat terhubung ke server. Pastikan backend berjalan dan alamat server benar.")
        )
    } catch (e: Exception) {
        Log.e("ApiCall", "Kesalahan tidak terduga", e)
        Result.failure(Exception(e.message ?: "Terjadi kesalahan yang tidak diketahui"))
    }
}

private fun parseErrorMessage(code: Int, errorBody: String?): String {
    val serverMessage = try {
        if (errorBody.isNullOrBlank()) {
            null
        } else {
            val json = JSONObject(errorBody)
            when {
                json.has("message") -> json.getString("message")
                json.has("errors") -> json.getJSONArray("errors").getJSONObject(0).optString("msg")
                else -> null
            }
        }
    } catch (e: Exception) {
        null
    }

    if (!serverMessage.isNullOrBlank()) return serverMessage

    return when (code) {
        401, 403 -> "Sesi berakhir, silakan login kembali"
        404 -> "Data tidak ditemukan"
        in 500..599 -> "Terjadi kesalahan pada server"
        else -> "Permintaan gagal (kode $code)"
    }
}