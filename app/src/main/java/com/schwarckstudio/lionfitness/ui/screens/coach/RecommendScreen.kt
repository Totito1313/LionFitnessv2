package com.schwarckstudio.lionfitness.ui.screens.coach

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.data.model.MuscleGroup
import com.schwarckstudio.lionfitness.domain.logic.CoachPlan
import com.schwarckstudio.lionfitness.domain.logic.CoachWish
import com.schwarckstudio.lionfitness.domain.logic.DraftExercise
import com.schwarckstudio.lionfitness.domain.logic.ExerciseSource
import com.schwarckstudio.lionfitness.domain.logic.Gap
import com.schwarckstudio.lionfitness.domain.logic.RoutineDraft
import com.schwarckstudio.lionfitness.domain.logic.RoutineFocus
import com.schwarckstudio.lionfitness.domain.logic.Study
import com.schwarckstudio.lionfitness.domain.logic.effectiveReps
import com.schwarckstudio.lionfitness.domain.logic.gaps
import com.schwarckstudio.lionfitness.domain.logic.mainMuscle
import com.schwarckstudio.lionfitness.domain.model.Exercise
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.ui.components.coach.GearSheet
import com.schwarckstudio.lionfitness.ui.components.coach.SourceLink
import com.schwarckstudio.lionfitness.ui.components.coach.gearText
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyPoster
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseMark
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseThumb
import com.schwarckstudio.lionfitness.ui.components.exercises.color
import com.schwarckstudio.lionfitness.ui.components.kit.EmptyPage
import com.schwarckstudio.lionfitness.ui.components.kit.Hairline
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionChip
import com.schwarckstudio.lionfitness.ui.components.kit.LionDropdownMenuItem
import com.schwarckstudio.lionfitness.ui.components.kit.LionGoalBar
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionSplitButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionStepper
import com.schwarckstudio.lionfitness.ui.components.kit.LionTone
import com.schwarckstudio.lionfitness.ui.components.kit.LionTooltip
import com.schwarckstudio.lionfitness.ui.components.kit.ListLabel
import com.schwarckstudio.lionfitness.ui.components.kit.LocalToasts
import com.schwarckstudio.lionfitness.ui.components.kit.SectionTitle
import com.schwarckstudio.lionfitness.ui.components.kit.fadingEdges
import com.schwarckstudio.lionfitness.ui.components.kit.fadingVerticalScroll
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.PosterBar
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarAction
import com.schwarckstudio.lionfitness.ui.components.routines.creation.Finder
import com.schwarckstudio.lionfitness.ui.components.routines.detail.BottomAction
import com.schwarckstudio.lionfitness.ui.components.routines.detail.PosterButton
import com.schwarckstudio.lionfitness.ui.components.routines.detail.PosterLine
import com.schwarckstudio.lionfitness.ui.components.routines.detail.PosterTitle
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.screens.training.components.PosterPill
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LionVeil
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.Units
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.inShownWeight
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.localWeight
import com.schwarckstudio.lionfitness.util.shownToKilos
import com.schwarckstudio.lionfitness.util.weighed
import kotlin.math.roundToInt

private val Minutes = listOf(30, 45, 60, 75, 90)
private const val WeekShown = 8

