package com.schwarckstudio.lionfitness.ui.components.share

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [35], qualifiers = "w411dp-h891dp-xxxhdpi")
class ShareCanvasTest {
    @get:Rule val compose = createComposeRule()

    /** A phone with more pixels across than the picture: it was left small, in a corner. */
    @Test
    fun `it fills the room it is given, also in a sharper screen than the picture`() {
        compose.setContent {
            Box(Modifier.size(400.dp, 800.dp)) { ShareCanvas(ShareCapture(), Modifier.testTag("canvas")) { Box(Modifier.fillMaxWidth().height(640.dp)) } }
        }
        val size = compose.onNodeWithTag("canvas").fetchSemanticsNode().size
        assertEquals("400 dp at four pixels each", 1600, size.width)
    }
}
