package com.schwarckstudio.lionfitness.domain.usecase

import com.schwarckstudio.lionfitness.data.local.entity.RoutineSetEntity
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.domain.logic.bodyWork
import com.schwarckstudio.lionfitness.domain.logic.lifted
import com.schwarckstudio.lionfitness.domain.logic.workoutOn
import com.schwarckstudio.lionfitness.domain.model.PlannedLine
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.ui.components.routines.planText
import com.schwarckstudio.lionfitness.ui.components.routines.valueText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.util.Locale

class RoutineLookTest {

    private val spanish = Locale.forLanguageTag("es")
    private fun set(number: Int, type: SetType = SetType.NORMAL, min: Int = 0, max: Int? = null, kilos: Double? = null, seconds: Int? = null, meters: Double? = null) =
        RoutineSetEntity(routineId = "r", exerciseId = "e", setNumber = number, type = type, repsMin = min, repsMax = max, targetWeight = kilos, timeDuration = seconds, distance = meters)
    private fun line(target: String, vararg sets: RoutineSetEntity) = PlannedLine("e", "e", bodyWork(target), Measure.WEIGHT, sets.toList())

    @Test
    fun `the warm-up does not speak for the exercise`() {
        val bench = line("chest", set(1, SetType.WARMUP, 10, kilos = 50.0), set(2, min = 6, max = 8, kilos = 72.5), set(3, min = 6, max = 8, kilos = 72.5))
        assertEquals("72,5 × 6-8", bench.valueText(spanish))
        assertEquals("3 × 6-8, 72,5 kg", bench.planText(spanish))
        assertEquals(listOf(Muscle.CHEST to 2), RoutineLook("r", "Empuje", exercises = listOf(bench)).mainMuscles)
    }

    @Test
    fun `each exercise is told in what it is measured`() {
        assertEquals("3 × 8", line("lats", set(1, min = 8), set(2, min = 8), set(3, min = 8)).valueText(spanish))
        assertEquals("2 × 1:00", line("abs", set(1, seconds = 60), set(2, seconds = 60)).valueText(spanish))
        assertEquals("5 km", line("cardio", set(1, seconds = 1800, meters = 5000.0)).valueText(spanish))
        assertEquals("5 km, 30:00", line("cardio", set(1, seconds = 1800, meters = 5000.0)).planText(spanish))
        assertEquals("nothing asked, nothing said", "", line("abs", set(1)).valueText(spanish))
    }

    @Test
    fun `sets that change are told with their ends`() {
        fun wave(vararg sets: Triple<Int, Int, Double>) = line("chest", *sets.mapIndexed { at, (percent, reps, kilos) -> set(at + 1, min = reps, kilos = kilos).copy(percent = percent) }.toTypedArray())
        assertEquals("3 × 5, 65-85 %, 60-77,5 kg", wave(Triple(65, 5, 60.0), Triple(75, 5, 70.0), Triple(85, 5, 77.5)).planText(spanish))
        val heavy = wave(Triple(75, 5, 70.0), Triple(85, 3, 77.5), Triple(95, 1, 87.5))
        assertEquals("5/3/1, 75-95 %, 70-87,5 kg", heavy.planText(spanish))
        assertEquals("5/3/1", heavy.valueText(spanish))
        assertEquals("3 × 8, 60-70 kg", line("chest", set(1, min = 8, kilos = 60.0), set(2, min = 8, kilos = 65.0), set(3, min = 8, kilos = 70.0)).planText(spanish))
    }

    @Test
    fun `the last time is compared with the one before and never with nothing`() {
        val day = LocalDate.of(2026, 12, 21)
        val last = workoutOn(day, lifted("bench", 72.5, 8, sets = 2))
        val before = workoutOn(day.minusWeeks(1), lifted("bench", 70.0, 8, sets = 2))
        assertEquals(40.0, listOf(before, last).lastTime()!!.change!!, 0.01)
        assertEquals(day, listOf(before, last).lastTime()!!.day)
        assertNull(listOf(last).lastTime()!!.change)
        assertNull("a workout without weights has no kilos to compare", listOf(last, workoutOn(day.minusWeeks(1), lifted("plank", 0.0, 0))).lastTime()!!.change)
        assertNull(emptyList<com.schwarckstudio.lionfitness.domain.model.WorkoutReport>().lastTime())
    }
}
