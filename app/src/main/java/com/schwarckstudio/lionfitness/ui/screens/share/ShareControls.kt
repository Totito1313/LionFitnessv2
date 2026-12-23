package com.schwarckstudio.lionfitness.ui.screens.share

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.HeavyThing
import com.schwarckstudio.lionfitness.domain.logic.ShareBack
import com.schwarckstudio.lionfitness.domain.logic.ShareData
import com.schwarckstudio.lionfitness.domain.logic.ShareLook
import com.schwarckstudio.lionfitness.domain.logic.SharePiece
import com.schwarckstudio.lionfitness.domain.logic.ShareScale
import com.schwarckstudio.lionfitness.domain.logic.ShareSize
import com.schwarckstudio.lionfitness.domain.logic.ShareStyle
import com.schwarckstudio.lionfitness.domain.logic.ShareTopic
import com.schwarckstudio.lionfitness.ui.components.kit.Hairline
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionChip
import com.schwarckstudio.lionfitness.ui.components.kit.LionColorPicker
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionOrderRows
import com.schwarckstudio.lionfitness.ui.components.kit.LionRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionSwitchRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.components.kit.fadingVerticalScroll
import com.schwarckstudio.lionfitness.ui.components.share.monthText
import com.schwarckstudio.lionfitness.ui.components.workouts.icon
import com.schwarckstudio.lionfitness.ui.screens.settings.AccentDot
import com.schwarckstudio.lionfitness.ui.theme.Accent
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.ui.theme.parseHexColor
import com.schwarckstudio.lionfitness.ui.theme.toHex
import com.schwarckstudio.lionfitness.ui.theme.toHsv
import com.schwarckstudio.lionfitness.util.appLocale
import java.time.YearMonth

/** Los mandos de la tarjeta, en una que no crece: lo que no quepa se desliza dentro y la vista previa no se mueve. */
@Composable
internal fun ShareControls(
    data: ShareData, look: ShareLook, months: List<YearMonth>, person: String?, hasPhoto: Boolean,
    onLook: (ShareLook) -> Unit, onMonth: (YearMonth) -> Unit, onPhoto: () -> Unit
) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val tabs = listOf(R.string.share_tab_content, R.string.share_tab_style, R.string.share_tab_back, R.string.share_tab_size)
    LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        LionTabs(tabs.map { stringResource(it) }, tab, { tab = it })
        key(tab) {
            Column(Modifier.fillMaxWidth().height(ControlsHeight).fadingVerticalScroll(), verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
                when (tab) {
                    0 -> Content(data, look, months, person, onLook, onMonth)
                    1 -> Style(look, onLook)
                    2 -> Back(look, hasPhoto, onLook, onPhoto)
                    else -> Format(look, onLook)
                }
            }
        }
    }
}

private val ControlsHeight = 196.dp

/** Las piezas puestas, en su orden, y debajo las que se pueden añadir. Las que no tienen datos no se ofrecen. */
@Composable
private fun Content(
    data: ShareData, look: ShareLook, months: List<YearMonth>, person: String?, onLook: (ShareLook) -> Unit, onMonth: (YearMonth) -> Unit
) {
    val possible = SharePiece.entries.filter { it.isIn(data) }
    val chosen = look.piecesOf(data.topic)
    val shown = chosen.filter { it in possible }
    if (data.topic == ShareTopic.Month && months.size > 1) {
        Chips(months.take(MostMonths), data.month, onMonth) { monthText(it, appLocale) to null }
        Hairline()
    }
    Column {
        LionOrderRows(shown, { from, to ->
            // Lo elegido que hoy no tiene datos conserva su sitio
            val moved = shown.toMutableList().apply { add(to, removeAt(from)) }.iterator()
            onLook(look.with(chosen.map { if (it in possible) moved.next() else it }))
        }) { piece, handle ->
            LionRow(piece.label, trailing = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (shown.size > 1) LionIconButton(
                        UiIcons.Minus, stringResource(R.string.share_remove, piece.label), { onLook(look.with(chosen - piece)) },
                        size = LionTheme.tokens.space.touch.dp, tint = LionTheme.colors.NegativeText
                    )
                    handle()
                }
            })
        }
        (possible - shown.toSet()).forEach { piece ->
            Hairline()
            LionRow(piece.label, color = LionTheme.colors.TextSecondary, trailing = {
                LionIconButton(
                    UiIcons.Plus, stringResource(R.string.share_add, piece.label), { onLook(look.with(chosen + piece)) },
                    size = LionTheme.tokens.space.touch.dp, tint = LionTheme.colors.AccentText
                )
            })
        }
    }
    val things = HeavyThing.optionsFor(data.volumeKg)
    if (SharePiece.Volume in shown && things.size > 1) {
        Told(stringResource(R.string.share_compare))
        Chips(listOf(null) + things, look.thing?.takeIf { it in things }, { onLook(look.copy(thing = it)) }) { thing ->
            if (thing == null) stringResource(R.string.share_automatic) to null else thing.label to thing.icon
        }
    }
    if (person != null) {
        Hairline()
        LionSwitchRow(stringResource(R.string.share_named), look.named, { onLook(look.copy(named = it)) }, subtitle = person)
    }
}

