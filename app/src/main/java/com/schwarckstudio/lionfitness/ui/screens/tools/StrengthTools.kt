package com.schwarckstudio.lionfitness.ui.screens.tools

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.BodyForm
import com.schwarckstudio.lionfitness.domain.logic.MOST_REPS
import com.schwarckstudio.lionfitness.domain.logic.Study
import com.schwarckstudio.lionfitness.domain.logic.brzyckiMax
import com.schwarckstudio.lionfitness.domain.logic.estimatedOneRepMax
import com.schwarckstudio.lionfitness.domain.logic.loadable
import com.schwarckstudio.lionfitness.domain.logic.repsAt
import com.schwarckstudio.lionfitness.domain.logic.shareAt
import com.schwarckstudio.lionfitness.domain.logic.strengthPoints
import com.schwarckstudio.lionfitness.ui.components.coach.SourceLink
import com.schwarckstudio.lionfitness.ui.components.kit.Hairline
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionChip
import com.schwarckstudio.lionfitness.ui.components.kit.LionSlider
import com.schwarckstudio.lionfitness.ui.components.kit.LionStepper
import com.schwarckstudio.lionfitness.ui.components.kit.LionSwitchRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.components.kit.LionTextField
import com.schwarckstudio.lionfitness.ui.components.kit.SectionTitle
import com.schwarckstudio.lionfitness.ui.components.kit.StatCell
import com.schwarckstudio.lionfitness.ui.components.kit.figureWithUnit
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.util.Units
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.localWeight
import com.schwarckstudio.lionfitness.util.shownToCentimeters
import com.schwarckstudio.lionfitness.util.shownToKilos
import com.schwarckstudio.lionfitness.util.toLocalText
import com.schwarckstudio.lionfitness.util.weighed
import com.schwarckstudio.lionfitness.util.weightNumber

private const val LiftsOffered = 6
private val Percents = (100 downTo 50 step 5).toList()
/** Lo que se puede cargar, en lo que se diga. */
private val Steps: List<Double> get() = if (Units.isImperial) listOf(2.5, 5.0, 10.0) else listOf(1.0, 2.5, 5.0)

/** Lo escrito, en kilos o en centímetros. */
internal fun String.toKilos(): Double? = toNumber()?.shownToKilos()
internal fun String.toCentimeters(): Double? = toNumber()?.shownToCentimeters()

internal fun String.toNumber(): Double? = trim().replace(',', '.').toDoubleOrNull()?.takeIf { it > 0 }

/** Un número escrito a mano, con lo que ya se sabía puesto. */
@Composable
internal fun NumberField(label: String, text: String, onChange: (String) -> Unit, unit: String, modifier: Modifier = Modifier) = LionTextField(
    text, { new -> onChange(new.filter { it.isDigit() || it == ',' || it == '.' }.take(6)) }, modifier, label = label, placeholder = "0", suffix = unit,
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next)
)

