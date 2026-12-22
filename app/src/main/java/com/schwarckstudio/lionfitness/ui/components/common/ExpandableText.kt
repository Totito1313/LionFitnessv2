package com.schwarckstudio.lionfitness.ui.components.common

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType

/** Un texto largo recortado a unas líneas, que se abre al tocarlo. */
@Composable
fun ExpandableText(
    text: String,
    modifier: Modifier = Modifier,
    minimizedMaxLines: Int = 3,
    style: TextStyle = LionType.body,
    color: Color = LionTheme.colors.TextSecondary
) {
    if (text.isBlank()) return
    var expanded by remember(text) { mutableStateOf(false) }
    var overflows by remember(text) { mutableStateOf(false) }
    Column((if (overflows) modifier.pressable({ expanded = !expanded }, scaleDown = LionTheme.tokens.motion.pressWide) else modifier).animateContentSize()) {
        Text(
            text, style = style, color = color, maxLines = if (expanded) Int.MAX_VALUE else minimizedMaxLines, overflow = TextOverflow.Ellipsis,
            onTextLayout = { if (!expanded) overflows = it.hasVisualOverflow }
        )
        if (overflows) Text(
            stringResource(if (expanded) R.string.text_less else R.string.text_more), Modifier.padding(top = LionSpace.x4),
            style = LionType.secondary.copy(fontWeight = FontWeight.SemiBold), color = LionTheme.colors.TextPrimary
        )
    }
}
