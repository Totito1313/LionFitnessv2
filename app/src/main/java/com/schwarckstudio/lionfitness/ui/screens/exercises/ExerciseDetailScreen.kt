package com.schwarckstudio.lionfitness.ui.screens.exercises

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.domain.logic.BodyWork
import com.schwarckstudio.lionfitness.domain.logic.NextLoad
import com.schwarckstudio.lionfitness.domain.logic.ShareTopic
import com.schwarckstudio.lionfitness.domain.model.Exercise
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyMap
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseHistoryStats
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseImage
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseSessionCard
import com.schwarckstudio.lionfitness.ui.components.exercises.figure
import com.schwarckstudio.lionfitness.ui.components.journal.ExerciseFeeling
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionEmpty
import com.schwarckstudio.lionfitness.ui.components.kit.LionLineChart
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.components.kit.LionTag
import com.schwarckstudio.lionfitness.ui.components.kit.SectionTitle
import com.schwarckstudio.lionfitness.ui.components.kit.figureWithUnit
import com.schwarckstudio.lionfitness.ui.components.kit.glow
import com.schwarckstudio.lionfitness.ui.components.navigation.BottomBar
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarAction
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarMenuItem
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.components.workouts.NextLoadCard
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.screens.tools.Tool
import com.schwarckstudio.lionfitness.ui.screens.training.components.ExerciseSession
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.clockText
import com.schwarckstudio.lionfitness.util.dayText
import com.schwarckstudio.lionfitness.util.equipmentLabel
import com.schwarckstudio.lionfitness.util.levelLabel
import com.schwarckstudio.lionfitness.util.toLocalDate
import com.schwarckstudio.lionfitness.util.toLocalText

/** Un ejercicio: cómo se hace y cómo le ha ido a la persona con él. */
@Composable
fun ExerciseDetailScreen(exerciseId: String, viewModel: ExerciseDetailViewModel = hiltViewModel()) {
    LaunchedEffect(exerciseId) { viewModel.setExerciseId(exerciseId) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current
    var tab by rememberSaveable(exerciseId) { mutableIntStateOf(0) }
    // El ViewModel puede tener aún el ejercicio anterior
    val exercise = state.exercise?.takeIf { it.id == exerciseId }
    val favorite = exercise?.let {
        TopBarAction(stringResource(if (it.isFavorite) R.string.exercise_unfavorite else R.string.exercise_favorite), if (it.isFavorite) UiIcons.HeartFilled else UiIcons.Heart, viewModel::toggleFavorite)
    }
    val share = if (state.sessions.isNullOrEmpty()) null else TopBarAction(stringResource(R.string.common_share), UiIcons.Share) { navigator.navigate(Screen.Share(ShareTopic.Exercise, exerciseId)) }
    val compare = if (state.sessions.isNullOrEmpty()) null else TopBarMenuItem(stringResource(R.string.compare_with_other), { navigator.navigate(Screen.Compare(exerciseId)) }, UiIcons.Scale)
    val percents = if (state.sessions.isNullOrEmpty() || exercise?.measure != Measure.WEIGHT) null
    else TopBarMenuItem(stringResource(R.string.tool_percent), { navigator.navigate(Screen.Tools(Tool.Percent, exerciseId)) }, UiIcons.Plates)
    ConfigureTopBar(stringResource(R.string.exercise_title), onBackClick = { navigator.back() }, actions = listOfNotNull(share, favorite), menuItems = listOfNotNull(compare, percents))
    if (exercise == null) return
    LazyColumn(
        Modifier.fillMaxSize(), contentPadding = barsPadding(BottomBar.None), verticalArrangement = Arrangement.spacedBy(LionSpace.x12)
    ) {
        item(key = "header") { ExerciseHeader(exercise) }
        item(key = "tabs") {
            LionTabs(listOf(stringResource(R.string.exercise_tab_technique), stringResource(R.string.exercise_tab_log)), tab, { tab = it }, Modifier.padding(top = LionSpace.x4))
        }
        if (tab == 0) technique(exercise) else log(exerciseId, state.sessions, exercise.measure, state.nextLoad) { navigator.navigate(Screen.WorkoutDetail(it)) }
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
        Text(exercise.name.replaceFirstChar { it.uppercase() }, style = LionType.figure, color = LionTheme.colors.TextPrimary)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(LionSpace.x6), verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
            LionTag(exercise.muscleGroup().label, color = LionTheme.colors.InfoText)
            if (exercise.equipment.isNotBlank()) LionTag(equipmentLabel(exercise.equipment), color = LionTheme.colors.TextPrimary)
            when {
                exercise.isStretch -> LionTag(stringResource(R.string.exercise_stretch), color = LionTheme.colors.TealText)
                exercise.compound != null -> LionTag(stringResource(if (exercise.compound) R.string.exercise_compound else R.string.exercise_isolation), color = LionTheme.colors.TextPrimary)
            }
            levelLabel(exercise.difficulty)?.let { LionTag(it, color = LionTheme.colors.TextPrimary) }
            if (exercise.isCustom) LionTag(stringResource(R.string.exercise_created_by_you), color = LionTheme.colors.PurpleText)
        }
    }
}

