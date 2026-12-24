package com.schwarckstudio.lionfitness.ui.screens.home

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.domain.logic.GoalProgress
import com.schwarckstudio.lionfitness.domain.logic.SetGoal
import com.schwarckstudio.lionfitness.domain.logic.WeekRecap
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import java.io.File
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** It only shows up on Sundays, so this is where to look at it: the pictures are left in build/phone_art. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, sdk = [35], qualifiers = "es-rES-w411dp-h620dp-xhdpi")
class WeekRecapCardTest {
    @get:Rule val compose = createComposeRule()
    private val recap = WeekRecap(LocalDate.of(2026, 12, 14), 3, 4, 28_450.0, 1_240.0, 2, GoalProgress(Muscle.QUADS, 4f, SetGoal(10, 20)), reachedAll = false)
    private val done = mutableListOf<Any>()

    private fun show(recap: WeekRecap, dark: Boolean, name: String) {
        compose.setContent {
            LionFitnessTheme(darkTheme = dark) { Surface(color = LionTheme.colors.Background) { Column(Modifier.padding(LionTheme.tokens.card.gap.dp)) { WeekRecapCard(recap, { done += "hide" }, { done += "open" }) { done += it } } } }
        }
        val file = File("build/phone_art/$name.png").apply { parentFile!!.mkdirs() }
        file.outputStream().use { compose.onRoot().captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    fun `it tells the week and makes the routine for what fell short`() {
        show(recap, dark = false, name = "recap_light")
        compose.onNodeWithText("3 de 4").assertIsDisplayed()
        compose.onNodeWithText("Hacer una rutina").performClick()
        compose.onNodeWithContentDescription("Quitar el resumen").performClick()
        assertEquals(listOf<Any>(Muscle.QUADS, "hide"), done)
    }

    @Test
    fun `with everything reached it says so and asks for nothing`() {
        show(recap.copy(gap = null, reachedAll = true, workouts = 5, change = -800.0), dark = true, name = "recap_dark")
        compose.onNodeWithText("Todos tus músculos llegaron a su meta.").assertIsDisplayed()
        compose.onNodeWithText("5").assertIsDisplayed()
        compose.onNodeWithText("Hacer una rutina").assertDoesNotExist()
    }
}
