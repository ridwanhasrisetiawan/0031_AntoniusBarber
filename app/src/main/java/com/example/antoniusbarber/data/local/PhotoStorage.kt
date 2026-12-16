package com.example.antoniusbarber.data.local

import android.content.Context
import android.net.Uri
import java.io.File
import java.util.UUID

/**
 * Menyimpan salinan foto pada penyimpanan internal aplikasi
 * (filesDir/photos) dan menyimpan nama file sebagai referensi.
 */
class PhotoStorage(private val context: Context) {

    private val folder: File
        get() = File(context.filesDir, FOLDER_NAME).apply { if (!exists()) mkdirs() }

    /** Menyalin foto dari galeri/kamera ke penyimpanan aplikasi. */
    fun save(uri: Uri, prefix: String): String? {
        return try {
            val extension = context.contentResolver.getType(uri)
                ?.substringAfterLast('/', missingDelimiterValue = "")
                ?.ifBlank { "jpg" }
                ?: "jpg"

            val fileName = "${prefix}_${UUID.randomUUID()}.$extension"
            val target = File(folder, fileName)

            context.contentResolver.openInputStream(uri)?.use { input ->
                target.outputStream().use { output -> input.copyTo(output) }
            } ?: return null

            fileName
        } catch (_: Exception) {
            null
        }
    }

    /** Mengambil file foto berdasarkan nama yang tersimpan di database. */
    fun file(photoName: String?): File? {
        if (photoName.isNullOrBlank()) return null

        val file = File(folder, photoName)
        return if (file.exists()) file else null
    }

    fun delete(photoName: String?) {
        file(photoName)?.delete()
    }

    companion object {
        private const val FOLDER_NAME = "photos"
    }
}