/** Una rutina hecha para lo que a la persona le falta, en su cartel: por qué toca hoy, cuánto rato hay y qué lleva. */
@Composable
fun RecommendScreen(muscle: Muscle?, viewModel: RecommendViewModel = hiltViewModel()) {
    LaunchedEffect(muscle) { viewModel.start(muscle) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current
    var editing by rememberSaveable { mutableStateOf<Int?>(null) }
    var adding by rememberSaveable { mutableStateOf(false) }
    var asking by rememberSaveable { mutableStateOf(false) }
    val bar = remember { PosterBar() }
    val draft = state.draft
    val plan = state.plan
    val look = state.look
    ConfigureTopBar(
        look?.name ?: stringResource(R.string.recommend_title), onBackClick = { navigator.back() }, poster = bar.takeIf { look != null && state.isOn },
        actions = if (state.isLoading || !state.isOn) emptyList() else listOfNotNull(
            TopBarAction(stringResource(R.string.recommend_another), UiIcons.Repeat, viewModel::another).takeIf { draft != null }, TopBarAction(stringResource(R.string.recommend_ask), UiIcons.Edit) { asking = true }
        )
    )
    if (state.isLoading) return
    if (!state.isOn) return EmptyPage(UiIcons.Sparkle, stringResource(R.string.recommend_off_title), stringResource(R.string.recommend_off_message), color = LionTheme.colors.RoutinePull)
    if (asking) WishSheet(state.wish, viewModel::wish) { asking = false }
    if (draft == null || plan == null || look == null) return EmptyPage(UiIcons.Search, stringResource(R.string.recommend_none_title), stringResource(R.string.recommend_none_message), color = LionTheme.colors.RoutinePull) { LionButton(stringResource(R.string.recommend_ask), { asking = true }, Modifier.fillMaxWidth(), icon = UiIcons.Edit) }
    editing?.let { index ->
        draft.exercises.getOrNull(index)?.let { exercise ->
            ExerciseSheet(exercise, remember(index, draft) { viewModel.alternatives(index) }, { viewModel.set(index, it) }, { viewModel.set(index, null); editing = null }) { editing = null }
        }
    }
    if (adding) LionSheet({ adding = false }, title = stringResource(R.string.recommend_add), scrolls = false) {
        Box(Modifier.fillMaxWidth().height((LocalConfiguration.current.screenHeightDp * 0.56f).dp)) { Finder(look, state.facts, { viewModel.add(it); adding = false }) }
    }
    Poster(state, draft, plan, look, bar, viewModel::wish, onExercise = { editing = it }, onAdd = { adding = true }) { StartRow(state.isSaving, draft.exercises.isNotEmpty(), viewModel::save) { asking = true } }
}

/** El cartel ocupa toda la pantalla y las tarjetas le pasan por encima. */
@Composable
private fun Poster(
    state: RecommendUiState, draft: RoutineDraft, plan: CoachPlan, look: RoutineLook, bar: PosterBar, onWish: (CoachWish.() -> CoachWish) -> Unit, onExercise: (Int) -> Unit, onAdd: () -> Unit, button: @Composable () -> Unit
) {
    val color by animateColorAsState(look.color, tween(LionTheme.tokens.motion.medium), label = "poster")
    val scroll = rememberScrollState()
    val barBottom = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + LionTheme.tokens.topBar.height.dp
    val barPx = with(LocalDensity.current) { barBottom.roundToPx() }
    var words by remember { mutableIntStateOf(0) }
    LaunchedEffect(barPx) { snapshotFlow { words == 0 || scroll.value < words - barPx }.collect { bar.isOver = it } }
    Box(Modifier.fillMaxSize().background(color)) {
        Column(Modifier.fillMaxSize().verticalScroll(scroll)) {
            Box(Modifier.onSizeChanged { words = it.height }) {
                Box(Modifier.matchParentSize()) {
                    BodyPoster(look.shape, LionTheme.tokens.poster.body.dp, kind = look.kind, centerX = 0.8f, focusY = 0.52f, headroom = barBottom + LionSpace.x8)
                    // Lo escrito va a la izquierda, y por abajo el cuerpo se va antes de llegar a los minutos
                    Box(Modifier.matchParentSize().background(Brush.horizontalGradient(0f to color, 0.38f to color.copy(alpha = LionVeil.Dense), 0.66f to color.copy(alpha = 0f))))
                    Box(Modifier.matchParentSize().background(Brush.verticalGradient(0.62f to color.copy(alpha = 0f), 0.94f to color)))
                }
                Column(Modifier.padding(top = barBottom + LionSpace.x12, bottom = LionSpace.x14)) {
                    Column(Modifier.padding(horizontal = LionSpace.x20)) {
                        PosterLine(stringResource(R.string.recommend_today))
                        PosterTitle(draft.name)
                        Reasons(plan.copy(draft = draft).gaps, state.rested)
                    }
                    MinutesRow(state.wish.minutes) { onWish { copy(minutes = it) } }
                }
            }
            Column(Modifier.padding(horizontal = LionSpace.x10), verticalArrangement = Arrangement.spacedBy(LionTheme.tokens.card.gap.dp)) {
                Exercises(draft, plan, look, onExercise, onAdd)
                WeekAfter(plan.copy(draft = draft), draft.effectiveReps())
                LionCard(Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.recommend_sources), style = LionType.caption, color = LionTheme.colors.TextSecondary)
                    listOf(Study.Volume, Study.Failure, Study.Variation).forEach { SourceLink(it) }
                }
                Spacer(Modifier.navigationBarsPadding().height(LionSpace.action))
            }
        }
        BottomAction(Modifier.align(Alignment.BottomCenter), color, button)
    }
}

