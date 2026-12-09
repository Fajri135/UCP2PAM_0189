package com.example.ternakku.utils

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val localeIndonesia: Locale = Locale.forLanguageTag("id-ID")
private const val FORMAT_API = "yyyy-MM-dd"

/** 25000000 -> "Rp 25.000.000" */
fun formatRupiah(value: Int): String =
    "Rp " + NumberFormat.getNumberInstance(localeIndonesia).format(value)

/** "2024-05-10" -> "10 Mei 2024" */
fun formatTanggal(tanggal: String?): String {
    if (tanggal.isNullOrBlank()) return "-"
    return try {
        val date = SimpleDateFormat(FORMAT_API, Locale.US).parse(tanggal) ?: return tanggal
        SimpleDateFormat("d MMMM yyyy", localeIndonesia).format(date)
    } catch (e: Exception) {
        tanggal
    }
}

/** "2026-12-09T02:52:13.000Z" (UTC dari server) -> "9 Des 2026, 09:52" (waktu HP) */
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

/** Millis dari DatePicker (UTC) -> "yyyy-MM-dd" untuk dikirim ke API */
fun millisToTanggal(millis: Long): String =
    SimpleDateFormat(FORMAT_API, Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }.format(Date(millis))

/** "yyyy-MM-dd" -> millis (UTC) sebagai nilai awal DatePicker */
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
