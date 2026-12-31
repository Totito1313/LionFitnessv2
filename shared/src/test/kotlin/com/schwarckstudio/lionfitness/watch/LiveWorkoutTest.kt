package com.schwarckstudio.lionfitness.watch

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LiveWorkoutTest {
    private val routine = WatchRoutine(
        "r", "Empuje", 7, "PressFlatBb", exercises = listOf(
            WatchExercise("bench", "Press", "PressFlatBb", sets = (1..3).map { WatchSet(it, weight = 60.0, reps = 8, asked = "8-10", rest = 90) }),
            WatchExercise("lateral", "Laterales", "LateralDb", superset = "a", sets = (1..2).map { WatchSet(it, weight = 9.0, reps = 12) }),
            WatchExercise("triceps", "Tríceps", "PushdownBar", superset = "a", sets = (1..2).map { WatchSet(it, weight = 25.0, reps = 10) })
        )
    )

    /** Un aparato: su motor, su libreta y su reloj, que puede ir un poco adelantado. */
    private class Device(val skew: Long, val world: World) {
        var workout: WatchWorkout? = null
        val time get() = world.now + skew
        val ledger = LiveLedger { time }
        /** Lo último que contó: es lo que el otro lee cuando le llega. */
        var told: LiveWorkout? = null
        var writes = 0

        fun act(change: (WatchWorkout) -> WatchWorkout) {
            workout = workout?.let(change)
            tell()
        }

        fun tell() {
            ledger.local(workout!!.toLive(time))?.let { told = it; writes++ }
        }

        fun hear(theirs: LiveWorkout) {
            workout?.let { tell() }
            val merged = ledger.remote(theirs) ?: return
            workout = merged.toWatch(workout, time)
            ledger.applied(workout!!.toLive(time))
        }
    }

    private class World { var now = 1_800_000_000_000L }

    private fun pair(skew: Long = 0): Triple<World, Device, Device> {
        val world = World()
        val phone = Device(0, world)
        val watch = Device(skew, world)
        phone.workout = WatchWorkout.start("w", routine, 90, world.now)
        phone.tell()
        watch.hear(phone.told!!)
        return Triple(world, phone, watch)
    }

    /** Lo que ve la persona: qué está hecho y con qué, qué toca y si descansa. */
    private fun WatchWorkout.looks(now: Long) = toLive(now).let { live -> listOf(live.sets.map { it.copy(stamp = 0, undone = 0) }, live.open.exerciseId, live.rest.until?.takeIf { it > now + 1_500 }, live.clock.since == null) }

    @Test
    fun `what starts in one appears in the other just the same`() {
        val (world, phone, watch) = pair(skew = 250)
        assertEquals(phone.workout!!.looks(world.now), watch.workout!!.looks(world.now))
        assertEquals("w", watch.workout!!.id)
        assertEquals("nothing to answer: it was not changed here", 0, watch.writes)
    }

    @Test
    fun `a set done in either is done in both, with its rest`() {
        val (world, phone, watch) = pair()
        world.now += 40_000
        watch.act { it.with(reps = 9).complete(watch.time, isCounted = true).effort(2) }
        phone.hear(watch.told!!)
        val made = phone.workout!!.done.getValue(0).single()
        assertEquals(9, made.reps)
        assertEquals(8f, made.rpe)
        assertTrue(made.counted)
        assertEquals(90, phone.workout!!.restLeft(world.now))
        world.now += 95_000
        phone.act { it.endRest().with(weight = 62.5).complete(phone.time, WatchSet(2, weight = 60.0, reps = 8)) }
        watch.hear(phone.told!!)
        assertEquals(2, watch.workout!!.setsDone)
        assertEquals("the new weight stays for the next one, there too", 62.5, watch.workout!!.set!!.weight, 0.0)
        assertEquals(SetAt(0, 2), watch.workout!!.now)
    }

    @Test
    fun `nobody echoes what they heard`() {
        val (world, phone, watch) = pair(skew = -300)
        repeat(5) {
            world.now += 30_000
            phone.act { it.endRest().complete(phone.time) }
            watch.hear(phone.told!!)
            watch.tell()
            phone.hear(watch.told ?: return@repeat)
        }
        assertEquals(0, watch.writes)
        world.now += 200_000
        phone.tell()
        assertEquals("time passing or a rest running out is not news", 6, phone.writes)
    }

    @Test
    fun `turning a number in one while the set is done in the other does not lose the set`() {
        val (world, phone, watch) = pair()
        world.now += 10_000
        phone.act { it.complete(phone.time) }
        world.now += 100
        // El reloj aún no lo sabe y sigue girando el número
        watch.act { it.with(reps = 11) }
        phone.hear(watch.told!!)
        watch.hear(phone.told!!)
        assertTrue(phone.workout!!.done.getValue(0).any { it.number == 1 })
        assertEquals(phone.workout!!.looks(world.now), watch.workout!!.looks(world.now))
    }

    @Test
    fun `undoing a set undoes it in both`() {
        val (world, phone, watch) = pair()
        watch.act { it.complete(watch.time) }
        phone.hear(watch.told!!)
        world.now += 5_000
        phone.act { it.undo() }
        watch.hear(phone.told!!)
        assertEquals(0, watch.workout!!.setsDone)
        assertEquals(0, phone.workout!!.setsDone)
        world.now += 5_000
        watch.act { it.complete(watch.time) }
        phone.hear(watch.told!!)
        assertEquals("and it can be done again", 1, phone.workout!!.setsDone)
    }

    @Test
    fun `pause, skipped rest and jumping travel too`() {
        val (world, phone, watch) = pair()
        world.now += 60_000
        phone.act { it.pause(phone.time) }
        watch.hear(phone.told!!)
        assertTrue(watch.workout!!.isPaused)
        world.now += 100_000
        assertEquals("the clock stands still in both", 60, watch.workout!!.seconds(world.now))
        watch.act { it.resume(watch.time) }
        phone.hear(watch.told!!)
        world.now += 10_000
        assertFalse(phone.workout!!.isPaused)
        assertEquals(70, phone.workout!!.seconds(world.now))
        phone.act { it.complete(phone.time) }
        watch.hear(phone.told!!)
        watch.act { it.endRest() }
        phone.hear(watch.told!!)
        assertEquals(0, phone.workout!!.restLeft(world.now))
        phone.act { it.jumpTo(1) }
        watch.hear(phone.told!!)
        assertEquals("lateral", watch.workout!!.exercise!!.id)
    }

    @Test
    fun `the end reaches both, and saving beats dropping`() {
        val (_, phone, watch) = pair()
        phone.act { it.complete(phone.time) }
        watch.hear(phone.told!!)
        val dropped = phone.ledger.ended(LiveEnd.Dropped)!!
        val saved = watch.ledger.ended(LiveEnd.Saved)!!
        assertEquals(LiveEnd.Saved, dropped.with(saved).end)
        assertEquals(LiveEnd.Saved, saved.with(dropped).end)
        assertNull("it only ends once", phone.ledger.ended(LiveEnd.Saved))
        assertEquals(LiveEnd.Saved, phone.ledger.remote(saved)!!.end)
    }

    @Test
    fun `two started apart keep the one with something done`() {
        val now = 1_000_000L
        val empty = WatchWorkout.start("a", routine, 90, now).toLive(now)
        val later = WatchWorkout.start("b", routine, 90, now + 60_000).toLive(now)
        val worked = WatchWorkout.start("c", routine, 90, now - 60_000).complete(now).toLive(now)
        assertTrue(yields(empty, worked))
        assertFalse(yields(worked, empty))
        assertTrue("with nothing done, the last one started", yields(empty, later))
        assertFalse(yields(later, empty))
        assertFalse("with something in both, both stay", yields(worked, worked.copy(id = "d")))
    }

    @Test
    fun `a restarted app goes on where it was, telling only what it had not told`() {
        val (world, phone, watch) = pair()
        phone.act { it.complete(phone.time) }
        val reopened = LiveLedger { world.now }.apply { recall(phone.told) }
        assertNull(reopened.local(phone.workout!!.toLive(world.now)))
        world.now += 100_000
        val more = reopened.local(phone.workout!!.endRest().complete(world.now).toLive(world.now))
        assertNotNull(more)
        watch.hear(phone.told!!)
        watch.hear(more!!)
        assertEquals(2, watch.workout!!.setsDone)
    }

    @Test
    fun `it survives being written down`() {
        val (world, phone, _) = pair()
        phone.act { it.complete(phone.time).effort(1) }
        val told = phone.told!!
        assertEquals(told, WatchJson.decodeFromString(LiveWorkout.serializer(), unpacked(packed(WatchJson.encodeToString(LiveWorkout.serializer(), told)))))
        assertTrue(world.now > 0)
    }

    /** Los dos tocando a la vez, con mensajes que tardan, se adelantan unos a otros o no llegan hasta el final. */
    @Test
    fun `however it is used, both end up the same and no set is lost`() {
        repeat(400) { seed ->
            val random = Random(seed)
            val (world, phone, watch) = pair(skew = random.nextLong(-900, 900))
            val done = mutableSetOf<Pair<String, Int>>()
            var undone = false
            repeat(60) {
                world.now += random.nextLong(50, 20_000)
                val one = if (random.nextBoolean()) phone else watch
                val other = if (one === phone) watch else phone
                when (random.nextInt(10)) {
                    0, 1, 2 -> one.act { workout -> workout.now?.let { at -> done += workout.exercises[at.exercise].id to workout.exercises[at.exercise].sets[at.set].number }; workout.endRest().complete(one.time) }
                    3 -> one.act { it.with(reps = random.nextInt(1, 15)) }
                    4 -> one.act { it.with(weight = random.nextInt(10, 90).toDouble()) }
                    5 -> one.act { if (random.nextInt(4) == 0) { undone = true; it.undo() } else it.effort(random.nextInt(5)) }
                    6 -> one.act { if (it.isPaused) it.resume(one.time) else it.pause(one.time) }
                    7 -> one.act { if (random.nextBoolean()) it.moveRest(15, one.time) else it.endRest() }
                    8 -> one.act { it.jumpTo(random.nextInt(3)) }
                    else -> Unit
                }
                if (random.nextInt(3) > 0) other.told?.let(one::hear)
            }
            repeat(3) {
                watch.told?.let(phone::hear)
                phone.told?.let(watch::hear)
            }
            assertEquals("seed $seed", phone.workout!!.looks(world.now), watch.workout!!.looks(world.now))
            if (!undone) assertEquals("seed $seed", done, phone.workout!!.toLive(world.now).sets.filter { it.isDone }.map { it.key }.toSet())
        }
    }
}
