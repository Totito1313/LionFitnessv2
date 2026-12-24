package com.schwarckstudio.lionfitness.ui.screens.statistics

import android.app.Application
import android.os.Looper
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import com.schwarckstudio.lionfitness.domain.logic.lifted
import com.schwarckstudio.lionfitness.domain.logic.workoutOn
import com.schwarckstudio.lionfitness.domain.logic.yearRecapOf
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [35], qualifiers = "es-rES-w411dp-h891dp")
class YearStoryTest {
    @get:Rule val compose = createComposeRule()
    private val reports = (0L until 10L).map { workoutOn(LocalDate.of(2026, 3, 2).plusWeeks(it), lifted("bench", 60.0 + it, 8, 3, "CHEST_MIDDLE")) }
    private val year = yearRecapOf(reports, 2026, LocalDate.of(2026, 12, 20))!!

    private fun show() {
        compose.mainClock.autoAdvance = false
        compose.setContent { LionFitnessTheme(darkTheme = false) { YearStory(year) {} } }
        pass(500)
    }

    private fun pass(millis: Long) {
        repeat((millis / 50).toInt()) {
            compose.mainClock.advanceTimeBy(50)
            shadowOf(Looper.getMainLooper()).idle()
        }
    }

    private fun tap(side: Float) {
        compose.onRoot().performTouchInput { click(Offset(width * side, height * 0.5f)) }
        pass(1_200)
    }

    private fun assertPage(number: Int) = compose.onNodeWithContentDescription("Página $number de ${year.pages.size}").assertExists()

    @Test
    fun `a tap on the right goes on, one on the left comes back`() {
        show()
        assertPage(1)
        tap(0.8f); assertPage(2)
        tap(0.8f); assertPage(3)
        tap(0.8f); assertPage(4)
        tap(0.1f); assertPage(3)
    }

    @Test
    fun `it turns on its own, and stops while it is held`() {
        show()
        compose.onRoot().performTouchInput { down(center) }
        pass(12_000)
        assertPage(1)
        compose.onRoot().performTouchInput { up() }
        pass(9_000)
        assertPage(2)
    }

    @Test
    fun `the last page waits`() {
        show()
        repeat(year.pages.size - 1) { tap(0.8f) }
        pass(9_000)
        assertPage(year.pages.size)
        assertEquals(year.pages.size, year.pages.distinct().size)
    }
}
