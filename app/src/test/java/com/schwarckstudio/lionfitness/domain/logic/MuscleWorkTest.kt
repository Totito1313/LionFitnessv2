package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.model.BodyZone
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.data.model.MuscleGroup
import com.schwarckstudio.lionfitness.data.model.MusclePart
import com.schwarckstudio.lionfitness.data.model.parts
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MuscleWorkTest {

    @Test
    fun `helpers count half a set and never repeat the main muscle`() {
        val bench = bodyWork("pectorals", secondary = listOf("triceps", "Shoulders", "chest", "algo raro")).muscles

        assertEquals(mapOf(Muscle.CHEST to 1f, Muscle.TRICEPS to 0.5f, Muscle.DELTS to 0.5f), bench)
    }

    @Test
    fun `an exercise that only names a group works the whole group`() {
        assertEquals(Muscle.entries.filter { it.group == MuscleGroup.LEGS }.toSet(), bodyWork("legs").muscles.keys)
        assertEquals(setOf(Muscle.QUADS), bodyWork("cuádriceps", "legs").muscles.keys)
        assertTrue(bodyWork("cardiovascular system", "cardio").isEmpty)
    }

    @Test
    fun `work adds up set by set, from most to least`() {
        val total = listOf(bodyWork("pectorals", secondary = listOf("triceps")) to 4, bodyWork("triceps") to 3).totalWork().muscles

        assertEquals(listOf(Muscle.TRICEPS to 5f, Muscle.CHEST to 4f), total.toList())
    }

    @Test
    fun `the parts decide how much a muscle counts`() {
        val incline = bodyWork("pectorals", secondary = listOf("triceps"), parts = "CHEST_UPPER ~CHEST_MIDDLE ~DELT_FRONT PARTE_RARA")

        assertEquals(mapOf(Muscle.CHEST to 1f, Muscle.DELTS to 0.5f), incline.muscles)
        assertEquals(mapOf(MusclePart.CHEST_UPPER to 1f, MusclePart.CHEST_MIDDLE to 0.5f, MusclePart.DELT_FRONT to 0.5f), incline.parts)
        assertEquals("CHEST_UPPER ~CHEST_MIDDLE ~DELT_FRONT", writeParts(incline.parts))
        assertNull(writeParts(emptyMap()))
    }

    @Test
    fun `without parts only an undivided muscle is exact and nothing is shared out`() {
        val own = bodyWork("chest", secondary = listOf("lats"))

        assertEquals(mapOf(MusclePart.LATISSIMUS to 0.5f), own.parts)
        assertEquals(mapOf(Muscle.CHEST to 1f), own.loose)
        val total = listOf(own to 4, bodyWork("chest", parts = "CHEST_LOWER") to 3).totalWork()
        assertEquals(7f, total.muscles[Muscle.CHEST])
        assertEquals(3f, total.parts[MusclePart.CHEST_LOWER])
        assertEquals(7f, total.shade(MusclePart.CHEST_LOWER))
        assertEquals(4f, total.shade(MusclePart.CHEST_UPPER))
    }

    @Test
    fun `a set never counts twice in its zone`() {
        val row = TrainedSets("row", "Remo", 0, 4, bodyWork("upper back", parts = "RHOMBOIDS TERES_MAJOR ~LATISSIMUS ~TRAPS_MIDDLE ~BICEPS_LONG"))
        val pulldown = TrainedSets("pulldown", "Jalón", 2, 3, bodyWork("lats", parts = "LATISSIMUS ~TERES_MAJOR"))
        val week = listOf(row, pulldown)

        assertEquals(mapOf(BodyZone.BACK to 7f, BodyZone.ARMS to 2f), week.workAt(BodyLevel.Zones))
        assertEquals(5f, week.setsFor(Muscle.LATS))
        assertEquals(5.5f, week.setsFor(Muscle.UPPER_BACK))
        assertEquals(5.5f, week.workAt(BodyLevel.Parts)[MusclePart.TERES_MAJOR])
        assertEquals(4f, week.workAt(BodyLevel.Parts)[MusclePart.RHOMBOIDS])
    }

    @Test
    fun `every part belongs to one muscle and every muscle to one zone`() {
        assertEquals(MusclePart.entries.toSet(), BodyZone.entries.flatMap { it.pieces }.toSet())
        assertEquals(MusclePart.entries.size, BodyZone.entries.sumOf { it.pieces.size })
        Muscle.entries.forEach { assertEquals(it.parts, it.pieces) }
        assertEquals(listOf(MusclePart.DELT_REAR), MusclePart.DELT_REAR.pieces)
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
