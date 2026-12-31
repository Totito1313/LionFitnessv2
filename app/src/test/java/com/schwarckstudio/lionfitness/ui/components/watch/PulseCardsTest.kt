package com.schwarckstudio.lionfitness.ui.components.watch

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.watch.PulseLine
import com.schwarckstudio.lionfitness.watch.PulseZone
import java.io.File
import kotlin.math.sin
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The pictures are left in build/phone_art. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, sdk = [35], qualifiers = "es-rES-w411dp-h420dp-xhdpi")
class PulseCardsTest {
    @get:Rule val compose = createComposeRule()

    /** A 50 minute workout: up in each set, down in each rest, and a pause in the middle. */
    private val line = PulseLine(step = 40_000, beats = List(75) { if (it in 38..42) 0 else (104 + it * 0.4 + 24 * sin(it * 0.9)).toInt() })
    private val sets = List(16) { it * 180_000L + 120_000 }
    private val zones = PulseZone.entries.zip(listOf(610L, 905L, 840L, 312L, 24L)).toMap()

    private fun show(line: PulseLine?, zones: Map<PulseZone, Long>, dark: Boolean = false) = compose.setContent {
        LionFitnessTheme(darkTheme = dark) { Surface(Modifier.fillMaxWidth(), color = LionTheme.colors.Background) { Column(Modifier.padding(16.dp)) { PulseCards(118, 158, line, zones, sets, margin = 16.dp) } } }
    }

    private fun keep(name: String) {
        compose.waitForIdle()
        val file = File("build/phone_art/$name.png").apply { parentFile!!.mkdirs() }
        file.outputStream().use { compose.onRoot().captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    fun `a touch tells the pulse of that moment`() {
        show(line, zones)
        compose.onNodeWithText("Cada punto, una serie").assertIsDisplayed()
        compose.onNodeWithText("50:00").assertIsDisplayed()
        keep("pulse_light")
        compose.onNodeWithContentDescription("Curva del pulso", substring = true).performTouchInput { click(Offset(2f, centerY)) }
        compose.onNodeWithText("0:00  ·  104 ppm").assertIsDisplayed()
        keep("pulse_picked")
    }

    @Test
    fun `swiping shows the zones`() {
        show(line, zones, dark = true)
        keep("pulse_dark")
        compose.onNodeWithContentDescription("Curva del pulso", substring = true).performTouchInput { swipeLeft() }
        compose.waitForIdle()
        compose.onNodeWithText("Tus zonas").assertIsDisplayed()
        compose.onNodeWithText("Sobre todo, suave").assertIsDisplayed()
        keep("pulse_zones_dark")
    }

    @Test
    fun `a calm workout still has its zones, and an old one only what it knew`() {
        show(line, emptyMap())
        compose.onNodeWithContentDescription("Curva del pulso", substring = true).performTouchInput { swipeLeft() }
        compose.waitForIdle()
        compose.onNodeWithText("No llegaste a la primera").assertIsDisplayed()
        keep("pulse_calm")
    }

    @Test
    fun `without a line nothing is made up`() {
        show(null, emptyMap())
        compose.onNodeWithText("118 ppm").assertIsDisplayed()
        compose.onNodeWithContentDescription("Curva del pulso", substring = true).assertDoesNotExist()
        compose.onNodeWithText("Tus zonas").assertDoesNotExist()
    }
}
