package com.schwarckstudio.lionfitness.ui.screens.muscles

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.domain.logic.Block
import com.schwarckstudio.lionfitness.domain.logic.BlockPage
import com.schwarckstudio.lionfitness.domain.logic.RankBoard
import com.schwarckstudio.lionfitness.domain.logic.Ranks
import com.schwarckstudio.lionfitness.domain.logic.ShareTopic
import com.schwarckstudio.lionfitness.domain.logic.TrainedSets
import com.schwarckstudio.lionfitness.domain.logic.longestRest
import com.schwarckstudio.lionfitness.ui.components.blocks.BlockGrid
import com.schwarckstudio.lionfitness.ui.components.blocks.Titled
import com.schwarckstudio.lionfitness.ui.components.coach.CoachCards
import com.schwarckstudio.lionfitness.ui.components.coach.CoachViewModel
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.components.muscles.MuscleSheet
import com.schwarckstudio.lionfitness.ui.components.muscles.RankMedal
import com.schwarckstudio.lionfitness.ui.components.muscles.RankScaleSheet
import com.schwarckstudio.lionfitness.ui.components.navigation.BottomBar
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.HeaderExtra
import com.schwarckstudio.lionfitness.ui.components.navigation.HeaderFigure
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarAction
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarHeader
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.components.navigation.morphingContent
import com.schwarckstudio.lionfitness.ui.components.navigation.rememberFigureHeaderState
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.screens.share.ShareMenu
import com.schwarckstudio.lionfitness.ui.screens.share.ShareSubject
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.localText
import java.time.LocalDate
import kotlinx.coroutines.delay

/** Lo que se queda en cada día al ir sumando la semana. */
private const val DayStep = 850L

/** Con menos músculos seguidos el radar no tiene forma. */
private const val LeastZones = 3

/** Desde cuánto se está cerca del rango siguiente. */
private const val NearNext = 0.75f

/** Cómo están los músculos: lo que se han entrenado, lo fuertes que son y lo que llevan parados. */
@Composable
fun MusclesScreen(viewModel: MusclesViewModel = hiltViewModel(), coach: CoachViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current
    val title = stringResource(R.string.body_title)
    // Se entra siempre por la semana de hoy; al volver de un ejercicio sigue la que se miraba
    var entered by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!entered) viewModel.thisWeek()
        entered = true
    }
    if (state.isLoading) {
        ConfigureTopBar(title)
        return
    }

    var view by rememberSaveable { mutableStateOf(BodyView.Week) }
    // Qué parte de la semana se está viendo: un día, los días que lleve sumados o entera
    var day by rememberSaveable(state.monday) { mutableStateOf<Int?>(null) }
    var summing by remember(state.monday) { mutableStateOf(false) }
    var upTo by remember(state.monday) { mutableStateOf<Int?>(null) }
    LaunchedEffect(state.monday, summing) {
        if (summing) (0..(state.today ?: 6)).forEach { upTo = it; delay(DayStep) }
        upTo = null
        summing = false
    }
    val shown = remember(state.sets, day, upTo) { state.sets.within(day, upTo) }
    val openExercise: (String) -> Unit = { navigator.navigate(Screen.ExerciseDetail(it)) }

    var opened by rememberSaveable { mutableStateOf<Muscle?>(null) }
    var hasScale by rememberSaveable { mutableStateOf(false) }
    var scaleOf by rememberSaveable { mutableStateOf<Muscle?>(null) }
    fun openScale(muscle: Muscle?) {
        opened = null
        scaleOf = muscle
        hasScale = true
    }
    opened?.let { muscle ->
        MuscleSheet(muscle, onDismiss = { opened = null }, onOpenExercise = { opened = null; openExercise(it) }, onPhotos = { opened = null; navigator.navigate(Screen.Photos(muscle)) }, onScale = { openScale(muscle) })
    }
    if (hasScale) RankScaleSheet(state.board, state::nameOf, { hasScale = false }, scaleOf)

    val header = rememberFigureHeaderState(extraHeight = 46.dp)
    var sharing by rememberSaveable { mutableStateOf(false) }
    if (sharing) ShareMenu(listOf(ShareSubject(ShareTopic.Muscles, state.monday.toString()), ShareSubject(ShareTopic.Ranks)), { sharing = false })
    val share = TopBarAction(stringResource(R.string.common_share), UiIcons.Share) { sharing = true }
    ConfigureTopBar(title, actions = listOf(share), header = TopBarHeader(header, bodyFigure(view, state) { view = it }))
    val coached by coach.uiState.collectAsStateWithLifecycle()
    BlockGrid(
        BlockPage.Muscles, barsPadding(BottomBar.IslandAndRow), Modifier.morphingContent(header),
        hasContent = { block ->
            when (block) {
                Block.MusclesCoach -> coached.hasSomethingFor(BlockPage.Muscles)
                Block.MusclesBalance -> state.balances.any { it.first + it.second > 0f }
                Block.MusclesCompare -> state.pair != null
                Block.MusclesShare -> state.sets.isNotEmpty() && state.goals.count { it.value.isFollowed } >= LeastZones
                else -> true
            }
        }
    ) { block, _, _ ->
        when (block) {
            Block.MusclesMap -> MapCard(
                view, state, shown, against = if (upTo == null) shown else state.sets, goals = if (day == null && upTo == null) state.goals else emptyMap(),
                period = periodText(state, day, upTo), onMuscle = { opened = it }, onOpenExercise = openExercise
            )
            // Lo que se toca aquí se ve en el dibujo: si estaba contando otra cosa, vuelve a la semana
            Block.MusclesWeek -> Titled(block) {
                WeekCard(
                    state, day, upTo, summing, shown,
                    onDay = { view = BodyView.Week; summing = false; day = if (day == it) null else it },
                    onSum = { view = BodyView.Week; day = null; summing = !summing },
                    onOlder = { view = BodyView.Week; viewModel.olderWeek() }, onNewer = { view = BodyView.Week; viewModel.newerWeek() }, onOpenExercise = openExercise
                )
            }
            Block.MusclesCoach -> Titled(block, { LionButton(stringResource(R.string.home_see_all), { navigator.navigate(Screen.Coach) }, style = LionButtonStyle.Link, size = LionButtonSize.Small) }) { CoachCards(BlockPage.Muscles, coached, coach::painIsGone) }
            Block.MusclesShare -> Titled(block) { ShareCard(state) }
            Block.MusclesRanking -> Titled(block, trailing = { ScaleButton { openScale(null) } }) {
                RankingCard(state.board, { opened = it }) { navigator.replace(Screen.BodyMeasurements) }
            }
            Block.MusclesBalance -> Titled(block) { BalanceCard(state.balances) }
            Block.MusclesCompare -> state.pair?.let { pair ->
                Titled(block) { CompareCard(pair) { navigator.navigate(Screen.Compare(pair.first.exercise.exerciseId, pair.second.exercise.exerciseId)) } }
            }
            Block.MusclesGoals -> Titled(block) { GoalsCard(state, viewModel::setGoal, openExercise, { muscle: Muscle -> navigator.navigate(Screen.Recommend(muscle)) }.takeIf { coached.makesRoutines }) }
            else -> Unit
        }
    }
}

