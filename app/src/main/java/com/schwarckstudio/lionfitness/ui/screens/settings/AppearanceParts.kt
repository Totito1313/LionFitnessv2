package com.schwarckstudio.lionfitness.ui.screens.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.BodyForm
import com.schwarckstudio.lionfitness.ui.components.kit.Eyebrow
import com.schwarckstudio.lionfitness.ui.components.kit.FallingFigure
import com.schwarckstudio.lionfitness.ui.components.kit.HueStops
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionColorPicker
import com.schwarckstudio.lionfitness.ui.components.kit.LionGroup
import com.schwarckstudio.lionfitness.ui.components.kit.LionProgressBar
import com.schwarckstudio.lionfitness.ui.components.kit.LionRadio
import com.schwarckstudio.lionfitness.ui.components.kit.LionRadioRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionSwitchRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.components.kit.LionTag
import com.schwarckstudio.lionfitness.ui.components.kit.ListLabel
import com.schwarckstudio.lionfitness.ui.components.kit.RowDivider
import com.schwarckstudio.lionfitness.ui.components.kit.fadingEdges
import com.schwarckstudio.lionfitness.ui.components.kit.lionBackdrop
import com.schwarckstudio.lionfitness.ui.components.kit.poster
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.kit.rememberLionHaptics
import com.schwarckstudio.lionfitness.ui.screens.admin.EdgeOptions
import com.schwarckstudio.lionfitness.ui.theme.Accent
import com.schwarckstudio.lionfitness.ui.theme.AccentReach
import com.schwarckstudio.lionfitness.ui.theme.Appearance
import com.schwarckstudio.lionfitness.ui.theme.Backdrop
import com.schwarckstudio.lionfitness.ui.theme.BodyFont
import com.schwarckstudio.lionfitness.ui.theme.EdgeStyle
import com.schwarckstudio.lionfitness.ui.theme.FigureDrop
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LocalLionColors
import com.schwarckstudio.lionfitness.ui.theme.TitleFont
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.ui.theme.contentColorOn
import com.schwarckstudio.lionfitness.ui.theme.shown
import com.schwarckstudio.lionfitness.ui.theme.toHsv
import com.schwarckstudio.lionfitness.ui.theme.visibleAsAccent
import com.schwarckstudio.lionfitness.ui.theme.withAccent
import com.schwarckstudio.lionfitness.util.Units
import com.schwarckstudio.lionfitness.util.localText

/** Los ocho acentos y el propio, a la vista: se elige con un toque y la app entera cambia en el momento. */
@Composable
private fun AccentDots(look: Appearance, onSelect: (Accent) -> Unit, onOwn: () -> Unit) {
    val dark = LionTheme.isDark
    Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.SpaceBetween) {
        Accent.entries.forEach { accent -> AccentDot(accent.label, accent.color(dark), look.ownAccent == null && accent == look.accent, { onSelect(accent) }, Modifier.weight(1f)) }
        AccentDot(stringResource(R.string.settings_accent_own), look.ownAccent?.let { look.accentColor(dark) }, look.ownAccent != null, onOwn, Modifier.weight(1f))
    }
}

@Composable
private fun unitsText(system: String): String = stringResource(if (system == Units.IMPERIAL) R.string.settings_units_imperial else R.string.settings_units_metric)

/** Lo que se elige en una hoja. */
private enum class Choice { Accent, Edges, Figures, Language, Units, Fonts, Body }

