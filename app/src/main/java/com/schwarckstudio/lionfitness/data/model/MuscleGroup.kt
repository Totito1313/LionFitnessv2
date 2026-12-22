package com.schwarckstudio.lionfitness.data.model

import com.schwarckstudio.lionfitness.util.inLanguage

enum class MuscleGroup(val id: String, private val es: String, private val en: String) {
    CHEST("chest", "Pecho", "Chest"),
    BACK("back", "Espalda", "Back"),
    LEGS("legs", "Piernas", "Legs"),
    SHOULDERS("shoulders", "Hombros", "Shoulders"),
    BICEPS("biceps", "Bíceps", "Biceps"),
    TRICEPS("triceps", "Tríceps", "Triceps"),
    ABS("abs", "Abdomen", "Abs"),
    CARDIO("cardio", "Cardio", "Cardio"),
    FULL_BODY("full_body", "Cuerpo completo", "Full body"),
    OTHER("other", "Otro", "Other");

    val label: String get() = inLanguage(es, en)

    companion object {
        fun fromId(id: String): MuscleGroup = entries.find { it.id == id } ?: OTHER

        /** El grupo de un músculo del catálogo, en el idioma de la app. Si no se conoce, tal cual. */
        fun labelOf(input: String?): String =
            parse(input).takeIf { it != OTHER }?.label ?: input.orEmpty().replaceFirstChar { it.uppercase() }

        fun parse(input: String?): MuscleGroup {
            if (input.isNullOrBlank()) return OTHER
            val normalized = input.trim().lowercase()
            
            // Check direct ID, Label, or Name match first
            entries.find { 
                it.id.equals(normalized, ignoreCase = true) || 
                it.es.equals(normalized, ignoreCase = true) ||
                it.en.equals(normalized, ignoreCase = true) ||
                it.name.equals(normalized, ignoreCase = true)
            }?.let { return it }

            return when {
                normalized in listOf("pecho", "chest", "pectorales", "pectoral", "pectorals", "pecs", "serratus anterior") -> CHEST
                normalized in listOf("espalda", "back", "dorsal", "dorsales", "lats", "lumbares", "trapecio", "trapecios", "traps", "upper back", "lower back", "spine", "levator scapulae") -> BACK
                normalized in listOf("pierna", "piernas", "legs", "leg", "cuádriceps", "cuadriceps", "quads", "femoral", "isquios", "hamstrings", "gemelos", "calves", "glúteos", "gluteos", "glutes", "upper legs", "lower legs", "abductors", "adductors") -> LEGS
                normalized in listOf("hombro", "hombros", "shoulders", "shoulder", "deltoides", "delts") -> SHOULDERS
                normalized in listOf("bíceps", "biceps", "brazos", "arms", "upper arms", "forearms") -> BICEPS
                normalized in listOf("tríceps", "triceps") -> TRICEPS
                normalized in listOf("abdomen", "abs", "abdominales", "core", "cintura", "waist") -> ABS
                normalized in listOf("cardio", "aeróbico", "aerobico", "running", "cinta", "elíptica", "cardiovascular system") -> CARDIO
                normalized in listOf("cuerpo completo", "full body", "full_body") -> FULL_BODY
                else -> OTHER
            }
        }
    }
}
