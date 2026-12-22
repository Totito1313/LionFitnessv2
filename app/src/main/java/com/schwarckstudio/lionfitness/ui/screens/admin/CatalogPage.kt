package com.schwarckstudio.lionfitness.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyMap
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionBarChart
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionChip
import com.schwarckstudio.lionfitness.ui.components.kit.LionConfetti
import com.schwarckstudio.lionfitness.ui.components.kit.LionEmpty
import com.schwarckstudio.lionfitness.ui.components.kit.LionHaptics
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionLineChart
import com.schwarckstudio.lionfitness.ui.components.kit.LionPickerField
import com.schwarckstudio.lionfitness.ui.components.kit.LionProgressBar
import com.schwarckstudio.lionfitness.ui.components.kit.LionRing
import com.schwarckstudio.lionfitness.ui.components.kit.LionRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionSegments
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSlider
import com.schwarckstudio.lionfitness.ui.components.kit.LionSpinner
import com.schwarckstudio.lionfitness.ui.components.kit.LionSwitchRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.components.kit.LionTag
import com.schwarckstudio.lionfitness.ui.components.kit.LionTextField
import com.schwarckstudio.lionfitness.ui.components.kit.RollingFigure
import com.schwarckstudio.lionfitness.ui.components.kit.SectionTitle
import com.schwarckstudio.lionfitness.ui.components.kit.rememberLionHaptics
import com.schwarckstudio.lionfitness.ui.theme.LionGradients
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.clockText
import com.schwarckstudio.lionfitness.util.localText
import kotlinx.coroutines.delay

/** Vibraciones, cifras, esperas y confeti: para probarlos sin tener que terminar un entrenamiento. */
@Composable
internal fun LabPage() {
    val haptics = rememberLionHaptics()
    Block(AdminTexts.haptics) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            listOf<Pair<String, LionHaptics.() -> Unit>>(
                "tick" to { tick() }, "tap" to { tap() }, "step" to { step() }, "roll" to { roll() }, "toggle on" to { toggle(true) },
                "toggle off" to { toggle(false) }, "threshold" to { threshold() }, "confirm" to { confirm() }, "reject" to { reject() }, "fill" to { fill(0.6f) }, "delete" to { delete() }
            ).forEach { (name, play) -> LionButton(name, { haptics.play() }, style = LionButtonStyle.Secondary, size = LionButtonSize.Medium, haptic = null) }
        }
    }
    Block(AdminTexts.figures) {
        var value by remember { mutableIntStateOf(3873) }
        RollingFigure(value.toDouble().localText(0), LionType.celebration, unit = "kg", enterKey = null)
        LionButton(AdminTexts.again, { value = (1_000..20_000).random() }, Modifier.fillMaxWidth(), LionButtonStyle.Secondary, icon = UiIcons.Repeat)
    }
    Block(AdminTexts.waiting) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x16)) {
            LionSpinner(size = LionSize.Loader)
            LionRing(0.7f)
            LionSegments(listOf(1f, 1f, 0.4f, 0f), Modifier.weight(1f))
        }
        var loading by remember { mutableStateOf(false) }
        LaunchedEffect(loading) { if (loading) { delay(1_500); loading = false } }
        LionButton(AdminTexts.again, { loading = true }, Modifier.fillMaxWidth(), loading = loading)
    }
    var party by rememberSaveable { mutableIntStateOf(0) }
    Block(AdminTexts.confetti) {
        Box(Modifier.fillMaxWidth().height(220.dp).clip(LionShapes.Cell)) { if (party > 0) key(party) { LionConfetti(Modifier.fillMaxSize()) } }
        LionButton(AdminTexts.confetti, { party++ }, Modifier.fillMaxWidth(), LionButtonStyle.Secondary, icon = UiIcons.Sparkle)
    }
}

@Composable
private fun Block(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
        SectionTitle(title)
        LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x14), content = content)
    }
}

/** Todas las piezas compartidas, con el nombre que tienen en el código, y todos los íconos. */
@Composable
internal fun CatalogPage() {
    var view by rememberSaveable { mutableIntStateOf(0) }
    LionTabs(listOf(AdminTexts.components, AdminTexts.icons), view, { view = it })
    if (view == 0) Components() else Icons()
}

