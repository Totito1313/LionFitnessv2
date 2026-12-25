package com.schwarckstudio.lionfitness.ui.components.muscles

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.entity.BodyMeasurementEntity
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.domain.logic.GoalProgress
import com.schwarckstudio.lionfitness.domain.logic.MuscleLift
import com.schwarckstudio.lionfitness.domain.logic.MuscleProfile
import com.schwarckstudio.lionfitness.domain.logic.measuredBy
import com.schwarckstudio.lionfitness.domain.logic.reference
import com.schwarckstudio.lionfitness.domain.model.mark
import com.schwarckstudio.lionfitness.ui.components.exercises.MuscleCloseUp
import com.schwarckstudio.lionfitness.ui.components.kit.Hairline
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCell
import com.schwarckstudio.lionfitness.ui.components.kit.LionRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.SectionTitle
import com.schwarckstudio.lionfitness.ui.components.kit.fadingVerticalScroll
import com.schwarckstudio.lionfitness.ui.components.kit.figureWithUnit
import com.schwarckstudio.lionfitness.ui.components.workouts.displayName
import com.schwarckstudio.lionfitness.ui.screens.body.label
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.shown
import com.schwarckstudio.lionfitness.util.shownUnit
import com.schwarckstudio.lionfitness.util.signedText
import com.schwarckstudio.lionfitness.util.text
import com.schwarckstudio.lionfitness.util.weighed
import java.time.LocalDate

/** Cuántos ejercicios se listan, y cuántos se nombran al decir cómo tener rango. */
private const val LiftsShown = 5
private const val WaysShown = 2

/**
 * La ficha de un músculo: su rango, cómo va esta semana, lo que mide y sus mejores ejercicios. Es la misma en Cuerpo y en
 * Composición. Con [onScale] se puede ir a ver de dónde sale el rango.
 */
@Composable
fun MuscleSheet(
    muscle: Muscle, onDismiss: () -> Unit, onOpenExercise: (String) -> Unit, onPhotos: () -> Unit, onScale: (() -> Unit)? = null, viewModel: MuscleSheetViewModel = hiltViewModel()
) {
    LaunchedEffect(muscle) { viewModel.show(muscle) }
    val found by viewModel.uiState.collectAsStateWithLifecycle()
    // Sube ya con todo dentro: así no cambia de alto al abrirse
    val state = found?.takeIf { it.profile.muscle == muscle } ?: return
    LionSheet(onDismiss, title = muscle.label, scrolls = false) {
        Column(Modifier.weight(1f, fill = false).fadingVerticalScroll(), verticalArrangement = Arrangement.spacedBy(LionSpace.x16)) {
            RankHead(state, onScale)
            Facts(state.profile)
            BeforeAndNow(state, { viewModel.look(muscle, it) }, onPhotos)
            if (state.profile.lifts.isNotEmpty()) Lifts(state.profile.lifts, onOpenExercise)
            val parts = state.profile.parts
            if (parts.isNotEmpty()) Column {
                SectionTitle(stringResource(R.string.muscle_parts))
                parts.sortedByDescending { it.second }.forEach { (part, sets) -> ShareRow(part.label, sets, parts.maxOf { it.second }) }
            }
        }
    }
}

/** El músculo de cerca y, al lado, su rango o cómo tenerlo. */
@Composable
private fun RankHead(state: MuscleSheetState, onScale: (() -> Unit)?) {
    val rank = state.profile.rank
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
        Box(Modifier.size(LionSize.Tile * 2).clip(LionShapes.Cell).background(LionTheme.colors.Cell)) {
            MuscleCloseUp(setOf(state.profile.muscle), Modifier.fillMaxSize())
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            Row(
                Modifier.semantics(mergeDescendants = true) {}, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)
            ) {
                if (rank != null) RankMedal(rank.score.rank, size = LionSize.Large, description = null)
                Column {
                    Text(rank?.score?.rank?.label ?: stringResource(R.string.rank_waiting), style = LionType.section, color = LionTheme.colors.TextPrimary)
                    Text(if (rank != null) nextRankText(rank.lift) else withoutRankText(state), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
                }
            }
            if (onScale != null && state.rankedBy.isNotEmpty()) LionButton(
                stringResource(R.string.rank_how), onScale, style = LionButtonStyle.Secondary, size = LionButtonSize.Small
            )
        }
    }
}

