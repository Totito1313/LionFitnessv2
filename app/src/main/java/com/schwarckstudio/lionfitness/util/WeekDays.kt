package com.schwarckstudio.lionfitness.util

/** Cómo se guarda cada día de un plan semanal, de lunes a domingo. */
val WEEK_DAY_CODES = listOf("L", "M", "X", "J", "V", "S", "D")

/** De lo guardado a la posición del día (lunes = 0). Antes se guardaba el número, y se sigue leyendo. */
fun weekDayIndex(stored: String): Int? =
    WEEK_DAY_CODES.indexOf(stored.trim().uppercase()).takeIf { it >= 0 }
        ?: stored.trim().toIntOrNull()?.takeIf { it in WEEK_DAY_CODES.indices }