@Composable
private fun ScaleButton(onClick: () -> Unit) =
    LionButton(stringResource(R.string.rank_how), onClick, style = LionButtonStyle.Ghost, size = LionButtonSize.Small)

/** Las de un día, las de los días sumados hasta [upTo] o todas. */
private fun List<TrainedSets>.within(day: Int?, upTo: Int?): List<TrainedSets> = when {
    upTo != null -> filter { it.day <= upTo }
    day != null -> filter { it.day == day }
    else -> this
}

/** Lo que resume cada forma de mirar el cuerpo: las series de la semana, el rango general o lo que lleva parado lo que más. */
@Composable
private fun bodyFigure(view: BodyView, state: MusclesUiState, onView: (BodyView) -> Unit): HeaderFigure {
    val extra = HeaderExtra(height = 46.dp, collapsedWidth = 216.dp) {
        LionTabs(BodyView.entries.map { stringResource(it.label) }, view.ordinal, { onView(BodyView.entries[it]) })
    }
    return when (view) {
        BodyView.Week -> {
            val sets = state.sets.sumOf { it.sets }
            HeaderFigure(HeaderKey, weekText(state, short = true), wholeText(sets), pluralStringResource(R.plurals.muscles_sets_unit, sets), weekDetail(state), extra = extra)
        }
        BodyView.Rank -> {
            val overall = state.board?.overall
            val badge: (@Composable () -> Unit)? = if (overall == null) null else { { RankMedal(overall.rank, Modifier.fillMaxSize(), description = null) } }
            HeaderFigure(HeaderKey, stringResource(R.string.rank_overall), overall?.rank?.label ?: stringResource(R.string.rank_none_yet), detail = overallText(state.board), extra = extra, badge = badge)
        }
        BodyView.Rest -> {
            val longest = remember(state.trained) { state.trained.longestRest(LocalDate.now()) }
            HeaderFigure(
                HeaderKey, stringResource(R.string.rest_title), longest?.let { wholeText(it.second) } ?: stringResource(R.string.rest_nothing_yet),
                longest?.let { pluralStringResource(R.plurals.days_unit, it.second) },
                detail = when {
                    longest == null -> stringResource(R.string.rest_none)
                    longest.second == 0 -> stringResource(R.string.rest_all_today)
                    else -> stringResource(R.string.rest_longest, longest.first.label)
                },
                extra = extra
            )
        }
    }
}

private const val HeaderKey = "muscles"

@Composable
private fun wholeText(count: Int): String = count.toDouble().localText(0)

/** «En 2 entrenos y 7 ejercicios». */
@Composable
private fun weekDetail(state: MusclesUiState): String {
    if (state.sets.isEmpty()) return stringResource(R.string.muscles_week_empty)
    val workouts = state.workouts.sumOf { it.size }
    val exercises = state.sets.map { it.exerciseId }.toSet().size
    return stringResource(
        R.string.body_week_detail, pluralStringResource(R.plurals.body_workouts, workouts, workouts), pluralStringResource(R.plurals.detail_exercises, exercises, exercises)
    )
}

/** De cuántos músculos es la media o qué falta para que la haya. */
@Composable
private fun overallText(board: RankBoard?): String {
    if (board == null) return stringResource(R.string.rank_needs_weight)
    val left = Ranks.ENOUGH - board.muscles.size
    val overall = board.overall ?: return pluralStringResource(R.plurals.rank_needs_muscles, left, left)
    val next = overall.rank.next?.takeIf { overall.progress >= NearNext }
    return if (next != null) stringResource(R.string.rank_average_near, next.label, board.muscles.size) else stringResource(R.string.rank_average, board.muscles.size)
}
