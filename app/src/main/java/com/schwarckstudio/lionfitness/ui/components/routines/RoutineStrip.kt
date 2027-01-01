package com.schwarckstudio.lionfitness.ui.components.routines

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyPose
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyPoster
import com.schwarckstudio.lionfitness.ui.components.exercises.color
import com.schwarckstudio.lionfitness.ui.components.kit.LionTag
import com.schwarckstudio.lionfitness.ui.components.kit.asGround
import com.schwarckstudio.lionfitness.ui.components.kit.poster
import com.schwarckstudio.lionfitness.ui.components.navigation.rememberPosterMove
import com.schwarckstudio.lionfitness.ui.components.navigation.staysWith
import com.schwarckstudio.lionfitness.ui.components.navigation.travels
import com.schwarckstudio.lionfitness.ui.components.navigation.travelsName
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

/**
 * La franja que encabeza una rutina abierta: su color, el cuerpo de cerca por donde trabaja y su nombre encima. [line] va con el
 * nombre, y [tag] es el dato que se quiere que se vea. Con [big], la que toca. No se toca ella: lo hace la píldora que la lleva.
 * Con [travels], al abrir la rutina se convierte en su cartel.
 */
@Composable
fun RoutineStrip(routine: RoutineLook, line: String?, modifier: Modifier = Modifier, big: Boolean = false, tag: String? = null, travels: Boolean = false) {
    val colors = LionTheme.colors
    val poster = LionTheme.tokens.poster
    val color = routine.color.asGround()
    val height = if (big) poster.strip.dp else poster.strip.dp * SmallStrip
    val corner = (LionTheme.tokens.card.pillRadius - 8).coerceAtLeast(0f).dp
    val move = rememberPosterMove(routine.takeIf { travels }, BodyPose(poster.body.dp * if (big) 1f else SmallStrip, 0.72f, 0.5f, corner = corner))
    Box((if (travels) modifier.travels(routine, move) else modifier).fillMaxWidth().heightIn(min = height).poster(routine.color, RoundedCornerShape(corner))) {
        Box(Modifier.matchParentSize()) { BodyPoster(routine.shape, move.pose, kind = routine.kind, isMoving = move.isMoving, tone = routine.color) }
        // El nombre va a la izquierda: que un músculo en blanco no lo deje sin leer. El color llega hasta donde llegue el nombre
        var named by remember(routine.name) { mutableFloatStateOf(0f) }
        Box(
            Modifier.matchParentSize().drawBehind {
                val end = ((named + LionStripMargin.toPx()) / size.width).coerceIn(ShortName, LongName)
                drawRect(Brush.horizontalGradient(0f to color.copy(alpha = 0.88f), end * 0.8f to color.copy(alpha = 0.8f), (end + StripFade).coerceAtMost(1f) to color.copy(alpha = 0f)))
            }
        )
        Column(Modifier.align(Alignment.CenterStart).staysWith(move).fillMaxWidth(0.82f).padding(horizontal = LionSpace.x18, vertical = LionSpace.x12)) {
            val note: @Composable () -> Unit = { if (!line.isNullOrBlank()) Text(line, style = LionType.control.copy(fontWeight = FontWeight.Bold), color = colors.OnDark, maxLines = 2, overflow = TextOverflow.Ellipsis) }
            if (big) note()
            Text(routine.name, if (travels) Modifier.travelsName(routine.id) else Modifier, style = if (big) LionType.display else LionType.headline, color = colors.OnDark, maxLines = 2, overflow = TextOverflow.Ellipsis, onTextLayout = { laid -> named = (0 until laid.lineCount).maxOf(laid::getLineRight) })
            if (!big) note()
            if (tag != null) LionTag(tag, Modifier.padding(top = LionSpace.x6), color = colors.Ink, background = colors.OnDark)
        }
        Box(Modifier.align(Alignment.TopEnd).staysWith(move).padding(LionSpace.x10).size(LionSize.Small).clip(CircleShape).background(colors.Ink.copy(alpha = poster.silhouette)), contentAlignment = Alignment.Center) {
            Icon(UiIcons.ChevronDown, null, tint = colors.OnDark, modifier = Modifier.size(LionIcon.Row).rotate(180f))
        }
    }
}

/** Lo que ocupa el nombre dentro de la franja, con su margen: de un nombre corto a uno que da la vuelta. Y lo que tarda en apagarse el color. */
private val LionStripMargin = 18.dp
private const val ShortName = 0.3f
private const val LongName = 0.74f
private const val StripFade = 0.2f

/** Lo que mide la franja de las que no tocan, frente a la que toca. */
private const val SmallStrip = 0.78f