/** De dónde sale el máximo: de un ejercicio de la persona o de una serie que se escriba. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MaxPicker(state: ToolsUiState, exerciseId: String?, content: @Composable (Double) -> Unit) {
    val offered = (state.lifts.filter { it.id == exerciseId } + state.lifts).distinct().take(LiftsOffered)
    var picked by rememberSaveable { mutableStateOf(offered.firstOrNull()?.id) }
    var kilos by rememberSaveable { mutableStateOf("") }
    var reps by rememberSaveable { mutableIntStateOf(5) }
    val lift = offered.find { it.id == picked }
    val weight = kilos.toKilos()
    val max = lift?.max ?: weight?.let { estimatedOneRepMax(it, reps) }
    LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
        if (offered.isNotEmpty()) FlowRow(horizontalArrangement = Arrangement.spacedBy(LionSpace.x6), verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
            offered.forEach { one -> LionChip(one.name, one.id == picked, { picked = one.id }) }
            LionChip(stringResource(R.string.tool_other_set), picked == null, { picked = null })
        }
        if (lift == null) {
            NumberField(stringResource(R.string.tool_weight), kilos, { kilos = it }, Units.weight, Modifier.fillMaxWidth())
            Asked(stringResource(R.string.tool_reps)) { LionStepper(reps, { reps = it }, 1..MOST_REPS, stringResource(R.string.tool_reps)) }
        }
        Column {
            Text(stringResource(R.string.exercise_one_rm_estimate), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
            Text(figureWithUnit(max?.localWeight(1) ?: "—", Units.weight), style = LionType.display, color = LionTheme.colors.TextPrimary)
            Text(
                if (lift == null && weight != null && reps > 1) stringResource(R.string.tool_formulas, estimatedOneRepMax(weight, reps).weighed(1), brzyckiMax(weight, reps).weighed(1))
                else stringResource(R.string.tool_max_note), style = LionType.caption, color = LionTheme.colors.TextSecondary
            )
        }
    }
    if (max != null) content(max)
}

@Composable
private fun StepPicker(step: Double, onStep: (Double) -> Unit) {
    val locale = appLocale
    LionTabs(Steps.map { stringResource(R.string.tool_step, "${it.toLocalText(locale, 1)} ${Units.weight}") }, Steps.indexOf(step), { onStep(Steps[it]) })
}

/** Cada parte del máximo en kilos, y cuántas repeticiones se suelen poder hacer con ella. */
@Composable
internal fun PercentTool(state: ToolsUiState, exerciseId: String?) = MaxPicker(state, exerciseId) { max ->
    var step by rememberSaveable { mutableStateOf(Units.weightStep) }
    StepPicker(step) { step = it }
    LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
        Percents.forEachIndexed { index, percent ->
            if (index > 0) Hairline()
            val reps = repsAt(percent / 100.0)
            TableRow("$percent %", loadable(max * percent / 100, step * Units.kilos).weighed(1), pluralStringResource(R.plurals.tool_about_reps, reps, reps))
        }
    }
    Text(stringResource(R.string.tool_percent_foot), style = LionType.caption, color = LionTheme.colors.TextSecondary)
}

/** Cuánto poner para hacer unas repeticiones con un esfuerzo. */
@Composable
internal fun EffortTool(state: ToolsUiState, exerciseId: String?) = MaxPicker(state, exerciseId) { max ->
    var reps by rememberSaveable { mutableIntStateOf(5) }
    var rpe by rememberSaveable { mutableFloatStateOf(8f) }
    var step by rememberSaveable { mutableStateOf(Units.weightStep) }
    LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
        Asked(stringResource(R.string.tool_reps)) { LionStepper(reps, { reps = it }, 1..MOST_REPS, stringResource(R.string.tool_reps)) }
        Asked(stringResource(R.string.tool_rpe)) { Text(rpe.toDouble().localText(1), style = LionType.stat, color = LionTheme.colors.TextPrimary) }
        // De medio en medio: la barra va de entero en entero
        LionSlider((rpe * 2).toInt(), { rpe = it / 2f }, 12..20, stringResource(R.string.tool_rpe), valueText = rpe.toDouble().localText(1))
        val share = shareAt(reps, rpe)
        Column {
            Text(stringResource(R.string.tool_put), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
            Text(figureWithUnit(loadable(max * share, step * Units.kilos).localWeight(1), Units.weight), style = LionType.display, color = LionTheme.colors.TextPrimary)
            val left = 10 - rpe
            Text(
                stringResource(R.string.tool_effort_text, (share * 100).localText(0), if (left == 0f) stringResource(R.string.tool_none_left) else stringResource(R.string.tool_left, left.toDouble().localText(1))),
                style = LionType.secondary, color = LionTheme.colors.TextSecondary
            )
        }
        StepPicker(step) { step = it }
    }
    SectionTitle(stringResource(R.string.tool_effort_table, rpe.toDouble().localText(1)), Modifier.padding(top = LionSpace.x8))
    LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
        (1..12).forEachIndexed { index, count ->
            if (index > 0) Hairline()
            val part = shareAt(count, rpe)
            TableRow(pluralStringResource(R.plurals.tool_reps_count, count, count), loadable(max * part, step * Units.kilos).weighed(1), "${(part * 100).localText(0)} %")
        }
    }
    Text(stringResource(R.string.tool_effort_foot), style = LionType.caption, color = LionTheme.colors.TextSecondary)
    SourceLink(Study.Effort)
}

