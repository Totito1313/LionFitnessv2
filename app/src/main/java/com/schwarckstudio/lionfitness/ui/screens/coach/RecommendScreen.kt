package com.schwarckstudio.lionfitness.ui.screens.coach

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.Gear
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.domain.logic.CoachPlan
import com.schwarckstudio.lionfitness.domain.logic.CoachWish
import com.schwarckstudio.lionfitness.domain.logic.DraftExercise
import com.schwarckstudio.lionfitness.domain.logic.ExerciseSource
import com.schwarckstudio.lionfitness.domain.logic.RoutineDraft
import com.schwarckstudio.lionfitness.domain.logic.RoutineFocus
import com.schwarckstudio.lionfitness.domain.logic.Study
import com.schwarckstudio.lionfitness.domain.logic.effectiveReps
import com.schwarckstudio.lionfitness.domain.logic.totalWork
import com.schwarckstudio.lionfitness.ui.components.coach.SourceLink
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyMap
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseThumb
import com.schwarckstudio.lionfitness.ui.components.kit.Hairline
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionChip
import com.schwarckstudio.lionfitness.ui.components.kit.LionEmpty
import com.schwarckstudio.lionfitness.ui.components.kit.LionGoalBar
import com.schwarckstudio.lionfitness.ui.components.kit.LionRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionStepper
import com.schwarckstudio.lionfitness.ui.components.kit.LionSwitchRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.components.kit.LionTone
import com.schwarckstudio.lionfitness.ui.components.kit.LocalToasts
import com.schwarckstudio.lionfitness.ui.components.kit.SectionTitle
import com.schwarckstudio.lionfitness.ui.components.kit.StatCell
import com.schwarckstudio.lionfitness.ui.components.kit.fadingVerticalScroll
import com.schwarckstudio.lionfitness.ui.components.routines.detail.BottomAction
import com.schwarckstudio.lionfitness.ui.components.navigation.BottomBar
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarAction
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.localText

private val Minutes = listOf(30, 45, 60, 75, 90)
private const val WeekShown = 8

/** Una rutina hecha para lo que a la persona le falta: qué quiere, qué le sale y por qué cada ejercicio. */
@Composable
fun RecommendScreen(muscle: Muscle?, viewModel: RecommendViewModel = hiltViewModel()) {
    LaunchedEffect(muscle) { viewModel.start(muscle) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current
    val toasts = LocalToasts.current
    val saved = stringResource(R.string.recommend_saved)
    var editing by rememberSaveable { mutableStateOf<Int?>(null) }
    val again = TopBarAction(stringResource(R.string.recommend_another), UiIcons.Repeat, viewModel::another)
    ConfigureTopBar(stringResource(R.string.recommend_title), onBackClick = { navigator.back() }, actions = if (state.draft != null) listOf(again) else emptyList())
    if (state.isLoading) return
    if (!state.isOn) return Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { LionEmpty(UiIcons.Sparkle, stringResource(R.string.recommend_off_title), stringResource(R.string.recommend_off_message), hero = true) }
    val draft = state.draft
    val plan = state.plan
    editing?.let { index ->
        draft?.exercises?.getOrNull(index)?.let { exercise ->
            ExerciseSheet(exercise, remember(index, draft) { viewModel.alternatives(index) }, { viewModel.set(index, it) }, { viewModel.set(index, null); editing = null }) { editing = null }
        }
    }
    Box(Modifier.fillMaxSize()) {
        LazyColumn(Modifier.fillMaxSize(), contentPadding = barsPadding(BottomBar.IslandAndRow), verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
            item(key = "wish") { WishCard(state.wish, viewModel::wish) }
            if (draft == null || plan == null) {
                item(key = "none") { LionEmpty(UiIcons.Search, stringResource(R.string.recommend_none_title), stringResource(R.string.recommend_none_message)) }
                return@LazyColumn
            }
            item(key = "summary") { SummaryCard(draft) }
            itemsIndexed(draft.exercises, key = { _, it -> it.exercise.id }) { index, exercise -> PickCard(exercise) { editing = index } }
            item(key = "week") { WeekAfter(plan.copy(draft = draft)) }
            item(key = "sources") {
                Column(Modifier.padding(horizontal = LionSpace.x4)) {
                    Text(stringResource(R.string.recommend_sources), style = LionType.caption, color = LionTheme.colors.TextSecondary)
                    listOf(Study.Volume, Study.Failure, Study.Variation).forEach { SourceLink(it) }
                }
            }
        }
        if (draft != null && draft.exercises.isNotEmpty()) BottomAction(Modifier.align(Alignment.BottomCenter)) {
            Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
                LionButton(
                    stringResource(R.string.recommend_save), { viewModel.save { id -> toasts.show(saved, LionTone.Success); navigator.replace(Screen.RoutineDetail(id)) } }, Modifier.weight(1f), LionButtonStyle.Secondary,
                    enabled = !state.isSaving
                )
                LionButton(
                    stringResource(R.string.recommend_train), { viewModel.save { navigator.replace(Screen.ActiveWorkout(it)) } }, Modifier.weight(1f), icon = UiIcons.Play, loading = state.isSaving
                )
            }
        }
    }
}

