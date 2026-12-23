package com.schwarckstudio.lionfitness.ui.screens.muscles

import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSessionEntity
import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSetEntity
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.data.model.BodyForm
import com.schwarckstudio.lionfitness.data.model.Gender
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.data.model.MuscleGroup
import com.schwarckstudio.lionfitness.data.model.MusclePart
import com.schwarckstudio.lionfitness.domain.logic.BodyLevel
import com.schwarckstudio.lionfitness.domain.logic.BodyWork
import com.schwarckstudio.lionfitness.domain.logic.SetGoals
import com.schwarckstudio.lionfitness.domain.logic.bodyWork
import com.schwarckstudio.lionfitness.domain.logic.exercisesFor
import com.schwarckstudio.lionfitness.domain.logic.shades
import com.schwarckstudio.lionfitness.domain.model.ExerciseReport
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MuscleWeekTest {
    private val bench = bodyWork("pectorals", secondary = listOf("triceps"), parts = "CHEST_MIDDLE ~CHEST_UPPER ~TRICEPS_LATERAL")
    private val curl = bodyWork("biceps", parts = "BICEPS_LONG BICEPS_SHORT")

    /** Jueves 17: press, con una de calentamiento. Lunes 14: press y curl. Domingo 13: ya es la semana de antes. */
    private val reports = listOf(
        workout("Empuje", LocalDate.of(2026, 12, 17), exercise("bench", bench, 3, warmups = 1)),
        workout("Todo", LocalDate.of(2026, 12, 14), exercise("bench", bench, 2), exercise("curl", curl, 4)),
        workout("Tirón", LocalDate.of(2026, 12, 13), exercise("curl", curl, 9))
    )

    private fun week(today: LocalDate, back: Int) = weekOf(reports, today, back, SetGoals.read(null))

    @Test
    fun `a week goes from monday to sunday and leaves the warm-ups out`() {
        val state = week(LocalDate.of(2026, 12, 18), 0)

        assertEquals(LocalDate.of(2026, 12, 14), state.monday)
        assertEquals(4, state.today)
        assertEquals(listOf(0 to 2, 0 to 4, 3 to 3), state.sets.map { it.day to it.sets })
        assertEquals(listOf("Todo"), state.workouts[0])
        assertEquals(listOf("Empuje"), state.workouts[3])
        assertTrue(state.hasOlder)
        assertEquals(5f, state.progress.first { it.muscle == Muscle.CHEST }.sets)
    }

    @Test
    fun `a past week has no today and the first one has nothing older`() {
        val state = week(LocalDate.of(2026, 12, 21), 2)

        assertNull(state.today)
        assertEquals(9, state.sets.sumOf { it.sets })
        assertFalse(state.hasOlder)
        assertTrue("a week without workouts", week(LocalDate.of(2026, 12, 21), 0).sets.isEmpty())
    }

    @Test
    fun `an exercise adds its days and counts for what it does there`() {
        val sets = week(LocalDate.of(2026, 12, 18), 0).sets

        assertEquals(listOf("bench" to 5f, "curl" to 4f), sets.exercisesFor().map { it.exerciseId to it.counted })
        val triceps = sets.exercisesFor(Muscle.TRICEPS).single()
        assertEquals("five sets, half each", 5 to 2.5f, triceps.sets to triceps.counted)
    }

    @Test
    fun `the drawing has the shade of the level it shows`() {
        val sets = week(LocalDate.of(2026, 12, 18), 0).sets

        assertEquals(5f, sets.shades(BodyLevel.Muscles)[MusclePart.CHEST_LOWER])
        assertEquals(0f, sets.shades(BodyLevel.Parts)[MusclePart.CHEST_LOWER])
        assertEquals(2.5f, sets.shades(BodyLevel.Parts)[MusclePart.CHEST_UPPER])
        assertEquals("nothing is left without its shade", MusclePart.entries.toSet(), sets.shades(BodyLevel.Zones).keys)
    }

    @Test
    fun `the figure is the one chosen and otherwise the one in the profile`() {
        assertEquals(BodyForm.Female, BodyForm.of(null, Gender.FEMALE.value))
        assertEquals(BodyForm.Male, BodyForm.of(null, Gender.MALE.value))
        assertEquals("the choice wins", BodyForm.Male, BodyForm.of("Male", Gender.FEMALE.value))
        assertEquals("nothing answered", BodyForm.Male, BodyForm.of(null, null))
    }

    private fun workout(name: String, date: LocalDate, vararg exercises: ExerciseReport) = WorkoutReport(
        WorkoutSessionEntity(routineId = null, name = name, startTime = date.atTime(19, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli(), durationSeconds = 3600),
        exercises.toList()
    )

    private fun exercise(id: String, work: BodyWork, sets: Int, warmups: Int = 0) = ExerciseReport(
        id, id, MuscleGroup.CHEST, work, null, null, null,
        List(warmups + sets) { WorkoutSetEntity(sessionId = "w", exerciseId = id, setNumber = it + 1, weight = 50.0, reps = 8, type = if (it < warmups) SetType.WARMUP else SetType.NORMAL) }
    )
}
