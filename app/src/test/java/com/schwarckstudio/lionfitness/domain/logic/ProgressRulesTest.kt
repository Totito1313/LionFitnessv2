package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.entity.BodyMeasurementEntity
import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSessionEntity
import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSetEntity
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.data.model.MuscleGroup
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.domain.model.ExerciseReport
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.ui.components.workouts.weekStreak
import com.schwarckstudio.lionfitness.ui.screens.auth.authErrorText
import com.schwarckstudio.lionfitness.ui.screens.body.bmi
import com.schwarckstudio.lionfitness.ui.screens.body.parse
import com.schwarckstudio.lionfitness.ui.screens.exercises.forSearch
import com.schwarckstudio.lionfitness.ui.screens.onboarding.parseHeight
import com.schwarckstudio.lionfitness.ui.screens.statistics.StatsMetric
import com.schwarckstudio.lionfitness.ui.screens.statistics.StatsRange
import com.schwarckstudio.lionfitness.ui.screens.statistics.statsOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.IOException
import java.time.LocalDate
import java.time.ZoneId

/** Las cuentas que salen en Inicio, Progreso, Cuerpo y Perfil. */
class ProgressRulesTest {

    private val monday = LocalDate.of(2026, 12, 21)

    // Lunes empuje, miércoles tirón, viernes empuje
    private val plan = listOf("push", null, "pull", null, "push", null, null)

    @Test
    fun aRoutineDoneOnItsDayCompletesThatDay() {
        val done = listOf(DoneWorkout("push", monday.plusDays(4)))
        assertEquals(listOf(4), completed(done))
    }

    @Test
    fun aRoutineDoneAnotherDayCoversTheFirstDayMissing() {
        val done = listOf(DoneWorkout("push", monday.plusDays(1)), DoneWorkout("push", monday.plusDays(4)))
        assertEquals(listOf(0, 4), completed(done))
    }

    @Test
    fun oneWorkoutNeverCompletesTwoDays() {
        assertEquals(listOf(0), completed(listOf(DoneWorkout("push", monday))))
    }

    @Test
    fun otherWeeksAndOtherRoutinesDoNotCount() {
        val done = listOf(
            DoneWorkout("push", monday.minusDays(1)), DoneWorkout("pull", monday.plusWeeks(1)),
            DoneWorkout("legs", monday), DoneWorkout(null, monday.plusDays(2))
        )
        assertEquals(emptyList<Int>(), completed(done))
    }

    @Test
    fun theStreakSurvivesAWeekThatHasJustStarted() {
        val lastTwoWeeks = setOf(monday.minusDays(2), monday.minusDays(10))
        assertEquals(2, weekStreak(lastTwoWeeks, monday))
        assertEquals(3, weekStreak(lastTwoWeeks + monday, monday))
    }

    @Test
    fun theStreakEndsAfterAWholeWeekOff() {
        assertEquals(0, weekStreak(setOf(monday.minusDays(10)), monday))
        assertEquals(1, weekStreak(setOf(monday, monday.minusDays(10)), monday))
        assertEquals(0, weekStreak(emptySet(), monday))
    }

    @Test
    fun warmUpsDoNotCountInTheStats() {
        val stats = statsOf(listOf(workout(monday, set(40.0, 10, SetType.WARMUP), set(80.0, 5))), StatsRange.Month, monday)
        assertEquals(400.0, stats.totals.getValue(StatsMetric.Volume), 0.0)
        assertEquals(1.0, stats.totals.getValue(StatsMetric.Sets), 0.0)
        assertEquals(listOf(MuscleGroup.CHEST to 1), stats.muscles)
    }

    @Test
    fun theCurrentPeriodIsComparedWithTheSameDaysOfThePreviousOne() {
        val today = monday.plusDays(1)
        val sameDays = workout(today.minusWeeks(5), set(50.0, 10))
        val laterThatWeek = workout(today.minusWeeks(5).plusDays(1), set(100.0, 10))
        val now = workout(today, set(60.0, 10))
        // Lo de más adelante en aquella semana ya cae en el periodo actual o aún no toca: no se compara
        val stats = statsOf(listOf(sameDays, laterThatWeek, now), StatsRange.Month, today)
        assertEquals(600.0, stats.totals.getValue(StatsMetric.Volume), 0.0)
        assertEquals(500.0, stats.previous!!.getValue(StatsMetric.Volume), 0.0)
    }

    @Test
    fun withoutAPreviousPeriodThereIsNothingToCompare() {
        val stats = statsOf(listOf(workout(monday, set(60.0, 10))), StatsRange.Month, monday)
        assertNull(stats.previous)
        assertEquals(5, stats.buckets.size)
        assertEquals(600.0, stats.buckets.last().values.getValue(StatsMetric.Volume), 0.0)
    }

    @Test
    fun compositionJoinsEachFatMeasureWithTheNearestWeight() {
        val day = monday.toEpochDay()
        val weights = listOf(BodyMeasurementEntity(BodyMetric.WEIGHT, day - 6, 80.0), BodyMeasurementEntity(BodyMetric.WEIGHT, day, 78.0))
        val fat = listOf(BodyMeasurementEntity(BodyMetric.FAT, day - 30, 25.0), BodyMeasurementEntity(BodyMetric.FAT, day - 5, 20.0))
        val points = compositionOf(weights, fat)
        assertEquals(1, points.size) // La de hace un mes no tiene un peso cercano
        assertEquals(16.0, points.single().fat, 0.001)
        assertEquals(64.0, points.single().lean, 0.001)
        assertEquals(20.0, points.single().fatPercent, 0.001)
    }

    @Test
    fun measuresAcceptCommasAndRejectTheImpossible() {
        assertEquals(79.3, BodyMetric.WEIGHT.parse(" 79,3 ")!!, 0.0)
        assertNull(BodyMetric.WEIGHT.parse("0"))
        assertNull(BodyMetric.FAT.parse("120"))
        assertNull(BodyMetric.WAIST.parse("ochenta"))
    }

    @Test
    fun heightCanBeWrittenInMetersOrCentimeters() {
        assertEquals(174.0, parseHeight("1,74")!!, 0.001)
        assertEquals(174.0, parseHeight("174")!!, 0.001)
        assertNull(parseHeight("17"))
    }

    @Test
    fun bmiNeedsWeightAndHeight() {
        assertEquals(24.7, bmi(80.0, 180.0)!!, 0.05)
        assertNull(bmi(80.0, null))
        assertNull(bmi(null, 180.0))
    }

    @Test
    fun searchIgnoresAccentsAndCase() {
        assertEquals("extension de triceps", "Extensión de TRÍCEPS".forSearch())
    }

    @Test
    fun aFailureThatIsNotFromTheServerIsAConnectionProblem() {
        assertEquals(R.string.auth_error_network, authErrorText(IOException("Unable to resolve host")))
    }

    private fun completed(done: List<DoneWorkout>): List<Int> =
        completedPlanDays(plan, done, monday).mapIndexedNotNull { day, isDone -> day.takeIf { isDone } }

    private fun set(weight: Double, reps: Int, type: SetType = SetType.NORMAL) =
        WorkoutSetEntity(sessionId = "s", exerciseId = "press", setNumber = 1, type = type, weight = weight, reps = reps)

    private fun workout(date: LocalDate, vararg sets: WorkoutSetEntity) = WorkoutReport(
        WorkoutSessionEntity(routineId = null, name = "Empuje", startTime = date.atTime(12, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli(), durationSeconds = 3600),
        listOf(ExerciseReport("press", "Press", MuscleGroup.CHEST, emptyMap(), null, null, null, sets.toList()))
    )
}
