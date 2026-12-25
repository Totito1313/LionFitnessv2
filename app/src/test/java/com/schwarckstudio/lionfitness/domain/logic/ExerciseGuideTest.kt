package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.domain.model.Exercise
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExerciseGuideTest {
    private fun exercise(id: String, name: String = id.replace('_', ' '), category: String = "strength", measure: Measure = Measure.WEIGHT, isCustom: Boolean = false) = Exercise(
        id = "lf_$id", name = name, bodyPart = "", equipment = "", target = "", gifUrl = null, secondaryMuscles = emptyList(), instructions = emptyList(), category = category, description = null, difficulty = "", language = "es",
        isCustom = isCustom, measure = measure
    )

    @Test
    fun `each movement gets its own advice`() {
        mapOf(
            "barbell_bench_press_medium_grip" to ExerciseGuide.Press, "machine_shoulder_military_press" to ExerciseGuide.Overhead, "handstand_push_ups" to ExerciseGuide.Overhead, "push_ups_close_triceps_position" to ExerciseGuide.PushUp,
            "leverage_iso_row" to ExerciseGuide.Row, "side_to_side_chins" to ExerciseGuide.VerticalPull, "machine_preacher_curls" to ExerciseGuide.Curl, "tricep_dumbbell_kickback" to ExerciseGuide.Triceps, "glute_kickback" to ExerciseGuide.HipThrust,
            "seated_leg_curl" to ExerciseGuide.LegCurl, "side_lying_leg_raise" to ExerciseGuide.HipSide, "hanging_leg_raise" to ExerciseGuide.LegRaise, "calf_press_on_the_leg_press_machine" to ExerciseGuide.Calf, "leg_press" to ExerciseGuide.LegPress,
            "kettlebell_thruster" to ExerciseGuide.Olympic, "split_squat_with_dumbbells" to ExerciseGuide.Lunge, "barbell_squat" to ExerciseGuide.Squat, "good_morning" to ExerciseGuide.Hinge
        ).forEach { (id, guide) -> assertEquals(id, guide, ExerciseGuide.of(exercise(id))) }
        assertEquals(ExerciseGuide.Stretch, ExerciseGuide.of(exercise("cobra_stretch", category = "stretching")))
        assertEquals(ExerciseGuide.Cardio, ExerciseGuide.of(exercise("running_treadmill", measure = Measure.DISTANCE)))
    }

    @Test
    fun `an own exercise is understood by its name and otherwise nothing is said`() {
        assertEquals(ExerciseGuide.Row, ExerciseGuide.of(exercise("x", "Remo raro", isCustom = true)))
        assertNull(ExerciseGuide.of(exercise("x", "Lo mío", isCustom = true)))
    }

    @Test
    fun `every guide says three mistakes`() = ExerciseGuide.entries.forEach { assertTrue(it.name, it.mistakes.size == 3) }
}
