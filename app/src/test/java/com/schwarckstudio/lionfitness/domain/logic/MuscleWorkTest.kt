package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.data.model.MuscleGroup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MuscleWorkTest {

    @Test
    fun `helpers count half a set and never repeat the main muscle`() {
        val bench = musclesWorked("pectorals", secondary = listOf("triceps", "Shoulders", "chest", "algo raro"))

        assertEquals(mapOf(Muscle.CHEST to 1f, Muscle.TRICEPS to 0.5f, Muscle.DELTS to 0.5f), bench)
    }

    @Test
    fun `an exercise that only names a group works the whole group`() {
        assertEquals(Muscle.entries.filter { it.group == MuscleGroup.LEGS }.toSet(), musclesWorked("legs").keys)
        assertEquals(setOf(Muscle.QUADS), musclesWorked("cuádriceps", "legs").keys)
        assertTrue(musclesWorked("cardiovascular system", "cardio").isEmpty())
    }

    @Test
    fun `work adds up set by set, from most to least`() {
        val total = listOf(musclesWorked("pectorals", secondary = listOf("triceps")) to 4, musclesWorked("triceps") to 3).totalWork()

        assertEquals(listOf(Muscle.TRICEPS to 5f, Muscle.CHEST to 4f), total.toList())
    }

    @Test
    fun `catalogue names keep their group`() {
        mapOf(
            "quads" to MuscleGroup.LEGS, "Glúteos" to MuscleGroup.LEGS, "spine" to MuscleGroup.BACK, "traps" to MuscleGroup.BACK, "delts" to MuscleGroup.SHOULDERS,
            "forearms" to MuscleGroup.BICEPS, "upper arms" to MuscleGroup.BICEPS, "waist" to MuscleGroup.ABS, "Piernas" to MuscleGroup.LEGS, "Chest" to MuscleGroup.CHEST,
            "upper legs" to MuscleGroup.LEGS, "cardiovascular system" to MuscleGroup.CARDIO, "full body" to MuscleGroup.FULL_BODY, "nada" to MuscleGroup.OTHER
        ).forEach { (name, group) -> assertEquals(name, group, MuscleGroup.parse(name)) }
        assertNull(Muscle.parse("legs"))
    }
}
