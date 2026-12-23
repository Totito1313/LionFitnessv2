package com.schwarckstudio.lionfitness.data.model

enum class ExecutionStatus {
    ACTIVE,
    COMPLETED,

    /** Se dejó a medias para seguir más tarde por la misma semana. */
    PAUSED,
    CANCELLED
}
