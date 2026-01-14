package com.schwarckstudio.lionfitness.data.model

enum class Difficulty(val value: Int, val label: String) {
    BEGINNER(1, "Principiante"),
    INTERMEDIATE(2, "Intermedio"),
    ADVANCED(3, "Avanzado");

    companion object {
        fun fromValue(value: Int): Difficulty = entries.find { it.value == value } ?: INTERMEDIATE
    }
}
