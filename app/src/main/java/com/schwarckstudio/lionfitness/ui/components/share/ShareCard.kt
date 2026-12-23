package com.schwarckstudio.lionfitness.ui.components.share

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.ShareData
import com.schwarckstudio.lionfitness.domain.logic.ShareLook
import com.schwarckstudio.lionfitness.domain.logic.SharePiece
import com.schwarckstudio.lionfitness.domain.logic.ShareStyle
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LocalLionColors

/**
 * La tarjeta que se comparte, para poner dentro de un [ShareCanvas]. [person] es el nombre de quien la comparte, si lo quiere;
 * [photo], la que va detrás. Sus letras se hacen tan grandes como quepan.
 */
@Composable
internal fun ShareCard(data: ShareData, look: ShareLook, person: String?, photo: ImageBitmap?) {
    val ink = rememberShareInk(look)
    val words = shareWords(data)
    val spoken = words.plain()
    val pieces = look.piecesOf(data.topic).filter { it.isIn(data) }
    val height = if (look.size.fits) null else ShareWidth * look.size.height / look.size.width
    CompositionLocalProvider(LocalLionColors provides ink.colors) {
        Column(
            Modifier.fillMaxWidth().then(if (height == null) Modifier else Modifier.height(height)).shareBack(look.back, ink, photo)
                .clearAndSetSemantics { contentDescription = spoken }
                .padding(horizontal = LionSpace.x20, vertical = LionSpace.x20)
                .then(if (height == null) Modifier else Modifier.padding(top = height * look.size.top, bottom = height * look.size.bottom)),
            verticalArrangement = Arrangement.spacedBy(LionSpace.x14)
        ) {
            Fitted(look.scale.most, if (pieces.size > 2) 2 else 1, if (height == null) Modifier else Modifier.weight(1f)) { columns ->
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x16)) {
                    Header(words, look.style, person)
                    // Las cifras son anchas: van solas aunque lo demás se parta en columnas
                    val (wide, rest) = pieces.partition { it == SharePiece.Figures && columns > 1 }
                    wide.forEach { SharePieceView(it, data, look, words, ink.panel) }
                    Columns(columns.coerceAtMost(rest.size.coerceAtLeast(1))) { rest.forEach { SharePieceView(it, data, look, words, ink.panel) } }
                }
            }
            Brand(look.style)
        }
    }
}

@Composable
private fun Header(words: ShareWords, style: ShareStyle, person: String?) {
    val colors = LionTheme.colors
    val align = if (style == ShareStyle.Centered) TextAlign.Center else TextAlign.Start
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x2)) {
        Text(
            listOfNotNull(person, words.moment.replaceFirstChar { it.uppercase() }).joinToString(" · "), Modifier.fillMaxWidth(),
            style = LionType.body, color = colors.TextSecondary, textAlign = align, maxLines = 1, overflow = TextOverflow.Ellipsis
        )
        Text(
            words.title, Modifier.fillMaxWidth(), style = if (style == ShareStyle.Poster) LionType.celebration else LionType.hero, color = colors.TextPrimary,
            textAlign = align, maxLines = 3, overflow = TextOverflow.Ellipsis
        )
    }
}

/** De dónde sale: siempre está, abajo. */
@Composable
private fun Brand(style: ShareStyle) = Row(
    Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(LionSpace.x8, if (style == ShareStyle.Centered) Alignment.CenterHorizontally else Alignment.Start)
) {
    Icon(painterResource(R.drawable.ic_launcher_logo), null, Modifier.size(LionIcon.Large), tint = LionTheme.colors.AccentText)
    Text(stringResource(R.string.app_name), style = LionType.stat, color = LionTheme.colors.TextPrimary)
}

/**
 * Lo más grande que quepa, hasta [most] veces su tamaño: prueba bajando la densidad, así las letras siguen nítidas y las líneas se
 * parten donde toca. Si en una columna queda muy pequeño, prueba con [columns]. Lo que sobra de alto se reparte arriba y abajo.
 */
@Composable
private fun Fitted(most: Float, columns: Int, modifier: Modifier = Modifier, content: @Composable (columns: Int) -> Unit) {
    val density = LocalDensity.current.density
    SubcomposeLayout(modifier.fillMaxWidth()) { constraints ->
        var tries = 0
        fun at(scale: Float, columns: Int): Placeable = subcompose(tries++) {
            CompositionLocalProvider(LocalDensity provides Density(density * scale, fontScale = 1f)) { Box { content(columns) } }
        }.single().measure(Constraints.fixedWidth(constraints.maxWidth))

        fun fit(columns: Int): Pair<Float, Placeable> {
            var scale = most
            var placed = at(scale, columns)
            repeat(FitTries) {
                if (constraints.hasBoundedHeight && placed.height > constraints.maxHeight) {
                    scale *= (constraints.maxHeight / placed.height.toFloat()).coerceIn(FitStep, FitLeast)
                    placed = at(scale, columns)
                }
            }
            return scale to placed
        }

        val single = fit(1)
        val split = if (columns > 1 && single.first < TooSmall) fit(columns) else null
        val chosen = if (split != null && split.first > single.first * SplitGain) split.second else single.second
        val height = if (constraints.hasBoundedHeight) constraints.maxHeight else chosen.height
        layout(constraints.maxWidth, height) { chosen.place(0, ((height - chosen.height) / 2).coerceAtLeast(0)) }
    }
}

private const val FitTries = 6
private const val FitStep = 0.6f
private const val FitLeast = 0.96f
private const val TooSmall = 0.8f
private const val SplitGain = 1.1f

/** Reparte lo de dentro en [count] columnas, cada cosa en la más corta. */
@Composable
private fun Columns(count: Int, content: @Composable () -> Unit) {
    val space = LionSpace.x16
    Layout(content) { measurables, constraints ->
        val gap = space.roundToPx()
        val width = (constraints.maxWidth - gap * (count - 1)) / count
        val ends = IntArray(count)
        val placed = measurables.map { measurable ->
            val column = ends.indices.minBy { ends[it] }
            val placeable = measurable.measure(Constraints.fixedWidth(width))
            Triple(placeable, column * (width + gap), ends[column]).also { ends[column] += placeable.height + gap }
        }
        layout(constraints.maxWidth, (ends.max() - gap).coerceAtLeast(0)) { placed.forEach { (placeable, x, y) -> placeable.place(x, y) } }
    }
}
