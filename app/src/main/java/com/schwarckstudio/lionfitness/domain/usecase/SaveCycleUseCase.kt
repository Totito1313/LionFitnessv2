package com.schwarckstudio.lionfitness.domain.usecase

import com.schwarckstudio.lionfitness.data.local.entity.ProgramEntity
import com.schwarckstudio.lionfitness.data.local.entity.ProgramWeeklyRoutineCrossRef
import com.schwarckstudio.lionfitness.data.local.entity.RoutineEntity
import com.schwarckstudio.lionfitness.data.local.entity.RoutineExerciseCrossRef
import com.schwarckstudio.lionfitness.data.local.entity.RoutineSetEntity
import com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineRoutineCrossRef
import com.schwarckstudio.lionfitness.data.local.model.RepsTargetType
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.data.model.Difficulty
import com.schwarckstudio.lionfitness.data.model.MuscleGroup
import com.schwarckstudio.lionfitness.data.repository.ExerciseRepository
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import com.schwarckstudio.lionfitness.domain.logic.CycleDay
import com.schwarckstudio.lionfitness.domain.logic.StrengthCycle
import com.schwarckstudio.lionfitness.util.WEEK_DAY_CODES
import com.schwarckstudio.lionfitness.util.inLanguage
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.flow.first

/** Arma el ciclo de fuerza: dieciséis rutinas en su carpeta, sus cuatro semanas y el programa. Devuelve cuál es. */
class SaveCycleUseCase @Inject constructor(private val routines: RoutinesRepository, private val exercises: ExerciseRepository) {
    /** [maxes]: el máximo de entrenamiento de cada levantamiento, en kilos, si se dijo. */
    suspend operator fun invoke(maxes: Map<CycleDay, Double>): String {
        val names = exercises.getAllExercises().first().associate { it.id to it.name }
        maxes.forEach { (day, kilos) -> exercises.setTrainingMax(day.lift, kilos) }
        val weeks = (1..StrengthCycle.WEEKS).map { week ->
            val title = inLanguage("$NAME, semana $week", "$NAME, week $week")
            val days = CycleDay.entries.map { day -> day to saveDay(day, week, names) }
            val weekly = blankWeek(UUID.randomUUID().toString())
            routines.saveWeeklyRoutine(
                weekly.copy(name = title, totalTime = CycleDay.entries.size * MINUTES * 60_000L, setVolume = CycleDay.entries.sumOf { day -> StrengthCycle.setsOf(week).size + StrengthCycle.extrasOf(day, week).sumOf { it.sets } }, daysPerWeek = days.size),
                days.map { (day, id) -> WeeklyRoutineRoutineCrossRef(weeklyRoutineId = weekly.id, routineId = id, dayOfWeek = WEEK_DAY_CODES[day.day], orderInDay = 0) }
            )
            weekly.id
        }
        val id = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        routines.saveProgram(
            ProgramEntity(
                id = id, name = inLanguage("Fuerza, ciclo $NAME", "Strength, $NAME cycle"), description = "", executionCount = 0, isActive = false, isAiCreated = false, isSynced = false, userNotes = "", aiAnalysis = "", compositionQuality = 0f,
                lastPerformed = null, startDate = now, endDate = now + StrengthCycle.WEEKS * 7L * 24 * 60 * 60 * 1000, difficulty = Difficulty.INTERMEDIATE, recordsInProgram = emptyList(), weightVolume = 0.0, setVolume = 0,
                weeklyCalories = emptyMap(), programBpm = emptyMap()
            ),
            weeks.mapIndexed { index, weekly ->
                val isLast = index == StrengthCycle.WEEKS - 1
                ProgramWeeklyRoutineCrossRef(
                    programId = id, weeklyRoutineId = weekly, weekNumber = index + 1, phaseNumber = if (isLast) 2 else 1, phaseName = if (isLast) inLanguage("Descarga", "Deload") else inLanguage("Subir", "Build up"),
                    phaseFocus = if (isLast) "Descarga / Recuperación" else "Fuerza"
                )
            }
        )
        return id
    }

    private suspend fun saveDay(day: CycleDay, week: Int, names: Map<String, String>): String {
        val id = UUID.randomUUID().toString()
        val main = StrengthCycle.setsOf(week)
        val extras = StrengthCycle.extrasOf(day, week)
        val lines = listOf(day.lift) + extras.map { it.exerciseId }
        routines.saveRoutine(
            RoutineEntity(
                id = id, name = inLanguage("${day.label}, semana $week", "${day.label}, week $week"), isAiCreated = false, isSynced = false, executionCount = 0, userNotes = "", folder = NAME, color = day.kind.name,
                description = lines.take(3).joinToString(", ") { names[it].orEmpty() }, muscleGroups = listOf(if (day.kind == com.schwarckstudio.lionfitness.domain.logic.RoutineKind.Legs) MuscleGroup.LEGS else MuscleGroup.OTHER), equipmentUsed = listOf("barbell"),
                lastPerformed = null, difficulty = Difficulty.INTERMEDIATE, recordsInRoutine = emptyList(), weightVolume = 0.0, setVolume = main.size + extras.sumOf { it.sets }, achievedRecords = emptyList(), caloriesBurned = 0, userBpm = 0,
                avgRir = 0f, activeDuration = 0, userDuration = 0, suggestedDuration = MINUTES * 60_000L
            ),
            lines.mapIndexed { order, exercise -> RoutineExerciseCrossRef(id, exercise, order, if (order == 0) main.size else extras[order - 1].sets, if (order == 0) "${main.last().reps}" else extras[order - 1].reps!!.let { "${it.first}-${it.last}" }) },
            main.mapIndexed { index, set ->
                RoutineSetEntity(routineId = id, exerciseId = day.lift, setNumber = index + 1, type = if (set.isTop) SetType.TOP_SET else SetType.NORMAL, repsMin = set.reps, restTimeSeconds = StrengthCycle.REST, percent = set.percent)
            } + extras.flatMap { line ->
                List(line.sets) { at -> RoutineSetEntity(routineId = id, exerciseId = line.exerciseId, setNumber = at + 1, repsType = RepsTargetType.RANGE, repsMin = line.reps!!.first, repsMax = line.reps.last, restTimeSeconds = line.rest) }
            }
        )
        return id
    }

    companion object {
        /** El nombre con el que se conoce este reparto de repeticiones. */
        const val NAME = "5/3/1"
        private const val MINUTES = 55
    }
}
