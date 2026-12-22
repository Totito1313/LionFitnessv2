package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.suggestionsFor

/** Un trozo de una [LionPhrase]: palabras, o un hueco que se elige de una lista. */
@Immutable
sealed interface PhrasePart {
    class Words(val text: String) : PhrasePart
    class Choice(val options: List<String>, val chosen: Int, val label: String, val onChoose: (Int) -> Unit) : PhrasePart
}

/** Un formulario que se lee como una frase: "Entreno 4 días a la semana, 45 min cada vez". Lo subrayado se toca para cambiarlo. */
@Composable
fun LionPhrase(parts: List<PhrasePart>, modifier: Modifier = Modifier, style: TextStyle = LionType.section) {
    // Entre palabras va el mismo hueco que dejaría un espacio
    val space = with(LocalDensity.current) { (style.fontSize * 0.26f).toDp() }
    FlowRow(modifier, horizontalArrangement = Arrangement.spacedBy(space), verticalArrangement = Arrangement.spacedBy(LionSpace.x6), itemVerticalAlignment = Alignment.CenterVertically) {
        parts.forEach { part ->
            when (part) {
                is PhrasePart.Words -> part.text.split(' ').filter { it.isNotEmpty() }.forEach { Text(it, Modifier.padding(bottom = LionSpace.x4), style = style, color = LionTheme.colors.TextPrimary) }
                is PhrasePart.Choice -> Gap(part, style)
            }
        }
    }
}

@Composable
private fun Gap(part: PhrasePart.Choice, style: TextStyle) {
    var open by remember { mutableStateOf(false) }
    val motion = LionTheme.tokens.motion
    val color = LionTheme.colors.AccentText
    val turn by animateFloatAsState(if (open) 180f else 0f, spring(motion.slideDamping, motion.slideStiffness), label = "gapTurn")
    Box {
        Row(
            Modifier.pressable({ open = true }, haptic = { tap() }).semantics { contentDescription = part.label }.drawBehind {
                val dot = 1.5.dp.toPx()
                drawLine(
                    color.copy(alpha = 0.6f), Offset(0f, size.height - dot), Offset(size.width, size.height - dot), dot * 2, StrokeCap.Round,
                    PathEffect.dashPathEffect(floatArrayOf(0.01f, dot * 4))
                )
            }.padding(bottom = LionSpace.x4),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x4)
        ) {
            AnimatedContent(
                part.options.getOrElse(part.chosen) { "…" }, label = "gap",
                transitionSpec = { fadeIn(tween(motion.short)) + slideInVertically(tween(motion.short)) { it / 3 } togetherWith fadeOut(tween(motion.quick)) using SizeTransform(clip = false) }
            ) { Text(it, style = style, color = color, maxLines = 1) }
            Icon(UiIcons.ChevronDown, null, tint = color, modifier = Modifier.size(LionIcon.Small).rotate(turn))
        }
        LionDropDownMenu(open, { open = false }) {
            part.options.forEachIndexed { index, it -> LionDropdownMenuItem(it, { open = false; part.onChoose(index) }, selected = index == part.chosen) }
        }
    }
}

/** Un campo que va ofreciendo lo que hay según se escribe. Lo escrito vale igual aunque no esté entre lo ofrecido. */
@Composable
fun LionComboField(
    value: String,
    onValueChange: (String) -> Unit,
    options: List<String>,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String = "",
    icon: ImageVector? = null,
    limit: Int = 4
) {
    var focused by remember { mutableStateOf(false) }
    val keyboard = LocalFocusManager.current
    val offered = if (focused) suggestionsFor(value, options, limit) else emptyList()
    // Mientras se cierra, la lista sigue llena
    var last by remember { mutableStateOf(offered) }
    if (offered.isNotEmpty()) last = offered
    val motion = LionTheme.tokens.motion
    Column(modifier) {
        LionTextField(value, onValueChange, Modifier.onFocusChanged { focused = it.hasFocus }, label = label, placeholder = placeholder, icon = icon, trailing = if (value.isEmpty()) null else ({
            LionIconButton(UiIcons.Close, stringResource(R.string.kit_clear), { onValueChange("") }, size = LionSize.Small, background = Color.Transparent, tint = LionTheme.colors.TextSecondary)
        }))
        AnimatedVisibility(
            offered.isNotEmpty(),
            enter = expandVertically(spring(motion.slideDamping, motion.slideStiffness)) + fadeIn(tween(motion.short)),
            exit = shrinkVertically(tween(motion.short, easing = LionEasing)) + fadeOut(tween(motion.quick))
        ) {
            Column(Modifier.padding(top = LionSpace.x6).fillMaxWidth().clip(LionShapes.Cell).background(LionTheme.colors.Cell).animateContentSize(tween(motion.short)).padding(vertical = LionSpace.x6)) {
                last.forEach { LionDropdownMenuItem(it, { onValueChange(it); keyboard.clearFocus() }) }
            }
        }
    }
}
