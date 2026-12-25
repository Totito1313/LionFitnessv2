package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.domain.model.Mark
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LoadRuleTest {

    private fun rule(id: String, equipment: String, measure: Measure = Measure.WEIGHT, name: String = "", saved: String? = null) = LoadRule.of(saved, id, name, equipment, measure)

    @Test
    fun `two dumbbells weigh twice what is written on one`() {
        assertEquals(2 * 20.0 * 10, rule("lf_dumbbell_bench_press", "dumbbell").volume(Mark(20.0, 10), null), 0.001)
        assertEquals(1, rule("lf_goblet_squat", "dumbbell").times)
        assertEquals(1, rule("lf_standing_dumbbell_triceps_extension", "dumbbell").times)
        assertEquals(1, rule("lf_barbell_squat", "barbell").times)
    }

    @Test
    fun `one arm at a time counts both sides once`() {
        val row = rule("lf_one_arm_dumbbell_row", "dumbbell")
        assertEquals(LoadRule(times = 1, isSided = true), row)
        assertEquals(30.0 * 8 * 2, row.volume(Mark(30.0, 8), null), 0.001)
        assertEquals(true, rule("0123", "cable", name = "Extensión de tríceps a una mano").isSided)
    }

    @Test
    fun `a pull up lifts the whole person, and the plate on top`() {
        val pullUp = rule("lf_pullups", "body weight", Measure.BODYWEIGHT)
        assertEquals(80.0 * 10, pullUp.volume(Mark(0.0, 10), 80.0), 0.001)
        assertEquals(90.0 * 5, pullUp.volume(Mark(10.0, 5), 80.0), 0.001)
        assertEquals(0.64 * 80 * 20, rule("lf_pushups", "body weight", Measure.BODYWEIGHT).volume(Mark(0.0, 20), 80.0), 0.01)
    }

    @Test
    fun `without the weight of the person nothing is made up`() {
        assertEquals(0.0, rule("lf_pullups", "body weight", Measure.BODYWEIGHT).volume(Mark(0.0, 10), null), 0.0)
        assertEquals(0.0, rule("x", "assisted").volume(Mark(30.0, 10), null), 0.0)
        assertEquals(0f, rule("lf_crunches", "body weight", Measure.BODYWEIGHT).body)
    }

    @Test
    fun `the help of a machine is taken away, never below nothing`() {
        val assisted = rule("0017", "assisted", Measure.BODYWEIGHT, "Dominadas asistidas")
        assertEquals((80.0 - 30) * 8, assisted.volume(Mark(30.0, 8), 80.0), 0.001)
        assertEquals(0.0, assisted.volume(Mark(100.0, 8), 80.0), 0.0)
    }

    @Test
    fun `what the person says wins, and it is read back as it was written`() {
        listOf(LoadRule(), LoadRule(2), LoadRule(1, isSided = true), LoadRule(body = 0.64f), LoadRule(body = 1f, isHelp = true)).forEach { assertEquals(it, LoadRule.read(it.write())) }
        assertEquals(1, rule("lf_dumbbell_bench_press", "dumbbell", saved = "1").times)
        assertNull(LoadRule.read("raro"))
    }

    @Test
    fun `the weight of a day is the last one measured before it`() {
        val weights = BodyWeights(mapOf(100L to 80.0, 110L to 78.0))
        assertEquals(listOf(80.0, 80.0, 80.0, 78.0, 78.0), listOf(90L, 100L, 109L, 110L, 500L).map(weights::on))
        assertEquals(75.0, BodyWeights(emptyMap(), usual = 75.0).on(3)!!, 0.0)
        assertNull(BodyWeights(emptyMap()).on(3))
    }
}
