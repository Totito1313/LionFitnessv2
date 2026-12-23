package com.schwarckstudio.lionfitness.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.GoalProgress
import com.schwarckstudio.lionfitness.domain.logic.GoalState
import com.schwarckstudio.lionfitness.domain.logic.HeavyThing
import com.schwarckstudio.lionfitness.ui.components.blocks.FigureTile
import com.schwarckstudio.lionfitness.ui.components.exercises.MuscleCloseUp
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionGoalBar
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.fadingEdges
import com.schwarckstudio.lionfitness.ui.components.kit.figureWithUnit
import com.schwarckstudio.lionfitness.ui.components.muscles.goalText
import com.schwarckstudio.lionfitness.ui.components.workouts.countText
import com.schwarckstudio.lionfitness.ui.components.workouts.icon
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.localText

/** Las series de la semana, músculo a músculo, frente a la zona en la que se quieren tener. */
@Composable
internal fun SetsRow(sets: List<GoalProgress>, modifier: Modifier = Modifier, onOpen: () -> Unit) {
    val reached = sets.count { it.state != GoalState.Short }
    Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
        Text(stringResource(R.string.home_sets_reached, reached, sets.size), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
        val row = rememberLazyListState()
        LazyRow(modifier.fadingEdges(row, vertical = false), row, contentPadding = PaddingValues(horizontal = LionSpace.x16), horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
            items(sets, key = { it.muscle }) { MuscleSets(it, onOpen) }
        }
    }
}

@Composable
private fun MuscleSets(progress: GoalProgress, onOpen: () -> Unit) {
    val colors = LionTheme.colors
    LionCard(Modifier.width(LionSize.Tile * 2.4f), contentPadding = PaddingValues(LionSpace.x12), verticalArrangement = Arrangement.spacedBy(LionSpace.x8), onClick = onOpen) {
        Box(Modifier.fillMaxWidth().height(LionSize.Tile * 1.4f).clip(LionShapes.Cell).background(colors.Cell)) { MuscleCloseUp(setOf(progress.muscle), Modifier.fillMaxSize()) }
        Column(Modifier.semantics(mergeDescendants = true) {}, verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
            Text(progress.muscle.label, style = LionType.secondary, color = colors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                figureWithUnit(progress.sets.toDouble().localText(1), goalText(progress.goal)), style = LionType.stat, maxLines = 1,
                color = when (progress.state) { GoalState.Short -> colors.TextPrimary; GoalState.Within -> colors.PositiveText; GoalState.Over -> colors.WarningText }
            )
        }
        LionGoalBar(progress.sets, progress.goal.from.toFloat(), progress.goal.to.toFloat())
    }
}

/** Los kilos del mes, y algo que pesa lo mismo. */
@Composable
internal fun HeavyTile(kilos: Double, onClick: () -> Unit) {
    val heavy = HeavyThing.of(kilos)
    FigureTile(
        stringResource(R.string.block_heavy), heavy?.first?.icon ?: UiIcons.Weight, kilos.localText(0), "kg", heavy?.let { (thing, count) -> thing.countText(count) } ?: stringResource(R.string.heavy_month),
        noteLines = 1, onClick = onClick
    ) {
        if (heavy != null) Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
            repeat(heavy.second.coerceAtMost(ThingsDrawn)) { Icon(heavy.first.icon, null, Modifier.size(LionIcon.Medium), LionTheme.colors.InfoText) }
        }
    }
}

/** Con más, dejan de contarse de un vistazo. */
private const val ThingsDrawn = 5
