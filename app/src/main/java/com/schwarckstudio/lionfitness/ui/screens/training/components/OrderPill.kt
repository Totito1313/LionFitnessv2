package com.schwarckstudio.lionfitness.ui.screens.training.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.WorkoutOrder
import com.schwarckstudio.lionfitness.domain.logic.shortNames
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutExercise
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyMedal
import com.schwarckstudio.lionfitness.ui.components.exercises.exerciseFigure
import com.schwarckstudio.lionfitness.ui.components.kit.LionRing
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

/** Lo que piden de ancho el ejercicio de ahora y lo que se dice de él; el resto es para los que siguen. */
private val RoomForWords = 190.dp
private const val MostNext = 3

/** Por qué ejercicio se va, cuál sigue y los que quedan, siempre a la vista. Tocar uno lo abre; tocar lo escrito enseña todo el entreno. */
@Composable
fun OrderPill(exercises: List<ActiveWorkoutExercise>, current: ActiveWorkoutExercise, color: Color, onOpen: (ActiveWorkoutExercise) -> Unit, onAll: () -> Unit, modifier: Modifier = Modifier) {
    val ink = LionTheme.colors.OnDark
    val order = remember(exercises, current) { WorkoutOrder.arranged(exercises, current.exerciseId) }
    val position = order.indexOf(current)
    // Con todo lo demás hecho, se puede volver a lo hecho
    val rest = (order - current).sortedBy { it.isCompleted }
    val next = rest.firstOrNull { !it.isCompleted }
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val shown = ((maxWidth - RoomForWords * LocalDensity.current.fontScale) / (LionSize.Large + LionSpace.x6)).toInt().coerceIn(0, MostNext)
        Row(
            Modifier.fillMaxWidth().clip(LionShapes.Pill).background(LionTheme.colors.Ink.copy(alpha = LionTheme.tokens.poster.silhouette * 0.7f)).padding(LionSpace.x6), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)
        ) {
            Row(Modifier.weight(1f).pressable(onAll, scaleDown = LionTheme.tokens.motion.pressWide, onClickLabel = stringResource(R.string.train_see_all)).semantics(mergeDescendants = true) {}, verticalAlignment = Alignment.CenterVertically) {
                val done by animateFloatAsState(current.completedSets / current.sets.size.coerceAtLeast(1).toFloat(), label = "done")
                LionRing(done, size = LionSize.Thumb + LionSpace.x4, color = ink, track = ink.copy(alpha = 0.3f)) { OrderMark(current, isCurrent = true, color, LionSize.Medium) }
                Column(Modifier.padding(start = LionSpace.x10)) {
                    Text(stringResource(R.string.train_order_of, position + 1, exercises.size), style = LionType.title.copy(fontWeight = FontWeight.Bold), color = ink, maxLines = 1)
                    Text(
                        if (next == null) stringResource(R.string.train_order_last) else stringResource(R.string.train_order_next, shortNames(exercises.map { it.exerciseName }).getValue(next.exerciseName)), style = LionType.secondary.copy(fontWeight = FontWeight.SemiBold), color = ink, maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            rest.take(shown).forEach { other ->
                Box(Modifier.pressable({ onOpen(other) }).semantics { contentDescription = other.exerciseName }) {
                    OrderMark(other, isCurrent = false, color, LionSize.Large, isDone = other.isCompleted)
                    // Su turno: sin el número, tres dibujos no dicen que es lo que viene
                    Box(Modifier.align(Alignment.BottomEnd).size(LionSize.Dot).clip(CircleShape).background(ink), contentAlignment = Alignment.Center) {
                        Text((order.indexOf(other) + 1).toString(), Modifier.clearAndSetSemantics { }, color, style = LionType.caption.copy(fontWeight = FontWeight.Bold), maxLines = 1)
                    }
                }
            }
            Icon(UiIcons.ChevronDown, null, tint = ink, modifier = Modifier.padding(end = LionSpace.x6).size(LionIcon.Small))
        }
    }
}

/** El círculo de un ejercicio sobre el cartel: el de ahora, en blanco; los demás, con su velo. */
@Composable
private fun OrderMark(exercise: ActiveWorkoutExercise, isCurrent: Boolean, color: Color, size: Dp, isDone: Boolean = false) {
    val ink = LionTheme.colors.OnDark
    val figure = remember(exercise.exerciseName) { exerciseFigure(exercise.exerciseName) }
    if (figure == null && !exercise.work.isEmpty) return BodyMedal(exercise.work, color, size = size)
    Box(Modifier.size(size).clip(CircleShape).background(if (isCurrent) ink else ink.copy(alpha = if (isDone) 0.08f else LionTheme.tokens.poster.button)), contentAlignment = Alignment.Center) {
        val tint = if (isCurrent) color else ink.copy(alpha = if (isDone) 0.5f else 1f)
        if (figure != null) Icon(painterResource(figure.drawable), null, tint = tint, modifier = Modifier.size(size * 0.62f))
        else Icon(UiIcons.Heart, null, tint = tint, modifier = Modifier.size(size * 0.5f))
    }
}
