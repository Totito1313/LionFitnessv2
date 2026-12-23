package com.schwarckstudio.lionfitness.ui.screens.muscles

import androidx.annotation.StringRes
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.BodyArea
import com.schwarckstudio.lionfitness.data.model.BodyZone
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.data.model.MusclePart
import com.schwarckstudio.lionfitness.data.model.parts
import com.schwarckstudio.lionfitness.data.model.zone
import com.schwarckstudio.lionfitness.domain.logic.BodyLevel
import com.schwarckstudio.lionfitness.domain.logic.Rank
import com.schwarckstudio.lionfitness.domain.logic.RankBoard
import com.schwarckstudio.lionfitness.domain.logic.RestState
import com.schwarckstudio.lionfitness.domain.logic.SetGoal
import com.schwarckstudio.lionfitness.domain.logic.TrainedSets
import com.schwarckstudio.lionfitness.domain.logic.daysSince
import com.schwarckstudio.lionfitness.domain.logic.exercisesFor
import com.schwarckstudio.lionfitness.domain.logic.pieces
import com.schwarckstudio.lionfitness.domain.logic.setsFor
import com.schwarckstudio.lionfitness.domain.logic.shades
import com.schwarckstudio.lionfitness.domain.logic.total
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyAtlas
import com.schwarckstudio.lionfitness.ui.components.exercises.HEAT_STEPS
import com.schwarckstudio.lionfitness.ui.components.exercises.heatOf
import com.schwarckstudio.lionfitness.ui.components.kit.Hairline
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.components.kit.rememberLionHaptics
import com.schwarckstudio.lionfitness.ui.components.kit.swipeTabs
import com.schwarckstudio.lionfitness.ui.components.muscles.ShareRow
import com.schwarckstudio.lionfitness.ui.components.muscles.color
import com.schwarckstudio.lionfitness.ui.components.muscles.goalText
import com.schwarckstudio.lionfitness.ui.components.muscles.setsText
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import java.time.LocalDate

/** Lo que el dibujo puede contar de cada músculo. */
enum class BodyView(@param:StringRes val label: Int) {
    Week(R.string.body_view_week), Rank(R.string.body_view_rank), Rest(R.string.body_view_rest)
}

/** Un tono del dibujo y lo que quiere decir. */
private class Tone(val label: String, val color: Color)

/** Cómo se pinta el cuerpo: cuánto y de qué color cada parte, y qué lee TalkBack. */
private class Painting(val heat: Map<MusclePart, Float>, val tint: Map<MusclePart, Color>, val description: String, val tones: List<Tone>)

/** Lo que se tiñe un músculo que lleva unos días parado: ni recién hecho ni olvidado. */
private const val SomeHeat = 0.45f

private val LegendStep = 12.dp

/**
 * El dibujo. En la semana, las series de [shown] comparadas con las de [against], con la ficha de lo que se toque debajo; en
 * el rango y en el descanso, tocar un músculo abre la suya con [onMuscle].
 */
