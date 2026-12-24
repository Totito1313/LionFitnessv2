package com.schwarckstudio.lionfitness.ui.screens.onboarding

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.schwarckstudio.lionfitness.data.model.Goal
import com.schwarckstudio.lionfitness.ui.components.kit.drawnOnce
import com.schwarckstudio.lionfitness.ui.theme.LionTheme

// Lo que se busca, dibujado: un brazo que crece, una barra que se vence, un cinturón que se aprieta y un corazón que es una pesa.
// Lo punteado es siempre lo mismo: lo que está por venir.

private enum class ArtTone { Light, Shade, Card }

/** Un trozo del dibujo. [line] a 0 es relleno; con [dashed], a trozos. */
private class ArtPiece(data: String, val tone: ArtTone, val line: Float = 0f, val dashed: Boolean = false) {
    val path: Path = PathParser().parsePathString(data).toPath().apply { fillType = PathFillType.EvenOdd }
}

/** Con qué se dibuja una meta y cuánto se encoge y se corre para no pisar lo escrito. */
private class GoalArt(val scale: Float, val at: Offset, val pieces: List<ArtPiece>)

private const val ArtWidth = 187f

/** El dibujo de una meta sobre una tarjeta de su [color]. Va a lo ancho de la tarjeta. */
@Composable
internal fun GoalDrawing(goal: Goal, color: Color, modifier: Modifier = Modifier) {
    val art = remember(goal) { arts.getValue(goal).value }
    val light = LionTheme.colors.OnDark
    val shade = lerp(color, light, LionTheme.tokens.veil.strong)
    Canvas(modifier.drawnOnce().clearAndSetSemantics { }) {
        val fit = size.width / ArtWidth
        withTransform({
            scale(fit, fit, pivot = Offset.Zero)
            translate(art.at.x, art.at.y)
            scale(art.scale, art.scale, pivot = Offset.Zero)
        }) {
            art.pieces.forEach { piece ->
                val ink = when (piece.tone) { ArtTone.Light -> light; ArtTone.Shade -> shade; ArtTone.Card -> color }
                if (piece.line == 0f) drawPath(piece.path, ink)
                else drawPath(piece.path, ink, style = Stroke(piece.line, cap = StrokeCap.Round, join = StrokeJoin.Round, pathEffect = if (piece.dashed) PathEffect.dashPathEffect(floatArrayOf(piece.line * 2, piece.line * 2.4f)) else null))
            }
        }
    }
}

