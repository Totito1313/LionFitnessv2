package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.data.model.BodyZone
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.data.model.zone
import com.schwarckstudio.lionfitness.domain.model.ExerciseReport
import com.schwarckstudio.lionfitness.domain.model.Mark
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.domain.model.bestFirst
import com.schwarckstudio.lionfitness.domain.model.mark
import com.schwarckstudio.lionfitness.domain.usecase.BodyFacts
import com.schwarckstudio.lionfitness.ui.components.workouts.weekStreak
import com.schwarckstudio.lionfitness.util.inLanguage
import com.schwarckstudio.lionfitness.util.toLocalDate
import com.schwarckstudio.lionfitness.util.weekStart
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

/** De qué habla una tarjeta para compartir. El nombre se guarda: no se cambia. */
enum class ShareTopic {
    Workout, Exercise, Month, Progress, Muscles, Ranks, Gym
}

/** Los kilos que se comparan con algo: los de lo que se comparte, los de su mes o los de siempre. */
enum class CompareSpan { This, Month, Always }

/** Lo que se puede poner en el lienzo: cualquiera vale en cualquier tema. El nombre se guarda: no se cambia. */
enum class SharePiece(private val es: String, private val en: String) {
    Title("Título", "Title"),

    /** La cifra que más dice, en grande. */
    Total("Total", "Total"),
    Body("Cuerpo", "Body"),
    Sets("Series", "Sets"),
    Figures("Cifras", "Figures"),
    BodyRanks("Rangos", "Ranks"),
    Ranking("Ranking", "Ranking"),
    Radar("Radar", "Radar"),
    Exercises("Ejercicios", "Exercises"),
    Record("Récord", "Record"),
    Strength("Fuerza", "Strength"),
    Volume("Comparar", "Compare"),
    Calendar("Mes", "Month"),
    Streak("Racha", "Streak"),

    /** Es lo más personal que hay en la app: solo sale si se pide. */
    Weight("Peso", "Weight");

    val label: String get() = inLanguage(es, en)

    fun isIn(data: ShareData): Boolean = when (this) {
        Title, Figures -> true
        Total -> data.topic != ShareTopic.Ranks || data.board?.overall != null
        Body, Sets -> !data.work.isEmpty
        BodyRanks, Ranking -> data.board?.muscles?.isNotEmpty() == true
        Radar -> data.zones.count { it.value > 0f } >= RADAR_LEAST
        Exercises -> data.lines.isNotEmpty()
        Record -> data.records.isNotEmpty()
        Strength -> (data.lift?.points?.size ?: 0) > 1
        Volume -> HeavyThing.of(data.volumeKg) != null
        Calendar -> data.setsByDay.isNotEmpty()
        Streak -> data.streakWeeks > 0
        Weight -> data.weight != null
    }

    private companion object {
        /** Con una o dos zonas no hay figura, solo una raya. */
        const val RADAR_LEAST = 3
    }
}

/** Un ejercicio en una tarjeta: su mejor serie y, si se mira su fuerza, el máximo estimado y cuánto cambió. */
data class ShareLine(val exercise: ExerciseReport, val mark: Mark?, val max: Double? = null, val change: Double? = null, val isRecord: Boolean = false)

