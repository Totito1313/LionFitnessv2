package com.schwarckstudio.lionfitness.ui.screens.home

import android.app.Application
import android.os.Looper
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.domain.logic.HomeTop
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.ui.components.navigation.LocalPosterTravel
import com.schwarckstudio.lionfitness.ui.components.navigation.PosterMemory
import com.schwarckstudio.lionfitness.ui.components.navigation.rememberPosterTravel
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import kotlin.random.Random
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [35], qualifiers = "es-rES-w411dp-h891dp")
@OptIn(ExperimentalSharedTransitionApi::class)
class HomeDeckTest {
    @get:Rule val compose = createComposeRule()

    private val push = RoutineLook("push", "Empuje")
    private val pull = RoutineLook("pull", "Tirón")
    private val legs = RoutineLook("legs", "Pierna")

    /** The same routine falls on two days, as in most plans. */
    private val plan = TodayPlan("Plan", listOf(push, pull, legs, null, push, pull, null), List(7) { it < 2 }, 3)
    private val nothing = DayActions({}, {}, {}, {}, {}, null)

    private fun show(top: HomeTop) {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            LionFitnessTheme(darkTheme = false) {
                SharedTransitionLayout {
                    AnimatedContent(0, label = "") { _ ->
                        val travel = rememberPosterTravel(this@SharedTransitionLayout, this@AnimatedContent, remember { PosterMemory() }, 0)
                        CompositionLocalProvider(LocalPosterTravel provides travel) { HomeTopCards(top, plan, nothing, 100.dp, isFirst = false) }
                    }
                }
            }
        }
        pass(20)
    }

    private fun pass(frames: Int) = repeat(frames) {
        compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idle()
    }

    private fun shuffle(top: HomeTop) {
        show(top)
        val random = Random(7)
        repeat(240) {
            val ways = compose.onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.Role, if (random.nextInt(3) == 0) Role.Tab else Role.Button) and hasClickAction())
            val count = ways.fetchSemanticsNodes().size
            if (count > 0) ways[random.nextInt(count)].performSemanticsAction(SemanticsActions.OnClick)
            pass(random.nextInt(1, 14))
        }
    }

    /** It closed the app on a real phone: Compose moved a card that was no longer there. */
    @Test
    fun `the deck survives being shuffled without waiting`() = shuffle(HomeTop.Deck)

    @Test
    fun `sliding survives being hurried`() = shuffle(HomeTop.Slide)

    @Test
    fun `the poster survives being hurried`() = shuffle(HomeTop.Poster)
}
