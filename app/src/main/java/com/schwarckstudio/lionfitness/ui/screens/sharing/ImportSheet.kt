package com.schwarckstudio.lionfitness.ui.screens.sharing

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.dto.remote.SharedContentDto
import com.schwarckstudio.lionfitness.data.model.Difficulty
import com.schwarckstudio.lionfitness.data.model.Resource
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionCell
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionTag
import com.schwarckstudio.lionfitness.ui.components.kit.LionTone
import com.schwarckstudio.lionfitness.ui.components.kit.LocalToasts
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import kotlinx.coroutines.flow.Flow

/** Lo que alguien compartió por enlace o QR: se muestra antes de guardarlo. */
@Composable
fun ImportSheet(sharedIds: Flow<String>, viewModel: ImportViewModel = hiltViewModel()) {
    val state by viewModel.importState.collectAsStateWithLifecycle()
    val toasts = LocalToasts.current
    LaunchedEffect(sharedIds) { sharedIds.collect(viewModel::fetchSharedContent) }

    val current = state ?: return
    if (current is Resource.Error) {
        val message = stringResource(R.string.import_error)
        LaunchedEffect(current) {
            toasts.show(message, LionTone.Warning)
            viewModel.dismiss()
        }
        return
    }
    val content = (current as? Resource.Success)?.data
    LionSheet(viewModel::dismiss, title = stringResource(R.string.import_title)) {
        if (content != null) SharedSummary(content)
        else Text(stringResource(R.string.import_loading), style = LionType.body, color = LionTheme.colors.TextSecondary)
        Spacer(Modifier.height(LionSpace.x18))
        LionButton(
            stringResource(R.string.import_save), viewModel::confirmImport, Modifier.fillMaxWidth(),
            loading = content == null, enabled = content != null
        )
    }
}

@Composable
private fun SharedSummary(content: SharedContentDto) {
    LionCell(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
        Text(content.title.orEmpty(), style = LionType.title, color = LionTheme.colors.TextPrimary)
        content.description?.takeIf { it.isNotBlank() }?.let {
            Text(it, style = LionType.secondary, color = LionTheme.colors.TextSecondary, maxLines = 4)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
            LionTag(
                stringResource(
                    when (content.type) {
                        "ROUTINE" -> R.string.import_type_routine
                        "PROGRAM" -> R.string.import_type_program
                        else -> R.string.import_type_weekly
                    }
                )
            )
            Difficulty.entries.find { it.name == content.difficulty }?.let { LionTag(it.label, icon = UiIcons.Level) }
            val count = content.itemCount ?: 0
            if (content.type == "ROUTINE" && count > 0) {
                LionTag(pluralStringResource(R.plurals.detail_exercises, count, count), icon = UiIcons.Barbell)
            }
        }
    }
}
