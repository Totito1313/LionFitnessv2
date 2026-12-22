package com.schwarckstudio.lionfitness.data.local

import android.content.Context
import android.util.AtomicFile
import android.util.Log
import com.schwarckstudio.lionfitness.domain.manager.WorkoutDraft
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileNotFoundException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * El entrenamiento a medias, en un archivo aparte de la base de datos: Android puede cerrar la app
 * entre dos series, y lo anotado tiene que seguir ahí al volver.
 */
@Singleton
class WorkoutDraftStore @Inject constructor(@ApplicationContext context: Context) {
    private val file = AtomicFile(File(context.filesDir, "active_workout.json"))
    private val json = Json { ignoreUnknownKeys = true }
    private val lock = Mutex()

    suspend fun save(draft: WorkoutDraft) = write { out -> out.write(json.encodeToString(draft).toByteArray()) }

    suspend fun load(): WorkoutDraft? = withContext(Dispatchers.IO) {
        lock.withLock {
            try {
                json.decodeFromString<WorkoutDraft>(file.readFully().decodeToString())
            } catch (e: FileNotFoundException) {
                null
            } catch (e: Exception) {
                // Un archivo que no se entiende no puede impedir que se abra la app
                Log.e("WorkoutDraftStore", "Could not read the workout in progress", e)
                null
            }
        }
    }

    suspend fun clear() = withContext(Dispatchers.IO) { lock.withLock { file.delete() } }

    private suspend fun write(block: (java.io.OutputStream) -> Unit) = withContext(Dispatchers.IO) {
        lock.withLock {
            var out: java.io.FileOutputStream? = null
            try {
                out = file.startWrite()
                block(out)
                file.finishWrite(out)
            } catch (e: java.io.IOException) {
                Log.e("WorkoutDraftStore", "Could not save the workout in progress", e)
                out?.let(file::failWrite)
            }
        }
    }
}
