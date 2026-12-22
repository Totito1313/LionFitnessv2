package com.schwarckstudio.lionfitness.ui.screens.admin

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.components.kit.Hairline
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionRowGroup
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionSlider
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.components.kit.LionTextField
import com.schwarckstudio.lionfitness.ui.components.kit.fadingVerticalScroll
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.screens.body.label
import com.schwarckstudio.lionfitness.ui.theme.ColorGroup
import com.schwarckstudio.lionfitness.ui.theme.ColorOverrides
import com.schwarckstudio.lionfitness.ui.theme.ColorToken
import com.schwarckstudio.lionfitness.ui.theme.DarkLionColors
import com.schwarckstudio.lionfitness.ui.theme.DesignTokens
import com.schwarckstudio.lionfitness.ui.theme.LightLionColors
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LocalAppearance
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.ui.theme.lionColors
import com.schwarckstudio.lionfitness.ui.theme.parseHexColor
import com.schwarckstudio.lionfitness.ui.theme.toHex
import kotlin.math.roundToInt

/** Cada color, con el del tema que se elija arriba. Un toque abre su editor. */
@Composable
internal fun ColorsPage(tokens: DesignTokens, onColor: (ColorToken, Boolean, String?) -> Unit) {
    val now = LionTheme.isDark
    var dark by rememberSaveable { mutableStateOf(now) }
    var editing by rememberSaveable { mutableStateOf<ColorToken?>(null) }
    val accent = LocalAppearance.current.accent
    val palette = remember(tokens.colors, accent, dark) { lionColors(dark, accent, tokens.colors) }
    val factory = remember(accent, dark) { lionColors(dark, accent, ColorOverrides()) }
    editing?.let { token ->
        ColorSheet(token, token.read(palette), token.name in tokens.colors.of(dark), { onColor(token, dark, it) }, { editing = null })
    }
    Text(AdminTexts.colorsHint, Modifier.padding(horizontal = LionSpace.x4), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
    LionTabs(listOf(AdminTexts.light, AdminTexts.dark), if (dark) 1 else 0, { dark = it == 1 })
    ColorGroup.entries.forEach { group ->
        LionRowGroup(group.label) {
            ColorToken.entries.filter { it.group == group }.forEachIndexed { index, token ->
                if (index > 0) Hairline()
                ColorRow(token, token.read(palette), changed = token.read(palette) != token.read(factory)) { editing = token }
            }
        }
    }
}

@Composable
private fun ColorRow(token: ColorToken, color: Color, changed: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.pressable(onClick, scaleDown = LionTheme.tokens.motion.pressWide).fillMaxWidth().heightIn(min = LionSize.Row), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)
    ) {
        Swatch(color, Modifier.size(32.dp))
        Text(token.label, Modifier.weight(1f), style = LionType.body.copy(fontWeight = FontWeight.Medium), color = LionTheme.colors.TextPrimary)
        Text(color.toHex(), style = LionType.number, color = if (changed) LionTheme.colors.AccentText else LionTheme.colors.TextSecondary)
        Icon(UiIcons.ChevronRight, null, tint = LionTheme.colors.TextTertiary, modifier = Modifier.size(LionIcon.Small))
    }
}

/** Media muestra va sobre claro y media sobre oscuro: así se ve si el color deja pasar lo de atrás. */
@Composable
private fun Swatch(color: Color, modifier: Modifier) {
    val light = LightLionColors.Background
    val dark = DarkLionColors.Background
    Box(
        modifier.clip(LionShapes.Pill).drawBehind {
            drawRect(light)
            drawRect(dark, topLeft = Offset(size.width / 2, 0f))
            drawRect(color)
        }.border(1.dp, LionTheme.colors.Separator, LionShapes.Pill)
    )
}

/** Tono, saturación, brillo y opacidad, o el código escrito. La app cambia mientras se mueve. */
@Composable
private fun ColorSheet(token: ColorToken, color: Color, own: Boolean, onChange: (String?) -> Unit, onDismiss: () -> Unit) {
    var hsv by remember(token) { mutableStateOf(color.toHsv()) }
    var text by remember(token) { mutableStateOf(color.toHex()) }
    fun move(next: Hsv) {
        hsv = next
        text = next.toColor().toHex()
        onChange(text)
    }
    LionSheet(onDismiss, title = token.label, subtitle = token.group.label) {
        Column(Modifier.fadingVerticalScroll(), verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
            Swatch(hsv.toColor(), Modifier.fillMaxWidth().height(56.dp))
            LionTextField(
                text,
                { typed ->
                    text = typed.uppercase().filter { it in '0'..'9' || it in 'A'..'F' }.take(8)
                    parseHexColor(text)?.let { hsv = it.toHsv(); onChange(it.toHex()) }
                },
                label = AdminTexts.hex, error = AdminTexts.hexWrong.takeIf { parseHexColor(text) == null },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters, autoCorrectEnabled = false, imeAction = ImeAction.Done)
            )
            ChannelSlider(AdminTexts.hue, hsv.hue, 360, "°") { move(hsv.copy(hue = it)) }
            ChannelSlider(AdminTexts.saturation, hsv.saturation, 100, " %") { move(hsv.copy(saturation = it)) }
            ChannelSlider(AdminTexts.brightness, hsv.value, 100, " %") { move(hsv.copy(value = it)) }
            ChannelSlider(AdminTexts.opacity, hsv.alpha, 100, " %") { move(hsv.copy(alpha = it)) }
            if (own) LionButton(AdminTexts.reset, { onChange(null); onDismiss() }, Modifier.fillMaxWidth(), LionButtonStyle.Danger, icon = UiIcons.Undo)
        }
    }
}

@Composable
private fun ChannelSlider(label: String, value: Int, max: Int, unit: String, onChange: (Int) -> Unit) {
    Column {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = LionType.body.copy(fontWeight = FontWeight.Medium), color = LionTheme.colors.TextPrimary)
            Text("$value$unit", style = LionType.number, color = LionTheme.colors.TextSecondary)
        }
        LionSlider(value, onChange, 0..max, label, valueText = "$value$unit")
    }
}

/** Un color como lo mueve una persona: el tono en grados y lo demás en porcentaje. */
internal data class Hsv(val hue: Int, val saturation: Int, val value: Int, val alpha: Int) {
    fun toColor(): Color = Color.hsv(hue.coerceIn(0, 360).toFloat(), saturation / 100f, value / 100f, alpha / 100f)
}

internal fun Color.toHsv(): Hsv {
    val max = maxOf(red, green, blue)
    val range = max - minOf(red, green, blue)
    val hue = when {
        range == 0f -> 0f
        max == red -> 60f * (((green - blue) / range + 6f) % 6f)
        max == green -> 60f * ((blue - red) / range + 2f)
        else -> 60f * ((red - green) / range + 4f)
    }
    return Hsv(hue.roundToInt(), (if (max == 0f) 0f else range / max * 100).roundToInt(), (max * 100).roundToInt(), (alpha * 100).roundToInt())
}
