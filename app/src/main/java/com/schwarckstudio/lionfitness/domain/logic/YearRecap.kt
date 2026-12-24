package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.domain.model.ExerciseReport
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.util.toLocalDate
import com.schwarckstudio.lionfitness.util.weekStart
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Month
import java.time.MonthDay

/** Un año de entrenos, contado para celebrarlo. Todo sale de las series guardadas. */
data class YearRecap(
    val year: Int, val workouts: Int, val seconds: Long, val kilos: Double, val records: Int,
    /** Lo que pesó cada día frente al que más, de 1 a [HEAT_LEVELS]. */
    val days: Map<LocalDate, Int>,
    /** El mes con más entrenos, y cuántos. */
    val bestMonth: Pair<Month, Int>,
    /** El día de la semana en que más se vino, y cuántas veces. */
    val weekday: Pair<DayOfWeek, Int>,
    /** Las semanas seguidas más largas. */
    val streak: Int,
    /** El ejercicio con más series, y cuántas. */
    val favourite: Pair<ExerciseReport, Int>?,
    /** El que más ha subido desde que empezó el año. */
    val lift: Lift?,
    /** Los tres músculos con más series, y el cuerpo entero para dibujarlo. */
    val muscles: List<Pair<Muscle, Float>>, val work: BodyWork,
    /** El entreno en que más se levantó. */
    val hardest: WorkoutReport
) {
    val pages: List<YearPage>
        get() = YearPage.entries.filter { page ->
            when (page) {
                YearPage.Kilos -> kilos > 0
                YearPage.Exercise -> favourite != null
                YearPage.Lift -> (lift?.change ?: 0.0) > 0
                YearPage.Muscles -> muscles.isNotEmpty()
                YearPage.Streak -> streak > 1
                YearPage.Records -> records > 0
                else -> true
            }
        }
}

/** Las páginas, en su orden. Las que no tienen nada que contar no salen. */
enum class YearPage { Cover, Workouts, Kilos, Days, Exercise, Lift, Muscles, Streak, Records, End }

/** Con menos entrenos que esto, un resumen del año no dice nada que no se recuerde. */
private const val LEAST_WORKOUTS = 8

/** Desde cuándo sale, y hasta cuándo sigue a la vista ya en el año siguiente. */
private val Opens = MonthDay.of(Month.DECEMBER, 15)
private val Closes = MonthDay.of(Month.JANUARY, 15)

/** El año del que toca hablar hoy, o null si no es el momento. */
fun yearToCelebrate(today: LocalDate): Int? = MonthDay.from(today).let { if (it >= Opens) today.year else if (it <= Closes) today.year - 1 else null }

/** Los años que dan para contarse, del último al primero. */
fun yearsToTell(reports: List<WorkoutReport>): List<Int> = reports.groupingBy { it.startTime.toLocalDate().year }.eachCount().filterValues { it >= LEAST_WORKOUTS }.keys.sortedDescending()

/** Cuándo sale «Tu año» en Inicio: nunca, al acabar el año o siempre. En Progreso está todo el tiempo. */
enum class YearShown {
    Never, Season, Always;

    companion object {
        fun read(saved: String?): YearShown = entries.firstOrNull { it.name == saved } ?: Season
    }
}

/** El año que se enseña en Inicio, o null si no toca ninguno. */
fun yearToShow(shown: YearShown, reports: List<WorkoutReport>, today: LocalDate): Int? = when (shown) {
    YearShown.Never -> null
    YearShown.Season -> yearToCelebrate(today)
    YearShown.Always -> yearToCelebrate(today) ?: yearsToTell(reports).firstOrNull()
}

/** Null si ese año se entrenó poco. */
fun yearRecapOf(reports: List<WorkoutReport>, year: Int, today: LocalDate): YearRecap? {
    fun WorkoutReport.day() = startTime.toLocalDate()
    val mine = reports.filter { it.day().year == year }.takeIf { it.size >= LEAST_WORKOUTS } ?: return null
    val first = LocalDate.of(year, 1, 1)
    val last = minOf(today, first.plusYears(1).minusDays(1))
    val byDay = mine.groupBy { it.day() }.mapValues { (_, same) -> same.sumOf { it.volumeKg } }
    val most = byDay.values.max()
    val work = mine.map { it.muscleWork to 1 }.totalWork()
    val sets = mine.flatMap { it.exercises }.filter { it.workingSets.isNotEmpty() }.groupBy { it.exerciseId }
    return YearRecap(
        year, mine.size, mine.sumOf { it.seconds }, mine.sumOf { it.volumeKg }, mine.sumOf { it.records.size },
        byDay.mapValues { (_, kilos) -> if (most <= 0) HEAT_LEVELS else kotlin.math.ceil(kilos / most * HEAT_LEVELS).toInt().coerceIn(1, HEAT_LEVELS) },
        mine.groupingBy { it.day().month }.eachCount().maxWith(compareBy({ it.value }, { it.key })).toPair(),
        byDay.keys.groupingBy { it.dayOfWeek }.eachCount().maxWith(compareBy({ it.value }, { it.key })).toPair(),
        longestRun(byDay.keys.map { it.weekStart() }.distinct().sorted()),
        sets.maxByOrNull { (_, all) -> all.sumOf { it.workingSets.size } }?.let { (_, all) -> all.last() to all.sumOf { it.workingSets.size } },
        liftsOf(reports.filter { it.day() <= last }, first, last).filter { it.points.size > 1 }.maxByOrNull { it.change ?: 0.0 },
        work.muscles.entries.sortedByDescending { it.value }.take(3).map { it.toPair() }, work, mine.maxBy { it.volumeKg }
    )
}

/** Cuántas semanas seguidas hay en la tira más larga de [mondays], ya en orden. */
private fun longestRun(mondays: List<LocalDate>): Int {
    var best = 0
    var run = 0
    mondays.forEachIndexed { index, monday ->
        run = if (index > 0 && mondays[index - 1].plusWeeks(1) == monday) run + 1 else 1
        best = maxOf(best, run)
    }
    return best
}
