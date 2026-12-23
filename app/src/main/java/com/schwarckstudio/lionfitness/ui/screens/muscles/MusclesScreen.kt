package com.schwarckstudio.lionfitness.ui.screens.muscles

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.BodyArea
import com.schwarckstudio.lionfitness.data.model.BodyZone
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.data.model.MusclePart
import com.schwarckstudio.lionfitness.data.model.parts
import com.schwarckstudio.lionfitness.data.model.zone
import com.schwarckstudio.lionfitness.domain.logic.BodyLevel
import com.schwarckstudio.lionfitness.domain.logic.SetGoal
import com.schwarckstudio.lionfitness.domain.logic.TrainedSets
import com.schwarckstudio.lionfitness.domain.logic.exercisesFor
import com.schwarckstudio.lionfitness.domain.logic.pieces
import com.schwarckstudio.lionfitness.domain.logic.setsFor
import com.schwarckstudio.lionfitness.domain.logic.shades
import com.schwarckstudio.lionfitness.domain.logic.total
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyAtlas
import com.schwarckstudio.lionfitness.ui.components.exercises.HEAT_STEPS
import com.schwarckstudio.lionfitness.ui.components.exercises.heatOf
import com.schwarckstudio.lionfitness.ui.components.kit.Hairline
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionProgressBar
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.kit.rememberLionHaptics
import com.schwarckstudio.lionfitness.ui.components.navigation.BottomBar
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.localText
import kotlinx.coroutines.delay

/** Lo que se queda en cada día al ir sumando la semana. */
private const val DayStep = 850L

/** El cuerpo entero, la semana día a día y las series que faltan para la meta de cada músculo. */
@Composable
fun MusclesScreen(viewModel: MusclesViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current
    ConfigureTopBar(stringResource(R.string.muscles_title), onBackClick = { navigator.back() })
    // Se entra siempre por la semana de hoy; al volver de un ejercicio sigue la que se miraba
    var entered by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!entered) viewModel.thisWeek()
        entered = true
    }
    if (state.isLoading) return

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
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(barsPadding(BottomBar.None)), verticalArrangement = Arrangement.spacedBy(LionSpace.x12)
    ) {
        AtlasCard(
            shown, against = if (upTo == null) shown else state.sets, goals = if (day == null && upTo == null) state.goals else emptyMap(),
            period = periodText(state, day, upTo), isEmpty = state.sets.isEmpty(), onOpenExercise = openExercise
        )
        WeekCard(
            state, day, upTo, summing, shown,
            onDay = { summing = false; day = if (day == it) null else it },
            onSum = { day = null; summing = !summing },
            onOlder = viewModel::olderWeek, onNewer = viewModel::newerWeek, onOpenExercise = openExercise
        )
        GoalsCard(state, viewModel::setGoal, openExercise)
    }
}

/** Las de un día, las de los días sumados hasta [upTo] o todas. */
private fun List<TrainedSets>.within(day: Int?, upTo: Int?): List<TrainedSets> = when {
    upTo != null -> filter { it.day <= upTo }
    day != null -> filter { it.day == day }
    else -> this
}

