package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.domain.manager.ActiveWorkoutState
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutExercise
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StickersTest {
    @Test
    fun `only our own stickers name an exercise`() {
        assertEquals("lf_barbell_squat", exerciseOf(EXERCISE_LINK + "lf_barbell_squat"))
        assertEquals("lf_barbell_squat", exerciseOf(EXERCISE_LINK + "lf_barbell_squat/"))
        listOf(null, "", EXERCISE_LINK, "https://otra.cosa/lf_barbell_squat", "lionfitness://share/x", EXERCISE_LINK + "a".repeat(200)).forEach { assertNull(it, exerciseOf(it)) }
    }

    @Test
    fun `passing by a machine never starts a workout by itself`() {
        val training = ActiveWorkoutState(isActive = true, exercises = listOf(ActiveWorkoutExercise("bench", "Bench")))
        assertEquals(listOf(StickerStep.Ask, StickerStep.Open, StickerStep.Add), listOf(stickerStep(ActiveWorkoutState(), "bench"), stickerStep(training, "bench"), stickerStep(training, "row")))
    }

    @Test
    fun `a tag that changes its number each time is not linked`() {
        assertTrue(isSteadyTag(byteArrayOf(4, 1, 2, 3, 4, 5, 6)))
        assertTrue(isSteadyTag(byteArrayOf(0x11, 2, 3, 4)))
        assertFalse(isSteadyTag(byteArrayOf(0x08, 2, 3, 4)))
        assertFalse(isSteadyTag(byteArrayOf()))
    }
}
