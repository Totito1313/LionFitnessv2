package com.schwarckstudio.lionfitness.ui.components.phone

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Color
import com.schwarckstudio.lionfitness.domain.logic.GlanceRecord
import com.schwarckstudio.lionfitness.domain.model.Mark
import androidx.compose.ui.geometry.Rect
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.schwarckstudio.lionfitness.data.local.entity.RoutineSetEntity
import com.schwarckstudio.lionfitness.data.model.BodyForm
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.domain.logic.GlanceDay
import com.schwarckstudio.lionfitness.domain.logic.PhoneGlance
import com.schwarckstudio.lionfitness.domain.logic.Upcoming
import com.schwarckstudio.lionfitness.domain.logic.bodyWork
import com.schwarckstudio.lionfitness.domain.logic.strongest
import com.schwarckstudio.lionfitness.domain.model.PlannedLine
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.service.PhonePiece
import com.schwarckstudio.lionfitness.ui.components.exercises.loadBody
import com.schwarckstudio.lionfitness.ui.theme.Appearance
import com.schwarckstudio.lionfitness.ui.theme.DesignTokens
import com.schwarckstudio.lionfitness.ui.theme.lionColors
import java.io.File
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Each widget is also left in build/phone_art, to look at it. The previews the phone shows when picking one come from there: res/drawable-nodpi and drawable-en-nodpi. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, sdk = [35], qualifiers = "es-rES-w411dp-h891dp-xhdpi")
class PillArtTest {
    private fun routine(id: String, name: String, parts: String) =
        RoutineLook(id, name, minutes = 60, exercises = listOf(PlannedLine(id, name, bodyWork(null, parts = parts), Measure.WEIGHT, List(4) { RoutineSetEntity(routineId = id, exerciseId = id, setNumber = it + 1, repsMin = 8) })))

    private val push = routine("push", "Empuje A", "CHEST_MIDDLE ~DELT_FRONT ~TRICEPS_LATERAL")
    private val pull = routine("pull", "Tirón A", "LATISSIMUS RHOMBOIDS ~BICEPS_LONG")
    private val legs = routine("legs", "Pierna A", "RECTUS_FEMORIS VASTUS_LATERALIS VASTUS_MEDIALIS ~GLUTE_MAX")
    private val days = listOf(GlanceDay(push, true), GlanceDay(pull, true), GlanceDay(legs, false), GlanceDay(null, false), GlanceDay(push, false), GlanceDay(null, false), GlanceDay(null, false))
    private val glance = PhoneGlance(
        Upcoming(0, push), days, today = 2, workouts = 2, planned = 4, streak = 8, bestStreak = 14, weeks = listOf(true, false, true, true, true, true, true, true, true, true, true, true),
        kilos = listOf(18200.0, 21400.0, 19800.0, 24100.0, 22600.0, 27300.0, 25900.0, 26030.0), kilosBefore = 23100.0, strength = listOf(100.0, 100.4, 100.9, 100.7, 101.8, 102.6, 102.9, 103.3), strengthChange = 3.3,
        work = listOf(push.work, pull.work).strongest(), date = LocalDate.of(2026, 12, 23), sets = 31, minutes = 107, record = GlanceRecord("Press de banca", Mark(82.5, 5), push.work),
        heat = listOf(1 to 2, 4 to 2, 5 to 1, 7 to 3, 8 to 2, 9 to 4, 11 to 2, 12 to 3, 14 to 2, 15 to 2, 16 to 4, 18 to 1, 21 to 2, 22 to 3, 23 to 4).associate { (day, heat) -> LocalDate.of(2026, 12, day) to heat }
    )
    private fun art() = PillArt(ApplicationProvider.getApplicationContext(), lionColors(true, Appearance()), Appearance(), DesignTokens(), BodyForm.Male)

    @Before fun load() = loadBody(BodyForm.Male)