private fun LazyListScope.technique(exercise: Exercise) {
    val steps = exercise.instructions.filter { it.isNotBlank() }
    val work = exercise.work
    val notes = listOfNotNull(exercise.description, exercise.userNotes).filter { it.isNotBlank() }
    if (notes.isNotEmpty()) item(key = "notes") {
        notes.forEach { Text(it, style = LionType.body, color = LionTheme.colors.TextSecondary) }
    }
    if (!work.isEmpty) item(key = "muscles") { MusclesCard(work) }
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
    if (steps.isEmpty() && notes.isEmpty()) item(key = "no_steps") {
        LionEmpty(UiIcons.Note, stringResource(R.string.exercise_no_steps_title), stringResource(R.string.exercise_no_steps_message))
    }
}

private fun LazyListScope.log(exerciseId: String, sessions: List<ExerciseSession>?, measure: Measure, next: NextLoad?, onOpenWorkout: (String) -> Unit) {
    if (sessions == null) return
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
    item(key = "stats") { ExerciseHistoryStats(sessions, measure, LionTheme.colors.CardBackground) }
    val measured = sessions.filter { it.figure(measure) > 0 }.sortedBy { it.date }
    if (measured.size > 1) item(key = "progress") { ProgressCard(measured, measure) }
    item(key = "feeling") { ExerciseFeeling(exerciseId, Modifier.padding(top = LionSpace.x6)) }
    item(key = "sessions_title") { SectionTitle(stringResource(R.string.exercise_sessions), Modifier.padding(top = LionSpace.x6)) }
    items(sessions, key = { it.id }) { ExerciseSessionCard(it, color = LionTheme.colors.CardBackground) { onOpenWorkout(it.id) } }
}

/**
 * Cómo cambia un ejercicio: con kilos, la repetición máxima estimada, que junta peso y repeticiones en una
 * sola cifra. Sin ellos, las repeticiones, el tiempo o la distancia.
 */
@Composable
private fun ProgressCard(sessions: List<ExerciseSession>, measure: Measure) {
    var selected by remember(sessions) { mutableStateOf<Int?>(null) }
    val locale = appLocale
    val shown = sessions[selected ?: sessions.lastIndex]
    val title = stringResource(
        when (measure) {
            Measure.WEIGHT -> R.string.exercise_one_rm_estimate
            Measure.BODYWEIGHT -> R.string.exercise_most_reps
            Measure.TIME -> R.string.exercise_longest
            Measure.DISTANCE -> R.string.exercise_day_distance
        }
    )
    val unit = when (measure) { Measure.WEIGHT -> "kg"; Measure.BODYWEIGHT -> "reps"; Measure.TIME -> ""; Measure.DISTANCE -> "km" }
    val text = { value: Double, decimals: Int -> if (measure == Measure.TIME) clockText(value.toLong()) else value.toLocalText(locale, decimals, grouping = true) }
    LionCard(Modifier.fillMaxWidth()) {
        Text(
            if (selected == null) title else dayText(shown.date, locale),
            style = LionType.secondary, color = LionTheme.colors.TextSecondary
        )
        Text(figureWithUnit(text(shown.figure(measure), if (measure == Measure.DISTANCE) 2 else 1), unit), style = LionType.headline, color = LionTheme.colors.TextPrimary)
        Spacer(Modifier.height(LionSpace.x8))
        LionLineChart(
            values = sessions.map { it.figure(measure) },
            days = sessions.map { it.date.toLocalDate().toEpochDay() },
            startLabel = dayText(sessions.first().date, locale),
            endLabel = dayText(sessions.last().date, locale),
            selected = selected,
            onSelect = { selected = it },
            description = stringResource(
                R.string.exercise_progress_description, title, text(sessions.first().figure(measure), 1), text(sessions.last().figure(measure), 1), unit
            ),
            format = { text(it, if (measure == Measure.DISTANCE) 1 else 0) }
        )
    }
}

/** Dónde se nota el ejercicio: el dibujo y, al lado, los nombres. */
@Composable
private fun MusclesCard(work: BodyWork) {
    val (main, helpers) = work.muscles.entries.partition { it.value >= 1f }
    LionCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BodyMap(work, Modifier.height(196.dp).glow(LionTheme.colors.Chart))
            Column(Modifier.weight(1f).padding(start = LionSpace.x16), verticalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
                MuscleNames(R.string.exercise_mainly_works, main.map { it.key }, LionType.title)
                MuscleNames(R.string.exercise_also_works, helpers.map { it.key }, LionType.body)
            }
        }
    }
}

@Composable
private fun MuscleNames(@StringRes title: Int, muscles: List<Muscle>, style: TextStyle) {
    if (muscles.isEmpty()) return
    Column {
        Text(stringResource(title), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
        Text(muscles.joinToString("\n") { it.label }, style = style, color = LionTheme.colors.TextPrimary)
    }
}
