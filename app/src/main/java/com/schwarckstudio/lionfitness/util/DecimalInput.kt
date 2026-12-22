package com.schwarckstudio.lionfitness.util

/** Parses a number typed by the user, accepting both "72.5" and "72,5" (the Spanish keyboard types a comma). */
fun String.toDecimalOrNull(): Double? =
    trim().replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() }
