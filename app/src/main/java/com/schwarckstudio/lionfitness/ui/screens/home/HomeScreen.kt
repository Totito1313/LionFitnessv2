package com.schwarckstudio.lionfitness.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.domain.logic.Block
import com.schwarckstudio.lionfitness.domain.logic.BlockPage
import com.schwarckstudio.lionfitness.domain.logic.FirstStep
import com.schwarckstudio.lionfitness.ui.components.blocks.BlockGrid
import com.schwarckstudio.lionfitness.ui.components.blocks.BlocksViewModel
import com.schwarckstudio.lionfitness.ui.components.blocks.Titled
import com.schwarckstudio.lionfitness.ui.components.coach.CoachCards
import com.schwarckstudio.lionfitness.ui.components.coach.CoachViewModel
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.MotionSession
import com.schwarckstudio.lionfitness.ui.components.kit.fadingEdges
import com.schwarckstudio.lionfitness.ui.components.kit.rememberStagger
import com.schwarckstudio.lionfitness.ui.components.kit.staggerIn
import com.schwarckstudio.lionfitness.ui.components.navigation.BottomBar
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.HeaderFigure
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarHeader
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.components.navigation.morphingContent
import com.schwarckstudio.lionfitness.ui.components.navigation.rememberFigureHeaderState
import com.schwarckstudio.lionfitness.ui.components.routines.creation.PlanIcon
import com.schwarckstudio.lionfitness.ui.components.workouts.ActivityCalendar
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.screens.body.MetricSheet
import com.schwarckstudio.lionfitness.ui.screens.routines.RoutineItem
import com.schwarckstudio.lionfitness.ui.screens.workouts.WeekCard
import com.schwarckstudio.lionfitness.ui.screens.workouts.WeekStripHeight
import com.schwarckstudio.lionfitness.ui.screens.workouts.WeekSummary
import com.schwarckstudio.lionfitness.ui.screens.workouts.WorkoutRow
import com.schwarckstudio.lionfitness.ui.screens.workouts.weekFigure
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.text
import java.time.LocalDate

