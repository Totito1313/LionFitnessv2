package com.schwarckstudio.lionfitness.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.data.model.MuscleGroup
import com.schwarckstudio.lionfitness.domain.logic.WorkoutMoment
import com.schwarckstudio.lionfitness.domain.logic.WorkoutPulse
import com.schwarckstudio.lionfitness.ui.components.kit.Eyebrow
import com.schwarckstudio.lionfitness.ui.components.kit.Hairline
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionCell
import com.schwarckstudio.lionfitness.ui.components.kit.LionChip
import com.schwarckstudio.lionfitness.ui.components.kit.LionConfirmSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionDropDownMenu
import com.schwarckstudio.lionfitness.ui.components.kit.LionDropdownMenuItem
import com.schwarckstudio.lionfitness.ui.components.kit.LionHoldToConfirm
import com.schwarckstudio.lionfitness.ui.components.kit.LionProgressBar
import com.schwarckstudio.lionfitness.ui.components.kit.LionRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionRowGroup
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionSlideToConfirm
import com.schwarckstudio.lionfitness.ui.components.kit.LionSwitchRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.components.kit.LionTag
import com.schwarckstudio.lionfitness.ui.components.kit.LionTextField
import com.schwarckstudio.lionfitness.ui.components.kit.RollingFigure
import com.schwarckstudio.lionfitness.ui.components.kit.SectionTitle
import com.schwarckstudio.lionfitness.ui.components.kit.SlideState
import com.schwarckstudio.lionfitness.ui.components.kit.StatCell
import com.schwarckstudio.lionfitness.ui.components.kit.fadingHorizontalScroll
import com.schwarckstudio.lionfitness.ui.components.kit.fadingVerticalScroll
import com.schwarckstudio.lionfitness.ui.components.kit.lionBackdrop
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.kit.rememberBackdropState
import com.schwarckstudio.lionfitness.ui.components.kit.rememberStagger
import com.schwarckstudio.lionfitness.ui.components.kit.staggerIn
import com.schwarckstudio.lionfitness.ui.screens.body.label
import com.schwarckstudio.lionfitness.ui.theme.Appearance
import com.schwarckstudio.lionfitness.ui.theme.Backdrop
import com.schwarckstudio.lionfitness.ui.theme.BodyFont
import com.schwarckstudio.lionfitness.ui.theme.shown
import com.schwarckstudio.lionfitness.ui.theme.EdgeStyle
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LocalAppearance
import com.schwarckstudio.lionfitness.ui.theme.LocalEdgeColor
import com.schwarckstudio.lionfitness.ui.theme.TitleFont
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import kotlinx.coroutines.delay

/** Una muestra que cambia con los mandos de abajo. */
@Composable
internal fun Preview(content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
        SectionTitle(AdminTexts.preview)
        Column(verticalArrangement = Arrangement.spacedBy(LionTheme.tokens.card.gap.dp), content = content)
    }
}

@Composable
internal fun CardSample() {
    LionCard(Modifier.fillMaxWidth()) {
        Text(AdminTexts.sample, style = LionType.title, color = LionTheme.colors.TextPrimary)
        Text(AdminTexts.sampleText, style = LionType.secondary, color = LionTheme.colors.TextSecondary)
        Spacer(Modifier.height(LionSpace.x12))
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
            StatCell(AdminTexts.option + " 1", "12", Modifier.weight(1f))
            StatCell(AdminTexts.option + " 2", "3.450", Modifier.weight(1f), unit = "kg")
        }
    }
    LionCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
            Box(Modifier.size(LionSize.Tile).clip(LionShapes.Tile).background(LionTheme.colors.Cell), contentAlignment = Alignment.Center) {
                Icon(UiIcons.Barbell, null, tint = LionTheme.colors.TextPrimary)
            }
            Text(AdminTexts.sample, style = LionType.title, color = LionTheme.colors.TextPrimary)
        }
    }
}

@Composable
internal fun ControlSample() {
    LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
        var tab by remember { mutableIntStateOf(0) }
        var text by remember { mutableStateOf("") }
        LionButton(AdminTexts.option, {}, Modifier.fillMaxWidth(), icon = UiIcons.Play)
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8), verticalAlignment = Alignment.CenterVertically) {
            LionButton(AdminTexts.option, {}, style = LionButtonStyle.Secondary, size = LionButtonSize.Medium)
            LionButton(AdminTexts.option, {}, style = LionButtonStyle.Secondary, size = LionButtonSize.Small)
            LionChip(AdminTexts.option, true, {})
        }
        LionTabs(List(3) { "${AdminTexts.option} ${it + 1}" }, tab, { tab = it })
        LionTextField(text, { text = it }, placeholder = AdminTexts.search, icon = UiIcons.Search)
    }
}

