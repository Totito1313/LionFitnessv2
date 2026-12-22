package com.schwarckstudio.lionfitness.ui.components.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import androidx.compose.ui.layout.layout
import com.schwarckstudio.lionfitness.domain.logic.Destination
import com.schwarckstudio.lionfitness.ui.theme.ActionPlace
import com.schwarckstudio.lionfitness.ui.theme.IslandStyle
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import dev.chrisbanes.haze.HazeState

/**
 * Todo lo que flota abajo: la isla y, encima, lo que cambia con la sección, que es el botón de [action] (o el entreno en
 * marcha, [workout]) y, si no va en la propia isla, la píldora de las dos caras. Sin [current] se va por abajo.
 */
@Composable
fun NavigationBars(
    items: List<Destination>,
    current: Destination?,
    isMenuOpen: Boolean,
    onNavigate: (Destination) -> Unit,
    onMenuClick: () -> Unit,
    hazeState: HazeState?,
    modifier: Modifier = Modifier,
    face: Int = 0,
    onFace: (Int) -> Unit = {},
    facePosition: (() -> Float)? = null,
    action: QuickAction? = null,
    workout: (@Composable () -> Unit)? = null,
    compact: Boolean = false
) {
    val island = LionTheme.tokens.island
    val motion = LionTheme.tokens.motion
    // Al irse, se va como estaba, también su botón: si se encogiera a la vez, la fila lo recortaría por la mitad
    val last = remember { arrayOf(current) }
    val lastPiece = remember { arrayOf<Any?>(null) }
    if (current != null) {
        last[0] = current
        lastPiece[0] = workout ?: action
    }
    val shown = last[0]
    val room = (island.shadowBlur + island.shadowY).dp
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        AnimatedVisibility(
            current != null && !isMenuOpen, Modifier.bleed(room),
            enter = fadeIn(tween(motion.medium)) + slideInVertically { it / 2 },
            exit = fadeOut(tween(motion.short)) + slideOutVertically { it / 2 }
        ) {
            Row(
                Modifier.padding(room).widthIn(max = island.maxWidth.dp).fillMaxWidth().padding(bottom = island.rowGap.dp),
                horizontalArrangement = Arrangement.spacedBy(island.rowGap.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val start = island.action == ActionPlace.Start
                Box(Modifier.weight(1f), contentAlignment = if (start) Alignment.CenterStart else Alignment.CenterEnd) {
                    Popping(lastPiece[0], if (start) 0f else 1f, { if (it is QuickAction) "action" else it != null }) { piece ->
                        if (piece is QuickAction) QuickActionButton(action ?: piece, round = island.action == ActionPlace.Round)
                        else workout?.invoke()
                    }
                }
                val section = shown?.takeIf { island.style == IslandStyle.Above && it.faces.isNotEmpty() }
                Popping(section, 1f, { it }) {
                    if (it != null) FacePill(it.faces, face, facePosition ?: rememberFacePosition(true, face), onFace, hazeState)
                }
            }
        }
        AnimatedVisibility(current != null, Modifier.bleed(room), enter = fadeIn() + slideInVertically { it }, exit = fadeOut() + slideOutVertically { it }) {
            FloatingNavBar(
                items, shown, isMenuOpen, onNavigate, onMenuClick, hazeState, Modifier.padding(room),
                compact = compact, face = face, onFace = onFace, facePosition = facePosition
            )
        }
    }
}

/**
 * Le da a lo que contiene [room] más por cada lado sin ocupar más sitio: lo que se desvanece se dibuja aparte, y la sombra se
 * cortaría en el borde. Lo de dentro lleva ese mismo margen.
 */
private fun Modifier.bleed(room: Dp): Modifier = layout { measurable, constraints ->
    val extra = room.roundToPx()
    val placed = measurable.measure(constraints.offset(extra * 2, extra * 2))
    layout((placed.width - extra * 2).coerceAtLeast(0), (placed.height - extra * 2).coerceAtLeast(0)) { placed.place(-extra, -extra) }
}

/** Una pieza de la fila que aparece creciendo desde la isla y se va por donde vino. [side] es de qué lado queda: 0, a la izquierda; 1, a la derecha. */
@Composable
private fun <T> Popping(piece: T, side: Float, key: (T) -> Any?, content: @Composable (T) -> Unit) {
    val island = LionTheme.tokens.island
    val motion = LionTheme.tokens.motion
    val origin = TransformOrigin(side, 1f)
    AnimatedContent(
        piece,
        transitionSpec = {
            // Sin desvanecido: la sombra se cortaría en el borde mientras dura
            scaleIn(spring(island.morphDamping, island.morphStiffness), 0f, origin) togetherWith
                scaleOut(tween(motion.short), 0f, origin) using SizeTransform(clip = false) { _, _ -> tween(0) }
        },
        contentAlignment = if (side == 0f) Alignment.CenterStart else Alignment.CenterEnd,
        contentKey = key, label = "piece"
    ) { content(it) }
}
