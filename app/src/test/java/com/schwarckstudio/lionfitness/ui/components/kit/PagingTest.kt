package com.schwarckstudio.lionfitness.ui.components.kit

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** A pager that goes along with something chosen outside, as in Home with the days of the week. */
@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [35], qualifiers = "w411dp-h891dp-mdpi")
class PagingTest {
    @get:Rule val compose = createComposeRule()

    private var chosen by mutableStateOf(3)
    private lateinit var pager: PagerState

    @Before
    fun show() {
        compose.setContent {
            LionFitnessTheme {
                pager = rememberPagerState(chosen) { 7 }
                PagerSync(pager, chosen) { chosen = it }
                HorizontalPager(pager, Modifier.size(400.dp, 300.dp).testTag("pager"), flingBehavior = lionPagerFling(pager, most = 2)) { Box(Modifier.fillMaxSize()) }
            }
        }
        compose.waitForIdle()
    }

    private fun swipe(from: Float, to: Float, millis: Long) {
        compose.onNodeWithTag("pager").performTouchInput { swipe(Offset(from, 150f), Offset(to, 150f), millis) }
        compose.waitForIdle()
    }

    @Test
    fun `one swipe is always enough, long or short, fast or slow`() {
        listOf(Triple(320f, 120f, 180L), Triple(320f, 120f, 350L), Triple(380f, 20f, 90L), Triple(230f, 170f, 120L), Triple(300f, 180f, 600L)).forEach { (from, to, millis) ->
            chosen = 3
            compose.waitForIdle()
            assertEquals("choosing outside moves it", 3, pager.currentPage)
            swipe(from, to, millis)
            assertTrue("$from to $to in $millis ms stays at ${pager.currentPage}", pager.currentPage > 3)
            assertEquals("both say the same", chosen, pager.currentPage)
            chosen = 3
            compose.waitForIdle()
            swipe(400f - from, 400f - to, millis)
            assertTrue("back, $from to $to in $millis ms stays at ${pager.currentPage}", pager.currentPage < 3)
            assertEquals(chosen, pager.currentPage)
        }
    }
}
