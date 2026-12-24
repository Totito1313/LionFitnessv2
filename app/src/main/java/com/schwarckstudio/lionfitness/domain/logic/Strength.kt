package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSetEntity
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.domain.model.ExerciseReport
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.util.toLocalDate
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Repetición máxima estimada (Epley). Con una sola repetición es el propio peso. */
fun estimatedOneRepMax(weight: Double, reps: Int): Double = if (reps <= 1) weight else weight * (1 + reps / 30.0)

/** Con más repeticiones la fórmula se dispara: una serie de 25 cuenta como una de estas, que da de menos y nunca de más. */
const val MOST_REPS = 15

/** El mejor máximo estimado de ese día; null si ninguna serie dice nada de la fuerza. [body]: lo que se levanta del propio cuerpo. */
fun ExerciseReport.estimatedMax(body: Double = 0.0): Double? = strongestSet(body)?.maxWith(body)

/** La serie de la que sale ese máximo. */
fun ExerciseReport.strongestSet(body: Double = 0.0): WorkoutSetEntity? = workingSets.filter { it.weight + body > 0 && it.reps > 0 }.maxByOrNull { it.maxWith(body) }

private fun WorkoutSetEntity.maxWith(body: Double): Double = estimatedOneRepMax(weight + body, reps.coerceAtMost(MOST_REPS))

/** El mejor máximo estimado de un ejercicio, un día. */
data class StrengthPoint(val day: LocalDate, val max: Double)

/** Hacia dónde va un ejercicio. [New]: aún no hay con qué comparar. */
enum class LiftState { New, Rising, Steady, Stalled, Falling }

/** Cómo va la fuerza en un ejercicio dentro del periodo que se mira. */
data class Lift(
    /** La última vez que se hizo. */
    val exercise: ExerciseReport,
    /** De la más antigua a la más reciente, desde lo último de antes del periodo. */
    val points: List<StrengthPoint>,
    val now: Double,
    /** En porcentaje, frente a como se venía. */
    val change: Double?,
    val state: LiftState,
    /** Cuántas semanas hace de su mejor marca. */
    val weeksSinceBest: Int
)

/** Cuántas veces seguidas se juntan para decir cómo se está: un mal día no baja a nadie. */
private const val RECENT = 3

/** Desde qué cambio, en porcentaje, se dice que sube o que baja. */
private const val RISE = 1.0
private const val FALL = 3.0

/** Está parado si en estas semanas, y habiéndolo hecho estas veces, no ha mejorado su marca. */
private const val STALLED_WEEKS = 4
private const val STALLED_TIMES = 3

/** Los ejercicios con peso que se hicieron desde [from]: los que dan rango primero y, entre ellos, los que más se hacen. */
fun liftsOf(reports: List<WorkoutReport>, from: LocalDate, today: LocalDate): List<Lift> =
    reports.flatMap { report -> report.exercises.filter { it.measure == Measure.WEIGHT }.map { report.startTime.toLocalDate() to it } }
        .groupBy { (_, exercise) -> exercise.exerciseId }.values.mapNotNull { times ->
            val points = times.groupBy({ it.first }, { it.second })
                .mapNotNull { (day, same) -> same.mapNotNull { it.estimatedMax() }.maxOrNull()?.let { StrengthPoint(day, it) } }.sortedBy { it.day }
            liftOf(times.maxBy { it.first }.second, points, from, today)
        }
        .sortedWith(compareByDescending<Lift> { it.exercise.exerciseId in Ranks.standards }.thenByDescending { it.points.size }.thenByDescending { it.points.last().day })

/** [points], de la más antigua a la más reciente. Null si no se hizo en el periodo. */
internal fun liftOf(exercise: ExerciseReport, points: List<StrengthPoint>, from: LocalDate, today: LocalDate): Lift? {
    val (before, inside) = points.partition { it.day < from }
    if (inside.isEmpty()) return null
    // De dónde se venía: lo último de antes o, si se empezó dentro del periodo, la primera vez
    val base = before.takeLast(RECENT).maxOfOrNull { it.max } ?: inside.first().max
    val now = (if (before.isEmpty()) inside.drop(1) else inside).takeLast(RECENT).maxOfOrNull { it.max }
    val change = now?.let { (it - base) / base * 100 }
    val best = points.maxBy { it.max }
    val weeks = ChronoUnit.WEEKS.between(best.day, today).toInt()
    return Lift(
        exercise, before.takeLast(1) + inside, now ?: base, change,
        state = when {
            change == null -> LiftState.New
            change <= -FALL -> LiftState.Falling
            weeks >= STALLED_WEEKS && points.count { it.day > best.day } >= STALLED_TIMES -> LiftState.Stalled
            change >= RISE -> LiftState.Rising
            else -> LiftState.Steady
        },
        weeksSinceBest = weeks
    )
}

/** Cuánto cambió la fuerza de media, en porcentaje; null si ningún ejercicio tiene con qué compararse. */
fun List<Lift>.strengthChange(): Double? = mapNotNull { it.change }.takeIf { it.isNotEmpty() }?.average()

/**
 * Cómo ha ido la fuerza en conjunto, en [steps] momentos entre [from] y [to]: cada ejercicio cuenta por lo que ha cambiado desde su
 * primera marca, así subir de 20 a 22 vale lo mismo que de 100 a 110. Empieza en 100. Vacío con menos de dos marcas. En cada momento vale
 * la mejor de las últimas veces, igual que para decir cómo se está ahora: una semana de descarga no es haber perdido fuerza.
 */
fun strengthCurve(lifts: List<Lift>, from: LocalDate, to: LocalDate, steps: Int = 12): List<Double> {
    val told = lifts.filter { it.points.size > 1 }.ifEmpty { return emptyList() }
    val days = ChronoUnit.DAYS.between(from, to).coerceAtLeast(1)
    return (0 until steps).map { step ->
        val day = from.plusDays(days * step / (steps - 1))
        // Quien aún no había empezado un ejercicio está en su punto de partida: no baja ni sube la media
        told.map { lift -> (lift.points.filter { it.day <= day }.takeLast(RECENT).maxOfOrNull { it.max } ?: lift.points.first().max) / lift.points.first().max * 100 }.average()
    }
}
