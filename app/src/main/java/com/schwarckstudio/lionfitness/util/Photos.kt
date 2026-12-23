package com.schwarckstudio.lionfitness.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.media.ExifInterface
import android.net.Uri
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val PhotoLongest = 2_160
private const val ExifDay = 10

/** Una foto, no más grande de lo que hace falta y en memoria corriente. Null si no se puede leer. */
suspend fun Context.readBitmap(uri: Uri, longest: Int = PhotoLongest): Bitmap? = withContext(Dispatchers.IO) {
    runCatching {
        ImageDecoder.decodeBitmap(ImageDecoder.createSource(contentResolver, uri)) { decoder, info, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            val scale = longest / maxOf(info.size.width, info.size.height).toFloat()
            if (scale < 1f) decoder.setTargetSize((info.size.width * scale).toInt().coerceAtLeast(1), (info.size.height * scale).toInt().coerceAtLeast(1))
        }
    }.getOrNull()
}

/** El día que se hizo, según la propia foto; null si no lo dice. */
suspend fun Context.photoDay(uri: Uri): LocalDate? = withContext(Dispatchers.IO) {
    runCatching {
        contentResolver.openInputStream(uri)?.use { ExifInterface(it).getAttribute(ExifInterface.TAG_DATETIME_ORIGINAL) }
            ?.take(ExifDay)?.let { LocalDate.parse(it, DateTimeFormatter.ofPattern("yyyy:MM:dd")) }?.takeIf { it <= LocalDate.now() }
    }.getOrNull()
}
