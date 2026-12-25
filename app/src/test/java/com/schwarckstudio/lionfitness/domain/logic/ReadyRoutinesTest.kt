package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.domain.model.Exercise
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.domain.model.toLook
import java.io.File
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReadyRoutinesTest {
    private val catalog = Json.parseToJsonElement(File("src/main/assets/exercises.json").readText()).jsonArray.map { it.jsonObject }.map { one ->
        fun text(name: String) = one[name]?.jsonPrimitive?.contentOrNull.orEmpty()
        Exercise(
            text("id"), text("es"), text("bodyPart"), text("equipment"), text("target"), null, emptyList(), emptyList(), text("category"), null, text("difficulty"), "es",
            measure = Measure.valueOf(text("measure")), parts = text("parts"), compound = one["compound"]?.jsonPrimitive?.booleanOrNull
        )
    }

    private fun facts(reports: List<WorkoutReport> = emptyList(), exercises: List<Exercise> = catalog) =
        CoachFacts(reports, exercises, SetGoals.read(null), emptyList(), listOf(1.25, 2.5, 5.0, 10.0, 20.0), TODAY)

    private fun draft(routine: ReadyRoutine) = routine.draft(facts())!!

    @Test
    fun `every exercise is in the bundled catalogue and asks for what it is measured in`() = ReadyRoutine.entries.forEach { routine ->
        val made = draft(routine)
        assertEquals("$routine repeats one", made.exercises.size, made.exercises.distinctBy { it.exercise.id }.size)
        made.exercises.forEach { assertEquals("$routine ${it.exercise.id}", it.exercise.measure.hasReps, it.reps != null) }
        made.exercises.filter { it.reps == null }.forEach { assertTrue("$routine ${it.exercise.id}", (it.seconds ?: 0) > 0) }
    }

    @Test
    fun `each one is about what its name says`() {
        val kinds = ReadyRoutine.entries.associateWith { draft(it).kind }
        assertEquals(RoutineKind.Full, kinds[ReadyRoutine.FullBody])
        assertEquals(RoutineKind.Push, kinds[ReadyRoutine.Push])
        assertEquals(RoutineKind.Pull, kinds[ReadyRoutine.Pull])
        assertEquals(RoutineKind.Legs, kinds[ReadyRoutine.Legs])
        assertEquals(RoutineKind.Core, kinds[ReadyRoutine.Core])
        assertEquals(RoutineKind.Legs, kinds[ReadyRoutine.Glutes])
        assertEquals(RoutineKind.Full, kinds[ReadyRoutine.NoGear])
    }

    @Test
    fun `every filter leaves something and home needs no gym`() {
        val all = ReadyRoutine.entries.associateWith(::draft)
        ReadyFilter.entries.forEach { filter -> assertTrue("$filter", all.values.any(filter::accepts)) }
        assertEquals(listOf(ReadyRoutine.HomeDumbbells, ReadyRoutine.NoGear, ReadyRoutine.Mobility), all.filterValues(ReadyFilter.Home::accepts).keys.toList())
        all.filterValues(ReadyFilter.Short::accepts).values.forEach { assertTrue(it.name, it.minutes < 45) }
    }

    @Test
    fun `weights come from what the person lifts and are never made up`() {
        assertTrue(ReadyRoutine.entries.flatMap { draft(it).exercises }.all { it.kilos == null })
        val bench = "lf_barbell_bench_press_medium_grip"
        val made = ReadyRoutine.Push.draft(facts(listOf(workoutOn(TODAY.minusDays(3), lifted(bench, 60.0, 7, 4)))))!!
        assertEquals(60.0, made.exercises.first().kilos!!, 0.0)
        assertTrue(made.exercises.drop(1).all { it.kilos == null })
    }

    @Test
    fun `without the catalogue there is nothing to offer`() = assertNull(ReadyRoutine.Push.draft(facts(exercises = emptyList())))

    @Test
    fun `a draft looks like any other routine`() {
        val look = draft(ReadyRoutine.Legs).toLook("legs")
        assertEquals(RoutineKind.Legs, look.kind)
        assertEquals(17, look.sets)
        assertEquals("6-8".split("-").map(String::toInt), look.exercises.first().sets.first().let { listOf(it.repsMin, it.repsMax) })
    }

    @Test
    fun `a suggestion says what it fills`() {
        val chestDone = listOf(workoutOn(TODAY.minusDays(4), lifted("lf_barbell_bench_press_medium_grip", 60.0, 8, 15, "CHEST_MIDDLE ~DELT_FRONT ~TRICEPS_LATERAL")))
        val gaps = recommendRoutine(facts(chestDone), CoachWish())!!.gaps
        assertTrue(gaps.isNotEmpty() && gaps.none { it.need.muscle == Muscle.CHEST })
        assertTrue(gaps.all { it.after > it.need.done })
        assertTrue(gaps.zipWithNext().all { (a, b) -> a.need.goal.from - a.need.done >= b.need.goal.from - b.need.done })
    }
}
