package com.schwarckstudio.lionfitness.ui.screens.routines.creation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.SetGoals
import com.schwarckstudio.lionfitness.domain.logic.completeWeek
import com.schwarckstudio.lionfitness.domain.logic.nextStep
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.ui.components.exercises.RoutineMedal
import com.schwarckstudio.lionfitness.ui.components.kit.GroupPiece
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonGroup
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.ListLabel
import com.schwarckstudio.lionfitness.ui.components.routines.creation.CarriedRoutine
import com.schwarckstudio.lionfitness.ui.components.routines.creation.DaySheet
import com.schwarckstudio.lionfitness.ui.components.routines.creation.EditorScaffold
import com.schwarckstudio.lionfitness.ui.components.routines.creation.OptionSheet
import com.schwarckstudio.lionfitness.ui.components.routines.creation.PlanBoard
import com.schwarckstudio.lionfitness.ui.components.routines.creation.PlanCoverage
import com.schwarckstudio.lionfitness.ui.components.routines.creation.PlanDrag
import com.schwarckstudio.lionfitness.ui.components.routines.creation.PlanIcon
import com.schwarckstudio.lionfitness.ui.components.routines.creation.PlanIdentity
import com.schwarckstudio.lionfitness.ui.components.routines.creation.RoutineTray
import com.schwarckstudio.lionfitness.ui.components.routines.creation.dayName
import com.schwarckstudio.lionfitness.ui.navigation.EditorSessionEffect
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.LocalPlansTab
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

/** Armar una semana: las rutinas se arrastran a su día y se ve en el momento qué va cubriendo y qué falta. */
@Composable
fun CreateWeeklyRoutineScreen(
    weeklyRoutineId: String? = null,
    isEditMode: Boolean = false,
    viewModel: CreateWeeklyRoutineViewModel = hiltViewModel(),
    facts: EditorFactsViewModel = hiltViewModel()
) {
    val navigator = LocalNavigator.current
    val plansTab = LocalPlansTab.current
    val state by viewModel.state.collectAsState()
    val options by viewModel.options.collectAsState()
    val known by facts.context.collectAsState()
    val plans by facts.plans.collectAsState()
    val screen = Screen.CreateWeeklyRoutine(weeklyRoutineId, isEditMode)
    var pickingFor by rememberSaveable { mutableStateOf<Int?>(null) }
    var looking by rememberSaveable { mutableStateOf<Int?>(null) }
    val drag = remember { PlanDrag() }
    var origin by remember { mutableStateOf(Offset.Zero) }

    EditorSessionEffect(screen, open = { viewModel.open(screen) }, close = viewModel::close)

    val looks = plans?.routines.orEmpty().map { it.look }
    val byId = looks.associateBy { it.id }
    val days = state.days.map { day -> day.map { byId[it.id] ?: RoutineLook(it.id, it.name, minutes = it.minutes) } }
    val goals = known?.facts?.goals.orEmpty()
    val progress = remember(days, goals) { SetGoals.progress(days.flatMapIndexed { day, there -> there.flatMap { it.on(day) } }, goals) }
    val step = remember(days, looks, goals) { nextStep(days, looks, goals) }
    val drop = { routine: RoutineLook, from: Int?, to: Int -> if (from == null) viewModel.addById(to, routine.id) else viewModel.move(from, to, routine.id) }
    val toNewRoutine = { day: Int? ->
        if (day != null) viewModel.waitForRoutine(day)
        navigator.navigate(Screen.CreateRoutine())
    }

    pickingFor?.let { day ->
        OptionSheet(
            title = dayName(day), subtitle = stringResource(R.string.editor_day_subtitle), options = options, emptyText = stringResource(R.string.editor_no_routines), createText = stringResource(R.string.editor_new_routine),
            onPick = { viewModel.addToDay(day, it); pickingFor = null }, onCreate = { pickingFor = null; toNewRoutine(day) }, onDismiss = { pickingFor = null }
        ) { option -> byId[option.id]?.let { RoutineMedal(it, size = LionSize.Large) } }
    }
    looking?.let { day ->
        // Al quitar la última ya no hay nada que mirar
        if (days[day].isEmpty()) looking = null
        else DaySheet(day, days[day], { viewModel.removeFromDay(day, it) }, { looking = null; pickingFor = day }) { looking = null }
    }

    EditorScaffold(
        title = stringResource(if (isEditMode) R.string.editor_weekly_edit else R.string.plan_new_weekly),
        saveText = stringResource(R.string.common_save),
        missing = when {
            state.trainingDays == 0 -> stringResource(R.string.editor_missing_days)
            state.name.isBlank() -> stringResource(R.string.editor_missing_name)
            else -> null
        },
        isSaving = state.isSaving,
        onSave = { viewModel.save { plansTab(1); navigator.back() } },
        onClose = { navigator.back() },
        saveAndText = stringResource(R.string.plan_save_use), onSaveAnd = { viewModel.save(use = true) { plansTab(1); navigator.back() } }
    ) { padding ->
        val side = Modifier.padding(horizontal = LionSpace.x16)
        Column(
            Modifier.fillMaxSize().onGloballyPositioned { origin = it.positionInWindow() }.verticalScroll(rememberScrollState(), enabled = drag.routine == null)
                .padding(top = padding.calculateTopPadding(), bottom = padding.calculateBottomPadding()), verticalArrangement = Arrangement.spacedBy(LionSpace.x10)
        ) {
            val first = days.firstNotNullOfOrNull { it.firstOrNull() }
            PlanIdentity(state.name, viewModel::onNameChange, stringResource(R.string.editor_missing_name), state.iconKey, viewModel::onIconSelected, side) {
                if (state.iconKey == null && first != null) RoutineMedal(first) else PlanIcon(state.iconKey, UiIcons.Week)
            }
            PlanBoard(days, drag, { if (days[it].isEmpty()) pickingFor = it else looking = it }, drop, side)
            if (progress.isNotEmpty()) PlanCoverage(progress, state.trainingDays, step, { viewModel.addById(it.day, it.routine.id) }, side)
            if (looks.isNotEmpty()) {
                ListLabel(stringResource(R.string.plan_your_routines), side.padding(top = LionSpace.x8), stringResource(R.string.plan_drag_hint))
                val free = days.indices.filter { days[it].isEmpty() }
                RoutineTray(looks, state.routines.map { it.id }.toSet(), drag, { routine -> (nextStep(days, listOf(routine), goals)?.day ?: free.firstOrNull())?.let { viewModel.addById(it, routine.id) } }, drop)
            }
            LionButtonGroup(
                listOf(
                    GroupPiece({ toNewRoutine(null) }, stringResource(R.string.create_routine_new), UiIcons.Plus),
                    GroupPiece({ completeWeek(days, looks, goals).forEach { viewModel.addById(it.day, it.routine.id) } }, stringResource(R.string.plan_complete), UiIcons.Sparkle, enabled = step != null)
                ), side, size = LionButtonSize.Large, fill = true
            )
        }
        CarriedRoutine(drag, origin)
    }
}
