package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.entity.BodyMeasurementEntity
import com.schwarckstudio.lionfitness.data.local.entity.JournalEntryEntity
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.domain.model.ExerciseReport
import com.schwarckstudio.lionfitness.domain.model.PlannedLine
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.domain.model.toLook
import com.schwarckstudio.lionfitness.util.Units
import com.schwarckstudio.lionfitness.util.poundsToKilos
import com.schwarckstudio.lionfitness.util.toLocalDate
import com.schwarckstudio.lionfitness.util.weekStart
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import kotlin.math.floor
import kotlin.math.roundToInt

/** Un entreno, por lo que duró. */
data class Stretch(val look: RoutineLook, val minutes: Int)

/** Lo que suele durar una rutina, y cada una de sus series con su descanso. */
data class RoutinePace(val look: RoutineLook, val minutes: Int, val secondsPerSet: Int)

/** Los kilos de esta semana y de la pasada, sumándose de lunes a domingo. [now] llega solo hasta hoy. */
data class Versus(val now: List<Double> = emptyList(), val before: List<Double> = emptyList(), val best: Double = 0.0) {
    val total: Double get() = now.lastOrNull() ?: 0.0
    val lastTotal: Double get() = before.lastOrNull() ?: 0.0
    /** Lo de la semana pasada a estas alturas. */
    val sameDay: Double get() = before.getOrNull(now.lastIndex) ?: 0.0
    val ahead: Double get() = total - sameDay
}

/** Lo más que se cargaba en un ejercicio hace unos meses y lo más que se carga ahora. */
data class ThenAndNow(val exercise: ExerciseReport, val before: Double, val now: Double)

/** El próximo peso redondo de un ejercicio. [passed]: los que ya se dejaron atrás. [around]: cuándo, si se sigue subiendo igual; null si no se puede decir. */
data class RoundNumber(val exercise: ExerciseReport, val now: Double, val goal: Double, val passed: List<Double>, val around: LocalDate?) {
    val missing: Double get() = goal - now
}

/** A qué hora se entrena. [usual], en minutos desde medianoche; [starts], cuántas veces en cada hora de cada día (lunes = 0). */
data class Hours(val usual: Int, val starts: Map<Pair<Int, Int>, Int>, val better: BetterTime? = null)

/** Cuánto más se levanta en una parte del día que en la otra, comparando cada rutina consigo misma. */
data class BetterTime(val isLate: Boolean, val percent: Int)

/** Lo primero que se carga en un entreno: la barra con sus discos, por lado. */
data class BarLoad(val line: PlannedLine, val kilos: Double, val plates: List<Double>)

data class TapeChange(val metric: BodyMetric, val now: Double, val change: Double, val since: LocalDate) {
    /** De la cintura y la cadera se celebra que bajen; de lo demás, que suba. */
    val isGood: Boolean get() = if (metric == BodyMetric.WAIST || metric == BodyMetric.HIPS) change < 0 else change > 0
}

/** Cómo se acabó un entreno, del 1 al 5. */
data class Mood(val look: RoutineLook, val level: Int, val day: LocalDate)

/** Cómo se suele acabar una rutina. */
data class RoutineMood(val look: RoutineLook, val average: Double)

data class Moods(val last: List<Mood> = emptyList(), val byRoutine: List<RoutineMood> = emptyList(), val note: String? = null, val noteDay: LocalDate? = null)

/** Cuántas series se dejaron al límite, con algo de sobra o fáciles, una semana. */
data class EffortWeek(val monday: LocalDate, val limit: Int, val good: Int, val easy: Int) {
    val total: Int get() = limit + good + easy
}

/** Este mes y el pasado, día a día y sumándose. */
data class MonthRace(val now: List<Double> = emptyList(), val before: List<Double> = emptyList(), val records: Int = 0, val recordsBefore: Int = 0) {
    val ahead: Double get() = (now.lastOrNull() ?: 0.0) - (before.getOrNull(now.lastIndex) ?: before.lastOrNull() ?: 0.0)
}

