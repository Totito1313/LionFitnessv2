package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.domain.model.Mark
import com.schwarckstudio.lionfitness.domain.model.Plans
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.domain.model.mark
import com.schwarckstudio.lionfitness.domain.model.toLook
import com.schwarckstudio.lionfitness.util.toLocalDate
import com.schwarckstudio.lionfitness.util.weekStart
import java.time.LocalDate
import java.time.YearMonth

/** Un día de la semana: lo que se hizo o, si no, lo que toca. Sin nada, se descansa. */
data class GlanceDay(val routine: RoutineLook?, val isDone: Boolean)

/** La última marca que se superó. */
data class GlanceRecord(val exercise: String, val mark: Mark, val work: BodyWork)

/** Lo que se ve de la app sin abrirla, en los widgets del teléfono y al mantener pulsado su ícono. */
data class PhoneGlance(
    val next: Upcoming<RoutineLook>? = null,
    /** De lunes a domingo. */
    val days: List<GlanceDay> = List(7) { GlanceDay(null, false) },
    val today: Int = 0,
    val workouts: Int = 0,
    /** Los que pide el plan; null si no se sigue ninguno. */
    val planned: Int? = null,
    val streak: Int = 0,
    val bestStreak: Int = 0,
    /** Si se entrenó en cada una de las últimas semanas, la de ahora al final. */
    val weeks: List<Boolean> = emptyList(),
    /** Los kilos de cada semana, la de ahora al final. */
    val kilos: List<Double> = emptyList(),
    /** Los de la semana pasada hasta este mismo día: con ellos se compara. */
    val kilosBefore: Double = 0.0,
    /** Cómo ha ido la fuerza, y cuánto ha cambiado, en porcentaje. */
    val strength: List<Double> = emptyList(),
    val strengthChange: Double? = null,
    /** Lo que se ha trabajado esta semana. */
    val work: BodyWork = BodyWork(),
    val date: LocalDate = LocalDate.ofEpochDay(0),
    /** Lo que se movió cada día de este mes, de 1 a 4. */
    val heat: Map<LocalDate, Int> = emptyMap(),
    /** Las series y los minutos de esta semana. */
    val sets: Int = 0,
    val minutes: Int = 0,
    val record: GlanceRecord? = null
) {
    /** Cuánto se lleva de más o de menos que la semana pasada a estas alturas, en porcentaje. */
    val kilosChange: Double? get() = if (kilosBefore <= 0 || kilos.isEmpty()) null else (kilos.last() / kilosBefore - 1) * 100
}

private const val WeeksShown = 8
private const val StreakShown = 12

/** Los días de los que se mira la fuerza, y en cuántos puntos se dibuja. */
private const val StrengthDays = 30L
private const val StrengthSteps = 8

fun glanceOf(plans: Plans, reports: List<WorkoutReport>, today: LocalDate): PhoneGlance {
    val monday = today.weekStart()
    val byDay = reports.groupBy { it.startTime.toLocalDate() }
    val week = plans.weekly.firstOrNull { it.isActive }?.week
    val days = (0..6).map { index ->
        // El día manda lo que se hizo en él; lo del plan que se cumplió otro día ya no falta
        val done = byDay[monday.plusDays(index.toLong())]?.maxByOrNull { it.workingSets }?.toLook()
        val planned = week?.days?.getOrNull(index)?.takeIf { week.done.getOrNull(index) != true }
        GlanceDay(done ?: planned, done != null)
    }
    val day = { report: WorkoutReport -> report.startTime.toLocalDate() }
    val ofWeek = reports.filter { day(it) >= monday }
    val lifts = liftsOf(reports, today.minusDays(StrengthDays), today)
    return PhoneGlance(
        plans.next, days, today.dayOfWeek.value - 1, days.count { it.isDone }, week?.days?.count { it != null }?.takeIf { it > 0 }, weekStreak(byDay.keys, today), bestStreak(byDay.keys),
        weeks = reports.sumByWeek(today, StreakShown, day) { 1.0 }.map { it > 0 },
        kilos = reports.sumByWeek(today, WeeksShown, day) { it.volumeKg }, kilosBefore = reports.sumLastWeekSoFar(today, day) { it.volumeKg },
        strength = strengthCurve(lifts, today.minusDays(StrengthDays), today, StrengthSteps), strengthChange = lifts.strengthChange(),
        work = reports.trainedIn(monday).total(), date = today, heat = dayHeat(byDay.filterKeys { YearMonth.from(it) == YearMonth.from(today) }, HeatBy.Volume),
        sets = ofWeek.sumOf { it.workingSets }, minutes = (ofWeek.sumOf { it.seconds } / 60).toInt(), record = reports.lastRecord()
    )
}

/** La marca más nueva, con el nombre corto del ejercicio: en un widget no hay sitio para el entero. */
private fun List<WorkoutReport>.lastRecord(): GlanceRecord? = filter { it.records.isNotEmpty() }.maxByOrNull { it.startTime }?.records?.first()?.let { made ->
    made.record?.mark?.let { GlanceRecord(shortName(made.name.orEmpty()), it, made.work) }
}
