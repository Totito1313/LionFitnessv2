package com.schwarckstudio.lionfitness.ui.components.share

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.content.FileProvider
import java.io.File
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Lo que se comparte vive en la caché: a otra app se le deja leer ese archivo y nada más. */
private const val Folder = "share"
private const val DayMillis = 86_400_000L

private fun Context.shareFile(name: String): File {
    val folder = File(cacheDir, Folder).apply { mkdirs() }
    // La app que lo recibió puede tardar en leerlo; al día siguiente ya no
    folder.listFiles()?.filter { System.currentTimeMillis() - it.lastModified() > DayMillis }?.forEach(File::delete)
    return File(folder, name)
}

private fun Context.uriOf(file: File): Uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", file)

private fun ImageBitmap.writeTo(file: File) = file.outputStream().use { asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, it) }

private suspend fun Context.imageUri(image: ImageBitmap, name: String): Uri = withContext(Dispatchers.IO) {
    uriOf(shareFile("$name.png").also { image.writeTo(it) })
}

/** Abre el menú de compartir del teléfono con la imagen. */
suspend fun Context.shareImage(image: ImageBitmap, name: String) = send(imageUri(image, name), "image/png", name)

/** Lo mismo con un texto en un archivo. */
suspend fun Context.shareFile(text: String, name: String, type: String) =
    send(withContext(Dispatchers.IO) { uriOf(shareFile(name).also { it.writeText(text) }) }, type, name)

private fun Context.send(uri: Uri, type: String, name: String) {
    val intent = Intent(Intent.ACTION_SEND).setType(type).putExtra(Intent.EXTRA_STREAM, uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    // El menú enseña la miniatura solo si va también aquí
    intent.clipData = ClipData.newUri(contentResolver, name, uri)
    startActivity(Intent.createChooser(intent, null))
}

fun Context.shareText(text: String) =
    startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text), null))

fun Context.copyText(text: String) = getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText("LionFitness", text))

/** En el sitio que se eligió con el selector de archivos. */
suspend fun Context.saveText(text: String, to: Uri): Unit = withContext(Dispatchers.IO) {
    contentResolver.openOutputStream(to, "wt")?.use { it.write(text.toByteArray()) } ?: throw IOException("file")
}

/** La deja en el portapapeles, para pegarla en un chat o encima de una historia. */
suspend fun Context.copyImage(image: ImageBitmap, name: String) {
    val clip = ClipData.newUri(contentResolver, name, imageUri(image, name))
    getSystemService(ClipboardManager::class.java).setPrimaryClip(clip)
}

/** En la galería, dentro de Imágenes/LionFitness. No pide permiso: es un archivo de la app. */
suspend fun Context.saveToGallery(image: ImageBitmap, name: String): Unit = withContext(Dispatchers.IO) {
    val values = ContentValues().apply {
        put(MediaStore.Images.Media.DISPLAY_NAME, "$name.png")
        put(MediaStore.Images.Media.MIME_TYPE, "image/png")
        put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/LionFitness")
        put(MediaStore.Images.Media.IS_PENDING, 1)
    }
    val uri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: throw IOException("gallery")
    try {
        contentResolver.openOutputStream(uri)?.use { image.asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, it) } ?: throw IOException("gallery")
        contentResolver.update(uri, ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) }, null, null)
    } catch (error: Exception) {
        contentResolver.delete(uri, null, null)
        throw error
    }
}

/** Una foto de la galería, no más grande de lo que hace falta y en memoria corriente: la imagen final se pinta sin la GPU. */
suspend fun Context.readPhoto(uri: Uri, longest: Int = PhotoLongest): ImageBitmap? = withContext(Dispatchers.IO) {
    runCatching {
        ImageDecoder.decodeBitmap(ImageDecoder.createSource(contentResolver, uri)) { decoder, info, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            val scale = longest / maxOf(info.size.width, info.size.height).toFloat()
            if (scale < 1f) decoder.setTargetSize((info.size.width * scale).toInt().coerceAtLeast(1), (info.size.height * scale).toInt().coerceAtLeast(1))
        }.asImageBitmap()
    }.getOrNull()
}

private const val PhotoLongest = 2_160
