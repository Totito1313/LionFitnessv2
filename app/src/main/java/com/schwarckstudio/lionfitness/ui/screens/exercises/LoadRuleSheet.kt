package com.schwarckstudio.lionfitness.ui.screens.exercises

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.domain.logic.LoadRule
import com.schwarckstudio.lionfitness.domain.model.Exercise
import com.schwarckstudio.lionfitness.ui.components.kit.AskedRow
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionPill
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionStepper
import com.schwarckstudio.lionfitness.ui.components.kit.LionSwitchRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.components.kit.PillHeader
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.percent

/** Cómo se cuentan los kilos de este ejercicio, a la vista: así, si algo no cuadra, se sabe dónde cambiarlo. */
@Composable
internal fun LoadCard(exercise: Exercise, onChange: (LoadRule?) -> Unit) {
    var isOpen by rememberSaveable(exercise.id) { mutableStateOf(false) }
    LionPill(onClick = { isOpen = true }) {
        PillHeader(stringResource(R.string.load_rule_title), exercise.load.told(exercise.measure)) { IconCircle(UiIcons.Weight, color = LionTheme.colors.GoldText) }
    }
    if (isOpen) LoadRuleSheet(exercise, onChange) { isOpen = false }
}

/** Lo que se hace con lo apuntado, en pocas palabras. */
@Composable
private fun LoadRule.told(measure: Measure): String = listOfNotNull(
    when {
        isHelp -> stringResource(R.string.load_rule_help_short)
        measure == Measure.BODYWEIGHT -> if (needsBody) stringResource(R.string.load_rule_body_short, (body * 100).toInt()) else stringResource(R.string.load_rule_extra_short)
        times == 2 -> stringResource(R.string.load_rule_two_short)
        else -> stringResource(R.string.load_rule_one_short)
    },
    if (isSided) stringResource(R.string.load_rule_side_short) else null
).joinToString(", ")

@Composable
private fun LoadRuleSheet(exercise: Exercise, onChange: (LoadRule?) -> Unit, onDismiss: () -> Unit) = LionSheet(onDismiss, title = stringResource(R.string.load_rule_title), subtitle = exercise.name.replaceFirstChar { it.uppercase() }) {
    val rule = exercise.load
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
        if (exercise.measure == Measure.WEIGHT) {
            LionTabs(listOf(stringResource(R.string.load_rule_one), stringResource(R.string.load_rule_two)), if (rule.times == 2) 1 else 0, { onChange(rule.copy(times = it + 1)) })
            Text(stringResource(if (rule.times == 2) R.string.load_rule_two_note else R.string.load_rule_one_note), color = LionTheme.colors.TextSecondary, style = LionType.secondary)
        } else {
            AskedRow(stringResource(R.string.load_rule_body)) { label -> LionStepper((rule.body * 100).toInt(), { onChange(rule.copy(body = it / 100f)) }, 0..100, label, step = 5, valueText = "${(rule.body * 100).toInt()}".percent()) }
            Text(stringResource(R.string.load_rule_body_note), color = LionTheme.colors.TextSecondary, style = LionType.secondary)
            LionSwitchRow(stringResource(R.string.load_rule_help), rule.isHelp, { onChange(if (it) rule.copy(body = 1f, isHelp = true) else rule.copy(isHelp = false)) }, subtitle = stringResource(R.string.load_rule_help_note))
        }
        LionSwitchRow(stringResource(R.string.load_rule_side), rule.isSided, { onChange(rule.copy(isSided = it)) }, subtitle = stringResource(R.string.load_rule_side_note))
        if (exercise.loadRule != null) LionButton(stringResource(R.string.load_rule_reset), { onChange(null) }, Modifier.fillMaxWidth().padding(top = LionSpace.x4), LionButtonStyle.Ghost)
    }
}
