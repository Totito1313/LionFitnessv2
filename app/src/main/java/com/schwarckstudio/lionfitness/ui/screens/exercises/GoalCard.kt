package com.schwarckstudio.lionfitness.ui.screens.exercises

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.domain.logic.ExerciseGoal
import com.schwarckstudio.lionfitness.domain.logic.standing
import com.schwarckstudio.lionfitness.domain.model.Exercise
import com.schwarckstudio.lionfitness.domain.model.mark
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionProgressBar
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionStepper
import com.schwarckstudio.lionfitness.ui.components.kit.PillHeader
import com.schwarckstudio.lionfitness.ui.screens.training.components.ExerciseSession
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.Units
import com.schwarckstudio.lionfitness.util.inShownWeight
import com.schwarckstudio.lionfitness.util.localWeight
import com.schwarckstudio.lionfitness.util.shownToKilos
import com.schwarckstudio.lionfitness.util.weighed
import kotlin.math.roundToInt

/** «100 kg × 5», o «15 reps» con el peso del cuerpo. */
@Composable
internal fun ExerciseGoal.text(): String = if (weight > 0) "${weight.weighed(1)} × $reps" else pluralStringResource(R.plurals.goal_reps, reps, reps)

/** A dónde se quiere llegar en este ejercicio y cuánto falta. Sin meta, invita a ponerla. */
@Composable
internal fun GoalCard(exercise: Exercise, goal: ExerciseGoal?, sessions: List<ExerciseSession>, onGoal: (ExerciseGoal?) -> Unit) {
    var isOpen by rememberSaveable(exercise.id) { mutableStateOf(false) }
    val marks = sessions.flatMap { it.sets }.filter { it.type != SetType.WARMUP }.map { it.mark }
    val state = goal?.standing(marks)
    val note = when {
        state == null -> stringResource(R.string.goal_none_note)
        state.isMet -> stringResource(R.string.goal_met)
        state.repsLeft > 0 -> pluralStringResource(R.plurals.goal_reps_left, state.repsLeft, state.repsLeft)
        else -> stringResource(R.string.goal_weight_left, state.kilosLeft.weighed(1))
    }
    LionCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(LionSpace.x12), onClick = { isOpen = true }) {
        Row(Modifier.fillMaxWidth().padding(end = LionSpace.x6), verticalAlignment = Alignment.CenterVertically) {
            PillHeader(stringResource(R.string.goal_title), note, goal?.text()) { IconCircle(UiIcons.Goal, color = if (state?.isMet == true) LionTheme.colors.PositiveText else LionTheme.colors.GoldText) }
        }
        if (state != null) LionProgressBar(state.share, Modifier.fillMaxWidth().padding(horizontal = LionSpace.x6).padding(top = LionSpace.x12, bottom = LionSpace.x4), if (state.isMet) LionTheme.colors.PositiveText else LionTheme.colors.GoldText, height = LionSpace.x8)
    }
    if (isOpen) GoalSheet(exercise, goal, marks.maxOfOrNull { it.weight } ?: 0.0, marks.maxOfOrNull { it.reps } ?: 0, onGoal) { isOpen = false }
}

@Composable
private fun GoalSheet(exercise: Exercise, goal: ExerciseGoal?, bestWeight: Double, bestReps: Int, onGoal: (ExerciseGoal?) -> Unit, onDismiss: () -> Unit) =
    LionSheet(onDismiss, title = stringResource(R.string.goal_title), subtitle = exercise.name.replaceFirstChar { it.uppercase() }) {
        val hasWeight = exercise.measure == Measure.WEIGHT
        // Se propone algo un poco por encima de lo mejor que se ha hecho
        var weight by rememberSaveable { mutableDoubleStateOf(goal?.weight ?: if (hasWeight) (bestWeight * 1.1).coerceAtLeast(5.0) else 0.0) }
        var reps by rememberSaveable { mutableIntStateOf(goal?.reps ?: if (hasWeight) 5 else (bestReps + 3).coerceAtLeast(5)) }
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
            if (hasWeight) {
                val steps = (weight.inShownWeight() / Step).roundToInt()
                LionStepper(steps, { weight = (it * Step).shownToKilos() }, 1..MostSteps, stringResource(R.string.goal_weight), Modifier.fillMaxWidth(), valueText = (steps * Step).shownToKilos().localWeight(1), unit = Units.weight)
            }
            LionStepper(reps, { reps = it }, 1..MostReps, stringResource(R.string.goal_reps_label), Modifier.fillMaxWidth(), unit = stringResource(R.string.goal_reps_unit))
            LionButton(stringResource(R.string.goal_save), {
                // Lo que se guarda es lo que se ve, no la propuesta sin redondear
                onGoal(ExerciseGoal(if (hasWeight) ((weight.inShownWeight() / Step).roundToInt() * Step).shownToKilos() else 0.0, reps))
                onDismiss()
            }, Modifier.fillMaxWidth())
            if (goal != null) LionButton(stringResource(R.string.goal_remove), { onGoal(null); onDismiss() }, Modifier.fillMaxWidth(), LionButtonStyle.Ghost)
        }
    }

/** De dos y medio en dos y medio, en la unidad que se lea. */
private const val Step = 2.5
private const val MostSteps = 400
private const val MostReps = 100
