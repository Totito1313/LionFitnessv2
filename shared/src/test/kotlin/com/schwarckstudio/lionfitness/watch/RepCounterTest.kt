package com.schwarckstudio.lionfitness.watch

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Movimientos hechos con fórmulas: comprueban las reglas, no lo que acierta. Eso se mide con 1.232 series de 21 personas (MM-Fit), que no van en el repositorio; los resultados están en docs/RELOJ.md.
 */
class RepCounterTest {
    private val g = 9.81
    private val hz = 25

    private class Recorder(private val seed: Int, private val noise: Double) {
        private val random = Random(seed)
        val motions = mutableListOf<Motion>()
        fun add(x: Double, y: Double, z: Double) {
            motions += Motion(motions.size * 1000L / 25, (x + shake()).toFloat(), (y + shake()).toFloat(), (z + shake()).toFloat())
        }
        private fun shake() = (random.nextDouble() - 0.5) * 2 * noise
    }

    /** La muñeca gira de abajo arriba y vuelve: curl o laterales. */
    private fun turning(reps: Int, seconds: Double, degrees: Double = 80.0, noise: Double = 0.4, seed: Int = 1, still: Double = 3.0, tired: Double = 0.0) = Recorder(seed, noise).apply {
        repeat((still * hz).toInt()) { add(g, 0.0, 0.0) }
        repeat(reps) { rep ->
            val length = seconds * (1 + tired * rep / reps)
            repeat((length * hz).toInt()) { step ->
                val angle = degrees / 180 * PI * (1 - cos(2 * PI * step / (length * hz))) / 2
                add(g * cos(angle), g * sin(angle), 0.0)
            }
        }
        repeat((still * hz).toInt()) { add(g, 0.0, 0.0) }
    }.motions

    /** La muñeca no gira, solo sube y baja: press o sentadilla. */
    private fun lifting(reps: Int, seconds: Double, meters: Double, noise: Double = 0.3, seed: Int = 2, pauseOnTop: Double = 0.0) = Recorder(seed, noise).apply {
        repeat(3 * hz) { add(0.0, 0.0, g) }
        repeat(reps) {
            val w = 2 * PI / seconds
            repeat((seconds * hz).toInt()) { step -> add(0.0, 0.3, g + meters / 2 * w * w * cos(w * step / hz + PI)) }
            repeat((pauseOnTop * hz).toInt()) { add(0.0, 0.3, g) }
        }
        repeat(3 * hz) { add(0.0, 0.0, g) }
    }.motions

    private fun counts(expected: Int, motions: List<Motion>, slack: Int = 0) {
        val count = RepCounter.count(motions)
        assertTrue("expected $expected, got ${count.reps}", abs(count.reps - expected) <= slack)
        assertTrue("should be sure of $expected", count.isSure)
    }

    @Test
    fun `counts curls and lateral raises`() {
        for (reps in listOf(5, 8, 12, 15)) counts(reps, turning(reps, 2.6))
        counts(12, turning(12, 1.6))
        counts(6, turning(6, 5.0))
    }

    @Test
    fun `counts when the last reps get slower`() {
        // Llegando al fallo, la última puede tardar el doble que la primera
        counts(10, turning(10, 2.2, tired = 0.5))
        val off = (1..30).map { seed -> 6 + seed % 7 to live(turning(6 + seed % 7, 1.8 + seed % 5 * 0.3, 60.0 + seed * 2, 0.6, seed, tired = 0.6 + seed % 4 * 0.2), 6..12).reps }.count { (reps, seen) -> abs(reps - seen) > 1 }
        assertTrue("more than one off in $off of 30", off <= 4)
    }

    /** Como en el reloj: oye el movimiento según pasa, un segundo cada vez. */
    private fun live(motions: List<Motion>, goal: IntRange? = null) = RepTally(goal).apply { for (size in 50..motions.size step 25) hear(motions.subList(0, size)) }

    @Test
    fun `counts a press and a squat, where the wrist only goes up and down`() {
        counts(8, lifting(8, 2.4, 0.45))
        counts(5, lifting(5, 3.0, 0.6))
        counts(10, lifting(10, 2.0, 0.40))
    }

    @Test
    fun `counts with short breaths at the top`() = counts(6, lifting(6, 2.2, 0.5, pauseOnTop = 0.4), slack = 1)

    @Test
    fun `does not depend on how the watch is worn`() {
        val straight = turning(8, 2.5)
        val tilted = straight.map { Motion(it.millis, (it.x * 0.6f - it.y * 0.8f), (it.x * 0.8f + it.y * 0.6f), it.z) }
        val other = straight.map { Motion(it.millis, it.z, -it.x, -it.y) }
        counts(8, tilted)
        counts(8, other)
    }

    /** Laterales tal como los hizo el autor: el brazo viene de otro lado, y la primera sale pegada a ese gesto. */
    @Test
    fun `the first rep counts even right after bringing the arm over`() {
        val got = listOf(100.0, 115.0).flatMap { from ->
            (1..12).map { seed ->
                val motions = Recorder(seed, 0.4).apply {
                    fun at(degrees: Double) = (degrees / 180 * PI).let { add(g * cos(it), g * sin(it), 0.0) }
                    repeat(4 * hz) { at(from) }
                    repeat(hz) { step -> at(from * (1 + cos(PI * step / hz)) / 2) }
                    repeat(9) { rep ->
                        repeat((2.0 * hz).toInt()) { step -> at(70 * (1 - cos(2 * PI * step / (2.0 * hz))) / 2) }
                        repeat(((1.3 + 0.5 * ((rep * 7 + seed) % 4) / 3) * hz).toInt()) { at(0.0) }
                    }
                }.motions
                live(motions).reps
            }
        }
        assertEquals(List(24) { 9 }, got)
    }

