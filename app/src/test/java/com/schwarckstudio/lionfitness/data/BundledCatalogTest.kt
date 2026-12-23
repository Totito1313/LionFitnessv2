package com.schwarckstudio.lionfitness.data

import com.schwarckstudio.lionfitness.data.mapper.howMeasured
import com.schwarckstudio.lionfitness.data.mapper.work
import com.schwarckstudio.lionfitness.domain.logic.Ranks
import com.schwarckstudio.lionfitness.domain.logic.bodyWork
import com.schwarckstudio.lionfitness.domain.logic.writeParts
import com.schwarckstudio.lionfitness.data.model.Measure
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.schwarckstudio.lionfitness.data.local.BundledCatalog
import com.schwarckstudio.lionfitness.data.local.LionDatabase
import com.schwarckstudio.lionfitness.data.local.entity.ExerciseEntity
import com.schwarckstudio.lionfitness.data.model.MuscleGroup
import com.schwarckstudio.lionfitness.util.equipmentLabel
import com.schwarckstudio.lionfitness.util.levelLabel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = android.app.Application::class, sdk = [34], qualifiers = "es")
class BundledCatalogTest {

    private val db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), LionDatabase::class.java).allowMainThreadQueries().build()
    private val dao = db.exerciseDao()
    private val catalog = BundledCatalog(dao, ApplicationProvider.getApplicationContext())

    @After
    fun close() = db.close()

    @Test
    fun `every bundled exercise has a name, steps and labels the app knows`() = runTest {
        catalog.install("es")
        val all = dao.getExercises("es").first()

        assertTrue("solo hay ${all.size}", all.size > 150)
        all.forEach {
            assertTrue(it.id, it.name.isNotBlank() && it.instructions.isNotEmpty())
            assertTrue("${it.id}: ${it.target}", MuscleGroup.parse(it.target) != MuscleGroup.OTHER)
            it.secondaryMuscles.forEach { muscle -> assertTrue("${it.id}: $muscle", MuscleGroup.parse(muscle) != MuscleGroup.OTHER) }
            assertTrue("${it.id}: ${it.equipment}", equipmentLabel(it.equipment) != it.equipment.replaceFirstChar { c -> c.uppercase() } || it.equipment == "kettlebell")
            assertNotNull(it.id, levelLabel(it.difficulty))
        }
        val measures = all.associate { it.id to it.howMeasured }
        assertEquals(Measure.WEIGHT, measures["lf_barbell_squat"])
        assertEquals(Measure.BODYWEIGHT, measures["lf_pullups"])
        assertEquals(Measure.TIME, measures["lf_plank"])
        assertEquals(Measure.DISTANCE, measures["lf_running_outdoor"])
        assertEquals("nombres repetidos", all.size, all.map { it.name.lowercase() }.toSet().size)
    }

    @Test
    fun `every exercise that gives a rank is in the catalogue and works that muscle`() = runTest {
        catalog.install("es")
        val all = dao.getExercises("es").first().associateBy { it.id }
        Ranks.standards.forEach { (id, standard) -> assertTrue("$id: ${standard.muscle}", standard.muscle in all.getValue(id).work.muscles) }
    }

    @Test
    fun `every part is known and never counts more than its muscle`() = runTest {
        catalog.install("es")
        dao.getExercises("es").first().forEach { exercise ->
            val saved = exercise.parts.orEmpty()
            assertEquals(exercise.id, saved, writeParts(exercise.work.parts).orEmpty())
            // Con partes o sin ellas, un ejercicio trabaja los mismos músculos y lo mismo
            assertEquals(exercise.id, bodyWork(exercise.target, exercise.bodyPart, exercise.secondaryMuscles).muscles, exercise.work.muscles)
            assertTrue(exercise.id, exercise.work.loose.isEmpty())
        }
    }

    @Test
    fun `changing language renames the catalogue and keeps the person's notes and own exercises`() = runTest {
        catalog.install("es")
        val squat = dao.getExerciseById("lf_barbell_squat").first()!!
        assertEquals("Sentadilla con barra", squat.name)
        dao.upsertExercise(squat.copy(userNotes = "Talones firmes"))
        dao.upsertExercise(exercise("mio", "Mi ejercicio", "es").copy(isCustom = true))

        catalog.install("en")

        val renamed = dao.getExerciseById("lf_barbell_squat").first()!!
        assertEquals("Barbell Back Squat", renamed.name)
        assertEquals("Talones firmes", renamed.userNotes)
        assertTrue(dao.getExercises("en").first().any { it.id == "mio" })
    }

    @Test
    fun `the server catalogue goes after the bundled one and the person's own`() = runTest {
        catalog.install("es")
        val bundled = dao.getExercises("es").first().map { it.id }
        dao.refreshCatalog(listOf(exercise("0043", "Abdominal traducido por máquina", "es")))
        dao.upsertExercise(exercise("mio", "Zancada mía", "es").copy(isCustom = true))

        val list = dao.getExercises("es").first().map { it.id }
        assertEquals("0043", list.last())
        assertTrue(list.indexOf("mio") < list.indexOf("0043"))
        assertEquals(bundled, list - setOf("0043", "mio"))
        assertEquals(1, dao.getExerciseCount("es"))
    }

    private fun exercise(id: String, name: String, language: String) = ExerciseEntity(
        id = id, name = name, bodyPart = "upper legs", equipment = "barbell", target = "quads", gifUrl = null, secondaryMuscles = emptyList(),
        instructions = emptyList(), category = "strength", description = null, difficulty = "beginner", language = language
    )
}
