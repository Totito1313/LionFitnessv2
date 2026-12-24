package com.schwarckstudio.lionfitness.ui.screens.routines.creation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.firstProgramWeek
import com.schwarckstudio.lionfitness.ui.components.exercises.RoutineMedal
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionPhrase
import com.schwarckstudio.lionfitness.ui.components.kit.PhrasePart
import com.schwarckstudio.lionfitness.ui.components.routines.creation.EditorScaffold
import com.schwarckstudio.lionfitness.ui.components.routines.creation.OptionSheet
import com.schwarckstudio.lionfitness.ui.components.routines.creation.PhaseActions
import com.schwarckstudio.lionfitness.ui.components.routines.creation.PhaseEditor
import com.schwarckstudio.lionfitness.ui.components.routines.creation.PlanIcon
import com.schwarckstudio.lionfitness.ui.components.routines.creation.PlanIdentity
import com.schwarckstudio.lionfitness.ui.navigation.EditorSessionEffect
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.LocalPlansTab
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.text
import com.schwarckstudio.lionfitness.util.weekStart
import java.time.LocalDate

/** Hasta cuántas semanas se ofrecen en la frase; con más, se añaden una a una. */
private const val MostWeeks = 16
private const val UsualWeeks = 4

/** Armar un programa: qué se busca y en cuánto tiempo, dicho en una frase que reparte las fases sola, y debajo cada fase con sus semanas. */
@Composable
fun CreateProgramScreen(
    programId: String? = null,
    isEditMode: Boolean = false,
    onBack: () -> Unit,
    viewModel: CreateProgramViewModel = hiltViewModel(),
    facts: EditorFactsViewModel = hiltViewModel()
) {
    val navigator = LocalNavigator.current
    val plansTab = LocalPlansTab.current
    val state by viewModel.state.collectAsState()
    val options by viewModel.options.collectAsState()
    val plans by facts.plans.collectAsState()
    val screen = Screen.CreateProgram(programId, isEditMode)
    // La fase y la semana para las que se elige un plan; sin semana, se añade una
    var pickingFor by rememberSaveable { mutableStateOf<Pair<String, Int?>?>(null) }

    EditorSessionEffect(screen, open = { viewModel.open(screen) }, close = viewModel::close)

    val weekly = plans?.weekly.orEmpty().associateBy { it.id }
    pickingFor?.let { (phaseId, index) ->
        OptionSheet(
            title = stringResource(if (index == null) R.string.editor_week_title else R.string.program_change_plan), subtitle = stringResource(R.string.editor_week_subtitle), options = options,
            emptyText = stringResource(R.string.editor_no_weeklies), createText = stringResource(R.string.editor_new_weekly),
            onPick = { if (index == null) viewModel.addWeek(phaseId, it) else viewModel.setWeek(phaseId, index, it); pickingFor = null },
            onCreate = {
                viewModel.waitForWeek(phaseId)
                pickingFor = null
                navigator.navigate(Screen.CreateWeeklyRoutine())
            },
            onDismiss = { pickingFor = null }
        ) { option -> weekly[option.id]?.week?.days?.firstNotNullOfOrNull { it }?.let { RoutineMedal(it, size = LionSize.Large) } }
    }

    var isFilled by rememberSaveable { mutableStateOf(false) }
    // Con un plan ya hecho las semanas salen puestas: se empieza cambiando y no desde cero
    val filler = options.find { weekly[it.id]?.isActive == true } ?: options.firstOrNull()
    LaunchedEffect(filler != null) {
        if (filler == null || isFilled || programId != null) return@LaunchedEffect
        isFilled = true
        if (state.totalWeeks == 0) viewModel.reshape(UsualWeeks, PhaseFocus.FUERZA, filler)
    }
    val first = state.start?.let(::firstProgramWeek)
    EditorScaffold(
        title = stringResource(if (isEditMode) R.string.editor_program_edit else R.string.program_new),
        saveText = stringResource(R.string.common_save),
        missing = when {
            state.totalWeeks == 0 -> stringResource(R.string.editor_missing_weeks)
            state.name.isBlank() -> stringResource(R.string.editor_missing_name)
            else -> null
        },
        isSaving = state.isSaving,
        onSave = { viewModel.save { plansTab(2); onBack() } },
        onClose = onBack,
        saveAndText = state.start?.let { stringResource(R.string.program_save_start, startText(it)) },
        onSaveAnd = { viewModel.save(begin = true) { plansTab(2); onBack() } }
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize(), contentPadding = padding, verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
            item(key = "identity") {
                PlanIdentity(state.name, viewModel::onNameChange, stringResource(R.string.editor_missing_name), state.iconKey, viewModel::onIconSelected) {
                    val routine = state.phases.firstNotNullOfOrNull { phase -> phase.weeks.firstNotNullOfOrNull { weekly[it.id]?.week?.days?.firstNotNullOfOrNull { day -> day } } }
                    if (state.iconKey == null && routine != null) RoutineMedal(routine) else PlanIcon(state.iconKey, UiIcons.Target)
                }
            }
            item(key = "phrase") { LionCard(Modifier.fillMaxWidth()) { ProgramPhrase(state, { weeks, aim -> viewModel.reshape(weeks, aim, filler) }, viewModel::onStartSelected) } }
            itemsIndexed(state.phases, key = { _, phase -> phase.id }) { index, phase ->
                val before = state.phases.take(index).sumOf { it.weeks.size }
                PhaseEditor(
                    number = index + 1, firstWeek = 1 + before, phase = phase, monday = first?.plusWeeks(before.toLong()), weekOf = { weekly[it]?.week },
                    actions = PhaseActions(
                        onChange = viewModel::updatePhase, onAddWeek = { pickingFor = phase.id to null }, onPickWeek = { pickingFor = phase.id to it }, onRemoveWeek = { viewModel.removeWeek(phase.id, it) },
                        onMoveWeek = { from, to -> viewModel.moveWeek(phase.id, from, to) }, onDuplicate = { viewModel.duplicatePhase(phase.id) }, onDelete = { viewModel.deletePhase(phase.id) }.takeIf { state.phases.size > 1 }
                    ),
                    modifier = Modifier.animateItem()
                )
            }
            item(key = "add") { LionButton(stringResource(R.string.program_add_phase), viewModel::addPhase, Modifier.fillMaxWidth(), style = LionButtonStyle.Secondary, icon = UiIcons.Plus) }
        }
    }
}

