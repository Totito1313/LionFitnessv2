package com.schwarckstudio.lionfitness.data

import android.app.ActivityManager
import android.app.ApplicationExitInfo
import android.content.Context
import android.os.Build
import android.util.Log
import com.schwarckstudio.lionfitness.BuildConfig
import com.schwarckstudio.lionfitness.domain.logic.FaultKind
import com.schwarckstudio.lionfitness.domain.logic.FaultPlace
import com.schwarckstudio.lionfitness.domain.logic.FaultReport
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.IOException
import java.time.Instant
import java.time.temporal.ChronoUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Los fallos de la app, guardados en el teléfono. No se manda nada solo: se ofrece al volver a abrirla y lo envía la persona. */
@Singleton
class FaultStore @Inject constructor(@ApplicationContext private val context: Context) {
    private val told = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private val file = File(context.filesDir, FILE)

    /** El fallo que aún no se ha enseñado, o null. Los cierres los apunta la app al caerse; si se quedó parada o cayó por dentro, lo sabe Android. */
    suspend fun unseen(): String? = withContext(Dispatchers.IO) {
        try {
            noteFromAndroid()
            file.takeIf { it.exists() && it.lastModified() > told.getLong(SEEN, 0) }?.readText()
        } catch (e: IOException) {
            Log.w("Faults", "No se pudo leer el informe: ${e.javaClass.simpleName}")
            null
        }
    }

    /** El último, aunque ya se haya enseñado. */
    suspend fun last(): String? = withContext(Dispatchers.IO) { file.takeIf { it.exists() }?.let { runCatching { it.readText() }.getOrNull() } }

    fun seen() = told.edit().putLong(SEEN, System.currentTimeMillis()).apply()

    private fun noteFromAndroid() {
        val since = told.getLong(LOOKED, 0)
        val exits = context.getSystemService(ActivityManager::class.java).getHistoricalProcessExitReasons(null, 0, MOST_EXITS)
        told.edit().putLong(LOOKED, System.currentTimeMillis()).apply()
        // La primera vez no se rebusca en lo de antes de instalar esta versión
        if (since == 0L) return
        val exit = exits.firstOrNull { it.timestamp > since && (it.reason == ApplicationExitInfo.REASON_ANR || it.reason == ApplicationExitInfo.REASON_CRASH_NATIVE) } ?: return
        val isFrozen = exit.reason == ApplicationExitInfo.REASON_ANR
        // Lo de un cierre por dentro viene en binario: con saber que fue eso basta
        val trace = if (isFrozen) exit.traceInputStream?.bufferedReader()?.use { FaultReport.mainThread(it.readText()) }.orEmpty() else ""
        file.writeText(FaultReport.text(if (isFrozen) FaultKind.Frozen else FaultKind.Native, place(), Instant.ofEpochMilli(exit.timestamp).truncatedTo(ChronoUnit.SECONDS).toString(), trace))
    }

    companion object {
        private const val PREFS = "faults"
        private const val SEEN = "seen"
        private const val LOOKED = "looked"
        private const val FILE = "fault.txt"
        private const val MOST_EXITS = 5

        private fun place() = FaultPlace("${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})", Build.VERSION.SDK_INT, "${Build.MANUFACTURER} ${Build.MODEL}")

        /** Lo primero que hace la app. Apunta el fallo y deja que Android siga como siempre. */
        fun watch(context: Context) {
            val before = Thread.getDefaultUncaughtExceptionHandler()
            Thread.setDefaultUncaughtExceptionHandler { thread, error ->
                try {
                    File(context.filesDir, FILE).writeText(FaultReport.text(FaultKind.Crash, place(), Instant.now().truncatedTo(ChronoUnit.SECONDS).toString(), FaultReport.of(error)))
                } catch (e: Throwable) {
                    // Ya se está cayendo: que no lo tape otro fallo
                }
                before?.uncaughtException(thread, error)
            }
        }
    }
}
