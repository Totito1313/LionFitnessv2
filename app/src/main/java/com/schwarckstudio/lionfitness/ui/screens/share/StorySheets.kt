package com.schwarckstudio.lionfitness.ui.screens.share

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.CompareSpan
import com.schwarckstudio.lionfitness.domain.logic.HeavyThing
import com.schwarckstudio.lionfitness.domain.logic.ShareData
import com.schwarckstudio.lionfitness.domain.logic.ShareLook
import com.schwarckstudio.lionfitness.domain.logic.ShareTopic
import com.schwarckstudio.lionfitness.domain.logic.StoryAlign
import com.schwarckstudio.lionfitness.domain.logic.StoryFont
import com.schwarckstudio.lionfitness.domain.logic.StoryItem
import com.schwarckstudio.lionfitness.ui.components.kit.LionRadio
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.components.kit.fadingEdges
import com.schwarckstudio.lionfitness.ui.components.kit.fadingHorizontalScroll
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.share.StoryWide
import com.schwarckstudio.lionfitness.ui.components.share.style
import com.schwarckstudio.lionfitness.ui.components.share.text
import com.schwarckstudio.lionfitness.ui.components.workouts.VehicleDrawing
import com.schwarckstudio.lionfitness.ui.components.workouts.countText
import com.schwarckstudio.lionfitness.ui.components.workouts.drawingRatio
import com.schwarckstudio.lionfitness.ui.components.workouts.icon
import com.schwarckstudio.lionfitness.ui.components.workouts.isDrawn
import com.schwarckstudio.lionfitness.ui.components.workouts.vehicleColors
import com.schwarckstudio.lionfitness.ui.components.workouts.weightText
import com.schwarckstudio.lionfitness.ui.screens.training.components.PosterPill
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionIcons
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LionVeil
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.ui.theme.parseHexColor
import com.schwarckstudio.lionfitness.ui.theme.toHex
import com.schwarckstudio.lionfitness.util.weighed
import com.schwarckstudio.lionfitness.util.weightText

/** Los colores de un texto o una figura. El primero, nada: el que mejor se lee sobre el fondo. */
@Composable
internal fun storyInks(): List<String?> = with(LionTheme.colors) { listOf(null, OnDark, Ink, Gold, Primary, RoutineFull).map { it?.toHex() } }

