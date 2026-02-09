package com.schwarckstudio.lionfitness.data.local.model

/**
 * TrackingType defines how an exercise tracks progress.
 * 
 * This determines which input fields are shown for sets:
 * - STRENGTH: Weight (kg) + Reps
 * - CARDIO: Time (duration) + Distance (km/m)
 * - TIMER: Time (duration) only
 */
enum class TrackingType {
    /**
     * Standard strength training (weight lifting).
     * Tracks: Weight (kg) and Repetitions
     * Examples: Bench Press, Squat, Deadlift
     */
    STRENGTH,
    
    /**
     * Cardio exercises with distance tracking.
     * Tracks: Duration (time) and Distance (km or meters)
     * Examples: Running, Cycling, Swimming
     */
    CARDIO,
    
    /**
     * Time-based exercises without distance.
     * Tracks: Duration (time) only
     * Examples: Plank, Wall Sit, Stretching
     */
    TIMER;
    
    companion object {
        /**
         * Returns display name in Spanish.
         */
        fun TrackingType.displayName(): String = when (this) {
            STRENGTH -> "Fuerza"
            CARDIO -> "Cardio"
            TIMER -> "Tiempo"
        }
        
        /**
         * Default tracking type for exercises.
         */
        val DEFAULT = STRENGTH
    }
}
