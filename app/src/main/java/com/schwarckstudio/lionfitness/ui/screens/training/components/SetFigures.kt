package com.schwarckstudio.lionfitness.ui.screens.training.components

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.domain.logic.LoadRule
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutSet
import com.schwarckstudio.lionfitness.domain.model.SetInput
import com.schwarckstudio.lionfitness.util.Units
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.clockText
import com.schwarckstudio.lionfitness.util.inShownWeight
import com.schwarckstudio.lionfitness.util.shownToKilos
import com.schwarckstudio.lionfitness.util.toDecimalOrNull
import com.schwarckstudio.lionfitness.util.toKilosOrNull
import com.schwarckstudio.lionfitness.util.toLocalText
import com.schwarckstudio.lionfitness.util.toRepsOrNull
import com.schwarckstudio.lionfitness.util.toSecondsOrNull
import com.schwarckstudio.lionfitness.util.weightNumber
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToLong

private const val KM_STEP = 0.5

/**
 * Una cifra de una serie: lo que enseña, lo que saldría a [after] tantos pasos de ella, y qué pasa al escribirla. La usan igual la rueda del
 * panel y la fila de la tabla.
 */
internal class SetFigure(
    val label: String, val unit: String, val text: String, val lessDescription: String, val moreDescription: String, val keyboard: KeyboardType, val ime: ImeAction, val onType: (String) -> Unit,
    /** Lo que se lee a esos pasos, hacia abajo si son negativos; null si no hay tantos. */
    val after: (steps: Int) -> String?,
    /** La pone, y devuelve lo que quedó. */
    val put: (steps: Int) -> String,
    /** Lo que cambia cada paso, para el botón que lo suma: «2,5». */
    val step: String, val error: Boolean = false, val readOnly: Boolean = false
) {
    val less: String? get() = after(-1)
    val more: String? get() = after(1)
}

/** El valor a [steps] pasos de [size] de este, por los múltiplos: de 61 se pasa a 62,5, no a 63,5. Null si antes se llega a menos de [least]. */
internal fun Double.after(steps: Int, size: Double, least: Double): Double? {
    var value = this
    repeat(abs(steps)) {
        val next = value.step(if (steps > 0) 1 else -1, size)
        if (steps < 0 && (next < least || next == value)) return null
        value = next
    }
    return value
}

/** Lo mismo con un peso: los pasos van en lo que se diga, y vuelve en kilos. */
internal fun Double.weightAfter(steps: Int, least: Double): Double? = ((inShownWeight() * 1_000).roundToLong() / 1_000.0).after(steps, Units.weightStep, (least.inShownWeight() * 1_000).roundToLong() / 1_000.0)?.shownToKilos()

/** Las dos cifras de una serie según en qué se mida el ejercicio. [running] es lo que lleva el cronómetro, si está en marcha. */
@Composable
internal fun setFigures(set: ActiveWorkoutSet, measure: Measure, load: LoadRule, onChange: (SetInput) -> Unit, running: Int? = null, error: Boolean = false): List<SetFigure> = when (measure) {
    Measure.WEIGHT -> listOf(weight(set, if (load.times > 1) R.string.train_weight_each_label else R.string.train_weight_label, ImeAction.Next, onChange, isMain = true), reps(set, load, error, ImeAction.Done, onChange))
    Measure.BODYWEIGHT -> listOf(reps(set, load, error, ImeAction.Next, onChange), weight(set, if (load.isHelp) R.string.train_help_label else R.string.train_extra_weight_label, ImeAction.Done, onChange))
    Measure.TIME -> listOf(time(set, running, error, inMinutes = false, onChange), weight(set, R.string.train_extra_weight_label, ImeAction.Done, onChange))
    Measure.DISTANCE -> listOf(distance(set, error, onChange), time(set, null, error, inMinutes = true, onChange))
}

