package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.data.model.BodyZone
import com.schwarckstudio.lionfitness.domain.usecase.BodyFacts
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.YearMonth

class ShareDataTest {
    private val bench = "lf_barbell_bench_press_medium_grip"
    private val squat = "lf_barbell_squat"
    private val chest = "CHEST_MIDDLE"
    private val body = BodyFacts(mapOf(BodyMetric.WEIGHT to measured(BodyMetric.WEIGHT, 40L to 80.0, 0L to 78.0)))

    private val monthAgo = workoutOn(TODAY.minusMonths(1), lifted(bench, 50.0, 10, sets = 2))
    private val lastWeek = workoutOn(TODAY.minusDays(7), lifted(bench, 60.0, 10, sets = 2, record = true))
    private val today = workoutOn(TODAY, lifted(bench, 70.0, 10, sets = 1, warmup = 20.0, record = true), lifted(squat, 100.0, 5, sets = 1))
    private val reports = listOf(today, lastWeek, monthAgo)

    private fun data(topic: ShareTopic, id: String? = null) = shareDataOf(topic, id, reports, body, TODAY)

    @Test
    fun `a workout only tells about itself`() {
        val card = data(ShareTopic.Workout, today.id)!!

        assertEquals("Entreno", card.name)
        assertEquals(1, card.workouts)
        assertEquals("warm-ups do not count", 1_200.0, card.volumeKg, 0.001)
        assertEquals(2, card.sets)
        assertEquals(listOf(70.0, 100.0), card.lines.map { it.mark!!.weight })
        assertEquals(listOf(bench), card.records.map { it.exercise.exerciseId })
        assertNull("it is not compared with another month", card.volumeChange)
        assertNull("there is no such workout", data(ShareTopic.Workout, "gone"))
    }

    @Test
    fun `an exercise leaves out the others of the same day`() {
        val card = data(ShareTopic.Exercise, bench)!!

        assertEquals(3, card.workouts)
        assertEquals(1_000.0 + 1_200.0 + 700.0, card.volumeKg, 0.001)
        assertEquals("its best set", 70.0, card.lines.single().mark!!.weight, 0.0)
        assertEquals(3, card.lift!!.points.size)
    }

    @Test
    fun `a month is compared with the same days of the one before`() {
        val card = data(ShareTopic.Month, "2026-12")!!

        assertEquals(2, card.workouts)
        assertEquals((2_400.0 - 1_000.0) / 1_000.0 * 100, card.volumeChange!!, 0.001)
        assertEquals(mapOf(TODAY to 2, TODAY.minusDays(7) to 2), card.setsByDay)
        assertEquals(YearMonth.of(2026, 12), card.month)
        assertEquals("without one it is the last trained", card, data(ShareTopic.Month))
        assertEquals(listOf(YearMonth.of(2026, 12), YearMonth.of(2026, 11)), monthsTrained(reports))
        assertNull("nothing was trained then", data(ShareTopic.Month, "2026-10"))
    }

    @Test
    fun `a card never offers what it cannot show`() {
        val card = data(ShareTopic.Workout, today.id)!!

        assertTrue(SharePiece.Figures.isIn(card))
        assertTrue(SharePiece.Ranking.isIn(card))
        assertFalse("two zones are not a shape", SharePiece.Radar.isIn(card.copy(zones = mapOf(BodyZone.CHEST to 1f, BodyZone.LEGS to 1f))))
        assertFalse(SharePiece.Weight.isIn(card.copy(weight = null)))
        assertNull(shareDataOf(ShareTopic.Gym, null, emptyList(), body, TODAY))
        assertTrue("body weight is never there by default", ShareTopic.entries.none { SharePiece.Weight in it.pieces })
    }

    @Test
    fun `zones are measured against the one with the most`() {
        val zones = listOf(workoutOn(TODAY, lifted(bench, 50.0, 10, sets = 4, parts = chest), lifted(squat, 50.0, 10, sets = 2, parts = "RECTUS_FEMORIS")))
            .single().muscleWork.zones()

        assertEquals(1f, zones.getValue(BodyZone.CHEST))
        assertEquals(0.5f, zones.getValue(BodyZone.LEGS))
        assertEquals(0f, zones.getValue(BodyZone.BACK))
        assertTrue(BodyWork().zones().values.all { it == 0f })
    }

    @Test
    fun `a look survives being saved and an old one falls back to the defaults`() {
        val look = ShareLook(size = ShareSize.Reel, back = ShareBack.Accent, accent = "#0BD1C9").with(listOf(SharePiece.Volume, SharePiece.Figures))

        assertEquals(look, ShareLook.read(look.write()))
        assertEquals(listOf(SharePiece.Volume, SharePiece.Figures), look.piecesOf(ShareTopic.Month))
        assertEquals(ShareTopic.Month.pieces, ShareLook().piecesOf(ShareTopic.Month))
        assertEquals(ShareLook(), ShareLook.read("nonsense"))
        val old = ShareLook.read("""{"size":"Hologram","style":"Poster","pieces":["Figures","Smell","Figures"]}""")
        assertEquals(ShareSize.Story to ShareStyle.Poster, old.size to old.style)
        assertEquals(listOf(SharePiece.Figures), old.piecesOf(ShareTopic.Gym))
    }
}
