package com.schwarckstudio.lionfitness.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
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
import com.schwarckstudio.lionfitness.domain.logic.HeavyThing
import com.schwarckstudio.lionfitness.domain.logic.HomeTop
import com.schwarckstudio.lionfitness.domain.logic.openCards
import com.schwarckstudio.lionfitness.domain.logic.pendingBlocks
import com.schwarckstudio.lionfitness.domain.logic.strengthChange
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.ui.components.blocks.ActivityWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.BalanceWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.BlockGrid
import com.schwarckstudio.lionfitness.ui.components.blocks.BlocksViewModel
import com.schwarckstudio.lionfitness.ui.components.blocks.ChallengesWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.EffortWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.EmptyWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.HeavyWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.HourWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.KilosWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.LightsUpTitle
import com.schwarckstudio.lionfitness.ui.components.blocks.MonthWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.MoodWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.MusclesWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.NearWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.NextBarWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.NextWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.ProgramWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.RanksWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.RecentWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.RecordsWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.RestWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.RoundWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.RoutinesWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.RunWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.SetsWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.SinceWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.StrengthWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.TapeWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.ThenWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.TimeWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.Titled
import com.schwarckstudio.lionfitness.ui.components.blocks.VersusWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.WeekWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.WeightWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.WidgetsViewModel
import com.schwarckstudio.lionfitness.ui.components.blocks.customizeTitle
import com.schwarckstudio.lionfitness.ui.components.coach.CoachCards
import com.schwarckstudio.lionfitness.ui.components.coach.CoachCell
import com.schwarckstudio.lionfitness.ui.components.coach.CoachViewModel
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyPoster
import com.schwarckstudio.lionfitness.ui.components.exercises.color
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionPill
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionTour
import com.schwarckstudio.lionfitness.ui.components.kit.LocalHints
import com.schwarckstudio.lionfitness.ui.components.kit.MotionSession
import com.schwarckstudio.lionfitness.ui.components.kit.Tour
import com.schwarckstudio.lionfitness.ui.components.kit.bleed
import com.schwarckstudio.lionfitness.ui.components.kit.fadingEdges
import com.schwarckstudio.lionfitness.ui.components.kit.poster
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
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
import com.schwarckstudio.lionfitness.ui.navigation.LionNavigator
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.LocalScreenReady
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.screens.body.MetricSheet
import com.schwarckstudio.lionfitness.ui.screens.routines.ReadyRoutinesViewModel
import com.schwarckstudio.lionfitness.ui.screens.routines.RoutinesViewModel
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
fun HomeScreen(viewModel: HomeViewModel = hiltViewModel(), coach: CoachViewModel = hiltViewModel(), blocks: BlocksViewModel = hiltViewModel(), widgets: WidgetsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current
    val today = remember { LocalDate.now() }
    var isWeighing by rememberSaveable { mutableStateOf(false) }
    val header = rememberFigureHeaderState(extraHeight = WeekStripHeight)
    val coached by coach.uiState.collectAsStateWithLifecycle()
    val facts by widgets.facts.collectAsStateWithLifecycle()
    val hints = LocalHints.current
    val hasContent = { block: Block ->
        when (block) {
            Block.HomeCoach -> coached.hasSomethingFor(BlockPage.Home)
            Block.HomeYear -> state.year != null
            // Hasta saber qué se ha cerrado ya, no se enseña: no aparece para irse
            Block.HomeRecap -> state.recap != null && hints.seen?.contains(state.recap?.key) == false
            Block.HomeStart -> state.steps.isNeeded
            Block.HomeRoutines -> state.routines.isNotEmpty()
            Block.HomeMuscles -> state.recent.isNotEmpty()
            Block.HomeHeavy -> state.monthKilos > 0
            Block.HomeRun, Block.HomeNear, Block.HomeTime, Block.HomeRest, Block.HomeMonth, Block.HomeEffort -> state.recent.isNotEmpty()
            Block.HomeBalance -> state.muscles != null
            Block.HomeSets, Block.HomeStrength, Block.HomeVolume, Block.HomeStreak, Block.HomeRecords, Block.HomeRecent, Block.HomeActivity -> state.recent.isNotEmpty()
            else -> facts.has(block)
        }
    }
    val placed by blocks.placed(BlockPage.Home).collectAsStateWithLifecycle()
    // Con la tarjeta de arriba puesta, los días de la semana van en ella: repetirlos en la barra sobra
    val hasCards = placed?.any { it.block == Block.HomeToday && it.size == BlockSize.Large } == true
    val isFirst = placed?.firstOrNull { hasContent(it.block) }?.block == Block.HomeToday
    val posterBar = remember { PosterBar() }
    val isPoster = state.plan != null && hasCards && isFirst && state.top == HomeTop.Poster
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
        subtitle = if (!hasCards) today.text("EEEEdMMMM", appLocale).replaceFirstChar { it.uppercase() } else null,
        header = state.week?.takeIf { !hasCards }?.let { TopBarHeader(header, homeFigure(it, state.plan)) },
        actions = if (hasCards) listOf(TopBarAction(stringResource(BlockPage.Home.customizeTitle), UiIcons.Widgets) { navigator.navigate(Screen.Customize(BlockPage.Home)) }) else emptyList(),
        poster = posterBar.takeIf { isPoster }
    )
    if (state.isLoading) return
    val onReady = LocalScreenReady.current
    LaunchedEffect(placed != null) { if (placed != null) onReady() }

    LionTour(Tour.Home, placed != null)

    if (isWeighing) MetricSheet(
        BodyMetric.WEIGHT, state.weights, { isWeighing = false }, { it[BodyMetric.WEIGHT]?.let(viewModel::saveWeight); isWeighing = false }, viewModel::deleteWeight
    )
    val openProgress = { navigator.replace(Screen.Statistics) }
    val pending = remember(placed, state.recent, facts) { pendingBlocks(placed.orEmpty().map { it.block }, state.workouts, hasContent) }
    // Los bloques suben uno tras otro solo al abrir la app: volver a Inicio no hace esperar
    val entrance = rememberStagger(active = remember { MotionSession.firstTime("home") }, stepMillis = 70)
    BlockGrid(
        BlockPage.Home, padding, if (state.week != null && !hasCards) Modifier.morphingContent(header) else Modifier, hasContent = hasContent,
        // El póster es el fondo de la pantalla: está desde el principio, y lo demás llega sobre él
        enter = { if (isPoster && it == Block.HomeToday) Modifier else Modifier.staggerIn(entrance, offsetY = 20.dp) }, viewModel = blocks, grid = grid,
        varies = {
            when (it) {
                Block.HomeCoach -> coached.shortMuscleIn(BlockPage.Home) != null
                Block.HomeNear -> state.insights.near.isNotEmpty()
                Block.HomeVolume -> HeavyThing.of(state.volume.lastOrNull() ?: 0.0) != null
                else -> true
            }
        },
        after = {
            if (pending.next.isNotEmpty()) {
                item(key = "pending", span = { GridItemSpan(2) }) { LightsUpTitle(pending) }
                items(pending.next, key = { "empty_${it.name}" }) { block ->
                    EmptyWidget(block, when (block) {
                        Block.HomeMood -> { { navigator.navigate(Screen.Journal) } }
                        Block.HomeTape -> { { navigator.replaceAll(Screen.BodyMeasurements) } }
                        else -> null
                    })
                }
            }
        },
        options = if (state.plan == null) emptyMap() else mapOf(Block.HomeToday to {
            HomeTopPicker(state.top, viewModel::setTop)
            LionButton(stringResource(R.string.home_customize_all), { navigator.navigate(Screen.Customize(BlockPage.Home)) }, Modifier.fillMaxWidth().padding(top = LionSpace.x14), LionButtonStyle.Secondary, icon = UiIcons.Widgets)
        })
    ) { block, size, look ->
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
            } ?: OpenCards(state, today, navigator)
            Block.HomeYear -> state.year?.let { YearCard(it, size) { navigator.navigate(Screen.Year(it.year)) } }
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
                size,
                onTrain = { navigator.navigate(Screen.ActiveTraining) },
                onRoutine = { navigator.navigate(Screen.CreateRoutine()) },
                onWeight = { isWeighing = true },
                onExercises = { navigator.navigate(Screen.Exercises) }
            )
            Block.HomeCoach -> if (size != BlockSize.Large) CoachCell(size, look, BlockPage.Home, coached, facts.moves) else Titled(block, { LionButton(stringResource(R.string.home_see_all), { navigator.navigate(Screen.Coach) }, style = LionButtonStyle.Link, size = LionButtonSize.Small) }) { CoachCards(BlockPage.Home, coached, coach::painIsGone) }
            Block.HomeStrength -> StrengthWidget(size, state.lifts.strengthChange(), state.strength, state.lifts, isChart = false, onClick = openProgress)
            Block.HomeVolume -> {
                val isMonth = size == BlockSize.Large
                KilosWidget(
                    size, look, stringResource(if (isMonth) R.string.heavy_month else R.string.workouts_this_week), if (isMonth) state.monthKilos else state.volume.lastOrNull() ?: 0.0, state.volume, state.volumeWeeks.map { it.dayOfMonth.toString() }, openProgress
                )
            }
            Block.HomeWeight -> WeightWidget(size, state.weights, state.weightGoal, { isWeighing = true }) { navigator.replaceAll(Screen.BodyMeasurements) }
            Block.HomeStreak -> WeekWidget(size, look, state.week?.days ?: List(7) { false }, today.dayOfWeek.value - 1, state.plan?.days, state.plan?.completed.orEmpty(), state.weekDone.map { day -> day.routine.takeIf { day.isDone } }, facts.workouts.dayKilos, state.monthDays, state.week, state.insights.streak) { navigator.replace(Screen.Workouts) }
            Block.HomeRun -> RunWidget(size, look, state.insights, facts.workouts) { navigator.replace(Screen.Workouts) }
            Block.HomeNear -> NearWidget(size, look, state.insights.near, facts::plates) { navigator.navigate(Screen.ExerciseDetail(it)) }
            Block.HomeTime -> TimeWidget(size, look, facts.workouts, state.insights.longest, state.plan?.leftRoutines.orEmpty(), openProgress)
            Block.HomeRest -> RestWidget(size, state.insights.resting) { navigator.replaceAll(Screen.Muscles) }
            Block.HomeMonth -> MonthWidget(size, look, state.insights, facts.workouts, openProgress)
            Block.HomeEffort -> EffortWidget(size, look, state.insights.effort, facts.workouts, openProgress)
            Block.HomeBalance -> BalanceWidget(size, look, state.muscles?.work ?: BodyWork(), facts.workouts.balances) { navigator.replaceAll(Screen.Muscles) }
            Block.HomeRecords -> RecordsWidget(size, look, state.records, stringResource(R.string.home_records_unit), openProgress)
            Block.HomeChallenges -> ChallengesWidget(size, look, state.challenges, today) { navigator.navigate(Screen.Challenges) }
            Block.HomeHeavy -> HeavyWidget(size, state.monthKilos, openProgress)
            Block.HomeSets -> if (size != BlockSize.Large) SetsWidget(size, state.sets) { navigator.replaceAll(Screen.Muscles) } else Titled(block, { SeeAll { navigator.replaceAll(Screen.Muscles) } }) {
                SetsRow(state.sets, Modifier.bleed(LionSpace.x16)) { navigator.replaceAll(Screen.Muscles) }
            }
            Block.HomeMuscles -> MusclesWidget(size, state.sets, state.muscles?.work ?: BodyWork()) { navigator.replaceAll(Screen.Muscles) }
            Block.HomeRoutines -> if (size != BlockSize.Large) RoutinesWidget(size, state.routines, { navigator.navigate(Screen.ActiveWorkout(it)) }) { navigator.navigate(Screen.RoutineDetail(it)) } else Titled(block, { SeeAll { navigator.replace(Screen.Routines) } }) {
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
            Block.HomeRecent -> if (size != BlockSize.Large) RecentWidget(size, state.recent) { navigator.navigate(Screen.WorkoutDetail(it)) } else Titled(block, { SeeAll { navigator.replace(Screen.Workouts) } }) {
                state.recent.forEach { workout ->
                    LionPill(onClick = { navigator.navigate(Screen.WorkoutDetail(workout.id)) }) { WorkoutLine(workout, null) }
                }
            }
            Block.HomeActivity -> if (size != BlockSize.Large) ActivityWidget(size, state.setsByDay, today, null) { navigator.replace(Screen.Workouts) } else Titled(block) { ActivityCalendar(state.setsByDay, today) }
            Block.HomeSince -> SinceWidget(size, facts.workouts.since) { navigator.replaceAll(Screen.Muscles) }
            Block.HomeBar -> facts.bar?.let { bar -> NextBarWidget(size, bar) { navigator.navigate(Screen.RoutineDetail(bar.routine.id)) } }
            Block.HomeVersus -> VersusWidget(size, facts.workouts.versus, openProgress)
            Block.HomeThen -> ThenWidget(size, facts.workouts.then, facts::plates) { navigator.navigate(Screen.ExerciseDetail(it)) }
            Block.HomeRound -> RoundWidget(size, facts.rounds, facts::plates) { navigator.navigate(Screen.ExerciseDetail(it)) }
            Block.HomeHour -> facts.workouts.hours?.let { HourWidget(size, it) { navigator.replace(Screen.Workouts) } }
            Block.HomeProgram -> facts.program?.let { program -> ProgramWidget(size, program) { navigator.navigate(Screen.ProgramDetail(program.id)) } }
            Block.HomeTape -> TapeWidget(size, facts.tape) { navigator.replaceAll(Screen.BodyMeasurements) }
            Block.HomeRanks -> facts.ranks?.let { board -> RanksWidget(size, board) { navigator.replaceAll(Screen.Muscles) } }
            Block.HomeMood -> MoodWidget(size, facts.moods) { navigator.navigate(Screen.Journal) }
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

/** Las cartas de cuando no se sigue ningún plan, con lo que conviene y las que vienen con la app a mano. */
@Composable
private fun OpenCards(state: HomeUiState, today: LocalDate, navigator: LionNavigator, proposals: RoutinesViewModel = hiltViewModel(), ready: ReadyRoutinesViewModel = hiltViewModel()) {
    val offered by proposals.uiState.collectAsStateWithLifecycle()
    val cards = remember(state.routines, offered.suggestion, offered.ready) { openCards(offered.suggestion, state.routines, offered.ready) }
    HomeOpenCards(
        state.weekDone, today.dayOfWeek.value - 1, cards,
        OpenActions(
            onStart = { navigator.navigate(Screen.ActiveWorkout(it)) }, onOpen = { navigator.navigate(Screen.RoutineDetail(it)) }, onRepeat = { navigator.navigate(Screen.RepeatWorkout(it)) }, onFree = { navigator.navigate(Screen.ActiveTraining) },
            onStartSuited = { proposals.keepSuggestion { navigator.navigate(Screen.ActiveWorkout(it)) } }, onSeeSuited = { navigator.navigate(Screen.Recommend()) }, onAnother = proposals::another,
            onStartReady = { item -> ready.save(item) { navigator.navigate(Screen.ActiveWorkout(it)) } }, onSeeReady = { navigator.navigate(Screen.ReadyRoutines(it.routine)) },
            onPlan = { navigator.navigate(Screen.CreateWeeklyRoutine()) }, onCreate = { navigator.navigate(Screen.CreateRoutine()) }
        )
    )
}

/** Una rutina para empezarla sin salir de Inicio: su cartel en pequeño. */
@Composable
private fun RoutineTile(routine: RoutineLook, onClick: () -> Unit, onStart: () -> Unit) {
    KeepPoster(routine)
    val ink = LionTheme.colors.OnDark
    Box(Modifier.size(width = TileWidth, height = TileHeight * LocalDensity.current.fontScale.coerceIn(1f, 1.35f)).pressable(onClick, scaleDown = LionTheme.tokens.motion.pressWide).poster(routine.color, LionShapes.Card)) {
        BodyPoster(routine.shape, TileBody, kind = routine.kind, centerX = 0.78f, focusY = 0.5f, tone = routine.color)
        Column(Modifier.fillMaxSize().padding(LionSpace.x14)) {
            BasicText(routine.name, Modifier.fillMaxWidth(0.82f), LionType.section.copy(color = ink), maxLines = 2, overflow = TextOverflow.Ellipsis, autoSize = TextAutoSize.StepBased(LionType.title.fontSize, LionType.section.fontSize))
            routine.minutes.takeIf { it > 0 }?.let { Text("$it min", style = LionType.secondary.copy(fontWeight = FontWeight.Bold), color = ink) }
            Spacer(Modifier.weight(1f))
            if (routine.exercises.isNotEmpty()) LionIconButton(UiIcons.Play, stringResource(R.string.detail_start_today, routine.name), onStart, size = LionSize.Large, background = ink, tint = LionTheme.colors.Ink)
        }
    }
}

private val TileWidth = 164.dp
private val TileHeight = 156.dp
private val TileBody = 330.dp