/** Cómo se ve la app. Todo cambia al tocarlo, así que la muestra es la propia pantalla. */
@Composable
internal fun LookPage(state: SettingsUiState, viewModel: SettingsViewModel) {
    val look = state.appearance
    var choosing by rememberSaveable { mutableStateOf<Choice?>(null) }
    when (choosing) {
        Choice.Accent -> AccentSheet(look, viewModel::setOwnAccent) { choosing = null }
        Choice.Edges -> EdgeSheet(look.edges, viewModel::setEdges) { choosing = null }
        Choice.Figures -> FigureSheet(look.figures, viewModel::setFigures) { choosing = null }
        Choice.Language -> ChoiceSheet(stringResource(R.string.settings_language), LANGUAGES.keys.toList(), state.language, { LANGUAGES.getValue(it) }, { choosing = null }, viewModel::setLanguage)
        Choice.Units -> ChoiceSheet(stringResource(R.string.settings_units), listOf(Units.METRIC, Units.IMPERIAL), state.units, { unitsText(it) }, { choosing = null }, viewModel::setUnits)
        Choice.Fonts -> FontSheet(look, viewModel::setTitleFont, viewModel::setBodyFont) { choosing = null }
        Choice.Body -> ChoiceSheet(stringResource(R.string.settings_body_form), listOf(null) + BodyForm.entries, state.bodyForm, { bodyFormText(it) }, { choosing = null }, viewModel::setBodyForm)
        null -> Unit
    }
    LionCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = LionSpace.x16, vertical = LionSpace.x6)) {
        LionSwitchRow(stringResource(R.string.settings_saver), look.saver, viewModel::setBatterySaver, icon = UiIcons.Battery, subtitle = stringResource(R.string.settings_saver_note))
    }
    LionCard(Modifier.fillMaxWidth()) {
        // Ahorrando, el tema, el fondo y el Frost no mandan: no se enseña un mando que no cambia nada
        if (!look.saver) {
            CardLabel(stringResource(R.string.settings_theme))
            LionTabs(ThemeMode.entries.map { stringResource(it.label) }, state.themeMode.ordinal, { viewModel.setTheme(ThemeMode.entries[it]) })
            Spacer(Modifier.height(LionSpace.x16))
        }
        CardLabel(stringResource(R.string.settings_accent), look.accentLabel)
        AccentDots(look, viewModel::setAccent) { choosing = Choice.Accent }
    }
    if (!look.saver) Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        ListLabel(stringResource(R.string.settings_backdrop), note = look.backdrop.label)
        LionCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(vertical = LionSpace.x14)) {
            BackdropRow(look.backdrop, viewModel::setBackdrop)
            LionSwitchRow(
                stringResource(R.string.settings_backdrop_moves), look.backdropMoves && !look.lessMotion, viewModel::setBackdropMoves, Modifier.padding(horizontal = LionSpace.x16).padding(top = LionSpace.x6),
                subtitle = stringResource(R.string.settings_backdrop_moves_note), enabled = look.backdrop != Backdrop.Clean && !look.lessMotion
            )
        }
    }
    LionGroup(stringResource(R.string.settings_accent_reach)) {
        AccentReach.entries.forEach { reach -> LionRadioRow(reach.label, reach == look.accentReach, { viewModel.setAccentReach(reach) }, subtitle = reach.note) }
    }
    LionGroup(stringResource(R.string.look_reading)) {
        LionRow(stringResource(R.string.settings_font), icon = UiIcons.Note, subtitle = stringResource(R.string.recommend_two, look.titleFont.label, look.bodyFont.shown.let { if (look.bodyFont == BodyFont.Phone) it.replaceFirstChar(Char::lowercase) else it }), onClick = { choosing = Choice.Fonts })
        RowDivider()
        LionRow(stringResource(R.string.settings_language), icon = UiIcons.News, subtitle = LANGUAGES[state.language], onClick = { choosing = Choice.Language })
        RowDivider()
        LionRow(stringResource(R.string.settings_units), icon = UiIcons.Ruler, subtitle = unitsText(state.units), onClick = { choosing = Choice.Units })
        RowDivider()
        LionRow(stringResource(R.string.settings_body_form), icon = UiIcons.Scale, subtitle = bodyFormText(state.bodyForm), onClick = { choosing = Choice.Body })
        RowDivider()
        LionRow(stringResource(R.string.settings_figures), icon = UiIcons.Weight, subtitle = look.figures.label, onClick = { choosing = Choice.Figures })
        RowDivider()
        LionRow(stringResource(R.string.settings_edges), icon = UiIcons.UpDown, subtitle = look.edges.label, onClick = { choosing = Choice.Edges })
        RowDivider()
        if (!look.saver) {
            LionSwitchRow(stringResource(R.string.settings_frost), look.frost, viewModel::setFrost, icon = UiIcons.Layers, subtitle = stringResource(R.string.settings_frost_note))
            RowDivider()
        }
        LionSwitchRow(stringResource(R.string.settings_less_motion), look.lessMotion, viewModel::setLessMotion, icon = UiIcons.Bolt, subtitle = stringResource(R.string.settings_less_motion_note))
        RowDivider()
        // Con menos animaciones tampoco sale: que no parezca encendida
        LionSwitchRow(stringResource(R.string.settings_opening), state.opening && !look.lessMotion, viewModel::setOpening, icon = UiIcons.Play, subtitle = stringResource(R.string.settings_opening_note), enabled = !look.lessMotion)
        RowDivider()
        LionSwitchRow(stringResource(R.string.settings_haptics), state.haptics, viewModel::setHaptics, icon = UiIcons.Bell, subtitle = stringResource(R.string.settings_haptics_note))
    }
}