private val arts: Map<Goal, Lazy<GoalArt>> = mapOf(
    Goal.GAIN_MUSCLE to lazy {
        GoalArt(0.82f, Offset(28f, 19f), listOf(
            ArtPiece("M30 98C44 74 64 64 88 68C106 71 120 83 127 101", ArtTone.Light, 2.6f, dashed = true),
            ArtPiece("M-50 90L-14 91C6 91 22 98 31 113C46 95 66 88 84 91C101 94 113 106 120 122C126 110 130 96 131 82L160 80C166 104 172 128 170 150C168 168 154 178 134 178C108 180 84 178 62 184C38 190 14 190 -6 184L-50 178Z", ArtTone.Light),
            ArtPiece("M-50 150L-6 156C26 164 60 160 88 154C108 150 124 152 134 162C142 170 140 177 134 178C108 180 84 178 62 184C38 190 14 190 -6 184L-50 178Z", ArtTone.Shade),
            ArtPiece("M160 80C166 104 172 128 170 150C168 160 162 168 154 173C158 150 154 112 146 81Z", ArtTone.Shade),
            ArtPiece("M120 122C124 132 132 138 142 139", ArtTone.Card, 3f),
            ArtPiece("M31 113C25 122 23 132 25 141", ArtTone.Card, 3f),
            ArtPiece("M46 146C66 152 92 146 108 134", ArtTone.Card, 2.6f),
            ArtPiece("M127 52C124 42 130 34 139 34C142 29 150 28 154 32C160 29 168 33 168 40C174 44 173 52 170 56C170 68 166 78 160 82L131 84C126 76 125 62 127 52Z", ArtTone.Light),
            ArtPiece("M140 35C141 42 141 48 140 53M154 33C156 40 156 47 155 53", ArtTone.Card, 2.6f),
            ArtPiece("M129 58C140 55 152 55 158 60C163 64 159 71 152 70L140 69", ArtTone.Card, 2.6f)
        ))
    },
    Goal.GET_STRONGER to lazy {
        GoalArt(1f, Offset(6f, 8f), listOf(
            ArtPiece("M-10 106Q104 92 214 138", ArtTone.Light, 7.5f),
            ArtPiece("M71.6 88.6L74.6 88.8Q77.6 89.0 77.4 92.0L75.8 116.0Q75.6 119.0 72.6 118.8L69.6 118.6Q66.6 118.4 66.8 115.4L68.4 91.4Q68.6 88.4 71.6 88.6Z", ArtTone.Light),
            ArtPiece("M94.0 43.5L100.0 44.1Q106.0 44.8 105.3 50.8L92.8 162.1Q92.1 168.0 86.2 167.3L80.2 166.7Q74.2 166.0 74.9 160.0L87.4 48.7Q88.1 42.8 94.0 43.5Z", ArtTone.Light),
            ArtPiece("M117.1 46.4L123.1 47.4Q129.0 48.3 128.0 54.2L110.3 164.8Q109.4 170.7 103.5 169.8L97.5 168.8Q91.6 167.9 92.6 162.0L110.3 51.4Q111.2 45.5 117.1 46.4Z", ArtTone.Shade),
            ArtPiece("M137.2 64.2L142.1 65.2Q147.0 66.2 145.9 71.1L128.3 155.3Q127.3 160.2 122.4 159.2L117.5 158.2Q112.6 157.2 113.7 152.3L131.3 68.1Q132.3 63.2 137.2 64.2Z", ArtTone.Light),
            ArtPiece("M153.4 82.2L157.3 83.2Q161.2 84.2 160.2 88.1L145.6 146.3Q144.6 150.1 140.8 149.2L136.9 148.2Q133.0 147.2 134.0 143.3L148.6 85.1Q149.6 81.3 153.4 82.2Z", ArtTone.Shade),
            ArtPiece("M170.8 86.9L175.6 88.3Q179.5 89.4 178.4 93.2L161.5 150.8Q160.4 154.7 156.6 153.5L151.8 152.1Q147.9 151.0 149.0 147.2L165.9 89.6Q167.0 85.7 170.8 86.9Z", ArtTone.Light, 2.4f, dashed = true)
        ))
    },
    Goal.LOSE_WEIGHT to lazy {
        GoalArt(1f, Offset(0f, 4f), listOf(
            ArtPiece("M-6 104H172Q184 104 184 116V126Q184 138 172 138H-6Z", ArtTone.Shade),
            ArtPiece("M-6 109.5H170Q178 109.5 178.5 117", ArtTone.Card, 1.8f, dashed = true),
            ArtPiece("M-6 132.5H170Q178 132.5 178.5 125", ArtTone.Card, 1.8f, dashed = true),
            ArtPiece("M153.8 121A4.2 4.2 0 1 1 162.2 121A4.2 4.2 0 1 1 153.8 121Z", ArtTone.Card),
            ArtPiece("M129.8 121A4.2 4.2 0 1 1 138.2 121A4.2 4.2 0 1 1 129.8 121Z", ArtTone.Card),
            ArtPiece("M105.8 121A4.2 4.2 0 1 1 114.2 121A4.2 4.2 0 1 1 105.8 121Z", ArtTone.Card),
            ArtPiece("M21.8 121A4.2 4.2 0 1 1 30.2 121A4.2 4.2 0 1 1 21.8 121Z", ArtTone.Card),
            ArtPiece("M100 121A10 10 0 1 1 120 121A10 10 0 1 1 100 121Z", ArtTone.Light, 2.2f, dashed = true),
            ArtPiece("M50 90H82Q96 90 96 104V138Q96 152 82 152H50Q36 152 36 138V104Q36 90 50 90ZM52 101Q47 101 47 106V136Q47 141 52 141H80Q85 141 85 136V106Q85 101 80 101Z", ArtTone.Light),
            ArtPiece("M40 121H88", ArtTone.Light, 6.5f)
        ))
    },
    Goal.KEEP_FIT to lazy {
        GoalArt(0.84f, Offset(36f, 22f), listOf(
            ArtPiece("M66 98C58 62 72 44 98 44H112C138 44 152 62 144 98", ArtTone.Light, 13f),
            ArtPiece("M105 186C62 160 42 138 42 114C42 94 56 82 73 82C87 82 98 89 105 101C112 89 123 82 137 82C154 82 168 94 168 114C168 138 148 160 105 186Z", ArtTone.Light),
            ArtPiece("M168 114C168 138 148 160 105 186C100 183 95.500 180 91 177C130 158 152 134 150 86C161 90 168 100 168 114Z", ArtTone.Shade),
            ArtPiece("M42 128H76L85 112L98 146L109 122L114 128H168", ArtTone.Card, 4.5f),
            ArtPiece("M-60 128H32", ArtTone.Light, 4.5f, dashed = true)
        ))
    }
)
