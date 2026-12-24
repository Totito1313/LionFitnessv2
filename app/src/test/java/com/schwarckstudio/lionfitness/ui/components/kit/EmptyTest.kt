package com.schwarckstudio.lionfitness.ui.components.kit

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [35], qualifiers = "es-rES-w411dp-h891dp")
class EmptyTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun `a poster takes the height of its text, not that of the screen`() {
        compose.setContent {
            LionFitnessTheme(darkTheme = false) { Box(Modifier.fillMaxSize()) { EmptyPoster("Vacío", "Aquí habrá algo", LionTheme.colors.RoutinePush, Modifier.testTag("poster")) {} } }
        }
        val height = compose.onNodeWithTag("poster").getUnclippedBoundsInRoot().height
        assertTrue("it is $height tall", height < 300.dp)
    }

    @Test
    fun `an empty page starts below the bar and shows what can be done`() {
        compose.setContent { LionFitnessTheme(darkTheme = false) { EmptyPage(UiIcons.Note, "Vacío", "Aquí habrá algo") { LionButton("Añadir", {}) } } }
        assertTrue(compose.onNodeWithText("Vacío").getUnclippedBoundsInRoot().top > 56.dp)
        compose.onNodeWithText("Añadir").assertIsDisplayed()
    }
}
