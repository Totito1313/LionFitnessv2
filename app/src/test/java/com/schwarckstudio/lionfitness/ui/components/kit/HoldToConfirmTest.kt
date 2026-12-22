package com.schwarckstudio.lionfitness.ui.components.kit

import android.app.Application
import android.os.Looper
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [35], qualifiers = "w411dp-h891dp")
class HoldToConfirmTest {
    @get:Rule val compose = createComposeRule()
    private var discarded = 0

    private fun show() {
        compose.setContent { LionFitnessTheme(darkTheme = true) { LionHoldToConfirm("Descartar", { discarded++ }) } }
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
    }

    private val button get() = compose.onNodeWithContentDescription("Descartar")

    private fun press() {
        button.performTouchInput { down(center) }
        // Sin esto, lo que cambia el dedo espera en la cola y no llega a la pantalla
        shadowOf(Looper.getMainLooper()).idle()
    }

    @Test fun `a tap or letting go early does nothing`() {
        show()
        button.performTouchInput { click() }
        compose.mainClock.advanceTimeBy(1500)
        press()
        compose.mainClock.advanceTimeBy(800)
        button.performTouchInput { up() }
        compose.mainClock.advanceTimeBy(1500)
        assertEquals(0, discarded)
    }

    @Test fun `sliding the finger away cancels it`() {
        show()
        press()
        compose.mainClock.advanceTimeBy(600)
        button.performTouchInput { moveTo(center.copy(y = -height * 2f)) }
        compose.mainClock.advanceTimeBy(1500)
        assertEquals(0, discarded)
    }

    @Test fun `holding it until it fills discards once`() {
        show()
        press()
        compose.mainClock.advanceTimeBy(1600)
        assertEquals(1, discarded)
        button.performTouchInput { up() }
        compose.mainClock.advanceTimeBy(2000)
        assertEquals(1, discarded)
    }

    @Test fun `a screen reader uses it as a plain button`() {
        show()
        button.performSemanticsAction(SemanticsActions.OnClick)
        assertEquals(1, discarded)
    }
}
