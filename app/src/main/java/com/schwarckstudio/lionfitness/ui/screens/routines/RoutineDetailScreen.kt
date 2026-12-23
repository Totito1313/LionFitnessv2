package com.schwarckstudio.lionfitness.ui.screens.routines

import com.schwarckstudio.lionfitness.ui.components.routines.RoutineColorSheet
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.entity.RoutineEntity
import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSessionEntity
import com.schwarckstudio.lionfitness.domain.logic.NextLoad
import com.schwarckstudio.lionfitness.domain.logic.RoutineKind
import com.schwarckstudio.lionfitness.domain.model.PlannedLine
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.ui.components.common.ExpandableText
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseMark
import com.schwarckstudio.lionfitness.ui.components.exercises.color
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCell
import com.schwarckstudio.lionfitness.ui.components.kit.LionDropdownMenuItem
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionMiniBars
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSplitButton
import com.schwarckstudio.lionfitness.ui.components.kit.SectionTitle
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.routines.ReadOnlySets
import com.schwarckstudio.lionfitness.ui.components.routines.daysAgoText
import com.schwarckstudio.lionfitness.ui.components.routines.detail.DetailActions
import com.schwarckstudio.lionfitness.ui.components.routines.detail.DetailPoster
import com.schwarckstudio.lionfitness.ui.components.routines.detail.DetailScaffold
import com.schwarckstudio.lionfitness.ui.components.routines.detail.IconRow
import com.schwarckstudio.lionfitness.ui.components.routines.detail.MuscleFocusCard
import com.schwarckstudio.lionfitness.ui.components.routines.detail.PosterLine
import com.schwarckstudio.lionfitness.ui.components.routines.detail.PosterTags
import com.schwarckstudio.lionfitness.ui.components.routines.detail.PosterTitle
import com.schwarckstudio.lionfitness.ui.components.routines.toPlannedSet
import com.schwarckstudio.lionfitness.ui.components.workouts.why
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.ui.theme.readableOn
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.dayText
import com.schwarckstudio.lionfitness.util.durationText
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.ui.components.routines.planText
import com.schwarckstudio.lionfitness.util.weekDayName

private const val LAST_TIMES = 3
private const val BARS = 8

/** Para que «Hace 13 días» no se parta en dos renglones. */
private const val NO_BREAK = '\u00A0'

/** Una rutina: el cartel dice de qué va y el panel, qué lleva, qué probar la próxima vez y cómo fueron las demás. */
@Composable
fun RoutineDetailScreen(routineId: String, viewModel: RoutineDetailViewModel = hiltViewModel()) {
    val navigator = LocalNavigator.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val shareState by viewModel.shareState.collectAsStateWithLifecycle()
    LaunchedEffect(routineId) { viewModel.loadRoutine(routineId) }

    val routine = state.routine
    val look = state.look
    val color = look?.color ?: RoutineKind.Other.color
    var coloring by rememberSaveable { mutableStateOf(false) }
    if (coloring && look != null) RoutineColorSheet(look, { viewModel.setColor(routineId, it) }) { coloring = false }
    DetailScaffold(
        title = routine?.name ?: stringResource(R.string.detail_routine),
        isLoading = state.isLoading,
        error = state.error,
        isFavorite = routine?.isFavorite == true,
        actions = DetailActions(
            onEdit = { navigator.navigate(Screen.CreateRoutine(routineId, isEditMode = true)) },
            onDuplicate = { navigator.navigate(Screen.CreateRoutine(routineId, isEditMode = false)) },
            onShare = { viewModel.shareRoutine(routineId) },
            onToggleFavorite = { viewModel.toggleFavorite(routineId) },
            onDelete = { viewModel.softDeleteRoutine(routineId) { navigator.back() } },
            onColor = { coloring = true }
        ),
        usedIn = state.usedIn.map { it.name },
        shareState = shareState,
        onShareDismiss = viewModel::clearShareState,
        onBack = { navigator.back() },
        bottomButton = {
            val start = { navigator.navigate(Screen.ActiveWorkout(routineId)) }
            val last = look?.last
            if (last == null) LionButton(stringResource(R.string.detail_start_workout), start, Modifier.fillMaxWidth(), icon = UiIcons.Play, enabled = look?.exercises?.isNotEmpty() == true, tone = color)
            else LionSplitButton(
                stringResource(R.string.detail_start_workout), start, stringResource(R.string.program_more), Modifier.fillMaxWidth(), UiIcons.Play,
                fill = true, enabled = look.exercises.isNotEmpty(), tone = color
            ) { close -> LionDropdownMenuItem(stringResource(R.string.plans_repeat_last), { close(); navigator.navigate(Screen.RepeatWorkout(last.sessionId)) }, icon = UiIcons.Repeat) }
        },
        poster = DetailPoster(color, look?.shape, look?.kind ?: RoutineKind.Other, routine?.imageUrl) { if (routine != null && look != null) RoutinePoster(routine, look) }
    ) {
        if (routine == null || look == null) return@DetailScaffold
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            Text(
                "${pluralStringResource(R.plurals.detail_exercises, look.exercises.size, look.exercises.size)}, ${pluralStringResource(R.plurals.train_sets_count, look.sets, look.sets)}",
                Modifier.weight(1f).semantics { heading() }, LionTheme.colors.TextPrimary, style = LionType.title
            )
            state.usedIn.firstOrNull()?.let { plan ->
                LionButton(
                    if (plan.isActive && plan.days.size == 1) weekDayName(plan.days.single()) else plan.name, { navigator.navigate(Screen.WeeklyRoutineDetail(plan.id)) }, Modifier.weight(1f, fill = false),
                    LionButtonStyle.Secondary, LionButtonSize.Small, UiIcons.Calendar
                )
            }
        }
        // La descripción automática solo repite los nombres de los ejercicios, que ya están abajo
        if (!routine.description.isNullOrBlank() && look.exercises.none { routine.description.startsWith(it.name) }) ExpandableText(routine.description)
        PlannedLines(look, color) { navigator.navigate(Screen.ExerciseDetail(it)) }
        state.nextLoad?.let { (name, load) -> NextTime(name, load) }
        if (state.history.isNotEmpty()) History(state.history, color) { navigator.navigate(Screen.WorkoutDetail(it)) }
        val shares = look.mainMuscles.groupBy({ it.first.group.label }, { it.second.toFloat() }).mapValues { it.value.sum() }
        MuscleFocusCard(shares, work = look.work)
        if (state.usedIn.size > 1) Plans(state.usedIn) { navigator.navigate(Screen.WeeklyRoutineDetail(it)) }
    }
}

