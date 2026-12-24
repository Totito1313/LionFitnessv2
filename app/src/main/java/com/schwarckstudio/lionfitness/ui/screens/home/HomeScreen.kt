package com.schwarckstudio.lionfitness.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.domain.logic.Block
import com.schwarckstudio.lionfitness.domain.logic.BlockPage
import com.schwarckstudio.lionfitness.domain.logic.BlockSize
import com.schwarckstudio.lionfitness.domain.logic.BodyWork
import com.schwarckstudio.lionfitness.domain.logic.FirstStep
import com.schwarckstudio.lionfitness.domain.logic.HomeTop
import com.schwarckstudio.lionfitness.domain.logic.strengthChange
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.ui.components.blocks.BlockGrid
import com.schwarckstudio.lionfitness.ui.components.blocks.BlocksViewModel
import com.schwarckstudio.lionfitness.ui.components.blocks.ChallengesWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.HeavyWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.KilosWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.MusclesWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.NextWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.RecordsWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.StreakWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.StrengthWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.Titled
import com.schwarckstudio.lionfitness.ui.components.blocks.WeightWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.customizeTitle
import com.schwarckstudio.lionfitness.ui.components.coach.CoachCards
import com.schwarckstudio.lionfitness.ui.components.coach.CoachViewModel
import com.schwarckstudio.lionfitness.ui.components.exercises.RoutineMedal
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionPill
import com.schwarckstudio.lionfitness.ui.components.kit.LocalHints
import com.schwarckstudio.lionfitness.ui.components.kit.MotionSession
import com.schwarckstudio.lionfitness.ui.components.kit.bleed
import com.schwarckstudio.lionfitness.ui.components.kit.fadingEdges
import com.schwarckstudio.lionfitness.ui.components.kit.rememberStagger
import com.schwarckstudio.lionfitness.ui.components.kit.staggerIn
import com.schwarckstudio.lionfitness.ui.components.navigation.BottomBar
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.HeaderFigure
import com.schwarckstudio.lionfitness.ui.components.navigation.KeepPoster
import com.schwarckstudio.lionfitness.ui.components.navigation.PosterBar
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarAction
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarHeader
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.components.navigation.morphingContent
import com.schwarckstudio.lionfitness.ui.components.navigation.rememberFigureHeaderState
import com.schwarckstudio.lionfitness.ui.components.workouts.ActivityCalendar
import com.schwarckstudio.lionfitness.ui.components.workouts.WorkoutLine
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.screens.body.MetricSheet
import com.schwarckstudio.lionfitness.ui.screens.workouts.WeekCard
import com.schwarckstudio.lionfitness.ui.screens.workouts.WeekStripHeight
import com.schwarckstudio.lionfitness.ui.screens.workouts.WeekSummary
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
    val coached by coach.uiState.collectAsStateWithLifecycle()
    val hints = LocalHints.current
    val hasContent = { block: Block ->
        when (block) {
            Block.HomeCoach -> coached.hasSomethingFor(BlockPage.Home)
            Block.HomeYear -> state.year != null
            // Hasta saber qué se ha cerrado ya, no se enseña: no aparece para irse
            Block.HomeRecap -> state.recap != null && hints.seen?.contains(state.recap?.key) == false
            Block.HomeStart -> state.steps.isNeeded
            Block.HomeWeek -> state.week != null
            Block.HomeRoutines -> state.routines.isNotEmpty()
            Block.HomeMuscles -> state.muscles != null
            Block.HomeHeavy -> state.monthKilos > 0
            Block.HomeSets, Block.HomeStrength, Block.HomeVolume, Block.HomeStreak, Block.HomeRecords, Block.HomeRecent, Block.HomeActivity -> state.recent.isNotEmpty()
            else -> true
        }
    }
    val placed by blocks.placed(BlockPage.Home).collectAsStateWithLifecycle()
    // Con un plan y su tarjeta puesta, los días de la semana van en ella: repetirlos en la barra sobra
    val hasCards = state.plan != null && placed?.any { it.block == Block.HomeToday && it.size == BlockSize.Large } == true
    val isFirst = placed?.firstOrNull { hasContent(it.block) }?.block == Block.HomeToday
    val posterBar = remember { PosterBar() }
    val isPoster = hasCards && isFirst && state.top == HomeTop.Poster
    val grid = rememberLazyGridState()
    if (isPoster) {
        val reach = with(LocalDensity.current) { PosterReach.toPx() }
        LaunchedEffect(grid) { snapshotFlow { grid.firstVisibleItemIndex == 0 && grid.firstVisibleItemScrollOffset < reach }.collect { posterBar.isOver = it } }
    }
    val padding = barsPadding(BottomBar.Island)
    val title = state.userName?.let { stringResource(R.string.home_hello, it) } ?: stringResource(R.string.nav_home)
    ConfigureTopBar(
        title = title,
        // Con la semana debajo, el día ya se ve en ella
        subtitle = if (week == null && !hasCards) today.text("EEEEdMMMM", appLocale).replaceFirstChar { it.uppercase() } else null,
        header = week?.takeIf { !hasCards }?.let { TopBarHeader(header, homeFigure(it, state.plan)) },
        actions = if (hasCards) listOf(TopBarAction(stringResource(BlockPage.Home.customizeTitle), UiIcons.Widgets) { navigator.navigate(Screen.Customize(BlockPage.Home)) }) else emptyList(),
        poster = posterBar.takeIf { isPoster }
    )
    if (state.isLoading) return

    if (isWeighing) MetricSheet(
        BodyMetric.WEIGHT, state.weights, { isWeighing = false }, { it[BodyMetric.WEIGHT]?.let(viewModel::saveWeight); isWeighing = false }, viewModel::deleteWeight
    )
    val openProgress = { navigator.replace(Screen.Statistics) }
    // Los bloques suben uno tras otro solo al abrir la app: volver a Inicio no hace esperar
    val entrance = rememberStagger(active = remember { MotionSession.firstTime("home") }, stepMillis = 70)
    BlockGrid(
        BlockPage.Home, padding, if (week != null && !hasCards) Modifier.morphingContent(header) else Modifier, hasContent = hasContent,
        enter = { Modifier.staggerIn(entrance, offsetY = 20.dp) }, viewModel = blocks, grid = grid,
        options = if (state.plan == null) emptyMap() else mapOf(Block.HomeToday to {
            HomeTopPicker(state.top, viewModel::setTop)
            LionButton(stringResource(R.string.home_customize_all), { navigator.navigate(Screen.Customize(BlockPage.Home)) }, Modifier.fillMaxWidth().padding(top = LionSpace.x14), LionButtonStyle.Secondary, icon = UiIcons.Widgets)
        })
    ) { block, size ->
        when (block) {
            Block.HomeToday -> state.plan?.let { plan ->
                val ahead = if (plan.routine != null && !plan.isDone) 0 else plan.daysToNext
                val next = ahead?.let(plan::routineIn)
                if (size != BlockSize.Large && next != null) NextWidget(size, next, ahead, { navigator.navigate(Screen.ActiveWorkout(next.id)) }) { navigator.navigate(Screen.RoutineDetail(next.id)) }
                else HomeTopCards(
                    state.top, plan,
                    DayActions(
                        onStart = { navigator.navigate(Screen.ActiveWorkout(it)) }, onRepeat = { navigator.navigate(Screen.RepeatWorkout(it)) }, onOpenRoutine = { navigator.navigate(Screen.RoutineDetail(it)) },
                        onOpenWorkout = { navigator.navigate(Screen.WorkoutDetail(it)) }, onFree = { navigator.navigate(Screen.ActiveTraining) }, onRecommend = { navigator.navigate(Screen.Recommend()) }.takeIf { coached.makesRoutines }
                    ), top = padding.calculateTopPadding(), isFirst = isFirst, title = title
                )
            } ?: TodayCard(
                hasRoutines = state.routines.isNotEmpty(),
                onFreeWorkout = { navigator.navigate(Screen.ActiveTraining) },
                onOpenRoutines = { navigator.replace(Screen.Routines) },
                onCreateRoutine = { navigator.navigate(Screen.CreateRoutine()) },
                onRecommend = { navigator.navigate(Screen.Recommend()) }.takeIf { coached.makesRoutines }
            )
            Block.HomeYear -> state.year?.let { YearCard(it) { navigator.navigate(Screen.Year(it.year)) } }
            Block.HomeRecap -> state.recap?.let { recap ->
                WeekRecapCard(
                    recap, onHide = { hints.onSeen(recap.key) }, onOpen = { navigator.replace(Screen.Workouts) },
                    onFix = { muscle: Muscle -> navigator.navigate(Screen.Recommend(muscle)) }.takeIf { coached.makesRoutines }
                )
            }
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
            Block.HomeStrength -> StrengthWidget(size, state.lifts.strengthChange(), state.strength, state.lifts, isChart = false, onClick = openProgress)
            Block.HomeVolume -> {
                val isMonth = size == BlockSize.Large
                KilosWidget(
                    size, stringResource(if (isMonth) R.string.heavy_month else R.string.workouts_this_week), if (isMonth) state.monthKilos else state.volume.lastOrNull() ?: 0.0, state.volume, state.volumeWeeks.map { it.dayOfMonth.toString() }, openProgress
                )
            }
            Block.HomeWeight -> WeightWidget(size, state.weights, state.weightGoal, { isWeighing = true }) { navigator.replaceAll(Screen.BodyMeasurements) }
            Block.HomeStreak -> StreakWidget(size, state.streakWeeks, state.week?.days ?: List(7) { false }, today.dayOfWeek.value - 1, state.plan?.days, state.plan?.completed.orEmpty(), state.monthDays) { navigator.replace(Screen.Workouts) }
            Block.HomeRecords -> RecordsWidget(size, state.records, stringResource(R.string.home_records_unit), openProgress)
            Block.HomeChallenges -> ChallengesWidget(size, state.challenges, today) { navigator.navigate(Screen.Challenges) }
            Block.HomeHeavy -> HeavyWidget(state.monthKilos, openProgress)
            Block.HomeSets -> Titled(block, { SeeAll { navigator.replaceAll(Screen.Muscles) } }) {
                SetsRow(state.sets, Modifier.bleed(LionSpace.x16)) { navigator.replaceAll(Screen.Muscles) }
            }
            Block.HomeMuscles -> MusclesWidget(size, state.sets, state.muscles?.work ?: BodyWork()) { navigator.replaceAll(Screen.Muscles) }
            Block.HomeWeek -> state.week?.let {
                WeekCard(it, onClick = { navigator.replace(Screen.Workouts) }, planned = state.plan?.days?.map { day -> day != null })
            }
            Block.HomeRoutines -> Titled(block, { SeeAll { navigator.replace(Screen.Routines) } }) {
                val row = rememberLazyListState()
                LazyRow(Modifier.bleed(LionSpace.x16).fadingEdges(row, vertical = false), row, contentPadding = PaddingValues(horizontal = LionSpace.x16), horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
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
                    LionPill(onClick = { navigator.navigate(Screen.WorkoutDetail(workout.id)) }) { WorkoutLine(workout, null) }
                }
            }
            Block.HomeActivity -> Titled(block) { ActivityCalendar(state.setsByDay, today) }
            else -> Unit
        }
    }
}

/** Lo que se desplaza Inicio antes de que el póster deje de estar bajo la barra. */
private val PosterReach = 340.dp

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
private fun RoutineTile(routine: RoutineLook, onClick: () -> Unit, onStart: () -> Unit) {
    KeepPoster(routine)
    LionCard(Modifier.width(164.dp), contentPadding = PaddingValues(LionSpace.x16), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RoutineMedal(routine)
            Spacer(Modifier.weight(1f))
            if (routine.exercises.isNotEmpty()) {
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
                pluralStringResource(R.plurals.detail_exercises, routine.exercises.size, routine.exercises.size),
                routine.minutes.takeIf { it > 0 }?.let { "$it min" }
            ).joinToString(" · "),
            style = LionType.secondary, color = LionTheme.colors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis
        )
    }
}

