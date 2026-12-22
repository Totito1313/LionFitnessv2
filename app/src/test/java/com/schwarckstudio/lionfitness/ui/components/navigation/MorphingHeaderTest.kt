package com.schwarckstudio.lionfitness.ui.components.navigation

import android.app.Application
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [35], qualifiers = "w411dp-h891dp")
class MorphingHeaderTest {

    @get:Rule
    val compose = createComposeRule()

    private lateinit var header: MorphingHeaderState
    private var isShown by mutableStateOf(true)

    @Test
    fun itShrinksFirstAndThenRises() {
        val travel = HeaderTravel(collapse = 100f, rise = 64f)
        assertEquals(0.5f, travel.collapsed(50f), 0f)
        assertEquals("it does not rise while it shrinks", 0f, travel.risen(100f), 0f)
        assertEquals(0.5f, travel.risen(132f), 0f)
        assertEquals(1f, travel.collapsed(164f), 0f)
    }

    @Test
    fun leftHalfwayItGoesToTheNearestEnd() {
        val travel = HeaderTravel(collapse = 100f, rise = 64f)
        assertEquals(0f, travel.snap(40f))
        assertEquals(164f, travel.snap(60f))
        assertNull(travel.snap(0f))
        assertNull(travel.snap(164f))
    }

    @Test
    fun scrollingShrinksItAndComingBackKeepsItThatWay() {
        show()
        assertEquals(0f, header.collapsed, 0f)

        drag(-300f)
        assertEquals("the content takes the place it leaves", 0f, header.extraPx, 0.5f)
        assertEquals(1f, header.risen, 0f)

        isShown = false
        compose.waitForIdle()
        isShown = true
        compose.waitForIdle()
        assertEquals(1f, header.risen, 0f)

        repeat(3) { drag(500f) }
        assertEquals("it opens once the list is back at the top", 0f, header.collapsed, 0f)
    }

    @Test
    fun aSmallNudgeOpensItAgain() {
        show()
        drag(-40f)
        assertEquals(0f, header.collapsed, 0f)
    }

    private fun show() = compose.setContent {
        val saved = rememberSaveableStateHolder()
        if (isShown) saved.SaveableStateProvider("screen") {
            header = rememberMorphingHeaderState(200.dp)
            LazyColumn(Modifier.fillMaxSize().testTag("list").morphingContent(header)) {
                items(40) { Text("$it", Modifier.height(60.dp)) }
            }
        }
    }

    /** Despacio y parando antes de soltar: sin impulso. */
    private fun drag(dy: Float) {
        compose.onNodeWithTag("list").performTouchInput {
            down(Offset(centerX, centerY))
            repeat(20) { moveBy(Offset(0f, dy / 20), 16) }
            advanceEventTime(300)
            up()
        }
        compose.waitForIdle()
    }
}
