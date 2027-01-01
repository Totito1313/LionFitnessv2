package com.schwarckstudio.lionfitness.ui.components.blocks

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.domain.logic.BlockLook
import com.schwarckstudio.lionfitness.domain.logic.BlockSize
import com.schwarckstudio.lionfitness.domain.logic.BodyWork
import com.schwarckstudio.lionfitness.domain.logic.kindOf
import com.schwarckstudio.lionfitness.domain.logic.shortName
import com.schwarckstudio.lionfitness.domain.model.ExerciseReport
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyPill
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyPoster
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseMark
import com.schwarckstudio.lionfitness.ui.components.exercises.color
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.poster
import com.schwarckstudio.lionfitness.ui.components.workouts.displayName
import com.schwarckstudio.lionfitness.ui.screens.body.label
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LionVeil
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.localText
import kotlin.math.ceil

/**
 * Un músculo que se queda corto: lo que se le hace por semana, [sets], contra donde empieza su meta, [goal]. Con [goal] en cero, no se ha
 * tocado en un mes. [onMake] pide una rutina que lo trabaje; sin él, no hay botón.
 */
@Composable
internal fun MuscleAdviceWidget(size: BlockSize, look: BlockLook?, muscle: Muscle, sets: Double, goal: Double, moves: List<Move>, onMake: (() -> Unit)?, onClick: () -> Unit) = Widget(size, onClick) {
    val work = remember(muscle) { BodyWork.ofMuscles(mapOf(muscle to 1f)) }
    val kind = kindOf(muscle)
    val left = ceil(goal - sets).toInt()
    val isWide = size != BlockSize.Small
    when {
        !isWide && look == BlockLook.Moves && moves.isNotEmpty() -> {
            Column(Modifier.fillMaxSize().padding(Inside)) {
                Name(stringResource(R.string.widget_advice_with, muscle.label.lowercase()))
                Note(if (left > 0) "$left ${pluralStringResource(R.plurals.widget_advice_sets, left)}" else stringResource(R.string.widget_advice_month), lines = 2)
                Spacer(Modifier.weight(1f))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
                    moves.take(if (onMake != null) 2 else 3).forEach { ExerciseMark(it.name, it.work, kind.color, size = LionSize.Medium) }
                    if (onMake != null) { Spacer(Modifier.weight(1f)); LionIconButton(UiIcons.Plus, stringResource(R.string.tip_make_routine), onMake, size = LionSize.Medium, background = LionTheme.colors.Primary, tint = LionTheme.colors.OnPrimary) }
                }
            }
        }
        !isWide && look == BlockLook.Muscle -> {
            BodyPill(work, kind.color, Modifier.align(Alignment.CenterEnd).padding(LionSpace.x12).width(PillWide).fillMaxHeight(), kind = kind)
            Column(Modifier.fillMaxHeight().padding(Inside).fillMaxWidth(0.56f)) {
                Name(stringResource(R.string.widget_advice))
                Headline(stringResource(R.string.widget_advice_more, muscle.label.lowercase()), style = LionType.title, lines = 2)
                Spacer(Modifier.weight(1f))
                if (left > 0) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
                        Text(left.toString(), style = LionType.figure, color = LionTheme.colors.TextPrimary, maxLines = 1)
                        Text(pluralStringResource(R.plurals.widget_advice_sets, left), style = LionType.caption.copy(fontWeight = FontWeight.Bold), color = LionTheme.colors.TextPrimary, maxLines = 2)
                    }
                } else Note(stringResource(R.string.widget_advice_month), lines = 2)
            }
        }
        else -> Box(Modifier.fillMaxSize().poster(kind.color, LionShapes.Card)) {
            val ink = LionTheme.colors.OnDark
            BodyPoster(work, if (isWide) 520.dp else 340.dp, kind = kind, centerX = if (isWide) 0.78f else 0.76f, focusY = 0.5f)
            Column(Modifier.fillMaxHeight().padding(horizontal = LionSpace.x16, vertical = if (isWide) LionSpace.x10 else LionSpace.x14).fillMaxWidth(if (isWide) 0.56f else 0.62f)) {
                Text(stringResource(if (left <= 0) R.string.widget_advice_idle else if (isWide) R.string.widget_advice_goal else R.string.widget_advice_short), style = LionType.secondary.copy(fontWeight = FontWeight.Bold), color = ink, maxLines = 1)
                Headline(muscle.label, color = ink, style = if (isWide) LionType.tile else LionType.section)
                if (isWide && onMake == null || !isWide) Spacer(Modifier.weight(1f))
                if (left > 0) Dashes(sets, goal, Modifier.padding(top = LionSpace.x4).width(DashesWide))
                if (left <= 0 || !isWide || onMake == null) Text(if (left > 0) stringResource(R.string.widget_advice_sets_of, sets.localText(1), goal.localText(0)) else stringResource(R.string.widget_advice_month), Modifier.padding(top = LionSpace.x4), ink, style = LionType.caption.copy(fontWeight = FontWeight.Bold), maxLines = 1)
                if (isWide && onMake != null) { Spacer(Modifier.weight(1f)); LionButton(stringResource(R.string.tip_make_routine), onMake, size = LionButtonSize.Small, icon = UiIcons.Bolt, tone = ink) }
            }
        }
    }
}

/** Un ejercicio del que hay algo que decir: [told] en pocas palabras y [more], qué hacer. */
@Composable
internal fun ExerciseAdviceWidget(size: BlockSize, exercise: ExerciseReport, told: String, more: String, onClick: () -> Unit) = Widget(size, onClick) {
    val name = exercise.displayName().replaceFirstChar { it.uppercase() }
    val color = kindOf(listOf(exercise.work to 1)).color
    if (size == BlockSize.Small) {
        ExerciseMark(name, exercise.work, color, Modifier.align(Alignment.BottomEnd).padding(LionSpace.x12), LionSize.Tile)
        Column(Modifier.fillMaxSize().padding(Inside)) {
            Name(stringResource(R.string.widget_advice))
            Strong(shortName(name))
            Spacer(Modifier.weight(1f))
            Note(told, Modifier.fillMaxWidth(0.52f), LionTheme.colors.WarningText, lines = 2)
        }
    } else Row(Modifier.fillMaxSize().padding(Inside), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
        ExerciseMark(name, exercise.work, color, size = LionSize.Tile)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(LionSpace.x2)) {
            Text(name, style = LionType.title, color = LionTheme.colors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Note(told, color = LionTheme.colors.WarningText)
            Text(more, style = LionType.secondary, color = LionTheme.colors.TextSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

private val PillWide = 52.dp
private val DashesWide = 96.dp

/** Las series de la meta en tramos, y llenos los que ya se hacen. */
@Composable
private fun Dashes(done: Double, goal: Double, modifier: Modifier) = Row(modifier.clearAndSetSemantics { }, horizontalArrangement = Arrangement.spacedBy(LionSpace.x2)) {
    val ink: Color = LionTheme.colors.OnDark
    repeat(ceil(goal).toInt().coerceIn(1, MostDashes)) { index ->
        Box(Modifier.weight(1f).height(LionSpace.x8).clip(LionShapes.Pill).background(ink.copy(alpha = LionVeil.Medium))) {
            Box(Modifier.fillMaxWidth((done - index).toFloat().coerceIn(0f, 1f)).fillMaxHeight().background(ink))
        }
    }
}

private const val MostDashes = 12
