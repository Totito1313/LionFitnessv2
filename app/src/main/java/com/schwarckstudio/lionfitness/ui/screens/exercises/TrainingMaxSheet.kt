package com.schwarckstudio.lionfitness.ui.screens.exercises

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.MuscleGroup
import com.schwarckstudio.lionfitness.domain.logic.nextTrainingMax
import com.schwarckstudio.lionfitness.domain.model.Exercise
import com.schwarckstudio.lionfitness.domain.usecase.LoadBase
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionPill
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionStepper
import com.schwarckstudio.lionfitness.ui.components.kit.PillHeader
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.Units
import com.schwarckstudio.lionfitness.util.inShownWeight
import com.schwarckstudio.lionfitness.util.localWeight
import com.schwarckstudio.lionfitness.util.shownToKilos
import com.schwarckstudio.lionfitness.util.weighed
import kotlin.math.roundToInt

/** De cuánto en cuánto cambia, en kilos o en libras. */
private const val Fine = 0.5
private const val MostSteps = 1_600

/** El máximo con el que se echan las cuentas de los porcentajes: a la vista, para que se sepa de dónde salen los pesos. */
@Composable
internal fun TrainingMaxCard(exercise: Exercise, base: LoadBase, onChange: (Double?) -> Unit) {
    var isOpen by rememberSaveable(exercise.id) { mutableStateOf(false) }
    val max = base.max
    LionPill(onClick = { isOpen = true }) {
        PillHeader(
            stringResource(R.string.training_max), stringResource(if (base.own != null) R.string.training_max_yours else if (max != null) R.string.training_max_estimated else R.string.training_max_unknown),
            max?.weighed(1)
        ) { IconCircle(UiIcons.Target, color = LionTheme.colors.InfoText) }
    }
    if (isOpen) LionSheet({ isOpen = false }, title = stringResource(R.string.training_max), subtitle = exercise.name.replaceFirstChar { it.uppercase() }) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
            val shown = max ?: base.step
            LionStepper(
                (shown.inShownWeight() / Fine).roundToInt(), { onChange((it * Fine).shownToKilos()) }, 1..MostSteps, stringResource(R.string.training_max), Modifier.fillMaxWidth(), step = (base.step.inShownWeight() / Fine).roundToInt().coerceAtLeast(1),
                valueText = if (max == null) "–" else shown.localWeight(1), unit = Units.weight
            )
            Text(stringResource(R.string.training_max_note), color = LionTheme.colors.TextSecondary, style = LionType.secondary)
            if (max != null) {
                val next = nextTrainingMax(max, exercise.muscleGroup() == MuscleGroup.LEGS, base.step)
                LionButton(stringResource(R.string.training_max_next, next.weighed(1)), { onChange(next) }, Modifier.fillMaxWidth(), LionButtonStyle.Secondary, icon = UiIcons.ArrowUp)
            }
            if (base.own != null && base.estimated != null) LionButton(stringResource(R.string.training_max_auto), { onChange(null) }, Modifier.fillMaxWidth(), LionButtonStyle.Ghost)
        }
    }
}
