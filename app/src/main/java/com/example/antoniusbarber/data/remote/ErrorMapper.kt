package com.example.antoniusbarber.data.remote

import com.example.antoniusbarber.data.model.MessageResponse
import com.google.gson.Gson
import retrofit2.HttpException
import java.io.IOException

/** Mengubah exception jaringan/HTTP menjadi pesan yang bisa ditampilkan ke pengguna. */
fun Throwable.toUserMessage(): String {
    return when (this) {
        is HttpException -> httpMessage(this)
        is IOException -> "Tidak dapat terhubung ke server. Periksa koneksi internet."
        else -> message ?: "Terjadi kesalahan. Silakan coba lagi."
    }
}

private fun httpMessage(error: HttpException): String {
    val body = try {
        error.response()?.errorBody()?.string()
    } catch (ignored: Exception) {
        null
    }

    val parsed = body?.let {
        runCatching { Gson().fromJson(it, MessageResponse::class.java) }.getOrNull()
    }

    if (!parsed?.message.isNullOrBlank()) {
        return parsed.message
    }

    return when (error.code()) {
        400 -> "Data yang dikirim tidak valid."
        401 -> "Sesi berakhir. Silakan login kembali."
        403 -> "Anda tidak memiliki akses untuk tindakan ini."
        404 -> "Data tidak ditemukan."
        409 -> "Data bertentangan dengan data lain."
        else -> "Terjadi kesalahan pada server (${error.code()})."
    }
}
