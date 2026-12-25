package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType

/**
 * Lo que se ve cuando no hay nada: qué es este sitio, qué va a aparecer y cómo empezar. [hero] es la versión para cuando ocupa toda la
 * pantalla: un cartel de [color] con el dibujo en grande, como los de las rutinas, y debajo lo que se puede hacer.
 */
@Composable
fun LionEmpty(
    icon: ImageVector,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    hero: Boolean = false,
    color: Color = if (hero) LionTheme.colors.RoutineOther else LionTheme.colors.TextPrimary,
    action: @Composable (() -> Unit)? = null
) {
    if (hero) return Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(LionSpace.x16)) {
        EmptyPoster(title, message, color) { PosterArt(icon) }
        action?.invoke()
    }
    Column(modifier.fillMaxWidth().padding(horizontal = LionSpace.x24, vertical = LionSpace.x20), horizontalAlignment = Alignment.CenterHorizontally) {
        IconCircle(icon, size = LionSize.Tile, color = color)
        Text(title, Modifier.padding(top = LionSpace.x14, bottom = LionSpace.x4).semantics { heading() }, LionTheme.colors.TextPrimary, style = LionType.title, textAlign = TextAlign.Center)
        Text(message, Modifier.widthIn(max = 320.dp), LionTheme.colors.TextSecondary, style = LionType.secondary, textAlign = TextAlign.Center)
        if (action != null) Box(Modifier.padding(top = LionSpace.x16)) { action() }
    }
}

/** Una pantalla entera que aún está vacía: su cartel bajo la barra y, debajo, lo que se puede hacer. */
@Composable
fun EmptyPage(icon: ImageVector, title: String, message: String, color: Color = LionTheme.colors.RoutineOther, action: @Composable (() -> Unit)? = null) =
    Column(Modifier.fillMaxSize().fadingVerticalScroll().padding(barsPadding())) { LionEmpty(icon, title, message, hero = true, color = color, action = action) }

/** El cartel de un sitio vacío: el título y lo que habrá, sobre un color de las rutinas. [art] es el dibujo y [button], lo que se hace desde él. */
@Composable
fun EmptyPoster(title: String, message: String, color: Color, modifier: Modifier = Modifier, button: (@Composable () -> Unit)? = null, art: @Composable BoxScope.() -> Unit) {
    val ink = LionTheme.colors.OnDark
    Box(modifier.fillMaxWidth().heightIn(min = PosterLeast).clip(RoundedCornerShape(LionTheme.tokens.poster.radius.dp)).background(color)) {
        Box(Modifier.matchParentSize(), content = art)
        // Repartido y no con un peso: un peso se queda con todo el alto que haya, y el cartel taparía la pantalla
        Column(
            Modifier.fillMaxWidth().heightIn(min = PosterLeast).padding(start = LionSpace.x22, end = LionSpace.x14, top = LionSpace.x20, bottom = LionSpace.x14),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(title, Modifier.fillMaxWidth(0.72f).semantics { heading() }, ink, style = LionType.headline)
                Text(message, Modifier.fillMaxWidth(0.62f).padding(top = LionSpace.x6, bottom = LionSpace.x16), ink, style = LionType.body.copy(fontWeight = FontWeight.Bold))
            }
            button?.invoke()
        }
    }
}

/** El icono en grande, asomando por la esquina de su cartel. */
@Composable
fun BoxScope.PosterArt(icon: ImageVector) = Icon(icon, null, Modifier.align(Alignment.BottomEnd).offset(x = ArtOut, y = ArtOut).size(ArtSize), LionTheme.colors.OnDark.copy(alpha = 0.24f))

private val PosterLeast = 236.dp
private val ArtSize = 210.dp
private val ArtOut = 34.dp
