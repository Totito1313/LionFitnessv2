package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionVeil
import com.schwarckstudio.lionfitness.ui.theme.LocalAppearance

/*
 * El ahorro de batería: en una pantalla OLED lo negro está apagado. Lo que iba relleno de un color pasa a negro, y el color se queda en su
 * borde y en el cuerpo que lleva dibujado (`posterColors`): se sigue sabiendo de un vistazo qué rutina es.
 */

/** El relleno de un cartel: su color o, ahorrando, negro. Lo que se apaga hacia lo escrito se apaga hacia este. */
@Composable
@ReadOnlyComposable
fun Color.asGround(): Color = if (LocalAppearance.current.saver) LionTheme.colors.Background else this

/** Un cartel de su [color], recortado. Ahorrando, negro con el borde de ese color. */
@Composable
fun Modifier.poster(color: Color, shape: Shape): Modifier = clip(shape).background(color.asGround()).edged(shape, color)

/** El borde de lo que es negro sobre negro. Solo ahorrando: sin él, una tarjeta no se distinguiría de la pantalla. */
@Composable
fun Modifier.edged(shape: Shape, tone: Color = LionTheme.colors.TextPrimary.copy(alpha = LionVeil.Light)): Modifier =
    if (LocalAppearance.current.saver) border(1.dp, tone, shape) else this

/** Un relleno liso, sin Frost. Ahorrando, el que es negro lleva su borde. */
@Composable
internal fun Modifier.solid(color: Color, shape: Shape): Modifier = clip(shape).background(color).then(if (color == LionTheme.colors.Background) Modifier.edged(shape) else Modifier)
