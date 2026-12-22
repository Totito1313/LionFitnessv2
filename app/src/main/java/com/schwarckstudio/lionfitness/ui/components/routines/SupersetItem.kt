package com.schwarckstudio.lionfitness.ui.components.routines

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType

/** El de la posición [index] en una lista de ejercicios donde [ids] dice a qué superserie va cada uno. */
@Composable
fun Modifier.supersetItem(ids: List<String?>, index: Int, spacing: Dp): Modifier {
    val id = ids.getOrNull(index) ?: return this
    return supersetItem(isFirst = ids.getOrNull(index - 1) != id, isLast = ids.getOrNull(index + 1) != id, spacing = spacing)
}

/**
 * Los ejercicios de una superserie quedan unidos por una línea a la izquierda, con su nombre encima
 * del primero. [spacing] es el aire entre tarjetas, que la línea también cruza.
 */
@Composable
private fun Modifier.supersetItem(isFirst: Boolean, isLast: Boolean, spacing: Dp): Modifier {
    val color = LionTheme.colors.PurpleText
    val label = rememberTextMeasurer().measure(stringResource(R.string.train_superset), LionType.label.copy(color = color))
    val top = if (isFirst) with(LocalDensity.current) { label.size.height.toDp() } + 8.dp else 0.dp
    return this
        .drawBehind {
            val x = 5.dp.toPx()
            val start = if (isFirst) top.toPx() + 14.dp.toPx() else -spacing.toPx()
            drawLine(color, Offset(x, start), Offset(x, if (isLast) size.height - 14.dp.toPx() else size.height), 3.dp.toPx(), StrokeCap.Round)
            if (isFirst) drawText(label, topLeft = Offset(4.dp.toPx(), 4.dp.toPx()))
        }
        .padding(start = LionSpace.x16, top = top)
}