/** Empezarla ya, o guardarla para otro día. */
@Composable
private fun StartRow(isSaving: Boolean, enabled: Boolean, save: ((String) -> Unit) -> Unit, onAsk: () -> Unit) {
    val navigator = LocalNavigator.current
    val toasts = LocalToasts.current
    val saved = stringResource(R.string.recommend_saved)
    val keep = { save { id -> toasts.show(saved, LionTone.Success); navigator.replace(Screen.RoutineDetail(id)) } }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        LionSplitButton(
            stringResource(R.string.plans_start), { save { navigator.replace(Screen.ActiveWorkout(it)) } }, stringResource(R.string.program_more), Modifier.weight(1f), UiIcons.Play, fill = true, enabled = enabled && !isSaving, tone = LionTheme.colors.OnDark
        ) { close ->
            LionDropdownMenuItem(stringResource(R.string.ready_save), { close(); keep() }, icon = UiIcons.Plus)
            LionDropdownMenuItem(stringResource(R.string.recommend_ask), { close(); onAsk() }, icon = UiIcons.Edit)
        }
        PosterButton(UiIcons.Plus, stringResource(R.string.ready_save), { if (enabled && !isSaving) keep() }, size = LionTheme.tokens.button.large.dp)
    }
}

/** Por qué toca hoy: lo que lleva sin tocarse y lo que falta para la meta. */
@Composable
private fun Reasons(gaps: List<Gap>, rested: Pair<MuscleGroup, Int>?) = Column(Modifier.padding(top = LionSpace.x10).fillMaxWidth(0.58f), verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
    rested?.let { (group, days) -> Reason(UiIcons.Clock, pluralStringResource(R.plurals.recommend_rested, days, group.label, days), stringResource(R.string.recommend_rested_note)) }
    gaps.take(if (rested == null) 2 else 1).forEach { gap ->
        Reason(
            UiIcons.Scale, stringResource(R.string.suggest_missing, gap.need.muscle.label, gap.need.done.toDouble().localText(1), gap.need.goal.from),
            if (gap.reachesGoal) stringResource(R.string.recommend_reaches) else stringResource(R.string.recommend_stays, gap.after.toDouble().localText(1))
        )
    }
}

