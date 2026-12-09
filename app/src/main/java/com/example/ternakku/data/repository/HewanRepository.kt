package com.example.ternakku.data.repository

import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.remote.ApiService

class HewanRepository(private val apiService: ApiService) {

    /** Read + Search: search kosong = ambil semua data */
    suspend fun getAllHewan(search: String?): Result<List<Hewan>> =
        safeApiCall { apiService.getAllHewan(search?.trim()?.ifBlank { null }) }
            .map { response -> response.data.orEmpty() }

    suspend fun getHewanById(id: Int): Result<Hewan> =
        safeApiCall { apiService.getHewanById(id) }
            .mapCatching { response -> response.data ?: throw Exception("Data hewan tidak ditemukan") }

    suspend fun createHewan(request: HewanRequest): Result<String> =
        safeApiCall { apiService.createHewan(request) }
            .map { response -> response.message ?: "Data berhasil ditambahkan" }

    suspend fun updateHewan(id: Int, request: HewanRequest): Result<String> =
        safeApiCall { apiService.updateHewan(id, request) }
            .map { response -> response.message ?: "Data berhasil diperbarui" }

    suspend fun deleteHewan(id: Int): Result<String> =
        safeApiCall { apiService.deleteHewan(id) }
            .map { response -> response.message ?: "Data berhasil dihapus" }
}
