package com.schwarckstudio.lionfitness.ui.screens.exercises

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.domain.logic.EXERCISE_LINK
import com.schwarckstudio.lionfitness.domain.logic.ExerciseGoal
import com.schwarckstudio.lionfitness.domain.logic.ExerciseGuide
import com.schwarckstudio.lionfitness.domain.logic.LoadRule
import com.schwarckstudio.lionfitness.domain.logic.NextLoad
import com.schwarckstudio.lionfitness.domain.logic.ShareTopic
import com.schwarckstudio.lionfitness.domain.logic.WatchReps
import com.schwarckstudio.lionfitness.domain.logic.bestByReps
import com.schwarckstudio.lionfitness.domain.logic.kindOf
import com.schwarckstudio.lionfitness.domain.logic.totalsOf
import com.schwarckstudio.lionfitness.domain.model.Exercise
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseHistoryStats
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseImage
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseMark
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseSessionCard
import com.schwarckstudio.lionfitness.ui.components.exercises.color
import com.schwarckstudio.lionfitness.ui.components.exercises.exerciseFigure
import com.schwarckstudio.lionfitness.ui.components.exercises.figure
import com.schwarckstudio.lionfitness.ui.components.journal.ExerciseFeeling
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionEmpty
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.components.kit.LionTag
import com.schwarckstudio.lionfitness.ui.components.kit.SectionTitle
import com.schwarckstudio.lionfitness.ui.components.kit.poster
import com.schwarckstudio.lionfitness.ui.components.navigation.BottomBar
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarAction
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarMenuItem
import com.schwarckstudio.lionfitness.ui.components.navigation.TravelKey
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.components.navigation.travelsPart
import com.schwarckstudio.lionfitness.ui.components.nfc.NfcState
import com.schwarckstudio.lionfitness.ui.components.nfc.nfcState
import com.schwarckstudio.lionfitness.ui.components.workouts.NextLoadCard
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.screens.tools.Tool
import com.schwarckstudio.lionfitness.ui.screens.training.components.ExerciseSession
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LocalHasWatch
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.equipmentLabel
import com.schwarckstudio.lionfitness.util.levelLabel