@Composable
private fun Reason(icon: ImageVector, title: String, note: String) = Row(Modifier.semantics(mergeDescendants = true) {}, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
    val ink = LionTheme.colors.OnDark
    IconCircle(icon, color = ink, size = LionSize.Medium, background = ink.copy(alpha = LionTheme.tokens.poster.button))
    Column(Modifier.weight(1f)) {
        Text(title, style = LionType.body.copy(fontWeight = FontWeight.Bold), color = ink, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Text(note, style = LionType.secondary.copy(fontWeight = FontWeight.SemiBold), color = ink)
    }
}

/** Cuánto rato hay. Cambiarlo rehace la rutina. */
@Composable
private fun MinutesRow(chosen: Int, onChoose: (Int) -> Unit) {
    // Los tres primeros caben desde el principio; más allá, se corre hasta que el elegido quede a la vista
    val first = Minutes.indexOf(chosen).let { if (it < 3) 0 else it - 1 }
    val list = rememberLazyListState(first)
    LaunchedEffect(first) { list.animateScrollToItem(first) }
    LazyRow(Modifier.padding(top = LionSpace.x14).selectableGroup().fadingEdges(list, vertical = false), list, PaddingValues(horizontal = LionSpace.x16), horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
        items(Minutes) { minutes ->
            PosterPill({ onChoose(minutes) }, Modifier.semantics { selected = minutes == chosen; role = Role.RadioButton }, filled = minutes == chosen, height = LionSize.Large) { ink ->
                Text("$minutes min", style = LionType.body.copy(fontWeight = FontWeight.Bold), color = ink)
            }
        }
    }
}

/** Lo que lleva. Cada uno dice qué trabaja, cuánto se le pide y se puede cambiar por otro. */
@Composable
private fun Exercises(draft: RoutineDraft, plan: CoachPlan, look: RoutineLook, onExercise: (Int) -> Unit, onAdd: () -> Unit) = LionCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(LionSpace.x14)) {
    val colors = LionTheme.colors
    Row(Modifier.padding(horizontal = LionSpace.x4), verticalAlignment = Alignment.CenterVertically) {
        Text(
            "${pluralStringResource(R.plurals.detail_exercises, draft.exercises.size, draft.exercises.size)}, ${pluralStringResource(R.plurals.train_sets_count, draft.sets, draft.sets)}",
            Modifier.weight(1f).semantics { heading() }, colors.TextPrimary, style = LionType.title
        )
        if (look.plannedKilos > 0) Text(look.plannedKilos.weighed(0), style = LionType.control.copy(fontWeight = FontWeight.Bold), color = colors.TextSecondary)
    }
    val told = mutableSetOf<Muscle>()
    draft.exercises.forEachIndexed { index, one ->
        val main = one.exercise.mainMuscle
        val need = plan.needs.find { it.muscle == main && it.done < it.goal.from }?.takeIf { told.add(it.muscle) }
        val name = one.exercise.name.replaceFirstChar { it.uppercase() }
        Row(Modifier.fillMaxWidth().pressable({ onExercise(index) }, scaleDown = LionTheme.tokens.motion.pressWide).heightIn(min = LionSize.Row), verticalAlignment = Alignment.CenterVertically) {
            ExerciseMark(name, one.exercise.work, look.color, size = LionSize.Thumb)
            Column(Modifier.weight(1f).padding(horizontal = LionSpace.x12)) {
                Text(name, style = LionType.title, color = colors.TextPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(
                    if (need != null) stringResource(R.string.recommend_missing, need.muscle.label, (need.goal.from - need.done).toDouble().localText(1)) else one.exercise.mainText(),
                    style = LionType.secondary, color = colors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
            Text(one.shortAmount(), style = LionType.number.copy(fontWeight = FontWeight.Bold), color = colors.TextPrimary)
            LionIconButton(UiIcons.Turn, stringResource(R.string.recommend_change, name), { onExercise(index) }, Modifier.padding(start = LionSpace.x10), LionSize.Large)
        }
    }
    LionButton(stringResource(R.string.recommend_add), onAdd, Modifier.fillMaxWidth().padding(top = LionSpace.x8), LionButtonStyle.Secondary, icon = UiIcons.Plus)
}

/** Lo que trabaja a fondo, los dos primeros. */
@Composable
private fun Exercise.mainText(): String = work.muscles.entries.sortedByDescending { it.value }.map { it.key.label }.take(2).let { names ->
    if (names.size < 2) names.firstOrNull().orEmpty() else stringResource(R.string.recommend_two, names[0], names[1].lowercase(appLocale))
}

/** «4 × 92,5 kg»; sin peso, «3 × 8-12». */
@Composable
private fun DraftExercise.shortAmount(): String = kilos?.takeIf { it > 0 }?.let { "$sets × ${it.localWeight(1)}" } ?: if (reps != null) "$sets × $repsText" else seconds?.let { "$sets × $it s" } ?: sets.toString()

/** Cómo se quiere: qué entrenar, de dónde salen los ejercicios y con qué se cuenta. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WishSheet(wish: CoachWish, onWish: (CoachWish.() -> CoachWish) -> Unit, onDismiss: () -> Unit) {
    var choosingGear by rememberSaveable { mutableStateOf(false) }
    if (choosingGear) GearSheet(wish.gear, { gear -> onWish { copy(gear = gear) } }) { choosingGear = false }
    LionSheet(onDismiss, title = stringResource(R.string.recommend_ask), subtitle = stringResource(R.string.recommend_ask_note)) {
        Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
            ListLabel(stringResource(R.string.recommend_ask_what))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(LionSpace.x6), verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
                wish.muscle?.let { LionChip(it.label, true, {}) }
                RoutineFocus.entries.forEach { focus -> LionChip(focus.label, wish.muscle == null && focus == wish.focus, { onWish { copy(focus = focus) } }) }
            }
            ListLabel(stringResource(R.string.recommend_ask_from), Modifier.padding(top = LionSpace.x6))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(LionSpace.x6), verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
                ExerciseSource.entries.forEach { source -> LionChip(source.label, source == wish.source, { onWish { copy(source = source) } }) }
            }
            LionRow(
                stringResource(R.string.recommend_gear), icon = UiIcons.Barbell,
                value = gearText(wish.gear),
                onClick = { choosingGear = true }
            )
        }
    }
}

/** «3 × 6-10 · 62,5 kg · RPE 8». */
@Composable
private fun DraftExercise.amount(): String = listOfNotNull(
    if (reps != null) "$sets × $repsText" else seconds?.let { "$sets × $it s" } ?: pluralStringResource(R.plurals.muscles_sets, sets, sets.toString()), kilos?.takeIf { it > 0 }?.let { it.weighed(1) }, rpe?.let { "RPE ${it.toDouble().localText(1)}" }
).joinToString(" · ")

/** Cambiar cuánto se hace, ponerlo por otro o quitarlo. */
@Composable
private fun ExerciseSheet(exercise: DraftExercise, others: List<DraftExercise>, onChange: (DraftExercise) -> Unit, onRemove: () -> Unit, onDismiss: () -> Unit) {
    LionSheet(onDismiss, title = exercise.exercise.name.replaceFirstChar { it.uppercase() }, subtitle = exercise.amount(), scrolls = false) {
        Column(Modifier.weight(1f, fill = false).fadingVerticalScroll(), verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
            if (exercise.why.isNotBlank()) Text(exercise.why, Modifier.fillMaxWidth().clip(LionShapes.Tile).background(LionTheme.colors.Cell).padding(LionSpace.x14), LionTheme.colors.TextPrimary, style = LionType.body)
            Asked(stringResource(R.string.report_sets)) { LionStepper(exercise.sets, { onChange(exercise.copy(sets = it)) }, 1..DraftExercise.MOST_SETS, stringResource(R.string.report_sets)) }
            exercise.reps?.let { reps ->
                val from = stringResource(R.string.recommend_reps_from)
                val to = stringResource(R.string.recommend_reps_to)
                Asked(from) { LionStepper(reps.first, { onChange(exercise.copy(reps = it..maxOf(it, reps.last))) }, 1..DraftExercise.MOST_REPS_ASKED, from) }
                Asked(to) { LionStepper(reps.last, { onChange(exercise.copy(reps = minOf(it, reps.first)..it)) }, 1..DraftExercise.MOST_REPS_ASKED, to) }
            }
            exercise.kilos?.let { kilos ->
                // De medio en medio kilo no se acabaría nunca
                Asked(stringResource(R.string.tool_weight)) {
                    val step = Units.weightStep
                    LionStepper((kilos.inShownWeight() / step).roundToInt(), { onChange(exercise.copy(kilos = (it * step).shownToKilos())) }, 0..MostKiloSteps, stringResource(R.string.tool_weight), valueText = kilos.localWeight(1), unit = Units.weight)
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
private fun WeekAfter(plan: CoachPlan, effective: Int) {
    val touched = plan.needs.map { it to plan.added(it.muscle) }.filter { it.second > 0f }.sortedByDescending { it.second }.take(WeekShown)
    if (touched.isEmpty()) return
    LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.recommend_week), Modifier.weight(1f).semantics { heading() }, LionTheme.colors.TextPrimary, style = LionType.title)
            LionTooltip(stringResource(R.string.recommend_effective_note), title = stringResource(R.string.recommend_effective_count, effective)) { show ->
                LionButton(stringResource(R.string.recommend_effective_count, effective), show, style = LionButtonStyle.Secondary, size = LionButtonSize.Small, icon = UiIcons.Tip)
            }
        }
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
