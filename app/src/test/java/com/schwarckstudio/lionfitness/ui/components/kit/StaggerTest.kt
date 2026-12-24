package com.schwarckstudio.lionfitness.ui.components.kit

import android.app.Application
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, sdk = [35], qualifiers = "w411dp-h891dp-mdpi")
class StaggerTest {
    @get:Rule val compose = createComposeRule()

    /** Opening the app, Home came in with black edges: a see-through layer cuts whatever sticks out of its own size. */
    @Test
    fun `what sticks out of its place is not cut while it appears`() {
        var size = IntSize.Zero
        var at = Offset.Zero
        compose.mainClock.autoAdvance = false
        compose.setContent {
            LionFitnessTheme {
                Box(Modifier.testTag("screen").size(300.dp, 200.dp).background(Color.Black), Alignment.Center) {
                    val stagger = rememberStagger()
                    Box(Modifier.padding(horizontal = 16.dp).staggerIn(stagger, 0.dp).onGloballyPositioned { size = it.size; at = it.positionInRoot() }) {
                        Box(Modifier.bleed(16.dp).fillMaxWidth().height(100.dp).background(Color.Red))
                    }
                }
            }
        }
        repeat(12) { compose.mainClock.advanceTimeByFrame() }
        val seen = compose.onNodeWithTag("screen").captureToImage().toPixelMap()
        val inside = seen[150, 100].red
        assertTrue("half way in: $inside", inside > 0.05f && inside < 0.95f)
        assertEquals("the left edge comes in with the rest", inside, seen[4, 100].red, 0.02f)
        assertEquals("and so does the right one", inside, seen[295, 100].red, 0.02f)
        assertEquals("it takes the room it always took", IntSize(268, 100), size)
        assertEquals(Offset(16f, 50f), at)
    }
}
