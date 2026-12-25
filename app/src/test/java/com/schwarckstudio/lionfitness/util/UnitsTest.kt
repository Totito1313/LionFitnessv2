package com.schwarckstudio.lionfitness.util

import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.domain.calculators.PlateCalculator
import com.schwarckstudio.lionfitness.domain.logic.loadStep
import com.schwarckstudio.lionfitness.domain.logic.loadable
import com.schwarckstudio.lionfitness.domain.model.Mark
import com.schwarckstudio.lionfitness.domain.model.Records
import java.util.Locale
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class UnitsTest {
    private val spanish = Locale.forLanguageTag("es")

    @Before
    fun pounds() = Units.use(true)

    @After
    fun kilos() = Units.use(false)

    @Test
    fun `what is typed in pounds reads back the same`() {
        for (pounds in 5..1000) assertEquals("$pounds", "$pounds", pounds.toString().toKilosOrNull()!!.weightNumber(Locale.US))
        assertEquals("2,5 lb", "2,5".toKilosOrNull()!!.weightText(spanish))
        assertEquals("a quarter keeps its two decimals", "1.25", 1.25.shownToKilos().weightNumber(Locale.US))
        assertEquals("kilos rarely land on whole pounds", "137.8 lb", 62.5.weightText(Locale.US))
    }

    @Test
    fun `the same pounds are never a record`() {
        val typed = "135".toKilosOrNull()!!
        val proposed = loadable(61.0, 5 * Units.POUND)
        assertEquals(typed, proposed, 0.0)
        assertNull(Records.find(Measure.WEIGHT, listOf(Mark(proposed, 5)), listOf(Mark(typed, 5))))
        assertNull(Records.find(Measure.WEIGHT, listOf(Mark(bar() + 2 * plate(45.0), 5)).map { it.copy(weight = it.weight.tidyKilos()) }, listOf(Mark(typed, 5))))
    }

    @Test
    fun `pound plates add up to pound weights`() {
        fun side(pounds: Double) = PlateCalculator.calculatePlates(pounds.shownToKilos()).map { it.weightNumber(Locale.US) }
        assertEquals(listOf("45"), side(135.0))
        assertEquals(listOf("45", "45", "2.5"), side(230.0))
        assertEquals(listOf("35", "10"), PlateCalculator.calculatePlates(135.0.shownToKilos(), availablePlates = listOf(35.0, 25.0, 10.0).map { it.shownToKilos() }).map { it.weightNumber(Locale.US) })
        assertEquals("the bar alone", emptyList<String>(), side(45.0))
        assertEquals(5.0, loadStep("barbell", PlateCalculator.PLATES.filter { it > 1 }).inShownWeight(), 0.001)
        assertEquals(5.0, loadStep("dumbbell", PlateCalculator.PLATES).inShownWeight(), 0.001)
    }

    @Test
    fun `a gym saved in kilos becomes the usual one in pounds`() {
        assertEquals("45", PlateCalculator.barOf(20.0).weightNumber(Locale.US))
        assertEquals("35", PlateCalculator.barOf(35.0.shownToKilos()).weightNumber(Locale.US))
        assertEquals(PlateCalculator.PLATES.toSet(), PlateCalculator.platesOf(listOf(25.0, 20.0)))
        Units.use(false)
        assertEquals(setOf(25.0, 20.0), PlateCalculator.platesOf(listOf(25.0, 20.0)))
        assertEquals(20.0, PlateCalculator.barOf(null), 0.0)
    }

    @Test
    fun `height is understood however it is typed`() {
        listOf("5'10\"", "5'10", "5.10", "5,10", "510", "70").forEach { assertEquals(it, 177.8, it.feetToCentimeters()!!, 0.01) }
        assertEquals(182.9, "6".feetToCentimeters()!!, 0.01)
        assertNull("alto".feetToCentimeters())
        assertNull("".feetToCentimeters())
        assertEquals("5'10\"", feetText(178.0))
        assertEquals("6'0\"", feetText(182.5))
    }

    @Test
    fun `body measures change unit and percentages do not`() {
        assertEquals("in", BodyMetric.WAIST.shownUnit)
        assertEquals(32.0, BodyMetric.WAIST.shown(BodyMetric.WAIST.stored(32.0)), 0.001)
        assertEquals(18.0, BodyMetric.FAT.stored(18.0), 0.0)
        assertEquals("lb", BodyMetric.WEIGHT.shownUnit)
    }

    private fun bar() = PlateCalculator.BARS.first()
    private fun plate(pounds: Double) = pounds.shownToKilos()
}
