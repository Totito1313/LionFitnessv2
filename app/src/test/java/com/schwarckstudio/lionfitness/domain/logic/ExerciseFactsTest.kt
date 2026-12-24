package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.domain.model.Exercise
import com.schwarckstudio.lionfitness.domain.model.Mark
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExerciseFactsTest {
    private val monday = LocalDate.of(2026, 12, 7)
    private fun day(ago: Long, vararg marks: Pair<Double, Int>, efforts: List<Float> = emptyList()) = ExerciseDay(monday.plusDays(ago), marks.map { (weight, reps) -> Mark(weight, reps) }, efforts)
    private fun exercise(id: String, target: String, kit: String, helpers: List<String> = emptyList(), sameAs: String? = null) =
        Exercise(id, id, "", kit, target, null, helpers, emptyList(), "", null, "", "es", compound = true, sameAs = sameAs)

    @Test
    fun `the best of each range is the heaviest, and the first time it was done`() {
        val best = bestByReps(listOf(day(7, 100.0 to 5, 80.0 to 10), day(0, 100.0 to 5, 100.0 to 3, 120.0 to 1), day(14, 0.0 to 12, 90.0 to 0)))
        assertEquals(listOf(120.0 to 1, 100.0 to 5, 80.0 to 10), best.map { it.mark.weight to it.mark.reps })
        assertEquals("the one done first counts", monday, best[1].day)
        assertEquals(emptyList<RepBest>(), bestByReps(emptyList()))
    }

    @Test
    fun `totals add up what counts`() {
        val totals = totalsOf(listOf(day(0, 100.0 to 5, 100.0 to 5, efforts = listOf(8f)), day(4, 50.0 to 10, efforts = listOf(9f)), day(9, 50.0 to 10)))!!
        assertEquals(4, totals.sets)
        assertEquals(30, totals.reps)
        assertEquals(2000.0, totals.kilos, 0.0)
        assertEquals("three days in nine days", 5, totals.everyDays)
        assertEquals(8.5, totals.effort!!, 0.0)
        assertNull("two days say nothing yet", totalsOf(listOf(day(0, 1.0 to 1), day(7, 1.0 to 1)))!!.everyDays)
        assertNull(totalsOf(listOf(ExerciseDay(monday, emptyList()))))
    }

    @Test
    fun `similar ones work the same and are not all with the same kit`() {
        val bench = exercise("bench", "chest", "barbell", listOf("triceps"))
        val all = listOf(
            bench, exercise("incline", "chest", "barbell", listOf("triceps")), exercise("decline", "chest", "barbell", listOf("triceps")), exercise("floor", "chest", "barbell", listOf("triceps")),
            exercise("dumbbell", "chest", "dumbbell", listOf("triceps")), exercise("copy", "chest", "cable", listOf("triceps"), sameAs = "bench"), exercise("squat", "quads", "barbell", listOf("glutes"))
        )
        val similar = similarTo(bench, all, mapOf("dumbbell" to 4))
        assertEquals("what has been done goes first", SimilarExercise(all[4], 4), similar.first())
        assertEquals(2, similar.count { it.exercise.equipment == "barbell" })
        assertTrue(similar.none { it.exercise.id in setOf("bench", "copy", "squat") })
    }
}
