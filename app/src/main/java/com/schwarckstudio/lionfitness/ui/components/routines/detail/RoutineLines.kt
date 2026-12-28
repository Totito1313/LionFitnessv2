package com.schwarckstudio.lionfitness.ui.components.routines.detail

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.animateBounds
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.LookaheadScope
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.domain.model.Aim
import com.schwarckstudio.lionfitness.domain.model.PlannedLine
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseMark
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionTag
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.navigation.TravelKey
import com.schwarckstudio.lionfitness.ui.components.navigation.travelsPart
import com.schwarckstudio.lionfitness.ui.components.routines.ReadOnlySets
import com.schwarckstudio.lionfitness.ui.components.routines.planText
import com.schwarckstudio.lionfitness.ui.components.routines.toPlannedSet
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LionVeil
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale

/** Lo que se apagan los ejercicios que no son del músculo elegido. */
private const val Aside = 0.42f

/** El músculo que se tocó en el cuerpo: cuántos ejercicios lo trabajan y con cuántas series. Tocarlo vuelve a enseñarlos todos. */
@Composable
fun MuscleBar(routine: RoutineLook, muscle: Muscle, color: Color, onClear: () -> Unit, modifier: Modifier = Modifier) {
    val ink = LionTheme.colors.OnDark
    val lines = routine.exercises.filter { it.aimAt(muscle) != Aim.None }
    val sets = lines.filter { it.aimAt(muscle) == Aim.Main }.sumOf { it.workingSets.size }
    val text = if (lines.isEmpty()) stringResource(R.string.detail_aim_none)
    else listOfNotNull(stringResource(R.string.detail_aim_some, lines.size, routine.exercises.size), if (sets > 0) pluralStringResource(R.plurals.train_sets_count, sets, sets) else null).joinToString(", ")
    Row(
        modifier.fillMaxWidth().pressable(onClear, onClickLabel = stringResource(R.string.detail_aim_clear)).clip(LionShapes.Pill).background(color).heightIn(min = LionSpace.touch)
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }.padding(start = LionSpace.x18, end = LionSpace.x14, top = LionSpace.x6, bottom = LionSpace.x6),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(muscle.label, Modifier.semantics { heading() }, ink, style = LionType.title)
            Text(text, style = LionType.secondary.copy(fontWeight = FontWeight.SemiBold), color = ink)
        }
        Icon(UiIcons.Close, null, tint = ink, modifier = Modifier.size(LionIcon.Row))
    }
}

