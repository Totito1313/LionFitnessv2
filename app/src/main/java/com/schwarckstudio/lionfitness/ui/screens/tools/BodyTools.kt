package com.schwarckstudio.lionfitness.ui.screens.tools

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.BodyForm
import com.schwarckstudio.lionfitness.domain.logic.BmiRange
import com.schwarckstudio.lionfitness.domain.logic.Pace
import com.schwarckstudio.lionfitness.domain.logic.Study
import com.schwarckstudio.lionfitness.domain.logic.leanIndex
import com.schwarckstudio.lionfitness.domain.logic.tapeFat
import com.schwarckstudio.lionfitness.ui.components.coach.SourceLink
import com.schwarckstudio.lionfitness.ui.components.kit.Hairline
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.components.kit.LionTextField
import com.schwarckstudio.lionfitness.ui.components.kit.SectionTitle
import com.schwarckstudio.lionfitness.ui.components.kit.figureWithUnit
import com.schwarckstudio.lionfitness.ui.screens.body.bmi
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.util.Units
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.clockText
import com.schwarckstudio.lionfitness.util.inShownLength
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.toLocalText
import com.schwarckstudio.lionfitness.util.toSecondsOrNull
import com.schwarckstudio.lionfitness.util.weightNumber

/** IMC, FFMI y la grasa de la cinta, con lo mismo escrito una sola vez. */
@Composable
internal fun BodyTool(state: ToolsUiState) {
    val locale = appLocale
    var form by rememberSaveable { mutableStateOf(state.form) }
    var weight by rememberSaveable { mutableStateOf(state.weight?.weightNumber(locale, 1).orEmpty()) }
    var height by rememberSaveable { mutableStateOf(state.height?.inShownLength()?.toLocalText(locale, 1).orEmpty()) }
    var neck by rememberSaveable { mutableStateOf(state.neck?.inShownLength()?.toLocalText(locale, 1).orEmpty()) }
    var waist by rememberSaveable { mutableStateOf(state.waist?.inShownLength()?.toLocalText(locale, 1).orEmpty()) }
    var hips by rememberSaveable { mutableStateOf(state.hips?.inShownLength()?.toLocalText(locale, 1).orEmpty()) }
    var fat by rememberSaveable { mutableStateOf(state.fat?.toLocalText(locale, 1).orEmpty()) }
    val centimeters = height.toCentimeters()
    val taped = if (centimeters != null && neck.toNumber() != null && waist.toNumber() != null) tapeFat(form, centimeters, neck.toCentimeters()!!, waist.toCentimeters()!!, hips.toCentimeters()) else null
    // Lo que se escriba manda; si no, la de la cinta
    val shownFat = fat.toNumber() ?: taped
    val index = bmi(weight.toKilos(), centimeters)
    val lean = leanIndex(weight.toKilos(), centimeters, shownFat)

    LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
        FormTabs(form) { form = it }
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
            NumberField(stringResource(R.string.body_weight), weight, { weight = it }, Units.weight, Modifier.weight(1f))
            NumberField(stringResource(R.string.body_height), height, { height = it }, Units.length, Modifier.weight(1f))
        }
    }
    Result(
        stringResource(R.string.tool_bmi), index?.localText(1), null,
        index?.let {
            stringResource(
                when (BmiRange.of(it)) {
                    BmiRange.Under -> R.string.tool_bmi_under
                    BmiRange.Normal -> R.string.tool_bmi_normal
                    BmiRange.Over -> R.string.tool_bmi_over
                    BmiRange.Obese -> R.string.tool_bmi_obese
                }
            )
        } ?: stringResource(R.string.tool_bmi_missing), stringResource(R.string.tool_bmi_foot)
    )
    SectionTitle(stringResource(R.string.tool_navy), Modifier.padding(top = LionSpace.x8))
    LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
            NumberField(stringResource(R.string.body_metric_neck), neck, { neck = it }, Units.length, Modifier.weight(1f))
            NumberField(stringResource(R.string.body_metric_waist), waist, { waist = it }, Units.length, Modifier.weight(1f))
        }
        if (form == BodyForm.Female) NumberField(stringResource(R.string.body_metric_hips), hips, { hips = it }, Units.length, Modifier.fillMaxWidth())
        Text(figureWithUnit(taped?.localText(1) ?: "—", "%"), style = LionType.display, color = LionTheme.colors.TextPrimary)
        Text(stringResource(if (taped == null) R.string.tool_navy_missing else R.string.tool_navy_note), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
    }
    SectionTitle("FFMI", Modifier.padding(top = LionSpace.x8))
    LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
        NumberField(stringResource(R.string.body_metric_fat), fat, { fat = it }, "%", Modifier.fillMaxWidth())
        Text(lean?.value?.localText(1) ?: "—", style = LionType.display, color = LionTheme.colors.TextPrimary)
        Text(
            if (lean == null) stringResource(R.string.tool_ffmi_missing) else stringResource(R.string.tool_ffmi_note, lean.adjusted.localText(1), shownFat!!.localText(1)), style = LionType.secondary,
            color = LionTheme.colors.TextSecondary
        )
        Text(stringResource(R.string.tool_ffmi_foot), style = LionType.caption, color = LionTheme.colors.TextSecondary)
        SourceLink(Study.LeanLimit)
    }
}

