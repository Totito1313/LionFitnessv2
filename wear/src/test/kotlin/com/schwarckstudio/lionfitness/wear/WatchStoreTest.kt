package com.schwarckstudio.lionfitness.wear

import com.schwarckstudio.lionfitness.watch.DoneOnWatch
import com.schwarckstudio.lionfitness.watch.DoneSet
import com.schwarckstudio.lionfitness.watch.WatchExercise
import com.schwarckstudio.lionfitness.watch.WatchPaths
import com.schwarckstudio.lionfitness.watch.WatchPlan
import com.schwarckstudio.lionfitness.watch.WatchRoutine
import com.schwarckstudio.lionfitness.watch.WatchSet
import com.schwarckstudio.lionfitness.watch.WatchWorkout
import com.schwarckstudio.lionfitness.wear.data.WatchStore
import com.schwarckstudio.lionfitness.wear.ui.figureResource
import com.schwarckstudio.lionfitness.wear.ui.inTwo
import com.schwarckstudio.lionfitness.wear.ui.sizeAt
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
class WatchStoreTest {
    @get:Rule val folder = TemporaryFolder()

    private val routine = WatchRoutine("r", "Empuje", 1, "PressFlatBb", exercises = listOf(WatchExercise("a", "Press", "PressFlatBb", sets = listOf(WatchSet(1, weight = 60.0, reps = 8)))))
    private fun done(id: String) = DoneOnWatch(id, "r", "Empuje", 1, 2, 60, listOf(DoneSet("a", 1, weight = 60.0, reps = 8)))

    @Test
    fun `a watch that turns off goes on where it was`() = runBlocking {
        val workout = WatchWorkout.start("w", routine, 90, 1_000)
        WatchStore(folder.root).keepWorkout(workout)
        assertEquals(workout, WatchStore(folder.root).workout.value)
    }

    @Test
    fun `a finished workout waits until the phone has it`() = runBlocking {
        val store = WatchStore(folder.root)
        store.keepWorkout(WatchWorkout.start("w", routine, 90, 1_000))
        store.finish(done("w"))
        store.finish(done("w"))
        assertNull(store.workout.value)
        assertEquals(listOf("w"), WatchStore(folder.root).waiting.value.map { it.id })
        store.delivered("w")
        assertEquals(emptyList<DoneOnWatch>(), WatchStore(folder.root).waiting.value)
    }

    @Test
    fun `an old plan that arrives late does not win`() = runBlocking {
        val store = WatchStore(folder.root)
        store.keepPlan(WatchPlan(20, listOf(routine)))
        store.keepPlan(WatchPlan(10))
        assertEquals(20L, WatchStore(folder.root).plan.value?.sentAt)
    }

    @Test
    fun `a broken file is as if there were none`() {
        File(folder.root, "plan.json").writeText("{no")
        assertNull(WatchStore(folder.root).plan.value)
    }

    @Test
    fun `every figure of the phone has its drawing here`() {
        val context = RuntimeEnvironment.getApplication()
        val names = Regex("(\\w+)\\(R\\.drawable\\.(\\w+)\\)").findAll(File("../app/src/main/java/com/schwarckstudio/lionfitness/ui/components/exercises/ExerciseFigure.kt").readText()).toList()
        assertTrue(names.size > 600)
        assertEquals(emptyList<String>(), names.filter { figureResource(it.groupValues[1]) != it.groupValues[2] }.map { "${it.groupValues[1]} ${it.groupValues[2]} ${figureResource(it.groupValues[1])}" })
        assertTrue(context.resources.getIdentifier("fig_press_flat_bb", "drawable", "com.schwarckstudio.lionfitness.wear") != 0 || context.resources.getIdentifier("fig_press_flat_bb", "drawable", context.packageName) != 0)
    }

    @Test
    fun `a long routine name breaks into two even lines`() {
        assertEquals(listOf("Empuje"), inTwo("Empuje"))
        assertEquals(listOf("Torso", "completo"), inTwo("Torso completo"))
        assertEquals(listOf("Pierna y", "glúteo pesado"), inTwo("Pierna y glúteo pesado"))
        assertEquals(listOf("Calistenia"), inTwo("Calistenia"))
    }

    @Test
    fun `the shrinker keeps what is only found by name`() {
        val kept = File("src/main/res/raw/keep.xml").readText()
        assertTrue("@drawable/fig_*" in kept)
        assertTrue("@array/android_wear_capabilities" in kept)
        assertTrue("<item>${WatchPaths.CAPABILITY_WATCH}</item>" in File("src/main/res/values/wear.xml").readText())
    }

    @Test
    fun `rows shrink as they do in the settings of the watch`() {
        // Medido en un Galaxy Watch9: a cuánto del centro y de qué tamaño
        val measured = listOf(0f to 1f, 0.43f to 0.99f, 0.55f to 0.96f, 0.67f to 0.927f, 0.76f to 0.873f, 0.86f to 0.804f, 0.95f to 0.72f)
        measured.forEach { (away, size) ->
            assertEquals("at $away", size, sizeAt(away), 0.012f)
            assertEquals("the same above and below", sizeAt(away), sizeAt(-away), 0f)
        }
        val going = (0..130).map { sizeAt(it / 100f) }
        assertEquals("never grows on the way out", going.sortedDescending(), going)
        assertTrue(going.last() > 0.4f)
    }
}
