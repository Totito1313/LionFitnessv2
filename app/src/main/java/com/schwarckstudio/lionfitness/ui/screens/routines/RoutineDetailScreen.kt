package com.schwarckstudio.lionfitness.ui.screens.routines

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.entity.RoutineEntity
import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSessionEntity
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.domain.logic.NextLoad
import com.schwarckstudio.lionfitness.domain.logic.RoutineKind
import com.schwarckstudio.lionfitness.domain.logic.kind
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.ui.components.common.ExpandableText
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyTouch
import com.schwarckstudio.lionfitness.ui.components.exercises.color
import com.schwarckstudio.lionfitness.ui.components.exercises.rememberSeenFromBehind
import com.schwarckstudio.lionfitness.ui.components.exercises.rememberSideOf
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionDropdownMenuItem
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSplitButton
import com.schwarckstudio.lionfitness.ui.components.kit.SectionTitle
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.kit.rememberLionHaptics
import com.schwarckstudio.lionfitness.ui.components.navigation.LocalPosterTravel
import com.schwarckstudio.lionfitness.ui.components.navigation.TravelKey
import com.schwarckstudio.lionfitness.ui.components.navigation.travelsButton
import com.schwarckstudio.lionfitness.ui.components.navigation.travelsName
import com.schwarckstudio.lionfitness.ui.components.routines.FolderSheet
import com.schwarckstudio.lionfitness.ui.components.routines.RoutineColorSheet
import com.schwarckstudio.lionfitness.ui.components.routines.daysAgoText
import com.schwarckstudio.lionfitness.ui.components.routines.detail.DetailActions
import com.schwarckstudio.lionfitness.ui.components.routines.detail.DetailPoster
import com.schwarckstudio.lionfitness.ui.components.routines.detail.DetailScaffold
import com.schwarckstudio.lionfitness.ui.components.routines.detail.IconRow
import com.schwarckstudio.lionfitness.ui.components.routines.detail.KilosCard
import com.schwarckstudio.lionfitness.ui.components.routines.detail.MuscleBar
import com.schwarckstudio.lionfitness.ui.components.routines.detail.MuscleFocusCard
import com.schwarckstudio.lionfitness.ui.components.routines.detail.PosterLine
import com.schwarckstudio.lionfitness.ui.components.routines.detail.PosterTags
import com.schwarckstudio.lionfitness.ui.components.routines.detail.PosterTitle
import com.schwarckstudio.lionfitness.ui.components.routines.detail.RoutineLines
import com.schwarckstudio.lionfitness.ui.components.routines.startText
import com.schwarckstudio.lionfitness.ui.components.workouts.why
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.dayText
import com.schwarckstudio.lionfitness.util.durationText
import com.schwarckstudio.lionfitness.util.weekDayName
import com.schwarckstudio.lionfitness.util.weighed

