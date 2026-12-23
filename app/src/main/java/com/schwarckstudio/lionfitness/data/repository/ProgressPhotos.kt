package com.schwarckstudio.lionfitness.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.core.content.FileProvider
import com.schwarckstudio.lionfitness.data.local.dao.JournalDao
import com.schwarckstudio.lionfitness.data.local.entity.ProgressPhotoEntity
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.data.model.PhotoPose
import com.schwarckstudio.lionfitness.util.readBitmap
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.time.LocalDate
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Las fotos de progreso. Viven en la carpeta privada de la app: no salen en la galería, no van a la copia de Google y ningún
 * servidor las ve. Solo salen del teléfono en la copia de seguridad que hace la persona.
 */
@Singleton
class ProgressPhotos @Inject constructor(@ApplicationContext private val context: Context, private val journal: JournalDao) {
    private val folder = File(context.filesDir, FOLDER)

    /** De la más antigua a la más reciente. Si falta el archivo, como en un teléfono nuevo sin la copia, la foto no se enseña. */
    val all: Flow<List<ProgressPhotoEntity>> = journal.getPhotos().map { photos -> photos.filter { fileOf(it).exists() } }.flowOn(Dispatchers.IO)

    fun fileOf(photo: ProgressPhotoEntity): File = File(folder, photo.fileName)

    /** Dónde deja la cámara la foto. Es de usar y tirar: la buena se guarda con [add]. */
    fun forCamera(): Uri {
        val file = File(context.cacheDir, "$CAMERA/photo.jpg").apply { parentFile?.mkdirs(); delete() }
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    /** Se guarda otra vez, más pequeña y sin los datos que la cámara mete dentro, como el sitio donde se hizo. False si no se pudo. */
    suspend fun add(from: Uri, day: LocalDate, pose: PhotoPose, muscle: Muscle?, note: String?): Boolean {
        val bitmap = context.readBitmap(from, LONGEST) ?: return false
        val id = UUID.randomUUID().toString()
        val photo = ProgressPhotoEntity(id, day.toEpochDay(), pose, muscle, "$id.jpg", note?.trim()?.ifEmpty { null })
        val saved = withContext(Dispatchers.IO) {
            runCatching {
                folder.mkdirs()
                // Entera antes de darle su nombre: si se corta, no queda media foto
                val half = File(folder, "$id.tmp")
                check(half.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, QUALITY, it) })
                check(half.renameTo(fileOf(photo)))
            }.isSuccess
        }
        if (saved) journal.savePhoto(photo) else File(folder, "$id.tmp").delete()
        withContext(Dispatchers.IO) { File(context.cacheDir, CAMERA).listFiles()?.forEach(File::delete) }
        return saved
    }

    suspend fun remove(photo: ProgressPhotoEntity) {
        journal.deletePhoto(photo.id)
        withContext(Dispatchers.IO) { fileOf(photo).delete() }
    }

    companion object {
        const val FOLDER = "progress_photos"
        private const val CAMERA = "camera"
        private const val LONGEST = 2_048
        private const val QUALITY = 90
    }
}
