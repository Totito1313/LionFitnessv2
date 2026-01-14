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
    }
}
