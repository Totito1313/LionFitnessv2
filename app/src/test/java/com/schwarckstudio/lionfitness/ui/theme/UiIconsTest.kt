package com.schwarckstudio.lionfitness.ui.theme

import android.app.Application
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.vector.VectorGroup
import androidx.compose.ui.graphics.vector.VectorPath
import androidx.compose.ui.graphics.vector.toPath
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, sdk = [35])
class UiIconsTest {
    /** Everything it draws, strokes included, where it lands on the grid. */
    private fun VectorGroup.bounds(dx: Float = 0f, dy: Float = 0f): List<Rect> = flatMap { node ->
        when (node) {
            is VectorGroup -> node.bounds(dx + node.translationX, dy + node.translationY)
            is VectorPath -> {
                val half = if (node.stroke != null) node.strokeLineWidth / 2 else 0f
                listOf(node.pathData.toPath().getBounds().translate(dx, dy).let { Rect(it.left - half, it.top - half, it.right + half, it.bottom + half) })
            }
            else -> emptyList()
        }
    }

    @Test
    fun `no icon is cut by its own edges`() {
        val cut = UiIcons.all.mapNotNull { icon ->
            val all = icon.root.bounds(icon.root.translationX, icon.root.translationY)
            val out = maxOf(-all.minOf { it.left }, -all.minOf { it.top }, all.maxOf { it.right } - icon.viewportWidth, all.maxOf { it.bottom } - icon.viewportHeight) / icon.viewportWidth
            if (out > 0.004f) "${icon.name} %.1f %%".format(out * 100) else null
        }
        assertEquals("cut icons", emptyList<String>(), cut)
    }
}
