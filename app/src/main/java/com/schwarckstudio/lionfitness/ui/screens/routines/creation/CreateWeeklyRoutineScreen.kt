package com.schwarckstudio.lionfitness.ui.screens.routines.creation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.components.kit.Hairline
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.routines.creation.EditorScaffold
import com.schwarckstudio.lionfitness.ui.components.routines.creation.OptionSheet
import com.schwarckstudio.lionfitness.ui.components.routines.creation.PlanIdentity
import com.schwarckstudio.lionfitness.ui.components.routines.detail.DetailStat
import com.schwarckstudio.lionfitness.ui.components.routines.detail.DetailStats
import com.schwarckstudio.lionfitness.ui.components.routines.detail.MuscleFocusCard
import com.schwarckstudio.lionfitness.ui.navigation.EditorSessionEffect
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

private val DayNames = listOf(
    R.string.day_monday, R.string.day_tuesday, R.string.day_wednesday, R.string.day_thursday,
    R.string.day_friday, R.string.day_saturday, R.string.day_sunday
)

@Composable
fun CreateWeeklyRoutineScreen(
    weeklyRoutineId: String? = null,
    isEditMode: Boolean = false,
    viewModel: CreateWeeklyRoutineViewModel = hiltViewModel()
) {
    val navigator = LocalNavigator.current
    val state by viewModel.state.collectAsState()
    val options by viewModel.options.collectAsState()
    val screen = Screen.CreateWeeklyRoutine(weeklyRoutineId, isEditMode)
    var pickingFor by rememberSaveable { mutableStateOf<Int?>(null) }

    EditorSessionEffect(screen, open = { viewModel.open(screen) }, close = viewModel::close)

    pickingFor?.let { day ->
        OptionSheet(
            title = stringResource(DayNames[day]),
            subtitle = stringResource(R.string.editor_day_subtitle),
            options = options,
            icon = UiIcons.Barbell,
            emptyText = stringResource(R.string.editor_no_routines),
            createText = stringResource(R.string.editor_new_routine),
            onPick = { viewModel.addToDay(day, it); pickingFor = null },
            onCreate = {
                viewModel.waitForRoutine(day)
                pickingFor = null
                navigator.navigate(Screen.CreateRoutine())
            },
            onDismiss = { pickingFor = null }
        )
    }

    EditorScaffold(
        title = stringResource(if (isEditMode) R.string.editor_weekly_edit else R.string.editor_weekly_new),
        saveText = stringResource(if (isEditMode) R.string.editor_save_changes else R.string.editor_weekly_save),
        missing = when {
            state.name.isBlank() -> stringResource(R.string.editor_missing_name)
            state.trainingDays == 0 -> stringResource(R.string.editor_missing_days)
            else -> null
        },
        isSaving = state.isSaving,
        onSave = { viewModel.save { navigator.back() } },
        onClose = { navigator.back() }
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize(), contentPadding = padding, verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
            item {
                PlanIdentity(
                    name = state.name,
                    onNameChange = viewModel::onNameChange,
                    placeholder = stringResource(R.string.editor_weekly_name_hint),
                    iconKey = state.iconKey,
                    onIconSelected = viewModel::onIconSelected,
                    fallbackIcon = UiIcons.Calendar
                )
            }
            item {
                DetailStats(
                    DetailStat(stringResource(R.string.weekly_routine_days_label), "${state.trainingDays}", "/ 7", UiIcons.Calendar),
                    DetailStat(stringResource(R.string.detail_time_per_week), "${state.minutes}", "min", UiIcons.Clock)
                )
            }
            item {
                LionCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = LionSpace.x16, vertical = LionSpace.x4)) {
                    state.days.forEachIndexed { day, routines ->
                        if (day > 0) Hairline()
                        DayEditor(
                            name = stringResource(DayNames[day]),
                            routines = routines,
                            onAdd = { pickingFor = day },
                            onRemove = { viewModel.removeFromDay(day, it) }
                        )
                    }
                }
            }
            item { MuscleFocusCard(state.muscleFocus) }
        }
    }
}

@Composable
private fun DayEditor(name: String, routines: List<RoutineOption>, onAdd: () -> Unit, onRemove: (id: String) -> Unit) {
    val training = routines.isNotEmpty()
    Row(Modifier.fillMaxWidth().heightIn(min = LionSize.Row).padding(vertical = LionSpace.x10), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(LionSize.Large).background(if (training) LionTheme.colors.TextPrimary else LionTheme.colors.Cell, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = name.take(3),
                style = LionType.secondary.copy(fontWeight = FontWeight.SemiBold),
                color = if (training) LionTheme.colors.Background else LionTheme.colors.TextSecondary
            )
        }
        Column(Modifier.weight(1f).padding(start = LionSpace.x12), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            if (!training) Text(stringResource(R.string.weekly_routine_rest_day), style = LionType.body, color = LionTheme.colors.TextSecondary)
            routines.forEach { routine ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            routine.name, style = LionType.body.copy(fontWeight = FontWeight.SemiBold),
                            color = LionTheme.colors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                        Text("${routine.minutes} min", style = LionType.secondary, color = LionTheme.colors.TextSecondary)
                    }
                    LionIconButton(
                        icon = UiIcons.Close,
                        contentDescription = stringResource(R.string.editor_remove_item, routine.name),
                        onClick = { onRemove(routine.id) },
                        size = LionSize.Medium,
                        background = Color.Transparent,
                        tint = LionTheme.colors.TextTertiary
                    )
                }
            }
        }
        LionIconButton(UiIcons.Plus, stringResource(R.string.editor_add_to_day, name), onAdd, size = LionSize.Medium)
    }
}