/** Todo lo que una tarjeta puede enseñar. */
data class ShareData(
    val topic: ShareTopic,
    /** El entrenamiento o el ejercicio; en los demás temas el título lo dice el tema. */
    val name: String?,
    val from: LocalDate,
    val to: LocalDate,
    val workouts: Int,
    val seconds: Long,
    val volumeKg: Double,
    val sets: Int,
    /** En porcentaje, frente a los mismos días del mes anterior; null si entonces no se entrenó. */
    val volumeChange: Double?,
    val lines: List<ShareLine>,
    val records: List<ShareLine>,
    val work: BodyWork,
    /** Cuánto de cada zona, de 0 a 1 respecto a la que más. En los rangos, respecto a León. */
    val zones: Map<BodyZone, Float>,
    val board: RankBoard?,
    val lift: Lift?,
    val strengthChange: Double?,
    /** Series de cada día del mes en el que acaba. */
    val setsByDay: Map<LocalDate, Int>,
    val streakWeeks: Int,
    val weight: Double?,
    val weightChange: Double?,
    /** El color propio de la rutina que se hizo, si es un entreno y lo tiene. */
    val ownColor: String? = null,
    /** Los kilos del mes entero y de siempre, para compararlos aunque se hable de un solo entreno. */
    val monthKg: Double = volumeKg,
    val allKg: Double = volumeKg
) {
    val month: YearMonth get() = YearMonth.from(to)

    /** Qué kilos se pueden comparar: solo los que no son los mismos. */
    val spans: List<CompareSpan>
        get() = when (topic) {
            ShareTopic.Workout -> CompareSpan.entries
            ShareTopic.Month, ShareTopic.Progress, ShareTopic.Muscles -> listOf(CompareSpan.This, CompareSpan.Always)
            ShareTopic.Exercise, ShareTopic.Ranks, ShareTopic.Gym -> listOf(CompareSpan.This)
        }

    fun kilosIn(span: CompareSpan): Double = when (span) {
        CompareSpan.This -> volumeKg
        CompareSpan.Month -> monthKg
        CompareSpan.Always -> allKg
    }
}

/** Los meses en los que se entrenó, del más reciente al más antiguo. */
fun monthsTrained(reports: List<WorkoutReport>): List<YearMonth> =
    reports.map { YearMonth.from(it.startTime.toLocalDate()) }.distinct().sortedDescending()

/** Cuánto se mira hacia atrás para decir cómo va la fuerza en un ejercicio o en general. */
private const val STRENGTH_DAYS = 90L

/**
 * Junta lo que puede enseñar una tarjeta. [id] concreta el tema: el entrenamiento, el ejercicio, el mes («2026-12») o el día
 * desde el que se mira. Null si no hay nada que enseñar.
 */
fun shareDataOf(topic: ShareTopic, id: String?, reports: List<WorkoutReport>, body: BodyFacts, today: LocalDate): ShareData? {
    val dated = reports.map { it.startTime.toLocalDate() to it }
    val first = dated.minOfOrNull { it.first } ?: return null
    val (from, to) = when (topic) {
        ShareTopic.Workout -> (dated.firstOrNull { it.second.id == id }?.first ?: return null).let { it to it }
        ShareTopic.Month -> (id?.let(YearMonth::parse) ?: monthsTrained(reports).first()).let { it.atDay(1) to minOf(it.atEndOfMonth(), today) }
        ShareTopic.Progress -> (id?.let(LocalDate::parse) ?: today.weekStart().minusWeeks(4)) to today
        ShareTopic.Muscles -> (id?.let(LocalDate::parse) ?: today.weekStart()).let { it to minOf(it.plusDays(6), today) }
        ShareTopic.Exercise, ShareTopic.Ranks, ShareTopic.Gym -> first to today
    }
    val inside = when (topic) {
        ShareTopic.Workout -> reports.filter { it.id == id }
        ShareTopic.Exercise -> reports.filter { report -> report.exercises.any { it.exerciseId == id } }
        else -> dated.filter { (day, _) -> day in from..to }.map { it.second }
    }
    if (inside.isEmpty()) return null

    val done = inside.flatMap { it.exercises }.filter { topic != ShareTopic.Exercise || it.exerciseId == id }
    val lifts = liftsOf(reports, if (topic == ShareTopic.Progress) from else to.minusDays(STRENGTH_DAYS), to)
    val lift = when (topic) {
        ShareTopic.Exercise -> liftsOf(reports, first, today).find { it.exercise.exerciseId == id }
        ShareTopic.Workout -> lifts.filter { lift -> done.any { it.exerciseId == lift.exercise.exerciseId } }.maxByOrNull { it.points.size }
        else -> lifts.maxByOrNull { it.change ?: Double.NEGATIVE_INFINITY }
    }
    val work = inside.map { it.muscleWork to 1 }.totalWork()
    val board = Ranks.boardOf(reports, body.form, today, body::weightOn)
    val month = YearMonth.from(to)
    val weights = body.series[BodyMetric.WEIGHT].orEmpty()
    return ShareData(
        topic = topic,
        name = when (topic) {
            ShareTopic.Workout -> inside.single().name
            ShareTopic.Exercise -> done.firstNotNullOfOrNull { it.name }
            else -> null
        },
        from = from, to = to,
        workouts = inside.size,
        seconds = inside.sumOf { it.seconds },
        volumeKg = done.sumOf { it.volumeKg },
        sets = done.sumOf { it.workingSets.size },
        volumeChange = if (topic == ShareTopic.Month) volumeChange(dated, from, to) else null,
        lines = when (topic) {
            ShareTopic.Workout -> done.map { ShareLine(it, it.best?.mark, isRecord = it.record != null) }.filter { it.mark != null }
            ShareTopic.Progress, ShareTopic.Gym -> lifts.map { ShareLine(it.exercise, null, it.now, it.change) }
            else -> done.bestLines()
        },
        records = done.mapNotNull { exercise -> exercise.record?.let { ShareLine(exercise, it.mark, isRecord = true) } }
            .groupBy { it.exercise.exerciseId }.map { (_, same) -> same.minWith(compareBy(bestFirst) { it.mark!! }) },
        work = work,
        zones = if (topic == ShareTopic.Ranks) board.zones() else work.zones(),
        board = board,
        lift = lift,
        strengthChange = lifts.strengthChange(),
        setsByDay = dated.filter { YearMonth.from(it.first) == month }.groupBy({ it.first }, { it.second.workingSets }).mapValues { it.value.sum() },
        streakWeeks = weekStreak(dated.map { it.first }.toSet(), today),
        weight = body.weightOn(to),
        weightChange = weights.weightOn(to)?.let { now -> weights.lastOrNull { it.day <= from.toEpochDay() }?.let { now - it.value } },
        ownColor = if (topic == ShareTopic.Workout) inside.single().ownColor else null,
        monthKg = dated.filter { YearMonth.from(it.first) == month }.sumOf { it.second.volumeKg },
        allKg = reports.sumOf { it.volumeKg }
    )
}