@Composable
private fun Icons() {
    var query by rememberSaveable { mutableStateOf("") }
    LionTextField(query, { query = it }, placeholder = AdminTexts.search, icon = UiIcons.Search)
    val shown = UiIcons.all.filter { it.name.contains(query, ignoreCase = true) }
    LionCard(Modifier.fillMaxWidth()) {
        shown.chunked(4).forEach { row ->
            Row(Modifier.padding(vertical = LionSpace.x8)) {
                row.forEach { icon ->
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
                        Icon(icon, null, tint = LionTheme.colors.TextPrimary, modifier = Modifier.size(LionIcon.Large))
                        Text(icon.name.substringAfter('.'), style = LionType.micro, color = LionTheme.colors.TextSecondary, maxLines = 1)
                    }
                }
                repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun Components() {
    Block("LionButton") {
        LionButtonStyle.entries.filter { it != LionButtonStyle.OnHero }.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
                row.forEach { LionButton(it.name, {}, Modifier.weight(1f), it, icon = UiIcons.Plus) }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8), verticalAlignment = Alignment.CenterVertically) {
            LionButtonSize.entries.forEach { LionButton(it.name, {}, size = it) }
        }
        LionButton("loading", {}, Modifier.fillMaxWidth(), loading = true)
        LionButton("enabled = false", {}, Modifier.fillMaxWidth(), enabled = false)
    }
    Block("LionIconButton · IconCircle") {
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x10), verticalAlignment = Alignment.CenterVertically) {
            LionButtonSize.entries.forEach { LionIconButton(UiIcons.Edit, it.name, {}, size = it.height) }
            LionIconButton(UiIcons.Play, "Primary", {}, background = LionTheme.colors.Primary, tint = LionTheme.colors.OnPrimary)
            IconCircle(UiIcons.Flame, color = LionTheme.colors.WarningText)
            IconCircle(UiIcons.Trophy, color = LionTheme.colors.PositiveText)
        }
    }
    Block("LionChip · LionTag") {
        var chosen by remember { mutableIntStateOf(0) }
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            repeat(3) { LionChip("${AdminTexts.option} ${it + 1}", it == chosen, { chosen = it }) }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            val colors = LionTheme.colors
            listOf(colors.TextSecondary, colors.PositiveText, colors.NegativeText, colors.WarningText, colors.InfoText, colors.TealText, colors.PurpleText)
                .forEach { LionTag(AdminTexts.option, color = it, icon = UiIcons.Flame) }
        }
    }
    Block("LionTabs") {
        var plain by remember { mutableIntStateOf(0) }
        var coloured by remember { mutableIntStateOf(1) }
        LionTabs(List(3) { "${AdminTexts.option} ${it + 1}" }, plain, { plain = it })
        LionTabs(List(2) { "${AdminTexts.option} ${it + 1}" }, coloured, { coloured = it }, gradient = LionGradients.Aqua)
    }
    Block("LionSwitchRow · LionRow") {
        var on by remember { mutableStateOf(true) }
        LionSwitchRow(AdminTexts.option, on, { on = it }, icon = UiIcons.Bell, subtitle = AdminTexts.sampleText)
        LionRow(AdminTexts.option, icon = UiIcons.Calendar, value = "3", onClick = {})
    }
    Block("LionSlider") {
        var value by remember { mutableIntStateOf(90) }
        Text(clockText(value.toLong()), style = LionType.number, color = LionTheme.colors.TextPrimary)
        LionSlider(value, { value = it }, 15..300, AdminTexts.option, step = 15, valueText = clockText(value.toLong()))
    }
    Block("LionTextField · LionPickerField") {
        var text by remember { mutableStateOf("72,5") }
        LionTextField(text, { text = it }, label = AdminTexts.option, suffix = "kg", icon = UiIcons.Weight, help = AdminTexts.sampleText)
        LionTextField("", {}, placeholder = AdminTexts.search, error = AdminTexts.hexWrong)
        LionPickerField(AdminTexts.option, null, AdminTexts.search, {})
    }
    Block("LionSlideToConfirm") { SlideSample() }
    Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
        SectionTitle("LionCard · LionCell · StatCell")
        CardSample()
    }
    Block("LionBarChart") {
        var chosen by remember { mutableStateOf<Int?>(null) }
        LionBarChart(listOf(8.0, 12.0, 0.0, 15.0, 11.0, 18.0), List(6) { "${it + 1}" }, chosen, { chosen = it }, AdminTexts.sample)
    }
    Block("LionLineChart") {
        var chosen by remember { mutableStateOf<Int?>(null) }
        LionLineChart(listOf(60.0, 62.5, 62.5, 67.5, 70.0, 72.5), "1", "6", chosen, { chosen = it }, AdminTexts.sample, { "$it" })
    }
    Block("LionProgressBar · LionSegments · LionRing · LionSpinner") {
        LionProgressBar(0.6f)
        LionSegments(listOf(1f, 1f, 0.5f, 0f))
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x16), verticalAlignment = Alignment.CenterVertically) {
            LionRing(0.75f) { Text("75", style = LionType.number, color = LionTheme.colors.TextPrimary) }
            LionSpinner()
        }
    }
    Block("LionGradients") {
        listOf(LionGradients.Aqua, LionGradients.Sprout, LionGradients.Ember).forEach {
            Box(Modifier.fillMaxWidth().height(64.dp).clip(LionShapes.Cell).background(it.diagonal).padding(horizontal = LionSpace.x16), Alignment.CenterStart) {
                Text(AdminTexts.sample, style = LionType.section, color = it.onTop)
            }
        }
    }
    Block("BodyMap") { BodyMap(Muscle.entries.withIndex().associate { (index, muscle) -> muscle to (index % 5) / 4f }) }
    Block("LionEmpty") { LionEmpty(UiIcons.Barbell, AdminTexts.sample, AdminTexts.sampleText) }
    Block("LionSheet · LionConfirmSheet · LionDropDownMenu") { SheetSample() }
}
