package com.schwarckstudio.lionfitness.ui.components.routines.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionTag
import com.schwarckstudio.lionfitness.ui.components.kit.LocalPosterSource
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType

/** El título de un cartel. Deja a la derecha sitio para el cuerpo. */
@Composable
fun PosterTitle(text: String, modifier: Modifier = Modifier) = Text(
    text, modifier.fillMaxWidth(0.74f).semantics { heading() }, LionTheme.colors.OnDark, style = LionType.hero, maxLines = 3, overflow = TextOverflow.Ellipsis
)

@Composable
fun PosterLine(text: String, modifier: Modifier = Modifier) =
    Text(text, modifier.padding(top = LionSpace.x4), LionTheme.colors.OnDark, style = LionType.body.copy(fontWeight = FontWeight.Bold))

/** Lo que distingue a este plan, en etiquetas blancas sobre el cartel. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PosterTags(tags: List<Pair<String, ImageVector>>) {
    FlowRow(Modifier.fillMaxWidth(0.7f).padding(top = LionSpace.x10), horizontalArrangement = Arrangement.spacedBy(LionSpace.x6), verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
        tags.forEach { (text, icon) -> LionTag(text, color = LionTheme.colors.OnDark, icon = icon, background = LionTheme.colors.OnDark.copy(alpha = LionTheme.tokens.poster.button)) }
    }
}

/** Un botón redondo sobre el cartel: un velo blanco o, entrenando, el material de las tarjetas. */
@Composable
fun PosterButton(icon: ImageVector, description: String, onClick: () -> Unit, modifier: Modifier = Modifier, size: Dp = LionTheme.tokens.topBar.buttonSize.dp) = LionIconButton(
    icon, description, onClick, modifier, size, background = LionTheme.colors.OnDark.copy(alpha = LionTheme.tokens.poster.button).takeIf { LocalPosterSource.current == null },
    tint = if (LocalPosterSource.current == null) LionTheme.colors.OnDark else LionTheme.colors.TextPrimary
)