@Composable
private fun Result(title: String, value: String?, unit: String?, note: String, foot: String) {
    LionCard(Modifier.fillMaxWidth()) {
        Text(title, style = LionType.secondary, color = LionTheme.colors.TextSecondary)
        Text(figureWithUnit(value ?: "—", unit), style = LionType.display, color = LionTheme.colors.TextPrimary)
        Text(note, style = LionType.body, color = LionTheme.colors.TextPrimary)
        Text(foot, Modifier.padding(top = LionSpace.x6), style = LionType.caption, color = LionTheme.colors.TextSecondary)
    }
}

/** Distancia, tiempo y ritmo: con dos sale la tercera. */
@Composable
internal fun PaceTool(state: ToolsUiState) {
    val locale = appLocale
    // Qué se quiere saber: el ritmo, el tiempo o la distancia
    var wanted by rememberSaveable { mutableIntStateOf(0) }
    var distance by rememberSaveable { mutableStateOf(state.run?.second?.let { (it / 1000).toLocalText(locale, 2) } ?: "5") }
    var time by rememberSaveable { mutableStateOf(state.run?.first?.let { clockText(it.toLong()) } ?: "30:00") }
    var pace by rememberSaveable { mutableStateOf("6:00") }
    val meters = distance.toNumber()?.let { it * 1000 }
    val seconds = time.toSecondsOrNull(inMinutes = true)
    val asked = pace.toSecondsOrNull(inMinutes = true)?.takeIf { it in 60..3600 }?.let { Pace(it.toDouble()) }
    val found = if (wanted == 0) (if (seconds != null && meters != null) Pace.of(seconds, meters) else null) else asked
    LionTabs(listOf(R.string.tool_find_pace, R.string.tool_find_time, R.string.tool_find_distance).map { stringResource(it) }, wanted, { wanted = it })
    LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
            if (wanted != 2) NumberField(stringResource(R.string.tool_distance), distance, { distance = it }, "km", Modifier.weight(1f))
            if (wanted != 1) ClockField(stringResource(R.string.tool_time), time, { time = it }, Modifier.weight(1f))
            if (wanted != 0) ClockField(stringResource(R.string.tool_pace_field), pace, { pace = it }, Modifier.weight(1f), "/km")
        }
        val (label, value, unit) = when (wanted) {
            0 -> Triple(R.string.tool_find_pace, found?.let { clockText(Math.round(it.secondsPerKm)) }, "/km")
            1 -> Triple(R.string.tool_find_time, if (found != null && meters != null) clockText(found.secondsFor(meters).toLong()) else null, null)
            else -> Triple(R.string.tool_find_distance, if (found != null && seconds != null) (found.metersIn(seconds) / 1000).localText(2) else null, "km")
        }
        Column {
            Text(stringResource(label), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
            Text(figureWithUnit(value ?: "—", unit), style = LionType.display, color = LionTheme.colors.TextPrimary)
            Text(
                if (found != null) stringResource(R.string.tool_speed, found.kmPerHour.localText(1)) else stringResource(R.string.tool_pace_missing), style = LionType.secondary, color = LionTheme.colors.TextSecondary
            )
        }
    }
    if (found == null) return
    SectionTitle(stringResource(R.string.tool_races), Modifier.padding(top = LionSpace.x8))
    LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
        Pace.RACES.forEachIndexed { index, race ->
            if (index > 0) Hairline()
            val name = when (race) { 21_097.5 -> stringResource(R.string.tool_half); 42_195.0 -> stringResource(R.string.tool_marathon); else -> "${(race / 1000).localText(0)} km" }
            Row(Modifier.fillMaxWidth()) {
                Text(name, Modifier.weight(1f), style = LionType.body, color = LionTheme.colors.TextSecondary)
                Text(clockText(found.secondsFor(race).toLong()), style = LionType.number, color = LionTheme.colors.TextPrimary)
            }
        }
    }
    Text(stringResource(R.string.tool_races_note), style = LionType.caption, color = LionTheme.colors.TextSecondary)
}

@Composable
private fun ClockField(label: String, text: String, onChange: (String) -> Unit, modifier: Modifier, unit: String? = null) = LionTextField(
    text, { new -> onChange(new.filter { it.isDigit() || it in ":.," }.take(8)) }, modifier, label = label, placeholder = "0:00", suffix = unit,
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next)
)
