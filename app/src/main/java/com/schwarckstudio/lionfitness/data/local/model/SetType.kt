package com.schwarckstudio.lionfitness.data.local.model

enum class SetType {
    NORMAL,
    WARMUP,
    DROP_SET,
    FAILURE,
    TABATA;

    fun toDisplayName(): String {
        return when (this) {
            NORMAL -> "Normal"
            WARMUP -> "Calentamiento"
            DROP_SET -> "Drop Set"
            FAILURE -> "Fallo"
            TABATA -> "Tabata"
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
        }
    }
}