/** El nombre de una parte dentro de una tarjeta y, a la derecha, lo elegido. */
@Composable
private fun CardLabel(text: String, chosen: String? = null) = Row(Modifier.fillMaxWidth().padding(start = LionSpace.x4, end = LionSpace.x4, bottom = LionSpace.x8), horizontalArrangement = Arrangement.SpaceBetween) {
    Text(text, Modifier.semantics { heading() }, LionTheme.colors.TextPrimary, style = LionType.title)
    if (chosen != null) Text(chosen, style = LionType.body, color = LionTheme.colors.TextSecondary)
}

/** Los fondos en fila, cada uno en marcha y con el acento puesto. Empieza por el elegido, que si no puede quedar fuera de la vista. */
@Composable
private fun BackdropRow(selected: Backdrop, onSelect: (Backdrop) -> Unit) {
    val list = rememberLazyListState((Backdrop.entries.indexOf(selected) - 1).coerceAtLeast(0))
    LazyRow(Modifier.selectableGroup().fadingEdges(list, vertical = false), list, PaddingValues(horizontal = LionSpace.x14), horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        items(Backdrop.entries, key = { it.name }) { BackdropOption(it, it == selected, { onSelect(it) }, Modifier.width(SwatchWidth), SwatchHeight) }
    }
}

private val SwatchWidth = 82.dp
private val SwatchHeight = 96.dp

/** Las dos letras, cada nombre escrito con la suya. */
@Composable
private fun FontSheet(look: Appearance, onTitle: (TitleFont) -> Unit, onBody: (BodyFont) -> Unit, onDismiss: () -> Unit) = LionSheet(onDismiss, title = stringResource(R.string.settings_font), subtitle = stringResource(R.string.settings_font_note)) {
    Eyebrow(stringResource(R.string.settings_font_title), Modifier.padding(bottom = LionSpace.x4))
    TitleFont.entries.forEach { font -> FontRow(font.label, LionType.section.copy(fontFamily = font.family, fontWeight = font.weight, letterSpacing = font.spacing), font == look.titleFont) { onTitle(font) } }
    Eyebrow(stringResource(R.string.settings_font_body), Modifier.padding(top = LionSpace.x14, bottom = LionSpace.x4))
    BodyFont.entries.forEach { font -> FontRow(font.shown, LionType.title.copy(fontFamily = font.family), font == look.bodyFont) { onBody(font) } }
}

@Composable
private fun FontRow(name: String, style: TextStyle, selected: Boolean, onClick: () -> Unit) {
    val haptics = rememberLionHaptics()
    val source = remember { MutableInteractionSource() }
    Row(
        Modifier.selectable(selected, source, null, role = Role.RadioButton) { if (!selected) haptics.tick(); onClick() }.fillMaxWidth().heightIn(min = LionSpace.touch).padding(vertical = LionSpace.x4),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)
    ) {
        LionRadio(selected, source = source)
        Text(name, style = style, color = LionTheme.colors.TextPrimary)
    }
}

