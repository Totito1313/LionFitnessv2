package com.schwarckstudio.lionfitness.ui.screens.settings

import android.content.ActivityNotFoundException
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.CreateDocument
import androidx.activity.result.contract.ActivityResultContracts.OpenDocument
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.backup.BackupContents
import com.schwarckstudio.lionfitness.ui.components.kit.LionConfirmSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionGroup
import com.schwarckstudio.lionfitness.ui.components.kit.LionRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionTone
import com.schwarckstudio.lionfitness.ui.components.kit.LocalToasts
import com.schwarckstudio.lionfitness.ui.components.kit.RowDivider
import com.schwarckstudio.lionfitness.ui.screens.bring.rememberBringHistory
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.dayText
import java.time.LocalDate

/** Llevarse lo entrenado: una copia de todo, volver a ella, y el historial para una hoja de cálculo. */
@Composable
fun BackupSection(viewModel: BackupViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val toasts = LocalToasts.current
    val locale = appLocale
    val save = rememberLauncherForActivityResult(CreateDocument("application/zip")) { uri -> uri?.let(viewModel::save) }
    val export = rememberLauncherForActivityResult(CreateDocument("text/csv")) { uri -> uri?.let(viewModel::export) }
    val open = rememberLauncherForActivityResult(OpenDocument()) { uri -> uri?.let(viewModel::open) }
    val noFiles = stringResource(R.string.backup_no_file_app)
    fun <T> pick(launcher: ManagedActivityResultLauncher<T, *>, input: T) = try {
        launcher.launch(input)
    } catch (e: ActivityNotFoundException) {
        toasts.show(noFiles, LionTone.Warning)
    }

    val message = state.message?.let { stringResource(it) }
    LaunchedEffect(message) {
        if (message != null) {
            toasts.show(message, if (state.message in Done) LionTone.Success else LionTone.Warning)
            viewModel.messageShown()
        }
    }
    state.offer?.let { offer ->
        val saved = offer.backup.contents
        LionConfirmSheet(
            title = stringResource(if (offer.isUndo) R.string.backup_undo_title else R.string.backup_restore_title),
            message = stringResource(R.string.backup_restore_message, dayText(saved.createdAt, locale), saved.text(), offer.now.text()),
            confirmText = stringResource(R.string.backup_restore_confirm),
            onConfirm = viewModel::restore, onDismissRequest = viewModel::dismissOffer, icon = UiIcons.History
        )
    }

    val idle = state.running == null
    LionGroup(stringResource(R.string.backup_title)) {
        LionRow(
            stringResource(R.string.backup_save), icon = UiIcons.Save,
            subtitle = when {
                state.running == BackupTask.Save -> stringResource(R.string.backup_working)
                else -> state.lastSaved?.let { stringResource(R.string.backup_last, dayText(it, locale)) } ?: stringResource(R.string.backup_save_note)
            },
            onClick = { pick(save, "LionFitness ${LocalDate.now()}.zip") }.takeIf { idle }
        )
        RowDivider()
        LionRow(
            stringResource(R.string.backup_restore), icon = UiIcons.History,
            subtitle = stringResource(if (state.running == BackupTask.Restore) R.string.backup_working else R.string.backup_restore_note),
            // Según de dónde venga, el mismo archivo se anuncia con un tipo u otro
            onClick = { pick(open, arrayOf("application/zip", "application/x-zip-compressed", "application/octet-stream")) }.takeIf { idle }
        )
        state.previousDate?.let { date ->
            RowDivider()
            LionRow(
                stringResource(R.string.backup_undo), icon = UiIcons.Undo, subtitle = stringResource(R.string.backup_undo_note, dayText(date, locale)),
                onClick = viewModel::openPrevious.takeIf { idle }
            )
        }
        RowDivider()
        val bring = rememberBringHistory()
        LionRow(
            stringResource(R.string.bring_row), icon = UiIcons.ArrowDown, subtitle = stringResource(if (bring.isWorking) R.string.backup_working else R.string.bring_row_note),
            onClick = bring.start.takeIf { idle && !bring.isWorking }
        )
        RowDivider()
        LionRow(
            stringResource(R.string.backup_export), icon = UiIcons.Share,
            subtitle = stringResource(if (state.running == BackupTask.Export) R.string.backup_working else R.string.backup_export_note),
            onClick = { pick(export, "LionFitness ${LocalDate.now()}.csv") }.takeIf { idle }
        )
    }
}

/** Lo que salió bien; lo demás que se dice es que algo no se pudo. */
private val Done = setOf(R.string.backup_saved, R.string.backup_exported, R.string.backup_restored)

/** "48 entrenamientos y 6 rutinas". */
@Composable
private fun BackupContents.text() = stringResource(
    R.string.backup_contents,
    pluralStringResource(R.plurals.backup_workouts, workouts, workouts), pluralStringResource(R.plurals.backup_routines, routines, routines)
)
