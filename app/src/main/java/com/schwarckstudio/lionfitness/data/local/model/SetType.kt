package com.schwarckstudio.lionfitness.data.local.model

enum class SetType {
    NORMAL,
    WARMUP,
    DROP_SET,
    FAILURE,
    TABATA,
    // Nuevos tipos
    PARTIAL_REPS,
    MYO_REPS,
    FEEDER_SET,
    TOP_SET,
    BACK_OFF_SET;

    fun toDisplayName(): String {
        return when (this) {
            NORMAL -> "Normal"
            WARMUP -> "Calentamiento"
            DROP_SET -> "Drop Set"
            FAILURE -> "Fallo"
            TABATA -> "Tabata"
            PARTIAL_REPS -> "Parciales"
            MYO_REPS -> "Myo Reps"
            FEEDER_SET -> "Feeder"
            TOP_SET -> "Top Set"
            BACK_OFF_SET -> "Back-off"
        }
    }
    
    // Helper to get definition code (e.g. "W" for Warmup, "D" for DropSet) if needed for UI
    fun toShortCode(): String {
        return when (this) {
            NORMAL -> ""
            WARMUP -> "W"
            DROP_SET -> "D"
            FAILURE -> "F"
            TABATA -> "T"
            PARTIAL_REPS -> "P"
            MYO_REPS -> "M"
            FEEDER_SET -> "FS"
            TOP_SET -> "TS"
            BACK_OFF_SET -> "B"
        }
    }
}
