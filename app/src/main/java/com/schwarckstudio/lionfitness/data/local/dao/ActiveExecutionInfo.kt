package com.schwarckstudio.lionfitness.data.local.dao

/**
 * Data class para el resultado de la query findActiveExecutionForRoutine.
 * Contiene los IDs de las ejecuciones activas asociadas a una rutina.
 */
data class ActiveExecutionInfo(
    val weeklyExecutionId: String?,
    val programExecutionId: String?
)
