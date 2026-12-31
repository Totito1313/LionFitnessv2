package com.schwarckstudio.lionfitness.ui.components.phone

import android.content.Context
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.VectorGroup
import androidx.compose.ui.graphics.vector.VectorPath
import androidx.compose.ui.graphics.vector.toPath
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.createFontFamilyResolver
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.data.model.BodyForm
import com.schwarckstudio.lionfitness.domain.logic.RoutineKind
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyColors
import com.schwarckstudio.lionfitness.ui.components.exercises.bestSide
import com.schwarckstudio.lionfitness.ui.components.exercises.colorIn
import com.schwarckstudio.lionfitness.ui.components.exercises.drawBody
import com.schwarckstudio.lionfitness.ui.components.exercises.focusFor
import com.schwarckstudio.lionfitness.ui.components.exercises.posterColorsIn
import com.schwarckstudio.lionfitness.ui.components.exercises.strength
import com.schwarckstudio.lionfitness.ui.components.exercises.windowOn
import com.schwarckstudio.lionfitness.ui.theme.Appearance
import com.schwarckstudio.lionfitness.ui.theme.DesignTokens
import com.schwarckstudio.lionfitness.ui.theme.LionColors
import com.schwarckstudio.lionfitness.ui.theme.LionIcons
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import kotlin.math.roundToInt

/**
 * Los accesos del ícono de la app y las imágenes de su notificación. El teléfono los enseña como una imagen, así que se pintan aquí con las mismas piezas que dentro, pero sin tema ni pantalla a
 * los que preguntar. [context] ya viene en el idioma de la app. Los widgets los pinta [PillArt].
 */
class PhoneArt(private val context: Context, private val colors: LionColors, private val look: Appearance, private val tokens: DesignTokens, private val form: BodyForm) {
    private val screen = Density(context)
    private val measurer = TextMeasurer(createFontFamilyResolver(context), screen, LayoutDirection.Ltr)

    /** El ícono de un acceso: lo que trabaja la rutina, sobre su color. El teléfono lo recorta a su manera, y solo asegura el centro. */
    fun shortcut(routine: RoutineLook): ImageBitmap = picture(DpSize(ShortcutSide, ShortcutSide)) {
        drawRect(routine.colorIn(colors))
        val margin = ShortcutMargin.toPx()
        inset(margin, margin, margin, margin) { mark(routine, colors.OnDark, posterColorsIn(colors, tokens.poster)) }
    }

    /** Lo que trabaja un ejercicio o una rutina, en su círculo de [color]. */
    fun medal(routine: RoutineLook, color: Color): ImageBitmap = picture(DpSize(ShortcutSide, ShortcutSide)) {
        clipPath(Path().apply { addOval(Rect(Offset.Zero, size)) }) {
            drawRect(color)
            mark(routine, colors.OnDark, posterColorsIn(colors, tokens.poster))
        }
    }

    fun shortcut(icon: ImageVector): ImageBitmap = picture(DpSize(ShortcutSide, ShortcutSide)) {
        drawRect(colors.Ink)
        val side = ShortcutSide.toPx() * 0.3f
        icon(icon, colors.OnDark, Offset((size.width - side) / 2, (size.height - side) / 2), side)
    }

    private fun picture(size: DpSize, draw: DrawScope.() -> Unit): ImageBitmap = with(screen) {
        val pixels = Size(size.width.toPx().coerceIn(1f, MOST_PIXELS), size.height.toPx().coerceIn(1f, MOST_PIXELS))
        val image = ImageBitmap(pixels.width.roundToInt(), pixels.height.roundToInt())
        CanvasDrawScope().draw(screen, LayoutDirection.Ltr, Canvas(image), pixels, draw)
        image
    }

    /** Lo que lleva dentro el círculo de una rutina: su figura, un ícono si no se sabe qué trabaja o el músculo de cerca. */
    private fun DrawScope.mark(routine: RoutineLook, ink: Color, body: BodyColors) {
        val figure = routine.iconKey?.let(LionIcons::getDrawableResId)?.let(context::getDrawable)
        if (figure != null) {
            val margin = (size.width * 0.18f).roundToInt()
            figure.mutate().setTint(ink.toArgb())
            figure.setBounds(margin, margin, size.width.roundToInt() - margin, size.height.roundToInt() - margin)
            drawIntoCanvas { figure.draw(it.nativeCanvas) }
        } else if (routine.kind == RoutineKind.Other) {
            icon(if (routine.exercises.isEmpty()) UiIcons.Barbell else UiIcons.Heart, ink, Offset(size.width * 0.25f, size.height * 0.25f), size.width * 0.5f)
        } else {
            val main = routine.shape.focusFor(routine.kind)
            val side = bestSide(form, main)
            drawBody(side, side.windowOn(main), body, fibers = false) { routine.shape.strength(it, tokens.poster.helper) }
        }
    }

    private fun DrawScope.icon(icon: ImageVector, color: Color, at: Offset, side: Float) = drawIcon(icon, color, at, side)

    private companion object {
        val ShortcutSide = 108.dp
        val ShortcutMargin = 16.dp
        const val MOST_PIXELS = 1600f
    }
}

/** Un icono de la app, trazo a trazo: fuera de una pantalla no hay quien lo pinte. */
internal fun DrawScope.drawIcon(icon: ImageVector, color: Color, at: Offset, side: Float) = withTransform({
    translate(at.x, at.y)
    scale(side / icon.viewportWidth, side / icon.viewportHeight, Offset.Zero)
}) { group(icon.root, color) }

private fun DrawScope.group(group: VectorGroup, color: Color): Unit = withTransform({
    translate(group.translationX, group.translationY)
    scale(group.scaleX, group.scaleY, Offset.Zero)
}) {
    group.forEach { node ->
        when (node) {
            is VectorGroup -> group(node, color)
            is VectorPath -> {
                val path = node.pathData.toPath().apply { fillType = node.pathFillType }
                if (node.fill != null) drawPath(path, color)
                if (node.stroke != null) drawPath(path, color, style = Stroke(node.strokeLineWidth, cap = node.strokeLineCap, join = node.strokeLineJoin))
            }
        }
    }
}