@Composable
private fun bodyFormText(form: BodyForm?): String = stringResource(form?.label ?: R.string.settings_body_form_profile)

/** Una de varias opciones. Al elegirla se cierra: no hay nada más que decidir. */
@Composable
private fun <T> ChoiceSheet(title: String, options: List<T>, selected: T, label: @Composable (T) -> String, onDismiss: () -> Unit, onSelect: (T) -> Unit) = LionSheet(onDismiss, title = title) {
    options.forEach { option -> LionRadioRow(label(option), option == selected, { onSelect(option); onDismiss() }) }
}

/** Un acento. Sin [color] es el de «el que quieras»: un aro con todos los tonos y un «+». */
@Composable
internal fun AccentDot(label: String, color: Color?, chosen: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val size by animateDpAsState(if (chosen) 34.dp else 26.dp, LionTheme.tokens.motion.let { spring(it.popDamping, it.popStiffness) }, label = "accent")
    Box(
        modifier.height(LionSize.Large).pressable(onClick, role = Role.RadioButton).semantics { contentDescription = label; selected = chosen },
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier.size(size).then(if (color == null) Modifier.border(3.dp, Brush.sweepGradient(HueStops), CircleShape) else Modifier.background(color, CircleShape)),
            contentAlignment = Alignment.Center
        ) {
            if (color == null) Icon(UiIcons.Plus, null, tint = LionTheme.colors.TextPrimary, modifier = Modifier.size(LionIcon.Tiny))
            else if (chosen) Icon(UiIcons.Check, null, tint = contentColorOn(color), modifier = Modifier.size(LionIcon.Small))
        }
    }
}

/** El acento que cada quien quiera, arrastrando un punto. Las piezas de muestra son las de verdad, con ese color puesto. */
@Composable
internal fun AccentSheet(look: Appearance, onPick: (Color) -> Unit, onDismiss: () -> Unit) {
    val dark = LionTheme.isDark
    var hsv by remember { mutableStateOf((look.ownAccent ?: look.accent.color(dark)).toHsv()) }
    val colors = LionTheme.colors
    LionSheet(onDismiss, title = stringResource(R.string.settings_accent_own)) {
        LionColorPicker(hsv, { hsv = it })
        Spacer(Modifier.height(LionSpace.x18))
        CompositionLocalProvider(LocalLionColors provides remember(hsv, colors) { colors.withAccent(hsv.toColor().visibleAsAccent(dark)) }) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(LionSpace.x12), verticalAlignment = Alignment.CenterVertically) {
                IconCircle(UiIcons.Play, color = LionTheme.colors.OnPrimary, background = LionTheme.colors.Primary)
                LionTag(stringResource(R.string.settings_accent_sample), color = LionTheme.colors.AccentText, icon = UiIcons.Flame)
                LionProgressBar(0.62f, Modifier.weight(1f), color = LionTheme.colors.Primary)
            }
            Text(
                stringResource(R.string.settings_accent_note), Modifier.padding(vertical = LionSpace.x14), style = LionType.secondary,
                color = LionTheme.colors.TextSecondary
            )
            LionButton(stringResource(R.string.settings_accent_use), { onPick(hsv.toColor()); onDismiss() }, Modifier.fillMaxWidth(), icon = UiIcons.Check)
        }
    }
}

/** Si el fondo se mueve por la app y si acompaña al entrenamiento: una cosa no obliga a la otra. */
@Composable
internal fun BackdropSwitches(appearance: Appearance, onMoves: (Boolean) -> Unit, onTrains: (Boolean) -> Unit) {
    val hasBackdrop = appearance.backdrop != Backdrop.Clean
    LionSwitchRow(
        stringResource(R.string.settings_backdrop_moves), appearance.backdropMoves, onMoves, subtitle = stringResource(R.string.settings_backdrop_moves_note), enabled = hasBackdrop
    )
    LionSwitchRow(
        stringResource(R.string.settings_backdrop_trains), appearance.backdropTrains, onTrains, subtitle = stringResource(R.string.settings_backdrop_trains_note), enabled = hasBackdrop
    )
}

