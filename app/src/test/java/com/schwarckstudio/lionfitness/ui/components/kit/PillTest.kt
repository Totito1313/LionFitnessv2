package com.schwarckstudio.lionfitness.ui.components.kit

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [35], qualifiers = "w411dp-h891dp")
class PillTest {

    @get:Rule
    val compose = createComposeRule()

    private var open by mutableStateOf(true)
    private var started = 0

    private fun showPill() = compose.setContent {
        LionFitnessTheme {
            LionPill(open, { open = !open }, header = { Text("Pierna A") }) {
                Box(Modifier.fillMaxWidth().height(120.dp).testTag("body"))
                LionButton("Empezar", { started++ })
            }
        }
    }

    @Test
    fun touchingAnywhereOnAnOpenCardClosesIt() {
        showPill()
        compose.onNodeWithTag("body").performClick()
        compose.waitForIdle()
        assertFalse(open)
    }

    @Test
    fun holdingACardTogglesItOnce() {
        showPill()
        compose.onNodeWithTag("body").performTouchInput { longClick() }
        compose.waitForIdle()
        assertFalse(open)

        compose.onNodeWithText("Pierna A").performTouchInput { longClick() }
        compose.waitForIdle()
        assertTrue(open)
    }

    @Test
    fun aButtonInsideACardKeepsItsOwnTouch() {
        showPill()
        compose.onNodeWithText("Empezar").performClick()
        compose.waitForIdle()
        assertEquals(1, started)
        assertTrue(open)
    }

    @Test
    fun theMenuOfASplitButtonOpensUnderItsArrow() {
        compose.setContent {
            LionFitnessTheme {
                Box(Modifier.fillMaxSize()) {
                    LionSplitButton("Empezar", {}, "Más opciones", Modifier.fillMaxWidth().testTag("split"), fill = true) { LionDropdownMenuItem("Editar", {}) }
                }
            }
        }
        val split = compose.onNodeWithTag("split").getBoundsInRoot()
        compose.onNodeWithContentDescription("Más opciones").performClick()
        compose.waitForIdle()

        // El menú vive en su propia ventana: hay que mirar dónde queda en la pantalla
        val option = compose.onNodeWithText("Editar").fetchSemanticsNode()
        val density = compose.density.density
        val left = option.positionOnScreen.x / density
        assertTrue("opens at $left", left > (split.right - split.left).value / 3)
    }
}
