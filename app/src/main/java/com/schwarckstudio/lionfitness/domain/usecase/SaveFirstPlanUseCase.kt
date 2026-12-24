package com.schwarckstudio.lionfitness.domain.usecase

import com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineEntity
import com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineRoutineCrossRef
import com.schwarckstudio.lionfitness.data.model.Difficulty
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import com.schwarckstudio.lionfitness.domain.logic.Experience
import com.schwarckstudio.lionfitness.domain.logic.FirstPlan
import com.schwarckstudio.lionfitness.util.WEEK_DAY_CODES
import java.util.UUID
import javax.inject.Inject

/** Lo que queda guardado de un plan: su semana y qué rutina toca cada día, de 0, lunes, a 6. */
data class SavedPlan(val weekId: String, val routines: Map<Int, String>)

/** Guarda la semana hecha en la bienvenida, con sus rutinas y sus colores, y la pone en marcha. */
class SaveFirstPlanUseCase @Inject constructor(private val routines: RoutinesRepository, private val saveDraft: SaveRoutineDraftUseCase) {
    suspend operator fun invoke(plan: FirstPlan): SavedPlan {
        val days = plan.sessions.associate { session ->
            val id = saveDraft(session.draft, byAi = false)
            routines.setRoutineColor(id, session.kind.tone.name)
            session.day to id
        }
        val week = blankWeek(UUID.randomUUID().toString())
        val level = when (plan.answers.experience) {
            Experience.New, Experience.UnderAYear -> Difficulty.BEGINNER
            Experience.Longer -> Difficulty.ADVANCED
            else -> Difficulty.INTERMEDIATE
        }
        routines.saveWeeklyRoutine(
            week.copy(name = plan.title, difficulty = level, totalTime = plan.minutes * 60_000L, setVolume = plan.sessions.sumOf { it.draft.sets }, daysPerWeek = days.size),
            days.map { (day, id) -> WeeklyRoutineRoutineCrossRef(weeklyRoutineId = week.id, routineId = id, dayOfWeek = WEEK_DAY_CODES[day], orderInDay = 0) }
        )
        routines.setWeeklyRoutineActive(week.id)
        return SavedPlan(week.id, days)
    }
}

/** Una semana sin nada todavía. */
fun blankWeek(id: String): WeeklyRoutineEntity {
    val now = System.currentTimeMillis()
    return WeeklyRoutineEntity(
        id = id,
        name = "",
        description = "",
        difficulty = Difficulty.INTERMEDIATE,
        muscleFocusStats = emptyMap(),
        totalTime = 0,
        compositionQuality = 0f,
        isActive = false,
        isAiCreated = false,
        setVolume = 0,
        isProgramExecution = false,
        isIndividualExecution = false,
        isSynced = false,
        aiAnalysis = "",
        executionCount = 0,
        userNotes = "",
        startDate = now,
        endDate = now + 7L * 24 * 60 * 60 * 1000,
        lastPerformed = null,
        recordsInRoutine = emptyList(),
        weightVolume = 0.0,
        dailyCalories = emptyMap(),
        weeklyBpm = emptyMap(),
        avgRir = 0f
    )
}
