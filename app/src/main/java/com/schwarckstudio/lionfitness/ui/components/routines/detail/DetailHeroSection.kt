package com.schwarckstudio.lionfitness.ui.components.routines.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.schwarckstudio.lionfitness.data.model.Difficulty
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionTag
import com.schwarckstudio.lionfitness.ui.theme.LionGradient
import com.schwarckstudio.lionfitness.ui.theme.LionGradients
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.inLanguage

enum class DetailTag(private val es: String, private val en: String, val icon: ImageVector) {
    AI_CREATED("IA", "AI", UiIcons.Sparkle),
    IMPORTED("Importada", "Imported", UiIcons.Share),
    FAVORITE("Favorita", "Favorite", UiIcons.HeartFilled),
    IN_USE("En uso", "In use", UiIcons.Check),
    PAUSED("En pausa", "Paused", UiIcons.Pause);

    val label: String get() = inLanguage(es, en)
}

/** Un color por tipo de plan, siempre con contraste suficiente para el texto blanco. */
enum class HeroKind(val icon: ImageVector) {
    Routine(UiIcons.Barbell), Weekly(UiIcons.Calendar), Program(UiIcons.Layers);

    val gradient: LionGradient
        @Composable @ReadOnlyComposable get() = when (this) {
            Routine -> LionGradients.Aqua
            Weekly -> LionGradients.Sprout
            Program -> LionGradients.Ember
        }
}

/** El encabezado de una rutina, un plan semanal o un programa: de qué se trata, de un vistazo. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DetailHeroSection(
    title: String,
    subtitle: String?,
    difficulty: Difficulty,
    kind: HeroKind,
    modifier: Modifier = Modifier,
    tags: List<DetailTag> = emptyList(),
    imageUrl: String? = null
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(LionShapes.Card)
            .background(kind.gradient.diagonal)
    ) {
        if (imageUrl != null) {
            AsyncImage(imageUrl, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.matchParentSize())
            Box(Modifier.matchParentSize().background(Brush.verticalGradient(listOf(LionTheme.colors.Ink.copy(alpha = 0.25f), LionTheme.colors.Ink.copy(alpha = 0.75f)))))
        } else {
            Icon(
                imageVector = kind.icon,
                contentDescription = null,
                tint = LionTheme.colors.OnDark.copy(alpha = 0.12f),
                modifier = Modifier.align(Alignment.TopEnd).offset(x = 28.dp, y = (-18).dp).size(170.dp).rotate(-18f)
            )
        }
        Column(Modifier.fillMaxWidth().heightIn(min = 190.dp).padding(LionSpace.x20)) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(LionSpace.x6), verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
                HeroTag(difficulty.label, UiIcons.Level)
                tags.forEach { HeroTag(it.label, it.icon) }
            }
            Spacer(Modifier.weight(1f).heightIn(min = LionSpace.x24))
            Text(
                text = title,
                style = LionType.headline,
                color = LionTheme.colors.OnDark,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.semantics { heading() }
            )
            if (subtitle != null) Text(subtitle, style = LionType.body, color = LionTheme.colors.OnDark.copy(alpha = 0.85f))
        }
    }
}

@Composable
private fun HeroTag(text: String, icon: ImageVector) =
    LionTag(text, color = LionTheme.colors.OnDark, icon = icon, background = LionTheme.colors.OnDark.copy(alpha = 0.18f))
