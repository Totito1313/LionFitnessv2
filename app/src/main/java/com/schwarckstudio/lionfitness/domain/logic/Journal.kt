package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.entity.JournalEntryEntity
import com.schwarckstudio.lionfitness.data.model.PainArea
import com.schwarckstudio.lionfitness.domain.model.ExerciseReport
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.util.toLocalDate
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Un entreno y lo que se contó de él, o algo apuntado cualquier día ([report] null). */
data class JournalItem(val day: LocalDate, val report: WorkoutReport?, val entry: JournalEntryEntity?, val byExercise: List<JournalEntryEntity> = emptyList()) {
    val hasNote: Boolean get() = !entry?.note.isNullOrBlank() || byExercise.any { !it.note.isNullOrBlank() }
    val hurt: Boolean get() = (entry?.pain ?: 0) > 0 || byExercise.any { (it.pain ?: 0) > 0 }
}

/** Todo lo pasado, del más reciente al más antiguo. Los entrenos salen aunque no se contara nada de ellos. */
fun journalOf(reports: List<WorkoutReport>, entries: List<JournalEntryEntity>): List<JournalItem> {
    val bySession = entries.filter { it.sessionId != null }.groupBy { it.sessionId }
    val known = reports.map { it.id }.toSet()
    val workouts = reports.map { report ->
        val told = bySession[report.id].orEmpty()
        JournalItem(report.startTime.toLocalDate(), report, told.find { it.exerciseId == null }, told.filter { it.exerciseId != null })
    }
    // Lo que se contó de un entreno borrado se queda: es de la persona, no del entreno
    val loose = entries.filter { it.sessionId == null || it.sessionId !in known }.map { JournalItem(LocalDate.ofEpochDay(it.day), null, it) }
    return (workouts + loose).sortedWith(compareByDescending<JournalItem> { it.day }.thenByDescending { it.report?.startTime ?: it.entry?.updatedAt ?: 0L })
}

/** Cómo sienta un ejercicio, contando solo los días en que se dijo algo. */
data class ExerciseComfort(
    val exercise: ExerciseReport,
    /** Días en que se hizo y se contó cómo fue. */
    val told: Int,
    val hurt: Int,
    /** La peor molestia, del 1 al 4, y la última vez. */
    val worst: Int, val area: PainArea?, val lastHurt: LocalDate?,
    /** Cuántas veces se ha hecho, y contado, sin molestias desde entonces. */
    val fineSince: Int
) {
    val hurts: Boolean get() = hurt > 0 && fineSince < FINE_AGAIN

    private companion object {
        const val FINE_AGAIN = 3
    }
}

/** Los que han molestado, de lo más reciente a lo más antiguo, y luego los que sientan bien, de los más hechos a los menos. */
fun comfortOf(items: List<JournalItem>): List<ExerciseComfort> {
    // Del más antiguo al más reciente. Si no se dijo nada de molestias, no se puede decir que siente bien
    val told = items.filter { it.report != null && (it.entry?.pain != null || it.byExercise.any { entry -> entry.pain != null }) }.reversed()
    return told.flatMap { item -> item.report!!.exercises.filter { it.workingSets.isNotEmpty() }.map { exercise -> Triple(item, exercise, item.byExercise.find { it.exerciseId == exercise.exerciseId }) } }
        .groupBy { it.second.exerciseId }.values.map { times ->
            val bad = times.filter { (it.third?.pain ?: 0) > 0 }
            val last = bad.lastOrNull()
            ExerciseComfort(
                times.last().second, times.size, bad.size, bad.maxOfOrNull { it.third?.pain ?: 0 } ?: 0, last?.third?.painArea ?: last?.first?.entry?.painArea, last?.first?.day,
                fineSince = if (last == null) times.size else times.size - 1 - times.indexOf(last)
            )
        }.sortedWith(compareByDescending<ExerciseComfort> { it.hurts }.thenByDescending { it.lastHurt?.takeIf { _ -> it.hurts } }.thenByDescending { it.told })
}

/** Cómo se ha estado en los últimos [JournalSummary.DAYS] días, frente a los de antes. */
data class JournalSummary(
    val feeling: Double?, val feelingBefore: Double?, val energy: Double?,
    /** Del más antiguo al más reciente. */
    val feelings: List<Pair<LocalDate, Int>>,
    /** El entreno del que se sale mejor, si alguno se ha contado las veces suficientes. */
    val bestWorkout: String?,
    val told: Int
) {
    companion object {
        const val DAYS = 30L
        private const val ENOUGH = 2

        fun of(items: List<JournalItem>, today: LocalDate): JournalSummary {
            val from = today.minusDays(DAYS)
            val (now, older) = items.filter { it.entry != null }.partition { it.day > from }
            val before = older.filter { it.day > from.minusDays(DAYS) }
            val best = items.filter { it.report != null && it.entry?.feeling != null }.groupBy { it.report!!.name }.filterValues { it.size >= ENOUGH }
                .mapValues { (_, days) -> days.map { it.entry!!.feeling!! }.average() }
            return JournalSummary(
                now.mapNotNull { it.entry?.feeling }.averageOrNull(), before.mapNotNull { it.entry?.feeling }.averageOrNull(), now.mapNotNull { it.entry?.energy }.averageOrNull(),
                now.mapNotNull { item -> item.entry?.feeling?.let { item.day to it } }.reversed(),
                // Con uno solo no hay con qué comparar
                best.maxByOrNull { it.value }?.key.takeIf { best.size > 1 }, now.size
            )
        }
    }
}

private fun List<Int>.averageOrNull(): Double? = if (isEmpty()) null else average()

/** Una molestia que sigue: la última vez que se habló de ella dolía. */
data class OpenPain(val area: PainArea, val level: Int, val day: LocalDate, val exercises: List<String>)

/** Las molestias de los últimos [days] días de las que no se ha dicho que se pasaran. */
fun openPains(entries: List<JournalEntryEntity>, names: Map<String, String>, today: LocalDate, days: Int): List<OpenPain> {
    val recent = entries.filter { it.day > today.toEpochDay() - days }.sortedWith(compareBy({ it.day }, { it.updatedAt }))
    // Un día entero sin molestias cierra las de antes
    val clear = recent.filter { it.pain == 0 && it.exerciseId == null }.maxOfOrNull { it.day } ?: Long.MIN_VALUE
    return recent.filter { (it.pain ?: 0) > 0 && it.painArea != null && it.day > clear }.groupBy { it.painArea!! }.map { (area, told) ->
        val last = told.last()
        OpenPain(area, told.filter { it.day == last.day }.maxOf { it.pain!! }, LocalDate.ofEpochDay(last.day), told.mapNotNull { it.exerciseId?.let(names::get) }.distinct())
    }.sortedByDescending { it.level }
}

/** Días desde el último entreno; null si nunca se ha entrenado. */
fun daysAway(reports: List<WorkoutReport>, today: LocalDate): Int? =
    reports.maxOfOrNull { it.startTime }?.let { ChronoUnit.DAYS.between(it.toLocalDate(), today).toInt() }