@Composable
internal fun SheetSample() {
    var sheet by rememberSaveable { mutableStateOf(false) }
    var confirm by rememberSaveable { mutableStateOf(false) }
    var menu by remember { mutableStateOf(false) }
    if (sheet) LionSheet({ sheet = false }, title = AdminTexts.preview, subtitle = AdminTexts.sampleText, scrolls = false) {
        Column(Modifier.fadingVerticalScroll()) {
            repeat(12) { if (it > 0) Hairline(); LionRow("${AdminTexts.option} ${it + 1}", icon = UiIcons.all[it], onClick = { sheet = false }) }
        }
    }
    if (confirm) LionConfirmSheet(AdminTexts.sample, AdminTexts.sampleText, AdminTexts.option, { confirm = false }, { confirm = false })
    Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
        LionButton(AdminTexts.openSheet, { sheet = true }, Modifier.fillMaxWidth())
        LionButton(AdminTexts.openConfirm, { confirm = true }, Modifier.fillMaxWidth(), LionButtonStyle.Secondary)
        Box {
            LionButton(AdminTexts.openMenu, { menu = true }, Modifier.fillMaxWidth(), LionButtonStyle.Secondary)
            LionDropDownMenu(menu, { menu = false }) {
                repeat(12) { LionDropdownMenuItem("${AdminTexts.option} ${it + 1}", { menu = false }, icon = UiIcons.all[it]) }
            }
        }
    }
}

@Composable
internal fun TypePreview(look: Appearance, onTitle: (TitleFont) -> Unit, onBody: (BodyFont) -> Unit) {
    LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
        Text(AdminTexts.sample, style = LionType.figure, color = LionTheme.colors.TextPrimary)
        Text(AdminTexts.sample, style = LionType.section, color = LionTheme.colors.TextPrimary)
        Text(AdminTexts.sample, style = LionType.title, color = LionTheme.colors.TextPrimary)
        Text(AdminTexts.sampleText, style = LionType.body, color = LionTheme.colors.TextPrimary)
        Text(AdminTexts.sampleText, style = LionType.secondary, color = LionTheme.colors.TextSecondary)
        Eyebrow(AdminTexts.preview)
    }
    LionRowGroup(AdminTexts.titleFont) {
        TitleFont.entries.forEachIndexed { index, font ->
            if (index > 0) Hairline()
            FontRow(font.label, LionType.section.copy(fontFamily = font.family, fontWeight = font.weight, letterSpacing = font.spacing), font == look.titleFont) { onTitle(font) }
        }
    }
    LionRowGroup(AdminTexts.bodyFont) {
        BodyFont.entries.forEachIndexed { index, font ->
            if (index > 0) Hairline()
            FontRow(font.shown, LionType.title.copy(fontFamily = font.family), font == look.bodyFont) { onBody(font) }
        }
    }
}

@Composable
private fun FontRow(name: String, style: TextStyle, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.pressable(onClick, scaleDown = LionTheme.tokens.motion.pressWide, role = Role.RadioButton).semantics { this.selected = selected }.fillMaxWidth().heightIn(min = LionSize.Row),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(name, Modifier.weight(1f), style = style, color = LionTheme.colors.TextPrimary)
        if (selected) Icon(UiIcons.Check, null, tint = LionTheme.colors.AccentText, modifier = Modifier.size(LionIcon.Row))
    }
}

@Composable
internal fun MotionSample() {
    var round by remember { mutableIntStateOf(0) }
    var on by remember { mutableStateOf(true) }
    LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
        RollingFigure(if (round % 2 == 0) "12.480" else "9.735", LionType.hero, unit = "kg")
        LionProgressBar(if (round % 2 == 0) 0.8f else 0.35f)
        key(round) {
            val stagger = rememberStagger()
            Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
                repeat(4) { IconCircle(UiIcons.all[it + 15], Modifier.staggerIn(stagger)) }
            }
        }
        LionSwitchRow(AdminTexts.option, on, { on = it })
        LionButton(AdminTexts.again, { round++ }, Modifier.fillMaxWidth(), LionButtonStyle.Secondary, icon = UiIcons.Repeat)
    }
}

