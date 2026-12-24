package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.domain.model.Exercise
import com.schwarckstudio.lionfitness.domain.model.Mark
import com.schwarckstudio.lionfitness.domain.model.PlannedLine
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.domain.model.bestFirst
import com.schwarckstudio.lionfitness.domain.model.mark
import com.schwarckstudio.lionfitness.util.forSearch
import com.schwarckstudio.lionfitness.util.toLocalDate
import java.time.temporal.ChronoUnit

// Armar una rutina, una semana o un programa: qué se ofrece y cómo se completa. Lo que se propone sale siempre de lo que la persona tiene.

/** Un ejercicio que se puede poner y lo mejor de la última vez que se hizo; sin [last], nunca se ha hecho. */
data class ExerciseChoice(val exercise: Exercise, val last: Mark? = null, val daysAgo: Int = 0)

/** Lo que se ofrece al tocar un músculo: cómo va esta semana y con qué trabajarlo. */
data class MuscleChoices(val muscle: Muscle, val done: Float, val goal: SetGoal?, val options: List<ExerciseChoice>)

private const val MOST_CHOICES = 24

/** Lo último que se sabe de cada ejercicio hecho. */
private fun CoachFacts.lastTimes(): Map<String, ExerciseChoice> = buildMap {
    val known = exercises.associateBy { it.id }
    reports.sortedByDescending { it.startTime }.forEach { report ->
        report.exercises.forEach { done ->
            val exercise = known[done.exerciseId] ?: return@forEach
            val best = done.workingSets.map { it.mark }.minWithOrNull(bestFirst) ?: return@forEach
            if (done.exerciseId !in this) put(done.exerciseId, ExerciseChoice(exercise, best, ChronoUnit.DAYS.between(report.startTime.toLocalDate(), today).toInt()))
        }
    }
}

/** De lo que la persona ya hace, lo más reciente primero; luego los de siempre, y después los demás. */
private fun CoachFacts.ordered(all: List<Exercise>): List<ExerciseChoice> {
    val last = lastTimes()
    return all.map { last[it.id] ?: ExerciseChoice(it) }
        .sortedWith(compareBy<ExerciseChoice> { it.last == null }.thenBy { it.daysAgo }.thenBy { !it.exercise.isFavorite }.thenBy { !it.exercise.isStaple }.thenBy { it.exercise.compound != true }.thenBy { it.exercise.name })
}

/** Los que van de ese músculo. Los estiramientos no cuentan series y los repetidos del catálogo no salen dos veces. */
fun choicesFor(facts: CoachFacts, muscle: Muscle): MuscleChoices {
    val week = facts.reports.filter { it.startTime.toLocalDate() > facts.today.minusDays(7) }.map { it.muscleWork to 1 }.totalWork()
    val fits = facts.exercises.filter { it.sameAs == null && !it.isStretch && (it.work.muscles[muscle] ?: 0f) >= 1f }
    return MuscleChoices(muscle, week.muscles[muscle] ?: 0f, facts.goals[muscle]?.takeIf { it.isFollowed }, facts.ordered(fits).take(MOST_CHOICES))
}

/** Los que se llaman así, o lo último que se hizo mientras no se escribe nada. */
fun searchChoices(facts: CoachFacts, query: String, text: (Exercise) -> String): List<ExerciseChoice> {
    val words = query.forSearch().split(' ').filter { it.isNotBlank() }
    if (words.isEmpty()) return facts.lastTimes().values.sortedBy { it.daysAgo }.take(MOST_CHOICES)
    return facts.ordered(facts.exercises.filter { exercise -> exercise.sameAs == null && text(exercise).let { all -> words.all { it in all } } }).take(MOST_CHOICES)
}

/**
 * Un ejercicio con lo que se le pide. El peso no se inventa: sale de lo que la persona ya levanta, y si nunca lo hizo va sin peso.
 */
fun draftOf(
    exercise: Exercise, facts: CoachFacts, rules: LoadRules = LoadRules(), sets: Int = exercise.measure.usualSets, reps: IntRange? = DraftExercise.usualReps(exercise.measure),
    rest: Int = DraftExercise.USUAL_REST, seconds: Int? = null
): DraftExercise {
    val days = facts.reports.sortedBy { it.startTime }
        .flatMap { report -> report.exercises.filter { it.exerciseId == exercise.id && it.workingSets.isNotEmpty() }.map { LoadDay(report.startTime.toLocalDate(), it.sets) } }.takeLast(3)
    val load = if (exercise.measure == Measure.WEIGHT) nextLoad(days, reps, loadStep(exercise.equipment, facts.plates), facts.today, rules) else null
    return DraftExercise(exercise, sets, reps, load?.kilos, restSeconds = rest, seconds = seconds)
}