/** Lo que se pide: qué entrenar, cuánto rato, con qué y de dónde salen los ejercicios. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WishCard(wish: CoachWish, onWish: (CoachWish.() -> CoachWish) -> Unit) {
    var choosingGear by rememberSaveable { mutableStateOf(false) }
    if (choosingGear) GearSheet(wish.gear, { gear -> onWish { copy(gear = gear) } }) { choosingGear = false }
    LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(LionSpace.x6), verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
            wish.muscle?.let { LionChip(it.label, true, {}) }
            RoutineFocus.entries.forEach { focus -> LionChip(focus.label, wish.muscle == null && focus == wish.focus, { onWish { copy(focus = focus) } }) }
        }
        LionTabs(Minutes.map { "$it min" }, Minutes.indexOf(wish.minutes).coerceAtLeast(0), { onWish { copy(minutes = Minutes[it]) } })
        FlowRow(horizontalArrangement = Arrangement.spacedBy(LionSpace.x6), verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
            ExerciseSource.entries.forEach { source -> LionChip(source.label, source == wish.source, { onWish { copy(source = source) } }) }
        }
        Hairline()
        LionRow(
            stringResource(R.string.recommend_gear), icon = UiIcons.Barbell,
            value = if (wish.gear.size == Gear.entries.size) stringResource(R.string.recommend_gear_all) else wish.gear.sortedBy { it.ordinal }.take(2).joinToString(", ") { it.label } + if (wish.gear.size > 2) "…" else "",
            onClick = { choosingGear = true }
        )
    }
}

@Composable
private fun GearSheet(gear: Set<Gear>, onGear: (Set<Gear>) -> Unit, onDismiss: () -> Unit) {
    LionSheet(onDismiss, title = stringResource(R.string.recommend_gear), subtitle = stringResource(R.string.recommend_gear_note), scrolls = false) {
        Column(Modifier.weight(1f, fill = false).fadingVerticalScroll()) {
            Gear.entries.forEachIndexed { index, one ->
                if (index > 0) Hairline()
                // Sin nada no hay rutina: el último no se puede quitar
                LionSwitchRow(one.label, one in gear, { on -> (if (on) gear + one else gear - one).takeIf { it.isNotEmpty() }?.let(onGear) })
            }
        }
    }
}

@Composable
private fun SummaryCard(draft: RoutineDraft) {
    val work = remember(draft) { draft.exercises.map { it.exercise.work to it.sets }.totalWork() }
    LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
        Text(draft.name, style = LionType.headline, color = LionTheme.colors.TextPrimary)
        BodyMap(work, Modifier.height(LionTheme.tokens.blocks.bodyMap.dp).align(Alignment.CenterHorizontally))
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            val cell = Modifier.weight(1f).fillMaxHeight()
            StatCell(stringResource(R.string.report_sets), draft.sets.toString(), cell)
            StatCell(stringResource(R.string.routine_duration_label), draft.minutes.toString(), cell, "min")
            StatCell(stringResource(R.string.recommend_effective), draft.effectiveReps().toString(), cell, "reps")
        }
        Text(stringResource(R.string.recommend_effective_note), style = LionType.caption, color = LionTheme.colors.TextSecondary)
    }
}

/** Un ejercicio con lo que se le pide y, debajo, por qué está. */
@Composable
private fun PickCard(exercise: DraftExercise, onEdit: () -> Unit) {
    val colors = LionTheme.colors
    LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x10), onClick = onEdit) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
            ExerciseThumb(exercise.exercise.gifUrl, exercise.exercise.localMediaPath, exercise.exercise.target, size = LionSize.Tile, work = exercise.exercise.work)
            Column(Modifier.weight(1f)) {
                Text(exercise.exercise.name.replaceFirstChar { it.uppercase() }, style = LionType.title, color = colors.TextPrimary)
                Text(exercise.amount(), style = LionType.secondary, color = colors.TextSecondary)
            }
            LionButton(stringResource(R.string.compare_change), onEdit, style = LionButtonStyle.Secondary, size = LionButtonSize.Small)
        }
        if (exercise.why.isNotBlank()) {
            Hairline()
            Text(exercise.why, style = LionType.secondary, color = colors.TextPrimary)
        }
    }
}

