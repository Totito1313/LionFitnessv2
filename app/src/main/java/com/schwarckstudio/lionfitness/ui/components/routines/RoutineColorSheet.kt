package com.schwarckstudio.lionfitness.ui.components.routines

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.RoutineKind
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.ui.components.exercises.RoutineMedal
import com.schwarckstudio.lionfitness.ui.components.exercises.color
import com.schwarckstudio.lionfitness.ui.components.exercises.tint
import com.schwarckstudio.lionfitness.ui.components.kit.HueStops
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionCell
import com.schwarckstudio.lionfitness.ui.components.kit.LionColorPicker
import com.schwarckstudio.lionfitness.ui.components.kit.LionMiniBars
import com.schwarckstudio.lionfitness.ui.components.kit.LionRadio
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.ui.theme.parseHexColor
import com.schwarckstudio.lionfitness.ui.theme.readableOn
import com.schwarckstudio.lionfitness.ui.theme.toHex
import com.schwarckstudio.lionfitness.ui.theme.toHsv

private const val PerRow = 6

/** De qué color es una rutina en toda la app. Se ve al momento; [onPick] recibe null para que lo decida lo que más trabaja. */
@Composable
fun RoutineColorSheet(routine: RoutineLook, onPick: (String?) -> Unit, onDismiss: () -> Unit) {
    var mixing by remember { mutableStateOf(false) }
    val tones = with(LionTheme.colors) {
        listOf(
            RoutinePush to R.string.share_blue, RoutinePull to R.string.share_purple, RoutineLegs to R.string.share_orange, RoutineCore to R.string.share_green, RoutineFull to R.string.share_pink,
            RoutineRed to R.string.color_red, RoutineOchre to R.string.color_ochre, RoutineOlive to R.string.color_olive, RoutineCyan to R.string.color_cyan, RoutineIndigo to R.string.color_indigo, RoutineGraphite to R.string.color_graphite
        )
    }
    // Con el acento en todo se enseñan sus tonos, pero se guarda el color: al quitarlo, vuelve
    val accent = LionTheme.colors.tones
    fun Color.saved() = (accent?.behind(this) ?: this).toHex()
    val isOther = routine.ownColor != null && tones.none { it.first.saved() == routine.ownColor }
    LionSheet(onDismiss, title = stringResource(R.string.routine_color)) {
        Automatic(routine) { mixing = false; onPick(null) }
        Column(Modifier.padding(top = LionSpace.x18).selectableGroup(), verticalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
            (tones + null).chunked(PerRow).forEach { row ->
                Row(Modifier.fillMaxWidth()) {
                    row.forEach { tone ->
                        if (tone != null) Dot(tone.first.saved() == routine.ownColor, stringResource(tone.second), Modifier.background(tone.first), tone.first) { mixing = false; onPick(tone.first.saved()) }
                        else Dot(isOther || mixing, stringResource(R.string.share_color_other), Modifier.background(Brush.sweepGradient(HueStops)), routine.color, isOther = true) { mixing = !mixing }
                    }
                }
            }
        }
        if (accent != null) Text(stringResource(R.string.routine_color_accent), Modifier.padding(start = LionSpace.x4, top = LionSpace.x14), LionTheme.colors.TextSecondary, style = LionType.secondary)
        AnimatedVisibility(mixing) {
            val start = routine.ownColor?.let(::parseHexColor) ?: routine.color
            var hsv by remember { mutableStateOf(start.toHsv()) }
            val white = LionTheme.colors.OnDark
            // Encima va en blanco: uno demasiado claro se oscurece lo justo para que se lea
            LionColorPicker(hsv, { hsv = it; onPick(it.toColor().readableOn(white).toHex()) }, Modifier.padding(top = LionSpace.x18))
        }
        Text(stringResource(R.string.routine_color_preview), Modifier.padding(start = LionSpace.x4, top = LionSpace.x20, bottom = LionSpace.x8), LionTheme.colors.TextSecondary, style = LionType.control.copy(fontWeight = FontWeight.Bold))
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            Sample(1.35f) {
                RoutineMedal(routine, size = LionSize.Medium)
                Text(routine.name, Modifier.padding(start = LionSpace.x8), LionTheme.colors.TextPrimary, style = LionType.control.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Sample { LionMiniBars(SampleBars, "", Modifier.fillMaxSize(), routine.tint) }
            Sample {
                Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
                    SampleDays.forEach { week -> Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x4)) { week.forEach { Box(Modifier.size(14.dp).clip(CircleShape).background(routine.tint.copy(alpha = it))) } } }
                }
            }
        }
        Text(stringResource(R.string.routine_color_note), Modifier.padding(horizontal = LionSpace.x4, vertical = LionSpace.x14), LionTheme.colors.TextSecondary, style = LionType.secondary)
        LionButton(stringResource(R.string.kit_done), onDismiss, Modifier.fillMaxWidth(), tone = routine.color)
    }
}

