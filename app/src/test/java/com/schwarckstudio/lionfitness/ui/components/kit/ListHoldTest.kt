package com.schwarckstudio.lionfitness.ui.components.kit

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.LookaheadScope
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [35], qualifiers = "w411dp-h891dp-mdpi")
class ListHoldTest {
    @get:Rule val compose = createComposeRule()

    private var opened by mutableStateOf<Int?>(3)
    private lateinit var list: LazyListState
    private lateinit var hold: (Any) -> Unit

    private fun offsets(key: Int, frames: Int): List<Int?> = List(frames) {
        compose.mainClock.advanceTimeByFrame()
        compose.runOnIdle { list.layoutInfo.visibleItemsInfo.find { it.key == key }?.offset }
    }

    private fun show() {
        compose.setContent {
            LionFitnessTheme {
                list = rememberLazyListState()
                hold = rememberListHold(list)
                // Like in the app: what lets the posters travel measures everything twice, once as it will end up
                LookaheadScope {
                    LazyColumn(Modifier.size(400.dp, 800.dp), list) {
                        items((0..16).toList(), key = { it }) { id ->
                            LionPill(id == opened, {}, cover = { Box(Modifier.fillMaxWidth().height(120.dp)) }, header = { Box(Modifier.size(40.dp)) }) { Box(Modifier.fillMaxWidth().height(500.dp)) }
                        }
                    }
                }
            }
        }
        compose.waitForIdle()
    }

    @Test
    fun `what is touched stays put while the one above folds`() {
        show()
        compose.runOnIdle { list.requestScrollToItem(3, 480) }
        compose.waitForIdle()
        val before = compose.runOnIdle { list.layoutInfo.visibleItemsInfo.first { it.key == 5 }.offset }
        compose.mainClock.autoAdvance = false
        compose.runOnIdle { hold(5); opened = null }
        val seen = offsets(5, 40)
        assertTrue("it does not leave the screen: $seen", seen.none { it == null })
        assertEquals("not even one frame: $seen", listOf(before), seen.filterNotNull().distinct())
    }

    @Test
    fun `opening one while the other folds never goes back and forth`() {
        show()
        compose.runOnIdle { list.requestScrollToItem(3, 480) }
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        compose.runOnIdle { hold(5); opened = 5 }
        val seen = offsets(5, 40)
        assertTrue("it does not leave the screen: $seen", seen.none { it == null })
        assertEquals("always upwards: $seen", seen.filterNotNull().sortedDescending(), seen)
    }

    @Test
    fun `what does not fit below goes up little by little`() {
        show()
        compose.runOnIdle { opened = null }
        compose.waitForIdle()
        val last = compose.runOnIdle { list.layoutInfo.visibleItemsInfo.last { it.offset + it.size <= 800 }.key as Int }
        compose.mainClock.autoAdvance = false
        compose.runOnIdle { hold(last); opened = last }
        val seen = offsets(last, 40).filterNotNull()
        assertEquals("always upwards: $seen", seen.sortedDescending(), seen)
        val whole = compose.runOnIdle { list.layoutInfo.visibleItemsInfo.first { it.key == last }.let { it.offset + it.size } }
        assertTrue("and it ends up whole: $whole", whole <= 800)
    }

    @Test
    fun `what is born at the top of a list that is at the top is seen`() {
        var items by mutableStateOf(listOf("b", "c", "d"))
        compose.setContent {
            LionFitnessTheme {
                list = rememberTopList(items.first())
                LazyColumn(Modifier.size(400.dp, 300.dp), list) { items(items, key = { it }) { Box(Modifier.fillMaxWidth().height(200.dp)) } }
            }
        }
        compose.runOnIdle { items = listOf("a") + items }
        compose.waitForIdle()
        compose.runOnIdle { assertEquals("a", list.layoutInfo.visibleItemsInfo.first().key) }
    }
}
