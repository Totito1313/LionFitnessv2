package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.data.model.Gear
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutExercise
import com.schwarckstudio.lionfitness.util.tidyKilos
import kotlin.math.roundToInt

/** Una serie de calentamiento: cuánto y cuántas veces. */
data class WarmupStep(val kilos: Double, val reps: Int)

/** Con barra se empieza por ella sola y se sube en tres saltos, cada vez con menos repeticiones: que prepare sin cansar. */
private val WithBar = listOf(0.5 to 5, 0.7 to 3, 0.85 to 2)

/** En una máquina o con mancuernas no hay que aprender el recorrido: con dos basta. */
private val Others = listOf(0.5 to 10, 0.75 to 5)

/** Dos series más juntas que esto son la misma. */
private const val LEAST_JUMP = 0.1

/** Más cerca que esto del peso de trabajo ya no es calentar. */
private const val CLOSEST = 0.9

/**
 * Las series que llevan hasta [kilos], con pesos que se pueden poner con esa [bar] y esos [plates]. Vacío si el peso es tan poco que
 * no hace falta, o si no se sabe con qué se hace.
 */
fun warmupFor(kilos: Double, equipment: String?, bar: Double, plates: Collection<Double>): List<WarmupStep> {
    if (equipment == null || kilos <= 0) return emptyList()
    val gear = Gear.of(equipment)
    if (gear == Gear.Body || gear == Gear.Band || gear == Gear.Other) return emptyList()
    val step = loadStep(equipment, plates)
    val hasBar = gear == Gear.Barbell
    val floor = if (hasBar) bar else 0.0
    val wanted = if (hasBar) listOf(WarmupStep(bar, 10)) + WithBar.map { (share, reps) -> WarmupStep(kilos * share, reps) } else Others.map { (share, reps) -> WarmupStep(kilos * share, reps) }
    return wanted.map { it.copy(kilos = (floor + ((it.kilos - floor) / step).roundToInt().coerceAtLeast(0) * step).tidyKilos()) }
        .filter { it.kilos > 0 && it.kilos <= kilos * CLOSEST }
        .fold(emptyList()) { all, next -> if (all.isEmpty() || next.kilos >= all.last().kilos + kilos * LEAST_JUMP) all + next else all }
}

/**
 * Si a este ejercicio le vendría bien calentar: aún no se ha empezado, no lleva ya calentamiento y ningún otro ha trabajado antes sus
 * músculos. En una superserie no se propone: sus series van emparejadas con las del otro.
 */
fun wantsWarmup(exercises: List<ActiveWorkoutExercise>, current: ActiveWorkoutExercise): Boolean {
    if (current.measure != Measure.WEIGHT || current.supersetId != null || current.completedSets > 0 || current.sets.any { it.type == SetType.WARMUP }) return false
    val main = current.work.muscles.filterValues { it >= 1f }.keys
    return exercises.none { other -> other.exerciseId != current.exerciseId && other.completedSets > 0 && other.work.muscles.any { (muscle, share) -> share >= 1f && muscle in main } }
}
