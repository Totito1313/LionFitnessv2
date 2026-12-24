package com.schwarckstudio.lionfitness.ui.screens.share

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.TouchInjectionScope
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.domain.logic.ShareData
import com.schwarckstudio.lionfitness.domain.logic.ShareLook
import com.schwarckstudio.lionfitness.domain.logic.ShareTopic
import com.schwarckstudio.lionfitness.domain.logic.StoryItem
import com.schwarckstudio.lionfitness.domain.logic.BodyWork
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [35], qualifiers = "w411dp-h891dp-mdpi")
class StoryEditorTest {
    @get:Rule val compose = createComposeRule()

    private val today = LocalDate.of(2026, 12, 23)
    private val data = ShareData(
        ShareTopic.Workout, "Empuje A", today, today, 1, 3300, 3873.0, 12, null, emptyList(), emptyList(), BodyWork(), emptyMap(), null, null, null, emptyMap(), 0, null, null
    )
    private var look = ShareLook(items = listOf(StoryItem(1, text = "Atrás", x = 0.5f, y = 0.5f), StoryItem(2, text = "Delante", x = 0.5f, y = 0.5f), StoryItem(3, text = "Arriba", x = 0.2f, y = 0.1f)))
    private var marks = 0
    private var keeps = 0
    private val editor = StoryEditor(StoryActions({ set(it) }, { marks++ }, { set(it) }, { keeps++ }))
    private var tapped: List<StoryItem?> = emptyList()

    private fun set(next: ShareLook) {
        look = next
        editor.show(next, data)
    }

    /** Un lienzo de 360 × 640 a un píxel por punto; cada cosa mide 100 × 40 en él. */
    @Before
    fun show() {
        editor.show(look, data)
        (1..4).forEach { editor.measured(it, IntSize(300, 120)) }
        compose.setContent {
            Box(Modifier.size(360.dp, 640.dp).testTag("page").onSizeChanged { editor.shown = it }.pointerInput(Unit) {
                editStory(editor, 48f, { (it - Offset(180f, 600f)).getDistance() < 40f }) { tapped = tapped + it }
            })
        }
        compose.waitForIdle()
    }

    private fun touch(what: TouchInjectionScope.() -> Unit) {
        compose.onNodeWithTag("page").performTouchInput(what)
        compose.waitForIdle()
    }

    private fun item(id: Int) = look.items!!.first { it.id == id }

    @Test
    fun `a tap picks what is in front`() {
        touch { click(Offset(180f, 320f)) }
        touch { click(Offset(20f, 600f)) }
        assertEquals(listOf(2, null), tapped.map { it?.id })
        assertEquals("a tap changes nothing", 0, marks)
    }

    @Test
    fun `dragging moves one thing and counts as one step`() {
        touch { down(Offset(72f, 64f)); repeat(8) { moveBy(Offset(18f, 32f)) }; up() }
        assertEquals(0.6f, item(3).x, 0.02f)
        assertEquals(0.5f, item(3).y, 0.02f)
        assertEquals(0.5f to 0.5f, item(2).x to item(2).y)
        assertEquals("one undo takes it back", 1 to 1, marks to keeps)
        assertEquals(3, editor.selected)
        assertFalse(editor.isCarrying)
    }

    @Test
    fun `dropping it on the bin takes it out`() {
        touch { down(Offset(180f, 320f)); repeat(10) { moveBy(Offset(0f, 28f)) } }
        assertTrue(editor.overTrash)
        touch { up() }
        assertEquals(listOf(1, 3), look.items!!.map { it.id })
        assertEquals(StoryEditor.NONE, editor.selected)
    }

    @Test
    fun `something that was already over the bin can be moved without losing it`() {
        set(look.copy(items = look.items!!.map { if (it.id == 3) it.copy(x = 0.5f, y = 590f / 640f) else it }))
        compose.waitForIdle()
        touch { down(Offset(180f, 600f)); repeat(3) { moveBy(Offset(8f, 0f)) }; up() }
        assertEquals("a short nudge near the bin throws nothing", listOf(1, 2, 3), look.items!!.map { it.id })
        // Out and back in is a real throw
        touch { down(Offset(204f, 590f)); repeat(5) { moveBy(Offset(0f, -30f)) }; repeat(5) { moveBy(Offset(0f, 30f)) }; up() }
        assertEquals(listOf(1, 2), look.items!!.map { it.id })
    }

    @Test
    fun `letting go of one of two fingers over the bin throws nothing`() {
        touch {
            down(0, Offset(180f, 320f)); down(1, Offset(180f, 420f))
            repeat(6) { updatePointerBy(0, Offset(0f, 45f)); updatePointerBy(1, Offset(0f, 28f)); move() }
            up(1); updatePointerBy(0, Offset(2f, 2f)); move(); up(0)
        }
        assertEquals(3, look.items!!.size)
    }

    @Test
    fun `leaving the bin gives it back and it says so`() {
        val felt = mutableListOf<StoryFeel>()
        editor.onFeel = { felt += it }
        touch { down(Offset(180f, 320f)); repeat(10) { moveBy(Offset(0f, 28f)) }; repeat(10) { moveBy(Offset(0f, -20f)) }; up() }
        assertEquals(listOf(1, 2, 3), look.items!!.map { it.id })
        assertEquals(listOf(StoryFeel.Lift, StoryFeel.OnBin, StoryFeel.OffBin), felt.filter { it != StoryFeel.Snap })
        assertEquals(0, editor.thrown)
    }

    @Test
    fun `what comes out of the drawer over the bin is not thrown away`() {
        editor.lift(2, isNew = true)
        editor.carry(Offset(0f, 270f), isOverTrash = true)
        assertFalse(editor.overTrash)
        editor.drop()
        assertEquals("it goes where it can be seen", 0.45f, item(2).y)
        editor.lift(2, isNew = true)
        editor.carry(Offset(0f, -100f), isOverTrash = false)
        editor.carry(Offset(0f, 200f), isOverTrash = true)
        editor.drop()
        assertEquals("once moved away, the bin works", listOf(1, 3), look.items!!.map { it.id })
        assertEquals(0, marks)
    }

    @Test
    fun `one finger on the corner turns and resizes`() {
        editor.select(2)
        val corner = editor.handle(24f)!!
        assertEquals(Offset(230f, 340f), corner)
        touch { down(corner); repeat(10) { moveBy(Offset(5f, 2f)) }; up() }
        assertEquals(2f, item(2).scale, 0.1f)
        assertEquals(0f, item(2).turn, 1f)
        assertEquals(0.5f to 0.5f, item(2).x to item(2).y)
        assertEquals("one undo takes it back", 1 to 1, marks to keeps)
    }

    @Test
    fun `two fingers make it bigger even if one lands outside`() {
        touch {
            down(0, Offset(180f, 320f)); down(1, Offset(180f, 420f))
            repeat(10) { updatePointerBy(1, Offset(0f, 10f)); move() }
            up(0); up(1)
        }
        assertEquals(2f, item(2).scale, 0.25f)
        assertEquals(1f, item(1).scale)
    }
}
