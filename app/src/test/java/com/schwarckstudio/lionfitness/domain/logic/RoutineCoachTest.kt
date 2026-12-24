package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.entity.JournalEntryEntity
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.data.model.Gear
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.data.model.MuscleGroup
import com.schwarckstudio.lionfitness.data.model.PainArea
import com.schwarckstudio.lionfitness.domain.model.Exercise
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RoutineCoachTest {
    private fun exercise(id: String, parts: String, compound: Boolean = false, equipment: String = "barbell", difficulty: String = "beginner", favorite: Boolean = false, measure: Measure = Measure.WEIGHT) =
        Exercise(id, id, "", equipment, "", null, emptyList(), emptyList(), "strength", null, difficulty, "es", measure = measure, parts = parts, compound = compound, isFavorite = favorite)

    private val bench = exercise("bench", "CHEST_MIDDLE ~DELT_FRONT ~TRICEPS_LATERAL", compound = true)
    private val row = exercise("row", "LATISSIMUS RHOMBOIDS ~BICEPS_LONG", compound = true)
    private val squat = exercise("squat", "VASTUS_LATERALIS ~GLUTE_MAX", compound = true)
    private val curl = exercise("curl", "BICEPS_LONG", equipment = "dumbbell")
    private val fly = exercise("fly", "CHEST_MIDDLE", equipment = "cable")
    private val planche = exercise("planche", "CHEST_MIDDLE CHEST_UPPER DELT_FRONT", compound = true, equipment = "body weight", difficulty = "expert")
    private val crunch = exercise("crunch", "ABS_UPPER", equipment = "body weight", measure = Measure.BODYWEIGHT)
    private val all = listOf(bench, row, squat, curl, fly, planche, crunch)

    private fun facts(reports: List<WorkoutReport> = emptyList(), exercises: List<Exercise> = all, entries: List<JournalEntryEntity> = emptyList()) =
        CoachFacts(reports, exercises, SetGoals.read(null), entries, listOf(1.25, 2.5, 5.0, 10.0, 20.0), TODAY)

    private fun CoachPlan.ids() = draft.exercises.map { it.exercise.id }

    @Test
    fun `it fills what the week is missing and leaves what is done`() {
        val chestDone = listOf(workoutOn(TODAY.minusDays(4), lifted("bench", 60.0, 8, 15, "CHEST_MIDDLE ~DELT_FRONT ~TRICEPS_LATERAL")))
        val plan = recommendRoutine(facts(chestDone), CoachWish())!!
        assertTrue("row" in plan.ids() && "squat" in plan.ids())
        assertFalse("the chest already has fifteen sets", "fly" in plan.ids())
        assertEquals("the big ones go first and the core last", "crunch", plan.ids().last())
        assertTrue(plan.added(Muscle.LATS) >= 3f)
    }

    @Test
    fun `it fits in the time there is`() {
        listOf(30, 45, 60, 90).forEach { minutes -> assertTrue("$minutes", recommendRoutine(facts(), CoachWish(RoutineFocus.Full, minutes))!!.draft.minutes <= minutes) }
    }

    @Test
    fun `it only uses what the person has and can do`() {
        val home = recommendRoutine(facts(), CoachWish(RoutineFocus.Full, gear = setOf(Gear.Body)))!!
        assertEquals("the planche is for experts", listOf("crunch"), home.ids())
        val known = listOf(workoutOn(TODAY.minusDays(9), lifted("curl", 12.0, 12)))
        assertEquals(listOf("curl"), recommendRoutine(facts(known), CoachWish(RoutineFocus.Full, source = ExerciseSource.Mine))!!.ids())
        assertFalse("curl" in recommendRoutine(facts(known), CoachWish(RoutineFocus.Full, source = ExerciseSource.New))!!.ids())
        assertNull("no favourites yet", recommendRoutine(facts(), CoachWish(source = ExerciseSource.Favorites)))
    }

    @Test
    fun `what hurts is left alone`() {
        val pain = JournalEntryEntity("p", TODAY.minusDays(2).toEpochDay(), 0, pain = 3, painArea = PainArea.Knee)
        assertFalse("squat" in recommendRoutine(facts(entries = listOf(pain)), CoachWish(RoutineFocus.Full, 90))!!.ids())
        assertTrue("squat" in recommendRoutine(facts(), CoachWish(RoutineFocus.Full, 90))!!.ids())
    }

    @Test
    fun `a muscle worked yesterday gets less`() {
        val yesterday = listOf(workoutOn(TODAY.minusDays(1), lifted("row", 60.0, 8, 4, "LATISSIMUS RHOMBOIDS ~BICEPS_LONG")))
        val need = needsOf(facts(yesterday), CoachWish()).first { it.muscle == Muscle.LATS }
        assertTrue(need.isTired)
        assertTrue(need.wanted < needsOf(facts(), CoachWish()).first { it.muscle == Muscle.LATS }.wanted)
    }

    @Test
    fun `every pick says why with the data of the person`() {
        val old = listOf(23L, 30L, 37L).map { workoutOn(TODAY.minusDays(it), lifted("row", 60.0, 10, 3, "LATISSIMUS RHOMBOIDS ~BICEPS_LONG")) }
        val plan = recommendRoutine(facts(old), CoachWish(muscle = Muscle.LATS))!!
        val scored = plan.considered.first { it.exercise.id == "row" }
        assertTrue(PickReason.Away(3) in scored.reasons)
        assertEquals(PickReason.Behind(Muscle.LATS, 0f, 10), scored.reasons.first())
        assertTrue(plan.draft.exercises.all { it.why.isNotBlank() })
        val asked = plan.draft.exercises.first { it.exercise.id == "row" }
        assertTrue("after weeks away it comes back lighter", asked.kilos!! < 60.0)
        assertEquals(6..10, asked.reps)
    }

    @Test
    fun `an exercise can be swapped for one that does the same`() {
        val plan = recommendRoutine(facts(), CoachWish(RoutineFocus.Push))!!
        val at = plan.ids().indexOf("bench")
        val others = alternativesFor(plan.draft, at, facts(), CoachWish(RoutineFocus.Push))
        assertTrue(others.none { it.exercise.id in plan.ids() })
        assertTrue(others.all { (it.exercise.work.muscles[Muscle.CHEST] ?: 0f) >= 1f })
        val again = recommendRoutine(facts(), CoachWish(RoutineFocus.Push), skip = plan.ids().toSet())
        assertNotEquals(plan.ids(), again?.ids())
    }

    @Test
    fun `tips need enough history and can be turned off`() {
        assertTrue(tipsOf(facts(), emptyMap()).isEmpty())
        val weeks = (0..3).flatMap { week -> listOf(1, 3).map { workoutOn(TODAY.minusDays(week * 7L + it), lifted("bench", 60.0, 8, 4, "CHEST_MIDDLE ~TRICEPS_LATERAL"), lifted("curl", 12.0, 12, 1, "BICEPS_LONG")) } }
        val tips = tipsOf(facts(weeks), emptyMap()).associateBy { it.kind }
        assertEquals(listOf(Muscle.BICEPS), tips.getValue(TipKind.Behind).muscles)
        assertTrue(Muscle.QUADS in tips.getValue(TipKind.Untouched).muscles)
        assertTrue(tips.getValue(TipKind.Unbalanced).balance!!.pair == BalancePair.PushPull)
        assertFalse(tipsOf(facts(weeks), emptyMap(), TipRules(off = setOf(TipKind.Behind))).any { it.kind == TipKind.Behind })
    }

    @Test
    fun `losing weight too fast is noticed`() {
        fun tips(vararg values: Pair<Long, Double>) = tipsOf(facts(), mapOf(BodyMetric.WEIGHT to measured(BodyMetric.WEIGHT, *values))).map { it.kind }
        assertTrue(TipKind.FastLoss in tips(21L to 80.0, 1L to 76.0))
        assertFalse(TipKind.FastLoss in tips(21L to 80.0, 1L to 79.0))
        assertFalse("three days say nothing", TipKind.FastLoss in tips(4L to 80.0, 1L to 78.0))
    }

    @Test
    fun `the staples are all in the catalogue`() {
        val ids = Regex("\"id\": ?\"(lf_[^\"]+)\"").findAll(java.io.File("src/main/assets/exercises.json").readText()).map { it.groupValues[1] }.toSet()
        assertEquals(emptySet<String>(), Staples - ids)
    }

    @Test
    fun `nobody is told what they miss before having a history`() {
        val plan = recommendRoutine(facts(), CoachWish(RoutineFocus.Full, 90))!!
        assertTrue(plan.considered.flatMap { it.reasons }.none { it is PickReason.Behind || it is PickReason.New })
        assertEquals("glúteos e isquiotibiales", "glúteos ${andBefore("isquiotibiales")} isquiotibiales")
        assertEquals("y", andBefore("hierro"))
    }

    @Test
    fun `effective reps count the ones near failure`() {
        val draft = RoutineDraft("", listOf(DraftExercise(bench, 3, 6..10, rpe = 8f), DraftExercise(crunch, 2, 15..20, rpe = 10f), DraftExercise(curl, 3, 10..15, rpe = 5f)))
        assertEquals(3 * 3 + 2 * 5, draft.effectiveReps())
    }

    @Test
    fun `it says how long what it trains has been resting, only when that is a reason`() {
        fun chest(day: Long) = workoutOn(TODAY.minusDays(day), lifted("bench", 60.0, 8, 3, "CHEST_MIDDLE ~DELT_FRONT ~TRICEPS_LATERAL"))
        val draft = RoutineDraft("Pecho", listOf(DraftExercise(bench, 4, 6..8), DraftExercise(curl, 2, 8..12)))
        assertEquals(MuscleGroup.CHEST to 13, restedGroup(draft, listOf(chest(13)), TODAY))
        assertNull("two days are a normal rest", restedGroup(draft, listOf(chest(13), chest(2)), TODAY))
        assertNull("nothing to count from", restedGroup(draft, emptyList(), TODAY))
        assertNull("helping is not training it", idleDays(listOf(chest(13)), MuscleGroup.TRICEPS, TODAY))
    }
}
