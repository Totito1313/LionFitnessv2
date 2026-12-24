package com.schwarckstudio.lionfitness.domain.calculators

import kotlin.math.roundToInt

object PlateCalculator {
    /** Lo que pesan las barras: olímpica, femenina, EZ, corta y técnica, y el eje de una mancuerna de discos. */
    val BARS = listOf(20.0, 15.0, 10.0, 7.5, 5.0, 2.5)
    val PLATES = listOf(25.0, 20.0, 15.0, 10.0, 5.0, 2.5, 1.25)

    /** Lo que se cuenta: ningún disco pesa menos ni a medias de esto. */
    private const val UNIT = 0.25

    /** Más no cabe en una barra. */
    private const val MOST_PER_SIDE = 500.0

    /**
     * Los discos que van a cada lado para llegar a [targetWeight] o lo más cerca que se pueda sin pasarse, del más pesado al más ligero.
     * De las formas de llegar, la que lleva menos discos: con de 25 y de 20, 40 por lado son dos de 20, no uno de 25.
     */
    fun calculatePlates(targetWeight: Double, barWeight: Double = 20.0, availablePlates: List<Double> = PLATES): List<Double> {
        val perSide = ((targetWeight - barWeight) / 2).coerceAtMost(MOST_PER_SIDE)
        val plates = availablePlates.filter { it >= UNIT }.distinct().sortedDescending()
        if (perSide <= 0 || plates.isEmpty()) return emptyList()
        val target = (perSide / UNIT + 1e-6).toInt()
        val sizes = plates.map { (it / UNIT).roundToInt() }
        // Con cuántos discos se llega a cada peso, y cuál fue el último que se puso
        val count = IntArray(target + 1) { if (it == 0) 0 else Int.MAX_VALUE }
        val last = IntArray(target + 1) { -1 }
        for (kilos in 1..target) sizes.forEachIndexed { index, size ->
            val before = kilos - size
            if (before >= 0 && count[before] != Int.MAX_VALUE && count[before] + 1 < count[kilos]) {
                count[kilos] = count[before] + 1
                last[kilos] = index
            }
        }
        var left = (target downTo 0).first { count[it] != Int.MAX_VALUE }
        return buildList {
            while (left > 0) {
                add(plates[last[left]])
                left -= sizes[last[left]]
            }
        }.sortedDescending()
    }
}