/** Lo que va escrito en el cartel: el nombre, cuánto dura, cuándo se hizo y las series de lo que más trabaja. */
@Composable
private fun ColumnScope.RoutinePoster(routine: RoutineEntity, look: RoutineLook) {
    PosterTitle(routine.name)
    PosterLine(
        listOfNotNull(look.minutes.takeIf { it > 0 }?.let { "$it min" }, routine.difficulty.label, look.last?.let { daysAgoText(it.day) })
            .joinToString(" · ") { it.replace(' ', NO_BREAK) }, Modifier.fillMaxWidth(0.6f)
    )
    val tags = listOfNotNull(
        (R.string.plans_favorite to UiIcons.HeartFilled).takeIf { routine.isFavorite }, (R.string.detail_imported to UiIcons.Share).takeIf { routine.isImported }, (R.string.detail_ai_made to UiIcons.Sparkle).takeIf { routine.isAiCreated }
    )
    if (tags.isNotEmpty()) PosterTags(tags.map { (text, icon) -> stringResource(text) to icon })
    Column(Modifier.padding(top = LionSpace.x16).heightIn(min = 170.dp), verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
        look.mainMuscles.take(3).forEach { (muscle, sets) ->
            Row(Modifier.semantics(mergeDescendants = true) { }, verticalAlignment = Alignment.CenterVertically) {
                Text(sets.toString(), Modifier.widthIn(min = LionSize.Small), LionTheme.colors.OnDark, style = LionType.headline)
                Text(
                    pluralStringResource(R.plurals.detail_sets_of, sets, muscle.label.lowercase()), Modifier.padding(start = LionSpace.x8), LionTheme.colors.OnDark,
                    style = LionType.control.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

/** Los ejercicios, con los de una superserie juntos. */
@Composable
private fun PlannedLines(routine: RoutineLook, color: Color, onOpen: (exerciseId: String) -> Unit) {
    if (routine.exercises.isEmpty()) {
        Text(stringResource(R.string.routine_no_exercises), style = LionType.body, color = LionTheme.colors.TextSecondary)
        return
    }
    // Una superserie son los que van seguidos con el mismo grupo
    val blocks = routine.exercises.fold(mutableListOf<MutableList<PlannedLine>>()) { all, line ->
        if (line.supersetId != null && all.lastOrNull()?.last()?.supersetId == line.supersetId) all.last() += line else all += mutableListOf(line)
        all
    }
    Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
        blocks.forEach { block ->
            if (block.size == 1) PlannedRow(block.single(), color, onOpen)
            else LionCell(Modifier.fillMaxWidth(), shape = LionShapes.RowPill, contentPadding = PaddingValues(LionSpace.x10)) {
                Row(Modifier.padding(horizontal = LionSpace.x6, vertical = LionSpace.x4), verticalAlignment = Alignment.CenterVertically) {
                    Icon(UiIcons.Repeat, null, tint = LionTheme.colors.TextPrimary, modifier = Modifier.size(LionIcon.Small))
                    Text(stringResource(R.string.detail_superset), Modifier.padding(start = LionSpace.x8), LionTheme.colors.TextPrimary, style = LionType.control.copy(fontWeight = FontWeight.Bold))
                }
                block.forEach { PlannedRow(it, color, onOpen) }
            }
        }
    }
}

@Composable
private fun PlannedRow(line: PlannedLine, color: Color, onOpen: (exerciseId: String) -> Unit) {
    var open by rememberSaveable(line.exerciseId) { mutableStateOf(false) }
    Column {
        Row(Modifier.fillMaxWidth().heightIn(min = LionSize.Row), verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f).pressable({ onOpen(line.exerciseId) }, scaleDown = LionTheme.tokens.motion.pressWide), verticalAlignment = Alignment.CenterVertically) {
                ExerciseMark(line.name, line.work, color, size = LionSize.Thumb)
                Column(Modifier.weight(1f).padding(horizontal = LionSpace.x12)) {
                    Text(line.name, style = LionType.title, color = LionTheme.colors.TextPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(line.planText(appLocale), style = LionType.secondary, color = LionTheme.colors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            LionIconButton(UiIcons.ChevronDown, stringResource(if (open) R.string.plan_collapse else R.string.plan_expand), { open = !open }, size = LionSize.Medium, expanded = open)
        }
        AnimatedVisibility(open) {
            Column(Modifier.padding(start = LionSpace.x4, bottom = LionSpace.x8)) { ReadOnlySets(line.sets.mapIndexed { index, set -> set.toPlannedSet(index + 1) }) }
        }
    }
}

/** Qué probar la próxima vez, y por qué. */
@Composable
private fun NextTime(exercise: String, load: NextLoad) {
    Row(Modifier.fillMaxWidth().padding(vertical = LionSpace.x4), horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
        Icon(UiIcons.Flame, null, tint = LionTheme.colors.GoldText, modifier = Modifier.padding(top = LionSpace.x2).size(LionIcon.Row))
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.detail_next_load, exercise, load.kilos.localText(2), load.reps), style = LionType.body.copy(fontWeight = FontWeight.SemiBold), color = LionTheme.colors.TextPrimary)
            Text(load.why(), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
        }
    }
}

/** Cuánto se movió cada vez, y las últimas para abrirlas. */
@Composable
private fun History(sessions: List<WorkoutSessionEntity>, color: Color, onOpen: (id: String) -> Unit) {
    var all by rememberSaveable { mutableStateOf(false) }
    val kilos = sessions.take(BARS).map { it.totalVolumeKg }.reversed()
    SectionTitle(stringResource(R.string.detail_last_times), Modifier.padding(top = LionSpace.x10)) {
        Text(pluralStringResource(R.plurals.detail_times, sessions.size, sessions.size), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
    }
    if (kilos.count { it > 0 } > 1) LionMiniBars(
        kilos, kilos.map { "${it.localText(0)} kg" }.joinToString(", "), Modifier.fillMaxWidth().height(LionTheme.tokens.poster.radius.dp + LionSpace.x32), color.readableOn(LionTheme.colors.CardBackground, 3f)
    )
    Column {
        (if (all) sessions else sessions.take(LAST_TIMES)).forEach { session ->
            Row(
                Modifier.fillMaxWidth().pressable({ onOpen(session.id) }, scaleDown = LionTheme.tokens.motion.pressWide).heightIn(min = LionSpace.touch), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)
            ) {
                Column(Modifier.weight(1f)) {
                    Text(dayText(session.startTime, appLocale), style = LionType.body.copy(fontWeight = FontWeight.SemiBold), color = LionTheme.colors.TextPrimary)
                    Text(durationText(session.durationSeconds), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
                }
                if (session.totalVolumeKg > 0) Text("${session.totalVolumeKg.localText(0)} kg", style = LionType.number, color = LionTheme.colors.TextPrimary)
                Icon(UiIcons.ChevronRight, null, tint = LionTheme.colors.TextTertiary, modifier = Modifier.size(LionIcon.Small))
            }
        }
        if (sessions.size > LAST_TIMES) LionButton(
            stringResource(if (all) R.string.detail_show_less else R.string.detail_show_all), { all = !all }, Modifier.fillMaxWidth(), LionButtonStyle.Ghost, LionButtonSize.Medium
        )
    }
}

@Composable
private fun Plans(plans: List<UsedIn>, onOpen: (id: String) -> Unit) {
    SectionTitle(stringResource(R.string.detail_used_in), Modifier.padding(top = LionSpace.x10))
    Column {
        plans.forEach { plan ->
            IconRow(
                UiIcons.Calendar, plan.name, plan.days.joinToString(", ") { weekDayName(it) }, if (plan.isActive) LionTheme.colors.PositiveText else LionTheme.colors.TextPrimary
            ) { onOpen(plan.id) }
        }
    }
}
