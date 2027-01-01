package com.schwarckstudio.lionfitness.wear.surfaces

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import com.schwarckstudio.lionfitness.watch.WatchDay
import com.schwarckstudio.lionfitness.watch.WatchExercise
import com.schwarckstudio.lionfitness.watch.WatchPlan
import com.schwarckstudio.lionfitness.watch.WatchRecord
import com.schwarckstudio.lionfitness.watch.WatchRoutine
import com.schwarckstudio.lionfitness.watch.WatchSet
import com.schwarckstudio.lionfitness.watch.WatchStats
import com.schwarckstudio.lionfitness.watch.WatchWeek
import java.io.File
import java.time.LocalDate
import kotlin.math.sqrt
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
    fun `each watch face gets its picture, also with nothing trained yet`() {
        val today = LocalDate.now()
        val heat = List(today.lengthOfMonth()) { if (it + 1 > today.dayOfMonth || it % 7 in listOf(1, 4, 6)) 0 else 1 + it * 5 % 4 }
        val full = plan.copy(stats = plan.stats.copy(heat = heat, heatMonth = today.year * 12 + today.monthValue))
        val glance = glanceOf(context, plan, null)!!
        for ((which, one) in listOf("" to full, "_none" to null)) {
            val painter = Painter(context)
            val pictures = mapOf("figure" to painter.figure(one), "month" to painter.month(one), "pills" to painter.pills(one), "board" to painter.board(one))
            for ((name, image) in pictures) { image.kept("face_$name$which"); assertTrue("$name$which is blank", image.colours() > 3) }
        }
        val painter = Painter(context)
        for ((name, image) in mapOf("depth" to painter.depth(glance), "depth_body" to painter.depthBody(glance), "iron" to painter.iron(glance))) { image.kept("face_$name"); assertTrue("$name is blank", image.colours() > 10) }
        // Con un color muy oscuro el cuerpo también se ve: sin nada encendido, y aun así no se confunde con el negro
        val navy = full.copy(routines = listOf(push.copy(color = 0xFF0A2F6B.toInt())), stats = WatchStats())
        val figure = Painter(context).figure(navy).apply { kept("face_figure_navy") }
        val bodyPixel = figure.getPixel(figure.width / 2, figure.height * 3 / 10)
        assertTrue("the body is lost in the dark", maxOf(bodyPixel shr 16 and 255, bodyPixel shr 8 and 255, bodyPixel and 255) > 90)
        // Un mes que no es este no se enseña como si lo fuera
        assertTrue(Painter(context).month(full.copy(stats = full.stats.copy(heatMonth = 1))).sameAs(Painter(context).month(full.copy(stats = full.stats.copy(heat = emptyList())))))
    }

    @Test
    fun `each bubble is an image of its own, the same for every watch face`() {
        val painter = Painter(context)
        val training = AtAGlance("Press de banca", "Serie 2 de 4", "", Blue, chest, false, false, isTraining = true, mark = "2/4")
        val bubbles = mapOf(
            "next" to painter.medal(glanceOf(context, plan, null)!!), "training" to painter.medal(training), "week" to painter.weekBubble(plan), "kilos" to painter.kilosBubble(plan), "streak" to painter.streakBubble(plan),
            "record" to painter.recordBubble(plan), "muscles" to painter.musclesBubble(plan), "none" to painter.recordBubble(plan.copy(stats = WatchStats()))
        )
        for ((name, image) in bubbles) {
            image.kept("bubble_$name")
            assertEquals(Painter.BubbleWide.toInt(), image.width)
            assertTrue("$name is blank", image.colours() > 20)
            assertEquals("$name fills its circle and nothing else", listOf(0, 255), listOf(image.getPixel(2, 2) ushr 24, image.getPixel(120, 8) ushr 24))
        }
    }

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
        painter.days(plan.week!!, Blue).kept("days")
        painter.board(plan).kept("board")
        painter.next(null, Painter.Large).kept("empty")
    }

    /** Si una caja de texto, sin el aire de arriba y de abajo de la letra, queda dentro de la píldora de [tall] de alto. */
    private fun Rect.isInPill(tall: Float): Boolean {
        val round = minOf(tall, Painter.Wide) / 2
        val air = height * 0.2f
        return listOf(top + air, bottom - air).all { y ->
            val away = if (y < round) round - y else if (y > tall - round) y - (tall - round) else 0f
            val side = round - sqrt((round * round - away * away).coerceAtLeast(0f))
            left >= side + 3f && right <= Painter.Wide - side - 3f
        }
    }

    @Test
    fun `nothing written is lost in the round ends of the widget`() {
        val painter = Painter(context)
        val long = "Elevaciones laterales en máquina"
        val resting = AtAGlance(long, "Serie 12 de 12", "Descanso hasta las 18:45", Blue, chest, true, false, isTraining = true)
        val heavy = plan.copy(week = plan.week!!.copy(kilos = 112_950.0, sets = 131, minutes = 1_107), stats = plan.stats.copy(streak = 128, kilos = plan.stats.kilos + 112_950.0, record = plan.stats.record!!.copy(exercise = long, weight = 182.5, reps = 12)))
        // El de su reloj, el de uno más pequeño, y el mosaico redondo de los que no tienen widgets
        for (size in listOf(Painter.Small, Painter.Large, Size(408f, 160f), Size(408f, 296f), Size(450f, 450f))) {
            val tall = size.height * Painter.Wide / size.width
            for ((which, paint) in listOf<Pair<String, () -> Unit>>(
                "next" to { painter.next(resting, size) }, "today" to { painter.next(glanceOf(context, plan, null), size) }, "none" to { painter.next(null, size) }, "week" to { painter.week(heavy, size) }, "body" to { painter.body(heavy, size) },
                "kilos" to { painter.kilos(heavy, size) }, "streak" to { painter.streak(heavy, size) }, "record" to { painter.record(heavy, size) }, "no record" to { painter.record(plan.copy(stats = WatchStats()), size) }
            )) {
                paint()
                assertTrue(painter.written.isNotEmpty())
                painter.written.forEach { assertTrue("$which at $size loses $it", it.isInPill(tall)) }
                if (which == "today" || which == "week") assertEquals("$which at $size", emptyList<String>(), painter.cut)
            }
        }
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
