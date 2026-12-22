package com.schwarckstudio.lionfitness.util

import java.time.DayOfWeek
import java.time.format.TextStyle

/** Cómo se guarda cada día de un plan semanal, de lunes a domingo. */
val WEEK_DAY_CODES = listOf("L", "M", "X", "J", "V", "S", "D")

/** La inicial de cada día en pantalla. */
fun weekDayLetter(index: Int): String = inLanguage(WEEK_DAY_CODES[index], "MTWTFSS"[index].toString())

/** "Lunes" o "Monday"; el lunes es 0. */
fun weekDayName(index: Int): String =
    DayOfWeek.of(index + 1).getDisplayName(TextStyle.FULL_STANDALONE, AppLanguage.locale).replaceFirstChar { it.uppercase() }

/** De lo guardado a la posición del día (lunes = 0). Antes se guardaba el número, y se sigue leyendo. */
fun weekDayIndex(stored: String): Int? =
    WEEK_DAY_CODES.indexOf(stored.trim().uppercase()).takeIf { it >= 0 }
        ?: stored.trim().toIntOrNull()?.takeIf { it in WEEK_DAY_CODES.indices }
