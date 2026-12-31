package com.schwarckstudio.lionfitness.wear.surfaces

import android.app.Application
import android.graphics.Bitmap
import com.schwarckstudio.lionfitness.watch.WatchDay
import com.schwarckstudio.lionfitness.watch.WatchExercise
import com.schwarckstudio.lionfitness.watch.WatchPlan
import com.schwarckstudio.lionfitness.watch.WatchRecord
import com.schwarckstudio.lionfitness.watch.WatchRoutine
import com.schwarckstudio.lionfitness.watch.WatchSet
import com.schwarckstudio.lionfitness.watch.WatchStats
import com.schwarckstudio.lionfitness.watch.WatchWeek
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Pinta cada widget y lo deja en build/widgets: de ahí salen las imágenes que enseña el reloj al elegirlos (res/drawable-nodpi). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = Application::class, qualifiers = "es")
class PainterTest {
    private val context = RuntimeEnvironment.getApplication()
    private val chest = mapOf("CHEST_UPPER" to 1f, "CHEST_MIDDLE" to 1f, "CHEST_LOWER" to 1f, "DELT_FRONT" to 1f, "DELT_SIDE" to 1f, "TRICEPS_LATERAL" to 0.6f)
    private val back = mapOf("LATISSIMUS" to 1f, "RHOMBOIDS" to 1f, "TRAPS_MIDDLE" to 1f, "TERES_MAJOR" to 1f)
    private val legs = mapOf("RECTUS_FEMORIS" to 1f, "VASTUS_LATERALIS" to 1f, "VASTUS_MEDIALIS" to 1f)
    private val press = WatchExercise("a", "Press de banca", "PressFlatBb", sets = List(4) { WatchSet(it + 1, weight = 67.5, reps = 6) }, parts = chest)
    private val push = WatchRoutine("r1", "Empuje", Blue, "PressFlatBb", minutes = 60, exercises = listOf(press), parts = chest)
    private fun day(name: String, color: Int, parts: Map<String, Float>, isDone: Boolean, isBack: Boolean = false) = WatchDay(name, color, parts, isBack, 5, 60, isDone)
    private val plan = WatchPlan(
        System.currentTimeMillis(), listOf(push), "r1", week = WatchWeek(
            listOf(day("Empuje", Blue, chest, true), null, day("Tirón", Red, back, true, true), day("Pierna", Orange, legs, false), null, day("Torso", Purple, chest, false), null), kilos = 11_950.0, sets = 31, minutes = 107
        ), stats = WatchStats(6, listOf(6_200.0, 8_100.0, 7_400.0, 0.0, 9_300.0, 10_100.0, 9_800.0, 11_950.0), chest + back.mapValues { 0.7f } + mapOf("BICEPS_LONG" to 0.4f, "RECTUS_ABDOMINIS" to 0.2f), WatchRecord("Press de banca", 82.5, 5, parts = chest, color = Blue))
    )

    private fun Bitmap.kept(name: String) = apply { File("build/widgets").apply { mkdirs() }.resolve("$name.png").outputStream().use { compress(Bitmap.CompressFormat.PNG, 100, it) } }
    private fun Bitmap.colours(): Int = (0 until width step 8).flatMap { x -> (0 until height step 8).map { getPixel(x, it) } }.toSet().size

    @Test
    fun `each widget is painted at the size the watch asks for`() {
        val painter = Painter(context)
        val glance = glanceOf(context, plan, null)
        for ((name, size) in listOf("small" to Painter.Small, "large" to Painter.Large)) {
            for ((which, image) in listOf("next" to painter.next(glance, size), "week" to painter.week(plan, size), "body" to painter.body(plan, size), "kilos" to painter.kilos(plan, size), "streak" to painter.streak(plan, size), "record" to painter.record(plan, size))) {
                image.kept("widget_${which}_$name")
                assertEquals(size.width.toInt() to size.height.toInt(), image.width to image.height)
                assertTrue("$which $name is blank", image.colours() > 40)
            }
        }
        painter.face(glance!!).kept("face")
        painter.medal(glance, 120).kept("medal")
        painter.next(null, Painter.Large).kept("empty")
    }

    @Test
    fun `it says today only when the plan is from today`() {
        assertEquals("Hoy te toca", glanceOf(context, plan, null)?.label)
        assertEquals("Lo siguiente", glanceOf(context, plan.copy(sentAt = plan.sentAt - 3 * 86_400_000L), null)?.label)
        assertEquals("Lo siguiente", glanceOf(context, plan.copy(todayId = null), null)?.label)
        assertNull(glanceOf(context, WatchPlan(0), null))
        assertNull(glanceOf(context, null, null))
    }

    private companion object {
        const val Blue = 0xFF2468F2.toInt()
        const val Red = 0xFFC72F5E.toInt()
        const val Orange = 0xFFC2560A.toInt()
        const val Purple = 0xFF8A3BC9.toInt()
    }
}
