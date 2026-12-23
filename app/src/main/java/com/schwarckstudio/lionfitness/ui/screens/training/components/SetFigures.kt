package com.schwarckstudio.lionfitness.ui.screens.training.components

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutSet
import com.schwarckstudio.lionfitness.domain.model.SetInput
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.clockText
import com.schwarckstudio.lionfitness.util.toDecimalOrNull
import com.schwarckstudio.lionfitness.util.toLocalText
import com.schwarckstudio.lionfitness.util.toSecondsOrNull
import kotlin.math.ceil
import kotlin.math.floor

private const val WEIGHT_STEP = 2.5
private const val KM_STEP = 0.5

/**
 * Una cifra de una serie: lo que enseña, lo que saldría al bajarla ([less]) o al subirla ([more]), y qué pasa al escribirla. La usan
 * igual la rueda del panel y la fila de la tabla. [onStep] devuelve lo que quedó.
 */
internal class SetFigure(
    val label: String, val unit: String, val text: String, val less: String?, val more: String?, val lessDescription: String, val moreDescription: String,
    val keyboard: KeyboardType, val ime: ImeAction, val onType: (String) -> Unit, val onStep: (direction: Int) -> String, val error: Boolean = false, val readOnly: Boolean = false,
    /** Lo que cambia cada paso, para el botón que lo suma: «2,5». */
    val step: String
)

/** Las dos cifras de una serie según en qué se mida el ejercicio. [running] es lo que lleva el cronómetro, si está en marcha. */
@Composable
internal fun setFigures(set: ActiveWorkoutSet, measure: Measure, onChange: (SetInput) -> Unit, running: Int? = null, error: Boolean = false): List<SetFigure> = when (measure) {
    Measure.WEIGHT -> listOf(weight(set, R.string.train_weight_label, ImeAction.Next, onChange), reps(set, error, ImeAction.Done, onChange))
    Measure.BODYWEIGHT -> listOf(reps(set, error, ImeAction.Next, onChange), weight(set, R.string.train_extra_weight_label, ImeAction.Done, onChange))
    Measure.TIME -> listOf(time(set, running, error, inMinutes = false, onChange), weight(set, R.string.train_extra_weight_label, ImeAction.Done, onChange))
    Measure.DISTANCE -> listOf(distance(set, error, onChange), time(set, null, error, inMinutes = true, onChange))
}

@Composable
private fun weight(set: ActiveWorkoutSet, @StringRes label: Int, ime: ImeAction, onChange: (SetInput) -> Unit): SetFigure {
    val locale = appLocale
    val kilos = set.weightToLog
    return SetFigure(
        label = stringResource(label), unit = stringResource(label).lowercase(),
        text = kilos.takeIf { it > 0 || (set.weight != null && label == R.string.train_weight_label) }?.toLocalText(locale) ?: "",
        // Al múltiplo de 2,5 que sigue: de 61 se pasa a 62,5, no a 63,5
        less = kilos.takeIf { it > 0 }?.step(-1, WEIGHT_STEP)?.toLocalText(locale), more = kilos.step(1, WEIGHT_STEP).toLocalText(locale),
        lessDescription = stringResource(R.string.train_weight_less), moreDescription = stringResource(R.string.train_weight_more), keyboard = KeyboardType.Decimal, ime = ime,
        onType = { onChange(set.input.copy(weight = it.toDecimalOrNull())) },
        onStep = { direction -> kilos.step(direction, WEIGHT_STEP).also { onChange(set.input.copy(weight = it)) }.toLocalText(locale) }, step = WEIGHT_STEP.toLocalText(locale)
    )
}

@Composable
private fun reps(set: ActiveWorkoutSet, error: Boolean, ime: ImeAction, onChange: (SetInput) -> Unit): SetFigure {
    val reps = set.repsToLog
    return SetFigure(
        label = stringResource(R.string.train_reps_label), unit = stringResource(R.string.train_reps_label).lowercase(), text = reps.takeIf { it > 0 }?.toString() ?: "",
        less = (reps - 1).takeIf { it > 0 }?.toString(), more = (reps + 1).toString(),
        lessDescription = stringResource(R.string.train_reps_less), moreDescription = stringResource(R.string.train_reps_more), keyboard = KeyboardType.Number, ime = ime, error = error,
        onType = { onChange(set.input.copy(reps = it.toIntOrNull())) },
        onStep = { direction -> (reps + direction).coerceAtLeast(1).also { onChange(set.input.copy(reps = it)) }.toString() }, step = "1"
    )
}

/** El tiempo de la serie. Con el cronómetro en marcha enseña lo que lleva ([running]) y no se escribe. */
@Composable
private fun time(set: ActiveWorkoutSet, running: Int?, error: Boolean, inMinutes: Boolean, onChange: (SetInput) -> Unit): SetFigure {
    val size = if (inMinutes) 60 else 5
    val seconds = set.secondsToLog
    fun stepped(direction: Int) = seconds.toDouble().step(direction, size.toDouble()).toInt().coerceAtLeast(size)
    return SetFigure(
        label = stringResource(if (inMinutes) R.string.train_minutes_label else R.string.train_time_label), unit = "min",
        text = (running ?: seconds.takeIf { it > 0 })?.let { clockText(it.toLong()) } ?: "",
        less = if (running == null && seconds > size) clockText(stepped(-1).toLong()) else null, more = if (running == null) clockText(stepped(1).toLong()) else null,
        lessDescription = stringResource(R.string.train_time_less), moreDescription = stringResource(R.string.train_time_more), keyboard = KeyboardType.Number, ime = ImeAction.Done,
        readOnly = running != null, error = error,
        onType = { onChange(set.input.copy(seconds = it.toSecondsOrNull(inMinutes))) },
        onStep = { direction -> stepped(direction).also { onChange(set.input.copy(seconds = it)) }.let { clockText(it.toLong()) } }, step = if (inMinutes) "1" else "$size s"
    )
}

@Composable
private fun distance(set: ActiveWorkoutSet, error: Boolean, onChange: (SetInput) -> Unit): SetFigure {
    val locale = appLocale
    val km = set.metersToLog / 1000
    return SetFigure(
        label = stringResource(R.string.train_distance_label), unit = stringResource(R.string.train_distance_label).lowercase(), text = km.takeIf { it > 0 }?.toLocalText(locale) ?: "",
        less = km.takeIf { it > KM_STEP }?.step(-1, KM_STEP)?.toLocalText(locale), more = km.step(1, KM_STEP).toLocalText(locale),
        lessDescription = stringResource(R.string.train_distance_less), moreDescription = stringResource(R.string.train_distance_more), keyboard = KeyboardType.Decimal, ime = ImeAction.Next, error = error,
        onType = { onChange(set.input.copy(meters = it.toDecimalOrNull()?.let { km -> km * 1000 })) },
        onStep = { direction -> km.step(direction, KM_STEP).also { onChange(set.input.copy(meters = it * 1000)) }.toLocalText(locale) }, step = KM_STEP.toLocalText(locale)
    )
}

/** Al múltiplo de [size] que sigue en esa dirección, sin bajar de cero. */
private fun Double.step(direction: Int, size: Double): Double {
    val steps = this / size
    return ((if (direction > 0) floor(steps + 1) else ceil(steps - 1)) * size).coerceAtLeast(0.0)
}
