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

            Muscle.parse(normalized)?.let { return it.group }

            return when (normalized) {
                "pectoral" -> CHEST
                "espalda", "back" -> BACK
                "pierna", "piernas", "legs", "leg", "upper legs", "lower legs" -> LEGS
                "hombro", "shoulder" -> SHOULDERS
                "brazos", "arms", "upper arms" -> BICEPS
                "aeróbico", "aerobico", "running", "cinta", "elíptica", "cardiovascular system", "sistema cardiovascular" -> CARDIO
                "cuerpo completo", "full body", "full_body" -> FULL_BODY
                else -> OTHER
            }
        }
    }
}