@Composable
internal fun MapCard(
    view: BodyView, state: MusclesUiState, shown: List<TrainedSets>, against: List<TrainedSets>, goals: Map<Muscle, SetGoal>, period: String,
    onMuscle: (Muscle) -> Unit, onOpenExercise: (String) -> Unit
) {
    var level by rememberSaveable { mutableStateOf(BodyLevel.Muscles) }
    var chosenName by rememberSaveable { mutableStateOf<String?>(null) }
    val chosen = level.areas.find { it.name == chosenName }.takeIf { view == BodyView.Week }
    val haptics = rememberLionHaptics()
    fun look(at: BodyLevel, area: BodyArea?) {
        level = at
        chosenName = area?.name
    }
    val painting = when (view) {
        BodyView.Week -> weekPainting(shown, against, level)
        BodyView.Rank -> rankPainting(state.board)
        BodyView.Rest -> restPainting(state.trained)
    }
    fun lookAt(index: Int) {
        val next = BodyLevel.entries[index]
        // Al alejarse se sigue mirando lo mismo; al acercarse hay que elegir cuál de sus trozos
        look(next, chosen?.pieces?.takeIf { next < level || it.size == 1 }?.first()?.let(next::of))
    }
    LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
        if (view == BodyView.Week) LionTabs(
            listOf(R.string.muscles_level_zones, R.string.muscles_level_muscles, R.string.muscles_level_parts).map { stringResource(it) }, level.ordinal, ::lookAt
        )
        Box(Modifier.fillMaxWidth().swipeTabs(BodyLevel.entries.size, level.ordinal, enabled = view == BodyView.Week, onSelect = ::lookAt)) {
            BodyAtlas(
                painting.heat, remember(chosen) { chosen?.pieces.orEmpty().toSet() },
                onTap = { part ->
                    if (part != null || view == BodyView.Week) haptics.tick()
                    if (view != BodyView.Week) part?.let { onMuscle(it.muscle) } else {
                        val area = part?.let(level::of)
                        val closer = BodyLevel.entries.getOrNull(level.ordinal + 1)
                        // Tocar otra vez lo mismo baja al detalle, si lo tiene
                        if (area == null || area != chosen) look(level, area)
                        else if (closer != null && area.pieces.size > 1) look(closer, closer.of(part))
                        else look(level, null)
                    }
                },
                description = painting.description, modifier = Modifier.align(Alignment.Center), tint = painting.tint
            )
            if (chosen != null) LionIconButton(
                UiIcons.Close, stringResource(R.string.muscles_whole_body), { chosenName = null }, Modifier.align(Alignment.TopEnd),
                size = LionSize.Large, background = LionTheme.colors.Cell
            )
        }
        if (view == BodyView.Week) {
            HeatLegend(period)
            Hairline()
            AreaSheet(level, chosen, shown, goals, state.sets.isEmpty(), ::look, onMuscle, onOpenExercise)
        } else {
            ToneLegend(painting.tones)
            Text(
                stringResource(R.string.body_tap_muscle), Modifier.fillMaxWidth(), style = LionType.secondary, color = LionTheme.colors.TextSecondary, textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun weekPainting(shown: List<TrainedSets>, against: List<TrainedSets>, level: BodyLevel): Painting {
    val heat = remember(shown, against, level) {
        val most = against.shades(level).values.max()
        shown.shades(level).mapValues { if (most > 0f) heatOf(it.value / most) else 0f }
    }
    val worked = remember(shown) { shown.total().muscles.keys.toList() }.joinToString(", ") { it.label }.ifEmpty { stringResource(R.string.muscles_none) }
    return Painting(heat, emptyMap(), stringResource(R.string.body_map_description, worked), emptyList())
}

/** Cada músculo, del color de su rango; en gris los que aún no tienen. */
@Composable
private fun rankPainting(board: RankBoard?): Painting {
    val colors = Rank.entries.map { it.color }
    val ranks = remember(board) { board?.muscles.orEmpty().flatMap { ranked -> ranked.muscle.parts.map { it to ranked.score.rank } }.toMap() }
    val read = board?.muscles.orEmpty().joinToString(", ") { "${it.muscle.label} ${it.score.rank.label}" }.ifEmpty { stringResource(R.string.rank_waiting) }
    return Painting(
        ranks.mapValues { 1f }, ranks.mapValues { colors[it.value.ordinal] }, stringResource(R.string.body_map_rank, read), Rank.entries.map { Tone(it.label, colors[it.ordinal]) }
    )
}

/** Lo que cada músculo lleva sin entrenar: el color de la semana si es de hace poco, y el de aviso si ya va para largo. */
@Composable
private fun restPainting(trained: Map<Muscle, LocalDate>): Painting {
    val today = LocalDate.now()
    val worked = LionTheme.colors.Chart
    val idle = LionTheme.colors.WarningText
    val days = Muscle.entries.associateWith { trained.daysSince(it, today) }
    fun <T> byPart(of: (RestState) -> T): Map<MusclePart, T> = MusclePart.entries.associateWith { of(RestState.of(days[it.muscle])) }
    val read = days.entries.filter { it.value != null }.sortedByDescending { it.value }.map { (muscle, since) -> "${muscle.label}, ${daysAgo(since)}" }
    return Painting(
        heat = byPart {
            when (it) {
                RestState.Recent, RestState.Idle -> 1f
                RestState.Some -> SomeHeat
                RestState.Never -> 0f
            }
        },
        tint = byPart { if (it == RestState.Idle) idle else worked },
        description = stringResource(R.string.body_map_rest, read.joinToString("; ").ifEmpty { stringResource(R.string.rest_never) }),
        tones = listOf(
            Tone(stringResource(R.string.rest_recent, RestState.SOME_FROM - 1), worked),
            Tone(stringResource(R.string.rest_some, RestState.SOME_FROM, RestState.IDLE_FROM - 1), worked.copy(alpha = SomeHeat)),
            Tone(stringResource(R.string.rest_idle, RestState.IDLE_FROM), idle),
            Tone(stringResource(R.string.rest_never), Color.Transparent)
        )
    )
}

@Composable
private fun daysAgo(days: Int?): String = when (days) {
    null -> stringResource(R.string.rest_never)
    0 -> stringResource(R.string.home_today)
    else -> pluralStringResource(R.plurals.rest_days_ago, days, days)
}

/** Qué quiere decir cada tono y qué días se están viendo. */
@Composable
private fun HeatLegend(period: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
        Text(stringResource(R.string.kit_less), style = LionType.caption, color = LionTheme.colors.TextSecondary)
        (0..HEAT_STEPS).forEach { step -> ToneDot(LionTheme.colors.Chart.copy(alpha = step / HEAT_STEPS.toFloat())) }
        Text(stringResource(R.string.kit_more), style = LionType.caption, color = LionTheme.colors.TextSecondary)
        Text(
            period, Modifier.weight(1f), style = LionType.caption, color = LionTheme.colors.TextPrimary, textAlign = TextAlign.End, maxLines = 1, overflow = TextOverflow.Ellipsis
        )
    }
}

private const val TonesInRow = 5

/** Los tonos que no van de menos a más: cada uno con su nombre. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ToneLegend(tones: List<Tone>) {
    FlowRow(
        Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(LionSpace.x14, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(LionSpace.x6),
        // Los que no caben en una fila se parten por la mitad, para que ninguno quede suelto
        maxItemsInEachRow = if (tones.size > TonesInRow) (tones.size + 1) / 2 else TonesInRow
    ) {
        tones.forEach { tone ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
                ToneDot(tone.color)
                Text(tone.label, style = LionType.caption, color = LionTheme.colors.TextSecondary)
            }
        }
    }
}

@Composable
private fun ToneDot(color: Color) = Box(Modifier.size(LegendStep).clip(LionShapes.Pill).background(LionTheme.colors.Track).background(color))

/** Lo que se sabe de [area]: sus series, las de cada trozo suyo y con qué ejercicios se hicieron. Las flechas recorren el nivel sin tocar el dibujo. */
@Composable
private fun AreaSheet(
    level: BodyLevel, area: BodyArea?, shown: List<TrainedSets>, goals: Map<Muscle, SetGoal>, isEmpty: Boolean,
    onLook: (BodyLevel, BodyArea?) -> Unit, onMuscle: (Muscle) -> Unit, onOpenExercise: (String) -> Unit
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
        ) else {
            AreaDetail(area, shown, onLook, onOpenExercise)
            val muscle = area as? Muscle ?: (area as? MusclePart)?.muscle
            if (muscle != null) LionButton(
                stringResource(R.string.muscles_open_sheet), { onMuscle(muscle) }, Modifier.align(Alignment.CenterHorizontally).padding(top = LionSpace.x8),
                style = LionButtonStyle.Secondary, size = LionButtonSize.Small, icon = UiIcons.Trophy
            )
        }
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
