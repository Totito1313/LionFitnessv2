package com.schwarckstudio.lionfitness.ui.components.routines.detail

import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.data.model.parts
import com.schwarckstudio.lionfitness.domain.logic.GoalProgress
import com.schwarckstudio.lionfitness.domain.logic.GoalState
import com.schwarckstudio.lionfitness.domain.logic.PlanReview
import com.schwarckstudio.lionfitness.domain.model.Aim
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyAtlas
import com.schwarckstudio.lionfitness.ui.components.exercises.RoutineMedal
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.weekDayName

/** Desde qué parte de la meta falta solo un poco. */
private const val Almost = 0.6f

/** El ancho que piden el cuerpo y, a su lado, lo que se dice de él. */
private val RoomBeside = 300.dp

/** De qué color va un músculo según lo cerca que queda de su meta: llega, casi o le falta. */
@Composable
internal fun GoalProgress.color(): Color = with(LionTheme.colors) {
    when (state) {
        GoalState.Within -> PositiveText
        GoalState.Over -> InfoText
        GoalState.Short -> if (sets / goal.from.coerceAtLeast(1) >= Almost) WarningText else NegativeText
    }
}

/** El cuerpo con cada músculo del color de lo que le falta. Tocar uno cuenta qué días se trabaja, con qué rutina y con qué ejercicios. */
@Composable
fun ReviewMap(review: PlanReview, days: List<RoutineLook?>, modifier: Modifier = Modifier) {
    var chosen by rememberSaveable { mutableStateOf<Muscle?>(null) }
    val byMuscle = remember(review) { review.muscles.associateBy { it.muscle } }
    val colors = LionTheme.colors
    val tint = review.muscles.flatMap { progress -> progress.color().let { color -> progress.muscle.parts.map { it to color } } }.toMap()
    val total = review.muscles.size
    val enough = total - review.short
    val title = stringResource(if (review.short == 0) R.string.review_good else if (enough >= review.short) R.string.review_almost else R.string.review_short)
    val progress = byMuscle[chosen]
    val atlas: @Composable (Modifier) -> Unit = {
        BodyAtlas(tint.mapValues { 1f }, chosen?.parts?.toSet().orEmpty(), { part -> chosen = part?.muscle?.takeIf { it != chosen && it in byMuscle } }, "$title. ${stringResource(R.string.review_map)}", it, tint)
    }
    val words: @Composable (Modifier) -> Unit = { size ->
        AnimatedContent(progress, size, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "reviewMap") { one ->
            Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
                Text(one?.muscle?.label ?: title, style = LionType.tile, color = colors.TextPrimary)
                if (one != null) Text(stringResource(R.string.review_sets_of, one.sets.toDouble().localText(1), one.goal.from), style = LionType.number, color = one.color())
                else {
                    Text(if (review.short == 0) stringResource(R.string.review_good_note) else stringResource(R.string.review_note, enough, review.short), style = LionType.secondary, color = colors.TextSecondary)
                    Text(stringResource(R.string.review_map), style = LionType.secondary, color = colors.TextSecondary)
                }
            }
        }
    }
    LionCard(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
        BoxWithConstraints {
            // Al lado mientras lo escrito quepa; con la letra grande, debajo
            if (maxWidth > RoomBeside * LocalDensity.current.fontScale) Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(LionSpace.x14), Alignment.CenterVertically) { atlas(Modifier.weight(1.2f)); words(Modifier.weight(1f)) }
            else Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) { atlas(Modifier.align(Alignment.CenterHorizontally)); words(Modifier) }
        }
        Legend(review)
        AnimatedVisibility(progress != null) { if (progress != null) MuscleDays(progress, days) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Legend(review: PlanReview) {
    val names = review.muscles.map { it.state to it.color() }.distinct()
    val shown = listOf(R.string.review_reaches to LionTheme.colors.PositiveText, R.string.review_nearly to LionTheme.colors.WarningText, R.string.review_lacks to LionTheme.colors.NegativeText, R.string.review_beyond to LionTheme.colors.InfoText)
        .filter { (_, color) -> names.any { it.second == color } }
    FlowRow(Modifier.fillMaxWidth(), Arrangement.spacedBy(LionSpace.x14, Alignment.CenterHorizontally), Arrangement.spacedBy(LionSpace.x4)) {
        shown.forEach { (name, color) ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
                Box(Modifier.size(LionSpace.x10).clip(CircleShape).background(color))
                Text(stringResource(name), style = LionType.control.copy(fontWeight = FontWeight.SemiBold), color = LionTheme.colors.TextPrimary)
            }
        }
    }
}

@Composable
private fun MuscleDays(progress: GoalProgress, days: List<RoutineLook?>) {
    val colors = LionTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        val worked = days.mapIndexedNotNull { day, routine -> routine?.exercises?.filter { it.aimAt(progress.muscle) != Aim.None && it.workingSets.isNotEmpty() }?.takeIf { it.isNotEmpty() }?.let { Triple(day, routine, it) } }
        if (worked.isEmpty()) Text(stringResource(R.string.review_no_day), style = LionType.body, color = colors.TextSecondary)
        worked.forEach { (day, routine, lines) ->
            Row(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}, verticalAlignment = Alignment.CenterVertically) {
                RoutineMedal(routine, size = LionSize.Medium)
                Column(Modifier.weight(1f).padding(start = LionSpace.x12)) {
                    Text("${weekDayName(day)}, ${routine.name}", style = LionType.body.copy(fontWeight = FontWeight.SemiBold), color = colors.TextPrimary)
                    // Los que van de ese músculo, primero; los que solo ayudan cuentan menos y se dice
                    Text(
                        lines.sortedBy { it.aimAt(progress.muscle) }.map { line ->
                            val sets = pluralStringResource(R.plurals.train_sets_count, line.workingSets.size, line.workingSets.size)
                            if (line.aimAt(progress.muscle) == Aim.Main) "${line.name}, $sets" else stringResource(R.string.review_helps, line.name)
                        }.joinToString(" · "), style = LionType.secondary, color = colors.TextSecondary
                    )
                }
            }
        }
    }
}
