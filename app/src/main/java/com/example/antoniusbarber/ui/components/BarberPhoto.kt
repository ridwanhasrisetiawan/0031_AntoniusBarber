package com.example.antoniusbarber.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.antoniusbarber.ServiceLocator

/** Menampilkan foto barber dari penyimpanan lokal, dengan ikon pengganti bila belum ada. */
@Composable
fun BarberPhoto(
    photoName: String?,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
) {
    val file = ServiceLocator.photoStorage.file(photoName)
    val bitmap = file?.let { BitmapFactory.decodeFile(it.absolutePath) }

    if (bitmap != null) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = "Foto barber",
            modifier = modifier
                .size(size)
                .clip(CircleShape),
        )
    } else {
        Box(
            modifier = modifier.size(size),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = "Belum ada foto",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
