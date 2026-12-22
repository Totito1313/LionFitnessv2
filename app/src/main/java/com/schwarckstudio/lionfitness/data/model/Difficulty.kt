package com.schwarckstudio.lionfitness.data.model

import com.schwarckstudio.lionfitness.util.inLanguage

enum class Difficulty(val value: Int, private val es: String, private val en: String) {
    BEGINNER(1, "Principiante", "Beginner"),
    INTERMEDIATE(2, "Intermedio", "Intermediate"),
    ADVANCED(3, "Avanzado", "Advanced");

    val label: String get() = inLanguage(es, en)

    companion object {
        fun fromValue(value: Int): Difficulty = entries.find { it.value == value } ?: INTERMEDIATE
    }
}