private const val LAST_TIMES = 3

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
    // Mientras se lee lo demás, lo que ya se vio de ella en la lista
    val look = state.look ?: LocalPosterTravel.current?.lookOf(routineId).takeIf { state.error == null }
    val color = look?.color ?: RoutineKind.Other.color
    var filing by rememberSaveable { mutableStateOf(false) }
    if (filing) FolderSheet(look?.folder, state.folders, { viewModel.setFolder(routineId, it); filing = false }) { filing = false }
    var coloring by rememberSaveable { mutableStateOf(false) }
    // El músculo que se tocó: sus ejercicios suben en la lista y el cuerpo se da la vuelta si hace falta para verlo
    var muscle by rememberSaveable { mutableStateOf<Muscle?>(null) }
    var turned by rememberSaveable { mutableStateOf<Boolean?>(null) }
    val best = look?.let { rememberSeenFromBehind(it.shape, it.kind) } == true
    val isTurned = turned ?: best
    val sideOfMuscle = rememberSideOf(muscle, isTurned)
    LaunchedEffect(muscle) { if (muscle != null) turned = sideOfMuscle }
    val haptics = rememberLionHaptics()
    val choose: (Muscle?) -> Unit = { haptics.tap(); muscle = it.takeIf { it != muscle } }
    BackHandler(muscle != null) { muscle = null }
    if (coloring && look != null) RoutineColorSheet(look, { viewModel.setColor(routineId, it) }) { coloring = false }
    DetailScaffold(
        title = look?.name ?: stringResource(R.string.detail_routine),
        isLoading = state.isLoading && look == null,
        error = state.error,
        isFavorite = routine?.isFavorite == true,
        actions = DetailActions(
            onEdit = { navigator.navigate(Screen.CreateRoutine(routineId, isEditMode = true)) },
            onDuplicate = { navigator.navigate(Screen.CreateRoutine(routineId, isEditMode = false)) },
            onShare = { viewModel.shareRoutine(routineId) },
            onToggleFavorite = { viewModel.toggleFavorite(routineId) },
            onDelete = { viewModel.softDeleteRoutine(routineId) { navigator.back() } },
            onColor = { coloring = true }, onFolder = { filing = true }
        ),
        usedIn = state.usedIn.map { it.name },
        shareState = shareState,
        onShareDismiss = viewModel::clearShareState,
        onBack = { navigator.back() },
        bottomButton = {
            val start = { navigator.navigate(Screen.ActiveWorkout(routineId)) }
            val text = startText(routineId, stringResource(R.string.detail_start_workout))
            val last = look?.last
            if (last == null) LionButton(text, start, Modifier.fillMaxWidth().travelsButton(TravelKey.start(routineId)), icon = UiIcons.Play, enabled = look?.exercises?.isNotEmpty() == true, tone = color)
            else LionSplitButton(
                text, start, stringResource(R.string.program_more), Modifier.fillMaxWidth().travelsButton(TravelKey.start(routineId)), UiIcons.Play,
                fill = true, enabled = look.exercises.isNotEmpty(), tone = color
            ) { close -> LionDropdownMenuItem(stringResource(R.string.plans_repeat_last), { close(); navigator.navigate(Screen.RepeatWorkout(last.sessionId)) }, icon = UiIcons.Repeat) }
        },
        poster = DetailPoster(
            color, look?.shape, look?.kind ?: RoutineKind.Other, routine?.imageUrl,
            touch = BodyTouch(muscle, isTurned, stringResource(R.string.detail_touch_body), choose).takeIf { look?.exercises?.isNotEmpty() == true }, onTurn = { turned = !isTurned }, look = look
        ) { if (look != null) RoutinePoster(routine, look, muscle, choose) }
    ) {
        if (routine == null || look == null) return@DetailScaffold
        AnimatedContent(muscle, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "linesHeader") { chosen ->
            if (chosen != null) return@AnimatedContent MuscleBar(look, chosen, color, { muscle = null })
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
        }
        // La descripción automática solo repite los nombres de los ejercicios, que ya están abajo
        if (!routine.description.isNullOrBlank() && look.exercises.none { routine.description.startsWith(it.name) }) ExpandableText(routine.description)
        RoutineLines(look, color, muscle) { navigator.navigate(Screen.ExerciseDetail(it)) }
        state.nextLoad?.let { (name, load) -> NextTime(name, load) }
        if (state.history.isNotEmpty()) History(state.history, color) { navigator.navigate(Screen.WorkoutDetail(it)) }
        val shares = look.mainMuscles.groupBy({ it.first.group.label }, { it.second.toFloat() }).mapValues { it.value.sum() }
        MuscleFocusCard(shares, work = look.work)
        if (state.usedIn.size > 1) Plans(state.usedIn) { navigator.navigate(Screen.WeeklyRoutineDetail(it)) }
    }
}

