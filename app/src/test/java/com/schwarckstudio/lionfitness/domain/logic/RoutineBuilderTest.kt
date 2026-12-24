package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.domain.model.Exercise
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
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

class RoutineBuilderTest {
    private val catalog = Json.parseToJsonElement(File("src/main/assets/exercises.json").readText()).jsonArray.map { it.jsonObject }.map { one ->
        fun text(name: String) = one[name]?.jsonPrimitive?.contentOrNull.orEmpty()
        Exercise(
            text("id"), text("es"), text("bodyPart"), text("equipment"), text("target"), null, emptyList(), emptyList(), text("category"), null, text("difficulty"), "es",
            measure = Measure.valueOf(text("measure")), parts = text("parts"), compound = one["compound"]?.jsonPrimitive?.booleanOrNull
        )
    }
    private val goals = SetGoals.read(null)
    private fun facts(vararg reports: WorkoutReport) = CoachFacts(reports.toList(), catalog, goals, emptyList(), listOf(1.25, 2.5, 5.0, 10.0, 20.0), TODAY)
    private fun look(routine: ReadyRoutine): RoutineLook = routine.draft(facts())!!.toLook(routine.name)
    private val rest = List(7) { emptyList<RoutineLook>() }
    private fun week(vararg days: Pair<Int, ReadyRoutine>) = List(7) { day -> days.filter { it.first == day }.map { look(it.second) } }

    @Test
    fun `touching a muscle offers what is done first and only what is about it`() {
        val bench = "lf_barbell_bench_press_medium_grip"
        val fly = "lf_butterfly"
        val choices = choicesFor(facts(workoutOn(TODAY.minusDays(20), lifted(bench, 60.0, 8, 3)), workoutOn(TODAY.minusDays(3), lifted(fly, 40.0, 12, 3))), Muscle.CHEST)
        assertEquals(listOf(fly, bench), choices.options.take(2).map { it.exercise.id })
        assertEquals(listOf(3, 20), choices.options.take(2).map { it.daysAgo })
        assertEquals(60.0, choices.options[1].last!!.weight, 0.0)
        assertTrue(choices.options.all { it.exercise.work.muscles[Muscle.CHEST] == 1f })
        assertTrue("the rest have never been done", choices.options.drop(2).all { it.last == null })
        assertEquals(goals[Muscle.CHEST], choices.goal)
    }

    @Test
    fun `every muscle has something to offer`() = Muscle.entries.filter { goals[it]?.isFollowed == true }.forEach { assertTrue("$it", choicesFor(facts(), it).options.isNotEmpty()) }

    @Test
    fun `an exercise starts with what is already lifted`() {
        val bench = catalog.first { it.id == "lf_barbell_bench_press_medium_grip" }
        assertNull(draftOf(bench, facts()).kilos)
        assertEquals(60.0, draftOf(bench, facts(workoutOn(TODAY.minusDays(3), lifted(bench.id, 60.0, 8, 4)))).kilos!!, 2.5)
    }

    @Test
    fun `without typing the last ones done come out`() {
        val found = facts(workoutOn(TODAY.minusDays(3), lifted("lf_butterfly", 40.0, 12, 3)))
        assertEquals(listOf("lf_butterfly"), searchChoices(found, "  ") { it.name }.map { it.exercise.id })
        val squats = searchChoices(found, "sentadilla barra") { it.name.lowercase() }
        assertTrue(squats.isNotEmpty() && squats.all { "sentadilla" in it.exercise.name.lowercase() })
    }

    @Test
    fun `a week is filled with what is missing and leaves days to rest`() {
        val mine = listOf(ReadyRoutine.Push, ReadyRoutine.Pull, ReadyRoutine.Legs).map(::look)
        val steps = completeWeek(week(0 to ReadyRoutine.Push), mine, goals)
        assertTrue(steps.isNotEmpty())
        assertTrue("legs and back come before chest again", steps.first().routine.id != ReadyRoutine.Push.name)
        assertEquals("one routine a day", steps.size, steps.map { it.day }.distinct().size)
        assertTrue("Monday was taken", steps.none { it.day == 0 })
        assertTrue(steps.size + 1 <= 6)
        val push = (listOf(0) + steps.filter { it.routine.id == ReadyRoutine.Push.name }.map { it.day }).sorted()
        assertTrue("the same muscles never go two days in a row", push.zipWithNext().all { (a, b) -> b - a > 1 })
    }

    @Test
    fun `nothing to add when there is no routine that helps`() {
        assertNull(nextStep(rest, emptyList(), goals))
        assertNull(nextStep(List(7) { listOf(look(ReadyRoutine.Push)) }, listOf(look(ReadyRoutine.Legs)), goals))
    }

    @Test
    fun `a program builds up and a long one ends easy`() {
        assertEquals(ProgramShape(2, 2, 0), programShape(4, plain = false))
        assertEquals(ProgramShape(3, 4, 1), programShape(8, plain = false))
        assertEquals("what you are after is already the base", ProgramShape(0, 4, 0), programShape(4, plain = true))
        assertEquals(ProgramShape(0, 1, 0), programShape(1, plain = false))
        (1..16).forEach { assertEquals(it, programShape(it, plain = false).weeks) }
    }
}