/** Lo que cuentan las variantes y los widgets nuevos que no estaba ya en [Insights]. Todo sale de los entrenos guardados. */
data class WorkoutFacts(
    val dayKilos: List<Double> = List(7) { 0.0 },
    /** Los entrenos de cada semana, de hace medio año a la de ahora. */
    val halfYear: List<Int> = emptyList(),
    /** La mejor racha de antes de la que se lleva; 0 si no hubo. */
    val streakBefore: Int = 0,
    /** Cuántas series se acabaron con 0, 1, 2, 3 y 4 o más repeticiones de sobra en el último mes. */
    val reserve: List<Int> = List(RESERVES) { 0 },
    val effortWeeks: List<EffortWeek> = emptyList(),
    val race: MonthRace = MonthRace(),
    /** Los de cada semana, en orden, la de ahora al final. */
    val timeWeeks: List<Pair<LocalDate, List<Stretch>>> = emptyList(),
    /** Lo que se entrena una semana normal, en minutos. */
    val usualWeek: Int = 0,
    val paces: List<RoutinePace> = emptyList(),
    val secondsPerSet: Int = 0,
    val since: Map<Muscle, Int> = emptyMap(),
    val versus: Versus = Versus(),
    val then: List<ThenAndNow> = emptyList(),
    val hours: Hours? = null,
    val balances: List<Balance> = emptyList()
)

private const val RESERVES = 5
private const val HALF_YEAR = 26
private const val WEEKS = 6
private const val MONTH = 30L

/** [reports], del más reciente al más antiguo. */
fun workoutFactsOf(reports: List<WorkoutReport>, today: LocalDate): WorkoutFacts {
    val day = { report: WorkoutReport -> report.startTime.toLocalDate() }
    val monday = today.weekStart()
    val lately = reports.filter { day(it) > today.minusDays(MONTH) }
    val timed = lately.filter { it.seconds > 0 && it.workingSets > 0 }
    return WorkoutFacts(
        dayKilos = reports.kilosOf(monday), halfYear = reports.sumByWeek(today, HALF_YEAR, day) { 1.0 }.map { it.toInt() }, streakBefore = streakBefore(reports.map(day).toSet(), today),
        reserve = lately.reserves().let { all -> List(RESERVES) { left -> all.count { it == left } } }, effortWeeks = effortWeeks(reports, today),
        race = monthRace(reports, today),
        timeWeeks = (WEEKS - 1L downTo 0L).map { monday.minusWeeks(it) }.map { week -> week to reports.filter { day(it).weekStart() == week && it.seconds > 0 }.sortedBy { it.startTime }.map { it.stretch() } },
        usualWeek = usualWeek(reports, today), paces = pacesOf(reports, today), secondsPerSet = if (timed.isEmpty()) 0 else (timed.sumOf { it.seconds } / timed.sumOf { it.workingSets }).toInt(),
        since = reports.lastTrained().mapValues { (_, last) -> ChronoUnit.DAYS.between(last, today).toInt() },
        versus = versusOf(reports, today), then = thenAndNow(reports, today), hours = hoursOf(reports, today), balances = balancesOf(reports, today)
    )
}

private fun WorkoutReport.stretch() = Stretch(toLook(), (seconds / 60.0).roundToInt())

/** Los kilos de cada día de una semana, de lunes a domingo. */
private fun List<WorkoutReport>.kilosOf(monday: LocalDate): List<Double> = (0L..6L).map { add -> filter { it.startTime.toLocalDate() == monday.plusDays(add) }.sumOf { it.volumeKg } }

private fun List<Double>.addedUp(): List<Double> = runningFold(0.0) { sum, one -> sum + one }.drop(1)

/** La mejor de las rachas que se acabaron antes de la de ahora. */
fun streakBefore(days: Set<LocalDate>, today: LocalDate): Int {
    val now = weekStreak(days, today)
    if (now == 0) return bestStreak(days)
    // La de ahora puede contar desde la semana pasada, si en esta aún no se ha entrenado
    val last = days.maxOf { it.weekStart() }
    return bestStreak(days.filter { it.weekStart() < last.minusWeeks(now - 1L) }.toSet())
}