/** Un ejercicio: cómo se hace y cómo le ha ido a la persona con él. */
@Composable
fun ExerciseDetailScreen(exerciseId: String, viewModel: ExerciseDetailViewModel = hiltViewModel()) {
    val state by remember(exerciseId) { viewModel.stateOf(exerciseId) }.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current
    var tab by rememberSaveable(exerciseId) { mutableIntStateOf(0) }
    val exercise = state.exercise
    val favorite = exercise?.let {
        TopBarAction(stringResource(if (it.isFavorite) R.string.exercise_unfavorite else R.string.exercise_favorite), if (it.isFavorite) UiIcons.HeartFilled else UiIcons.Heart, { viewModel.toggleFavorite(it) })
    }
    val share = if (state.sessions.isNullOrEmpty()) null else TopBarAction(stringResource(R.string.common_share), UiIcons.Share) { navigator.navigate(Screen.Share(ShareTopic.Exercise, exerciseId)) }
    val compare = if (state.sessions.isNullOrEmpty()) null else TopBarMenuItem(stringResource(R.string.compare_with_other), { navigator.navigate(Screen.Compare(exerciseId)) }, UiIcons.Scale)
    val percents = if (state.sessions.isNullOrEmpty() || exercise?.measure != Measure.WEIGHT) null
    else TopBarMenuItem(stringResource(R.string.tool_percent), { navigator.navigate(Screen.Tools(Tool.Percent, exerciseId)) }, UiIcons.Plates)
    var recording by rememberSaveable(exerciseId) { mutableStateOf(false) }
    val context = LocalContext.current
    val sticker = if (exercise == null || remember { nfcState(context) } == NfcState.None) null else TopBarMenuItem(stringResource(R.string.sticker_title), { recording = true }, UiIcons.Sticker)
    if (recording && exercise != null) StickerSheet(EXERCISE_LINK + exerciseId, exercise.name, { viewModel.linkSticker(exerciseId, it) }) { recording = false }
    ConfigureTopBar(stringResource(R.string.exercise_title), onBackClick = { navigator.back() }, actions = listOfNotNull(share, favorite), menuItems = listOfNotNull(compare, percents, sticker))
    if (exercise == null) return
    LazyColumn(
        Modifier.fillMaxSize(), contentPadding = barsPadding(BottomBar.None), verticalArrangement = Arrangement.spacedBy(LionSpace.x12)
    ) {
        item(key = "header") { ExerciseHeader(exercise) }
        item(key = "tabs") {
            LionTabs(listOf(stringResource(R.string.exercise_tab_technique), stringResource(R.string.exercise_tab_log)), tab, { tab = it }, Modifier.padding(top = LionSpace.x4))
        }
        if (tab == 0) technique(exercise, state, { viewModel.setLoadRule(exerciseId, it) }, { tab = 1 }, { navigator.navigate(Screen.RoutineDetail(it)) }) { navigator.navigate(Screen.ExerciseDetail(it)) }
        else log(exercise, state, { viewModel.setTrainingMax(exerciseId, it) }, { viewModel.setGoal(exerciseId, it) }, { navigator.navigate(if (it == Lacks.Sex) Screen.Profile else Screen.BodyMeasurements) }) { navigator.navigate(Screen.WorkoutDetail(it)) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExerciseHeader(exercise: Exercise) {
    Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
        // Si no carga, mejor empezar por el nombre que por un hueco enorme
        var hasMedia by remember(exercise.id) { mutableStateOf(!exercise.gifUrl.isNullOrBlank() || !exercise.localMediaPath.isNullOrBlank()) }
        if (hasMedia) {
            // Los GIF del catálogo tienen fondo blanco: la tarjeta también lo es en oscuro
            Box(Modifier.fillMaxWidth().aspectRatio(1.25f).clip(LionShapes.Card).background(LionTheme.colors.Paper), contentAlignment = Alignment.Center) {
                ExerciseImage(
                    exercise.gifUrl, exercise.localMediaPath, exercise.name, Modifier.fillMaxSize(), playGif = true,
                    contentScale = if (exercise.isCustom) ContentScale.Crop else ContentScale.Fit,
                    target = exercise.target,
                    onError = { hasMedia = false }
                )
            }
        }
        val color = kindOf(listOf(exercise.work to 1)).color
        if (!hasMedia) FigurePoster(exercise.name, color, Modifier.travelsPart(TravelKey.mark(exercise.id)))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
            Text(
                exercise.name.replaceFirstChar { it.uppercase() }, Modifier.weight(1f).wrapContentWidth(Alignment.Start).travelsPart(TravelKey.exercise(exercise.id), turns = true), LionTheme.colors.TextPrimary, style = LionType.figure
            )
            if (hasMedia) ExerciseMark(exercise.name, exercise.work, color, Modifier.travelsPart(TravelKey.mark(exercise.id)), LionSize.Tile)
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(LionSpace.x6), verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
            LionTag(exercise.muscleGroup().label, color = LionTheme.colors.InfoText)
            if (exercise.equipment.isNotBlank()) LionTag(equipmentLabel(exercise.equipment), color = LionTheme.colors.TextPrimary)
            when {
                exercise.isStretch -> LionTag(stringResource(R.string.exercise_stretch), color = LionTheme.colors.TealText)
                exercise.compound != null -> LionTag(stringResource(if (exercise.compound) R.string.exercise_compound else R.string.exercise_isolation), color = LionTheme.colors.TextPrimary)
            }
            levelLabel(exercise.difficulty)?.let { LionTag(it, color = LionTheme.colors.TextPrimary) }
            if (LocalHasWatch.current && WatchReps.canCount(exercise)) LionTag(stringResource(R.string.exercise_watch_counts), color = LionTheme.colors.AccentText, icon = UiIcons.Watch)
            if (exercise.isCustom) LionTag(stringResource(R.string.exercise_created_by_you), color = LionTheme.colors.PurpleText)
        }
    }
}

/** Sin conexión o sin animación, la figura del ejercicio en grande sobre su color. Si el nombre no dice cuál es, no ocupa nada. */
@Composable
private fun FigurePoster(name: String, color: Color, figureModifier: Modifier) {
    val figure = remember(name) { exerciseFigure(name) } ?: return
    Box(Modifier.fillMaxWidth().aspectRatio(1.6f).poster(color, LionShapes.Card), contentAlignment = Alignment.Center) {
        Icon(painterResource(figure.drawable), null, Modifier.fillMaxHeight(0.72f).aspectRatio(1f).then(figureModifier), LionTheme.colors.OnDark)
    }
}

private fun LazyListScope.technique(exercise: Exercise, state: ExerciseDetailUiState, onLoadRule: (LoadRule?) -> Unit, onLog: () -> Unit, onRoutine: (id: String) -> Unit, onExercise: (id: String) -> Unit) {
    val steps = exercise.instructions.filter { it.isNotBlank() }
    val work = exercise.work
    val notes = listOfNotNull(exercise.description, exercise.userNotes).filter { it.isNotBlank() }
    if (notes.isNotEmpty()) item(key = "notes") {
        notes.forEach { Text(it, style = LionType.body, color = LionTheme.colors.TextSecondary) }
    }
    state.care?.let { care -> item(key = "care") { CareCard(care, state.instead, onExercise) } }
    state.sessions?.firstOrNull()?.let { last -> item(key = "last") { LastTimeCard(last, onLog) } }
    if (!work.isEmpty) item(key = "muscles") { MusclesCard(work) }
    else if (exercise.isStretch) item(key = "muscles") { MusclesCard(exercise.stretched, stringResource(R.string.exercise_stretches)) }
    if (exercise.measure.hasReps && !exercise.isStretch) item(key = "load") { LoadCard(exercise, onLoadRule) }
    if (steps.isNotEmpty()) item(key = "steps") {
        Column(Modifier.padding(top = LionSpace.x4), verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
            SectionTitle(stringResource(R.string.exercise_how_to))
            LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x16)) {
                steps.forEachIndexed { index, step ->
                    Row {
                        Box(Modifier.size(LionSize.Dot).background(LionTheme.colors.Cell, CircleShape), contentAlignment = Alignment.Center) {
                            Text((index + 1).toString(), style = LionType.number, color = LionTheme.colors.TextPrimary)
                        }
                        Text(step.trim(), Modifier.weight(1f).padding(start = LionSpace.x12, top = LionSpace.x4), style = LionType.body, color = LionTheme.colors.TextPrimary)
                    }
                }
            }
        }
    }
    ExerciseGuide.of(exercise)?.let { guide -> item(key = "guide") { GuideSection(guide) } }
    if (steps.isEmpty() && notes.isEmpty()) item(key = "no_steps") {
        LionEmpty(UiIcons.Note, stringResource(R.string.exercise_no_steps_title), stringResource(R.string.exercise_no_steps_message))
    }
    if (state.routines.isNotEmpty()) item(key = "routines") { InRoutines(exercise.id, state.routines, onRoutine) }
    if (state.similar.isNotEmpty()) item(key = "similar") { SimilarOnes(state.similar, onExercise) }
}

