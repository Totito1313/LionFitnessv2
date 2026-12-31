package com.schwarckstudio.lionfitness.ui.components.phone

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.test.core.app.ApplicationProvider
import com.schwarckstudio.lionfitness.data.local.entity.RoutineSetEntity
import com.schwarckstudio.lionfitness.data.model.BodyForm
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.domain.logic.bodyWork
import com.schwarckstudio.lionfitness.domain.model.PlannedLine
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.ui.components.exercises.loadBody
import com.schwarckstudio.lionfitness.ui.theme.Appearance
import com.schwarckstudio.lionfitness.ui.theme.DesignTokens
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.ui.theme.lionColors
import java.io.File
import org.junit.Assert.assertEquals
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

    private val legs = routine("legs", "Pierna A", "RECTUS_FEMORIS VASTUS_LATERALIS VASTUS_MEDIALIS ~GLUTE_MAX")
    private fun art(dark: Boolean = false) = PhoneArt(ApplicationProvider.getApplicationContext(), lionColors(dark, Appearance()), Appearance(), DesignTokens(), BodyForm.Male)

    @Before fun load() = loadBody(BodyForm.Male)

    private fun ImageBitmap.kept(name: String): Bitmap = asAndroidBitmap().also { image ->
        val file = File("build/phone_art/$name.png").apply { parentFile!!.mkdirs() }
        file.outputStream().use { image.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    fun `shortcuts fill their square, since the phone cuts them`() {
        val image = art().shortcut(legs).kept("shortcut_routine")
        assertEquals(255, Color.alpha(image.getPixel(0, 0)))
        art().shortcut(UiIcons.Barbell).kept("shortcut_free")
        art().shortcut(UiIcons.Scale).kept("shortcut_weight")
    }
}