/** Las repeticiones que quedaban al acabar cada serie en la que se anotó, de 0 a 4 o más. */
private fun List<WorkoutReport>.reserves(): List<Int> = flatMap { it.exercises }.flatMap { it.workingSets }.mapNotNull { it.rpe }.map { (10 - it).roundToInt().coerceIn(0, RESERVES - 1) }

/** Solo las semanas en las que se anotó el esfuerzo. */
fun effortWeeks(reports: List<WorkoutReport>, today: LocalDate): List<EffortWeek> = (WEEKS - 1L downTo 0L).map { today.weekStart().minusWeeks(it) }.map { week ->
    val left = reports.filter { it.startTime.toLocalDate().weekStart() == week }.reserves()
    EffortWeek(week, left.count { it == 0 }, left.count { it in 1..3 }, left.count { it > 3 })
}.filter { it.total > 0 }

fun monthRace(reports: List<WorkoutReport>, today: LocalDate): MonthRace {
    val month = YearMonth.from(today)
    val last = month.minusMonths(1)
    fun of(which: YearMonth, days: Int) = reports.filter { YearMonth.from(it.startTime.toLocalDate()) == which }.let { all ->
        (1..days).map { day -> all.filter { it.startTime.toLocalDate().dayOfMonth == day }.sumOf { it.volumeKg } }.addedUp()
    }
    fun records(which: YearMonth) = reports.filter { report -> report.startTime.toLocalDate().let { YearMonth.from(it) == which && it.dayOfMonth <= today.dayOfMonth } }.sumOf { it.records.size }
    return MonthRace(of(month, today.dayOfMonth), of(last, last.lengthOfMonth()), records(month), records(last))
}

/** La media de las últimas semanas enteras en las que se entrenó: la de ahora aún no ha terminado. */
fun usualWeek(reports: List<WorkoutReport>, today: LocalDate): Int =
    reports.sumByWeek(today, WEEKS + 1, { it.startTime.toLocalDate() }) { it.seconds / 60.0 }.dropLast(1).filter { it > 0 }.takeIf { it.isNotEmpty() }?.average()?.roundToInt() ?: 0

private const val PACE_DAYS = 60L
private const val PACES = 4

/** Las rutinas que más se hacen, con lo que suelen durar. Los entrenos libres no son una rutina. */
fun pacesOf(reports: List<WorkoutReport>, today: LocalDate): List<RoutinePace> =
    reports.filter { it.session.routineId != null && it.seconds > 0 && it.workingSets > 0 && it.startTime.toLocalDate() > today.minusDays(PACE_DAYS) }.groupBy { it.session.routineId }.values
        .sortedByDescending { it.size }.take(PACES).map { same -> RoutinePace(same.first().toLook(), (same.sumOf { it.seconds } / 60.0 / same.size).roundToInt(), (same.sumOf { it.seconds } / same.sumOf { it.workingSets }).toInt()) }

fun versusOf(reports: List<WorkoutReport>, today: LocalDate): Versus {
    val monday = today.weekStart()
    val best = reports.groupBy { it.startTime.toLocalDate().weekStart() }.filterKeys { it < monday }.values.maxOfOrNull { week -> week.sumOf { it.volumeKg } } ?: 0.0
    return Versus(reports.kilosOf(monday).take(today.dayOfWeek.value).addedUp(), reports.kilosOf(monday.minusWeeks(1)).addedUp(), best)
}

private const val THEN_DAYS = 90L
/** Alrededor de entonces: ese día exacto puede no haberse entrenado. */
private const val THEN_ROOM = 21L
private const val NOW_DAYS = 30L
private const val LIFTS = 4

private fun ExerciseReport.heaviest(): Double? = workingSets.filter { it.weight > 0 && it.reps > 0 }.maxOfOrNull { it.weight }