/** El dibujo, con las series de [shown] comparadas con las de [against], y debajo la ficha de lo que se toque. */
@Composable
private fun AtlasCard(
    shown: List<TrainedSets>, against: List<TrainedSets>, goals: Map<Muscle, SetGoal>, period: String, isEmpty: Boolean, onOpenExercise: (String) -> Unit
) {
    var level by rememberSaveable { mutableStateOf(BodyLevel.Muscles) }
    var chosenName by rememberSaveable { mutableStateOf<String?>(null) }
    val chosen = level.areas.find { it.name == chosenName }
    val haptics = rememberLionHaptics()
    fun look(at: BodyLevel, area: BodyArea?) {
        level = at
        chosenName = area?.name
    }
    val heat = remember(shown, against, level) {
        val most = against.shades(level).values.max()
        shown.shades(level).mapValues { if (most > 0f) heatOf(it.value / most) else 0f }
    }
    val worked = remember(shown) { shown.total().muscles.keys.toList() }.joinToString(", ") { it.label }.ifEmpty { stringResource(R.string.muscles_none) }
    LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
        LionTabs(
            listOf(R.string.muscles_level_zones, R.string.muscles_level_muscles, R.string.muscles_level_parts).map { stringResource(it) }, level.ordinal,
            onSelect = { index ->
                val next = BodyLevel.entries[index]
                // Al alejarse se sigue mirando lo mismo; al acercarse hay que elegir cuál de sus trozos
                look(next, chosen?.pieces?.takeIf { next < level || it.size == 1 }?.first()?.let(next::of))
            }
        )
        Box(Modifier.fillMaxWidth()) {
            BodyAtlas(
                heat, remember(chosen) { chosen?.pieces.orEmpty().toSet() },
                onTap = { part ->
                    haptics.tick()
                    val area = part?.let(level::of)
                    val closer = BodyLevel.entries.getOrNull(level.ordinal + 1)
                    // Tocar otra vez lo mismo baja al detalle, si lo tiene
                    if (area == null || area != chosen) look(level, area)
                    else if (closer != null && area.pieces.size > 1) look(closer, closer.of(part))
                    else look(level, null)
                },
                description = stringResource(R.string.body_map_description, worked), modifier = Modifier.align(Alignment.Center)
            )
            if (chosen != null) LionIconButton(
                UiIcons.Close, stringResource(R.string.muscles_whole_body), { chosenName = null }, Modifier.align(Alignment.TopEnd),
                size = LionSize.Large, background = LionTheme.colors.Cell
            )
        }
        Legend(period)
        Hairline()
        AreaSheet(level, chosen, shown, goals, isEmpty, ::look, onOpenExercise)
    }
}

/** Qué quiere decir cada tono y qué días se están viendo. */
@Composable
private fun Legend(period: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
        Text(stringResource(R.string.kit_less), style = LionType.caption, color = LionTheme.colors.TextSecondary)
        (0..HEAT_STEPS).forEach { step ->
            Box(
                Modifier.size(LegendStep).clip(LionShapes.Pill).background(LionTheme.colors.Track)
                    .background(LionTheme.colors.Chart.copy(alpha = step / HEAT_STEPS.toFloat()))
            )
        }
        Text(stringResource(R.string.kit_more), style = LionType.caption, color = LionTheme.colors.TextSecondary)
        Text(
            period, Modifier.weight(1f), style = LionType.caption, color = LionTheme.colors.TextPrimary, textAlign = TextAlign.End, maxLines = 1, overflow = TextOverflow.Ellipsis
        )
    }
}

private val LegendStep = 12.dp

/** Lo que se sabe de [area]: sus series, las de cada trozo suyo y con qué ejercicios se hicieron. Las flechas recorren el nivel sin tocar el dibujo. */
@Composable
private fun AreaSheet(
    level: BodyLevel, area: BodyArea?, shown: List<TrainedSets>, goals: Map<Muscle, SetGoal>, isEmpty: Boolean,
    onLook: (BodyLevel, BodyArea?) -> Unit, onOpenExercise: (String) -> Unit
) {
    val motion = LionTheme.tokens.motion
    fun beside(by: Int): BodyArea {
        val from = if (area != null) level.areas.indexOf(area) else if (by > 0) -1 else 0
        return level.areas[(from + by).mod(level.areas.size)]
    }
    Column(Modifier.fillMaxWidth().animateContentSize(spring(motion.slideDamping, motion.slideStiffness)), verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LionIconButton(UiIcons.Back, stringResource(R.string.muscles_previous), { onLook(level, beside(-1)) }, size = LionSize.Large)
            Column(Modifier.weight(1f).semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }, horizontalAlignment = Alignment.CenterHorizontally) {
                area?.inside?.let { Text(it.label, style = LionType.caption, color = LionTheme.colors.TextSecondary) }
                Text(
                    area?.label ?: stringResource(R.string.muscles_all_body), style = LionType.section, color = LionTheme.colors.TextPrimary, textAlign = TextAlign.Center
                )
                if (area != null || !isEmpty) Text(areaText(area, shown, goals), style = LionType.secondary, color = LionTheme.colors.TextSecondary, textAlign = TextAlign.Center)
            }
            LionIconButton(UiIcons.ChevronRight, stringResource(R.string.muscles_next), { onLook(level, beside(1)) }, size = LionSize.Large)
        }
        if (area == null) Text(
            stringResource(if (isEmpty) R.string.muscles_empty else R.string.muscles_hint), Modifier.fillMaxWidth().padding(horizontal = LionSpace.x12),
            style = LionType.secondary, color = LionTheme.colors.TextSecondary, textAlign = TextAlign.Center
        ) else AreaDetail(area, shown, onLook, onOpenExercise)
    }
}