/**
 * Los ejercicios de una rutina, con los de una superserie juntos. Con [muscle], los suyos suben con un aro y los demás se apagan: se
 * ve cada uno yendo a su sitio.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun RoutineLines(routine: RoutineLook, color: Color, muscle: Muscle?, onOpen: (exerciseId: String) -> Unit) {
    if (routine.exercises.isEmpty()) {
        Text(stringResource(R.string.routine_no_exercises), style = LionType.body, color = LionTheme.colors.TextSecondary)
        return
    }
    val motion = LionTheme.tokens.motion
    val lines = routine.aimedAt(muscle)
    // Una superserie son los que van seguidos con el mismo grupo. Al ordenar por músculo ya no van seguidos: se desatan
    fun tied(from: Int, to: Int) = muscle == null && lines.getOrNull(to)?.supersetId?.let { it == lines.getOrNull(from)?.supersetId } == true
    LookaheadScope {
        Column {
            lines.forEachIndexed { index, line ->
                key(line.exerciseId) {
                    val above = tied(index - 1, index)
                    val below = tied(index, index + 1)
                    Line(
                        routine.id, line, color, muscle?.let(line::aimAt).takeIf { muscle != null && lines.any { other -> other.aimAt(muscle) != Aim.None } }, above, below, onOpen,
                        Modifier.animateBounds(this@LookaheadScope, boundsTransform = { _, _ -> spring(motion.slideDamping, motion.slideStiffness) })
                    )
                }
            }
        }
    }
}

/** [aim] es null si no se está mirando ningún músculo. [above] y [below]: va en superserie con el de arriba o con el de abajo. */
@Composable
private fun Line(routineId: String, line: PlannedLine, color: Color, aim: Aim?, above: Boolean, below: Boolean, onOpen: (exerciseId: String) -> Unit, modifier: Modifier) {
    val colors = LionTheme.colors
    val motion = LionTheme.tokens.motion
    var open by rememberSaveable(line.exerciseId) { mutableStateOf(false) }
    val isChosen = aim == Aim.Main || aim == Aim.Helper
    val shade by animateFloatAsState(if (aim == Aim.None) Aside else 1f, tween(motion.medium), label = "aside")
    val ring by animateColorAsState(if (isChosen) color else color.copy(alpha = 0f), tween(motion.medium), label = "ring")
    val back by animateColorAsState(if (isChosen) color.copy(alpha = LionVeil.Soft) else if (above || below) colors.Cell else color.copy(alpha = 0f), tween(motion.medium), label = "lineBack")
    val round = LionTheme.tokens.card.pillRadius.dp
    val shape = RoundedCornerShape(if (above) 0.dp else round, if (above) 0.dp else round, if (below) 0.dp else round, if (below) 0.dp else round)
    Column(
        modifier.fillMaxWidth().padding(bottom = if (below) 0.dp else LionSpace.x4).alpha(shade).clip(shape).background(back).border(2.dp, ring, shape)
            .padding(horizontal = if (isChosen || above || below) LionSpace.x10 else LionSpace.x2, vertical = if (isChosen) LionSpace.x4 else 0.dp)
    ) {
        if (below && !above) Row(Modifier.padding(start = LionSpace.x6, top = LionSpace.x14, bottom = LionSpace.x4), verticalAlignment = Alignment.CenterVertically) {
            Icon(UiIcons.Repeat, null, tint = colors.TextPrimary, modifier = Modifier.size(LionIcon.Small))
            Text(stringResource(R.string.detail_superset), Modifier.padding(start = LionSpace.x8), colors.TextPrimary, style = LionType.control.copy(fontWeight = FontWeight.Bold))
        }
        Row(Modifier.fillMaxWidth().heightIn(min = LionSize.Row), verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f).pressable({ onOpen(line.exerciseId) }, scaleDown = motion.pressWide), verticalAlignment = Alignment.CenterVertically) {
                // Dos viajes con las mismas piezas: el que viene de la tarjeta de la rutina y el que sigue a la ficha del ejercicio
                Box(Modifier.travelsPart(TravelKey.mark(line.exerciseId, routineId))) { ExerciseMark(line.name, line.work, color, Modifier.travelsPart(TravelKey.mark(line.exerciseId)), LionSize.Thumb) }
                Column(Modifier.weight(1f).padding(horizontal = LionSpace.x12)) {
                    Text(line.name, Modifier.travelsPart(TravelKey.exercise(line.exerciseId, routineId)).travelsPart(TravelKey.exercise(line.exerciseId), turns = true), style = LionType.title, color = colors.TextPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(line.planText(appLocale), style = LionType.secondary, color = colors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            if (isChosen) LionTag(stringResource(if (aim == Aim.Main) R.string.detail_aim_main else R.string.detail_aim_helper), color = colors.OnDark, background = if (aim == Aim.Main) color else colors.RoutineOther)
            else LionIconButton(UiIcons.ChevronDown, stringResource(if (open) R.string.plan_collapse else R.string.plan_expand), { open = !open }, size = LionSize.Medium, expanded = open)
        }
        AnimatedVisibility(open && !isChosen) {
            Column(Modifier.padding(start = LionSpace.x4, bottom = LionSpace.x8)) { ReadOnlySets(line.sets.mapIndexed { index, set -> set.toPlannedSet(index + 1) }) }
        }
    }
}