/** Lo más que se cargó en cada ejercicio, y el día: del más antiguo al más reciente. */
private fun heaviestByDay(reports: List<WorkoutReport>): Map<String, List<Triple<LocalDate, Double, ExerciseReport>>> =
    reports.flatMap { report -> report.exercises.filter { it.measure == Measure.WEIGHT }.mapNotNull { one -> one.heaviest()?.let { Triple(report.startTime.toLocalDate(), it, one) } } }
        .sortedBy { it.first }.groupBy { it.third.exerciseId }

/** Los ejercicios que más han subido en tres meses. Los que no se hacían entonces no tienen con qué compararse. */
fun thenAndNow(reports: List<WorkoutReport>, today: LocalDate): List<ThenAndNow> {
    val then = today.minusDays(THEN_DAYS)
    return heaviestByDay(reports).values.mapNotNull { days ->
        val before = days.filter { ChronoUnit.DAYS.between(it.first, then) in -THEN_ROOM..THEN_ROOM }.maxOfOrNull { it.second } ?: return@mapNotNull null
        val now = days.filter { it.first > today.minusDays(NOW_DAYS) }.maxOfOrNull { it.second } ?: return@mapNotNull null
        ThenAndNow(days.last().third, before, now).takeIf { now > before }
    }.sortedWith(compareByDescending<ThenAndNow> { it.exercise.exerciseId in Ranks.standards }.thenByDescending { it.now / it.before }).take(LIFTS)
}

private const val HEAVY_FROM = 40.0
private const val BIG_STEP = 20.0
private const val SMALL_STEP = 10.0
private const val PASSED = 3
/** Con menos días de por medio, lo que se sube en ellos no dice cuánto se subirá. */
private const val TREND_DAYS = 28L
/** Más lejos que esto, poner fecha sería inventarla. */
private const val FURTHEST_DAYS = 365

/** En libras, lo redondo es lo que sale con discos enteros: con uno de 45 por lado, 135. */
private val PlateGoals = listOf(45, 95, 135, 185, 225, 275, 315, 365, 405, 455, 495, 545, 585, 635, 675, 725, 765, 815, 855, 905, 1005).map { poundsToKilos(it.toDouble()) }

/** Lo que falta para los 60, los 80 o los 100 en los ejercicios de [barbells], los más cercanos primero. En libras, para las 135, las 185 o las 225. */
fun roundNumbers(reports: List<WorkoutReport>, barbells: Set<String>, today: LocalDate, pounds: Boolean = Units.isImperial): List<RoundNumber> =
    heaviestByDay(reports).filterKeys { it in barbells }.values.mapNotNull { days ->
        val now = days.filter { it.first > today.minusDays(NOW_DAYS) }.maxOfOrNull { it.second } ?: return@mapNotNull null
        val step = if (now >= HEAVY_FROM) BIG_STEP else SMALL_STEP
        val goal = if (pounds) PlateGoals.firstOrNull { it > now + 0.01 } ?: return@mapNotNull null else (floor(now / step) + 1) * step
        val from = days.first { it.first >= today.minusDays(THEN_DAYS) }
        val top = days.last { it.second == now }
        val passed = ChronoUnit.DAYS.between(from.first, top.first)
        val perDay = if (passed >= TREND_DAYS) (now - from.second) / passed else 0.0
        val left = if (perDay > 0) ((goal - now) / perDay).roundToInt().takeIf { it <= FURTHEST_DAYS } else null
        RoundNumber(days.last().third, now, goal, (if (pounds) PlateGoals.filter { it <= now }.takeLast(PASSED) else generateSequence(goal - step) { it - step }.takeWhile { it > 0 }.take(PASSED).toList().reversed()), left?.let { today.plusDays(it.toLong()) })
    }.sortedWith(compareByDescending<RoundNumber> { it.exercise.exerciseId in Ranks.standards }.thenBy { it.missing / it.goal }).take(LIFTS)

private const val HOURS_DAYS = 90L
private const val NOON = 14
/** Con menos entrenos en una de las dos partes del día no se compara. */
private const val HOURS_ENOUGH = 3
private const val NOTICED = 3
private const val MOST_AROUND = 60