@Composable
private fun AreaDetail(area: BodyArea, shown: List<TrainedSets>, onLook: (BodyLevel, BodyArea?) -> Unit, onOpenExercise: (String) -> Unit) {
    val inner: List<BodyArea> = when (area) {
        is BodyZone -> area.muscles
        is Muscle -> area.parts.takeIf { it.size > 1 }.orEmpty()
        is MusclePart -> emptyList()
    }
    // Lo hecho con ejercicios que no dicen qué parte trabajan: se cuenta aparte, no se reparte
    val total = remember(shown) { shown.total() }
    val loose = when (area) {
        is BodyZone -> 0f
        is Muscle -> if (inner.isEmpty()) 0f else total.loose[area] ?: 0f
        is MusclePart -> total.loose[area.muscle] ?: 0f
    }
    val most = maxOf(inner.maxOfOrNull(shown::setsFor) ?: 0f, loose)
    inner.forEach { piece -> ShareRow(piece.label, shown.setsFor(piece), most) { onLook(BodyLevel.of(piece), piece) } }
    if (loose > 0f && area is Muscle) ShareRow(stringResource(R.string.muscles_loose), loose, most)
    if (loose > 0f && area is MusclePart) Text(
        stringResource(R.string.muscles_loose_note, setsText(loose), area.muscle.label), Modifier.padding(horizontal = LionSpace.x4),
        style = LionType.secondary, color = LionTheme.colors.TextSecondary
    )
    // Una zona junta demasiados ejercicios: se ven al entrar en cada músculo
    if (area is BodyZone) return
    val exercises = remember(shown, area) { shown.exercisesFor(area) }
    if (exercises.isNotEmpty() && inner.isNotEmpty()) Hairline(Modifier.padding(vertical = LionSpace.x4))
    exercises.forEach { exercise ->
        ExerciseRow(
            exercise, exercise.counted, stringResource(R.string.muscles_helps, setsText(exercise.sets.toFloat())).takeIf { exercise.counted < exercise.sets }, onOpenExercise
        )
    }
}

/** De qué forma parte. */
private val BodyArea.inside: BodyArea?
    get() = when (this) {
        is BodyZone -> null
        is Muscle -> zone.takeIf { it.label != label }
        is MusclePart -> muscle.takeIf { it.label != label }
    }

/** «6,5 series, meta de 10 a 20». La meta es de la semana entera: con un solo día no viene a cuento. */
@Composable
private fun areaText(area: BodyArea?, shown: List<TrainedSets>, goals: Map<Muscle, SetGoal>): String {
    if (area == null) {
        val exercises = shown.map { it.exerciseId }.toSet().size
        return stringResource(R.string.muscles_sets_in, setsText(shown.sumOf { it.sets }.toFloat()), pluralStringResource(R.plurals.detail_exercises, exercises, exercises))
    }
    val sets = setsText(shown.setsFor(area))
    val goal = goals[area]?.takeIf { it.isFollowed } ?: return sets
    return stringResource(R.string.muscles_sets_goal, sets, goalText(goal))
}

/** Un trozo del cuerpo y sus series, comparadas con las del que más. */
@Composable
private fun ShareRow(name: String, sets: Float, most: Float, onClick: (() -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth().then(if (onClick != null) Modifier.pressable(onClick, scaleDown = LionTheme.tokens.motion.pressWide) else Modifier)
            .heightIn(min = LionSpace.touch).padding(horizontal = LionSpace.x4).semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
            Text(name, style = LionType.body, color = if (sets > 0f) LionTheme.colors.TextPrimary else LionTheme.colors.TextSecondary)
            LionProgressBar(if (most > 0f) sets / most else 0f, color = LionTheme.colors.Chart)
        }
        Text(setsText(sets), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
    }
}

/** «1 serie», «6,5 series». */
@Composable
internal fun setsText(sets: Float): String = pluralStringResource(R.plurals.muscles_sets, if (sets == 1f) 1 else 2, sets.toDouble().localText(1))

/** «de 10 a 20». */
@Composable
internal fun goalText(goal: SetGoal): String = when (goal.from) {
    goal.to -> goal.to.toString()
    0 -> stringResource(R.string.muscles_goal_up_to, goal.to)
    else -> stringResource(R.string.muscles_goal_range, goal.from, goal.to)
}
