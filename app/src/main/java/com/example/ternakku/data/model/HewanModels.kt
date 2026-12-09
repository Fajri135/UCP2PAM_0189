package com.example.ternakku.data.model

import com.google.gson.annotations.SerializedName

data class Hewan(
    val id: Int,
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String?,
    val harga: Int,
    val status: String?,
    val createdAt: String?,
    val updatedAt: String?
)

data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String?,
    val harga: Int,
    val status: String
)


data class BaseResponse<T>(
    val success: Boolean,
    val message: String?,
    val data: T?
)

data class MessageResponse(
    val success: Boolean,
    val message: String?
)

object StatusHewan {
    const val TERSEDIA = "tersedia"
    const val TERJUAL = "terjual"
}