private val SampleBars = listOf(3.0, 3.4, 3.2, 4.1, 4.6, 5.6)
private val SampleDays = listOf(listOf(0.2f, 0.7f, 0.2f, 1f), listOf(0.2f, 0.45f, 0.2f, 0.45f), listOf(1f, 0.2f, 0.2f, 0.7f))

@Composable
private fun Automatic(routine: RoutineLook, onClick: () -> Unit) {
    val isChosen = routine.ownColor == null
    LionCell(Modifier.fillMaxWidth().pressable(onClick, role = Role.RadioButton).semantics(mergeDescendants = true) { selected = isChosen }, shape = LionShapes.RowPill, contentPadding = PaddingValues(LionSpace.x8)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RoutineMedal(routine.copy(ownColor = null), size = LionSize.Large)
            Column(Modifier.weight(1f).padding(horizontal = LionSpace.x12)) {
                Text(stringResource(R.string.routine_color_auto), style = LionType.title, color = LionTheme.colors.TextPrimary)
                Text(stringResource(routine.kind.reason), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
            }
            LionRadio(isChosen, Modifier.padding(end = LionSpace.x8))
        }
    }
}

private val RoutineKind.reason: Int
    get() = when (this) {
        RoutineKind.Push -> R.string.routine_color_push
        RoutineKind.Pull -> R.string.routine_color_pull
        RoutineKind.Legs -> R.string.routine_color_legs
        RoutineKind.Core -> R.string.routine_color_core
        RoutineKind.Full -> R.string.routine_color_full
        RoutineKind.Other -> R.string.routine_color_none
    }

/** Un color. El elegido lleva un aro alrededor, separado, y la marca dentro. */
@Composable
private fun RowScope.Dot(isChosen: Boolean, name: String, fill: Modifier, ring: Color, isOther: Boolean = false, onClick: () -> Unit) {
    Box(Modifier.weight(1f).pressable(onClick, role = Role.RadioButton).semantics { contentDescription = name; selected = isChosen }, contentAlignment = Alignment.Center) {
        Box(
            Modifier.size(LionSpace.touch + LionSpace.x4).then(if (isChosen) Modifier.border(3.dp, ring, CircleShape) else Modifier).padding(LionSpace.x6).clip(CircleShape).then(fill), contentAlignment = Alignment.Center
        ) {
            val icon = if (isChosen) UiIcons.Check else if (isOther) UiIcons.Plus else null
            if (icon != null) Icon(icon, null, tint = LionTheme.colors.OnDark, modifier = Modifier.size(LionIcon.Row))
        }
    }
}

@Composable
private fun RowScope.Sample(share: Float = 1f, content: @Composable RowScope.() -> Unit) {
    LionCell(Modifier.weight(share).height(84.dp), contentPadding = PaddingValues(LionSpace.x12)) {
        Row(Modifier.fillMaxSize(), Arrangement.Center, Alignment.CenterVertically, content)
    }
}