/** «4 semanas para ganar fuerza, empezando el lunes 28». Cambiar las semanas o la meta reparte las fases de nuevo. */
@Composable
private fun ProgramPhrase(state: CreateProgramState, onShape: (weeks: Int, aim: PhaseFocus) -> Unit, onStart: (LocalDate) -> Unit) {
    val weeks = state.totalWeeks
    val lengths = (1..maxOf(MostWeeks, weeks)).toList()
    val today = remember { LocalDate.now() }
    val starts = remember(today, state.start) { (listOf(today) + (1L..4L).map { today.weekStart().plusWeeks(it) } + listOfNotNull(state.start)).distinct().sorted() }
    LionPhrase(
        listOfNotNull(
            PhrasePart.Choice(lengths.map { pluralStringResource(R.plurals.program_weeks_count, it, it) }, if (weeks == 0) -1 else lengths.indexOf(weeks), stringResource(R.string.create_program_weeks)) { onShape(lengths[it], state.aim) },
            PhrasePart.Words(stringResource(R.string.create_made_for)),
            PhrasePart.Choice(PhaseFocus.aims.map { it.aim }, PhaseFocus.aims.indexOf(state.aim), stringResource(R.string.create_program_phase_focus)) { onShape(weeks.coerceAtLeast(1), PhaseFocus.aims[it]) },
            state.start?.let { PhrasePart.Words(stringResource(R.string.program_starting)) },
            state.start?.let { start -> PhrasePart.Choice(starts.map { startText(it) }, starts.indexOf(start), stringResource(R.string.program_start_title)) { onStart(starts[it]) } }
        ), style = LionType.question
    )
}

/** «hoy» o «el lunes 28». */
@Composable
private fun startText(day: LocalDate): String =
    if (day == LocalDate.now()) stringResource(R.string.program_today) else stringResource(R.string.program_on_day, day.text(if (day.month == LocalDate.now().month) "EEEEd" else "EEEEdMMMM", appLocale))