/** Los ejercicios que más se hicieron primero, cada uno con su mejor serie. */
private fun List<ExerciseReport>.bestLines(): List<ShareLine> =
    groupBy { it.exerciseId }.values.sortedByDescending { same -> same.sumOf { it.workingSets.size } }
        .mapNotNull { same ->
            same.filter { it.best != null }.minWithOrNull(compareBy(bestFirst) { it.best!!.mark })
                ?.let { ShareLine(it, it.best!!.mark, isRecord = same.any { one -> one.record != null }) }
        }

/** El mes en curso va por la mitad: se compara con los mismos días del anterior. */
private fun volumeChange(dated: List<Pair<LocalDate, WorkoutReport>>, from: LocalDate, to: LocalDate): Double? {
    fun volume(from: LocalDate, to: LocalDate) = dated.filter { it.first in from..to }.sumOf { it.second.volumeKg }
    val whole = to == YearMonth.from(to).atEndOfMonth()
    val beforeFrom = from.minusMonths(1)
    val before = volume(beforeFrom, if (whole) from.minusDays(1) else beforeFrom.plusDays(ChronoUnit.DAYS.between(from, to)).coerceAtMost(from.minusDays(1)))
    return if (before > 0) (volume(from, to) - before) / before * 100 else null
}

/** Las series de cada zona respecto a la que más tiene. */
fun BodyWork.zones(): Map<BodyZone, Float> {
    val sets = BodyZone.entries.associateWith { zone -> muscles.filterKeys { it.zone == zone }.values.sum() }
    val most = sets.values.max()
    return sets.mapValues { if (most > 0f) it.value / most else 0f }
}

/** La media de los rangos de cada zona, respecto a León. */
fun RankBoard?.zones(): Map<BodyZone, Float> = BodyZone.entries.associateWith { zone ->
    val ranked = this?.muscles.orEmpty().filter { it.muscle.zone == zone }
    // Hierro es un rango, no la falta de uno: también se ve en la figura
    if (ranked.isEmpty()) 0f else (ranked.map { it.score.position }.average().toFloat() + 1f) / Rank.entries.size
}
