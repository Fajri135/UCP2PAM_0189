package com.example.ternakku.data.model

import com.google.gson.annotations.SerializedName

/** Satu data hewan dari tabel Hewans (tabel katalog) */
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

/** Body request untuk POST /hewan dan PUT /hewan/{id} */
data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String?,
    val harga: Int,
    val status: String
)

/** Bentuk umum respons endpoint hewan: { success, message, data } */
data class BaseResponse<T>(
    val success: Boolean,
    val message: String?,
    val data: T?
)

/** Respons tanpa data, misalnya DELETE /hewan/{id} */
data class MessageResponse(
    val success: Boolean,
    val message: String?
)

/** Nilai ENUM kolom status di database */
object StatusHewan {
    const val TERSEDIA = "tersedia"
    const val TERJUAL = "terjual"
}
