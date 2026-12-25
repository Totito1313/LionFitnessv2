package com.schwarckstudio.lionfitness.domain.calculators

import com.schwarckstudio.lionfitness.util.Units
import com.schwarckstudio.lionfitness.util.poundsToKilos
import kotlin.math.abs
import kotlin.math.roundToInt

object PlateCalculator {
    /** Lo que pesan las barras: olímpica, femenina, EZ, corta y técnica, y el eje de una mancuerna de discos. */
    private val BARS_KG = listOf(20.0, 15.0, 10.0, 7.5, 5.0, 2.5)
    private val PLATES_KG = listOf(25.0, 20.0, 15.0, 10.0, 5.0, 2.5, 1.25)

    /** Las mismas donde se marcan en libras. */
    private val BARS_LB = listOf(45.0, 35.0, 25.0, 15.0, 10.0, 5.0).map(::poundsToKilos)
    private val PLATES_LB = listOf(45.0, 35.0, 25.0, 10.0, 5.0, 2.5, 1.25).map(::poundsToKilos)

    /** En kilos siempre, de las que hay donde se entrena. */
    val BARS: List<Double> get() = if (Units.isImperial) BARS_LB else BARS_KG
    val PLATES: List<Double> get() = if (Units.isImperial) PLATES_LB else PLATES_KG

    /** Lo guardado, si es de las de ahora: al cambiar de unidad no queda una barra de 20 kg entre discos de libras. */
    fun barOf(saved: Double?): Double = BARS.firstOrNull { saved != null && abs(it - saved) < 0.01 } ?: BARS.first()
    fun platesOf(saved: Collection<Double>?): Set<Double> = PLATES.filter { plate -> saved.orEmpty().any { abs(it - plate) < 0.01 } }.ifEmpty { PLATES }.toSet()

    /** Lo que se cuenta: ningún disco pesa menos ni a medias de esto. */
    private const val UNIT = 0.25

    /** Más no cabe en una barra. */
    private const val MOST_PER_SIDE = 500.0

    /**
     * Los discos que van a cada lado para llegar a [targetWeight] o lo más cerca que se pueda sin pasarse, del más pesado al más ligero.
     * De las formas de llegar, la que lleva menos discos: con de 25 y de 20, 40 por lado son dos de 20, no uno de 25.
     */
    fun calculatePlates(targetWeight: Double, barWeight: Double = BARS.first(), availablePlates: List<Double> = PLATES): List<Double> {
        // En lo que se marquen los discos salen cuartos justos, y se pueden contar con enteros
        val unit = Units.kilos
        val perSide = ((targetWeight - barWeight) / 2).coerceAtMost(MOST_PER_SIDE)
        val plates = availablePlates.filter { it >= UNIT * unit }.distinct().sortedDescending()
        if (perSide <= 0 || plates.isEmpty()) return emptyList()
        val target = (perSide / unit / UNIT + 1e-3).toInt()
        val sizes = plates.map { (it / unit / UNIT).roundToInt() }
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
