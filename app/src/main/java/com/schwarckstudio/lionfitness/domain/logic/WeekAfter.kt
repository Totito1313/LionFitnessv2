package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.util.toLocalDate
import com.schwarckstudio.lionfitness.util.weekStart

/** Cómo queda la semana de un músculo tras un entreno: lo que llevaba, lo que suma y a cuánto se quiere llegar. */
data class MuscleWeek(val muscle: Muscle, val before: Float, val added: Float, val goal: Int) {
    val total: Float get() = before + added
    val isMet: Boolean get() = total >= goal
    val share: Float get() = if (goal > 0) (total / goal).coerceAtMost(1f) else 1f
}

/** La semana del entreno [report], de lunes a domingo, músculo a músculo: primero lo que se acaba de trabajar. Lo que no se sigue no sale. */
fun weekAfter(report: WorkoutReport, reports: List<WorkoutReport>, goals: Map<Muscle, SetGoal>): List<MuscleWeek> {
    val monday = report.startTime.toLocalDate().weekStart()
    val before = reports.filter { it.id != report.id && it.startTime < report.startTime && it.startTime.toLocalDate() >= monday }.map { it.muscleWork to 1 }.totalWork().muscles
    val today = report.muscleWork.muscles
    return goals.filter { (muscle, goal) -> goal.isFollowed && ((before[muscle] ?: 0f) > 0f || (today[muscle] ?: 0f) > 0f) }
        .map { (muscle, goal) -> MuscleWeek(muscle, before[muscle] ?: 0f, today[muscle] ?: 0f, goal.from) }
        .sortedWith(compareByDescending<MuscleWeek> { it.added }.thenByDescending { it.total })
}
