package com.schwarckstudio.lionfitness.ui.components.kit

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.click
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [35], qualifiers = "w411dp-h891dp-xhdpi")
class SheetHostTest {
    @get:Rule val compose = createComposeRule()

    @Test fun `a sheet that is no longer asked for goes down before it leaves, and cannot be tapped again`() {
        var open by mutableStateOf(true)
        var taps by mutableIntStateOf(0)
        compose.setContent {
            LionFitnessTheme(darkTheme = true) {
                LionSheetHost { if (open) LionSheet({ open = false }) { LionButton("Borrar", { taps++; open = false }) } }
            }
        }
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        compose.onNodeWithText("Borrar").performTouchInput { click() }
        compose.mainClock.advanceTimeBy(64)
        assertEquals(1, taps)
        assertTrue("sigue bajando", compose.onAllNodesWithText("Borrar").fetchSemanticsNodes().isNotEmpty())
        compose.onNodeWithText("Borrar").performTouchInput { click() }
        compose.mainClock.advanceTimeBy(1000)
        assertEquals(1, taps)
        assertEquals(0, compose.onAllNodesWithText("Borrar").fetchSemanticsNodes().size)
    }
}
