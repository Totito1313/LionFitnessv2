package com.schwarckstudio.lionfitness.ui.screens.settings

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.backup.BackupContents
import com.schwarckstudio.lionfitness.data.backup.BackupFromNewerApp
import com.schwarckstudio.lionfitness.data.backup.BackupManager
import com.schwarckstudio.lionfitness.data.backup.OpenedBackup
import com.schwarckstudio.lionfitness.data.backup.UnreadableBackup
import com.schwarckstudio.lionfitness.data.repository.AuthRepository
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.data.repository.UserRepository
import com.schwarckstudio.lionfitness.domain.logic.HistoryCsv
import com.schwarckstudio.lionfitness.domain.manager.ActiveWorkoutManager
import com.schwarckstudio.lionfitness.domain.usecase.GetWorkoutReportsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.io.OutputStream
import java.util.Locale
import javax.inject.Inject
import com.schwarckstudio.lionfitness.data.local.BundledCatalog

enum class BackupTask { Save, Restore, Export }

/** Lo que trae la copia elegida y lo que se perdería al usarla. */
data class RestoreOffer(val backup: OpenedBackup, val now: BackupContents, val isUndo: Boolean)

data class BackupUiState(
    val lastSaved: Long? = null,
    /** De cuándo es lo que había antes de recuperar la última copia. Null si no se ha recuperado ninguna. */
    val previousDate: Long? = null,
    val running: BackupTask? = null,
    val offer: RestoreOffer? = null,
    /** El resultado, para decirlo una vez. */
    @StringRes val message: Int? = null
)

@HiltViewModel
class BackupViewModel @Inject constructor(
    private val backups: BackupManager,
    private val settings: SettingsRepository,
    private val auth: AuthRepository,
    private val workout: ActiveWorkoutManager,
    private val getReports: GetWorkoutReportsUseCase,
    private val catalog: BundledCatalog,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val state = MutableStateFlow(BackupUiState(previousDate = backups.previousDate))
    val uiState: StateFlow<BackupUiState> = combine(state, settings.lastBackup) { state, last -> state.copy(lastSaved = last) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), state.value)

    fun save(to: Uri) = run(BackupTask.Save, R.string.backup_save_failed) {
        writeWhole(to) { backups.write(it) }
        settings.setLastBackup(System.currentTimeMillis())
        R.string.backup_saved
    }

    fun export(to: Uri) = run(BackupTask.Export, R.string.backup_export_failed) {
        val reports = getReports().first()
        // El de su región, no el del idioma de la app: es el que usará su hoja de cálculo
        val csv = HistoryCsv.of(reports, Locale.getDefault(Locale.Category.FORMAT))
        writeWhole(to) { out -> out.write(("\uFEFF" + csv).toByteArray()) }
        R.string.backup_exported
    }

    fun open(from: Uri) = offer(isUndo = false) { (context.contentResolver.openInputStream(from) ?: throw IOException("No se abre")).use { backups.open(it) } }

    fun openPrevious() = offer(isUndo = true) { backups.openPrevious() }

    private fun offer(isUndo: Boolean, open: suspend () -> OpenedBackup) = run(BackupTask.Restore, R.string.backup_unreadable) {
        // Sus ejercicios podrían no estar en la copia, y entonces no se podría guardar
        if (workout.state.value.isActive) return@run R.string.backup_workout_in_progress
        val backup = open()
        state.update { it.copy(offer = RestoreOffer(backup, backups.current(), isUndo)) }
        null
    }

    fun dismissOffer() = state.update { it.copy(offer = null) }

    fun restore() {
        val offer = state.value.offer ?: return
        dismissOffer()
        run(BackupTask.Restore, R.string.backup_restore_failed) {
            backups.restore(offer.backup, auth.getCurrentUser()?.id ?: UserRepository.GUEST_ID)
            // Una copia de una versión anterior puede no traer los ejercicios que se añadieron después
            catalog.install(settings.language.first())
            state.update { it.copy(previousDate = backups.previousDate) }
            R.string.backup_restored
        }
    }

    fun messageShown() = state.update { it.copy(message = null) }

    /** Una cosa a la vez. [action] devuelve qué decir al acabar, o null. */
    private fun run(task: BackupTask, @StringRes failed: Int, action: suspend () -> Int?) {
        if (state.value.running != null) return
        state.update { it.copy(running = task) }
        viewModelScope.launch {
            val message = try {
                action()
            } catch (e: CancellationException) {
                throw e
            } catch (e: BackupFromNewerApp) {
                R.string.backup_too_new
            } catch (e: UnreadableBackup) {
                Log.w("Backup", "No es una copia", e)
                R.string.backup_unreadable
            } catch (e: Exception) {
                Log.e("Backup", "Falló $task", e)
                failed
            }
            state.update { it.copy(running = null, message = message) }
        }
    }

    /** Primero entero en la app y luego a donde se eligió: así un fallo a medias no deja un archivo que parece bueno. */
    private suspend fun writeWhole(to: Uri, write: suspend (OutputStream) -> Unit) = withContext(Dispatchers.IO) {
        val file = File.createTempFile("export", null, context.cacheDir)
        try {
            file.outputStream().use { write(it) }
            (context.contentResolver.openOutputStream(to, "wt") ?: throw IOException("No se abre")).use { out -> file.inputStream().use { it.copyTo(out) } }
        } finally {
            file.delete()
        }
    }
}