@Composable
private fun withoutRankText(state: MuscleSheetState): String = when {
    state.rankedBy.isEmpty() -> stringResource(R.string.muscle_rank_none)
    !state.knowsWeight -> stringResource(R.string.muscle_rank_weight)
    else -> stringResource(R.string.muscle_rank_with, state.rankedBy.take(WaysShown).joinToString(" ${stringResource(R.string.muscle_or)} "))
}

/** Las series de la semana, el último día y, si una cinta dice algo de él, lo que mide. */
@Composable
private fun Facts(profile: MuscleProfile) {
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        val fact = Modifier.weight(1f).fillMaxHeight()
        Fact(
            stringResource(R.string.muscle_this_week), profile.week.sets.toDouble().localText(1),
            pluralStringResource(R.plurals.muscles_sets_unit, if (profile.week.sets == 1f) 1 else 2), profile.week.goalNote(), fact
        )
        Fact(stringResource(R.string.muscle_last_day), profile.lastDay?.let { dayName(it) }, null, profile.lastWorkout ?: stringResource(R.string.muscle_never), fact)
        profile.muscle.measuredBy?.let { metric ->
            Fact(metric.label(), profile.measures.lastOrNull()?.value?.let { metric.shown(it).localText(1) }, metric.shownUnit, profile.measures.changeNote(metric), fact)
        }
    }
}

@Composable
private fun dayName(day: LocalDate): String = if (day == LocalDate.now()) stringResource(R.string.home_today) else day.text("dMMM", appLocale)

@Composable
private fun GoalProgress.goalNote(): String = when {
    !goal.isFollowed -> stringResource(R.string.muscles_without_goal)
    goal.from in 1 until goal.to -> stringResource(R.string.muscle_goal_range, goal.from, goal.to)
    else -> stringResource(R.string.muscle_goal, goalText(goal))
}

/** «+0,5 cm» en el último mes o, si no hay con qué comparar, cuándo se midió. */
@Composable
private fun List<BodyMeasurementEntity>.changeNote(metric: BodyMetric): String {
    val last = lastOrNull() ?: return stringResource(R.string.muscle_unmeasured)
    val before = reference() ?: return dayName(LocalDate.ofEpochDay(last.day))
    return "${metric.shown(last.value - before.value).signedText()} ${metric.shownUnit}"
}

@Composable
private fun Fact(label: String, value: String?, unit: String?, note: String, modifier: Modifier) {
    LionCell(modifier.semantics(mergeDescendants = true) {}, contentPadding = PaddingValues(horizontal = LionSpace.x12, vertical = LionSpace.x10)) {
        Text(label, style = LionType.caption, color = LionTheme.colors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(
            figureWithUnit(value ?: "—", unit.takeIf { value != null }, unitSize = LionType.caption.fontSize), style = LionType.stat, maxLines = 1, overflow = TextOverflow.Ellipsis,
            color = if (value != null) LionTheme.colors.TextPrimary else LionTheme.colors.TextTertiary
        )
        Text(note, style = LionType.caption, color = LionTheme.colors.TextSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun Lifts(lifts: List<MuscleLift>, onOpenExercise: (String) -> Unit) {
    Column {
        SectionTitle(stringResource(R.string.muscle_best))
        lifts.take(LiftsShown).forEachIndexed { index, lift ->
            if (index > 0) Hairline()
            val mark = lift.set.mark.text()
            LionRow(
                lift.exercise.displayName(), Modifier.padding(horizontal = LionSpace.x4),
                subtitle = if (lift.givesRank) stringResource(R.string.muscle_gives_rank, mark) else mark,
                value = lift.max.weighed(0),
                onClick = if (lift.exercise.name != null) ({ onOpenExercise(lift.exercise.exerciseId) }) else null
            )
        }
        Text(
            stringResource(R.string.muscle_best_note), Modifier.padding(horizontal = LionSpace.x4, vertical = LionSpace.x6), style = LionType.caption,
            color = LionTheme.colors.TextSecondary
        )
    }
}