@Composable
private fun weight(set: ActiveWorkoutSet, @StringRes label: Int, ime: ImeAction, onChange: (SetInput) -> Unit, isMain: Boolean = false): SetFigure {
    val locale = appLocale
    val kilos = set.weightToLog
    return SetFigure(
        label = stringResource(label, Units.weight.replaceFirstChar { it.uppercase() }), unit = stringResource(label, Units.weight).lowercase(),
        text = kilos.takeIf { it > 0 || (set.weight != null && isMain) }?.weightNumber(locale) ?: "",
        lessDescription = stringResource(R.string.train_weight_less), moreDescription = stringResource(R.string.train_weight_more), keyboard = KeyboardType.Decimal, ime = ime,
        onType = { onChange(set.input.copy(weight = it.toKilosOrNull())) },
        after = { kilos.weightAfter(it, 0.0)?.weightNumber(locale) },
        put = { steps -> (kilos.weightAfter(steps, 0.0) ?: 0.0).also { onChange(set.input.copy(weight = it)) }.weightNumber(locale) }, step = Units.weightStep.toLocalText(locale)
    )
}

@Composable
private fun reps(set: ActiveWorkoutSet, load: LoadRule, error: Boolean, ime: ImeAction, onChange: (SetInput) -> Unit): SetFigure {
    val reps = set.repsToLog
    return SetFigure(
        label = stringResource(if (load.isSided) R.string.train_reps_side_label else R.string.train_reps_label), unit = stringResource(R.string.train_reps_label).lowercase(), text = reps.takeIf { it > 0 }?.toString() ?: "",
        lessDescription = stringResource(R.string.train_reps_less), moreDescription = stringResource(R.string.train_reps_more), keyboard = KeyboardType.Number, ime = ime, error = error,
        onType = { onChange(set.input.copy(reps = it.toRepsOrNull())) },
        after = { steps -> (reps + steps).takeIf { it > 0 }?.toString() }, put = { steps -> (reps + steps).coerceAtLeast(1).also { onChange(set.input.copy(reps = it)) }.toString() }, step = "1"
    )
}

/** El tiempo de la serie. Con el cronómetro en marcha enseña lo que lleva ([running]) y no se escribe. */
@Composable
private fun time(set: ActiveWorkoutSet, running: Int?, error: Boolean, inMinutes: Boolean, onChange: (SetInput) -> Unit): SetFigure {
    val size = if (inMinutes) 60 else 5
    val seconds = set.secondsToLog
    fun stepped(steps: Int) = seconds.toDouble().after(steps, size.toDouble(), size.toDouble())?.toInt()
    return SetFigure(
        label = stringResource(if (inMinutes) R.string.train_minutes_label else R.string.train_time_label), unit = "min",
        text = (running ?: seconds.takeIf { it > 0 })?.let { clockText(it.toLong()) } ?: "",
        lessDescription = stringResource(R.string.train_time_less), moreDescription = stringResource(R.string.train_time_more), keyboard = KeyboardType.Number, ime = ImeAction.Done,
        readOnly = running != null, error = error,
        onType = { onChange(set.input.copy(seconds = it.toSecondsOrNull(inMinutes))) },
        after = { steps -> if (running == null) stepped(steps)?.let { clockText(it.toLong()) } else null },
        put = { steps -> (stepped(steps) ?: size).also { onChange(set.input.copy(seconds = it)) }.let { clockText(it.toLong()) } }, step = if (inMinutes) "1" else "$size s"
    )
}

@Composable
private fun distance(set: ActiveWorkoutSet, error: Boolean, onChange: (SetInput) -> Unit): SetFigure {
    val locale = appLocale
    val km = set.metersToLog / 1000
    return SetFigure(
        label = stringResource(R.string.train_distance_label), unit = stringResource(R.string.train_distance_label).lowercase(), text = km.takeIf { it > 0 }?.toLocalText(locale) ?: "",
        lessDescription = stringResource(R.string.train_distance_less), moreDescription = stringResource(R.string.train_distance_more), keyboard = KeyboardType.Decimal, ime = ImeAction.Next, error = error,
        onType = { onChange(set.input.copy(meters = it.toDecimalOrNull()?.let { km -> km * 1000 })) },
        after = { km.after(it, KM_STEP, KM_STEP)?.toLocalText(locale) },
        put = { steps -> (km.after(steps, KM_STEP, KM_STEP) ?: KM_STEP).also { onChange(set.input.copy(meters = it * 1000)) }.toLocalText(locale) }, step = KM_STEP.toLocalText(locale)
    )
}

/** Al múltiplo de [size] que sigue en esa dirección, sin bajar de cero. */
private fun Double.step(direction: Int, size: Double): Double {
    val steps = this / size
    return ((if (direction > 0) floor(steps + 1) else ceil(steps - 1)) * size).coerceAtLeast(0.0)
}
