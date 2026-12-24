package com.schwarckstudio.lionfitness.util

/** Parses a number typed by the user, accepting both "72.5" and "72,5" (the Spanish keyboard types a comma). */
fun String.toDecimalOrNull(): Double? =
    trim().replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() }

/** Lo más que se apunta en una serie. Por encima es un dedo de más, y una sola así estropearía todas las cuentas. */
const val MostKilos = 1500.0
const val MostReps = 999

fun String.toKilosOrNull(): Double? = toDecimalOrNull()?.coerceIn(0.0, MostKilos)
fun String.toRepsOrNull(): Int? = trim().toIntOrNull()?.coerceIn(0, MostReps)

private val Decimal = Regex("""\d{0,4}([.,]\d{0,2})?""")
private val Whole = Regex("""[\d:]{0,8}""")

/** Si lo tecleado aún puede ser una cifra de entrenar: hasta cuatro números y dos decimales, o un tiempo. Lo que no, ni se escribe. */
fun fitsFigure(text: String, hasDecimals: Boolean): Boolean = (if (hasDecimals) Decimal else Whole).matches(text)
