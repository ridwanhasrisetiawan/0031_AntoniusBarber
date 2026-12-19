package com.example.antoniusbarber.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val rupiahFormat = NumberFormat.getNumberInstance(Locale("id", "ID"))

/** Mengubah "35000.00" menjadi "Rp35.000". */
fun formatRupiah(value: String?): String {
    val number = value?.toDoubleOrNull() ?: 0.0
    return "Rp" + rupiahFormat.format(number)
}

/** Mengubah "2026-12-01" menjadi "01 Des 2026". */
fun formatTanggal(value: String?): String {
    if (value.isNullOrBlank()) return "-"

    return try {
        val input = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val output = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))
        val date: Date = input.parse(value) ?: return value
        output.format(date)
    } catch (error: Exception) {
        value
    }
}

/** Mengubah "10:00:00" menjadi "10:00". */
fun formatJam(value: String?): String {
    if (value.isNullOrBlank()) return "-"
    return value.take(5)
}