/** Escribir encima del lienzo, con la letra y el color que tendrá. Dejarlo vacío lo quita. */
@Composable
internal fun StoryWriter(item: StoryItem, onDone: (StoryItem) -> Unit) {
    var now by remember { mutableStateOf(item) }
    val start = item.text.orEmpty()
    var field by rememberSaveable(stateSaver = TextFieldValue.Saver) { mutableStateOf(TextFieldValue(start, TextRange(start.length))) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    val colors = LionTheme.colors
    val ink = now.ink?.let(::parseHexColor) ?: colors.OnDark
    val letter = if (now.boxed) (if (ink.luminance() > 0.4f) colors.Ink else colors.OnDark) else ink
    val finish = { onDone(now.copy(text = field.text.trim())) }
    // Tocar fuera también termina: lo escrito no se pierde
    Column(
        Modifier.fillMaxSize().background(colors.Ink.copy(alpha = LionVeil.Strong)).pressable(finish, scaleDown = 1f, haptic = null, onClickLabel = stringResource(R.string.share_text_done)).statusBarsPadding().navigationBarsPadding().imePadding()
            .padding(LionSpace.x14), horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PosterPill(finish, Modifier.align(Alignment.End), filled = true) { Text(stringResource(R.string.share_text_done), style = LionType.body.copy(fontWeight = FontWeight.Bold), color = it) }
        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
            Box(Modifier.width(StoryWide).then(if (now.boxed) Modifier.clip(LionShapes.Tile).background(ink) else Modifier).padding(horizontal = LionSpace.x14, vertical = LionSpace.x6), contentAlignment = Alignment.Center) {
                val style = now.font.style().copy(color = letter, textAlign = now.align.text)
                if (field.text.isEmpty()) Text(stringResource(R.string.share_text_hint), style = style.copy(color = letter.copy(alpha = LionVeil.Half)))
                BasicTextField(field, { field = it }, Modifier.fillMaxWidth().focusRequester(focus), textStyle = style, cursorBrush = SolidColor(colors.Primary))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            StoryFont.entries.forEach { font ->
                PosterPill({ now = now.copy(font = font) }, Modifier.semantics { selected = now.font == font }, filled = now.font == font) { Text(font.label, style = font.style().copy(fontSize = LionType.title.fontSize), color = it) }
            }
        }
        Spacer(Modifier.height(LionSpace.x14))
        Row(Modifier.fadingHorizontalScroll(), horizontalArrangement = Arrangement.spacedBy(LionSpace.x8), verticalAlignment = Alignment.CenterVertically) {
            PosterPill({ now = now.copy(align = StoryAlign.entries[(now.align.ordinal + 1) % StoryAlign.entries.size]) }, description = stringResource(R.string.share_text_align)) {
                Icon(when (now.align) { StoryAlign.Center -> UiIcons.AlignCenter; StoryAlign.Start -> UiIcons.AlignStart; StoryAlign.End -> UiIcons.AlignEnd }, null, tint = it, modifier = Modifier.size(LionIcon.Large))
            }
            val box = stringResource(R.string.share_text_box)
            PosterPill({ now = now.copy(boxed = !now.boxed) }, Modifier.semantics { selected = now.boxed }, description = box, filled = now.boxed) { Text("Aa", style = LionType.title.copy(fontWeight = FontWeight.Bold), color = it) }
            InkDots(now.ink ?: colors.OnDark.toHex()) { now = now.copy(ink = it) }
        }
        Spacer(Modifier.height(LionSpace.x8))
    }
}

/** Los colores que puede llevar un texto o una figura, uno al lado del otro. */
@Composable
internal fun InkDots(chosen: String?, onPick: (String?) -> Unit) = Row {
    storyInks().drop(1).forEachIndexed { index, hex ->
        InkDot(parseHexColor(hex.orEmpty()) ?: LionTheme.colors.OnDark, chosen == hex, "${stringResource(R.string.share_color)} ${index + 1}") { onPick(hex) }
    }
}

@Composable
private fun InkDot(color: Color, isChosen: Boolean, name: String, onClick: () -> Unit) = Box(
    Modifier.pressable(onClick, role = Role.RadioButton).size(LionSpace.touch).semantics { contentDescription = name; selected = isChosen }, contentAlignment = Alignment.Center
) { Box(Modifier.size(LionSize.Small).clip(CircleShape).background(color).border(if (isChosen) 4.dp else 1.5.dp, LionTheme.colors.OnDark, CircleShape)) }

/** Las figuras de la app, para pegarlas donde se quiera. */
@Composable
internal fun StickerSheet(onDismiss: () -> Unit, onPick: (String) -> Unit) = LionSheet(onDismiss, title = stringResource(R.string.share_stickers), scrolls = false) {
    val grid = rememberLazyGridState()
    LazyVerticalGrid(GridCells.Adaptive(72.dp), Modifier.fillMaxWidth().heightIn(max = StickersHeight).fadingEdges(grid), grid, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        items(LionIcons.all.map { it.name }, key = { it }) { key ->
            val figure = LionIcons.getDrawableResId(key) ?: return@items
            val name = stringResource(R.string.share_item_sticker)
            Box(Modifier.pressable({ onPick(key) }).height(72.dp).fillMaxWidth().clip(LionShapes.Tile).background(LionTheme.colors.Cell).semantics { contentDescription = name }, contentAlignment = Alignment.Center) {
                Icon(painterResource(figure), null, tint = LionTheme.colors.TextPrimary, modifier = Modifier.size(LionSize.Row))
            }
        }
    }
}

private val StickersHeight = 420.dp

/** Con qué se comparan los kilos de este entreno, los de su mes o los de siempre: todo lo que cabe al menos una vez, de lo más pesado a lo más ligero. */
@Composable
internal fun CompareSheet(data: ShareData, look: ShareLook, onDismiss: () -> Unit, onSpan: (CompareSpan) -> Unit, onPick: (HeavyThing?) -> Unit) = LionSheet(onDismiss, title = stringResource(R.string.share_compare_title)) {
    if (data.spans.size > 1) LionTabs(data.spans.map { it.label(data.topic) }, data.spans.indexOf(look.span).coerceAtLeast(0), { onSpan(data.spans[it]) })
    val kilos = data.kilosIn(look.span)
    Text(stringResource(R.string.share_compare_kilos, kilos.weighed(0)), Modifier.padding(horizontal = LionSpace.x4, vertical = LionSpace.x8), LionTheme.colors.TextSecondary, style = LionType.secondary)
    val chosen = look.thing
    val best = HeavyThing.of(kilos)?.first
    HeavyThing.optionsFor(kilos).sortedByDescending { it.kilos }.forEach { thing ->
        val isChosen = thing == (chosen ?: best)
        Row(
            Modifier.fillMaxWidth().pressable({ onPick(thing.takeIf { it != best }) }, scaleDown = LionTheme.tokens.motion.pressWide).semantics(mergeDescendants = true) { selected = isChosen }.heightIn(min = 70.dp).padding(horizontal = LionSpace.x2),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x14)
        ) {
            Box(Modifier.size(104.dp, 56.dp), contentAlignment = Alignment.Center) {
                if (!thing.isDrawn) Icon(thing.icon, null, tint = LionTheme.colors.TextPrimary, modifier = Modifier.size(LionSize.Row))
                else VehicleDrawing(thing, vehicleColors(), if (thing.drawingRatio > 104f / 56f) Modifier.fillMaxWidth() else Modifier.height(56.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(thing.countText(thing.countIn(kilos)), style = LionType.title, color = LionTheme.colors.TextPrimary)
                Text(thing.weightText(), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
            }
            LionRadio(isChosen)
        }
    }
}

@Composable
private fun CompareSpan.label(topic: ShareTopic): String = stringResource(
    when (this) {
        CompareSpan.Month -> R.string.share_span_month
        CompareSpan.Always -> R.string.share_span_always
        CompareSpan.This -> when (topic) { ShareTopic.Workout -> R.string.share_span_workout; ShareTopic.Month -> R.string.share_span_month; ShareTopic.Muscles -> R.string.share_span_week; else -> R.string.share_span_period }
    }
)
