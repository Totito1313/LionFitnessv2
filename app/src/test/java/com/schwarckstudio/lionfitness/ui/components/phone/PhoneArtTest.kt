package com.schwarckstudio.lionfitness.ui.components.phone

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.schwarckstudio.lionfitness.data.local.entity.RoutineSetEntity
import com.schwarckstudio.lionfitness.data.model.BodyForm
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.domain.logic.bodyWork
import com.schwarckstudio.lionfitness.domain.logic.GlanceDay
import com.schwarckstudio.lionfitness.domain.logic.PhoneGlance
import com.schwarckstudio.lionfitness.domain.logic.Upcoming
import com.schwarckstudio.lionfitness.domain.model.PlannedLine
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.ui.components.exercises.colorIn
import com.schwarckstudio.lionfitness.ui.components.exercises.loadBody
import com.schwarckstudio.lionfitness.ui.theme.Appearance
import com.schwarckstudio.lionfitness.ui.theme.DesignTokens
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.ui.theme.lionColors
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Each picture is also left in build/phone_art, to look at it. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, sdk = [35], qualifiers = "es-rES-w411dp-h891dp-xhdpi")
class PhoneArtTest {
    private fun routine(id: String, name: String, parts: String) =
        RoutineLook(id, name, minutes = 60, exercises = listOf(PlannedLine(id, name, bodyWork(null, parts = parts), Measure.WEIGHT, List(4) { RoutineSetEntity(routineId = id, exerciseId = id, setNumber = it + 1, repsMin = 8) })))

    private val push = routine("push", "Empuje A", "CHEST_MIDDLE ~DELT_FRONT ~TRICEPS_LATERAL")
    private val pull = routine("pull", "Tirón A", "LATISSIMUS RHOMBOIDS ~BICEPS_LONG")
    private val legs = routine("legs", "Pierna A", "RECTUS_FEMORIS VASTUS_LATERALIS VASTUS_MEDIALIS ~GLUTE_MAX")
    private val days = listOf(GlanceDay(push, true), GlanceDay(pull, true), GlanceDay(legs, false), GlanceDay(null, false), GlanceDay(push, false), GlanceDay(null, false), GlanceDay(null, false))
    private val glance = PhoneGlance(Upcoming(0, legs), days, today = 2, workouts = 2, planned = 4, streak = 8)
    private fun art(dark: Boolean = false) = PhoneArt(ApplicationProvider.getApplicationContext(), lionColors(dark, Appearance()), Appearance(), DesignTokens(), BodyForm.Male)

    @Before fun load() = loadBody(BodyForm.Male)

    private fun ImageBitmap.kept(name: String): Bitmap = asAndroidBitmap().also { image ->
        val file = File("build/phone_art/$name.png").apply { parentFile!!.mkdirs() }
        file.outputStream().use { image.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    fun `next wears the colour of the routine and leaves its corners clear`() {
        val image = art().next(glance, DpSize(330.dp, 160.dp)).kept("next_wide")
        assertEquals("two pixels each dp", 660 to 320, image.width to image.height)
        assertEquals(Color.TRANSPARENT, image.getPixel(0, 0))
        assertEquals(legs.colorIn(lionColors(false, Appearance())).toArgb(), image.getPixel(image.width / 2, 4))
        art().next(glance, DpSize(160.dp, 160.dp)).kept("next_small")
        art().next(glance.copy(next = Upcoming(2, legs.copy(name = "Espalda y hombros con barra fija"))), DpSize(330.dp, 160.dp)).kept("next_long")
        art().next(PhoneGlance(), DpSize(330.dp, 160.dp)).kept("next_no_plan")
    }

    @Test
    fun `the week follows the theme of the phone`() {
        val light = art().week(glance, DpSize(330.dp, 160.dp)).kept("week_light")
        val dark = art(dark = true).week(glance, DpSize(330.dp, 160.dp)).kept("week_dark")
        assertNotEquals(light.getPixel(light.width / 2, 4), dark.getPixel(dark.width / 2, 4))
        art().week(glance.copy(streak = 0), DpSize(330.dp, 118.dp)).kept("week_low")
        art().week(glance, DpSize(330.dp, 72.dp)).kept("week_row")
    }

    /** These are also the previews the phone shows when picking a widget: res/drawable-nodpi and drawable-en-nodpi. */
    @Test
    @Config(qualifiers = "en-rUS-w411dp-h891dp-xhdpi")
    fun `they speak the language of the app`() {
        val here = art().next(glance.copy(next = Upcoming(0, legs.copy(name = "Legs A"))), DpSize(330.dp, 160.dp)).kept("next_wide_en")
        assertNotEquals(0, here.width)
        art().week(glance, DpSize(330.dp, 160.dp)).kept("week_light_en")
    }

    @Test
    fun `shortcuts fill their square, since the phone cuts them`() {
        val image = art().shortcut(legs).kept("shortcut_routine")
        assertEquals(255, Color.alpha(image.getPixel(0, 0)))
        art().shortcut(UiIcons.Barbell).kept("shortcut_free")
        art().shortcut(UiIcons.Scale).kept("shortcut_weight")
    }
}