/** Lo que va escrito en el cartel: el nombre, cuánto dura, cuándo se hizo y las series de lo que más trabaja, que se tocan igual que el cuerpo. */
@Composable
private fun ColumnScope.RoutinePoster(routine: RoutineEntity?, look: RoutineLook, chosen: Muscle?, onChoose: (Muscle) -> Unit) {
    PosterTitle(look.name, Modifier.travelsName(look.id))
    PosterLine(
        listOfNotNull(look.minutes.takeIf { it > 0 }?.let { "$it min" }, routine?.difficulty?.label, look.last?.let { daysAgoText(it.day) })
            .joinToString(" · ") { it.replace(' ', NO_BREAK) }, Modifier.fillMaxWidth(0.6f)
    )
    val tags = listOfNotNull(
        (R.string.plans_favorite to UiIcons.HeartFilled).takeIf { look.isFavorite }, (R.string.detail_imported to UiIcons.Share).takeIf { look.isImported }, (R.string.detail_ai_made to UiIcons.Sparkle).takeIf { routine?.isAiCreated == true }
    )
    if (tags.isNotEmpty()) PosterTags(tags.map { (text, icon) -> stringResource(text) to icon })
    Column(Modifier.padding(top = LionSpace.x10).heightIn(min = 170.dp)) {
        look.mainMuscles.take(3).forEach { (muscle, sets) ->
            val isChosen = muscle == chosen
            val back by animateColorAsState(LionTheme.colors.OnDark.copy(alpha = if (isChosen) LionTheme.tokens.poster.button else 0f), label = "muscle")
            Row(
                Modifier.offset(x = -LionSpace.x10).pressable({ onChoose(muscle) }).semantics(mergeDescendants = true) { selected = isChosen }.alpha(if (chosen == null || isChosen) 1f else 0.55f)
                    .clip(LionShapes.Pill).background(back).padding(start = LionSpace.x10, end = LionSpace.x16, top = LionSpace.x4, bottom = LionSpace.x4),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(sets.toString(), Modifier.widthIn(min = LionSize.Small), LionTheme.colors.OnDark, style = LionType.headline)
                Text(
                    pluralStringResource(R.plurals.detail_sets_of, sets, muscle.label.lowercase()), Modifier.padding(start = LionSpace.x8), LionTheme.colors.OnDark,
                    style = LionType.control.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

/** Qué probar la próxima vez, y por qué. */
@Composable
private fun NextTime(exercise: String, load: NextLoad) {
    Row(Modifier.fillMaxWidth().padding(vertical = LionSpace.x4), horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
        Icon(UiIcons.Flame, null, tint = LionTheme.colors.GoldText, modifier = Modifier.padding(top = LionSpace.x2).size(LionIcon.Row))
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.detail_next_load, exercise, load.kilos.weighed(2), load.reps), style = LionType.body.copy(fontWeight = FontWeight.SemiBold), color = LionTheme.colors.TextPrimary)
            Text(load.why(), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
        }
    }
}

/** Cuánto se movió cada vez, y las últimas para abrirlas. */
@Composable
private fun History(sessions: List<WorkoutSessionEntity>, color: Color, onOpen: (id: String) -> Unit) {
    var all by rememberSaveable { mutableStateOf(false) }
    val withKilos = sessions.filter { it.totalVolumeKg > 0 }
    if (withKilos.size > 1) KilosCard(withKilos, color, onOpen, Modifier.padding(top = LionSpace.x10))
    else SectionTitle(stringResource(R.string.detail_last_times), Modifier.padding(top = LionSpace.x10)) {
        Text(pluralStringResource(R.plurals.detail_times, sessions.size, sessions.size), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
    }
    // Con la gráfica delante, la lista entera se pide
    val shown = if (all) sessions else if (withKilos.size > 1) emptyList() else sessions.take(LAST_TIMES)
    Column {
        shown.forEach { session ->
            Row(
                Modifier.fillMaxWidth().pressable({ onOpen(session.id) }, scaleDown = LionTheme.tokens.motion.pressWide).heightIn(min = LionSpace.touch), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)
            ) {
                Column(Modifier.weight(1f)) {
                    Text(dayText(session.startTime, appLocale), style = LionType.body.copy(fontWeight = FontWeight.SemiBold), color = LionTheme.colors.TextPrimary)
                    Text(durationText(session.durationSeconds), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
                }
                if (session.totalVolumeKg > 0) Text(session.totalVolumeKg.weighed(0), style = LionType.number, color = LionTheme.colors.TextPrimary)
                Icon(UiIcons.ChevronRight, null, tint = LionTheme.colors.TextTertiary, modifier = Modifier.size(LionIcon.Small))
            }
        }
        if (all || shown.size < sessions.size) LionButton(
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
