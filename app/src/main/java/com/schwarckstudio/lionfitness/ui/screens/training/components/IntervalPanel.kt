package com.schwarckstudio.lionfitness.ui.screens.training.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.IntervalBlock
import com.schwarckstudio.lionfitness.domain.logic.IntervalKind
import com.schwarckstudio.lionfitness.domain.logic.IntervalRun
import com.schwarckstudio.lionfitness.domain.model.SetInput
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseMark
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.workouts.told
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LionVeil
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.clockText
import com.schwarckstudio.lionfitness.util.planText

/** Lo que se puede hacer con un trabajo por tiempo. */
class IntervalActions(
    val onStart: () -> Unit, val onPause: () -> Unit, val onLap: () -> Unit, val onStop: () -> Unit, val onChange: () -> Unit,
    /** Lo que se levanta en cada serie que falta de un ejercicio. */
    val onValues: (exerciseId: String, SetInput) -> Unit
)

/** El alto con el que caben la fase, el reloj y la vuelta. */
private const val RoomForClock = 230f

/** El reloj, en grande sobre el cartel: lo que queda de esta vuelta y si se trabaja o se para. [elapsed], negativo mientras se prepara. */
@Composable
fun IntervalClock(block: IntervalBlock, run: IntervalRun, elapsed: Int, modifier: Modifier = Modifier) {
    val ink = LionTheme.colors.OnDark
    val bold = LionType.title.copy(fontWeight = FontWeight.Bold)
    val moment = block.interval.at(elapsed)
    val phase = stringResource(
        when {
            run.pausedAt != null -> R.string.interval_paused
            elapsed < 0 -> R.string.interval_ready
            moment.isWork -> R.string.interval_work
            else -> R.string.interval_rest
        }
    )
    val clock = clockText((if (elapsed < 0) -elapsed else moment.secondsLeft).toLong())
    BoxWithConstraints(modifier.padding(horizontal = LionSpace.x20)) {
        val isTight = maxHeight.value < RoomForClock * LocalDensity.current.fontScale
        Column {
            Text(phase, Modifier.semantics { heading() }, ink, style = bold)
            Text(clock, style = if (isTight || clock.length > 4) LionType.celebration else LionType.clock, color = ink, maxLines = 1)
            if (!isTight) Text(
                if (block.interval.kind == IntervalKind.Amrap) pluralStringResource(R.plurals.interval_laps, run.laps, run.laps) else stringResource(R.string.interval_round_of, moment.round + 1, block.interval.rounds),
                color = ink, style = bold
            )
        }
    }
}

/** El panel de abajo: antes de empezar, qué se hace y con cuánto; en marcha, a quién le toca, las vueltas y pararlo. */
@Composable
fun IntervalPanel(block: IntervalBlock, run: IntervalRun?, elapsed: Int, color: Color, actions: IntervalActions) = Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
    val interval = block.interval
    if (run == null) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(interval.told(), Modifier.weight(1f).padding(start = LionSpace.x4), LionTheme.colors.TextPrimary, style = LionType.title)
            LionIconButton(UiIcons.Edit, stringResource(R.string.interval_change), actions.onChange, size = LionSize.Medium)
        }
        block.members.forEach { exercise ->
            // Lo que se ponga vale para todas las que faltan: en mitad del reloj no hay tiempo de escribir
            val set = exercise.sets.firstOrNull { !it.isCompleted } ?: return@forEach
            if (block.members.size > 1) Text(exercise.exerciseName, Modifier.padding(start = LionSpace.x4), LionTheme.colors.TextSecondary, style = LionType.secondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
                setFigures(set, exercise.measure, exercise.rememberLoad(), { actions.onValues(exercise.exerciseId, it) }).forEach { WheelInput(it, Modifier.weight(1f)) }
            }
        }
        LionButton(stringResource(R.string.interval_start), actions.onStart, Modifier.fillMaxWidth().height(LionTheme.tokens.button.complete.dp), icon = UiIcons.Play, tone = LionTheme.colors.Cta)
        return@Column
    }
    val moment = interval.at(elapsed)
    val isAmrap = interval.kind == IntervalKind.Amrap
    // Descansando se enseña a quién le toca después
    val turn = if (isAmrap) null else block.memberOf((moment.round + if (moment.isWork || elapsed < 0) 0 else 1).coerceAtMost(interval.rounds - 1))
    (if (isAmrap) block.members else listOfNotNull(turn)).forEach { exercise ->
        Row(verticalAlignment = Alignment.CenterVertically) {
            ExerciseMark(exercise.exerciseName, exercise.work, color, size = LionSize.Thumb)
            Column(Modifier.weight(1f).padding(start = LionSpace.x12)) {
                Text(exercise.exerciseName, style = LionType.title, color = LionTheme.colors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                val set = remember(exercise) { exercise.sets.firstOrNull { !it.isCompleted } ?: exercise.sets.last() }
                Text(set.planText(exercise.measure), style = LionType.secondary, color = LionTheme.colors.TextSecondary, maxLines = 1)
            }
        }
    }
    if (!isAmrap) Rounds(interval.finishedAt(elapsed), moment.round, interval.rounds, color)
    Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8), verticalAlignment = Alignment.CenterVertically) {
        val isPaused = run.pausedAt != null
        LionIconButton(if (isPaused) UiIcons.Play else UiIcons.Pause, stringResource(if (isPaused) R.string.interval_resume else R.string.interval_pause), actions.onPause, size = LionTheme.tokens.button.complete.dp)
        if (isAmrap) LionButton(stringResource(R.string.interval_lap), actions.onLap, Modifier.weight(1f).height(LionTheme.tokens.button.complete.dp), icon = UiIcons.Check, tone = LionTheme.colors.Cta, enabled = !isPaused && elapsed >= 0)
        LionButton(stringResource(R.string.interval_stop), actions.onStop, (if (isAmrap) Modifier else Modifier.weight(1f)).height(LionTheme.tokens.button.complete.dp), LionButtonStyle.Secondary)
    }
}

/** Una marca por vuelta: las hechas, llenas; la de ahora, a medias. */
@Composable
private fun Rounds(done: Int, now: Int, rounds: Int, color: Color) {
    val told = stringResource(R.string.interval_round_of, now + 1, rounds)
    Row(Modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = told }, Arrangement.spacedBy(if (rounds > 20) LionSpace.x2 else LionSpace.x4)) {
        repeat(rounds) { at ->
            Box(Modifier.weight(1f).height(LionSpace.x8).clip(LionShapes.Pill).background(if (at < done) color else if (at == now) color.copy(alpha = LionVeil.Half) else LionTheme.colors.Track))
        }
    }
}