    @Test
    fun `racking the bar is not a rep`() {
        val before = Recorder(5, 0.4).apply {
            repeat(2 * hz) { add(g, 0.0, 0.0) }
            repeat(hz) { step -> add(g * cos(PI / 2 * step / hz), g * sin(PI / 2 * step / hz), 0.0) }
            repeat(hz) { step -> add(g * sin(PI / 2 * step / hz), g * cos(PI / 2 * step / hz), 0.0) }
            repeat(12 * hz) { add(g, 0.0, 0.0) }
        }.motions
        val set = turning(8, 2.5, still = 0.0)
        val shifted = before + set.map { it.copy(millis = it.millis + before.last().millis + 40) }
        counts(8, shifted)
    }

    @Test
    fun `a still wrist counts nothing`() {
        val still = Recorder(3, 0.25).apply { repeat(20 * hz) { add(0.0, g, 0.0) } }.motions
        assertFalse(RepCounter.count(still).isSure)
        assertEquals(RepCount.None, RepCounter.count(emptyList()))
    }

    private fun waving(seed: Int): List<Motion> {
        val random = Random(seed)
        return Recorder(seed, 0.8).apply {
            var angle = 0.0
            repeat(12) {
                val target = random.nextDouble() * 2.6 - 1.3
                val length = random.nextInt(8, 130)
                val from = angle
                repeat(length) { step -> angle = from + (target - from) * (1 - exp(-4.0 * step / length)); add(g * cos(angle), g * sin(angle), 0.0) }
            }
        }.motions
    }

    @Test
    fun `waving around is almost never trusted`() {
        val fooled = (1..200).filter { RepCounter.count(waving(it)).isSure }
        assertTrue("fooled ${fooled.size} of 200", fooled.size <= 6)
    }

    @Test
    fun `gets it right with many different hands`() {
        val random = Random(4)
        val wrong = (1..200).count { seed ->
            val reps = random.nextInt(4, 16)
            val seconds = 1.6 + random.nextDouble() * 2.6
            val motions = if (seed % 2 == 0) turning(reps, seconds, 45 + random.nextDouble() * 80, 0.7, seed, tired = random.nextDouble() * 0.6) else lifting(reps, seconds.coerceAtMost(3.2), 0.4 + random.nextDouble() * 0.3, 0.35, seed)
            RepCounter.count(motions).let { it.reps != reps || !it.isSure }
        }
        assertTrue("wrong in $wrong of 200", wrong <= 20)
    }

    /** Lo que pasa antes de una serie de verdad: coger las mancuernas, colocarse, hablar con alguien. Y luego, sin parar de medir, la serie. */
    private fun after(before: List<Motion>, set: List<Motion>) = before + set.map { it.copy(millis = it.millis + before.last().millis + 40) }

    @Test
    fun `a gentle press counts even after picking up the dumbbells and moving around`() {
        val missed = (1..60).filter { seed ->
            val reps = 6 + seed % 7
            val seconds = 2.0 + seed % 5 * 0.3
            RepCounter.count(after(waving(seed), lifting(reps, seconds, 0.38, 0.3, seed))).let { abs(it.reps - reps) > 1 || !it.isSure }
        }
        assertTrue("missed ${missed.size} of 60: $missed", missed.size <= 6)
    }

    @Test
    fun `talking with a friend for a while is almost never a set`() {
        // Como lo ve el reloj: vuelve a contar varias veces por segundo mientras uno gesticula
        val fooled = (1..60).filter { seed ->
            val chat = after(waving(seed), waving(seed + 500))
            (100..chat.size step 25).any { RepCounter.count(chat.take(it)).isSure }
        }
        // En descansos de verdad es una de cada cien veces; aquí los gestos son mucho más exagerados, y además la serie sustituye a lo que se contara antes
        assertTrue("fooled in ${fooled.size} of 60: $fooled", fooled.size <= 10)
    }

    @Test
    fun `a slow set is not over half way through a rep`() {
        val slow = turning(6, 6.0, still = 12.0)
        val tally = RepTally(6..8)
        for (size in 50..slow.size step 25) {
            tally.hear(slow.subList(0, size))
            if (slow[size - 1].millis < 12_000 + 6 * 6_000) assertFalse("over at ${slow[size - 1].millis} ms", tally.isOver)
        }
        assertTrue(tally.isOver)
        assertEquals(6, tally.reps)
        assertEquals(2_000.0, RepCounter.count(turning(8, 2.0, still = 5.5)).each.toDouble(), 200.0)
    }

    @Test
    fun `the count only goes up while the set goes on`() {
        val motions = turning(10, 2.4)
        val seen = (50..motions.size step 25).map { RepCounter.count(motions.take(it)).reps }
        assertTrue(seen.toString(), seen.zipWithNext().all { (before, after) -> after >= before - 1 })
        assertEquals(10, seen.last())
    }
}
