package com.schwarckstudio.lionfitness.util

/** Parses a number typed by the user, accepting both "72.5" and "72,5" (the Spanish keyboard types a comma). */
fun String.toDecimalOrNull(): Double? =
    trim().replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() }

/** 60.0 -> "60", 72.5 -> "72.5" */
fun Double.toInputText(): String =
    if (this % 1.0 == 0.0) toLong().toString() else toString()
