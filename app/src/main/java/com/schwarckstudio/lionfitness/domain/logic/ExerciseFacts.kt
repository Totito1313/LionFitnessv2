package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.model.Gear
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.domain.model.Exercise
import com.schwarckstudio.lionfitness.domain.model.Mark
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.roundToInt
import kotlin.math.sqrt

/** Un día que se hizo un ejercicio, con las series que cuentan. */
data class ExerciseDay(val day: LocalDate, val marks: List<Mark>, val efforts: List<Float> = emptyList())

/** Lo que más se ha levantado en un margen de repeticiones, y cuándo. */
data class RepBest(val reps: IntRange, val mark: Mark, val day: LocalDate)

/** Los márgenes en que se mira: fuerza, algo más, volumen y resistencia. El último no tiene tope. */
private val RepRanges = listOf(1..2, 3..5, 6..8, 9..12, 13..Int.MAX_VALUE)

/** La mejor marca de cada margen, de menos a más repeticiones. Del mismo peso, la de más repeticiones; de iguales, la primera vez. */
fun bestByReps(days: List<ExerciseDay>): List<RepBest> {
    val all = days.sortedBy { it.day }.flatMap { day -> day.marks.filter { it.reps > 0 && it.weight > 0 }.map { day.day to it } }
    return RepRanges.mapNotNull { range -> all.filter { it.second.reps in range }.maxWithOrNull(compareBy({ it.second.weight }, { it.second.reps }, { -it.first.toEpochDay() }))?.let { (day, mark) -> RepBest(range, mark, day) } }
}

/** Todo lo hecho de un ejercicio, sumado. */
data class ExerciseTotals(
    val sets: Int, val reps: Int, val kilos: Double, val seconds: Int, val first: LocalDate,
    /** Cada cuántos días se hace; null si aún no hay para decirlo. */
    val everyDays: Int?,
    /** El esfuerzo medio, de lo que se apuntó. */
    val effort: Double?
)

/** Con menos días, decir cada cuánto se hace sería adivinar. */
private const val EnoughDays = 3

/** [load]: cómo se cuentan sus kilos. */
fun totalsOf(days: List<ExerciseDay>, load: LoadRule = LoadRule()): ExerciseTotals? {
    val done = days.filter { it.marks.isNotEmpty() }
    if (done.isEmpty()) return null
    val marks = done.flatMap { it.marks }
    val dates = done.map { it.day }.distinct().sorted()
    val efforts = done.flatMap { it.efforts }
    return ExerciseTotals(
        marks.size, marks.sumOf { it.reps }, marks.sumOf { load.volume(it, null) }, marks.sumOf { it.seconds ?: 0 }, dates.first(),
        if (dates.size < EnoughDays) null else (ChronoUnit.DAYS.between(dates.first(), dates.last()) / (dates.size - 1.0)).roundToInt().coerceAtLeast(1),
        efforts.takeIf { it.isNotEmpty() }?.average()
    )
}

/** Uno que trabaja casi lo mismo, y cuántas veces se ha hecho. */
data class SimilarExercise(val exercise: Exercise, val times: Int)

/** Menos parecido que esto ya es otro ejercicio. */
private const val LeastAlike = 0.7f

/** Del mismo material con dos basta: se busca otra forma de trabajar lo mismo, no la misma con otro nombre. */
private const val MostOfSameKit = 2

/** Hecho tantas veces, ya no cuenta más que se haga otra. */
private const val OftenEnough = 20

/** Los que trabajan lo mismo, del más parecido al que menos: primero los que se han hecho, los que se pueden hacer con lo que se tiene ([gear]) y los de toda la vida. */
fun similarTo(exercise: Exercise, all: List<Exercise>, times: Map<String, Int>, count: Int = 8, gear: Set<Gear> = emptySet()): List<SimilarExercise> {
    val main = exercise.mainMuscle ?: return emptyList()
    val kits = mutableMapOf<String, Int>()
    return all.asSequence().filter { it.id != exercise.id && it.sameAs == null && it.name != exercise.name && it.isStretch == exercise.isStretch && it.mainMuscle == main }
        .map { it to exercise.work.likeness(it.work) }.filter { it.second >= LeastAlike }
        .sortedByDescending { (other, alike) -> alike + (times[other.id]?.let { 0.2f + 0.3f * it.coerceAtMost(OftenEnough) / OftenEnough } ?: 0f) + (if (other.isStaple) 0.25f else 0f) + (if (Gear.of(other.equipment) in gear) 0.3f else 0f) + (if (other.compound == exercise.compound) 0.1f else 0f) + (if (other.isFavorite) 0.1f else 0f) }
        .filter { (other) -> (kits.merge(other.equipment, 1, Int::plus) ?: 0) <= MostOfSameKit }
        .take(count).map { SimilarExercise(it.first, times[it.first.id] ?: 0) }.toList()
}

/** De 0 a 1, cuánto se parece lo que trabajan dos ejercicios. */
private fun BodyWork.likeness(other: BodyWork): Float {
    val mine: Map<Muscle, Float> = muscles
    val dot = mine.entries.sumOf { (muscle, share) -> (share * (other.muscles[muscle] ?: 0f)).toDouble() }
    val size = sqrt(mine.values.sumOf { it * it.toDouble() }) * sqrt(other.muscles.values.sumOf { it * it.toDouble() })
    return if (size == 0.0) 0f else (dot / size).toFloat()
}