/** Lo que se pregunta y, a la derecha, con qué se contesta. */
@Composable
private fun Asked(label: String, control: @Composable () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), style = LionType.body, color = LionTheme.colors.TextPrimary)
        control()
    }
}

@Composable
internal fun TableRow(first: String, second: String, third: String) {
    Row(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}, verticalAlignment = Alignment.CenterVertically) {
        Text(first, Modifier.weight(1f), style = LionType.body, color = LionTheme.colors.TextSecondary)
        Text(second, Modifier.weight(1f), style = LionType.number, color = LionTheme.colors.TextPrimary, textAlign = TextAlign.Center)
        Text(third, Modifier.weight(1f), style = LionType.secondary, color = LionTheme.colors.TextSecondary, textAlign = TextAlign.End)
    }
}

/** DOTS, Wilks e IPF GL del total de los tres básicos. */
@Composable
internal fun PointsTool(state: ToolsUiState) {
    val locale = appLocale
    var squat by rememberSaveable { mutableStateOf(state.squat?.weightNumber(locale, 1).orEmpty()) }
    var bench by rememberSaveable { mutableStateOf(state.bench?.weightNumber(locale, 1).orEmpty()) }
    var deadlift by rememberSaveable { mutableStateOf(state.deadlift?.weightNumber(locale, 1).orEmpty()) }
    var weight by rememberSaveable { mutableStateOf(state.weight?.weightNumber(locale, 1).orEmpty()) }
    var form by rememberSaveable { mutableStateOf(state.form) }
    var equipped by rememberSaveable { mutableStateOf(false) }
    val points = weight.toKilos()?.let { strengthPoints(form, it, squat.toKilos() ?: 0.0, bench.toKilos() ?: 0.0, deadlift.toKilos() ?: 0.0, equipped) }
    LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
        Column {
            Text(stringResource(R.string.tool_total), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
            Text(figureWithUnit(points?.total?.localWeight(1) ?: "—", Units.weight), style = LionType.display, color = LionTheme.colors.TextPrimary)
            if (points == null) Text(stringResource(R.string.tool_points_missing), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
        }
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            val cell = Modifier.weight(1f).fillMaxHeight()
            StatCell("DOTS", points?.dots?.localText(1) ?: "—", cell)
            StatCell("Wilks", points?.wilks?.localText(1) ?: "—", cell)
            StatCell("IPF GL", points?.gl?.localText(1) ?: "—", cell)
        }
    }
    LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
            NumberField(stringResource(R.string.tool_squat), squat, { squat = it }, Units.weight, Modifier.weight(1f))
            NumberField(stringResource(R.string.tool_bench), bench, { bench = it }, Units.weight, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
            NumberField(stringResource(R.string.tool_deadlift), deadlift, { deadlift = it }, Units.weight, Modifier.weight(1f))
            NumberField(stringResource(R.string.body_weight), weight, { weight = it }, Units.weight, Modifier.weight(1f))
        }
        FormTabs(form) { form = it }
        LionSwitchRow(stringResource(R.string.tool_equipped), equipped, { equipped = it }, subtitle = stringResource(R.string.tool_equipped_note))
    }
    Text(stringResource(R.string.tool_points_foot), style = LionType.caption, color = LionTheme.colors.TextSecondary)
}

@Composable
internal fun FormTabs(form: BodyForm, onForm: (BodyForm) -> Unit) = LionTabs(BodyForm.entries.map { stringResource(it.label) }, form.ordinal, { onForm(BodyForm.entries[it]) })