    private fun ImageBitmap.kept(name: String): Bitmap = asAndroidBitmap().also { image ->
        val file = File("build/phone_art/$name.png").apply { parentFile!!.mkdirs() }
        file.outputStream().use { image.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** Los huecos que da una pantalla de inicio de cuatro columnas, en un teléfono grande. */
    private val sizes = mapOf(
        "2x1" to DpSize(163.dp, 88.dp), "3x1" to DpSize(252.dp, 88.dp), "4x1" to DpSize(345.dp, 88.dp), "2x2" to DpSize(163.dp, 186.dp), "3x2" to DpSize(252.dp, 186.dp), "4x2" to DpSize(345.dp, 186.dp), "4x4" to DpSize(345.dp, 384.dp)
    )
    private val all: Map<String, PillArt.(PhoneGlance, DpSize) -> ImageBitmap> = mapOf<String, PillArt.(PhoneGlance, DpSize) -> ImageBitmap>("next" to PillArt::next) + PhonePiece.entries.associate { it.name.lowercase() to it.paint }

    /** Si una caja de texto, sin el aire de arriba y de abajo de la letra, no toca la curva de las esquinas. */
    private fun PillArt.keeps(box: Rect): Boolean = (box.height * 0.2f).let { air ->
        listOf(box.top + air, box.bottom - air).all { y -> PillArt.curveAt(y, canvas.height, round).let { box.left >= it + 3f && box.right <= canvas.width - it - 3f } }
    }

    @Test
    fun `nothing written is lost in the round ends, in any size`() {
        val long = "Elevaciones laterales en máquina"
        val heavy = glance.copy(next = Upcoming(0, legs.copy(name = long)), workouts = 12, planned = 14, streak = 128, bestStreak = 143, kilos = glance.kilos + 1_126_030.0, sets = 131, minutes = 1_107, record = GlanceRecord(long, Mark(182.5, 12), push.work))
        val cases = mapOf("usual" to glance, "heavy" to heavy, "later" to glance.copy(next = Upcoming(2, legs)), "new" to PhoneGlance(date = glance.date))
        all.forEach { (which, paint) ->
            sizes.forEach { (name, size) ->
                cases.forEach { (case, shown) ->
                    val art = art()
                    val image = art.paint(shown, size)
                    if (case == "usual") image.kept("${which}_$name")
                    assertTrue(art.written.isNotEmpty())
                    art.written.forEach { assertTrue("$which $name $case loses $it of ${art.canvas}", art.keeps(it)) }
                    if (case == "usual") assertEquals("$which $name", emptyList<String>(), art.cut)
                }
            }
        }
    }

    @Test
    fun `it is as round as a pill and wears the colour of the day`() {
        val image = art().next(glance, sizes.getValue("4x1")).kept("next_4x1")
        assertEquals("two pixels each dp", 690 to 176, image.width to image.height)
        assertEquals(Color.TRANSPARENT, image.getPixel(0, 0))
        assertEquals("the corner is half a circle", Color.TRANSPARENT, image.getPixel(image.height / 8, image.height / 8))
        assertNotEquals(Color.TRANSPARENT, image.getPixel(3, image.height / 2))
        assertNotEquals(image.getPixel(12, image.height / 2), art().next(glance.copy(next = Upcoming(0, legs)), sizes.getValue("4x1")).asAndroidBitmap().getPixel(12, image.height / 2))
    }

    @Test
    fun `what can be tapped to start is drawn, and only today`() {
        assertEquals(listOf(false, false, false, true, true, true, true), sizes.values.map(PillArt::hasButton))
        assertTrue(PillArt.startsHere(glance) && PillArt.startsHere(PhoneGlance()))
        assertEquals(false, PillArt.startsHere(glance.copy(next = Upcoming(1, legs))))
        PhonePiece.entries.forEach { assertTrue("it is also told: ${it.name}", art().said(it, glance).contains(", ")) }
    }

    @Test
    @Config(qualifiers = "en-rUS-w411dp-h891dp-xhdpi")
    fun `they speak the language of the app`() {
        val here = glance.copy(next = Upcoming(0, push.copy(name = "Push A")), record = GlanceRecord("Bench press", Mark(82.5, 5), push.work))
        all.forEach { (which, paint) -> assertNotEquals(0, art().paint(here, sizes.getValue(if (which == "next") "3x2" else if (which == "week") "3x1" else "2x1")).kept("${which}_en").width) }
    }
}
