package com.schwarckstudio.lionfitness.watch

/** Los discos de un gimnasio cualquiera, en kilos. */
val DefaultPlates = listOf(25.0, 20.0, 15.0, 10.0, 5.0, 2.5, 1.25)

/** Lo que va a cada lado de la barra, y lo que no se puede poner con esos discos. */
data class PlatesPerSide(val plates: List<Double>, val missing: Double)

fun platesFor(total: Double, bar: Double, available: List<Double> = DefaultPlates): PlatesPerSide {
    var left = (total - bar) / 2
    if (left <= 0) return PlatesPerSide(emptyList(), 0.0)
    val chosen = mutableListOf<Double>()
    for (plate in available.sortedDescending()) while (plate > 0 && left + Crumb >= plate) {
        chosen += plate
        left -= plate
    }
    return PlatesPerSide(chosen, if (left < Crumb) 0.0 else left)
}

private const val Crumb = 0.001
