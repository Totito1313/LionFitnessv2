package com.schwarckstudio.lionfitness.wear.data

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.ParcelFileDescriptor
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.wear.watchfacepush.WatchFacePushManager
import androidx.wear.watchfacepush.WatchFacePushManagerFactory
import com.schwarckstudio.lionfitness.wear.BuildConfig
import java.io.File
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Las carátulas que vienen con la app. Se arman con `scripts/caratulas`; el nombre es el de su archivo y no se cambia. */
enum class Face(val file: String) { Body("body"), Board("board"), Iron("iron"), Depth("depth"), Figure("figure"), Rings("rings"), Week("week"), Month("month"), Orbit("orbit") }

/** Cómo quedó: puesta en la muñeca, guardada para elegirla a mano, o ni una cosa ni la otra. */
enum class FaceDone { Worn, Kept, Failed }

/** Pone las carátulas. El reloj guarda una de cada app: elegir otra cambia la que haya. Wear OS deja ponerla en la muñeca una sola vez; después la elige la persona, manteniendo pulsada la suya. */
class Faces(private val context: Context) {
    /** Hace falta Wear OS 6. La versión de depuración tiene otro nombre y el reloj no se las admite. */
    val isPossible: Boolean get() = Build.VERSION.SDK_INT >= 33 && BuildConfig.APPLICATION_ID == Owner && WatchFacePushManagerFactory.isSupported()

    val isAllowed: Boolean get() = context.checkSelfPermission(Permission) == PackageManager.PERMISSION_GRANTED

    /** La que está puesta; null, ninguna de las nuestras. */
    suspend fun worn(): Face? = calmly { manager -> manager.listWatchFaces().installedWatchFaceDetails.firstOrNull { manager.isWatchFaceActive(it.packageName) }?.let { one -> Face.entries.find { one.packageName == it.owner } } }

    suspend fun wear(face: Face): FaceDone = calmly { manager ->
        val mine = manager.listWatchFaces().installedWatchFaceDetails.firstOrNull()
        val wasWorn = mine != null && manager.isWatchFaceActive(mine.packageName)
        val slot = put(manager, face, mine?.slotId)
        if (wasWorn) return@calmly FaceDone.Worn
        try {
            if (isAllowed) manager.setWatchFaceAsActive(slot.slotId)
            if (isAllowed) FaceDone.Worn else FaceDone.Kept
        } catch (used: WatchFacePushManager.SetWatchFaceAsActiveException) {
            Log.i(Tag, "Ya se puso una vez: ahora la elige la persona", used)
            FaceDone.Kept
        }
    } ?: FaceDone.Failed

    /** Si la que guarda el reloj es de una versión anterior de la app, pone la nueva en su sitio: sigue puesta y con sus huecos. Una que ya no existe deja paso a la primera. */
    suspend fun refresh() = calmly { manager ->
        val mine = manager.listWatchFaces().installedWatchFaceDetails.firstOrNull() ?: return@calmly
        val face = Face.entries.find { it.owner == mine.packageName }
        val latest = context.assets.open("faces/version.txt").use { it.readBytes().decodeToString().trim().toLong() }
        if (face == null || mine.versionCode < latest) put(manager, face ?: Face.entries.first(), mine.slotId)
    }

    /** Guarda [face] en el reloj, en el sitio de otra ([slot]) o en uno nuevo. */
    @RequiresApi(33)
    private suspend fun put(manager: WatchFacePushManager, face: Face, slot: String?): WatchFacePushManager.WatchFaceDetails {
        val token = context.assets.open("faces/${face.file}.txt").use { it.readBytes().decodeToString().trim() }
        return withContext(Dispatchers.IO) {
            val copy = File(context.cacheDir, "${face.file}.apk")
            context.assets.open("faces/${face.file}.apk").use { from -> copy.outputStream().use { from.copyTo(it) } }
            ParcelFileDescriptor.open(copy, ParcelFileDescriptor.MODE_READ_ONLY)
        }.use { apk -> if (slot == null) manager.addWatchFace(apk, token) else manager.updateWatchFace(slot, apk, token) }
    }

    private val Face.owner get() = "$Owner.watchfacepush.$file"

    @RequiresApi(33)
    private fun manager(): WatchFacePushManager = WatchFacePushManagerFactory.createWatchFacePushManager(context)

    private suspend fun <T> calmly(work: suspend (WatchFacePushManager) -> T): T? {
        if (!isPossible || Build.VERSION.SDK_INT < 33) return null
        return try {
            work(manager())
        } catch (stop: CancellationException) {
            throw stop
        } catch (problem: IOException) {
            Log.w(Tag, "No se pudo leer", problem)
            null
        } catch (problem: Exception) {
            Log.w(Tag, "El reloj no la aceptó", problem)
            null
        }
    }

    companion object {
        private const val Tag = "Faces"
        private const val Owner = "com.schwarckstudio.lionfitness"
        const val Permission = "com.google.wear.permission.SET_PUSHED_WATCH_FACE_AS_ACTIVE"
    }
}
