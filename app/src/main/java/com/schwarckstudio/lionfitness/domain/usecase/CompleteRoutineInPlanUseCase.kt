package com.schwarckstudio.lionfitness.domain.usecase

import com.schwarckstudio.lionfitness.data.local.entity.DailyRoutineCompletionEntity
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import java.util.Calendar
import java.util.UUID
import javax.inject.Inject

/**
 * UseCase que se invoca después de completar un entrenamiento para actualizar el progreso
 * de la rutina semanal y/o programa asociado.
 */
class CompleteRoutineInPlanUseCase @Inject constructor(
    private val routinesRepository: RoutinesRepository
) {
    /**
     * Registra la completación de una rutina dentro de un plan.
     * 
     * @param workoutSessionId ID de la sesión de entrenamiento completada
     * @param routineId ID de la rutina que se completó
     * @param weeklyExecutionId ID de la ejecución de rutina semanal activa (opcional)
     * @param programExecutionId ID de la ejecución de programa activa (opcional)
     */
    suspend operator fun invoke(
        workoutSessionId: String,
        routineId: String,
        weeklyExecutionId: String?,
        programExecutionId: String?
    ) {
        // 1. Determinar el día de la semana actual
        val dayOfWeek = getCurrentDayOfWeek()
        
        // 2. Si hay una ejecución semanal activa, registrar la completación
        if (weeklyExecutionId != null) {
            val completionId = UUID.randomUUID().toString()
            val completion = DailyRoutineCompletionEntity(
                id = completionId,
                executionId = weeklyExecutionId,
                dayOfWeek = dayOfWeek,
                routineId = routineId,
                workoutSessionId = workoutSessionId,
                completedAt = System.currentTimeMillis(),
                orderInDay = 0 // TODO: Calcular orden si múltiples rutinas por día
            )
            routinesRepository.insertDailyCompletion(completion)
        }
        
        // 3. Si es parte de un programa, actualizar el progreso del programa
        if (programExecutionId != null) {
            // El query ya incrementa totalRoutinesCompleted automáticamente
            // Aquí podríamos calcular la semana actual basándonos en la estructura del programa
            // Por ahora, solo actualizamos el día
            routinesRepository.updateProgramProgress(
                executionId = programExecutionId,
                week = 1, // TODO: Calcular semana actual basándose en las rutinas completadas
                day = dayOfWeek
            )
        }
        
        // TODO: Verificar si se completó toda la semana/programa para marcar como COMPLETED
    }
    
    /**
     * Obtiene el día de la semana actual en formato corto (L, M, X, J, V, S, D)
     */
    private fun getCurrentDayOfWeek(): String {
        val calendar = Calendar.getInstance()
        return when (calendar.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> "L"
            Calendar.TUESDAY -> "M"
            Calendar.WEDNESDAY -> "X"
            Calendar.THURSDAY -> "J"
            Calendar.FRIDAY -> "V"
            Calendar.SATURDAY -> "S"
            Calendar.SUNDAY -> "D"
            else -> "L"
        }
    }
}
