package com.schwarckstudio.lionfitness.ui.screens.body

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.entity.BodyMeasurementEntity
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.domain.logic.musclesBehind
import com.schwarckstudio.lionfitness.ui.components.exercises.TapeCloseUp
import com.schwarckstudio.lionfitness.ui.components.kit.Hairline
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionChip
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionTextField
import com.schwarckstudio.lionfitness.ui.components.kit.fadingVerticalScroll
import com.schwarckstudio.lionfitness.ui.components.kit.figureWithUnit
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.text

/** Registrar lo de hoy: nada es obligatorio, y lo último medido se ve de guía en cada campo. Con [withTape] salen ya los de la cinta. */
@Composable
internal fun MeasureSheet(state: BodyUiState, onDismiss: () -> Unit, onSave: (Map<BodyMetric, Double>) -> Unit, withTape: Boolean = false) {
    val texts = remember { mutableStateMapOf<BodyMetric, String>() }
    var showTape by rememberSaveable { mutableStateOf(withTape || BodyMetric.PERIMETERS.any { state.last(it) != null }) }
    val written = texts.filterValues { it.isNotBlank() }
    val values = written.mapNotNull { (metric, text) -> metric.parse(text)?.let { metric to it } }.toMap()

    LionSheet(onDismiss, title = stringResource(R.string.body_log_title), subtitle = stringResource(R.string.body_log_message)) {
        Column(Modifier.weight(1f, fill = false).fadingVerticalScroll(), verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
            (listOf(BodyMetric.WEIGHT) + BodyMetric.COMPOSITION).chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
                    pair.forEach { metric ->
                        val guide = state.last(metric)?.value ?: state.profileWeight.takeIf { metric == BodyMetric.WEIGHT }
                        MetricField(metric, texts[metric].orEmpty(), { texts[metric] = it }, guide, Modifier.weight(1f), metric.label())
                    }
                }
            }
            // Con el dibujo al lado se sabe dónde va la cinta sin tener que salir a buscarlo
            if (showTape) BodyMetric.PERIMETERS.forEach { metric ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
                    TapeCloseUp(metric, Modifier.size(LionSize.Loader * 2).clip(LionShapes.Cell).background(LionTheme.colors.Cell))
                    MetricField(metric, texts[metric].orEmpty(), { texts[metric] = it }, state.last(metric)?.value, Modifier.weight(1f), metric.label())
                }
            } else LionButton(
                stringResource(R.string.body_add_tape), { showTape = true }, Modifier.fillMaxWidth(), style = LionButtonStyle.Outline, icon = UiIcons.Ruler
            )
        }
        Spacer(Modifier.height(LionSpace.x16))
        LionButton(
            stringResource(R.string.common_save), { onSave(values) }, Modifier.fillMaxWidth(),
            enabled = values.isNotEmpty() && values.size == written.size
        )
    }
}

/** La historia de una sola medida, con el campo para añadir la de hoy y la ficha de los músculos que hay detrás. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun MetricSheet(
    metric: BodyMetric,
    entries: List<BodyMeasurementEntity>,
    onDismiss: () -> Unit,
    onSave: (Double) -> Unit,
    onDelete: (BodyMeasurementEntity) -> Unit,
    onMuscle: ((Muscle) -> Unit)? = null
) {
    var text by rememberSaveable(metric) { mutableStateOf("") }
    val value = metric.parse(text)
    LionSheet(onDismiss, title = metric.label()) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
            MetricField(metric, text, { text = it }, entries.lastOrNull()?.value, Modifier.weight(1f))
            LionButton(stringResource(R.string.common_save), { value?.let(onSave); text = "" }, size = LionButtonSize.Medium, enabled = value != null)
        }
        metric.howToMeasure?.let { how ->
            Row(Modifier.padding(top = LionSpace.x14), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
                TapeCloseUp(metric, Modifier.size(LionTheme.tokens.blocks.closeUp.dp).clip(LionShapes.Cell).background(LionTheme.colors.Cell))
                Text(stringResource(how), Modifier.weight(1f), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
            }
        }
        val muscles = metric.musclesBehind
        if (onMuscle != null && muscles.isNotEmpty()) FlowRow(
            Modifier.padding(top = LionSpace.x12), horizontalArrangement = Arrangement.spacedBy(LionSpace.x8), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)
        ) {
            muscles.forEach { muscle -> LionChip(muscle.label, selected = false, onClick = { onMuscle(muscle) }, icon = UiIcons.Trophy) }
        }
        if (entries.isEmpty()) return@LionSheet
        Column(Modifier.weight(1f, fill = false).fadingVerticalScroll().padding(top = LionSpace.x18)) {
            MetricHistory(metric, entries)
            Spacer(Modifier.height(LionSpace.x12))
            entries.asReversed().forEach { entry ->
                Hairline()
                Row(Modifier.fillMaxWidth().heightIn(min = LionSize.Row), verticalAlignment = Alignment.CenterVertically) {
                    Text(entry.date.text("EEEdMMMy", appLocale), Modifier.weight(1f), style = LionType.body, color = LionTheme.colors.TextSecondary)
                    Text(figureWithUnit(entry.value.localText(1), metric.unit), style = LionType.number, color = LionTheme.colors.TextPrimary)
                    LionIconButton(
                        UiIcons.Trash, stringResource(R.string.common_delete), { onDelete(entry) }, Modifier.padding(start = LionSpace.x10),
                        size = LionSize.Medium, tint = LionTheme.colors.TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
internal fun MetricField(metric: BodyMetric, text: String, onChange: (String) -> Unit, guide: Double?, modifier: Modifier, label: String? = null) {
    LionTextField(
        value = text,
        onValueChange = { new -> onChange(new.filter { it.isDigit() || it == ',' || it == '.' }.take(6)) },
        modifier = modifier,
        label = label,
        placeholder = guide?.localText(1) ?: "0",
        suffix = metric.unit,
        error = if (text.isNotBlank() && metric.parse(text) == null) stringResource(R.string.body_invalid) else null,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next)
    )
}