@Composable
internal fun SlideSample() {
    var state by remember { mutableStateOf(SlideState.Idle) }
    LaunchedEffect(state) {
        if (state == SlideState.Idle) return@LaunchedEffect
        delay(1_200)
        state = if (state == SlideState.Working) SlideState.Done else SlideState.Idle
    }
    Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
        LionSlideToConfirm(AdminTexts.slide, { state = SlideState.Working }, state = state)
        LionHoldToConfirm(AdminTexts.hold, {})
    }
}

/** Los tres bordes, cada uno con una fila que se puede arrastrar. */
@Composable
internal fun EdgeOptions(selected: EdgeStyle, onSelect: (EdgeStyle) -> Unit) {
    Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
        EdgeStyle.entries.forEach { style ->
            val chosen = style == selected
            LionCell(
                Modifier.fillMaxWidth().semantics { this.selected = chosen }
                    .then(if (chosen) Modifier.border(2.dp, LionTheme.colors.AccentText, LionShapes.Cell) else Modifier),
                onClick = { onSelect(style) }
            ) {
                Text(style.label, style = LionType.body.copy(fontWeight = FontWeight.SemiBold), color = LionTheme.colors.TextPrimary)
                Text(style.note, style = LionType.secondary, color = LionTheme.colors.TextSecondary)
                Spacer(Modifier.height(LionSpace.x10))
                CompositionLocalProvider(
                    LocalAppearance provides LocalAppearance.current.copy(edges = style), LocalEdgeColor provides LionTheme.colors.Sheet
                ) {
                    val scroll = rememberScrollState(initial = 60)
                    Row(
                        Modifier.background(LionTheme.colors.Sheet, LionShapes.Pill).clip(LionShapes.Pill).fadingHorizontalScroll(scroll).padding(LionSpace.x6),
                        horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)
                    ) { MuscleGroup.entries.forEach { LionTag(it.label) } }
                }
            }
        }
    }
}

/** Lo que hace el fondo al entrenar, sin tener que entrenar: una pantalla en pequeño y lo que puede pasar en ella. */
@Composable
internal fun WorkoutBackdropSample(style: Backdrop) {
    val state = rememberBackdropState(allowed = false, style = style)
    var sets by remember { mutableIntStateOf(0) }
    fun rest(seconds: Int) = WorkoutPulse(true, sets / SampleSets.toFloat(), System.currentTimeMillis() + seconds * 1000L, seconds * 1000L)
    val still = { WorkoutPulse(true, sets / SampleSets.toFloat()) }
    LaunchedEffect(state) { state.follow(still(), null) }
    LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
        Column {
            Text(AdminTexts.workoutBackdrop, style = LionType.section, color = LionTheme.colors.TextPrimary)
            Text(AdminTexts.workoutBackdropNote, style = LionType.secondary, color = LionTheme.colors.TextSecondary)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x14), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.width(132.dp).height(270.dp).clip(LionShapes.Tile).lionBackdrop(LionTheme.colors.Primary, style, state)
                    .border(1.dp, LionTheme.colors.Hairline, LionShapes.Tile)
            )
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
                Text(AdminTexts.workoutSets(sets, SampleSets), style = LionType.body, color = LionTheme.colors.TextPrimary)
                LionButton(AdminTexts.workoutSet, {
                    sets = if (sets == SampleSets) 1 else sets + 1
                    state.follow(if (sets == SampleSets) still() else rest(SampleRest), if (sets == SampleSets) WorkoutMoment.AllDone else WorkoutMoment.SetDone)
                }, Modifier.fillMaxWidth(), icon = UiIcons.Check)
                LionButton(AdminTexts.workoutRecord, { state.follow(still(), WorkoutMoment.Record) }, Modifier.fillMaxWidth(), LionButtonStyle.Secondary, icon = UiIcons.Trophy)
                LionButton(AdminTexts.workoutRestOver, { state.follow(still(), WorkoutMoment.RestOver) }, Modifier.fillMaxWidth(), LionButtonStyle.Secondary)
            }
        }
    }
}

/** Las series y los segundos de descanso de la muestra: pocos, para verlo entero. */
private const val SampleSets = 4
private const val SampleRest = 15
