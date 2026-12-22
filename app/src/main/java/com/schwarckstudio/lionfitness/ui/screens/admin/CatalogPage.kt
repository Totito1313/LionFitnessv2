package com.schwarckstudio.lionfitness.ui.screens.admin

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
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionChip
import com.schwarckstudio.lionfitness.ui.components.kit.LionConfetti
import com.schwarckstudio.lionfitness.ui.components.kit.LionEmpty
import com.schwarckstudio.lionfitness.ui.components.kit.LionHaptics
import com.schwarckstudio.lionfitness.ui.components.kit.LionRing
import com.schwarckstudio.lionfitness.ui.components.kit.LionSegments
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSpinner
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.components.kit.LionTextField
import com.schwarckstudio.lionfitness.ui.components.kit.RollingFigure
import com.schwarckstudio.lionfitness.ui.components.kit.SectionTitle
import com.schwarckstudio.lionfitness.ui.components.kit.fadingHorizontalScroll
import com.schwarckstudio.lionfitness.ui.components.kit.rememberLionHaptics
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.forSearch
import com.schwarckstudio.lionfitness.util.inLanguage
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

/** Una pieza del catálogo: cómo se llama en el código, para qué es y ella misma, funcionando. [bare], sin tarjeta alrededor. */
internal class CatalogPiece(
    val name: String,
    private val es: String,
    private val en: String,
    val bare: Boolean = false,
    val sample: @Composable ColumnScope.() -> Unit
) {
    val note: String get() = inLanguage(es, en)
}

/** Todas las piezas compartidas, por grupos, y todos los íconos. Buscando, salen de todos los grupos. */
@Composable
internal fun CatalogPage() {
    var view by rememberSaveable { mutableIntStateOf(0) }
    LionTabs(listOf(AdminTexts.components, AdminTexts.icons), view, { view = it })
    if (view == 0) Components() else Icons()
}

@Composable
private fun Components() {
    var query by rememberSaveable { mutableStateOf("") }
    var group by rememberSaveable { mutableStateOf(CatalogGroup.Buttons) }
    Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
        LionTextField(query, { query = it }, placeholder = AdminTexts.searchPiece(CatalogGroup.entries.sumOf { it.pieces.size }), icon = UiIcons.Search)
        val edge = with(LocalDensity.current) { (LionTheme.tokens.edges.length * LionTheme.tokens.edges.blurReach).dp.toPx() }
        if (query.isBlank()) Row(Modifier.fadingHorizontalScroll(), horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            CatalogGroup.entries.forEach {
                // El elegido se ve entero: si estaba a medias en el borde, la fila se corre hasta sacarlo de lo desvanecido
                val place = remember { BringIntoViewRequester() }
                var size by remember { mutableStateOf(IntSize.Zero) }
                if (it == group) LaunchedEffect(size) { place.bringIntoView(Rect(-edge, 0f, size.width + edge, size.height.toFloat())) }
                LionChip(it.title, it == group, { group = it }, Modifier.bringIntoViewRequester(place).onSizeChanged { now -> size = now }, icon = it.icon)
            }
        }
    }
    val wanted = query.trim().forSearch()
    // Solo se dibuja un grupo: todas a la vez serían demasiadas animaciones para una pantalla
    val shown = if (wanted.isEmpty()) group.pieces else CatalogGroup.entries.flatMap { it.pieces }.filter { wanted in "${it.name} ${it.note}".forSearch() }
    if (shown.isEmpty()) LionEmpty(UiIcons.Search, AdminTexts.noPiece, AdminTexts.noPieceNote)
    shown.forEach { piece ->
        key(piece.name) {
            Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
                Column(Modifier.padding(horizontal = LionSpace.x4)) {
                    Text(piece.name, style = LionType.title, color = LionTheme.colors.TextPrimary)
                    Text(piece.note, style = LionType.secondary, color = LionTheme.colors.TextSecondary)
                }
                val gap = Arrangement.spacedBy(LionSpace.x14)
                if (piece.bare) Column(verticalArrangement = gap, content = piece.sample)
                else LionCard(Modifier.fillMaxWidth(), verticalArrangement = gap, content = piece.sample)
            }
        }
    }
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
