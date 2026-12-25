package com.schwarckstudio.lionfitness.util

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.domain.logic.Lift
import com.schwarckstudio.lionfitness.domain.logic.StrengthPoint
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.roundToLong

/**
 * Kilos o libras, centímetros o pulgadas. Se guarda siempre en kilos y en centímetros: esto solo cambia cómo se dice y cómo se escribe. Manda Ajustes; aquí hay
 * una copia que se lee al instante, y lo que esté en pantalla cambia con ella.
 */
object Units {
    const val POUND = 0.45359237
    const val INCH = 2.54
    const val IMPERIAL = "imperial"
    const val METRIC = "metric"

    private const val FILE = "units"
    private const val KEY = "system"

    var isImperial by mutableStateOf(false)
        private set

    fun load(context: Context) {
        isImperial = context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getString(KEY, null) == IMPERIAL
    }

    fun set(context: Context, system: String) {
        use(system == IMPERIAL)
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putString(KEY, system).apply()
    }

    internal fun use(imperial: Boolean) {
        isImperial = imperial
    }

    /** Lo que pesa, en kilos, uno de los que se dicen. */
    val kilos: Double get() = if (isImperial) POUND else 1.0
    val centimeters: Double get() = if (isImperial) INCH else 1.0

    val weight: String get() = if (isImperial) "lb" else "kg"
    val length: String get() = if (isImperial) "in" else "cm"

    /** De cuánto en cuánto se sube con los botones, en lo que se dice. */
    val weightStep: Double get() = if (isImperial) 5.0 else 2.5
}

/** De kilos a lo que se dice. */
fun Double.inShownWeight(): Double = this / Units.kilos

/** De lo que se escribe a kilos. Se redondea: 135 libras tienen que dar siempre los mismos kilos, o parecerían un récord. */
fun Double.shownToKilos(): Double = (this * Units.kilos * 10_000).roundToLong() / 10_000.0

/** Esas libras en kilos, se esté usando lo que se esté usando. */
fun poundsToKilos(pounds: Double): Double = (pounds * Units.POUND * 10_000).roundToLong() / 10_000.0

/** Sin la cola que dejan las cuentas. Con libras pasa por ellas: una barra y dos discos de 45 suman los mismos kilos que 135 tecleadas. */
fun Double.tidyKilos(): Double = ((inShownWeight() * 100).roundToLong() / 100.0).shownToKilos()

fun Double.inShownLength(): Double = this / Units.centimeters

fun Double.shownToCentimeters(): Double = ((this * Units.centimeters) * 1_000).roundToLong() / 1_000.0

/** La cifra sola, en kilos o en libras. Unos kilos justos rara vez son unas libras justas: con un decimal basta, salvo que sean cuartos. */
fun Double.weightNumber(locale: Locale, decimals: Int = 2, grouping: Boolean = false): String {
    val shown = inShownWeight()
    val isQuarter = abs(shown * 4 - (shown * 4).roundToLong()) < 0.01
    return shown.toLocalText(locale, if (Units.isImperial && !isQuarter) decimals.coerceAtMost(1) else decimals, grouping)
}

/** «62,5 kg» o «137,8 lb». */
fun Double.weightText(locale: Locale, decimals: Int = 2, grouping: Boolean = false): String = "${weightNumber(locale, decimals, grouping)} ${Units.weight}"

/** La cifra sola, para ponerle la unidad aparte. */
@Composable
@ReadOnlyComposable
fun Double.localWeight(decimals: Int = 2): String = weightNumber(appLocale, decimals, grouping = true)

/** Con su unidad. */
@Composable
@ReadOnlyComposable
fun Double.weighed(decimals: Int = 2): String = weightText(appLocale, decimals, grouping = true)

/** Lo que cambió: «+2,5», sin la unidad. */
@Composable
@ReadOnlyComposable
fun Double.signedWeight(decimals: Int = 1): String = inShownWeight().signedText(decimals)

/** «kilos» o «libras». */
@Composable
@ReadOnlyComposable
fun weightWord(): String = stringResource(if (Units.isImperial) R.string.unit_pounds else R.string.unit_kilos)

/** «12.480 kilos». */
@Composable
@ReadOnlyComposable
fun Double.weightWords(decimals: Int = 0): String = "${localWeight(decimals)} ${weightWord()}"

/** Los kilos que alguien teclea, en lo que se esté usando. */
fun String.toKilosOrNull(): Double? = toDecimalOrNull()?.shownToKilos()?.coerceIn(0.0, MostKilos)

/** En qué se dice una medida del cuerpo. Los porcentajes no cambian. */
val BodyMetric.shownUnit: String get() = when (unit) { "kg" -> Units.weight; "cm" -> Units.length; else -> unit }

fun BodyMetric.shown(value: Double): Double = when (unit) { "kg" -> value.inShownWeight(); "cm" -> value.inShownLength(); else -> value }

fun BodyMetric.stored(shown: Double): Double = when (unit) { "kg" -> shown.shownToKilos(); "cm" -> shown.shownToCentimeters(); else -> shown }

/** La altura: «178 cm» o «5'10"». */
@Composable
@ReadOnlyComposable
fun heightText(centimeters: Double): String = if (Units.isImperial) feetText(centimeters) else "${centimeters.localText(0)} cm"

/** «5'10"», al más cercano. */
fun feetText(centimeters: Double): String = (centimeters / Units.INCH).roundToInt().let { "${it / 12}'${it % 12}\"" }

/** Lo que se teclea de la altura en pies: «5'10"», «5.10», «510» o las pulgadas de golpe, «70». */
fun String.feetToCentimeters(): Double? {
    val parts = trim().split('\'', '.', ',', ' ', '"').filter { it.isNotBlank() }.map { it.toIntOrNull() ?: return null }
    val inches = when {
        parts.isEmpty() -> return null
        parts.size > 1 -> parts[0] * 12 + parts[1]
        parts[0] < 10 -> parts[0] * 12
        parts[0] >= 100 -> parts[0].toString().let { it.take(1).toInt() * 12 + it.drop(1).toInt() }
        else -> parts[0]
    }
    return (inches * Units.INCH * 10).roundToInt() / 10.0
}

/** Lo que se levanta en un ejercicio: su máximo o, con el propio peso, las repeticiones que saldrían. La cifra y su unidad. */
fun Lift.figure(locale: Locale, decimals: Int = 0): Pair<String, String> = reps?.let { it.toString() to "reps" } ?: (now.weightNumber(locale, decimals, grouping = true) to Units.weight)

fun Lift.told(locale: Locale, decimals: Int = 0): String = figure(locale, decimals).let { (number, unit) -> "$number $unit" }

fun StrengthPoint.told(locale: Locale): String = reps?.let { "$it reps" } ?: max.weightText(locale, 0, grouping = true)

@Composable
@ReadOnlyComposable
fun Lift.told(decimals: Int = 0): String = told(appLocale, decimals)