/** Lo primero que se ve: cómo va la semana, qué toca hoy y con qué empezar. */
@Composable
fun HomeScreen(viewModel: HomeViewModel = hiltViewModel(), coach: CoachViewModel = hiltViewModel(), blocks: BlocksViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current
    val today = remember { LocalDate.now() }
    var isWeighing by rememberSaveable { mutableStateOf(false) }
    val header = rememberFigureHeaderState(extraHeight = WeekStripHeight)
    // Sin plan ni entrenos la semana no tiene nada que contar: manda lo que hay que hacer para empezar
    val week = state.week?.takeIf { state.recent.isNotEmpty() || state.plan != null }
    ConfigureTopBar(
        title = state.userName?.let { stringResource(R.string.home_hello, it) } ?: stringResource(R.string.nav_home),
        // Con la semana debajo, el día ya se ve en ella
        subtitle = if (week == null) today.text("EEEEdMMMM", appLocale).replaceFirstChar { it.uppercase() } else null,
        header = week?.let { TopBarHeader(header, homeFigure(it, state.plan)) }
    )
    if (state.isLoading) return

    if (isWeighing) MetricSheet(
        BodyMetric.WEIGHT, state.weights, { isWeighing = false }, { it[BodyMetric.WEIGHT]?.let(viewModel::saveWeight); isWeighing = false }, viewModel::deleteWeight
    )
    val coached by coach.uiState.collectAsStateWithLifecycle()
    val openProgress = { navigator.replace(Screen.Statistics) }
    // Los bloques suben uno tras otro solo al abrir la app: volver a Inicio no hace esperar
    val entrance = rememberStagger(active = remember { MotionSession.firstTime("home") }, stepMillis = 70)
    BlockGrid(
        BlockPage.Home, barsPadding(BottomBar.Island), if (week != null) Modifier.morphingContent(header) else Modifier,
        hasContent = {
            when (it) {
                Block.HomeCoach -> coached.hasSomethingFor(BlockPage.Home)
                Block.HomeStart -> state.steps.isNeeded
                Block.HomeWeek -> state.week != null
                Block.HomeRoutines -> state.routines.isNotEmpty()
                Block.HomeMuscles -> state.muscles != null
                Block.HomeHeavy -> state.monthKilos > 0
                Block.HomeSets, Block.HomeVolume, Block.HomeStreak, Block.HomeRecords, Block.HomeRecent, Block.HomeActivity -> state.recent.isNotEmpty()
                else -> true
            }
        },
        enter = { Modifier.staggerIn(entrance, offsetY = 20.dp) }, viewModel = blocks
    ) { block, half ->
        when (block) {
            Block.HomeToday -> TodayCard(
                plan = state.plan,
                hasRoutines = state.routines.isNotEmpty(),
                onStart = { navigator.navigate(Screen.ActiveWorkout(it)) },
                onFreeWorkout = { navigator.navigate(Screen.ActiveTraining) },
                onOpenRoutines = { navigator.replace(Screen.Routines) },
                onCreateRoutine = { navigator.navigate(Screen.CreateRoutine()) },
                onRecommend = { navigator.navigate(Screen.Recommend()) }.takeIf { coached.makesRoutines }
            )
            Block.HomeStart -> FirstStepsCard(
                state.steps,
                onStep = {
                    when (it) {
                        FirstStep.Routine -> navigator.navigate(Screen.CreateRoutine())
                        FirstStep.Workout -> if (state.routines.isEmpty()) navigator.navigate(Screen.ActiveTraining) else navigator.replace(Screen.Routines)
                        FirstStep.Week -> navigator.navigate(Screen.CreateWeeklyRoutine())
                        FirstStep.Weight -> isWeighing = true
                    }
                },
                onHide = { blocks.remove(block) }
            )
            Block.HomeActions -> QuickActionsCard(
                onTrain = { navigator.navigate(Screen.ActiveTraining) },
                onRoutine = { navigator.navigate(Screen.CreateRoutine()) },
                onWeight = { isWeighing = true },
                onExercises = { navigator.navigate(Screen.Exercises) }
            )
            Block.HomeCoach -> Titled(block, { LionButton(stringResource(R.string.home_see_all), { navigator.navigate(Screen.Coach) }, style = LionButtonStyle.Link, size = LionButtonSize.Small) }) { CoachCards(BlockPage.Home, coached, coach::painIsGone) }
            Block.HomeVolume -> VolumeTile(state.volume, state.volumeBefore, openProgress)
            Block.HomeWeight -> WeightTile(state.weights, half) { isWeighing = true }
            Block.HomeStreak -> StreakTile(state.streakWeeks, state.weeksTrained) { navigator.replace(Screen.Workouts) }
            Block.HomeRecords -> RecordsTile(state.records, openProgress)
            Block.HomeChallenges -> ChallengesTile(state.challenges) { navigator.navigate(Screen.Challenges) }
            Block.HomeHeavy -> HeavyTile(state.monthKilos, openProgress)
            Block.HomeSets -> Titled(block, { SeeAll { navigator.replaceAll(Screen.Muscles) } }) {
                SetsRow(state.sets, Modifier.bleed(16)) { navigator.replaceAll(Screen.Muscles) }
            }
            Block.HomeMuscles -> Titled(block, {
                Text(stringResource(R.string.home_last_days), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
            }) { state.muscles?.let { MusclesCard(it) { navigator.replaceAll(Screen.Muscles) } } }
            Block.HomeWeek -> state.week?.let {
                WeekCard(it, onClick = { navigator.replace(Screen.Workouts) }, planned = state.plan?.days?.map { day -> day != null })
            }
            Block.HomeRoutines -> Titled(block, { SeeAll { navigator.replace(Screen.Routines) } }) {
                val row = rememberLazyListState()
                LazyRow(Modifier.bleed(16).fadingEdges(row, vertical = false), row, contentPadding = PaddingValues(horizontal = LionSpace.x16), horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
                    items(state.routines, key = { it.id }) { routine ->
                        RoutineTile(
                            routine,
                            onClick = { navigator.navigate(Screen.RoutineDetail(routine.id)) },
                            onStart = { navigator.navigate(Screen.ActiveWorkout(routine.id)) }
                        )
                    }
                }
            }
            Block.HomeRecent -> Titled(block, { SeeAll { navigator.replace(Screen.Workouts) } }) {
                state.recent.forEach { workout ->
                    WorkoutRow(
                        workout,
                        onClick = { navigator.navigate(Screen.WorkoutDetail(workout.id)) },
                        onRepeat = { navigator.navigate(Screen.RepeatWorkout(workout.id)) }
                    )
                }
            }
            Block.HomeActivity -> Titled(block) { ActivityCalendar(state.setsByDay, today) }
            else -> Unit
        }
    }
}

/** La semana contra el plan: cuántos van de los que tocan y cuántos faltan. Sin plan, lo que se lleva entrenado. */
@Composable
private fun homeFigure(week: WeekSummary, plan: TodayPlan?): HeaderFigure {
    if (plan == null) return if (week.workouts > 0) weekFigure(week, "home") else weekFigure(week, "home", detail = stringResource(R.string.home_week_empty))
    val goal = plan.days.count { it != null }
    val left = plan.left
    return weekFigure(
        week, "home",
        // Con entrenos de más, «5 de 4» no se entiende: se cuentan sin más
        unit = if (week.workouts <= goal) pluralStringResource(R.plurals.home_of_goal, goal, goal) else pluralStringResource(R.plurals.workouts_unit, week.workouts),
        detail = if (left == 0) stringResource(R.string.home_week_complete) else pluralStringResource(R.plurals.home_week_left, left, left),
        detailColor = if (left == 0) LionTheme.colors.PositiveText else LionTheme.colors.TextSecondary,
        planned = plan.days.map { it != null }
    )
}

@Composable
private fun SeeAll(onClick: () -> Unit) =
    LionButton(stringResource(R.string.home_see_all), onClick, style = LionButtonStyle.Link, size = LionButtonSize.Small)

/** Una rutina para empezarla sin salir de Inicio. */
@Composable
private fun RoutineTile(routine: RoutineItem, onClick: () -> Unit, onStart: () -> Unit) {
    LionCard(Modifier.width(164.dp), contentPadding = PaddingValues(LionSpace.x16), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(LionSize.Large), contentAlignment = Alignment.CenterStart) { PlanIcon(routine.iconKey, UiIcons.Barbell) }
            Spacer(Modifier.weight(1f))
            if (routine.exercises > 0) {
                LionIconButton(
                    UiIcons.Play, stringResource(R.string.detail_start_today, routine.name), onStart,
                    size = LionSize.Medium, background = LionTheme.colors.Primary, tint = LionTheme.colors.OnPrimary
                )
            }
        }
        Spacer(Modifier.height(LionSpace.x14))
        Text(
            routine.name, style = LionType.title, color = LionTheme.colors.TextPrimary, minLines = 2, maxLines = 2, overflow = TextOverflow.Ellipsis
        )
        Text(
            listOfNotNull(
                pluralStringResource(R.plurals.detail_exercises, routine.exercises, routine.exercises),
                routine.minutes.takeIf { it > 0 }?.let { "$it min" }
            ).joinToString(" · "),
            style = LionType.secondary, color = LionTheme.colors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis
        )
    }
}

/** Una fila que se desplaza de lado llega hasta los bordes de la pantalla, aunque la lista tenga margen. */
private fun Modifier.bleed(margin: Int): Modifier = layout { measurable, constraints ->
    val extra = margin.dp.roundToPx()
    val placeable = measurable.measure(constraints.copy(minWidth = constraints.maxWidth + extra * 2, maxWidth = constraints.maxWidth + extra * 2))
    layout(constraints.maxWidth, placeable.height) { placeable.place(-extra, 0) }
}