// La semana

/** Una rutina que se puede poner en un día: qué falta, cuál lo cubre mejor y dónde encaja. */
data class PlanStep(val muscle: Muscle, val routine: RoutineLook, val day: Int)

private fun RoutineLook.setsOf(muscle: Muscle): Float = exercises.sumOf { line: PlannedLine -> ((line.work.muscles[muscle] ?: 0f) * line.workingSets.size).toDouble() }.toFloat()

/** Solo las que van de él: que un ejercicio lo use de ayuda no es razón para proponer su rutina. */
private fun RoutineLook.mainSetsOf(muscle: Muscle): Float = exercises.filter { (it.work.muscles[muscle] ?: 0f) >= 1f }.sumOf { it.workingSets.size }.toFloat()

private fun weekGap(a: Int, b: Int): Int = kotlin.math.abs(a - b).let { minOf(it, 7 - it) }

/**
 * Lo siguiente que pondría en la semana [days], de lunes a domingo: la rutina que más series da de lo que falta, en el día libre más
 * lejos de los que ya trabajan lo mismo. Nunca dos días seguidos con los mismos músculos. Null si no falta nada, si no queda un día
 * que valga o si ninguna de [routines] ayuda.
 */
fun nextStep(days: List<List<RoutineLook>>, routines: List<RoutineLook>, goals: Map<Muscle, SetGoal>): PlanStep? {
    val placed = days.flatten()
    val left = goals.filterValues { it.isFollowed }.mapValues { (muscle, goal) -> goal.from - placed.sumOf { it.setsOf(muscle).toDouble() }.toFloat() }.filterValues { it >= 1f }
    fun gain(routine: RoutineLook) = left.entries.sumOf { (muscle, need) -> minOf(need, routine.mainSetsOf(muscle)).toDouble() }.toFloat()
    fun gapTo(day: Int, counts: (RoutineLook) -> Boolean) = days.indices.filter { at -> days[at].any(counts) }.minOfOrNull { weekGap(it, day) } ?: 7
    // Entre dos que dan lo mismo, antes la que aún no está
    return routines.filter { gain(it) >= 1f }.sortedByDescending { gain(it) - if (placed.any { other -> other.id == it.id }) 0.5f else 0f }.firstNotNullOfOrNull { routine ->
        val main = routine.mainMuscles.map { it.first }.toSet()
        fun rest(day: Int) = gapTo(day) { other -> other.mainMuscles.any { (muscle) -> muscle in main } }
        // Entre días igual de lejos, entre semana antes que el fin de semana, y cuanto antes
        val day = days.indices.filter { days[it].isEmpty() && rest(it) >= LEAST_REST }
            .sortedWith(compareByDescending<Int> { minOf(rest(it), ENOUGH_REST) }.thenByDescending { minOf(gapTo(it) { true }, LEAST_REST) }.thenBy { it > FRIDAY }.thenBy { it }).firstOrNull() ?: return@firstNotNullOfOrNull null
        PlanStep(left.entries.maxBy { (muscle, need) -> minOf(need, routine.mainSetsOf(muscle)) }.key, routine, day)
    }
}

/** Un día entre medias es lo mínimo; con dos ya se ha descansado de sobra. */
private const val LEAST_REST = 2
private const val ENOUGH_REST = 3
private const val FRIDAY = 4
private const val MOST_DAYS = 6

/** La semana completa hasta donde se puede con las rutinas que hay, dejando al menos un día libre. */
fun completeWeek(days: List<List<RoutineLook>>, routines: List<RoutineLook>, goals: Map<Muscle, SetGoal>): List<PlanStep> = buildList {
    var week = days
    while (week.count { it.isNotEmpty() } < MOST_DAYS) {
        val step = nextStep(week, routines, goals) ?: break
        add(step)
        week = week.mapIndexed { day, there -> if (day == step.day) there + step.routine else there }
    }
}

// El programa

/** Cuántas semanas lleva cada parte de un programa. */
data class ProgramShape(val base: Int, val goal: Int, val deload: Int) {
    val weeks: Int get() = base + goal + deload
}

/** Con menos semanas no hay sitio para una base, y con menos de seis no hace falta descargar. */
private const val SHORT_PROGRAM = 3
private const val LONG_PROGRAM = 6

/** Cómo repartir [weeks] semanas: primero una base, luego lo que se busca y, si es largo, una última suave. Con [plain], lo que se busca ya es la base. */
fun programShape(weeks: Int, plain: Boolean): ProgramShape {
    val deload = if (weeks >= LONG_PROGRAM) 1 else 0
    val rest = weeks - deload
    val base = if (plain || weeks < SHORT_PROGRAM) 0 else rest / 2
    return ProgramShape(base, rest - base, deload)
}
