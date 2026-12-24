package com.schwarckstudio.lionfitness.domain.logic

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.schwarckstudio.lionfitness.data.local.BundledCatalog
import com.schwarckstudio.lionfitness.data.local.LionDatabase
import com.schwarckstudio.lionfitness.data.local.ServerCatalog
import com.schwarckstudio.lionfitness.data.mapper.toDomain
import com.schwarckstudio.lionfitness.data.model.Gear
import com.schwarckstudio.lionfitness.data.model.Goal
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.data.model.PainArea
import com.schwarckstudio.lionfitness.domain.model.Exercise
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** With the exercises the app really brings: a plan that looks right on paper and has no exercises is no plan. */
@RunWith(RobolectricTestRunner::class)
@Config(application = android.app.Application::class, sdk = [34], qualifiers = "es")
class FirstPlanTest {

    private val exercises: List<Exercise> = catalogue ?: read().also { catalogue = it }

    private fun read(): List<Exercise> {
        val db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), LionDatabase::class.java).allowMainThreadQueries().build()
        return runBlocking {
            BundledCatalog(db.exerciseDao(), ServerCatalog(ApplicationProvider.getApplicationContext()), ApplicationProvider.getApplicationContext()).install("es")
            db.exerciseDao().getExercises("es").first().map { it.toDomain() }
        }.also { db.close() }
    }

    private val facts = CoachFacts(emptyList(), exercises, SetGoals.read(null), emptyList(), listOf(1.25, 2.5, 5.0, 10.0, 20.0), LocalDate.of(2026, 12, 24))
    private fun plan(answers: StartAnswers) = firstPlan(answers, facts)
    private fun FirstPlan.ids() = sessions.flatMap { it.draft.exercises }.map { it.exercise.id }

    private fun show(name: String, plan: FirstPlan) {
        println("### $name: ${plan.title}, ${plan.minutes} min, ${plan.timesEach} veces, ${plan.setsEach} series")
        plan.sessions.forEach { s -> println("  ${s.day} ${s.name} (${s.kind.begins}) ${s.draft.minutes} min: " + s.draft.exercises.joinToString(" | ") { "${it.exercise.name} ${it.sets}×${it.repsText}" }) }
    }

    @Test
    fun `four days give every big muscle two days and a session that fits the time`() {
        val plan = plan(StartAnswers(Goal.GAIN_MUSCLE, Experience.UpToThree, days = setOf(0, 2, 4, 5)))
        show("cuatro días", plan)
        assertEquals(listOf("Torso A", "Pierna A", "Torso B", "Pierna B"), plan.sessions.map { it.name })
        assertEquals(listOf(0, 2, 4, 5), plan.sessions.map { it.day })
        assertEquals(2, plan.timesEach)
        assertTrue("${plan.setsEach}", plan.setsEach in 9..16)
        plan.sessions.forEach { assertTrue("${it.name} ${it.draft.minutes}", it.draft.minutes in 35..65) }
        // Los días iguales no repiten lo mismo
        assertTrue(plan.sessions[0].draft.exercises.map { it.exercise.id }.intersect(plan.sessions[2].draft.exercises.map { it.exercise.id }.toSet()).size <= 1)
        // Y cada uno empieza por lo que dice
        plan.sessions.forEach { assertTrue("${it.name}: ${it.draft.exercises.first().exercise.name}", it.draft.exercises.first().exercise.mainMuscle in it.kind.lead) }
    }

    @Test
    fun `any number of days, place and level gives a full week`() {
        listOf(GymGear, HomeGear, NoGear).forEach { gear ->
            Experience.entries.forEach { level ->
                (1..7).forEach { days ->
                    val plan = plan(StartAnswers(Goal.GAIN_MUSCLE, level, gear, (0 until days).toSet()))
                    if (level == Experience.New || days == 5) show("$level, $days días, ${gear.size} cosas", plan)
                    assertEquals("$level $days ${gear.size}", minOf(days, MOST_TRAINING_DAYS), plan.sessions.size)
                    plan.sessions.forEach { session ->
                        assertTrue("$level $days ${session.name}: ${session.draft.exercises.size}", session.draft.exercises.size >= 3)
                        assertTrue(session.draft.exercises.all { it.exercise.fits(gear) })
                        assertEquals(session.draft.exercises.size, session.draft.exercises.map { it.exercise.id }.toSet().size)
                    }
                    assertEquals("names tell them apart", plan.sessions.size, plan.sessions.map { it.name }.toSet().size)
                }
            }
        }
    }

    @Test
    fun `what each one looks for changes the reps and the rest`() {
        fun first(goal: Goal) = plan(StartAnswers(goal, Experience.UpToThree, days = setOf(0, 2, 4, 5))).sessions.first().draft.exercises.first()
        assertEquals("3-6" to 180, first(Goal.GET_STRONGER).let { it.repsText to it.restSeconds })
        assertEquals("8-12" to 120, first(Goal.GAIN_MUSCLE).let { it.repsText to it.restSeconds })
        assertEquals("6-10" to 105, first(Goal.LOSE_WEIGHT).let { it.repsText to it.restSeconds })
    }

    @Test
    fun `the longer you have trained the more sets, and less time means fewer`() {
        fun sets(level: Experience, minutes: Int = 75) = plan(StartAnswers(Goal.GAIN_MUSCLE, level, days = setOf(0, 1, 3, 4), minutes = minutes)).sessions.sumOf { it.draft.sets }
        assertTrue("${sets(Experience.New)} ${sets(Experience.Longer)}", sets(Experience.New) < sets(Experience.Longer))
        assertTrue(sets(Experience.UpToThree, 30) < sets(Experience.UpToThree, 75))
        plan(StartAnswers(Goal.GAIN_MUSCLE, Experience.UpToThree, days = setOf(0, 1, 3, 4), minutes = 30)).sessions.forEach { assertTrue("${it.draft.minutes}", it.draft.minutes <= 32) }
    }

    @Test
    fun `what has to be looked after is left out, and there is still a leg day`() {
        val answers = StartAnswers(Goal.GAIN_MUSCLE, Experience.UpToThree, days = setOf(0, 2, 4, 5))
        assertTrue(plan(answers).ids().any { "deadlift" in it || "barbell_squat" in it })
        val back = plan(answers.copy(care = listOf(Care(PainArea.LowerBack, CareLevel.Avoid))))
        show("espalda baja", back)
        assertFalse(back.ids().any { "deadlift" in it || "good_morning" in it || "bent_over_barbell" in it })
        assertTrue("the hamstrings can still be trained sitting down", back.sessions.any { s -> s.draft.exercises.any { (it.exercise.work.muscles[Muscle.HAMSTRINGS] ?: 0f) >= 1f } })
        val knee = plan(answers.copy(care = listOf(Care(PainArea.Knee, side = BodySide.Right))))
        show("rodilla", knee)
        assertFalse(knee.ids().any { "lunge" in it || "leg_extension" in it || "jump" in it })
        val three = plan(answers.copy(days = setOf(0, 2, 4), care = listOf(Care(PainArea.Knee))))
        assertEquals("looking after a knee does not leave the third day without legs", 2, three.timesEach)
        PainArea.entries.forEach { area ->
            CareLevel.entries.forEach { level ->
                val plan = plan(answers.copy(care = listOf(Care(area, level))))
                assertEquals("$area $level", 4, plan.sessions.size)
                plan.sessions.forEach { assertTrue("$area $level ${it.name}: ${it.draft.exercises.size}", it.draft.exercises.size >= 3) }
            }
        }
    }

    @Test
    fun `most of what comes with the app can be done in a gym, and something with nothing`() {
        val (gym, all) = possibleWith(GymGear, exercises)
        assertTrue("$gym de $all", gym > all * 0.75f && gym < all)
        assertTrue(possibleWith(NoGear, exercises).first in 25..120)
        assertEquals(all, possibleWith(Gear.entries.toSet(), exercises).first)
    }

    @Test
    fun `every pattern of what strains an area finds something in the catalogue`() {
        PainArea.entries.forEach { area -> assertTrue("$area", exercises.count { it.strains(listOf(Care(area))) } in 8..110) }
    }

    @Test
    fun `every exercise of every movement comes with the app`() {
        val ids = exercises.map { it.id }.toSet()
        assertEquals(emptyList<String>(), Move.entries.flatMap { it.easy }.distinct().filter { it !in ids })
    }

    @Test
    fun `with a bar at hand nobody who has trained for years is sent to do push ups`() {
        val ids = plan(StartAnswers(Goal.GAIN_MUSCLE, Experience.UpToThree, days = setOf(0, 2, 4, 5))).ids()
        assertFalse("$ids", ids.any { "push_up" in it || "pushups" in it })
        assertTrue(listOf("lf_barbell_bench_press_medium_grip", "lf_barbell_squat", "lf_romanian_deadlift").all { it in ids })
        val new = plan(StartAnswers(Goal.GAIN_MUSCLE, Experience.New, days = setOf(0, 2, 4))).ids()
        assertFalse("someone new starts with what is easier to learn", "lf_barbell_squat" in new)
    }

    @Test
    fun `with nothing at hand nothing needs a bar, and it says what cannot be trained`() {
        val plan = plan(StartAnswers(Goal.KEEP_FIT, Experience.New, NoGear, setOf(0, 2, 4)))
        assertFalse(plan.ids().any { "pull" in it || "chin" in it || "row" in it || "hanging" in it || "ham_raise" in it })
        assertEquals(listOf(Muscle.LATS), plan.missing)
        assertTrue(plan(StartAnswers(Goal.KEEP_FIT, Experience.New, days = setOf(0, 2, 4))).missing.isEmpty())
    }

    @Test
    fun `without days there is no plan, and its goals are the ones of its level`() {
        assertTrue(plan(StartAnswers(days = emptySet())).sessions.isEmpty())
        assertEquals(12, startGoals(Experience.UpToThree).getValue(Muscle.CHEST).from)
        assertEquals(8, startGoals(Experience.New).getValue(Muscle.QUADS).from)
        assertEquals(SetGoals.suggested(Muscle.CHEST), startGoals(null).getValue(Muscle.CHEST))
        assertTrue(startGoals(Experience.New).values.all { it.isFollowed && it.from <= it.to })
    }

    private companion object {
        var catalogue: List<Exercise>? = null
    }
}
