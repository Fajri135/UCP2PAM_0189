package com.example.ternakku.utils

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val localeIndonesia: Locale = Locale.forLanguageTag("id-ID")
private const val FORMAT_API = "yyyy-MM-dd"

fun formatRupiah(value: Int): String =
    "Rp " + NumberFormat.getNumberInstance(localeIndonesia).format(value)

fun formatTanggal(tanggal: String?): String {
    if (tanggal.isNullOrBlank()) return "-"
    return try {
        val date = SimpleDateFormat(FORMAT_API, Locale.US).parse(tanggal) ?: return tanggal
        SimpleDateFormat("d MMMM yyyy", localeIndonesia).format(date)
    } catch (e: Exception) {
        tanggal
    }
}

fun formatWaktu(isoDateTime: String?): String {
    if (isoDateTime.isNullOrBlank()) return "-"
    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val date = parser.parse(isoDateTime) ?: return isoDateTime
        SimpleDateFormat("d MMM yyyy, HH:mm", localeIndonesia).format(date)
    } catch (e: Exception) {
        isoDateTime
    }
}

fun millisToTanggal(millis: Long): String =
    SimpleDateFormat(FORMAT_API, Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }.format(Date(millis))

fun tanggalToMillis(tanggal: String): Long? {
    if (tanggal.isBlank()) return null
    return try {
        SimpleDateFormat(FORMAT_API, Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.parse(tanggal)?.time
    } catch (e: Exception) {
        null
    }
}