/** Primero los que ocupan solo la parte de arriba y después los de pantalla completa. */
@Composable
internal fun BackdropPicker(selected: Backdrop, onSelect: (Backdrop) -> Unit) {
    Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
        Backdrop.entries.partition { !it.fullScreen }.toList().forEach { group ->
            Eyebrow(stringResource(if (group.first().fullScreen) R.string.settings_backdrop_full else R.string.settings_backdrop_top))
            group.chunked(3).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
                    row.forEach { BackdropOption(it, it == selected, { onSelect(it) }, Modifier.weight(1f)) }
                    repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun BackdropOption(style: Backdrop, selected: Boolean, onClick: () -> Unit, modifier: Modifier, height: Dp = if (style.fullScreen) 164.dp else 116.dp) {
    val colors = LionTheme.colors
    val motion = LionTheme.tokens.motion
    val ring by animateColorAsState(if (selected) colors.AccentText else colors.Hairline, tween(motion.short), label = "backdropRing")
    val edge by animateDpAsState(if (selected) 3.dp else 1.dp, spring(motion.popDamping, motion.popStiffness), label = "backdropEdge")
    Column(
        modifier.pressable(onClick, role = Role.RadioButton).semantics(mergeDescendants = true) { this.selected = selected },
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(LionSpace.x6)
    ) {
        Box(
            Modifier.fillMaxWidth().height(height).clip(LionShapes.Tile).lionBackdrop(colors.Primary, style = style).border(edge.coerceAtLeast(0.dp), ring, LionShapes.Tile)
        )
        Text(
            style.label, style = LionType.secondary.copy(fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium),
            color = if (selected) colors.TextPrimary else colors.TextSecondary
        )
    }
}

/** Cómo caen las cifras grandes, con una de verdad encima: cae al elegir y al tocarla. */
@Composable
private fun FigureSheet(selected: FigureDrop, onSelect: (FigureDrop) -> Unit, onDismiss: () -> Unit) {
    val opened = remember { System.nanoTime() }
    var round by remember { mutableIntStateOf(0) }
    LionSheet(onDismiss, title = stringResource(R.string.settings_figures), subtitle = stringResource(R.string.settings_figures_note)) {
        val ink = LionTheme.colors.OnDark
        val again = stringResource(R.string.settings_figures_again)
        Column(
            Modifier.fillMaxWidth().pressable({ round++ }, scaleDown = LionTheme.tokens.motion.pressWide, onClickLabel = again).poster(LionTheme.colors.RoutinePush, LionShapes.Card)
                .padding(horizontal = LionSpace.x22, vertical = LionSpace.x18)
        ) {
            Text(stringResource(R.string.settings_figures_sample), style = LionType.title, color = ink)
            key(round, selected) { FallingFigure(SAMPLE_KILOS.localText(0), LionType.celebration, color = ink, enterKey = "sample-$opened-$round-${selected.name}", drop = selected) }
            Text(stringResource(R.string.settings_figures_sample_note), style = LionType.title, color = ink)
        }
        Spacer(Modifier.height(LionSpace.x10))
        FigureDrop.entries.forEach { drop -> LionRadioRow(drop.label, drop == selected, { round++; onSelect(drop) }, subtitle = drop.note) }
    }
}

private const val SAMPLE_KILOS = 4360.0

/** El borde de lo que se desplaza, con una muestra de cada uno. */
@Composable
internal fun EdgeSheet(selected: EdgeStyle, onSelect: (EdgeStyle) -> Unit, onDismiss: () -> Unit) {
    LionSheet(onDismiss, title = stringResource(R.string.settings_edges), subtitle = stringResource(R.string.settings_edges_note)) {
        EdgeOptions(selected, onSelect)
    }
}
