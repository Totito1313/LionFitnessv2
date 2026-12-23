package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.entity.JournalEntryEntity
import com.schwarckstudio.lionfitness.data.model.PainArea
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class JournalTest {
    private fun told(
        id: String, daysAgo: Long, session: String? = null, exercise: String? = null, feeling: Int? = null, energy: Int? = null, pain: Int? = null, area: PainArea? = null, note: String? = null
    ) = JournalEntryEntity(id, TODAY.toEpochDay() - daysAgo, 0, session, exercise, feeling = feeling, energy = energy, pain = pain, painArea = area, note = note)

    @Test
    fun `workouts show without notes and notes without workout stay`() {
        val report = workoutOn(TODAY.minusDays(1), lifted("press", 60.0, 10))
        val items = journalOf(listOf(report), listOf(told("a", 0, note = "Dormí mal"), told("b", 5, session = "borrado", note = "Bien")))
        assertEquals(listOf(null, report.id, null), items.map { it.report?.id })
        assertEquals(listOf("Dormí mal", null, "Bien"), items.map { it.entry?.note })
    }

    @Test
    fun `an exercise only feels fine if pain was asked about`() {
        val reports = (0L..4L).map { workoutOn(TODAY.minusDays(it), lifted("press", 60.0, 10), lifted("remo", 60.0, 10)) }
        assertTrue(comfortOf(journalOf(reports, listOf(told("x", 0, reports[0].id, feeling = 4)))).isEmpty())
        val entries = reports.mapIndexed { index, it -> told("s$index", index.toLong(), it.id, pain = if (index == 1) 2 else 0, area = PainArea.Shoulder.takeIf { _ -> index == 1 }) } +
            told("e", 1, reports[1].id, "press", pain = 2, area = PainArea.Shoulder)
        val comfort = comfortOf(journalOf(reports, entries))
        assertEquals(listOf("press", "remo"), comfort.map { it.exercise.exerciseId })
        assertTrue(comfort[0].hurts)
        assertEquals(listOf(5, 1, 2, 1), comfort[0].let { listOf(it.told, it.hurt, it.worst, it.fineSince) })
        assertFalse(comfort[1].hurts)
    }

    @Test
    fun `the summary compares with the month before and needs two workouts to name the best`() {
        val push = (1L..4L).map { workoutOn(TODAY.minusDays(it * 2), lifted("press", 60.0, 10)) }
        val entries = push.mapIndexed { index, it -> told("p$index", index * 2 + 2L, it.id, feeling = 5) } + told("old", 40, feeling = 2)
        val summary = JournalSummary.of(journalOf(push, entries), TODAY)
        assertEquals(5.0, summary.feeling!!, 0.0)
        assertEquals(2.0, summary.feelingBefore!!, 0.0)
        assertNull(summary.bestWorkout)
        assertEquals(4, summary.told)
    }

    @Test
    fun `a day without pain closes the ones before`() {
        val hurt = told("a", 6, pain = 3, area = PainArea.Knee)
        assertEquals(PainArea.Knee, openPains(listOf(hurt), emptyMap(), TODAY, 21).single().area)
        assertTrue(openPains(listOf(hurt, told("b", 2, pain = 0)), emptyMap(), TODAY, 21).isEmpty())
        assertTrue(openPains(listOf(told("a", 40, pain = 3, area = PainArea.Knee)), emptyMap(), TODAY, 21).isEmpty())
    }

    @Test
    fun `rest advice goes from the most urgent to the least`() {
        val reports = listOf(workoutOn(TODAY.minusDays(12), lifted("press", 60.0, 10)))
        val advice = restAdvice(reports, listOf(told("a", 12, pain = 1, area = PainArea.Elbow), told("b", 12, pain = 4, area = PainArea.Knee)), TODAY)
        assertEquals(listOf(Advice.RestPain::class, Advice.WatchPain::class, Advice.ShortBreak::class), advice.map { it::class })
        assertEquals(30, (restAdvice(listOf(workoutOn(TODAY.minusDays(30), lifted("press", 60.0, 10))), emptyList(), TODAY).single() as Advice.LongBreak).days)
    }

    @Test
    fun `three tired days ask for a lighter week and two do not`() {
        val reports = listOf(workoutOn(TODAY, lifted("press", 60.0, 10)))
        val tired = (0L..2L).map { told("t$it", it, energy = 2) }
        assertEquals(listOf(Advice.LowEnergy(3)), restAdvice(reports, tired, TODAY))
        assertTrue(restAdvice(reports, tired.take(2), TODAY).isEmpty())
    }

    @Test
    fun `a slipped week after a good run talks about the habit`() {
        val reports = (0L..4L).map { workoutOn(TODAY.minusDays(8 + it * 7), lifted("press", 60.0, 10, sets = 9)) }
        assertEquals(listOf(Advice.KeepHabit(5), Advice.KeepWithLess(9, 3)), restAdvice(reports, emptyList(), TODAY))
    }

    @Test
    fun `two exercises are compared by month and the pair works the same muscle`() {
        val reports = (0L..3L).map { workoutOn(TODAY.minusDays(it * 30), lifted("press", 100.0 - it * 5, 1, parts = "CHEST_MID"), lifted("remo", 50.0, 10, parts = "LATS")) }
        val numbers = numbersOf("press", reports, emptyList())!!
        assertEquals(4 to 12, numbers.times to numbers.sets)
        assertEquals(100.0 / 85 * 100 - 100, numbers.growth!!, 0.001)
        assertTrue(numbers.monthlyGrowth!! < numbers.growth!!)
        assertNull(numbersOf("nada", reports, emptyList()))
        assertNull(bestPair(reports))
    }

    @Test
    fun `saving a feeling writes one entry per workout and one per painful exercise`() {
        var next = 0
        val draft = FeelingDraft(feeling = 4, pain = 2, area = PainArea.Shoulder, hurtBy = setOf("press"), note = " Bien ")
        val change = draft.over(emptyList(), "s", null, TODAY, 7) { "id${next++}" }
        assertEquals(listOf(null, "press"), change.save.map { it.exerciseId })
        assertEquals("Bien", change.save[0].note)
        assertEquals(draft.copy(note = "Bien"), draftOf(change.save))
        // Al quitar la molestia se va lo del ejercicio y queda lo demás
        val fine = draft.copy(pain = 0).over(change.save, "s", null, TODAY, 8) { error("nada nuevo") }
        assertEquals(listOf("id0"), fine.save.map { it.id })
        assertNull(fine.save[0].painArea)
        assertEquals(listOf("id1"), fine.delete)
        assertEquals(listOf("id0", "id1"), FeelingDraft().over(change.save, "s", null, TODAY, 9) { error("nada nuevo") }.delete)
    }

    @Test
    fun `an exercise that no longer hurts keeps what was written about it`() {
        val told = listOf(told("a", 0, "s", pain = 2), told("b", 0, "s", "press", pain = 2, note = "Codo cerrado"))
        val change = FeelingDraft(pain = 0).over(told, "s", null, TODAY, 1) { error("nada nuevo") }
        assertEquals("Codo cerrado", change.save.single { it.id == "b" }.note)
        assertNull(change.save.single { it.id == "b" }.pain)
        assertTrue(change.delete.isEmpty())
    }
}
