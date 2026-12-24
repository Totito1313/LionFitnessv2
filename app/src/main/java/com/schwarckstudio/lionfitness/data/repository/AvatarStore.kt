package com.schwarckstudio.lionfitness.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import com.schwarckstudio.lionfitness.util.readBitmap
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/** La foto que la persona se pone en el perfil. Vive en la carpeta privada de la app y no se sube a ningún sitio: manda sobre la de la cuenta. */
@Singleton
class AvatarStore @Inject constructor(@ApplicationContext private val context: Context) {
    private val folder = File(context.filesDir, FOLDER)
    private val file = MutableStateFlow(folder.listFiles()?.filter { it.extension == "jpg" }?.maxByOrNull { it.lastModified() })

    /** Dónde está, o null si no se ha puesto ninguna. */
    val uri: Flow<String?> = file.map { it?.let(Uri::fromFile)?.toString() }

    /** Se recorta en cuadrado por el centro. Con otro nombre cada vez: con el mismo, seguiría saliendo la que ya está en memoria. False si no se pudo leer. */
    suspend fun set(from: Uri): Boolean {
        val whole = context.readBitmap(from, SIDE * 2) ?: return false
        val saved = withContext(Dispatchers.IO) {
            runCatching {
                val side = minOf(whole.width, whole.height)
                val square = Bitmap.createBitmap(whole, (whole.width - side) / 2, (whole.height - side) / 2, side, side)
                folder.mkdirs()
                val new = File(folder, "${UUID.randomUUID()}.jpg")
                check(new.outputStream().use { Bitmap.createScaledBitmap(square, SIDE, SIDE, true).compress(Bitmap.CompressFormat.JPEG, QUALITY, it) })
                new
            }.getOrNull()
        } ?: return false
        forget(except = saved)
        file.value = saved
        return true
    }

    suspend fun remove() {
        file.value = null
        forget(except = null)
    }

    private suspend fun forget(except: File?) = withContext(Dispatchers.IO) { folder.listFiles()?.filter { it != except }?.forEach(File::delete) }

    private companion object {
        const val FOLDER = "avatar"
        const val SIDE = 512
        const val QUALITY = 90
    }
}
