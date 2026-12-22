package com.schwarckstudio.lionfitness.ui.screens.routines.creation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.routines.creation.EditorScaffold
import com.schwarckstudio.lionfitness.ui.components.routines.creation.OptionSheet
import com.schwarckstudio.lionfitness.ui.components.routines.creation.PhaseEditor
import com.schwarckstudio.lionfitness.ui.components.routines.creation.PlanIdentity
import com.schwarckstudio.lionfitness.ui.components.routines.detail.DetailStat
import com.schwarckstudio.lionfitness.ui.components.routines.detail.DetailStats
import com.schwarckstudio.lionfitness.ui.navigation.EditorSessionEffect
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

@Composable
fun CreateProgramScreen(
    programId: String? = null,
    isEditMode: Boolean = false,
    onBack: () -> Unit,
    viewModel: CreateProgramViewModel = hiltViewModel()
) {
    val navigator = LocalNavigator.current
    val state by viewModel.state.collectAsState()
    val options by viewModel.options.collectAsState()
    val screen = Screen.CreateProgram(programId, isEditMode)
    var pickingFor by rememberSaveable { mutableStateOf<String?>(null) }

    EditorSessionEffect(screen, open = { viewModel.open(screen) }, close = viewModel::close)

    pickingFor?.let { phaseId ->
        OptionSheet(
            title = stringResource(R.string.editor_week_title),
            subtitle = stringResource(R.string.editor_week_subtitle),
            options = options,
            icon = UiIcons.Calendar,
            emptyText = stringResource(R.string.editor_no_weeklies),
            createText = stringResource(R.string.editor_new_weekly),
            onPick = { viewModel.addWeek(phaseId, it); pickingFor = null },
            onCreate = {
                viewModel.waitForWeek(phaseId)
                pickingFor = null
                navigator.navigate(Screen.CreateWeeklyRoutine())
            },
            onDismiss = { pickingFor = null }
        )
    }

    EditorScaffold(
        title = stringResource(if (isEditMode) R.string.editor_program_edit else R.string.create_program_title),
        saveText = stringResource(if (isEditMode) R.string.editor_save_changes else R.string.editor_program_save),
        missing = when {
            state.name.isBlank() -> stringResource(R.string.editor_missing_name)
            state.totalWeeks == 0 -> stringResource(R.string.editor_missing_weeks)
            else -> null
        },
        isSaving = state.isSaving,
        onSave = { viewModel.save(onBack) },
        onClose = onBack
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize(), contentPadding = padding, verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
            item(key = "identity") {
                PlanIdentity(
                    name = state.name,
                    onNameChange = viewModel::onNameChange,
                    placeholder = stringResource(R.string.editor_program_name_hint),
                    iconKey = state.iconKey,
                    onIconSelected = viewModel::onIconSelected,
                    fallbackIcon = UiIcons.Layers
                )
            }
            item(key = "stats") {
                DetailStats(
                    DetailStat(stringResource(R.string.program_duration_label), "${state.totalWeeks}", stringResource(R.string.profile_streak_unit), UiIcons.Clock),
                    DetailStat(stringResource(R.string.program_phases_label), "${state.phases.size}", icon = UiIcons.Layers)
                )
            }
            itemsIndexed(state.phases, key = { _, phase -> phase.id }) { index, phase ->
                val firstWeek = 1 + state.phases.take(index).sumOf { it.weeks.size }
                PhaseEditor(
                    number = index + 1,
                    firstWeek = firstWeek,
                    phase = phase,
                    onChange = viewModel::updatePhase,
                    onAddWeek = { pickingFor = phase.id },
                    onDuplicate = { viewModel.duplicatePhase(phase.id) },
                    onDelete = if (state.phases.size > 1) ({ viewModel.deletePhase(phase.id) }) else null,
                    modifier = Modifier.animateItem()
                )
            }
            item(key = "add") {
                LionButton(
                    stringResource(R.string.create_program_add_phase), viewModel::addPhase, Modifier.fillMaxWidth(),
                    style = LionButtonStyle.Outline, icon = UiIcons.Plus
                )
            }
        }
    }
}