/** «3 × 6-10 · 62,5 kg · RPE 8». */
@Composable
private fun DraftExercise.amount(): String = listOfNotNull(
    if (reps != null) "$sets × $repsText" else seconds?.let { "$sets × $it s" } ?: pluralStringResource(R.plurals.muscles_sets, sets, sets.toString()), kilos?.takeIf { it > 0 }?.let { "${it.localText(1)} kg" }, rpe?.let { "RPE ${it.toDouble().localText(1)}" }
).joinToString(" · ")

/** Cambiar cuánto se hace, ponerlo por otro o quitarlo. */
@Composable
private fun ExerciseSheet(exercise: DraftExercise, others: List<DraftExercise>, onChange: (DraftExercise) -> Unit, onRemove: () -> Unit, onDismiss: () -> Unit) {
    LionSheet(onDismiss, title = exercise.exercise.name.replaceFirstChar { it.uppercase() }, subtitle = exercise.amount(), scrolls = false) {
        Column(Modifier.weight(1f, fill = false).fadingVerticalScroll(), verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
            Asked(stringResource(R.string.report_sets)) { LionStepper(exercise.sets, { onChange(exercise.copy(sets = it)) }, 1..DraftExercise.MOST_SETS, stringResource(R.string.report_sets)) }
            exercise.reps?.let { reps ->
                val from = stringResource(R.string.recommend_reps_from)
                val to = stringResource(R.string.recommend_reps_to)
                Asked(from) { LionStepper(reps.first, { onChange(exercise.copy(reps = it..maxOf(it, reps.last))) }, 1..DraftExercise.MOST_REPS_ASKED, from) }
                Asked(to) { LionStepper(reps.last, { onChange(exercise.copy(reps = minOf(it, reps.first)..it)) }, 1..DraftExercise.MOST_REPS_ASKED, to) }
            }
            exercise.kilos?.let { kilos ->
                // De medio en medio kilo no se acabaría nunca: de 2,5 en 2,5
                Asked(stringResource(R.string.tool_weight)) {
                    LionStepper((kilos / KiloStep).toInt(), { onChange(exercise.copy(kilos = it * KiloStep)) }, 0..MostKiloSteps, stringResource(R.string.tool_weight), valueText = kilos.localText(1), unit = "kg")
                }
            }
            if (others.isNotEmpty()) SectionTitle(stringResource(R.string.recommend_swap), Modifier.padding(top = LionSpace.x4))
            others.forEachIndexed { index, other ->
                if (index > 0) Hairline()
                LionRow(
                    other.exercise.name.replaceFirstChar { it.uppercase() }, subtitle = other.why, onClick = { onChange(other); onDismiss() },
                    leading = { ExerciseThumb(other.exercise.gifUrl, other.exercise.localMediaPath, other.exercise.target, size = LionSize.Large, work = other.exercise.work) }
                )
            }
            LionButton(stringResource(R.string.recommend_remove), onRemove, Modifier.fillMaxWidth(), LionButtonStyle.Danger, icon = UiIcons.Trash)
        }
    }
}

private const val KiloStep = 2.5
private const val MostKiloSteps = 200

@Composable
private fun Asked(label: String, control: @Composable () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), style = LionType.body, color = LionTheme.colors.TextPrimary)
        control()
    }
}

/** Cómo queda la semana de cada músculo si se hace. */
@Composable
private fun WeekAfter(plan: CoachPlan) {
    val touched = plan.needs.map { it to plan.added(it.muscle) }.filter { it.second > 0f }.sortedByDescending { it.second }.take(WeekShown)
    if (touched.isEmpty()) return
    Column(Modifier.padding(top = LionSpace.x8), verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
        SectionTitle(stringResource(R.string.recommend_week))
        LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
            touched.forEach { (need, added) ->
                Column(Modifier.semantics(mergeDescendants = true) {}, verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
                    Row {
                        Text(need.muscle.label, Modifier.weight(1f), style = LionType.body, color = LionTheme.colors.TextPrimary)
                        Text("${need.done.toDouble().localText(1)} → ${(need.done + added).toDouble().localText(1)}", style = LionType.number, color = LionTheme.colors.TextPrimary)
                    }
                    LionGoalBar(need.done + added, need.goal.from.toFloat(), need.goal.to.toFloat())
                }
            }
            Text(stringResource(R.string.recommend_week_note), style = LionType.caption, color = LionTheme.colors.TextSecondary)
        }
    }
}