fun hoursOf(reports: List<WorkoutReport>, today: LocalDate): Hours? {
    fun time(report: WorkoutReport): LocalTime = Instant.ofEpochMilli(report.startTime).atZone(ZoneId.systemDefault()).toLocalTime()
    val recent = reports.filter { it.startTime.toLocalDate() > today.minusDays(HOURS_DAYS) }
    if (recent.size < HOURS_ENOUGH) return null
    val minutes = recent.map { time(it).let { at -> at.hour * 60 + at.minute } }.sorted()
    // La mitad de los entrenos empiezan antes y la mitad después: uno de madrugada no la mueve
    val usual = minutes[minutes.size / 2].let { (it / 5.0).roundToInt() * 5 % (24 * 60) }
    val starts = recent.groupingBy { it.startTime.toLocalDate().dayOfWeek.value - 1 to time(it).hour }.eachCount()
    val compared = recent.filter { it.session.routineId != null && it.volumeKg > 0 }.groupBy { it.session.routineId }.values.flatMap { same ->
        val average = same.map { it.volumeKg }.average()
        same.map { (time(it).hour >= NOON) to it.volumeKg / average }
    }
    val (late, early) = compared.partition { it.first }
    val better = if (late.size < HOURS_ENOUGH || early.size < HOURS_ENOUGH) null else {
        val change = (late.map { it.second }.average() / early.map { it.second }.average() - 1) * 100
        val percent = (if (change >= 0) change else (1 / (1 + change / 100) - 1) * 100).roundToInt()
        BetterTime(change >= 0, percent).takeIf { percent in NOTICED..MOST_AROUND }
    }
    return Hours(usual, starts, better)
}

private const val TAPE_DAYS = 183L
private const val TAPE_APART = 14

/** Lo medido con cinta y cuánto ha cambiado en medio año; lo que más ha cambiado, primero. */
fun tapeChanges(series: Map<BodyMetric, List<BodyMeasurementEntity>>, today: LocalDate): List<TapeChange> = BodyMetric.PERIMETERS.mapNotNull { metric ->
    val all = series[metric].orEmpty().sortedBy { it.day }
    val last = all.lastOrNull() ?: return@mapNotNull null
    val first = all.firstOrNull { it.day >= today.minusDays(TAPE_DAYS).toEpochDay() } ?: return@mapNotNull null
    if (last.day - first.day < TAPE_APART) null else TapeChange(metric, last.value, last.value - first.value, LocalDate.ofEpochDay(first.day))
}.sortedWith(compareByDescending<TapeChange> { it.isGood }.thenByDescending { kotlin.math.abs(it.change / it.now) })

private const val MOODS_SHOWN = 8
private const val MOOD_ROUTINES = 4
/** Una vez no dice cómo se suele salir. */
private const val MOOD_TIMES = 2

/** Cómo se sale de entrenar, según lo que se apuntó en el Diario. */
fun moodsOf(reports: List<WorkoutReport>, entries: List<JournalEntryEntity>): Moods {
    val told = entries.filter { it.feeling != null && it.sessionId != null }.associateBy { it.sessionId }
    val felt = reports.mapNotNull { report -> told[report.id]?.feeling?.let { Triple(report, it, report.startTime.toLocalDate()) } }
    val note = entries.filter { !it.note.isNullOrBlank() }.maxByOrNull { it.day }
    return Moods(
        last = felt.take(MOODS_SHOWN).reversed().map { (report, level, day) -> Mood(report.toLook(), level, day) },
        byRoutine = felt.filter { it.first.session.routineId != null }.groupBy { it.first.session.routineId }.values.filter { it.size >= MOOD_TIMES }
            .map { same -> RoutineMood(same.first().first.toLook(), same.map { it.second }.average()) }.sortedByDescending { it.average }.take(MOOD_ROUTINES),
        note = note?.note?.trim(), noteDay = note?.let { LocalDate.ofEpochDay(it.day) }
    )
}