private const val MostMonths = 12

@Composable
private fun Style(look: ShareLook, onLook: (ShareLook) -> Unit) {
    var picking by remember { mutableStateOf(false) }
    Told(stringResource(R.string.share_layout))
    LionTabs(ShareStyle.entries.map { it.label }, look.style.ordinal, { onLook(look.copy(style = ShareStyle.entries[it])) })
    Told(stringResource(R.string.share_scale))
    LionTabs(ShareScale.entries.map { it.label }, look.scale.ordinal, { onLook(look.copy(scale = ShareScale.entries[it])) })
    Told(stringResource(R.string.settings_accent))
    val own = look.accent?.let(::parseHexColor)
    val preset = Accent.entries.find { it.color(true).toHex() == look.accent }
    Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.SpaceBetween) {
        // El primero es el de la app: si un día cambia, las tarjetas cambian con él
        AccentDot(stringResource(R.string.share_accent_app), LionTheme.colors.Primary, look.accent == null, { onLook(look.copy(accent = null)) }, Modifier.weight(1f))
        Accent.entries.forEach { accent ->
            AccentDot(accent.label, accent.color(true), accent == preset, { onLook(look.copy(accent = accent.color(true).toHex())) }, Modifier.weight(1f))
        }
        AccentDot(stringResource(R.string.settings_accent_own), own.takeIf { preset == null }, own != null && preset == null, { picking = true }, Modifier.weight(1f))
    }
    if (picking) {
        val start = own ?: LionTheme.colors.Primary
        var hsv by remember { mutableStateOf(start.toHsv()) }
        LionSheet({ picking = false }, title = stringResource(R.string.settings_accent_own)) {
            LionColorPicker(hsv, { hsv = it })
            Spacer(Modifier.height(LionSpace.x18))
            LionButton(
                stringResource(R.string.settings_accent_use), { onLook(look.copy(accent = hsv.toColor().toHex())); picking = false }, Modifier.fillMaxWidth(), icon = UiIcons.Check
            )
        }
    }
}

@Composable
private fun Back(look: ShareLook, hasPhoto: Boolean, onLook: (ShareLook) -> Unit, onPhoto: () -> Unit) {
    val waits = look.back == ShareBack.Photo && !hasPhoto
    Told(stringResource(R.string.share_back_hint))
    Chips(ShareBack.entries, look.back, { if (it == ShareBack.Photo && !hasPhoto) onPhoto() else onLook(look.copy(back = it)) }) {
        it.label to if (it == ShareBack.Photo) UiIcons.Camera else null
    }
    if (look.back == ShareBack.Photo) LionButton(
        stringResource(if (waits) R.string.share_photo_pick else R.string.share_photo_change), onPhoto, Modifier.fillMaxWidth(),
        LionButtonStyle.Secondary, LionButtonSize.Medium, icon = UiIcons.Camera
    )
    if (look.back == ShareBack.Photo || look.back == ShareBack.Clear) {
        LionTabs(
            listOf(stringResource(R.string.share_ink_light), stringResource(R.string.share_ink_dark)), if (look.darkInk) 1 else 0, { onLook(look.copy(darkInk = it == 1)) }
        )
    }
    if (look.back == ShareBack.Clear) Note(stringResource(R.string.share_clear_note))
}

@Composable
private fun Format(look: ShareLook, onLook: (ShareLook) -> Unit) {
    Told(stringResource(R.string.share_size_hint))
    Chips(ShareSize.entries, look.size, { onLook(look.copy(size = it, back = if (it == ShareSize.Sticker) ShareBack.Clear else look.back)) }) { it.label to null }
    Note(
        stringResource(
            when (look.size) {
                ShareSize.Story -> R.string.share_size_story
                ShareSize.Reel -> R.string.share_size_reel
                ShareSize.Post -> R.string.share_size_post
                ShareSize.Square -> R.string.share_size_square
                ShareSize.Sticker -> R.string.share_size_sticker
            }
        )
    )
}

@Composable
private fun Told(text: String) = Text(text, Modifier.padding(top = LionSpace.x2), style = LionType.secondary, color = LionTheme.colors.TextSecondary)

@Composable
private fun Note(text: String) = Text(text, style = LionType.body, color = LionTheme.colors.TextPrimary)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> Chips(
    options: List<T>, selected: T, onSelect: (T) -> Unit, content: @Composable (T) -> Pair<String, ImageVector?>
) = FlowRow(
    Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(LionSpace.x8), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)
) {
    options.forEach { option ->
        val (text, icon) = content(option)
        LionChip(text, option == selected, { onSelect(option) }, icon = icon)
    }
}
