package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.util.inLanguage

/** Una serie del levantamiento del día: qué parte del máximo de entrenamiento y cuántas repeticiones. En [isTop] se hacen todas las que salgan bien. */
data class CycleSet(val percent: Int, val reps: Int, val isTop: Boolean = false)

/** Un día del ciclo: su levantamiento y lo que lo acompaña. [day], de 0, lunes, a 6. */
enum class CycleDay(val day: Int, val lift: String, val kind: RoutineKind, private val es: String, private val en: String, val extras: List<ReadyLine>) {
    Press(0, "lf_standing_military_press", RoutineKind.Push, "Press militar", "Overhead press", listOf(ReadyLine("lf_chin_up", 3, 6..10, rest = 90), ReadyLine("lf_side_lateral_raise", 3, 12..15, rest = 60), ReadyLine("lf_barbell_curl", 3, 8..12, rest = 60))),
    Deadlift(1, "lf_barbell_deadlift", RoutineKind.Pull, "Peso muerto", "Deadlift", listOf(ReadyLine("lf_lying_leg_curls", 3, 10..12, rest = 75), ReadyLine("lf_hanging_leg_raise", 3, 8..12, rest = 60))),
    Bench(3, "lf_barbell_bench_press_medium_grip", RoutineKind.Push, "Press de banca", "Bench press", listOf(ReadyLine("lf_one_arm_dumbbell_row", 3, 8..10, rest = 75), ReadyLine("lf_triceps_pushdown", 3, 10..12, rest = 60), ReadyLine("lf_face_pull", 3, 12..15, rest = 60))),
    Squat(4, "lf_barbell_squat", RoutineKind.Legs, "Sentadilla", "Squat", listOf(ReadyLine("lf_leg_press", 3, 10..12, rest = 90), ReadyLine("lf_standing_calf_raises", 3, 12..15, rest = 60), ReadyLine("lf_cable_crunch", 3, 12..15, rest = 60)));

    val label: String get() = inLanguage(es, en)
}

/**
 * Cuatro semanas de fuerza por porcentajes, al estilo del 5/3/1 de Jim Wendler: cada semana menos repeticiones y más peso, la última serie a lo que dé y la cuarta,
 * de descarga. Al acabar se sube el máximo un poco y se repite.
 */
object StrengthCycle {
    const val WEEKS = 4

    /** Lo que se descansa entre las series pesadas. */
    const val REST = 180

    private val Main = listOf(
        listOf(CycleSet(65, 5), CycleSet(75, 5), CycleSet(85, 5, isTop = true)),
        listOf(CycleSet(70, 3), CycleSet(80, 3), CycleSet(90, 3, isTop = true)),
        listOf(CycleSet(75, 5), CycleSet(85, 3), CycleSet(95, 1, isTop = true)),
        listOf(CycleSet(40, 5), CycleSet(50, 5), CycleSet(60, 5))
    )

    /** Las series de la semana [week], de 1 a [WEEKS]. */
    fun setsOf(week: Int): List<CycleSet> = Main[(week - 1).coerceIn(0, WEEKS - 1)]

    /** En la de descarga se acompaña con menos. */
    fun extrasOf(day: CycleDay, week: Int): List<ReadyLine> = if (week < WEEKS) day.extras else day.extras.map { it.copy(sets = it.sets - 1) }

    /** Los ejercicios que lleva: hacen falta todos para poder armarlo. */
    val exercises: Set<String> get() = CycleDay.entries.flatMap { day -> listOf(day.lift) + day.extras.map { it.exerciseId } }.toSet()
}
