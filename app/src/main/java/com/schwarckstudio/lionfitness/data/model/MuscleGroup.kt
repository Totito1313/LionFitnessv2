package com.schwarckstudio.lionfitness.data.model

enum class MuscleGroup(val id: String, val label: String) {
    CHEST("chest", "Pecho"),
    BACK("back", "Espalda"),
    LEGS("legs", "Piernas"),
    SHOULDERS("shoulders", "Hombros"),
    BICEPS("biceps", "Bíceps"),
    TRICEPS("triceps", "Tríceps"),
    ABS("abs", "Abdomen"),
    CARDIO("cardio", "Cardio"),
    FULL_BODY("full_body", "Cuerpo Completo"),
    OTHER("other", "Otro");

    companion object {
        fun fromId(id: String): MuscleGroup = entries.find { it.id == id } ?: OTHER

        fun parse(input: String?): MuscleGroup {
            if (input.isNullOrBlank()) return OTHER
            val normalized = input.trim().lowercase()
            
            // Check direct ID, Label, or Name match first
            entries.find { 
                it.id.equals(normalized, ignoreCase = true) || 
                it.label.equals(normalized, ignoreCase = true) ||
                it.name.equals(normalized, ignoreCase = true)
            }?.let { return it }

            return when {
                normalized in listOf("pecho", "chest", "pectorales", "pectoral", "pecs") -> CHEST
                normalized in listOf("espalda", "back", "dorsal", "dorsales", "lats", "lumbares", "trapecio", "trapecios") -> BACK
                normalized in listOf("pierna", "piernas", "legs", "leg", "cuádriceps", "cuadriceps", "quads", "femoral", "isquios", "hamstrings", "gemelos", "calves", "glúteos", "gluteos", "glutes") -> LEGS
                normalized in listOf("hombro", "hombros", "shoulders", "shoulder", "deltoides", "delts") -> SHOULDERS
                normalized in listOf("bíceps", "biceps", "brazos", "arms") -> BICEPS
                normalized in listOf("tríceps", "triceps") -> TRICEPS
                normalized in listOf("abdomen", "abs", "abdominales", "core", "cintura") -> ABS
                normalized in listOf("cardio", "aeróbico", "aerobico", "running", "cinta", "elíptica") -> CARDIO
                normalized in listOf("cuerpo completo", "full body", "full_body") -> FULL_BODY
                else -> OTHER
            }
        }
    }
}