private fun LazyListScope.log(exercise: Exercise, state: ExerciseDetailUiState, onTrainingMax: (Double?) -> Unit, onGoal: (ExerciseGoal?) -> Unit, onTell: (Lacks) -> Unit, onOpenWorkout: (String) -> Unit) {
    val sessions = state.sessions ?: return
    val exerciseId = exercise.id
    val measure = exercise.measure
    val load = exercise.load
    val next = state.nextLoad
    if (sessions.isEmpty()) {
        item(key = "empty") {
            Box(Modifier.fillMaxWidth().padding(vertical = LionSpace.x24), contentAlignment = Alignment.Center) {
                LionEmpty(UiIcons.History, stringResource(R.string.history_empty_title), stringResource(R.string.history_empty_message))
            }
        }
        return
    }
    if (next != null) item(key = "next") {
        Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
            SectionTitle(stringResource(R.string.load_next_time))
            NextLoadCard(next, color = LionTheme.colors.CardBackground)
        }
    }
    if (measure.hasReps && !exercise.isStretch) item(key = "goal") { GoalCard(exercise, state.goal, sessions, onGoal) }
    state.base?.let { base -> item(key = "training_max") { TrainingMaxCard(exercise, base, onTrainingMax) } }
    item(key = "stats") { ExerciseHistoryStats(sessions, measure, LionTheme.colors.CardBackground) }
    val measured = sessions.filter { it.figure(measure) > 0 }.sortedBy { it.date }
    if (measured.size > 1) item(key = "progress") { ProgressCard(measured, measure, load) }
    val days = sessions.map { it.toDay() }
    val best = if (measure == Measure.WEIGHT) bestByReps(days) else emptyList()
    if (best.isNotEmpty()) item(key = "best") { BestByReps(best) }
    state.rivals?.let { item(key = "rivals") { CompetitorsCard(it) } }
    state.lacks?.let { item(key = "rivals") { CompetitorsAsk(it) { onTell(it) } } }
    totalsOf(days, load)?.let { totals -> item(key = "totals") { ExerciseTotalsCard(totals, measure) } }
    item(key = "feeling") { ExerciseFeeling(exerciseId, Modifier.padding(top = LionSpace.x6)) }
    item(key = "sessions_title") { SectionTitle(stringResource(R.string.exercise_sessions), Modifier.padding(top = LionSpace.x6)) }
    items(sessions, key = { it.id }) { ExerciseSessionCard(it, color = LionTheme.colors.CardBackground) { onOpenWorkout(it.id) } }
}
