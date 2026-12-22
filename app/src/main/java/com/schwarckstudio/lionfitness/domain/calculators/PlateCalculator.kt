package com.schwarckstudio.lionfitness.domain.calculators

object PlateCalculator {
    /** Lo que pesan las barras: olímpica, femenina, EZ, corta y técnica, y el eje de una mancuerna de discos. */
    val BARS = listOf(20.0, 15.0, 10.0, 7.5, 5.0, 2.5)
    val PLATES = listOf(25.0, 20.0, 15.0, 10.0, 5.0, 2.5, 1.25)

    /**
     * Calculates the plates needed for one side of the bar.
     * @param targetWeight The total weight to achieve.
     * @param barWeight The weight of the bar (default 20kg).
     * @param availablePlates List of available plate weights per side.
     * @return List of plates for one side, sorted from heaviest to lightest.
     */
    fun calculatePlates(
        targetWeight: Double,
        barWeight: Double = 20.0,
        availablePlates: List<Double> = PLATES
    ): List<Double> {
        if (targetWeight <= barWeight) return emptyList()

        var remainingWeightPerSide = (targetWeight - barWeight) / 2
        val result = mutableListOf<Double>()
        
        // Sort available plates descending to use largest first
        val sortedPlates = availablePlates.sortedDescending()
        
        for (plate in sortedPlates) {
            while (remainingWeightPerSide >= plate) {
                result.add(plate)
                remainingWeightPerSide -= plate
                // Avoid floating point precision issues for small remainders
                remainingWeightPerSide = Math.round(remainingWeightPerSide * 100.0) / 100.0
            }
        }
        
        return result
    }
}
